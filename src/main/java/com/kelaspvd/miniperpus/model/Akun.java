package com.kelaspvd.miniperpus.model;

/**
 * Data akun yang dibutuhkan saat proses login dan penyimpanan sesi aktif.
 */
public record Akun(
        int idUser,
        String namaLengkap,
        String username,
        String role,
        String hashPassword,
        boolean wajibGanti,
        int gagalLogin,
        boolean terkunci,
        String jamBuka
) {
    /**
     * Salinan data akun tanpa hash password untuk disimpan di Sesi selama aplikasi berjalan.
     */
    public Akun tanpaHash() {
        return new Akun(idUser, namaLengkap, username, role, null, wajibGanti, 0, false, null);
    }
}
