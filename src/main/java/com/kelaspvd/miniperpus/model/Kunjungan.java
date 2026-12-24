package com.kelaspvd.miniperpus.model;

import java.time.LocalDate;

/**
 * Satu baris jadwal kunjungan mobil perpustakaan keliling.
 */
public record Kunjungan(
        int idKunjungan,
        LocalDate tanggal,
        String lokasi,
        String desa,
        String petugas,
        String status
) {
}
