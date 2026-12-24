package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.User;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import com.kelaspvd.miniperpus.util.Validator;
import java.sql.SQLException;
import java.util.Objects;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controller halaman Data User (khusus admin) termasuk Reset Password sementara (Tugas 15 No. 5).
 */
public class UserController {

    @FXML private TextField txtNama, txtUsername, txtCari;
    @FXML private ComboBox<String> cmbRole, cmbFilterRole;
    @FXML private Label lblError, lblInfo;
    @FXML private Button btnSimpan, btnUbah, btnResetPw, btnHapus;
    @FXML private TableView<User> tblUser;
    @FXML private TableColumn<User, String> colNama, colUsername, colRole, colStatusPw, colStatusAkun, colLogin;

    private final ObservableList<User> data = FXCollections.observableArrayList();
    private User userTerpilih;

    @FXML
    public void initialize() {
        if (!Sesi.isAdmin()) {
            AlertHelper.peringatan("Akses Ditolak", "Halaman Data User hanya untuk admin.");
            return;
        }

        cmbRole.getItems().setAll("petugas", "admin", "anggota");
        cmbRole.setValue("petugas");
        cmbFilterRole.getItems().setAll("Semua", "admin", "petugas", "anggota");
        cmbFilterRole.setValue("Semua");

        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().namaLengkap()));
        colUsername.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().username()));
        colRole.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().role()));
        colStatusPw.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().wajibGantiPw() ? "Wajib Ganti" : "Sudah Aktif"));
        colStatusAkun.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().terkunci() ? "Terkunci" : "Normal"));
        colLogin.setCellValueFactory(d -> new SimpleStringProperty(
                TanggalUtil.waktuSingkat(d.getValue().loginTerakhir())));

        colRole.setCellFactory(k -> new TableCell<>() {
            @Override
            protected void updateItem(String role, boolean kosong) {
                super.updateItem(role, kosong);
                if (kosong || role == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(role.toUpperCase());
                    switch (role) {
                        case "admin" -> setStyle("-fx-text-fill: #4f46e5; -fx-font-weight: bold;");
                        case "petugas" -> setStyle("-fx-text-fill: #0d9488; -fx-font-weight: bold;");
                        default -> setStyle("-fx-text-fill: #64748b; -fx-font-weight: bold;");
                    }
                }
            }
        });

        colStatusPw.setCellFactory(k -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean kosong) {
                super.updateItem(status, kosong);
                setText(kosong ? null : status);
                setStyle(!kosong && "Wajib Ganti".equals(status)
                        ? "-fx-text-fill: #d97706; -fx-font-weight: bold;"
                        : "-fx-text-fill: #16a34a;");
            }
        });

        colStatusAkun.setCellFactory(k -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean kosong) {
                super.updateItem(status, kosong);
                setText(kosong ? null : status);
                setStyle(!kosong && "Terkunci".equals(status)
                        ? "-fx-text-fill: #dc2626; -fx-font-weight: bold;"
                        : "-fx-text-fill: #475569;");
            }
        });

        tblUser.setItems(data);
        tblUser.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> pilihBaris(baru));
        txtCari.textProperty().addListener((obs, lama, baru) -> muatData());

        perbaruiTombol();
        muatData();
    }

    private void pilihBaris(User u) {
        userTerpilih = u;
        lblError.setText("");
        if (u != null) {
            txtNama.setText(u.namaLengkap());
            txtUsername.setText(u.username());
            cmbRole.setValue(u.role());
        }
        perbaruiTombol();
    }

    private void perbaruiTombol() {
        boolean adaPilihan = userTerpilih != null;
        btnUbah.setDisable(!adaPilihan);
        btnResetPw.setDisable(!adaPilihan);
        btnHapus.setDisable(!adaPilihan);
    }

    @FXML
    private void muatData() {
        try {
            data.setAll(ServiceLocator.get().semuaUser(txtCari.getText(), cmbFilterRole.getValue()));
            lblInfo.setText("Jumlah user: " + data.size());
        } catch (SQLException e) {
            ErrorHandler.database("memuat data user", e);
        }
    }

    @FXML
    private void onResetFilter() {
        txtCari.clear();
        cmbFilterRole.setValue("Semua");
        muatData();
    }

    @FXML
    private void onBersihkan() {
        userTerpilih = null;
        tblUser.getSelectionModel().clearSelection();
        txtNama.clear();
        txtUsername.clear();
        cmbRole.setValue("petugas");
        lblError.setText("");
        perbaruiTombol();
    }

    @FXML
    private void onSimpan() {
        if (!validasiInput(null)) return;

        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String role = cmbRole.getValue();

        PerpusService service = ServiceLocator.get();
        try {
            if (service.usernameSudahAda(username, null)) {
                lblError.setText("Username \"" + username + "\" sudah digunakan.");
                return;
            }
            String sementara = service.tambahUser(nama, username, role);
            service.catatLog(Sesi.idUser(), "TAMBAH_USER", username + " (" + role + ")");
            AlertHelper.infoSalin("User Berhasil Disimpan",
                    "Data user berhasil disimpan. Berikan password sementara berikut kepada user "
                            + "(wajib diganti saat login pertama):",
                    "Username: " + username + "\nPassword sementara: " + sementara);
            onBersihkan();
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("menyimpan data user", e);
        }
    }

    @FXML
    private void onUbah() {
        if (userTerpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih user di tabel terlebih dahulu.");
            return;
        }
        if (!validasiInput(userTerpilih.idUser())) return;

        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String role = cmbRole.getValue();

        PerpusService service = ServiceLocator.get();
        try {
            if (service.usernameSudahAda(username, userTerpilih.idUser())) {
                lblError.setText("Username \"" + username + "\" sudah digunakan.");
                return;
            }
            service.ubahUser(userTerpilih.idUser(), nama, username, role);
            service.catatLog(Sesi.idUser(), "UBAH_USER", username + " (" + role + ")");
            AlertHelper.info("Berhasil", "Data user berhasil diperbarui.");
            onBersihkan();
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("mengubah data user", e);
        }
    }

    /**
     * Tugas 15 No. 5: Tombol Reset Password di Data User membuat password sementara baru
     * dan mengisi wajib_ganti_pw = 1.
     */
    @FXML
    private void onResetPassword() {
        if (userTerpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu user yang password-nya akan direset.");
            return;
        }
        if (!AlertHelper.konfirmasi("Reset password untuk user \"" + userTerpilih.namaLengkap()
                + "\" (" + userTerpilih.username() + ")?\n"
                + "Password lama akan diganti acak dan user wajib menggantinya saat login berikutnya.")) {
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            String sementara = service.resetPasswordUser(userTerpilih.idUser());
            service.catatLog(Sesi.idUser(), "RESET_PASSWORD",
                    "Reset password user " + userTerpilih.username() + " (wajib_ganti_pw = 1)");
            AlertHelper.infoSalin("Reset Password Berhasil",
                    "Password sementara baru telah dibuat (wajib_ganti_pw = 1).\n"
                            + "Berikan password berikut kepada " + userTerpilih.namaLengkap() + ":",
                    "Username: " + userTerpilih.username() + "\nPassword sementara baru: " + sementara);
            onBersihkan();
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("mereset password user", e);
        }
    }

    @FXML
    private void onHapus() {
        if (userTerpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu user yang ingin dihapus.");
            return;
        }
        if (Objects.equals(userTerpilih.idUser(), Sesi.idUser())) {
            AlertHelper.peringatan("Tidak Diizinkan", "Anda tidak dapat menghapus akun yang sedang login.");
            return;
        }
        if (!AlertHelper.konfirmasi("Hapus user \"" + userTerpilih.namaLengkap()
                + "\" (" + userTerpilih.username() + ")?")) {
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            if (!service.hapusUser(userTerpilih.idUser())) {
                AlertHelper.peringatan("Tidak Dapat Dihapus",
                        "User ini masih memiliki riwayat peminjaman atau jadwal kunjungan.");
                return;
            }
            service.catatLog(Sesi.idUser(), "HAPUS_USER", userTerpilih.username());
            AlertHelper.info("Berhasil", "User berhasil dihapus.");
            onBersihkan();
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("menghapus user", e);
        }
    }

    private boolean validasiInput(Integer excludeId) {
        lblError.setText("");
        String nama = txtNama.getText() == null ? "" : txtNama.getText().trim();
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();

        if (Validator.kosong(nama)) {
            lblError.setText("Nama lengkap wajib diisi.");
            return false;
        }
        if (!Validator.usernameValid(username)) {
            lblError.setText("Username minimal 3 karakter (hanya huruf, angka, titik, garis bawah, atau strip).");
            return false;
        }
        if (cmbRole.getValue() == null) {
            lblError.setText("Pilih role pengguna.");
            return false;
        }
        return true;
    }
}
