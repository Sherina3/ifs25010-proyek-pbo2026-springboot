package org.delcom.ifs25010springboot.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.delcom.ifs25010springboot.adapter.storage.FileStorage;
import org.delcom.ifs25010springboot.domain.entity.Bangun;
import org.delcom.ifs25010springboot.domain.entity.Materi;
import org.delcom.ifs25010springboot.domain.entity.Soal;
import org.delcom.ifs25010springboot.domain.repository.IGeoRepository;

/** Mengisi materi dan soal contoh saat aplikasi pertama kali dijalankan. */
@Configuration
public class DataAwal {

    record Contoh(Bangun bangun, String judul, String isi, String gambar, List<String[]> soal) { }

    static String[] s(String q, String a, String b, String c, String d, String j) {
        return new String[] {q, a, b, c, d, j};
    }

    private static final String KUBUS_PNG = "kubus.png";
    private static final String BALOK_PNG = "balok.png";
    private static final String TABUNG_PNG = "tabung.png";
    private static final String V_1540 = "1.540";
    private static final String RUMUS_KERUCUT = "1/3 x π x r x r x t";
    private static final String KERUCUT_PNG = "kerucut.png";
    private static final String V_113_04 = "113,04";
    private static final String RUMUS_BOLA = "4/3 x π x r x r x r";
    private static final String BOLA_PNG = "bola.png";
    private static final String PI_R2 = "π x r x r";
    private static final String PRISMA_PNG = "prisma.png";
    private static final String LUAS_ALAS_X_TINGGI = "luas alas x tinggi";
    private static final String LIMAS_PNG = "limas.png";
    private static final String LINGKARAN = "lingkaran";
    private static final String SEGITIGA = "segitiga";
    private static final String PERSEGI = "persegi";

