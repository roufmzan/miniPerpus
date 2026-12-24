package com.kelaspvd.miniperpus.model;

/**
 * Rekap jumlah peminjaman per lokasi/desa dalam satu bulan (Tugas 15 No. 3).
 */
public record LaporanLokasiItem(
        String namaLokasi,
        String desa,
        String kecamatan,
        int jumlahKunjungan,
        int jumlahPeminjaman,
        int sedangDipinjam,
        int sudahKembali,
        long totalDenda
) {
}
