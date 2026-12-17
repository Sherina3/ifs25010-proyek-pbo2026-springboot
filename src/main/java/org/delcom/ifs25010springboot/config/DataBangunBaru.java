package org.delcom.ifs25010springboot.config;

import static org.delcom.ifs25010springboot.config.DataAwal.s;

import java.util.List;
import org.delcom.ifs25010springboot.config.DataAwal.Contoh;
import org.delcom.ifs25010springboot.domain.entity.Bangun;

/**
 * Materi dan soal untuk bangun ruang tambahan. Diisi otomatis oleh DataAwal;
 * materi yang judulnya sudah ada di database dilewati, sehingga data lama aman.
 */
final class DataBangunBaru {
    private static final String V_36_CM3 = "36 cm³";
    private static final String V_180_CM3 = "180 cm³";
    private static final String V_60_CM3 = "60 cm³";
    private static final String LINGKARAN = "lingkaran";

    private DataBangunBaru() { }

    static List<Contoh> daftar() {
        return List.of(
            new Contoh(Bangun.LIMAS_SEGITIGA, "Volume Limas Segitiga",
                "Limas segitiga beralas segitiga dan memiliki 3 sisi tegak berbentuk segitiga. Jumlah sisinya 4, rusuknya 6, dan titik sudutnya 4.\nVolume: V = 1/3 × luas alas × tinggi\nContoh: alas segitiga dengan a = 6 cm dan t = 4 cm (luas alas 12 cm²), tinggi limas 9 cm. Volume = 1/3 × 12 × 9 = 36 cm³.",
                "limas-segitiga.png", List.of(
                    s("Limas segitiga dengan luas alas 12 cm² dan tinggi 9 cm memiliki volume ...", "18 cm³", V_36_CM3, "54 cm³", "108 cm³", "B"),
                    s("Banyak rusuk pada limas segitiga adalah ...", "3", "4", "6", "9", "C"),
                    s("Rumus volume limas segitiga adalah ...", "luas alas × tinggi", "1/3 × luas alas × tinggi", "1/2 × luas alas × tinggi", "3 × luas alas × tinggi", "B"))),

            new Contoh(Bangun.PRISMA_SEGITIGA_SAMA_SISI, "Volume Prisma Segitiga Sama Sisi",
                "Alas prisma ini berupa segitiga sama sisi dengan sisi s. Luas alasnya (√3/4) × s².\nVolume: V = (√3/4) × s² × T, dengan T adalah tinggi prisma.\nContoh: s = 4 cm dan T = 10 cm. Luas alas = 4√3 cm², sehingga volume = 40√3 ≈ 69,28 cm³.",
                "prisma-segitiga-sama-sisi.png", List.of(
                    s("Luas alas segitiga sama sisi dengan sisi 6 cm adalah ...", "9√3 cm²", "6√3 cm²", "18 cm²", "36√3 cm²", "A"),
                    s("Volume prisma segitiga sama sisi dengan s = 2 cm dan T = 5 cm adalah ...", "5√3 cm³", "10√3 cm³", "20√3 cm³", "5 cm³", "A"),
                    s("Banyak sisi pada prisma segitiga sama sisi adalah ...", "3", "4", "5", "6", "C"))),

            new Contoh(Bangun.PRISMA_SEGIEMPAT, "Volume Prisma Segi Empat",
                "Prisma segi empat beralas persegi panjang dan memiliki 6 sisi, 12 rusuk, serta 8 titik sudut. Bentuknya sama dengan balok jika sisi tegaknya tegak lurus terhadap alas.\nVolume: V = luas alas × T = p × l × T\nContoh: p = 8 cm, l = 5 cm, T = 6 cm. Volume = 8 × 5 × 6 = 240 cm³.",
                "prisma-segiempat.png", List.of(
                    s("Prisma beralas persegi panjang 8 cm × 5 cm dan tinggi 6 cm memiliki volume ...", "120 cm³", "240 cm³", V_180_CM3, "480 cm³", "B"),
                    s("Jika luas alas prisma 30 cm² dan tingginya 7 cm, volumenya adalah ...", "37 cm³", "150 cm³", "210 cm³", "420 cm³", "C"),
                    s("Banyak titik sudut pada prisma segi empat adalah ...", "4", "6", "8", "12", "C"))),

            new Contoh(Bangun.PRISMA_SEGIENAM, "Volume Prisma Segi Enam Beraturan",
                "Alas prisma ini berupa segi enam beraturan dengan sisi s. Segi enam beraturan tersusun dari 6 segitiga sama sisi, sehingga luas alasnya (3√3/2) × s². Prisma segi enam memiliki 8 sisi, 18 rusuk, dan 12 titik sudut.\nVolume: V = (3√3/2) × s² × T\nContoh: s = 2 cm dan T = 5 cm. Luas alas = 6√3 cm², volume = 30√3 ≈ 51,96 cm³.",
                "prisma-segienam.png", List.of(
                    s("Segi enam beraturan tersusun dari ... segitiga sama sisi.", "4", "5", "6", "8", "C"),
                    s("Banyak rusuk pada prisma segi enam adalah ...", "12", "16", "18", "24", "C"),
                    s("Luas alas segi enam beraturan dengan sisi 2 cm adalah ...", "2√3 cm²", "4√3 cm²", "6√3 cm²", "12√3 cm²", "C"))),

            new Contoh(Bangun.LIMAS_SEGIENAM, "Volume Limas Segi Enam Beraturan",
                "Limas segi enam beraturan beralas segi enam beraturan dan memiliki 6 sisi tegak berbentuk segitiga. Jumlah sisinya 7, rusuknya 12, dan titik sudutnya 7.\nVolume: V = 1/3 × luas alas × tinggi = 1/3 × (3√3/2) × s² × t\nContoh: s = 4 cm dan t = 6 cm. Luas alas = 24√3 cm², volume = 1/3 × 24√3 × 6 = 48√3 ≈ 83,14 cm³.",
                "limas-segienam.png", List.of(
                    s("Banyak rusuk pada limas segi enam adalah ...", "7", "12", "14", "18", "B"),
                    s("Banyak sisi pada limas segi enam adalah ...", "6", "7", "8", "12", "B"),
                    s("Limas dengan luas alas 36 cm² dan tinggi 5 cm memiliki volume ...", V_60_CM3, "90 cm³", V_180_CM3, "30 cm³", "A"))),

            new Contoh(Bangun.SETENGAH_BOLA, "Volume dan Luas Permukaan Setengah Bola",
                "Setengah bola terbentuk jika sebuah bola dipotong tepat di tengah. Bangun ini memiliki 1 sisi lengkung dan 1 alas berbentuk lingkaran.\nVolume: V = 2/3 × π × r³\nLuas permukaan (dengan alas): L = 3 × π × r²\nContoh: r = 6 cm (π = 3,14). Volume = 2/3 × 3,14 × 216 = 452,16 cm³.",
                "setengah-bola.png", List.of(
                    s("Volume setengah bola dengan r = 3 cm (π = 3,14) adalah ...", "28,26 cm³", "56,52 cm³", "113,04 cm³", "84,78 cm³", "B"),
                    s("Luas permukaan setengah bola (dengan alas) dengan r = 7 cm (π = 22/7) adalah ...", "308 cm²", "462 cm²", "616 cm²", "154 cm²", "B"),
                    s("Volume setengah bola sama dengan ... volume bola dengan jari-jari yang sama.", "setengah", "sepertiga", "dua pertiga", "seperempat", "A"))),

            new Contoh(Bangun.KERUCUT_TERPANCUNG, "Volume Kerucut Terpancung",
                "Kerucut terpancung diperoleh dengan memotong kerucut sejajar alasnya sehingga puncaknya hilang. Bangun ini memiliki 2 alas berbentuk lingkaran (jari-jari R dan r) serta 1 selimut. Bentuknya seperti ember atau gelas.\nVolume: V = 1/3 × π × t × (R² + R × r + r²)\nContoh: R = 6 cm, r = 3 cm, t = 4 cm (π = 3,14). R² + Rr + r² = 36 + 18 + 9 = 63, sehingga volume = 1/3 × 3,14 × 4 × 63 = 263,76 cm³.",
                "kerucut-terpancung.png", List.of(
                    s("Volume kerucut terpancung dengan R = 6, r = 3, t = 4 (π = 3,14) adalah ...", "131,88 cm³", "263,76 cm³", "395,64 cm³", "791,28 cm³", "B"),
                    s("Kerucut terpancung memiliki ... alas berbentuk lingkaran.", "1", "2", "3", "4", "B"),
                    s("Jika R = r, kerucut terpancung berubah menjadi ...", "kerucut", "bola", "tabung", "limas", "C"))),

            new Contoh(Bangun.LIMAS_PERSEGI_PANJANG, "Volume Limas Persegi Panjang",
                "Limas persegi panjang beralas persegi panjang p × l dan memiliki 4 sisi tegak berbentuk segitiga yang bertemu di satu titik puncak. Jumlah sisinya 5, rusuknya 8, dan titik sudutnya 5.\nVolume: V = 1/3 × p × l × t\nContoh: p = 9 cm, l = 6 cm, t = 10 cm. Volume = 1/3 × 9 × 6 × 10 = 180 cm³.",
                "limas-persegi-panjang.png", List.of(
                    s("Limas beralas 9 cm × 6 cm dengan tinggi 10 cm memiliki volume ...", "90 cm³", V_180_CM3, "540 cm³", V_60_CM3, "B"),
                    s("Limas dengan p = 12 cm, l = 5 cm, dan t = 9 cm memiliki volume ...", V_180_CM3, "540 cm³", V_60_CM3, "108 cm³", "A"),
                    s("Sisi tegak limas persegi panjang berbentuk ...", "persegi panjang", "segitiga", "trapesium", LINGKARAN, "B"))),

            new Contoh(Bangun.TETRAHEDRON, "Volume Tetrahedron Beraturan",
                "Tetrahedron beraturan adalah limas segitiga yang keempat sisinya berupa segitiga sama sisi yang kongruen. Bangun ini memiliki 4 sisi, 6 rusuk sama panjang, dan 4 titik sudut. Tetrahedron termasuk salah satu dari lima bangun Platonik.\nVolume: V = a³ / (6√2)\nContoh: a = 6 cm. V = 216 / (6√2) = 36/√2 = 18√2 ≈ 25,46 cm³.",
                "tetrahedron.png", List.of(
                    s("Banyak rusuk pada tetrahedron adalah ...", "4", "6", "8", "12", "B"),
                    s("Keempat sisi tetrahedron beraturan berbentuk ...", "persegi", "segitiga sama sisi", "segitiga siku-siku", LINGKARAN, "B"),
                    s("Volume tetrahedron beraturan dengan rusuk 6 cm adalah ...", "18√2 cm³", V_36_CM3, "72√2 cm³", "216 cm³", "A"))),

            new Contoh(Bangun.PRISMA_SEGILIMA, "Volume Prisma Segi Lima Beraturan",
                "Alas prisma ini berupa segi lima beraturan dengan sisi s. Luas alasnya sekitar 1,72 × s². Prisma segi lima memiliki 7 sisi, 15 rusuk, dan 10 titik sudut.\nVolume: V = luas alas × T ≈ 1,72 × s² × T\nContoh: s = 4 cm dan T = 10 cm. Luas alas ≈ 27,53 cm², sehingga volume ≈ 275,28 cm³.",
                "prisma-segilima.png", List.of(
                    s("Banyak sisi pada prisma segi lima adalah ...", "5", "6", "7", "10", "C"),
                    s("Banyak rusuk pada prisma segi lima adalah ...", "10", "12", "15", "20", "C"),
                    s("Banyak titik sudut pada prisma segi lima adalah ...", "5", "8", "10", "15", "C"))),

            new Contoh(Bangun.LIMAS_TERPANCUNG, "Volume Limas Terpancung Persegi",
                "Limas terpancung diperoleh dengan memotong limas sejajar alasnya. Pada limas persegi, alas bawahnya persegi bersisi a dan alas atasnya persegi bersisi b. Bangun ini memiliki 6 sisi, 12 rusuk, 8 titik sudut, dan sisi tegak berbentuk trapesium.\nVolume: V = 1/3 × t × (a² + a × b + b²)\nContoh: a = 6 cm, b = 3 cm, t = 4 cm. a² + ab + b² = 63, sehingga volume = 1/3 × 4 × 63 = 84 cm³.",
                "limas-terpancung.png", List.of(
                    s("Volume limas terpancung dengan a = 6, b = 3, t = 4 adalah ...", "63 cm³", "84 cm³", "252 cm³", V_36_CM3, "B"),
                    s("Sisi tegak limas terpancung berbentuk ...", "segitiga", "trapesium", "persegi", LINGKARAN, "B"),
                    s("Banyak titik sudut pada limas terpancung persegi adalah ...", "5", "6", "8", "12", "C"))),

            new Contoh(Bangun.ELIPSOID, "Volume Elipsoid",
                "Elipsoid adalah bangun yang menyerupai bola yang dipipihkan atau dipanjangkan, dengan tiga semi-sumbu a, b, dan c. Jika a = b = c, elipsoid menjadi bola. Bentuk telur dan bola rugbi mendekati elipsoid.\nVolume: V = 4/3 × π × a × b × c\nContoh: a = 3 cm, b = 2 cm, c = 1 cm (π = 3,14). Volume = 4/3 × 3,14 × 6 = 25,12 cm³.",
                "elipsoid.png", List.of(
                    s("Volume elipsoid dengan a = 3, b = 2, c = 1 (π = 3,14) adalah ...", "12,56 cm³", "25,12 cm³", "37,68 cm³", "75,36 cm³", "B"),
                    s("Jika a = b = c = r, elipsoid menjadi ...", "tabung", "kerucut", "bola", "limas", "C"),
                    s("Elipsoid memiliki ... semi-sumbu.", "1", "2", "3", "4", "C"))),

            new Contoh(Bangun.TORUS, "Volume Torus (Donat)",
                "Torus terbentuk jika lingkaran berjari-jari r diputar mengelilingi sumbu yang berjarak R dari pusat lingkaran, dengan R > r. Bentuknya seperti donat atau ban dalam.\nVolume: V = 2π² × R × r²\nContoh: R = 5 cm, r = 2 cm (π = 3,14). π² = 9,8596, sehingga V = 2 × 9,8596 × 5 × 4 = 394,38 cm³.",
                "torus.png", List.of(
                    s("Pada torus, R menyatakan ...", "jari-jari lingkaran yang diputar", "jarak pusat torus ke pusat lingkaran yang diputar", "diameter lubang", "tinggi torus", "B"),
                    s("Agar torus memiliki lubang, harus berlaku ...", "R < r", "R = r", "R > r", "R = 0", "C"),
                    s("Volume torus dengan R = 5 cm dan r = 2 cm (π = 3,14) adalah ...", "197,19 cm³", "394,38 cm³", "788,77 cm³", "98,60 cm³", "B"))),

            new Contoh(Bangun.OKTAHEDRON, "Volume Oktahedron Beraturan",
                "Oktahedron beraturan memiliki 8 sisi berbentuk segitiga sama sisi, 12 rusuk sama panjang, dan 6 titik sudut. Bentuknya seperti dua limas segi empat yang alasnya direkatkan.\nVolume: V = (√2/3) × a³\nContoh: a = 3 cm. V = (√2/3) × 27 = 9√2 ≈ 12,73 cm³.",
                "oktahedron.png", List.of(
                    s("Banyak sisi pada oktahedron adalah ...", "6", "8", "12", "20", "B"),
                    s("Banyak titik sudut pada oktahedron adalah ...", "4", "6", "8", "12", "B"),
                    s("Volume oktahedron beraturan dengan rusuk 3 cm adalah ...", "9√2 cm³", "27√2 cm³", "3√2 cm³", "9 cm³", "A"))),

            new Contoh(Bangun.TABUNG_BERONGGA, "Volume Tabung Berongga",
                "Tabung berongga atau pipa adalah tabung luar berjari-jari R yang bagian dalamnya dilubangi tabung berjari-jari r dengan tinggi yang sama. Contohnya pipa paralon.\nVolume: V = π × t × (R² − r²), yaitu volume tabung luar dikurangi volume lubang.\nContoh: R = 5 cm, r = 3 cm, t = 10 cm (π = 3,14). V = 3,14 × 10 × (25 − 9) = 502,4 cm³.",
                "tabung-berongga.png", List.of(
                    s("Volume pipa dengan R = 5 cm, r = 3 cm, t = 10 cm (π = 3,14) adalah ...", "251,2 cm³", "502,4 cm³", "785 cm³", "1.067,6 cm³", "B"),
                    s("Rumus volume tabung berongga adalah ...", "π × t × (R² + r²)", "π × t × (R² − r²)", "π × t × (R − r)²", "2 × π × t × (R − r)", "B"),
                    s("Agar tabung berongga terbentuk, harus berlaku ...", "r > R", "r = R", "r < R", "r = 0", "C"))));
    }
}
