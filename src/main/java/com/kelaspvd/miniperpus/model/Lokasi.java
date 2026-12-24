package com.kelaspvd.miniperpus.model;

/**
 * Data lokasi titik singgah mobil perpustakaan keliling (Tugas 15 No. 1).
 */
public record Lokasi(
        int idLokasi,
        String namaLokasi,
        String desa,
        String kecamatan,
        String kontak
) {
}
