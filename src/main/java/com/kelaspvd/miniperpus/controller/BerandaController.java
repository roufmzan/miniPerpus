package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.Ringkasan;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller halaman Beranda yang menampilkan ringkasan koleksi, peminjaman, dan jadwal hari ini.
 */
public class BerandaController {

    @FXML private Label lblSapaan, lblTanggal;
    @FXML private Label lblJudul, lblStok, lblDipinjam, lblTerlambat;
    @FXML private Label lblHariIni, lblBerikut;

    @FXML
    public void initialize() {
        lblSapaan.setText("Halo, " + Sesi.getAkun().namaLengkap() + "!");
        lblTanggal.setText(TanggalUtil.panjang(LocalDate.now()));
        muatRingkasan();
    }

    @FXML
    private void muatRingkasan() {
        try {
            Ringkasan r = ServiceLocator.get().ambilRingkasan();
            lblJudul.setText(String.valueOf(r.judulBuku()));
            lblStok.setText(String.valueOf(r.stokTersedia()));
            lblDipinjam.setText(String.valueOf(r.dipinjam()));
            lblTerlambat.setText(String.valueOf(r.terlambat()));

            lblTerlambat.setStyle(r.terlambat() > 0
                    ? "-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #dc2626;"
                    : "-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

            lblHariIni.setText(r.kunjunganHariIni());
            lblBerikut.setText(r.kunjunganBerikut());
        } catch (SQLException e) {
            ErrorHandler.database("memuat ringkasan", e);
        }
    }

    @FXML
    private void onCepatPeminjaman() {
        DashboardController.navigasiKe("PEMINJAMAN");
    }

    @FXML
    private void onCepatKunjungan() {
        DashboardController.navigasiKe("KUNJUNGAN");
    }

    @FXML
    private void onCepatAnggota() {
        DashboardController.navigasiKe("ANGGOTA");
    }

    @FXML
    private void onCepatLaporanLokasi() {
        DashboardController.navigasiKe("LAPORAN_LOKASI");
    }
}