    private static final List<Contoh> DATA_DASAR = List.of(
        new Contoh(Bangun.KUBUS, "Volume dan Luas Permukaan Kubus",
            "Kubus adalah bangun ruang yang dibatasi 6 sisi berbentuk persegi yang sama besar, dengan 12 rusuk dan 8 titik sudut.\nVolume: V = s x s x s\nLuas permukaan: L = 6 x s x s\nContoh: kubus dengan sisi 3 cm memiliki volume 27 cm3.",
            KUBUS_PNG, List.of(
                s("Volume kubus dengan sisi 4 cm adalah ...", "16", "32", "64", "96", "C"),
                s("Rumus luas permukaan kubus adalah ...", "s x s x s", "4 x s x s", "6 x s x s", "12 x s", "C"),
                s("Banyak sisi pada kubus adalah ...", "4", "6", "8", "12", "B"))),
        new Contoh(Bangun.BALOK, "Volume dan Luas Permukaan Balok",
            "Balok dibatasi 6 sisi berbentuk persegi panjang, dengan 12 rusuk dan 8 titik sudut.\nVolume: V = p x l x t\nLuas permukaan: L = 2(pl + pt + lt)\nContoh: balok 5 x 4 x 3 cm memiliki volume 60 cm3.",
            BALOK_PNG, List.of(
                s("Volume balok berukuran 5 x 4 x 3 cm adalah ...", "36", "47", "60", "94", "C"),
                s("Banyak rusuk pada balok adalah ...", "6", "8", "12", "16", "C"),
                s("Balok dengan p = 6, l = 3, t = 2 memiliki volume ...", "11", "36", "18", "72", "B"))),
        new Contoh(Bangun.TABUNG, "Volume dan Luas Permukaan Tabung",
            "Tabung memiliki 2 alas berbentuk lingkaran yang sama besar dan 1 selimut berbentuk persegi panjang jika dibentangkan.\nVolume: V = π x r x r x t\nLuas permukaan: L = 2πr(r + t)\nContoh: tabung r = 7 cm, t = 10 cm, volumenya 1.540 cm3 (π = 22/7).",
            TABUNG_PNG, List.of(
                s("Volume tabung dengan r = 7 dan t = 10 (π = 22/7) adalah ...", "154", "770", V_1540, "15.400", "C"),
                s("Banyak sisi pada tabung adalah ...", "2", "3", "4", "5", "B"),
                s("Rumus volume tabung adalah ...", "π x r x t", "π x r x r x t", "2 x π x r x t", RUMUS_KERUCUT, "B"))),
        new Contoh(Bangun.KERUCUT, "Volume dan Luas Permukaan Kerucut",
            "Kerucut memiliki 1 alas berbentuk lingkaran, 1 selimut, dan 1 titik puncak.\nVolume: V = 1/3 x π x r x r x t\nLuas permukaan: L = πr(r + s), dengan s adalah garis pelukis.\nContoh: kerucut r = 3 cm dan t = 4 cm, volumenya 37,68 cm3 (π = 3,14).",
            KERUCUT_PNG, List.of(
                s("Volume kerucut dengan r = 3 dan t = 4 (π = 3,14) adalah ...", "12,56", "37,68", V_113_04, "75,36", "B"),
                s("Banyak titik puncak pada kerucut adalah ...", "0", "1", "2", "3", "B"),
                s("Rumus volume kerucut adalah ...", "π x r x r x t", RUMUS_KERUCUT, "1/3 x π x r x t", RUMUS_BOLA, "B"))),
        new Contoh(Bangun.BOLA, "Volume dan Luas Permukaan Bola",
            "Bola adalah bangun ruang yang semua titik pada permukaannya berjarak sama dari titik pusat.\nVolume: V = 4/3 x π x r x r x r\nLuas permukaan: L = 4 x π x r x r\nContoh: bola r = 3 cm, volumenya 113,04 cm3 (π = 3,14).",
            BOLA_PNG, List.of(
                s("Volume bola dengan r = 3 (π = 3,14) adalah ...", "37,68", "84,78", V_113_04, "339,12", "C"),
                s("Rumus luas permukaan bola adalah ...", PI_R2, "4 x π x r x r", "2 x π x r x r", RUMUS_BOLA, "B"),
                s("Banyak rusuk pada bola adalah ...", "0", "1", "2", "4", "A"))),
        new Contoh(Bangun.PRISMA, "Volume Prisma Segitiga",
            "Prisma segitiga memiliki alas dan atap berbentuk segitiga yang sama besar, dengan 3 sisi tegak berbentuk persegi panjang.\nVolume: V = luas alas x tinggi prisma = 1/2 x a x t x T\nContoh: alas segitiga a = 6 cm, t = 4 cm, tinggi prisma 10 cm, volumenya 120 cm3.",
            PRISMA_PNG, List.of(
                s("Prisma dengan alas segitiga a = 6, t = 4 dan tinggi prisma 10 memiliki volume ...", "60", "120", "240", "24", "B"),
                s("Banyak sisi pada prisma segitiga adalah ...", "3", "4", "5", "6", "C"),
                s("Rumus volume prisma adalah ...", LUAS_ALAS_X_TINGGI, "1/3 x luas alas x tinggi", "sisi x sisi x sisi", RUMUS_BOLA, "A"))),
        new Contoh(Bangun.LIMAS, "Volume Limas Segi Empat",
            "Limas segi empat memiliki alas berbentuk segi empat dan 4 sisi tegak berbentuk segitiga yang bertemu di satu titik puncak.\nVolume: V = 1/3 x luas alas x tinggi\nContoh: alas persegi sisi 6 cm dan tinggi 5 cm, volumenya 60 cm3.",
            LIMAS_PNG, List.of(
                s("Limas beralas persegi sisi 6 dan tinggi 5 memiliki volume ...", "30", "60", "90", "180", "B"),
                s("Banyak sisi pada limas segi empat adalah ...", "4", "5", "6", "8", "B"),
                s("Rumus volume limas adalah ...", LUAS_ALAS_X_TINGGI, "1/3 x luas alas x tinggi", "1/2 x luas alas x tinggi", "3 x luas alas x tinggi", "B"))),
        new Contoh(Bangun.KUBUS, "Sifat dan Jaring-Jaring Kubus",
            "Kubus memiliki 6 sisi berbentuk persegi yang sama besar, 12 rusuk yang sama panjang, dan 8 titik sudut.\nDiagonal sisi: s akar 2. Diagonal ruang: s akar 3.\nKubus memiliki 12 diagonal sisi, 4 diagonal ruang, dan 6 bidang diagonal.\nJaring-jaring kubus ada 11 bentuk yang berbeda.",
            KUBUS_PNG, List.of(
                s("Banyak bentuk jaring-jaring kubus adalah ...", "6", "8", "11", "12", "C"),
                s("Diagonal ruang kubus dengan rusuk s adalah ...", "s akar 2", "s akar 3", "2s", "s kuadrat", "B"),
                s("Banyak diagonal ruang pada kubus adalah ...", "2", "4", "6", "12", "B"))),
        new Contoh(Bangun.BALOK, "Sifat dan Diagonal Ruang Balok",
            "Balok memiliki 6 sisi, 12 rusuk, dan 8 titik sudut. Sisi yang berhadapan sama besar.\nDiagonal ruang: d = akar (p x p + l x l + t x t).\nContoh: balok p = 3 cm, l = 4 cm, t = 12 cm, diagonal ruangnya akar 169 = 13 cm.",
            BALOK_PNG, List.of(
                s("Diagonal ruang balok 3 x 4 x 12 cm adalah ...", "13", "19", "15", "17", "A"),
                s("Sisi-sisi balok yang berhadapan memiliki ukuran ...", "berbeda", "sama besar", "selalu persegi", "selalu lebih kecil", "B"),
                s("Rumus diagonal ruang balok adalah ...", "p + l + t", "akar (p x p + l x l + t x t)", "p x l x t", "2(p + l + t)", "B"))),
        new Contoh(Bangun.TABUNG, "Luas Selimut dan Jaring-Jaring Tabung",
            "Jaring-jaring tabung terdiri dari 2 lingkaran (alas dan tutup) dan 1 persegi panjang (selimut).\nPanjang selimut sama dengan keliling alas (2πr), lebarnya sama dengan tinggi tabung.\nLuas selimut: L = 2πrt\nContoh: r = 7 cm, t = 10 cm (π = 22/7), luas selimut 440 cm2 dan luas permukaan 748 cm2.",
            TABUNG_PNG, List.of(
                s("Jaring-jaring tabung terdiri dari ...", "2 lingkaran dan 1 persegi panjang", "1 lingkaran dan 2 persegi", "3 lingkaran", "2 persegi panjang", "A"),
                s("Luas selimut tabung r = 7 dan t = 10 (π = 22/7) adalah ...", "154", "440", "748", V_1540, "B"),
                s("Panjang selimut tabung sama dengan ...", "tinggi tabung", "diameter alas", "keliling alas", "luas alas", "C"))),
        new Contoh(Bangun.KERUCUT, "Garis Pelukis dan Luas Selimut Kerucut",
            "Garis pelukis (s) adalah jarak dari titik puncak ke tepi lingkaran alas.\nGaris pelukis: s = akar (r x r + t x t)\nLuas selimut: L = π x r x s\nContoh: r = 3 cm, t = 4 cm, maka s = 5 cm, luas selimut 47,1 cm2 dan luas permukaan 75,36 cm2 (π = 3,14).",
            KERUCUT_PNG, List.of(
                s("Garis pelukis kerucut dengan r = 6 dan t = 8 adalah ...", "10", "14", "12", "100", "A"),
                s("Rumus luas selimut kerucut adalah ...", PI_R2, "π x r x s", "2 x π x r x t", RUMUS_KERUCUT, "B"),
                s("Luas selimut kerucut r = 3 dan s = 5 (π = 3,14) adalah ...", "28,26", "47,1", "75,36", "94,2", "B"))),
        new Contoh(Bangun.BOLA, "Volume dan Luas Permukaan Belahan Bola",
            "Belahan bola adalah setengah dari bola.\nVolume belahan bola: V = 2/3 x π x r x r x r\nLuas permukaan (dengan alasnya): L = 3 x π x r x r\nContoh: r = 3 cm, volume 56,52 cm3 dan luas permukaan 84,78 cm2 (π = 3,14).",
            BOLA_PNG, List.of(
                s("Volume belahan bola r = 3 (π = 3,14) adalah ...", "28,26", "56,52", V_113_04, "84,78", "B"),
                s("Luas permukaan belahan bola (dengan alas) adalah ...", "2 x π x r x r", "3 x π x r x r", "4 x π x r x r", PI_R2, "B"),
                s("Belahan bola adalah ... dari sebuah bola.", "sepertiga", "seperempat", "setengah", "dua pertiga", "C"))),
        new Contoh(Bangun.PRISMA, "Luas Permukaan Prisma Segitiga",
            "Luas permukaan prisma = 2 x luas alas + keliling alas x tinggi prisma.\nContoh: alas segitiga siku-siku bersisi 3, 4, dan 5 cm, tinggi prisma 10 cm.\nLuas alas = 6 cm2, keliling alas = 12 cm.\nLuas permukaan = 2 x 6 + 12 x 10 = 132 cm2.",
            PRISMA_PNG, List.of(
                s("Luas permukaan prisma beralas segitiga 3, 4, 5 dan tinggi 10 adalah ...", "120", "132", "72", "142", "B"),
                s("Rumus luas permukaan prisma adalah ...", LUAS_ALAS_X_TINGGI, "2 x luas alas + keliling alas x tinggi", "keliling alas x tinggi", "1/2 x luas alas x tinggi", "B"),
                s("Keliling alas segitiga dengan sisi 3, 4, dan 5 cm adalah ...", "6", "10", "12", "60", "C"))),
        new Contoh(Bangun.LIMAS, "Luas Permukaan Limas Segi Empat",
            "Luas permukaan limas = luas alas + jumlah luas seluruh sisi tegak.\nPerhatikan: tinggi sisi tegak berbeda dengan tinggi limas.\nContoh: alas persegi sisi 6 cm, tinggi sisi tegak 5 cm.\nLuas alas = 36 cm2, tiap sisi tegak = 1/2 x 6 x 5 = 15 cm2.\nLuas permukaan = 36 + 4 x 15 = 96 cm2.",
            LIMAS_PNG, List.of(
                s("Limas beralas persegi sisi 6 dan tinggi sisi tegak 5 memiliki luas permukaan ...", "60", "96", "120", "156", "B"),
                s("Luas satu sisi tegak (alas 6, tinggi segitiga 5) adalah ...", "15", "30", "11", "60", "A"),
                s("Sisi tegak limas segi empat berbentuk ...", PERSEGI, LINGKARAN, SEGITIGA, "trapesium", "C"))),
        new Contoh(Bangun.KUBUS, "Diagonal Bidang dan Diagonal Ruang Kubus",
            "Diagonal bidang menghubungkan dua titik sudut yang berhadapan pada satu sisi persegi. Panjang diagonal bidang kubus adalah d = s√2. Diagonal ruang menghubungkan dua titik sudut yang saling berhadapan di dalam kubus, dengan panjang d = s√3. Kubus memiliki 12 diagonal bidang dan 4 diagonal ruang. Contoh: jika rusuk 4 cm, diagonal bidang = 4√2 cm dan diagonal ruang = 4√3 cm.",
            KUBUS_PNG, List.of(
                s("Panjang diagonal bidang kubus dengan rusuk 5 cm adalah ...", "5√2 cm", "5√3 cm", "10 cm", "25 cm", "A"),
                s("Panjang diagonal ruang kubus dengan rusuk 3 cm adalah ...", "3√2 cm", "3√3 cm", "6 cm", "9 cm", "B"),
                s("Banyak diagonal ruang pada kubus adalah ...", "2", "4", "6", "12", "B"))),
        new Contoh(Bangun.BALOK, "Luas Permukaan Balok dan Penerapannya",
            "Luas permukaan balok adalah jumlah luas keenam sisinya. Rumusnya L = 2(pl + pt + lt), dengan p = panjang, l = lebar, dan t = tinggi. Contoh: balok berukuran 8 cm × 4 cm × 3 cm memiliki luas permukaan 2(32 + 24 + 12) = 136 cm². Rumus ini dapat digunakan untuk menghitung luas bahan pembungkus kotak.",
            BALOK_PNG, List.of(
                s("Luas permukaan balok 8 cm × 4 cm × 3 cm adalah ...", "112 cm²", "128 cm²", "136 cm²", "144 cm²", "C"),
                s("Rumus luas permukaan balok adalah ...", "p × l × t", "2(pl + pt + lt)", "4(p + l + t)", "p + l + t", "B"),
                s("Jika panjang balok 10 cm, lebar 2 cm, dan tinggi 3 cm, luas permukaannya ...", "60 cm²", "92 cm²", "112 cm²", "120 cm²", "B"))),
        new Contoh(Bangun.TABUNG, "Unsur dan Sifat Tabung",
            "Tabung memiliki dua sisi datar berbentuk lingkaran yang sama besar (alas dan tutup), serta satu sisi lengkung sebagai selimut. Tabung mempunyai dua rusuk lengkung dan tidak mempunyai titik sudut. Jaring-jaring selimut tabung berbentuk persegi panjang dengan panjang sama dengan keliling lingkaran alas, yaitu 2πr, dan lebar sama dengan tinggi tabung.",
            TABUNG_PNG, List.of(
                s("Jumlah sisi pada tabung adalah ...", "1", "2", "3", "4", "C"),
                s("Tabung mempunyai titik sudut sebanyak ...", "0", "1", "2", "3", "A"),
                s("Bentuk sisi lengkung tabung jika dibuka menjadi ...", SEGITIGA, PERSEGI, "persegi panjang", LINGKARAN, "C"))),
        new Contoh(Bangun.KERUCUT, "Unsur Kerucut dan Garis Pelukis",
            "Kerucut mempunyai satu alas berbentuk lingkaran, satu sisi lengkung, satu titik puncak, dan satu rusuk lengkung. Tinggi kerucut adalah jarak tegak lurus dari puncak ke pusat alas. Garis pelukis (s) adalah jarak dari puncak ke tepi alas dan memenuhi s² = r² + t². Contoh: r = 3 cm dan t = 4 cm menghasilkan s = 5 cm.",
            KERUCUT_PNG, List.of(
                s("Kerucut mempunyai titik puncak sebanyak ...", "0", "1", "2", "3", "B"),
                s("Jika jari-jari 5 cm dan tinggi 12 cm, garis pelukisnya ...", "10 cm", "12 cm", "13 cm", "17 cm", "C"),
                s("Garis pelukis kerucut menghubungkan ...", "pusat alas dan tepi alas", "puncak dan tepi lingkaran alas", "pusat alas dan puncak secara tegak lurus", "dua titik pada alas", "B"))),
        new Contoh(Bangun.BOLA, "Unsur dan Sifat Bola",
            "Bola adalah bangun ruang yang seluruh titik pada permukaannya berjarak sama dari satu titik pusat. Bola hanya memiliki satu sisi lengkung, tidak memiliki rusuk, dan tidak memiliki titik sudut. Jari-jari adalah jarak dari pusat ke permukaan, sedangkan diameter melewati pusat dan panjangnya dua kali jari-jari.",
            BOLA_PNG, List.of(
                s("Bola memiliki sisi berbentuk ...", PERSEGI, "lingkaran datar", "lengkung", SEGITIGA, "C"),
                s("Hubungan diameter (d) dan jari-jari (r) adalah ...", "d = r", "d = 2r", "d = 3r", "d = r/2", "B"),
                s("Jumlah titik sudut pada bola adalah ...", "0", "1", "2", "4", "A"))),
        new Contoh(Bangun.PRISMA, "Sifat dan Unsur Prisma Segitiga",
            "Prisma segitiga memiliki dua alas berbentuk segitiga yang sejajar dan kongruen, serta tiga sisi tegak berbentuk persegi panjang. Jumlah sisinya 5, jumlah titik sudutnya 6, dan jumlah rusuknya 9. Secara umum, prisma dengan alas segi-n memiliki 2n titik sudut dan 3n rusuk.",
            PRISMA_PNG, List.of(
                s("Jumlah sisi prisma segitiga adalah ...", "3", "4", "5", "6", "C"),
                s("Jumlah titik sudut prisma segitiga adalah ...", "5", "6", "8", "9", "B"),
                s("Jumlah rusuk prisma segitiga adalah ...", "6", "8", "9", "12", "C"))),
        new Contoh(Bangun.LIMAS, "Sifat dan Unsur Limas Segi Empat",
            "Limas segi empat memiliki satu alas berbentuk segi empat dan empat sisi tegak berbentuk segitiga yang bertemu di satu titik puncak. Limas ini mempunyai 5 sisi, 5 titik sudut, dan 8 rusuk. Tinggi limas adalah jarak tegak lurus dari titik puncak ke bidang alas, bukan panjang sisi miring segitiga tegak.",
            LIMAS_PNG, List.of(
                s("Jumlah sisi limas segi empat adalah ...", "4", "5", "6", "8", "B"),
                s("Jumlah rusuk limas segi empat adalah ...", "5", "6", "8", "10", "C"),
                s("Sisi tegak limas segi empat berbentuk ...", LINGKARAN, PERSEGI, SEGITIGA, "persegi panjang", "C"))));

