package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.LaporanItem;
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
import javafx.print.PrinterJob;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

/**
 * Controller halaman Laporan Peminjaman beserta Export CSV dan Cetak.
 */
public class LaporanController {

    @FXML private DatePicker dpDari, dpSampai;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtCari;
    @FXML private Label lblInfo, lblTotalDenda;
    @FXML private TableView<LaporanItem> tblLaporan;
    @FXML private TableColumn<LaporanItem, String> colId, colJudul, colPeminjam, colLokasi,
            colTglPinjam, colJatuhTempo, colTglKembali, colStatus, colDenda;

    private final ObservableList<LaporanItem> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().idPinjam())));
        colJudul.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().judulBuku()));
        colPeminjam.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().peminjam()));
        colLokasi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().lokasi()));
        colTglPinjam.setCellValueFactory(d -> new SimpleStringProperty(TanggalUtil.singkat(d.getValue().tglPinjam())));
        colJatuhTempo.setCellValueFactory(d -> new SimpleStringProperty(TanggalUtil.singkat(d.getValue().jatuhTempo())));
        colTglKembali.setCellValueFactory(d -> new SimpleStringProperty(TanggalUtil.singkat(d.getValue().tglKembali())));
        colStatus.setCellValueFactory(d -> {
            LaporanItem item = d.getValue();
            String tampil = item.terlambatSaatIni() ? "TERLAMBAT" : item.status();
            return new SimpleStringProperty(tampil);
        });
        colDenda.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.rupiah(d.getValue().denda())));

        colStatus.setCellFactory(k -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean kosong) {
                super.updateItem(status, kosong);
                if (kosong || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "TERLAMBAT" -> setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                        case "DIPINJAM" -> setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold;");
                        case "KEMBALI" -> setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });

        cmbStatus.getItems().setAll("Semua", "DIPINJAM", "KEMBALI", "TERLAMBAT");
        cmbStatus.setValue("Semua");
        tblLaporan.setItems(data);
        txtCari.textProperty().addListener((obs, lama, baru) -> muatData());

        muatData();
    }

    @FXML
    private void muatData() {
        try {
            data.setAll(ServiceLocator.get().laporanPeminjaman(
                    dpDari.getValue(), dpSampai.getValue(), cmbStatus.getValue(), txtCari.getText()));

            long dipinjam = data.stream().filter(i -> "DIPINJAM".equals(i.status())).count();
            long kembali = data.stream().filter(i -> "KEMBALI".equals(i.status())).count();
            long totalDenda = data.stream().mapToLong(LaporanItem::denda).sum();

            lblInfo.setText("Total transaksi: " + data.size()
                    + "  |  Dipinjam: " + dipinjam
                    + "  |  Kembali: " + kembali);
            lblTotalDenda.setText("Total Denda Tersimpan: " + FormatUtil.rupiah(totalDenda));
        } catch (SQLException e) {
            ErrorHandler.database("memuat laporan peminjaman", e);
        }
    }

    @FXML
    private void onReset() {
        dpDari.setValue(null);
        dpSampai.setValue(null);
        cmbStatus.setValue("Semua");
        txtCari.clear();
        muatData();
    }

    @FXML
    private void onExportCsv() {
        if (data.isEmpty()) {
            AlertHelper.peringatan("Data Kosong", "Tidak ada data laporan untuk diekspor.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan Peminjaman CSV");
        chooser.setInitialFileName("laporan_peminjaman_" + LocalDate.now() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(tblLaporan.getScene().getWindow());
        if (file == null) return;

        String[] header = {"ID", "Judul Buku", "Peminjam", "Lokasi", "Tgl Pinjam",
                "Jatuh Tempo", "Tgl Kembali", "Status", "Denda (Rp)"};
        List<String[]> rows = new ArrayList<>();
        for (LaporanItem item : data) {
            rows.add(new String[]{
                    String.valueOf(item.idPinjam()),
                    item.judulBuku(),
                    item.peminjam(),
                    item.lokasi(),
                    TanggalUtil.singkat(item.tglPinjam()),
                    TanggalUtil.singkat(item.jatuhTempo()),
                    TanggalUtil.singkat(item.tglKembali()),
                    item.terlambatSaatIni() ? "TERLAMBAT" : item.status(),
                    String.valueOf(item.denda())
            });
        }

        try {
            FormatUtil.tulisCsv(file, header, rows);
            ServiceLocator.get().catatLog(Sesi.idUser(), "EXPORT_LAPORAN", file.getName());
            AlertHelper.info("Berhasil", "Laporan berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            ErrorHandler.umum("mengekspor CSV", e);
        }
    }

    @FXML
    private void onCetak() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            AlertHelper.peringatan("Printer Tidak Tersedia",
                    "Tidak ditemukan printer aktif di perangkat ini. Gunakan Export CSV sebagai alternatif.");
            return;
        }
        if (job.showPrintDialog(tblLaporan.getScene().getWindow())) {
            boolean sukses = job.printPage(tblLaporan);
            if (sukses) {
                job.endJob();
            }
        }
    }
}
