package org.delcom.ifs25010springboot.domain.entity;

import org.delcom.ifs25010springboot.domain.exception.ValidationException;

/**
 * Daftar bangun ruang yang didukung GeoLab.
 * Nama konstanta disimpan di database (kolom materi.bangun), jadi nama yang sudah ada
 * tidak boleh diganti. Bangun baru cukup ditambahkan di bagian bawah daftar.
 */
public enum Bangun {

    // ---- Bangun dasar ----
    KUBUS("Kubus", K.PRISMA, "🧊", "V = s³", "sisi"),
    BALOK("Balok", K.PRISMA, "📦", "V = p × l × t", "panjang", "lebar", K.TINGGI),
    TABUNG("Tabung", K.SISI_LENGKUNG, "🥫", "V = π × r² × t", K.JARI_JARI, K.TINGGI),
    KERUCUT("Kerucut", K.SISI_LENGKUNG, "🍦", "V = ⅓ × π × r² × t", K.JARI_JARI, K.TINGGI),
    BOLA("Bola", K.SISI_LENGKUNG, "⚽", "V = ⁴⁄₃ × π × r³", K.JARI_JARI),
    PRISMA("Prisma Segitiga", K.PRISMA, "🔺", "V = ½ × a × t × T", "alas segitiga", "tinggi segitiga", K.TINGGI_PRISMA),
    LIMAS("Limas Segi Empat", K.LIMAS, "🏔️", "V = ⅓ × s² × t", K.SISI_ALAS, K.TINGGI),

    // ---- Bangun tambahan (versi sebelumnya) ----
    LIMAS_SEGITIGA("Limas Segitiga", K.LIMAS, "⛰️", "V = ⅓ × luas alas × t", "luas alas", K.TINGGI),
    PRISMA_SEGITIGA_SAMA_SISI("Prisma Segitiga Sama Sisi", K.PRISMA, "📐", "V = (√3/4) × s² × T", K.SISI_ALAS, K.TINGGI_PRISMA),
    PRISMA_SEGIEMPAT("Prisma Segi Empat", K.PRISMA, "🧱", "V = p × l × T", "panjang alas", "lebar alas", K.TINGGI_PRISMA),
    PRISMA_SEGIENAM("Prisma Segi Enam Beraturan", K.PRISMA, "⬢", "V = (3√3/2) × s² × T", K.SISI_ALAS, K.TINGGI_PRISMA),
    LIMAS_SEGIENAM("Limas Segi Enam Beraturan", K.LIMAS, "🔷", "V = ⅓ × (3√3/2) × s² × t", K.SISI_ALAS, K.TINGGI),
    SETENGAH_BOLA("Setengah Bola", K.SISI_LENGKUNG, "🥣", "V = ⅔ × π × r³", K.JARI_JARI),
    KERUCUT_TERPANCUNG("Kerucut Terpancung", K.SISI_LENGKUNG, "🏺", "V = ⅓ × π × t × (R² + Rr + r²)", "jari-jari bawah", "jari-jari atas", K.TINGGI),
    LIMAS_PERSEGI_PANJANG("Limas Persegi Panjang", K.LIMAS, "🔶", "V = ⅓ × p × l × t", "panjang alas", "lebar alas", K.TINGGI),
    TETRAHEDRON("Tetrahedron Beraturan", "Beraturan", "🔻", "V = a³ / (6√2)", "sisi"),

    // ---- Bangun baru ----
    PRISMA_SEGILIMA("Prisma Segi Lima Beraturan", K.PRISMA, "⬟", "V = ¼ × √(5(5+2√5)) × s² × T", K.SISI_ALAS, K.TINGGI_PRISMA),
    LIMAS_TERPANCUNG("Limas Terpancung Persegi", K.LIMAS, "🏯", "V = ⅓ × t × (a² + ab + b²)", "sisi alas bawah", "sisi alas atas", K.TINGGI),
    ELIPSOID("Elipsoid", K.SISI_LENGKUNG, "🥚", "V = ⁴⁄₃ × π × a × b × c", "semi-sumbu a", "semi-sumbu b", "semi-sumbu c"),
    TORUS("Torus (Donat)", K.SISI_LENGKUNG, "🍩", "V = 2π² × R × r²", "jari-jari pusat (R)", "jari-jari tabung (r)"),
    OKTAHEDRON("Oktahedron Beraturan", "Beraturan", "💎", "V = (√2/3) × a³", "sisi"),
    TABUNG_BERONGGA("Tabung Berongga", K.SISI_LENGKUNG, "🧻", "V = π × t × (R² − r²)", "jari-jari luar (R)", "jari-jari dalam (r)", K.TINGGI);

