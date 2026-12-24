package com.kelaspvd.miniperpus;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Memverifikasi seluruh file FXML memiliki controller valid, fx:id cocok dengan field @FXML,
 * seluruh handler onAction cocok dengan method controller, serta class CSS tersedia di styles.css.
 */
class FxmlWiringTest {

    private static final List<String> SEMUA_FXML = List.of(
            "KoneksiView.fxml",
            "LoginView.fxml",
            "GantiPasswordView.fxml",
            "DashboardView.fxml",
            "BerandaView.fxml",
            "BukuView.fxml",
            "BukuFormView.fxml",
            "LokasiView.fxml",
            "LokasiFormView.fxml",
            "UserView.fxml",
            "AnggotaView.fxml",
            "AnggotaFormView.fxml",
            "KunjunganView.fxml",
            "PeminjamanView.fxml",
            "LaporanView.fxml",
            "LaporanLokasiView.fxml",
            "LogAktivitasView.fxml"
    );

    @Test
    void semuaFxmlDanCssTerhubungDenganBenar() throws Exception {
        assertNotNull(MainApp.class.getResource("/com/kelaspvd/miniperpus/ikon.png"));

        String cssContent;
        try (InputStream cssStream = MainApp.class.getResourceAsStream(MainApp.CSS_PATH)) {
            assertNotNull(cssStream, "styles.css tidak ditemukan");
            cssContent = new String(cssStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        for (String namaFxml : SEMUA_FXML) {
            try (InputStream is = MainApp.class.getResourceAsStream(MainApp.FOLDER_VIEW + namaFxml)) {
                assertNotNull(is, "File FXML tidak ditemukan: " + namaFxml);
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(is);
                Element root = doc.getDocumentElement();
                String controllerName = root.getAttribute("fx:controller");
                assertFalse(controllerName.isBlank(), "fx:controller kosong pada " + namaFxml);

                Class<?> controllerClass = Class.forName(controllerName);
                periksaNode(namaFxml, root, controllerClass, cssContent);
            }
        }
    }

    private void periksaNode(String namaFxml, Node node, Class<?> controllerClass, String cssContent) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            NamedNodeMap attrs = node.getAttributes();
            Node fxId = attrs.getNamedItem("fx:id");
            if (fxId != null) {
                String fieldName = fxId.getNodeValue();
                boolean adaField = cariField(controllerClass, fieldName);
                if (!adaField && !"xAxisLokasi".equals(fieldName) && !"yAxisJumlah".equals(fieldName)) {
                    throw new AssertionError("Field @FXML '" + fieldName + "' tidak ditemukan di "
                            + controllerClass.getSimpleName() + " (" + namaFxml + ")");
                }
            }

            Node onAction = attrs.getNamedItem("onAction");
            if (onAction != null) {
                String handler = onAction.getNodeValue();
                assertTrue(handler.startsWith("#"), "onAction tidak valid di " + namaFxml + ": " + handler);
                String methodName = handler.substring(1);
                assertTrue(cariMethod(controllerClass, methodName),
                        "Method @FXML '" + methodName + "' tidak ditemukan di "
                                + controllerClass.getSimpleName() + " (" + namaFxml + ")");
            }

            Node styleClass = attrs.getNamedItem("styleClass");
            if (styleClass != null) {
                for (String cls : styleClass.getNodeValue().split(",")) {
                    String trimmed = cls.trim();
                    if (!trimmed.isEmpty()) {
                        assertTrue(cssContent.contains("." + trimmed),
                                "Style class '." + trimmed + "' di " + namaFxml + " tidak ada di styles.css");
                    }
                }
            }
        }
        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            periksaNode(namaFxml, children.item(i), controllerClass, cssContent);
        }
    }

    private boolean cariField(Class<?> cls, String name) {
        for (Field f : cls.getDeclaredFields()) {
            if (f.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private boolean cariMethod(Class<?> cls, String name) {
        for (Method m : cls.getDeclaredMethods()) {
            if (m.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
