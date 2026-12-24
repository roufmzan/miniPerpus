package com.kelaspvd.miniperpus.model;

/**
 * Data buku perpustakaan keliling.
 */
public record Buku(
        int idBuku,
        String kodeBuku,
        String judul,
        String pengarang,
        int tahunTerbit,
        int stok
) {
}
