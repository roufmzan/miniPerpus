package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.Lokasi;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import java.io.IOException;
import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controller halaman Data Lokasi (Tugas 15 No. 1, khusus admin, pola sama seperti Data Buku).
 */
public class LokasiController {

    @FXML private TextField txtCari;
    @FXML private Label lblInfo;
    @FXML private TableView<Lokasi> tblLokasi;
    @FXML private TableColumn<Lokasi, String> colNama, colDesa, colKecamatan, colKontak;

    private final ObservableList<Lokasi> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (!Sesi.isAdmin()) {
            AlertHelper.peringatan("Akses Ditolak", "Halaman Data Lokasi hanya untuk admin.");
            return;
        }

        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().namaLokasi()));
        colDesa.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().desa()));
        colKecamatan.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().kecamatan()));
        colKontak.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().kontak() == null || d.getValue().kontak().isBlank() ? "-" : d.getValue().kontak()));

        tblLokasi.setItems(data);
        txtCari.textProperty().addListener((obs, lama, baru) -> muatData());

        tblLokasi.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tblLokasi.getSelectionModel().getSelectedItem() != null) {
                onUbah();
            }
        });

        muatData();
    }

    @FXML
    private void muatData() {
        try {
            data.setAll(ServiceLocator.get().semuaLokasi(txtCari.getText()));
            lblInfo.setText("Jumlah lokasi: " + data.size());
        } catch (SQLException e) {
            ErrorHandler.database("memuat data lokasi", e);
        }
    }

    @FXML
    private void onReset() {
        txtCari.clear();
        muatData();
    }

    @FXML
    private void onTambah() {
        try {
            if (LokasiFormController.tampilkan(tblLokasi.getScene().getWindow(), null)) {
                muatData();
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form lokasi", e);
        }
    }

    @FXML
    private void onUbah() {
        Lokasi terpilih = tblLokasi.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu lokasi di tabel yang ingin diubah.");
            return;
        }
        try {
            if (LokasiFormController.tampilkan(tblLokasi.getScene().getWindow(), terpilih)) {
                muatData();
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form ubah lokasi", e);
        }
    }

    @FXML
    private void onHapus() {
        Lokasi terpilih = tblLokasi.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu lokasi yang ingin dihapus.");
            return;
        }
        if (!AlertHelper.konfirmasi("Hapus lokasi \"" + terpilih.namaLokasi() + "\"?")) {
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            if (!service.hapusLokasi(terpilih.idLokasi())) {
                AlertHelper.peringatan("Tidak Dapat Dihapus",
                        "Lokasi ini sudah digunakan pada riwayat jadwal kunjungan.");
                return;
            }
            service.catatLog(Sesi.idUser(), "HAPUS_LOKASI",
                    terpilih.namaLokasi() + " (" + terpilih.desa() + ")");
            AlertHelper.info("Berhasil", "Data lokasi berhasil dihapus.");
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("menghapus lokasi", e);
        }
    }
}
