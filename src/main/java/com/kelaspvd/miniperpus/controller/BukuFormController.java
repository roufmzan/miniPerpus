package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.MainApp;
import com.kelaspvd.miniperpus.model.Buku;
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
 * Dialog modal untuk menambah atau mengubah data buku dengan validasi inline Pertemuan 12.
 */
public class BukuFormController {

    @FXML private Label lblJudulForm;
    @FXML private TextField txtKode, txtJudul, txtPengarang, txtTahun, txtStok;
    @FXML private Label lblKodeError, lblJudulError, lblPengarangError, lblTahunError, lblStokError;

    private Buku bukuEdit;
    private boolean berhasil = false;

    public static boolean tampilkan(Window pemilik, Buku buku) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource(MainApp.FOLDER_VIEW + "BukuFormView.fxml"));
        Parent root = loader.load();
        BukuFormController form = loader.getController();
        form.isiData(buku);

        Stage dialog = new Stage();
        dialog.setTitle(buku == null ? "Tambah Data Buku" : "Ubah Data Buku");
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

    private void isiData(Buku buku) {
        this.bukuEdit = buku;
        if (buku != null) {
            lblJudulForm.setText("Ubah Data Buku");
            txtKode.setText(buku.kodeBuku());
            txtJudul.setText(buku.judul());
            txtPengarang.setText(buku.pengarang());
            txtTahun.setText(String.valueOf(buku.tahunTerbit()));
            txtStok.setText(String.valueOf(buku.stok()));
        } else {
            lblJudulForm.setText("Tambah Buku Baru");
        }
    }

    @FXML
    private void onSimpan() {
        if (!validasiForm()) return;

        String kode = txtKode.getText().trim().toUpperCase();
        String judul = txtJudul.getText().trim();
        String pengarang = txtPengarang.getText().trim();
        int tahun = Integer.parseInt(txtTahun.getText().trim());
        int stok = Integer.parseInt(txtStok.getText().trim());

        PerpusService service = ServiceLocator.get();
        Integer excludeId = bukuEdit == null ? null : bukuEdit.idBuku();

        try {
            if (service.kodeBukuSudahAda(kode, excludeId)) {
                tampilError(txtKode, lblKodeError, "Kode buku sudah digunakan");
                return;
            }
            if (bukuEdit == null) {
                service.tambahBuku(kode, judul, pengarang, tahun, stok);
                service.catatLog(Sesi.idUser(), "TAMBAH_BUKU", kode + " - " + judul);
                AlertHelper.info("Berhasil", "Buku baru berhasil ditambahkan.");
            } else {
                service.ubahBuku(bukuEdit.idBuku(), kode, judul, pengarang, tahun, stok);
                service.catatLog(Sesi.idUser(), "UBAH_BUKU", kode + " - " + judul);
                AlertHelper.info("Berhasil", "Data buku berhasil diperbarui.");
            }
            berhasil = true;
            tutup();
        } catch (SQLException e) {
            ErrorHandler.database("menyimpan data buku", e);
        }
    }

    @FXML
    private void onBatal() {
        tutup();
    }

    private void tutup() {
        ((Stage) txtKode.getScene().getWindow()).close();
    }

    private boolean validasiForm() {
        bersihkanError();
        boolean valid = true;

        if (Validator.kosong(txtKode.getText())) {
            tampilError(txtKode, lblKodeError, "Kode buku wajib diisi");
            valid = false;
        }
        if (Validator.kosong(txtJudul.getText())) {
            tampilError(txtJudul, lblJudulError, "Judul buku wajib diisi");
            valid = false;
        }
        if (Validator.kosong(txtPengarang.getText())) {
            tampilError(txtPengarang, lblPengarangError, "Pengarang wajib diisi");
            valid = false;
        }
        if (!Validator.tahunTerbitValid(txtTahun.getText())) {
            tampilError(txtTahun, lblTahunError, "Masukkan tahun valid (1900 - sekarang)");
            valid = false;
        }
        if (!Validator.stokValid(txtStok.getText())) {
            tampilError(txtStok, lblStokError, "Stok harus angka >= 0");
            valid = false;
        }
        return valid;
    }

    private void tampilError(TextField kolom, Label label, String pesan) {
        label.setText(pesan);
        kolom.setStyle("-fx-border-color: #dc2626; -fx-border-radius: 6;");
    }

    private void bersihkanError() {
        for (Label l : new Label[]{lblKodeError, lblJudulError, lblPengarangError, lblTahunError, lblStokError}) {
            l.setText("");
        }
        for (TextField t : new TextField[]{txtKode, txtJudul, txtPengarang, txtTahun, txtStok}) {
            t.setStyle("");
        }
    }
}
