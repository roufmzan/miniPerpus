package com.kelaspvd.miniperpus.model;

/**
 * Satu pilihan di ComboBox: id disimpan untuk query, teks ditampilkan ke pengguna.
 */
public record Pilihan(int id, String teks) {
    @Override
    public String toString() {
        return teks;
    }
}
