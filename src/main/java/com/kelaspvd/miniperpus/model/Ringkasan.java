package com.kelaspvd.miniperpus.model;

/**
 * Angka-angka ringkasan untuk halaman Beranda.
 */
public record Ringkasan(
        int judulBuku,
        int stokTersedia,
        int dipinjam,
        int terlambat,
        String kunjunganHariIni,
        String kunjunganBerikut
) {
}
