package com.kelaspvd.miniperpus.model;

import java.time.LocalDateTime;

/**
 * Data akun pengguna sistem untuk halaman Data User (khusus admin).
 */
public record User(
        int idUser,
        String namaLengkap,
        String username,
        String role,
        boolean wajibGantiPw,
        boolean terkunci,
        LocalDateTime loginTerakhir
) {
}