    /** Materi dasar ditambah materi bangun ruang baru dari DataBangunBaru. */
    private static final List<Contoh> DATA =
        java.util.stream.Stream.concat(DATA_DASAR.stream(), DataBangunBaru.daftar().stream()).toList();

    private static final Map<String, List<String[]>> TAMBAHAN = Map.of(
        "Volume dan Luas Permukaan Kubus", List.of(
            s("Kubus dengan panjang rusuk 5 cm memiliki volume ...", "25", "100", "125", "150", "C"),
            s("Banyak rusuk pada kubus adalah ...", "6", "8", "10", "12", "D")),
        "Volume dan Luas Permukaan Balok", List.of(
            s("Luas permukaan balok p = 4, l = 3, t = 2 adalah ...", "24", "26", "52", "48", "C"),
            s("Banyak titik sudut pada balok adalah ...", "4", "6", "8", "12", "C")),
        "Volume dan Luas Permukaan Tabung", List.of(
            s("Luas permukaan tabung r = 7 dan t = 10 (π = 22/7) adalah ...", "440", "748", "880", V_1540, "B"),
            s("Bagian tabung yang berbentuk lingkaran adalah ...", "selimut", "alas dan tutup", "garis pelukis", "tinggi", "B")),
        "Volume dan Luas Permukaan Kerucut", List.of(
            s("Garis pelukis kerucut dengan r = 3 dan t = 4 adalah ...", "5", "7", "12", "25", "A"),
            s("Luas alas kerucut dengan r = 7 (π = 22/7) adalah ...", "44", "154", "308", "49", "B")),
        "Volume dan Luas Permukaan Bola", List.of(
            s("Volume bola dengan r = 6 (π = 3,14) adalah ...", "452,16", "904,32", "226,08", V_113_04, "B"),
            s("Luas permukaan bola dengan r = 7 (π = 22/7) adalah ...", "154", "308", "616", "1.437,33", "C")),
        "Volume Prisma Segitiga", List.of(
            s("Prisma dengan luas alas 15 cm2 dan tinggi 8 cm memiliki volume ...", "60", "90", "120", "240", "C"),
            s("Banyak rusuk pada prisma segitiga adalah ...", "6", "8", "9", "12", "C")),
        "Volume Limas Segi Empat", List.of(
            s("Limas dengan luas alas 24 cm2 dan tinggi 9 cm memiliki volume ...", "72", "108", "216", "36", "A"),
            s("Banyak titik sudut pada limas segi empat adalah ...", "4", "5", "6", "8", "B")));

