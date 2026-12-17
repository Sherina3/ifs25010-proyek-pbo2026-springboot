package org.delcom.ifs25010springboot.domain.entity;

import org.delcom.ifs25010springboot.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BangunTest {
    @Test void menghitungSemuaVolume() {
        assertEquals(27, Bangun.KUBUS.volume(3), 0.0001);
        assertEquals(24, Bangun.BALOK.volume(2,3,4), 0.0001);
        assertEquals(Math.PI * 4 * 5, Bangun.TABUNG.volume(2,5), 0.0001);
        assertEquals(Math.PI * 4 * 5 / 3, Bangun.KERUCUT.volume(2,5), 0.0001);
        assertEquals(4 * Math.PI * 8 / 3, Bangun.BOLA.volume(2), 0.0001);
        assertEquals(30, Bangun.PRISMA.volume(3,4,5), 0.0001);
        assertEquals(48, Bangun.LIMAS.volume(6,4), 0.0001);
    }

    @Test void menghitungBangunTambahan() {
        assertEquals(36, Bangun.LIMAS_SEGITIGA.volume(12, 9), 0.0001);
        assertEquals(40 * Math.sqrt(3), Bangun.PRISMA_SEGITIGA_SAMA_SISI.volume(4, 10), 0.0001);
        assertEquals(240, Bangun.PRISMA_SEGIEMPAT.volume(8, 5, 6), 0.0001);
        assertEquals(30 * Math.sqrt(3), Bangun.PRISMA_SEGIENAM.volume(2, 5), 0.0001);
        assertEquals(48 * Math.sqrt(3), Bangun.LIMAS_SEGIENAM.volume(4, 6), 0.0001);
        assertEquals(2 * Math.PI * 216 / 3, Bangun.SETENGAH_BOLA.volume(6), 0.0001);
        assertEquals(Math.PI * 4 * 63 / 3, Bangun.KERUCUT_TERPANCUNG.volume(6, 3, 4), 0.0001);
        assertEquals(180, Bangun.LIMAS_PERSEGI_PANJANG.volume(9, 6, 10), 0.0001);
        assertEquals(18 * Math.sqrt(2), Bangun.TETRAHEDRON.volume(6), 0.0001);
    }

    @Test void menghitungBangunBaru() {
        assertEquals(275.2764, Bangun.PRISMA_SEGILIMA.volume(4, 10), 0.001);
        assertEquals(84, Bangun.LIMAS_TERPANCUNG.volume(6, 3, 4), 0.0001);
        assertEquals(4 * Math.PI * 6 / 3, Bangun.ELIPSOID.volume(3, 2, 1), 0.0001);
        assertEquals(2 * Math.PI * Math.PI * 5 * 4, Bangun.TORUS.volume(5, 2), 0.0001);
        assertEquals(9 * Math.sqrt(2), Bangun.OKTAHEDRON.volume(3), 0.0001);
        assertEquals(Math.PI * 10 * 16, Bangun.TABUNG_BERONGGA.volume(5, 3, 10), 0.0001);
    }

    @Test void setiapBangunPunyaDataTampilan() {
        for (Bangun b : Bangun.values()) {
            assertFalse(b.label.isBlank(), b.name());
            assertFalse(b.kategori.isBlank(), b.name());
            assertFalse(b.ikon.isBlank(), b.name());
            assertFalse(b.rumusVolume.isBlank(), b.name());
            assertTrue(b.ukuran().length > 0, b.name());
            // kolom materi.bangun bertipe VARCHAR(50)
            assertTrue(b.name().length() <= 50, b.name());
        }
    }

    @Test void menolakUkuranTidakLengkapAtauTidakPositif() {
        assertThrows(ValidationException.class, () -> Bangun.KUBUS.volume());
        assertThrows(ValidationException.class, () -> Bangun.BALOK.volume(2,3));
        assertThrows(ValidationException.class, () -> Bangun.BOLA.volume(0));
        assertThrows(ValidationException.class, () -> Bangun.TABUNG.volume(-2,4));
        assertThrows(ValidationException.class, () -> Bangun.KUBUS.volume(Double.NaN));
        assertThrows(ValidationException.class, () -> Bangun.KUBUS.volume(Double.POSITIVE_INFINITY));
    }

    @Test void menolakUkuranYangTidakMasukAkal() {
        // lubang torus / pipa tidak boleh lebih besar dari badan luarnya
        assertThrows(ValidationException.class, () -> Bangun.TORUS.volume(2, 5));
        assertThrows(ValidationException.class, () -> Bangun.TABUNG_BERONGGA.volume(3, 5, 10));
    }
}
