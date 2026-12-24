package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.MainApp;
import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Controller dialog pengaturan koneksi database MySQL dan mode simulasi frontend.
 */
public class KoneksiController {

    @FXML private Label lblPesan;
    @FXML private TextField txtHost, txtPort, txtUser;
    @FXML private PasswordField txtPassword;

    private boolean berhasil = false;

    public static boolean pastikanTerhubung() throws IOException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return true;
        } catch (SQLException e) {
            return tampilkan(null, DatabaseConnection.jelaskan(e));
        }
    }

    public static boolean tampilkan(Window pemilik, String pesan) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource(MainApp.FOLDER_VIEW + "KoneksiView.fxml"));
        Parent root = loader.load();
        KoneksiController form = loader.getController();
        form.lblPesan.setText(pesan);
        form.txtHost.setText(DatabaseConnection.getHost());
        form.txtPort.setText(DatabaseConnection.getPort());
        form.txtUser.setText(DatabaseConnection.getUser());
        Platform.runLater(form.txtPassword::requestFocus);

        Stage dialog = new Stage();
        dialog.setTitle("Koneksi Database");
        dialog.initModality(Modality.APPLICATION_MODAL);
        if (pemilik != null) {
            dialog.initOwner(pemilik);
        }
        dialog.setResizable(false);
        Scene scene = new Scene(root);
        MainApp.terapkanTema(scene);
        dialog.setScene(scene);
        dialog.showAndWait();
        return form.berhasil;
    }

    @FXML
    private void onSambungkan() {
        try {
            DatabaseConnection.ubahKoneksi(
                    txtHost.getText().trim(),
                    txtPort.getText().trim(),
                    txtUser.getText().trim(),
                    txtPassword.getText()
            );
            ServiceLocator.pakaiModeDatabase();
            berhasil = true;
            tutup();
        } catch (SQLException e) {
            lblPesan.setText(DatabaseConnection.jelaskan(e));
            txtPassword.requestFocus();
        }
    }

    @FXML
    private void onModeSimulasi() {
        ServiceLocator.pakaiModeSimulasi();
        berhasil = true;
        tutup();
    }

    @FXML
    private void onBatal() {
        tutup();
    }

    private void tutup() {
        ((Stage) txtHost.getScene().getWindow()).close();
    }
}
