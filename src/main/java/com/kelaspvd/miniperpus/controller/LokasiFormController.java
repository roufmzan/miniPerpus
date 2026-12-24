package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.MainApp;
import com.kelaspvd.miniperpus.model.Lokasi;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.Validator;
import java.io.IOException;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Dialog modal tambah/ubah data lokasi layanan mobil perpustakaan (Tugas 15 No. 1).
 */
public class LokasiFormController {

    @FXML private Label lblJudulForm;
    @FXML private TextField txtNamaLokasi, txtDesa, txtKecamatan, txtKontak;
    @FXML private Label lblNamaError, lblDesaError, lblKecamatanError, lblKontakError;

    private Lokasi lokasiEdit;
    private boolean berhasil = false;

    public static boolean tampilkan(Window pemilik, Lokasi lokasi) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource(MainApp.FOLDER_VIEW + "LokasiFormView.fxml"));
        Parent root = loader.load();
        LokasiFormController form = loader.getController();
        form.isiData(lokasi);

        Stage dialog = new Stage();
        dialog.setTitle(lokasi == null ? "Tambah Lokasi Layanan" : "Ubah Data Lokasi");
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

    private void isiData(Lokasi lokasi) {
        this.lokasiEdit = lokasi;
        if (lokasi != null) {
            lblJudulForm.setText("Ubah Data Lokasi");
            txtNamaLokasi.setText(lokasi.namaLokasi());
            txtDesa.setText(lokasi.desa());
            txtKecamatan.setText(lokasi.kecamatan());
            txtKontak.setText("-".equals(lokasi.kontak()) ? "" : lokasi.kontak());
        } else {
            lblJudulForm.setText("Tambah Lokasi Baru");
        }
    }

    @FXML
    private void onSimpan() {
        if (!validasiForm()) return;

        String nama = txtNamaLokasi.getText().trim();
        String desa = txtDesa.getText().trim();
        String kecamatan = txtKecamatan.getText().trim();
        String kontak = txtKontak.getText() == null ? "" : txtKontak.getText().trim();

        PerpusService service = ServiceLocator.get();
        Integer excludeId = lokasiEdit == null ? null : lokasiEdit.idLokasi();

        try {
            if (service.namaLokasiSudahAda(nama, excludeId)) {
                tampilError(txtNamaLokasi, lblNamaError, "Nama lokasi sudah terdaftar");
                return;
            }
            if (lokasiEdit == null) {
                service.tambahLokasi(nama, desa, kecamatan, kontak);
                service.catatLog(Sesi.idUser(), "TAMBAH_LOKASI", nama + " - " + desa);
                AlertHelper.info("Berhasil", "Lokasi layanan berhasil ditambahkan.");
            } else {
                service.ubahLokasi(lokasiEdit.idLokasi(), nama, desa, kecamatan, kontak);
                service.catatLog(Sesi.idUser(), "UBAH_LOKASI", nama + " - " + desa);
                AlertHelper.info("Berhasil", "Data lokasi berhasil diperbarui.");
            }
            berhasil = true;
            tutup();
        } catch (SQLException e) {
            ErrorHandler.database("menyimpan data lokasi", e);
        }
    }

    @FXML
    private void onBatal() {
        tutup();
    }

    private void tutup() {
        ((Stage) txtNamaLokasi.getScene().getWindow()).close();
    }

    private boolean validasiForm() {
        bersihkanError();
        boolean valid = true;

        if (Validator.kosong(txtNamaLokasi.getText())) {
            tampilError(txtNamaLokasi, lblNamaError, "Nama lokasi wajib diisi");
            valid = false;
        }
        if (Validator.kosong(txtDesa.getText())) {
            tampilError(txtDesa, lblDesaError, "Nama desa/kelurahan wajib diisi");
            valid = false;
        }
        if (Validator.kosong(txtKecamatan.getText())) {
            tampilError(txtKecamatan, lblKecamatanError, "Kecamatan wajib diisi");
            valid = false;
        }
        return valid;
    }

    private void tampilError(TextField kolom, Label label, String pesan) {
        label.setText(pesan);
        kolom.setStyle("-fx-border-color: #dc2626; -fx-border-radius: 6;");
    }

    private void bersihkanError() {
        for (Label l : new Label[]{lblNamaError, lblDesaError, lblKecamatanError, lblKontakError}) {
            l.setText("");
        }
        for (TextField t : new TextField[]{txtNamaLokasi, txtDesa, txtKecamatan, txtKontak}) {
            t.setStyle("");
        }
    }
}
