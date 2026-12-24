package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.MainApp;
import com.kelaspvd.miniperpus.dao.AuthDAO;
import com.kelaspvd.miniperpus.database.DatabaseConnection;
import com.kelaspvd.miniperpus.model.Akun;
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
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller halaman login dengan validasi aman, penguncian sementara, cek role,
 * dan paksaan ganti password pertama kali.
 */
public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblPesan, lblMode;
    @FXML private Button btnMasuk;
    @FXML private Hyperlink lnkInfoDemo;

    @FXML
    public void initialize() {
        perbaruiIndikatorMode();
    }

    private void perbaruiIndikatorMode() {
        boolean sim = ServiceLocator.isModeSimulasi();
        lblMode.setText(sim ? "Mode Simulasi (Demo Frontend)" : "Mode MySQL Terhubung");
        lblMode.getStyleClass().setAll(sim ? "mode-badge-sim" : "mode-badge-db");
        lnkInfoDemo.setVisible(sim);
        lnkInfoDemo.setManaged(sim);
    }

    @FXML
    private void onMasuk() {
        lblPesan.setStyle("-fx-text-fill: #dc2626;");
        lblPesan.setText("");

        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        // 1) Isian wajib
        if (Validator.kosong(username) || password.isEmpty()) {
            lblPesan.setText("Username dan password wajib diisi.");
            return;
        }

        PerpusService service = ServiceLocator.get();

        try {
            // 2) Cari akun
            Akun akun = service.cariAkun(username);
            if (akun == null) {
                service.catatLog(null, "LOGIN_GAGAL", "Username tidak dikenal: " + username);
                tampilGagal();
                return;
            }

            // 3) Akun sedang dikunci?
            if (akun.terkunci()) {
                lblPesan.setText("Akun dikunci sementara karena terlalu banyak percobaan.\n"
                        + "Coba lagi setelah pukul " + akun.jamBuka() + ".");
                return;
            }

            // 4) Cocokkan password ketikan dengan hash
            if (!PasswordUtil.cocok(password, akun.hashPassword())) {
                boolean kini = service.catatGagal(akun.idUser(), akun.gagalLogin());
                service.catatLog(akun.idUser(), "LOGIN_GAGAL", "Password salah");
                if (kini) {
                    lblPesan.setText("Terlalu banyak percobaan. Akun dikunci "
                            + AuthDAO.MENIT_KUNCI + " menit.");
                } else {
                    tampilGagal();
                }
                return;
            }

            // 5) Aplikasi ini hanya untuk admin dan petugas
            if ("anggota".equals(akun.role())) {
                service.catatLog(akun.idUser(), "LOGIN_DITOLAK", "Role anggota");
                lblPesan.setText("Akun anggota tidak dapat masuk ke aplikasi petugas.");
                return;
            }

            // 6) Berhasil: catat dan simpan ke Sesi (tanpa hash)
            service.catatBerhasil(akun.idUser());
            service.catatLog(akun.idUser(), "LOGIN", "Berhasil masuk");
            Sesi.mulai(akun.tanpaHash());

            // 7) Password lama/sementara wajib diganti dulu
            Stage stage = (Stage) btnMasuk.getScene().getWindow();
            if (akun.wajibGanti() && !GantiPasswordController.tampilkan(stage, true)) {
                Sesi.akhiri();
                lblPesan.setText("Password harus diganti sebelum memakai aplikasi.");
                return;
            }

            // 8) Masuk ke Dashboard
            MainApp.tampilkan(stage, "DashboardView.fxml", "Mini Perpustakaan Keliling");
        } catch (SQLException e) {
            if (!ServiceLocator.isModeSimulasi() && DatabaseConnection.aksesDitolak(e)) {
                bukaKoneksi(DatabaseConnection.jelaskan(e));
            } else {
                ErrorHandler.database("login", e);
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka dashboard", e);
        }
    }

    @FXML
    private void onKoneksi() {
        bukaKoneksi("Isi akun MySQL untuk mode database atau pilih Mode Simulasi.");
    }

    @FXML
    private void onInfoAkunDemo() {
        AlertHelper.info("Akun Simulasi Frontend",
                "Gunakan akun berikut untuk menguji seluruh skenario:\n\n"
                        + "• Admin (akses penuh): admin / admin123\n"
                        + "• Petugas (tanpa menu Admin): siti / siti123\n"
                        + "• Petugas wajib ganti password: budi / budi123\n"
                        + "• Anggota (ditolak login petugas): andi_p / anggota123");
    }

    private void bukaKoneksi(String pesan) {
        try {
            if (KoneksiController.tampilkan(btnMasuk.getScene().getWindow(), pesan)) {
                perbaruiIndikatorMode();
                lblPesan.setStyle("-fx-text-fill: #16a34a;");
                lblPesan.setText(ServiceLocator.isModeSimulasi()
                        ? "Mode Simulasi aktif. Silakan masuk."
                        : "Database terhubung. Silakan masuk.");
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form koneksi", e);
        }
    }

    private void tampilGagal() {
        lblPesan.setText("Username atau password salah.");
        txtPassword.clear();
        txtPassword.requestFocus();
    }
}
