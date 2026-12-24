package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.MainApp;
import com.kelaspvd.miniperpus.model.Akun;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import java.io.IOException;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.InputEvent;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controller cangkang utama Dashboard: pengaturan hak akses per role,
 * navigasi antar halaman FXML, dan logout otomatis setelah 10 menit tanpa aktivitas.
 */
public class DashboardController {

    private static final int IDLE_TIMEOUT_MENIT = 10;
    private static DashboardController aktif;

    @FXML private BorderPane rootPane;
    @FXML private Label lblStatus, lblUser, lblRoleBadge, lblMode, lblIdle;
    @FXML private MenuItem menuDataUser, menuDataLokasi, menuLogAktivitas;
    @FXML private Button btnNavBeranda, btnNavKunjungan, btnNavPeminjaman,
            btnNavBuku, btnNavAnggota, btnNavLokasi, btnNavUser,
            btnNavLaporan, btnNavLaporanLokasi, btnNavLog;

    private PauseTransition idleTimer;
    private Timeline hitungMundur;
    private int sisaDetik = IDLE_TIMEOUT_MENIT * 60;
    private Scene sceneTerpasang;
    private final EventHandler<InputEvent> aktivitasHandler = e -> resetIdleTimer();
    private boolean sedangLogout = false;

    @FXML
    public void initialize() {
        aktif = this;
        Akun akun = Sesi.getAkun();
        if (akun == null) {
            return;
        }

        lblUser.setText("Masuk sebagai: " + akun.namaLengkap() + " (" + akun.role() + ")");
        boolean admin = Sesi.isAdmin();

        lblRoleBadge.setText(admin ? "ADMIN" : "PETUGAS");
        lblRoleBadge.getStyleClass().setAll(admin ? "role-pill-admin" : "role-pill-petugas");

        boolean sim = ServiceLocator.isModeSimulasi();
        lblMode.setText(sim ? "Mode Simulasi" : "MySQL Aktif");
        lblMode.getStyleClass().setAll(sim ? "mode-badge-sim" : "mode-badge-db");

        // Hak akses: sembunyikan menu & tombol navigasi khusus admin bagi petugas
        menuDataUser.setVisible(admin);
        menuDataLokasi.setVisible(admin);
        menuLogAktivitas.setVisible(admin);
        aturTombolAdmin(btnNavUser, admin);
        aturTombolAdmin(btnNavLokasi, admin);
        aturTombolAdmin(btnNavLog, admin);

        // Pasang pemantau aktivitas mouse & keyboard untuk auto-logout 10 menit (Tugas 15 No. 6)
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            lepasPemantauIdle(oldScene);
            if (newScene != null) {
                pasangPemantauIdle(newScene);
            }
        });

        muatHalaman("BerandaView.fxml", "Beranda", btnNavBeranda);
    }

    private void aturTombolAdmin(Button btn, boolean tampil) {
        btn.setVisible(tampil);
        btn.setManaged(tampil);
    }

    private void pasangPemantauIdle(Scene scene) {
        sceneTerpasang = scene;
        scene.addEventFilter(MouseEvent.ANY, aktivitasHandler);
        scene.addEventFilter(KeyEvent.ANY, aktivitasHandler);

        idleTimer = new PauseTransition(Duration.minutes(IDLE_TIMEOUT_MENIT));
        idleTimer.setOnFinished(e -> logoutOtomatis());

        hitungMundur = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (sisaDetik > 0) {
                sisaDetik--;
            }
            perbaruiLabelIdle();
        }));
        hitungMundur.setCycleCount(Timeline.INDEFINITE);

        resetIdleTimer();
        hitungMundur.play();
    }

    private void resetIdleTimer() {
        if (idleTimer != null && !sedangLogout) {
            idleTimer.playFromStart();
            sisaDetik = IDLE_TIMEOUT_MENIT * 60;
            perbaruiLabelIdle();
        }
    }

    private void perbaruiLabelIdle() {
        int menit = sisaDetik / 60;
        int detik = sisaDetik % 60;
        lblIdle.setText(String.format("Auto-logout: %02d:%02d", menit, detik));
    }

    private void lepasPemantauIdle(Scene scene) {
        if (idleTimer != null) {
            idleTimer.stop();
        }
        if (hitungMundur != null) {
            hitungMundur.stop();
        }
        if (scene != null) {
            scene.removeEventFilter(MouseEvent.ANY, aktivitasHandler);
            scene.removeEventFilter(KeyEvent.ANY, aktivitasHandler);
        }
    }

    private void logoutOtomatis() {
        if (sedangLogout || Sesi.getAkun() == null) return;
        sedangLogout = true;
        lepasPemantauIdle(sceneTerpasang);
        ServiceLocator.get().catatLog(Sesi.idUser(), "LOGOUT",
                "Logout otomatis setelah 10 menit tanpa aktivitas");
        Sesi.akhiri();

        Platform.runLater(() -> {
            AlertHelper.peringatan("Sesi Berakhir",
                    "Anda otomatis keluar karena tidak ada aktivitas selama 10 menit.");
            kembaliKeLogin();
        });
    }

    private void kembaliKeLogin() {
        try {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            MainApp.tampilkan(stage, "LoginView.fxml", "Login - Mini Perpustakaan Keliling");
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka halaman login", e);
        }
    }

    public static void navigasiKe(String namaMenu) {
        if (aktif == null) return;
        switch (namaMenu) {
            case "BERANDA" -> aktif.onBeranda();
            case "BUKU" -> aktif.onDataBuku();
            case "ANGGOTA" -> aktif.onDataAnggota();
            case "LOKASI" -> aktif.onDataLokasi();
            case "USER" -> aktif.onDataUser();
            case "KUNJUNGAN" -> aktif.onKunjungan();
            case "PEMINJAMAN" -> aktif.onPeminjaman();
            case "LAPORAN" -> aktif.onLaporan();
            case "LAPORAN_LOKASI" -> aktif.onLaporanLokasi();
            case "LOG" -> aktif.onLogAktivitas();
            default -> { }
        }
    }

    private void muatHalaman(String namaFxml, String judul, Button tombolAktif) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(MainApp.FOLDER_VIEW + namaFxml));
            Node halaman = loader.load();
            rootPane.setCenter(halaman);
            lblStatus.setText("Halaman: " + judul);
            tandaiNavigasiAktif(tombolAktif);
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka halaman " + judul, e);
        }
    }

    private void tandaiNavigasiAktif(Button tombolAktif) {
        List<Button> semua = List.of(
                btnNavBeranda, btnNavKunjungan, btnNavPeminjaman,
                btnNavBuku, btnNavAnggota, btnNavLokasi, btnNavUser,
                btnNavLaporan, btnNavLaporanLokasi, btnNavLog
        );
        for (Button btn : semua) {
            btn.getStyleClass().remove("nav-btn-active");
        }
        if (tombolAktif != null && !tombolAktif.getStyleClass().contains("nav-btn-active")) {
            tombolAktif.getStyleClass().add("nav-btn-active");
        }
    }

    @FXML
    private void onBeranda() {
        muatHalaman("BerandaView.fxml", "Beranda", btnNavBeranda);
    }

    @FXML
    private void onDataBuku() {
        muatHalaman("BukuView.fxml", "Data Buku", btnNavBuku);
    }

    @FXML
    private void onDataAnggota() {
        muatHalaman("AnggotaView.fxml", "Data Anggota", btnNavAnggota);
    }

    @FXML
    private void onDataLokasi() {
        if (!Sesi.isAdmin()) {
            AlertHelper.peringatan("Akses ditolak", "Halaman Data Lokasi khusus admin.");
            return;
        }
        muatHalaman("LokasiView.fxml", "Data Lokasi", btnNavLokasi);
    }

    @FXML
    private void onDataUser() {
        if (!Sesi.isAdmin()) {
            AlertHelper.peringatan("Akses ditolak", "Halaman Data User khusus admin.");
            return;
        }
        muatHalaman("UserView.fxml", "Data User", btnNavUser);
    }

    @FXML
    private void onKunjungan() {
        muatHalaman("KunjunganView.fxml", "Jadwal Kunjungan", btnNavKunjungan);
    }

    @FXML
    private void onPeminjaman() {
        muatHalaman("PeminjamanView.fxml", "Peminjaman dan Pengembalian", btnNavPeminjaman);
    }

    @FXML
    private void onLaporan() {
        muatHalaman("LaporanView.fxml", "Laporan Peminjaman", btnNavLaporan);
    }

    @FXML
    private void onLaporanLokasi() {
        muatHalaman("LaporanLokasiView.fxml", "Laporan per Lokasi", btnNavLaporanLokasi);
    }

    @FXML
    private void onLogAktivitas() {
        if (!Sesi.isAdmin()) {
            AlertHelper.peringatan("Akses ditolak", "Halaman Log Aktivitas khusus admin.");
            return;
        }
        muatHalaman("LogAktivitasView.fxml", "Log Aktivitas", btnNavLog);
    }

    @FXML
    private void onGantiPassword() {
        try {
            GantiPasswordController.tampilkan(rootPane.getScene().getWindow(), false);
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form ganti password", e);
        }
    }

    @FXML
    private void onLogout() {
        if (!AlertHelper.konfirmasi("Keluar dari akun ini?")) return;
        sedangLogout = true;
        lepasPemantauIdle(sceneTerpasang);
        ServiceLocator.get().catatLog(Sesi.idUser(), "LOGOUT", "Keluar dari akun");
        Sesi.akhiri();
        kembaliKeLogin();
    }

    @FXML
    private void onTentang() {
        AlertHelper.info("Tentang Aplikasi",
                "Mini Perpustakaan Keliling v2.0\n"
                        + "Mata kuliah Pemrograman Visual (Desktop)\n"
                        + "JavaFX + MySQL (Mendukung Mode Simulasi Frontend)\n\n"
                        + "Fitur: Login BCrypt, Role Access, Jadwal Kunjungan,\n"
                        + "Peminjaman & Denda Rp500/hari, Data Lokasi, Data Anggota,\n"
                        + "Reset Password, Auto-Logout 10 Menit, Laporan & Log Aktivitas.");
    }

    @FXML
    private void onKeluar() {
        if (AlertHelper.konfirmasi("Yakin ingin keluar dari aplikasi?")) {
            sedangLogout = true;
            lepasPemantauIdle(sceneTerpasang);
            ServiceLocator.get().catatLog(Sesi.idUser(), "LOGOUT", "Menutup aplikasi");
            Sesi.akhiri();
            Platform.exit();
        }
    }
}
