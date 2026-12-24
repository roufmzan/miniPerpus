package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.MainApp;
import com.kelaspvd.miniperpus.model.Anggota;
import com.kelaspvd.miniperpus.model.Lokasi;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.Validator;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Dialog modal pendaftaran atau pembaruan data warga (role anggota) di lokasi layanan.
 */
public class AnggotaFormController {

    @FXML private Label lblJudulForm;
    @FXML private TextField txtNama, txtUsername, txtKontak, txtAlamat;
    @FXML private ComboBox<String> cmbLokasi;
    @FXML private Label lblNamaError, lblUsernameError, lblLokasiError;

    private Anggota anggotaEdit;
    private boolean berhasil = false;

    public static boolean tampilkan(Window pemilik, Anggota anggota) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource(MainApp.FOLDER_VIEW + "AnggotaFormView.fxml"));
        Parent root = loader.load();
        AnggotaFormController form = loader.getController();
        form.muatLokasi();
        form.isiData(anggota);

        Stage dialog = new Stage();
        dialog.setTitle(anggota == null ? "Pendaftaran Anggota Baru" : "Ubah Data Anggota");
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

    private void muatLokasi() {
        try {
            for (Lokasi l : ServiceLocator.get().semuaLokasi(null)) {
                cmbLokasi.getItems().add(l.namaLokasi());
            }
        } catch (SQLException e) {
            ErrorHandler.database("memuat daftar lokasi", e);
        }
    }

    private void isiData(Anggota anggota) {
        this.anggotaEdit = anggota;
        if (anggota != null) {
            lblJudulForm.setText("Ubah Data Anggota");
            txtNama.setText(anggota.namaLengkap());
            txtUsername.setText(anggota.username());
            if (anggota.lokasiDaftar() != null && !"-".equals(anggota.lokasiDaftar())) {
                if (!cmbLokasi.getItems().contains(anggota.lokasiDaftar())) {
                    cmbLokasi.getItems().add(anggota.lokasiDaftar());
                }
                cmbLokasi.setValue(anggota.lokasiDaftar());
            }
            txtKontak.setText("-".equals(anggota.kontak()) ? "" : anggota.kontak());
            txtAlamat.setText("-".equals(anggota.alamat()) ? "" : anggota.alamat());
        } else {
            lblJudulForm.setText("Pendaftaran Anggota Baru di Lokasi");
            if (!cmbLokasi.getItems().isEmpty()) {
                cmbLokasi.setValue(cmbLokasi.getItems().get(0));
            }
        }
    }

    @FXML
    private void onBuatUsername() {
        String nama = txtNama.getText() == null ? "" : txtNama.getText().trim().toLowerCase(Locale.ROOT);
        if (nama.isEmpty()) {
            lblUsernameError.setText("Isi dulu nama lengkap untuk membuat username otomatis");
            return;
        }
        String bersih = nama.replaceAll("[^a-z0-9\\s]", "").trim().replaceAll("\\s+", "_");
        if (bersih.length() > 16) {
            bersih = bersih.substring(0, 16);
        }
        txtUsername.setText(bersih);
        lblUsernameError.setText("");
    }

    @FXML
    private void onSimpan() {
        if (!validasiForm()) return;

        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String lokasi = cmbLokasi.getValue();
        String kontak = txtKontak.getText() == null ? "-" : txtKontak.getText().trim();
        String alamat = txtAlamat.getText() == null ? "-" : txtAlamat.getText().trim();
        if (kontak.isEmpty()) kontak = "-";
        if (alamat.isEmpty()) alamat = "-";

        PerpusService service = ServiceLocator.get();
        Integer excludeId = anggotaEdit == null ? null : anggotaEdit.idUser();

        try {
            if (service.usernameSudahAda(username, excludeId)) {
                tampilError(txtUsername, lblUsernameError, "Username sudah terdaftar");
                return;
            }
            if (anggotaEdit == null) {
                String sementara = service.daftarAnggotaBaru(nama, username, lokasi, kontak, alamat);
                service.catatLog(Sesi.idUser(), "DAFTAR_ANGGOTA",
                        nama + " (" + username + ") di " + lokasi);
                AlertHelper.infoSalin("Pendaftaran Berhasil",
                        "Warga berhasil didaftarkan sebagai anggota di " + lokasi + ".\n"
                                + "Nomor/akun dapat langsung dipakai untuk peminjaman:",
                        "Nama: " + nama + "\nUsername: " + username + "\nKode akun awal: " + sementara);
            } else {
                service.ubahAnggota(anggotaEdit.idUser(), nama, username, lokasi, kontak, alamat);
                service.catatLog(Sesi.idUser(), "UBAH_ANGGOTA",
                        nama + " (" + username + ") - " + lokasi);
                AlertHelper.info("Berhasil", "Data anggota berhasil diperbarui.");
            }
            berhasil = true;
            tutup();
        } catch (SQLException e) {
            ErrorHandler.database("menyimpan data anggota", e);
        }
    }

    @FXML
    private void onBatal() {
        tutup();
    }

    private void tutup() {
        ((Stage) txtNama.getScene().getWindow()).close();
    }

    private boolean validasiForm() {
        bersihkanError();
        boolean valid = true;

        if (Validator.kosong(txtNama.getText())) {
            tampilError(txtNama, lblNamaError, "Nama lengkap wajib diisi");
            valid = false;
        }
        if (!Validator.usernameValid(txtUsername.getText() == null ? "" : txtUsername.getText().trim())) {
            tampilError(txtUsername, lblUsernameError, "Username min. 3 karakter (huruf/angka/underscore)");
            valid = false;
        }
        if (cmbLokasi.getValue() == null || cmbLokasi.getValue().isBlank()) {
            tampilError(cmbLokasi, lblLokasiError, "Pilih lokasi pendaftaran");
            valid = false;
        }
        return valid;
    }

    private void tampilError(Control kolom, Label label, String pesan) {
        label.setText(pesan);
        kolom.setStyle("-fx-border-color: #dc2626; -fx-border-radius: 6;");
    }

    private void bersihkanError() {
        for (Label l : new Label[]{lblNamaError, lblUsernameError, lblLokasiError}) {
            l.setText("");
        }
        for (Control c : new Control[]{txtNama, txtUsername, cmbLokasi}) {
            c.setStyle("");
        }
    }
}
