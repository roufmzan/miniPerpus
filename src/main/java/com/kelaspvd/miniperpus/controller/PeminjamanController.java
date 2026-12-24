package com.kelaspvd.miniperpus.controller;

import com.kelaspvd.miniperpus.dao.PeminjamanDAO;
import com.kelaspvd.miniperpus.model.PeminjamanAktif;
import com.kelaspvd.miniperpus.model.Pilihan;
import com.kelaspvd.miniperpus.service.PerpusService;
import com.kelaspvd.miniperpus.service.ServiceLocator;
import com.kelaspvd.miniperpus.util.AlertHelper;
import com.kelaspvd.miniperpus.util.ErrorHandler;
import com.kelaspvd.miniperpus.util.FormatUtil;
import com.kelaspvd.miniperpus.util.Sesi;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Controller transaksi peminjaman dan pengembalian buku beserta perhitungan denda Rp500/hari.
 */
public class PeminjamanController {

    @FXML private ComboBox<Pilihan> cmbKunjungan, cmbAnggota, cmbBuku;
    @FXML private Label lblError, lblInfo;
    @FXML private TableView<PeminjamanAktif> tblPinjam;
    @FXML private TableColumn<PeminjamanAktif, String> colJudul, colPeminjam, colLokasi,
            colPinjam, colTempo, colKet, colDenda;

    private final ObservableList<PeminjamanAktif> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colJudul.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().judul()));
        colPeminjam.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().peminjam()));
        colLokasi.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().lokasi()));
        colPinjam.setCellValueFactory(d -> new SimpleStringProperty(TanggalUtil.singkat(d.getValue().tglPinjam())));
        colTempo.setCellValueFactory(d -> new SimpleStringProperty(TanggalUtil.singkat(d.getValue().jatuhTempo())));
        colKet.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().keterangan()));
        colDenda.setCellValueFactory(d -> new SimpleStringProperty(FormatUtil.rupiah(d.getValue().denda())));

        colKet.setCellFactory(kolom -> new TableCell<>() {
            @Override
            protected void updateItem(String teks, boolean kosong) {
                super.updateItem(teks, kosong);
                setText(kosong ? null : teks);
                setStyle(!kosong && teks != null && teks.startsWith("TERLAMBAT")
                        ? "-fx-text-fill: #dc2626; -fx-font-weight: bold;"
                        : "");
            }
        });

        colDenda.setCellFactory(kolom -> new TableCell<>() {
            @Override
            protected void updateItem(String teks, boolean kosong) {
                super.updateItem(teks, kosong);
                setText(kosong ? null : teks);
                setStyle(!kosong && teks != null && !"Rp0".equals(teks)
                        ? "-fx-text-fill: #dc2626; -fx-font-weight: bold;"
                        : "-fx-text-fill: #475569;");
            }
        });

        tblPinjam.setItems(data);
        muatSemua();
    }

    @FXML
    private void muatSemua() {
        PerpusService service = ServiceLocator.get();
        try {
            cmbKunjungan.getItems().setAll(service.daftarKunjunganAktif());
            cmbAnggota.getItems().setAll(service.daftarAnggotaPilihan());
            cmbBuku.getItems().setAll(service.daftarBukuTersedia());
            data.setAll(service.daftarPeminjamanAktif());

            long terlambat = data.stream().filter(p -> p.sisaHari() < 0).count();
            long totalEstimasiDenda = data.stream().mapToLong(PeminjamanAktif::denda).sum();
            lblInfo.setText("Sedang dipinjam: " + data.size()
                    + " buku  |  Terlambat: " + terlambat
                    + "  |  Total estimasi denda: " + FormatUtil.rupiah(totalEstimasiDenda));
        } catch (SQLException e) {
            ErrorHandler.database("memuat data peminjaman", e);
        }
    }

    @FXML
    private void onPinjamkan() {
        lblError.setText("");
        Pilihan kunjungan = cmbKunjungan.getValue();
        Pilihan anggota = cmbAnggota.getValue();
        Pilihan buku = cmbBuku.getValue();

        if (kunjungan == null || anggota == null || buku == null) {
            lblError.setText("Pilih kunjungan, anggota, dan buku terlebih dahulu.");
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            if (service.jumlahPinjamanAktif(anggota.id()) >= PeminjamanDAO.BATAS_PINJAM) {
                lblError.setText(anggota.teks() + " sudah meminjam "
                        + PeminjamanDAO.BATAS_PINJAM + " buku. Kembalikan dulu salah satunya.");
                return;
            }
            if (!service.pinjamBuku(kunjungan.id(), anggota.id(), buku.id())) {
                lblError.setText("Gagal: stok buku habis atau jadwal tidak berlaku.");
                muatSemua();
                return;
            }
            service.catatLog(Sesi.idUser(), "PINJAM", buku.teks() + " oleh " + anggota.teks());
            AlertHelper.info("Berhasil", "Peminjaman dicatat. Jatuh tempo "
                    + PeminjamanDAO.LAMA_PINJAM_HARI + " hari dari tanggal kunjungan.");
            cmbBuku.setValue(null);
            muatSemua();
        } catch (SQLException e) {
            ErrorHandler.database("mencatat peminjaman", e);
        }
    }

    @FXML
    private void onKembalikan() {
        PeminjamanAktif p = tblPinjam.getSelectionModel().getSelectedItem();
        if (p == null) {
            AlertHelper.peringatan("Perhatian", "Pilih dulu buku yang dikembalikan.");
            return;
        }

        long hariTerlambat = p.hariTerlambat();
        long estimasiDenda = p.denda();
        String infoDenda = hariTerlambat > 0
                ? "\n\nTerlambat: " + hariTerlambat + " hari"
                + "\nDenda keterlambatan (Rp500/hari): " + FormatUtil.rupiah(estimasiDenda)
                : "\n\nDikembalikan tepat waktu (Denda: Rp0)";

        if (!AlertHelper.konfirmasi("Terima pengembalian \"" + p.judul()
                + "\" dari " + p.peminjam() + "?" + infoDenda)) {
            return;
        }

        PerpusService service = ServiceLocator.get();
        try {
            long dendaTersimpan = service.kembalikanBuku(p.idPinjam(), p.idBuku());
            if (dendaTersimpan >= 0) {
                String logKet = p.judul() + " dari " + p.peminjam()
                        + (dendaTersimpan > 0 ? " (Denda: " + FormatUtil.rupiah(dendaTersimpan) + ")" : "");
                service.catatLog(Sesi.idUser(), "KEMBALI", logKet);

                String catatan = dendaTersimpan > 0
                        ? "\nTerlambat " + hariTerlambat + " hari. Denda tersimpan: "
                        + FormatUtil.rupiah(dendaTersimpan)
                        : "\nTepat waktu. Tidak ada denda.";
                AlertHelper.info("Pengembalian Berhasil", "Buku sudah dikembalikan." + catatan);
            }
            muatSemua();
        } catch (SQLException e) {
            ErrorHandler.database("mencatat pengembalian", e);
        }
    }
}
