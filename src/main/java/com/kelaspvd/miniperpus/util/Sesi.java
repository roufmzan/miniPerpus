package com.kelaspvd.miniperpus.util;

import com.kelaspvd.miniperpus.model.Akun;

/**
 * Menyimpan identitas pengguna yang sedang login selama aplikasi berjalan.
 */
public class Sesi {

    private static Akun akunAktif;

    public static void mulai(Akun akun) {
        akunAktif = akun;
    }

    public static void akhiri() {
        akunAktif = null;
    }

    public static Akun getAkun() {
        return akunAktif;
    }

    public static Integer idUser() {
        return akunAktif == null ? null : akunAktif.idUser();
    }

    public static boolean isAdmin() {
        return akunAktif != null && "admin".equals(akunAktif.role());
    }

    public static boolean isPetugas() {
        return akunAktif != null && "petugas".equals(akunAktif.role());
    }
}
