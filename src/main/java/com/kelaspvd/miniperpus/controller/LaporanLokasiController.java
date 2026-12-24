package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.LaporanLokasiItem;
import com.kelaspvd.miniperpus.model.Pilihan;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.FormatUtil;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

/**
 * Controller halaman Laporan Peminjaman per Lokasi / Desa per bulan (Tugas 15 No. 3).
 */
public class LaporanLokasiController {

    @FXML private ComboBox<Pilihan> cmbBulan;
    @FXML private ComboBox<Integer> cmbTahun;
    @FXML private Label lblPeriode, lblJumlahLokasi, lblTotalPinjam, lblDesaTeraktif, lblTotalDenda;
    @FXML private TableView<LaporanLokasiItem> tblLokasiLaporan;
    @FXML private TableColumn<LaporanLokasiItem, String> colNamaLokasi, colDesa, colKecamatan,
            colKunjungan, colPinjam, colDipinjam, colKembali, colDenda;
    @FXML private BarChart<String, Number> chartLokasi;

    private final ObservableList<LaporanLokasiItem> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNamaLokasi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().namaLokasi()));
        colDesa.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().desa()));
        colKecamatan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().kecamatan()));
        colKunjungan.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().jumlahKunjungan())));
        colPinjam.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().jumlahPeminjaman())));
        colDipinjam.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().sedangDipinjam())));
        colKembali.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().sudahKembali())));
        colDenda.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.rupiah(d.getValue().totalDenda())));

        tblLokasiLaporan.setItems(data);

        LocalDate sekarang = LocalDate.now();
        for (int b = 1; b <= 12; b++) {
            Pilihan p = new Pilihan(b, TanggalUtil.namaBulan(b));
            cmbBulan.getItems().add(p);
            if (b == sekarang.getMonthValue()) {
                cmbBulan.setValue(p);
            }
        }

        int tahunIni = sekarang.getYear();
        for (int t = tahunIni - 2; t <= tahunIni + 1; t++) {
            cmbTahun.getItems().add(t);
        }
        cmbTahun.setValue(tahunIni);

        muatLaporan();
    }

    @FXML
    private void muatLaporan() {
        Pilihan bulan = cmbBulan.getValue();
        Integer tahun = cmbTahun.getValue();
        if (bulan == null || tahun == null) return;

        lblPeriode.setText("Periode: " + bulan.teks() + " " + tahun);

        try {
            List<LaporanLokasiItem> hasil = ServiceLocator.get().laporanPerLokasi(bulan.id(), tahun);
            data.setAll(hasil);

            int totalPinjam = hasil.stream().mapToInt(LaporanLokasiItem::jumlahPeminjaman).sum();
            long totalDenda = hasil.stream().mapToLong(LaporanLokasiItem::totalDenda).sum();

            lblJumlahLokasi.setText(String.valueOf(hasil.size()));
            lblTotalPinjam.setText(String.valueOf(totalPinjam));
            lblTotalDenda.setText(FormatUtil.rupiah(totalDenda));

            if (hasil.isEmpty()) {
                lblDesaTeraktif.setText("Belum ada data");
            } else {
                LaporanLokasiItem teratas = hasil.get(0);
                lblDesaTeraktif.setText(teratas.desa() + " (" + teratas.jumlahPeminjaman() + "x)");
            }

            perbaruiGrafik(hasil);
        } catch (SQLException e) {
            ErrorHandler.database("memuat laporan per lokasi", e);
        }
    }

    private void perbaruiGrafik(List<LaporanLokasiItem> hasil) {
        chartLokasi.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (LaporanLokasiItem item : hasil) {
            series.getData().add(new XYChart.Data<>(item.desa(), item.jumlahPeminjaman()));
        }
        chartLokasi.getData().add(series);
    }

    @FXML
    private void onExportCsv() {
        if (data.isEmpty()) {
            AlertHelper.peringatan("Data Kosong", "Belum ada peminjaman pada periode yang dipilih.");
            return;
        }
        Pilihan bulan = cmbBulan.getValue();
        Integer tahun = cmbTahun.getValue();

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan per Lokasi CSV");
        chooser.setInitialFileName("laporan_lokasi_" + bulan.teks().toLowerCase() + "_" + tahun + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(tblLokasiLaporan.getScene().getWindow());
        if (file == null) return;

        String[] header = {"Nama Lokasi", "Desa/Kelurahan", "Kecamatan",
                "Jumlah Kunjungan", "Jumlah Peminjaman", "Masih Dipinjam", "Sudah Kembali", "Total Denda (Rp)"};
        List<String[]> rows = new ArrayList<>();
        for (LaporanLokasiItem item : data) {
            rows.add(new String[]{
                    item.namaLokasi(),
                    item.desa(),
                    item.kecamatan(),
                    String.valueOf(item.jumlahKunjungan()),
                    String.valueOf(item.jumlahPeminjaman()),
                    String.valueOf(item.sedangDipinjam()),
                    String.valueOf(item.sudahKembali()),
                    String.valueOf(item.totalDenda())
            });
        }

        try {
            FormatUtil.tulisCsv(file, header, rows);
            ServiceLocator.get().catatLog(Sesi.idUser(), "EXPORT_LAPORAN_LOKASI", file.getName());
            AlertHelper.info("Berhasil", "Laporan per lokasi berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            ErrorHandler.umum("mengekspor CSV laporan lokasi", e);
        }
    }
}
