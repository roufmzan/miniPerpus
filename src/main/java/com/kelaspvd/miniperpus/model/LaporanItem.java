package com.kelaspvd.miniperpus.model;

import java.time.LocalDate;

/**
 * Baris data laporan transaksi peminjaman dan pengembalian buku.
 */
public record LaporanItem(
        int idPinjam,
        String judulBuku,
        String peminjam,
        String lokasi,
        LocalDate tglPinjam,
        LocalDate jatuhTempo,
        LocalDate tglKembali,
        String status,
        long denda
) {
    public boolean terlambatSaatIni() {
        return "DIPINJAM".equals(status) && jatuhTempo != null && jatuhTempo.isBefore(LocalDate.now());
    }
}
