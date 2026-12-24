package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.Kunjungan;
import com.kelaspvd.miniperpus.model.Pilihan;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import java.sql.SQLException;
import java.time.LocalDate;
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

/**
 * Controller halaman Jadwal Kunjungan mobil perpustakaan keliling.
 */
public class KunjunganController {

    @FXML private ComboBox<Pilihan> cmbLokasi;
    @FXML private ComboBox<String> cmbFilterStatus;
    @FXML private DatePicker dpTanggal;
    @FXML private Label lblError, lblInfo;
    @FXML private TableView<Kunjungan> tblKunjungan;
    @FXML private TableColumn<Kunjungan, String> colTanggal, colLokasi, colDesa, colPetugas, colStatus;

    private final ObservableList<Kunjungan> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colTanggal.setCellValueFactory(d -> new SimpleStringProperty(TanggalUtil.singkat(d.getValue().tanggal())));
        colLokasi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().lokasi()));
        colDesa.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().desa()));
        colPetugas.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().petugas()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().status()));

        colStatus.setCellFactory(kolom -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean kosong) {
                super.updateItem(status, kosong);
                if (kosong || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "TERJADWAL" -> setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold;");
                        case "SELESAI" -> setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                        case "BATAL" -> setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });

        cmbFilterStatus.getItems().setAll("Semua", "TERJADWAL", "SELESAI", "BATAL");
        cmbFilterStatus.setValue("Semua");
        tblKunjungan.setItems(data);

        try {
            cmbLokasi.getItems().setAll(ServiceLocator.get().daftarLokasiPilihan());
        } catch (SQLException e) {
            ErrorHandler.database("memuat daftar lokasi", e);
        }
        muatData();
    }

    @FXML
    private void onFilterStatus() {
        muatData();
    }

    @FXML
    private void muatData() {
        try {
            data.setAll(ServiceLocator.get().semuaKunjungan(cmbFilterStatus.getValue()));
            lblInfo.setText("Jumlah jadwal: " + data.size());
        } catch (SQLException e) {
            ErrorHandler.database("memuat jadwal kunjungan", e);
        }
    }

    @FXML
    private void onTambah() {
        lblError.setText("");
        Pilihan lokasi = cmbLokasi.getValue();
        LocalDate tanggal = dpTanggal.getValue();

        if (lokasi == null || tanggal == null) {
            lblError.setText("Pilih lokasi dan tanggal kunjungan.");
            return;
        }
        if (tanggal.isBefore(LocalDate.now())) {
            lblError.setText("Tanggal tidak boleh yang sudah lewat.");
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            if (service.kunjunganSudahAda(lokasi.id(), tanggal)) {
                lblError.setText("Lokasi ini sudah dijadwalkan pada tanggal tersebut.");
                return;
            }
            service.tambahKunjungan(lokasi.id(), tanggal, Sesi.idUser());
            service.catatLog(Sesi.idUser(), "TAMBAH_JADWAL",
                    lokasi.teks() + " " + TanggalUtil.singkat(tanggal));
            AlertHelper.info("Berhasil", "Jadwal kunjungan ditambahkan.");
            cmbLokasi.setValue(null);
            dpTanggal.setValue(null);
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("menambah jadwal", e);
        }
    }

    @FXML
    private void onSelesai() {
        ubahStatus("SELESAI", "Tandai kunjungan ini sudah SELESAI?");
    }

    @FXML
    private void onBatal() {
        ubahStatus("BATAL", "Batalkan kunjungan ini?");
    }

    private void ubahStatus(String statusBaru, String tanya) {
        Kunjungan k = tblKunjungan.getSelectionModel().getSelectedItem();
        if (k == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu jadwal di tabel.");
            return;
        }
        if (!"TERJADWAL".equals(k.status())) {
            AlertHelper.peringatan("Perhatian", "Hanya jadwal TERJADWAL yang bisa diubah.");
            return;
        }
        if (!AlertHelper.konfirmasi(tanya)) return;

        PerpusService service = ServiceLocator.get();
        try {
            service.ubahStatusKunjungan(k.idKunjungan(), statusBaru);
            service.catatLog(Sesi.idUser(), "JADWAL_" + statusBaru,
                    k.lokasi() + " " + TanggalUtil.singkat(k.tanggal()));
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("mengubah status jadwal", e);
        }
    }
}
