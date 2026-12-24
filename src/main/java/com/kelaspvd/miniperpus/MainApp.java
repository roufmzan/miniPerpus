package com.kelaspvd.miniperpus;

import com.kelaspvd.miniperpus.controller.KoneksiController;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Kelas utama JavaFX untuk aplikasi Mini Perpustakaan Keliling.
 */
public class MainApp extends Application {

    public static final String FOLDER_VIEW = "/com/kelaspvd/miniperpus/View/";
    public static final String CSS_PATH = "/com/kelaspvd/miniperpus/styles.css";

    @Override
    public void start(Stage stage) throws IOException {
        URL ikon = MainApp.class.getResource("/com/kelaspvd/miniperpus/ikon.png");
        if (ikon != null) {
            stage.getIcons().add(new Image(ikon.toExternalForm()));
        }

        // Jika memakai mode MySQL langsung, pastikan database terhubung lebih dulu
        if (!ServiceLocator.isModeSimulasi() && !KoneksiController.pastikanTerhubung()) {
            Platform.exit();
            return;
        }

        tampilkan(stage, "LoginView.fxml", "Login - Mini Perpustakaan Keliling");
    }

    /**
     * Mengganti isi jendela dengan halaman FXML baru serta menerapkan stylesheet aplikasi.
     */
    public static void tampilkan(Stage stage, String namaFxml, String judul) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(FOLDER_VIEW + namaFxml));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        terapkanTema(scene);
        stage.setScene(scene);
        stage.setTitle(judul);
        stage.setMinWidth(480);
        stage.setMinHeight(460);
        stage.centerOnScreen();
        stage.show();
    }

    /**
     * Menerapkan stylesheet CSS modern pada Scene (baik jendela utama maupun dialog modal).
     */
    public static void terapkanTema(Scene scene) {
        URL css = MainApp.class.getResource(CSS_PATH);
        if (css != null && !scene.getStylesheets().contains(css.toExternalForm())) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
