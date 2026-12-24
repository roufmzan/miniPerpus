package com.kelaspvd.miniperpus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kelaspvd.miniperpus.util.FormatUtil;
import com.kelaspvd.miniperpus.util.PasswordUtil;
import com.kelaspvd.miniperpus.util.TanggalUtil;
import com.kelaspvd.miniperpus.util.Validator;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PasswordAndValidatorTest {

    @Test
    void hashDanVerifikasiPasswordBerfungsiBenar() {
        String hash = PasswordUtil.hash("Keliling2026");
        assertTrue(PasswordUtil.sudahHash(hash));
        assertTrue(PasswordUtil.cocok("Keliling2026", hash));
        assertFalse(PasswordUtil.cocok("Salah123", hash));
        assertFalse(PasswordUtil.sudahHash("admin123"));
        assertFalse(PasswordUtil.cocok("admin123", "admin123"));
    }

    @Test
    void passwordSementaraMemilikiDelapanKarakter() {
        String pw = PasswordUtil.buatSementara();
        assertEquals(8, pw.length());
    }

    @Test
    void validasiPasswordKuatDanInputLain() {
        assertFalse(Validator.passwordKuat("abcdefgh"));
        assertFalse(Validator.passwordKuat("12345678"));
        assertFalse(Validator.passwordKuat("abc 1234"));
        assertFalse(Validator.passwordKuat("abc123"));
        assertTrue(Validator.passwordKuat("Keliling2026"));

        assertTrue(Validator.kosong("   "));
        assertFalse(Validator.kosong("Buku"));
        assertTrue(Validator.tahunTerbitValid("2024"));
        assertFalse(Validator.tahunTerbitValid("1800"));
        assertTrue(Validator.stokValid("0"));
        assertFalse(Validator.stokValid("-1"));
    }

    @Test
    void formatTanggalDanRupiahIndonesia() {
        LocalDate tgl = LocalDate.of(2026, 12, 15);
        assertEquals("Selasa, 15 Desember 2026", TanggalUtil.panjang(tgl));
        assertEquals("15-12-2026", TanggalUtil.singkat(tgl));
        assertEquals("Rp1.500", FormatUtil.rupiah(1500));
    }
}
