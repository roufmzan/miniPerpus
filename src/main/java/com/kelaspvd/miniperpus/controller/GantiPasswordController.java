package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.MainApp;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.PasswordUtil;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.Validator;
import java.io.IOException;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Dialog ganti password untuk login pertama (wajib) maupun perubahan sukarela dari menu File.
 */
public class GantiPasswordController {

    @FXML private Label lblInfo;
    @FXML private PasswordField txtLama, txtBaru, txtUlang;
    @FXML private Label lblLamaError, lblBaruError, lblUlangError;

    private boolean berhasil = false;

    public static boolean tampilkan(Window pemilik, boolean wajib) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource(MainApp.FOLDER_VIEW + "GantiPasswordView.fxml"));
        Parent root = loader.load();
        GantiPasswordController form = loader.getController();
        if (wajib) {
            form.lblInfo.setText("Demi keamanan, ganti dulu password sementara Anda sebelum memakai aplikasi.");
        }

        Stage dialog = new Stage();
        dialog.setTitle("Ganti Password");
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
    private void onSimpan() {
        if (!validasiForm()) return;

        int idUser = Sesi.idUser();
        PerpusService service = ServiceLocator.get();

        try {
            String hash = service.ambilHash(idUser);
            if (!PasswordUtil.cocok(txtLama.getText(), hash)) {
                tampilError(txtLama, lblLamaError, "Password lama salah");
                return;
            }
            service.simpanPasswordBaru(idUser, PasswordUtil.hash(txtBaru.getText()));
            service.catatLog(idUser, "GANTI_PASSWORD", "Password diganti");
            AlertHelper.info("Berhasil", "Password berhasil diganti.");
            berhasil = true;
            tutup();
        } catch (SQLException e) {
            ErrorHandler.database("mengganti password", e);
        }
    }

    @FXML
    private void onBatal() {
        tutup();
    }

    private void tutup() {
        ((Stage) txtLama.getScene().getWindow()).close();
    }

    private boolean validasiForm() {
        bersihkanError();
        boolean valid = true;

        if (Validator.kosong(txtLama.getText())) {
            tampilError(txtLama, lblLamaError, "Password lama wajib diisi");
            valid = false;
        }
        if (!Validator.passwordKuat(txtBaru.getText())) {
            tampilError(txtBaru, lblBaruError, "Minimal 8 karakter tanpa spasi, ada huruf dan angka");
            valid = false;
        } else if (txtBaru.getText().equals(txtLama.getText())) {
            tampilError(txtBaru, lblBaruError, "Harus berbeda dari password lama");
            valid = false;
        }
        if (!txtBaru.getText().equals(txtUlang.getText())) {
            tampilError(txtUlang, lblUlangError, "Ulangi password tidak sama");
            valid = false;
        }
        return valid;
    }

    private void tampilError(PasswordField kolom, Label label, String pesan) {
        label.setText(pesan);
        kolom.setStyle("-fx-border-color: #dc2626; -fx-border-radius: 6;");
    }

    private void bersihkanError() {
        for (Label l : new Label[]{lblLamaError, lblBaruError, lblUlangError}) {
            l.setText("");
        }
        for (PasswordField p : new PasswordField[]{txtLama, txtBaru, txtUlang}) {
            p.setStyle("");
        }
    }
}
