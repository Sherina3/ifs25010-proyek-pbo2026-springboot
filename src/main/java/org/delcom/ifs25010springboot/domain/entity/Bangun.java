package org.delcom.ifs25010springboot.domain.entity;

import org.delcom.ifs25010springboot.domain.exception.ValidationException;

/**
 * Daftar bangun ruang yang didukung GeoLab.
 * Nama konstanta disimpan di database (kolom materi.bangun), jadi nama yang sudah ada
 * tidak boleh diganti. Bangun baru cukup ditambahkan di bagian bawah daftar.
 */
public enum Bangun {

    // ---- Bangun dasar ----
    KUBUS("Kubus", "Prisma", "🧊", "V = s³", "sisi"),
    BALOK("Balok", "Prisma", "📦", "V = p × l × t", "panjang", "lebar", "tinggi"),
    TABUNG("Tabung", "Sisi lengkung", "🥫", "V = π × r² × t", "jari-jari", "tinggi"),
    KERUCUT("Kerucut", "Sisi lengkung", "🍦", "V = ⅓ × π × r² × t", "jari-jari", "tinggi"),
    BOLA("Bola", "Sisi lengkung", "⚽", "V = ⁴⁄₃ × π × r³", "jari-jari"),
    PRISMA("Prisma Segitiga", "Prisma", "🔺", "V = ½ × a × t × T", "alas segitiga", "tinggi segitiga", "tinggi prisma"),
    LIMAS("Limas Segi Empat", "Limas", "🏔️", "V = ⅓ × s² × t", "sisi alas", "tinggi"),

    // ---- Bangun tambahan (versi sebelumnya) ----
    LIMAS_SEGITIGA("Limas Segitiga", "Limas", "⛰️", "V = ⅓ × luas alas × t", "luas alas", "tinggi"),
    PRISMA_SEGITIGA_SAMA_SISI("Prisma Segitiga Sama Sisi", "Prisma", "📐", "V = (√3/4) × s² × T", "sisi alas", "tinggi prisma"),
    PRISMA_SEGIEMPAT("Prisma Segi Empat", "Prisma", "🧱", "V = p × l × T", "panjang alas", "lebar alas", "tinggi prisma"),
    PRISMA_SEGIENAM("Prisma Segi Enam Beraturan", "Prisma", "⬢", "V = (3√3/2) × s² × T", "sisi alas", "tinggi prisma"),
    LIMAS_SEGIENAM("Limas Segi Enam Beraturan", "Limas", "🔷", "V = ⅓ × (3√3/2) × s² × t", "sisi alas", "tinggi"),
    SETENGAH_BOLA("Setengah Bola", "Sisi lengkung", "🥣", "V = ⅔ × π × r³", "jari-jari"),
    KERUCUT_TERPANCUNG("Kerucut Terpancung", "Sisi lengkung", "🏺", "V = ⅓ × π × t × (R² + Rr + r²)", "jari-jari bawah", "jari-jari atas", "tinggi"),
    LIMAS_PERSEGI_PANJANG("Limas Persegi Panjang", "Limas", "🔶", "V = ⅓ × p × l × t", "panjang alas", "lebar alas", "tinggi"),
    TETRAHEDRON("Tetrahedron Beraturan", "Beraturan", "🔻", "V = a³ / (6√2)", "sisi"),

    // ---- Bangun baru ----
    PRISMA_SEGILIMA("Prisma Segi Lima Beraturan", "Prisma", "⬟", "V = ¼ × √(5(5+2√5)) × s² × T", "sisi alas", "tinggi prisma"),
    LIMAS_TERPANCUNG("Limas Terpancung Persegi", "Limas", "🏯", "V = ⅓ × t × (a² + ab + b²)", "sisi alas bawah", "sisi alas atas", "tinggi"),
    ELIPSOID("Elipsoid", "Sisi lengkung", "🥚", "V = ⁴⁄₃ × π × a × b × c", "semi-sumbu a", "semi-sumbu b", "semi-sumbu c"),
    TORUS("Torus (Donat)", "Sisi lengkung", "🍩", "V = 2π² × R × r²", "jari-jari pusat (R)", "jari-jari tabung (r)"),
    OKTAHEDRON("Oktahedron Beraturan", "Beraturan", "💎", "V = (√2/3) × a³", "sisi"),
    TABUNG_BERONGGA("Tabung Berongga", "Sisi lengkung", "🧻", "V = π × t × (R² − r²)", "jari-jari luar (R)", "jari-jari dalam (r)", "tinggi");

    /** Luas pentagon beraturan = LUAS_PENTAGON × s². */
    private static final double LUAS_PENTAGON = Math.sqrt(5 * (5 + 2 * Math.sqrt(5))) / 4;

    public final String label;
    public final String kategori;
    public final String ikon;
    public final String rumusVolume;
    public final String[] ukuran;

    Bangun(String label, String kategori, String ikon, String rumusVolume, String... ukuran) {
        this.label = label;
        this.kategori = kategori;
        this.ikon = ikon;
        this.rumusVolume = rumusVolume;
        this.ukuran = ukuran;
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
