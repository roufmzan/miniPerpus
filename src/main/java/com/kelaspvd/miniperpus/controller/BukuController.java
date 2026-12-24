package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.model.Buku;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controller halaman Data Buku (pencarian dan CRUD via dialog form).
 */
public class BukuController {

    @FXML private TextField txtCari;
    @FXML private Label lblInfo;
    @FXML private TableView<Buku> tblBuku;
    @FXML private TableColumn<Buku, String> colKode, colJudul, colPengarang, colTahun, colStok;

    private final ObservableList<Buku> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().kodeBuku()));
        colJudul.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().judul()));
        colPengarang.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().pengarang()));
        colTahun.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().tahunTerbit())));
        colStok.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().stok())));

        colStok.setCellFactory(kolom -> new TableCell<>() {
            @Override
            protected void updateItem(String teks, boolean kosong) {
                super.updateItem(teks, kosong);
                setText(kosong ? null : teks);
                if (!kosong && teks != null) {
                    int stok = Integer.parseInt(teks);
                    if (stok == 0) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else if (stok <= 2) {
                        setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    }
                } else {
                    setStyle("");
                }
            }
        });

        tblBuku.setItems(data);
        txtCari.textProperty().addListener((obs, lama, baru) -> muatData());

        tblBuku.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tblBuku.getSelectionModel().getSelectedItem() != null) {
                onUbah();
            }
        });

        muatData();
    }

    @FXML
    private void muatData() {
        try {
            data.setAll(ServiceLocator.get().semuaBuku(txtCari.getText()));
            int totalStok = data.stream().mapToInt(Buku::stok).sum();
            lblInfo.setText("Jumlah judul: " + data.size() + "  |  Total eksemplar: " + totalStok);
        } catch (SQLException e) {
            ErrorHandler.database("memuat data buku", e);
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
            if (BukuFormController.tampilkan(tblBuku.getScene().getWindow(), null)) {
                muatData();
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form buku", e);
        }
    }

    @FXML
    private void onUbah() {
        Buku terpilih = tblBuku.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu buku di tabel yang ingin diubah.");
            return;
        }
        try {
            if (BukuFormController.tampilkan(tblBuku.getScene().getWindow(), terpilih)) {
                muatData();
            }
        } catch (IOException | IllegalStateException e) {
            ErrorHandler.umum("membuka form ubah buku", e);
        }
    }

    @FXML
    private void onHapus() {
        Buku terpilih = tblBuku.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu buku yang ingin dihapus.");
            return;
        }
        if (!AlertHelper.konfirmasi("Hapus buku \"" + terpilih.judul() + "\" (" + terpilih.kodeBuku() + ")?")) {
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            if (!service.hapusBuku(terpilih.idBuku())) {
                AlertHelper.peringatan("Tidak Dapat Dihapus",
                        "Buku ini masih memiliki transaksi peminjaman aktif.");
                return;
            }
            service.catatLog(Sesi.idUser(), "HAPUS_BUKU",
                    terpilih.kodeBuku() + " - " + terpilih.judul());
            AlertHelper.info("Berhasil", "Data buku berhasil dihapus.");
            muatData();
        } catch (SQLException e) {
            ErrorHandler.database("menghapus buku", e);
        }
    }
}
