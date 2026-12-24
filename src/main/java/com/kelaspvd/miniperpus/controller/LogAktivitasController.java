package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.LogAktivitas;
import com.kelaspvd.miniperpus.service.PerpusService;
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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

/**
 * Controller halaman Log Aktivitas (Tugas 15 No. 2, khusus admin, dengan filter tanggal).
 */
public class LogAktivitasController {

    @FXML private DatePicker dpDari, dpSampai;
    @FXML private ComboBox<String> cmbAksi;
    @FXML private TextField txtCari;
    @FXML private Label lblInfo;
    @FXML private TableView<LogAktivitas> tblLog;
    @FXML private TableColumn<LogAktivitas, String> colWaktu, colUser, colAksi, colKeterangan;

    private final ObservableList<LogAktivitas> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (!Sesi.isAdmin()) {
            AlertHelper.peringatan("Akses Ditolak", "Halaman Log Aktivitas hanya untuk admin.");
            return;
        }

        colWaktu.setCellValueFactory(d -> new SimpleStringProperty(TanggalUtil.waktuSingkat(d.getValue().waktu())));
        colUser.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().userTampil()));
        colAksi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().aksi()));
        colKeterangan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().keterangan()));

        colAksi.setCellFactory(k -> new TableCell<>() {
            @Override
            protected void updateItem(String aksi, boolean kosong) {
                super.updateItem(aksi, kosong);
                if (kosong || aksi == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(aksi);
                    if (aksi.contains("GAGAL") || aksi.contains("DITOLAK") || aksi.contains("HAPUS")
                            || aksi.contains("BATAL")) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else if (aksi.contains("LOGIN") || aksi.contains("PINJAM") || aksi.contains("KEMBALI")
                            || aksi.contains("SELESAI")) {
                        setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    } else if (aksi.contains("PASSWORD")) {
                        setStyle("-fx-text-fill: #4f46e5; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold;");
                    }
                }
            }
        });

        tblLog.setItems(data);
        muatFilterAksi();
        txtCari.textProperty().addListener((obs, lama, baru) -> muatData());
        muatData();
    }

    private void muatFilterAksi() {
        try {
            List<String> aksiList = ServiceLocator.get().daftarAksiLog();
            cmbAksi.getItems().clear();
            cmbAksi.getItems().add("Semua");
            cmbAksi.getItems().addAll(aksiList);
            cmbAksi.setValue("Semua");
        } catch (SQLException e) {
            ErrorHandler.database("memuat daftar aksi log", e);
        }
    }

    @FXML
    private void muatData() {
        PerpusService service = ServiceLocator.get();
        try {
            data.setAll(service.daftarLog(
                    dpDari.getValue(), dpSampai.getValue(), cmbAksi.getValue(), txtCari.getText()));
            lblInfo.setText("Total catatan aktivitas: " + data.size());
        } catch (SQLException e) {
            ErrorHandler.database("memuat log aktivitas", e);
        }
    }

    @FXML
    private void onReset() {
        dpDari.setValue(null);
        dpSampai.setValue(null);
        cmbAksi.setValue("Semua");
        txtCari.clear();
        muatFilterAksi();
        muatData();
    }

    @FXML
    private void onExportCsv() {
        if (data.isEmpty()) {
            AlertHelper.peringatan("Data Kosong", "Tidak ada catatan log untuk diekspor.");
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Log Aktivitas CSV");
        chooser.setInitialFileName("log_aktivitas_" + LocalDate.now() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        File file = chooser.showSaveDialog(tblLog.getScene().getWindow());
        if (file == null) return;

        String[] header = {"Waktu", "User", "Aksi", "Keterangan"};
        List<String[]> rows = new ArrayList<>();
        for (LogAktivitas log : data) {
            rows.add(new String[]{
                    TanggalUtil.waktuSingkat(log.waktu()),
                    log.userTampil(),
                    log.aksi(),
                    log.keterangan()
            });
        }

        try {
            FormatUtil.tulisCsv(file, header, rows);
            AlertHelper.info("Berhasil", "Log aktivitas berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            ErrorHandler.umum("mengekspor CSV log aktivitas", e);
        }
    }
}