    private static List<String[]> semuaSoal(Contoh c) {
        var hasil = new java.util.ArrayList<>(c.soal());
        hasil.addAll(TAMBAHAN.getOrDefault(c.judul(), List.of()));
        return hasil;
    }

    /** Menyalin gambar seed dari classpath ke folder upload dan mengembalikan path /uploads/... */
    private static String salinGambar(Contoh c, FileStorage storage) {
        try (var in = new ClassPathResource("seed/" + c.gambar()).getInputStream()) {
            return storage.save(c.gambar(), in.readAllBytes());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /**
     * Mengisi materi seed yang belum ada. Untuk materi yang sudah ada tetapi file gambarnya
     * hilang dari folder upload (misalnya folder uploads/ tidak ikut dipindahkan bersama
     * folder data/), gambar dipulihkan dari seed sehingga path /uploads/... tersedia kembali.
     */
    @Bean
    ApplicationRunner isiDataAwal(IGeoRepository repo, FileStorage storage) {
        return args -> {
            for (Contoh c : DATA) {
                var ada = repo.semuaMateri().stream().filter(m -> m.judul().equals(c.judul())).findFirst();
                if (ada.isPresent()) {
                    Materi m = ada.get();
                    if (m.imagePath() == null || !Files.exists(storage.resolve(m.imagePath()))) {
                        repo.simpan(new Materi(m.id(), m.judul(), m.bangun(), m.isi(), salinGambar(c, storage)));
                    }
                    continue;
                }
                repo.simpan(new Materi(null, c.judul(), c.bangun(), c.isi(), salinGambar(c, storage)));
                int id = repo.semuaMateri().stream().filter(m -> m.judul().equals(c.judul())).findFirst().orElseThrow().id();
                for (String[] q : semuaSoal(c))
                    repo.simpan(new Soal(null, id, q[0], q[1], q[2], q[3], q[4], q[5]));
            }
        };
    }
}