    /** Teks yang dipakai berulang pada daftar konstanta di atas. */
    private static final class K {
        private K() { }
        static final String PRISMA = "Prisma";
        static final String TINGGI = "tinggi";
        static final String JARI_JARI = "jari-jari";
        static final String SISI_LENGKUNG = "Sisi lengkung";
        static final String TINGGI_PRISMA = "tinggi prisma";
        static final String LIMAS = "Limas";
        static final String SISI_ALAS = "sisi alas";
    }

    /** Luas pentagon beraturan = LUAS_PENTAGON × s². */
    private static final double LUAS_PENTAGON = Math.sqrt(5 * (5 + 2 * Math.sqrt(5))) / 4;

    public final String label;
    public final String kategori;
    public final String ikon;
    public final String rumusVolume;
    private final String[] ukuran;

    Bangun(String label, String kategori, String ikon, String rumusVolume, String... ukuran) {
        this.label = label;
        this.kategori = kategori;
        this.ikon = ikon;
        this.rumusVolume = rumusVolume;
        this.ukuran = ukuran;
    }

    /** Nama ukuran yang harus diisi (salinan, aman dari perubahan dari luar). */
    public String[] ukuran() {
        return ukuran.clone();
    }

    public double volume(double... u) {

        if (u.length != ukuran.length) {
            throw new ValidationException("Ukuran belum lengkap");
        }

        for (double x : u) {
            if (!Double.isFinite(x) || x <= 0) {
                throw new ValidationException("Ukuran harus lebih dari 0");
            }
        }

        if (this == TORUS && u[1] >= u[0]) {
            throw new ValidationException("Jari-jari tabung (r) harus lebih kecil dari jari-jari pusat (R)");
        }
        if (this == TABUNG_BERONGGA && u[1] >= u[0]) {
            throw new ValidationException("Jari-jari dalam harus lebih kecil dari jari-jari luar");
        }

        return switch (this) {

            case KUBUS ->
                    u[0] * u[0] * u[0];

            case BALOK ->
                    u[0] * u[1] * u[2];

            case TABUNG ->
                    Math.PI * u[0] * u[0] * u[1];

            case KERUCUT ->
                    Math.PI * u[0] * u[0] * u[1] / 3;

            case BOLA ->
                    4 * Math.PI * Math.pow(u[0], 3) / 3;

            case PRISMA ->
                    u[0] * u[1] * u[2] / 2;

            case LIMAS ->
                    u[0] * u[0] * u[1] / 3;

            case LIMAS_SEGITIGA ->
                    u[0] * u[1] / 3;

            case PRISMA_SEGITIGA_SAMA_SISI ->
                    (Math.sqrt(3) / 4) * u[0] * u[0] * u[1];

            case PRISMA_SEGIEMPAT ->
                    u[0] * u[1] * u[2];

            case PRISMA_SEGIENAM ->
                    (3 * Math.sqrt(3) / 2) * u[0] * u[0] * u[1];

            case LIMAS_SEGIENAM ->
                    (3 * Math.sqrt(3) / 2) * u[0] * u[0] * u[1] / 3;

            case SETENGAH_BOLA ->
                    2 * Math.PI * Math.pow(u[0], 3) / 3;

            case KERUCUT_TERPANCUNG ->
                    Math.PI * u[2] *
                    (u[0] * u[0] + u[0] * u[1] + u[1] * u[1]) / 3;

            case LIMAS_PERSEGI_PANJANG ->
                    u[0] * u[1] * u[2] / 3;

            case TETRAHEDRON ->
                    Math.pow(u[0], 3) / (6 * Math.sqrt(2));

            case PRISMA_SEGILIMA ->
                    LUAS_PENTAGON * u[0] * u[0] * u[1];

            case LIMAS_TERPANCUNG ->
                    u[2] * (u[0] * u[0] + u[0] * u[1] + u[1] * u[1]) / 3;

            case ELIPSOID ->
                    4 * Math.PI * u[0] * u[1] * u[2] / 3;

            case TORUS ->
                    2 * Math.PI * Math.PI * u[0] * u[1] * u[1];

            case OKTAHEDRON ->
                    Math.sqrt(2) * Math.pow(u[0], 3) / 3;

            case TABUNG_BERONGGA ->
                    Math.PI * u[2] * (u[0] * u[0] - u[1] * u[1]);
        };
    }
}
