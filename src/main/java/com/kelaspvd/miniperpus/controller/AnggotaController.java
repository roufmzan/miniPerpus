package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.Anggota;
import com.kelaspvd.miniperpus.model.Lokasi;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.Sesi;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controller halaman Data Anggota khusus warga (role anggota) untuk pendaftaran di lokasi (Tugas 15 No. 7).
 */
public class AnggotaController {

    @FXML private TextField txtCari;
    @FXML private ComboBox<String> cmbFilterLokasi;
    @FXML private Label lblInfo;
    @FXML private TableView<Anggota> tblAnggota;
    @FXML private TableColumn<Anggota, String> colNama, colUsername, colLokasi, colKontak, colAlamat, colPinjam;

    private final ObservableList<Anggota> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().namaLengkap()));
        colUsername.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().username()));
        colLokasi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().lokasiDaftar()));
        colKontak.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().kontak()));
        colAlamat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().alamat()));
        colPinjam.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().pinjamanAktif() + " / 3"));

        colPinjam.setCellFactory(k -> new TableCell<>() {
            @Override
            protected void updateItem(String teks, boolean kosong) {
                super.updateItem(teks, kosong);
                setText(kosong ? null : teks);
                if (!kosong && teks != null && teks.startsWith("3")) {
                    setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #334155; -fx-font-weight: bold;");
                }
            }
        });

        tblAnggota.setItems(data);
        muatFilterLokasi();
        txtCari.textProperty().addListener((obs, lama, baru) -> muatData());

        tblAnggota.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tblAnggota.getSelectionModel().getSelectedItem() != null) {
                onUbah();
            }
        });

        muatData();
    }

    private void muatFilterLokasi() {
        try {
            List<Lokasi> lokasiList = ServiceLocator.get().semuaLokasi(null);
            cmbFilterLokasi.getItems().clear();
            cmbFilterLokasi.getItems().add("Semua Lokasi");
            for (Lokasi l : lokasiList) {
                cmbFilterLokasi.getItems().add(l.namaLokasi());
            }
            cmbFilterLokasi.setValue("Semua Lokasi");
        } catch (SQLException e) {
            ErrorHandler.database("memuat daftar lokasi", e);
        }
    }

    @FXML
    private void muatData() {
        try {
            data.setAll(ServiceLocator.get().semuaAnggota(txtCari.getText(), cmbFilterLokasi.getValue()));
            lblInfo.setText("Total anggota terdaftar: " + data.size() + " warga");
        } catch (SQLException e) {
            ErrorHandler.database("memuat data anggota", e);
        }
    }

    @FXML
    private void onReset() {
        txtCari.clear();
        cmbFilterLokasi.setValue("Semua Lokasi");
        muatData();
    }

    @FXML
    private void onDaftarBaru() {
        try {
            if (AnggotaFormController.tampilkan(tblAnggota.getScene().getWindow(), null)) {
                muatData();
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form pendaftaran anggota", e);
        }
    }

    @FXML
    private void onUbah() {
        Anggota terpilih = tblAnggota.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu anggota di tabel yang ingin diubah.");
            return;
        }
        try {
            if (AnggotaFormController.tampilkan(tblAnggota.getScene().getWindow(), terpilih)) {
                muatData();
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form ubah anggota", e);
        }
    }

    @FXML
    private void onHapus() {
        Anggota terpilih = tblAnggota.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu anggota yang ingin dihapus.");
            return;
        }
        if (!AlertHelper.konfirmasi("Hapus data anggota \"" + terpilih.namaLengkap() + "\"?")) {
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            if (!service.hapusAnggota(terpilih.idUser())) {
                AlertHelper.peringatan("Tidak Dapat Dihapus",
                        "Anggota ini memiliki riwayat peminjaman buku.");
                return;
            }
            service.catatLog(Sesi.idUser(), "HAPUS_ANGGOTA", terpilih.namaLengkap() + " (" + terpilih.username() + ")");
            AlertHelper.info("Berhasil", "Data anggota berhasil dihapus.");
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("menghapus data anggota", e);
        }
    }
}
