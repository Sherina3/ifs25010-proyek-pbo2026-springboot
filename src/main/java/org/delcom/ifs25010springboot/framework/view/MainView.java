package org.delcom.ifs25010springboot.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.*;
import java.time.LocalDate;
import java.util.*;
import org.delcom.ifs25010springboot.adapter.storage.FileStorage;
import org.delcom.ifs25010springboot.domain.entity.*;
import org.delcom.ifs25010springboot.domain.exception.DomainException;
import org.delcom.ifs25010springboot.usecase.GeoUseCase;

@Route("")
@PageTitle("Beranda | GeoLab")
public class MainView extends VerticalLayout implements BeforeEnterObserver {
    private static final String MATERI = "materi";
    private static final String KALKULATOR = "kalkulator";
    private static final String RIWAYAT = "riwayat";
    private static final String KELOLA = "kelola";
    private static final String JENIS_BANGUN = "Jenis bangun";
    private static final String JUDUL_KALKULATOR = "Kalkulator volume";
    private static final String JUDUL_RIWAYAT = "Riwayat kuis";
    private static final String TOMBOL_UTAMA = "geo-primary-button";

    private final GeoUseCase geo;
    private final FileStorage storage;
    private final VerticalLayout isi = new VerticalLayout();
    private User user;

    public MainView(GeoUseCase geo, FileStorage storage) {
        this.geo = geo;
        this.storage = storage;
        addClassName("geo-app-shell");
        setPadding(false);
        setSpacing(false);
        setWidthFull();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        user = Aksi.user();
        if (user == null) { event.forwardTo(LoginView.class); return; }
        renderShell();
        tampilkan(event);
        pastikanAdaH1(event);
    }

    /** Aksesibilitas: setiap halaman wajib punya satu heading level-1 (aturan Axe page-has-heading-one). */
    private void pastikanAdaH1(BeforeEnterEvent event) {
        if (adaH1(isi)) return;
        var judul = new H1(judulHalaman(event));
        judul.addClassName("geo-sr-only");
        isi.addComponentAsFirst(judul);
    }

    private static boolean adaH1(Component c) {
        return c instanceof H1 || c.getChildren().anyMatch(MainView::adaH1);
    }

    private String judulHalaman(BeforeEnterEvent event) {
        var path = event.getLocation().getPath();
        if (path.startsWith(MATERI)) return "Materi bangun ruang";
        if (path.startsWith(KALKULATOR)) return JUDUL_KALKULATOR;
        if (path.startsWith(RIWAYAT)) return JUDUL_RIWAYAT;
        if (path.startsWith("profil")) return "Profil pengguna";
        if (path.startsWith(KELOLA)) return "Kelola materi";
        return "Beranda GeoLab";
    }

    /** Menampilkan isi halaman; setiap route turunan mengganti method ini. */
    protected void tampilkan(BeforeEnterEvent event) {
        dashboard();
    }

    void ke(String path) {
        UI.getCurrent().navigate(path);
    }

    void keMateri(Bangun bangun) {
        UI.getCurrent().navigate(MATERI, QueryParameters.simple(Map.of("bangun", bangun.name())));
    }

    void bukaMateriId(Optional<Integer> id, BeforeEnterEvent event) {
        var ketemu = id.flatMap(i -> geo.materi("", UrutMateri.TERBARU).stream().filter(x -> i.equals(x.id())).findFirst());
        if (ketemu.isPresent()) buka(ketemu.get());
        else event.forwardTo(MATERI);
    }

    void kelolaMateri(BeforeEnterEvent event) {
        if (user.admin()) form(null);
        else event.forwardTo("");
    }

    @Route(MATERI)
    @PageTitle("Materi | GeoLab")
    public static class MateriView extends MainView {
        public MateriView(GeoUseCase geo, FileStorage storage) { super(geo, storage); }

        @Override
        protected void tampilkan(BeforeEnterEvent event) {
            Bangun awal = null;
            var nama = event.getLocation().getQueryParameters().getSingleParameter("bangun");
            if (nama.isPresent()) {
                try { awal = Bangun.valueOf(nama.get()); } catch (IllegalArgumentException ex) { awal = null; }
            }
            daftarMateriFilter(awal);
        }
    }

    @Route("materi/:id")
    @PageTitle("Detail Materi | GeoLab")
    public static class DetailMateriView extends MainView {
        public DetailMateriView(GeoUseCase geo, FileStorage storage) { super(geo, storage); }

        @Override
        protected void tampilkan(BeforeEnterEvent event) {
            bukaMateriId(event.getRouteParameters().getInteger("id"), event);
        }
    }

    @Route(KALKULATOR)
    @PageTitle("Kalkulator Volume | GeoLab")
    public static class KalkulatorView extends MainView {
        public KalkulatorView(GeoUseCase geo, FileStorage storage) { super(geo, storage); }

        @Override
        protected void tampilkan(BeforeEnterEvent event) { kalkulator(); }
    }

    @Route(RIWAYAT)
    @PageTitle("Riwayat Kuis | GeoLab")
    public static class RiwayatView extends MainView {
        public RiwayatView(GeoUseCase geo, FileStorage storage) { super(geo, storage); }

        @Override
        protected void tampilkan(BeforeEnterEvent event) { riwayat(); }
    }

    @Route("profil")
    @PageTitle("Profil | GeoLab")
    public static class ProfilView extends MainView {
        public ProfilView(GeoUseCase geo, FileStorage storage) { super(geo, storage); }

        @Override
        protected void tampilkan(BeforeEnterEvent event) { profil(); }
    }

    @Route(KELOLA)
    @PageTitle("Kelola Materi | GeoLab")
    public static class KelolaMateriView extends MainView {
        public KelolaMateriView(GeoUseCase geo, FileStorage storage) { super(geo, storage); }

        @Override
        protected void tampilkan(BeforeEnterEvent event) { kelolaMateri(event); }
    }

    private void renderShell() {
        removeAll();
        var brand = new HorizontalLayout(Tema.logo(), new VerticalLayout(brandNama(), new Span("RUANG BELAJAR")));
        brand.addClassName("geo-brand");
        brand.setAlignItems(Alignment.CENTER);
        brand.setSpacing(false);

        var nav = new VerticalLayout();
        nav.addClassName("geo-sidebar-nav");
        nav.setPadding(false);
        nav.setSpacing(false);
        nav.add(navButton("⌂", "Beranda", () -> ke("")),
                navButton("▦", "Materi", () -> ke(MATERI)),
                navButton("∑", "Kalkulator", () -> ke(KALKULATOR)),
                navButton("✓", JUDUL_RIWAYAT, () -> ke(RIWAYAT)),
                navButton("◉", "Profil", () -> ke("profil")));
        if (user.admin()) nav.add(navButton("＋", "Kelola materi", () -> ke(KELOLA)));
        var sidebarBottom = new VerticalLayout(new Span("BELAJAR SETIAP HARI"), new Paragraph("Pahami konsep, coba rumus, lalu uji kemampuanmu."));
        sidebarBottom.addClassName("geo-sidebar-note");
        var keluar = new Button("Keluar akun", e -> { Aksi.set(null); UI.getCurrent().navigate(LoginView.class); });
        keluar.addClassName("geo-logout");
        var side = new VerticalLayout(brand, new Span("MENU UTAMA"), nav, sidebarBottom, keluar);
        side.addClassName("geo-sidebar");
        side.getElement().setAttribute("role", "navigation");
        side.getElement().setAttribute("aria-label", "Menu utama");
        side.setPadding(true);
        side.setSpacing(true);
        side.setWidth("252px");

        var greeting = new VerticalLayout(new Span("WORKSPACE PEMBELAJARAN"), sapaan("Halo, " + user.fullName() + "!"));
        greeting.addClassName("geo-top-greeting");
        var role = new Span(user.admin() ? "ADMIN" : "PESERTA");
        role.addClassName("geo-role-pill");
        var top = new HorizontalLayout(greeting, role);
        top.addClassName("geo-topbar");
        top.getElement().setAttribute("role", "banner");
        top.setWidthFull();
        top.setAlignItems(Alignment.CENTER);
        top.expand(greeting);

        isi.removeAll();
        isi.addClassName("geo-content");
        isi.getElement().setAttribute("role", "main");
        isi.setPadding(false);
        isi.setSpacing(true);
        isi.setWidthFull();
        var content = new VerticalLayout(top, isi);
        content.addClassName("geo-content-column");
        content.setPadding(false);
        content.setSpacing(false);
        content.setWidthFull();
        content.setMinWidth("0");
        var layout = new HorizontalLayout(side, content);
        layout.addClassName("geo-layout");
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setWidthFull();
        layout.setAlignItems(Alignment.STRETCH);
        layout.expand(content);
        add(layout);
    }

    private static Span brandNama() {
        var s = new Span("GeoLab");
        s.addClassName("geo-brand-name");
        return s;
    }

    private static Span sapaan(String teks) {
        var s = new Span(teks);
        s.addClassName("geo-greeting-name");
        return s;
    }

    private Button navButton(String icon, String label, Runnable action) {
        var b = new Button(icon + "   " + label, e -> action.run());
        b.addClassName("geo-nav-button");
        b.setWidthFull();
        return b;
    }

    void dashboard() {
        isi.removeAll();
        var materi = geo.materi("", UrutMateri.TERBARU);
        var hasil = geo.riwayat(user);
        int jumlahKuis = hasil.size();
        int terbaik = hasil.stream().mapToInt(Hasil::nilai).max().orElse(0);

        var hero = new Div();
        hero.addClassName("geo-hero");
        var copy = new Div();
        copy.add(new Span("LEARN • EXPLORE • MASTER"), new H1("Jelajahi dunia\nbangun ruang."),
                new Paragraph("Kenali " + Bangun.values().length + " jenis bangun ruang, coba rumusnya di kalkulator, lalu uji kemampuanmu lewat kuis."));
        var mulai = new Button("Mulai belajar →", e -> ke(MATERI));
        mulai.addClassName("geo-hero-cta");
        copy.add(mulai);
        copy.addClassName("geo-hero-copy");
        var art = new Div();
        art.addClassName("geo-hero-art");
        for (Bangun b : List.of(Bangun.KUBUS, Bangun.BOLA, Bangun.KERUCUT, Bangun.TORUS, Bangun.OKTAHEDRON)) {
            var orb = new Div(new Span(b.ikon));
            orb.addClassName("geo-orb");
            art.add(orb);
        }
        hero.add(copy, art);

        var stats = new HorizontalLayout(stat("01", "Materi belajar", String.valueOf(materi.size()), "Topik tersedia"),
                stat("02", JENIS_BANGUN, String.valueOf(Bangun.values().length), "Bangun ruang dikenali"),
                stat("03", "Kuis selesai", String.valueOf(jumlahKuis), "Riwayat tersimpan"),
                stat("04", "Nilai terbaik", jumlahKuis == 0 ? "—" : String.valueOf(terbaik), "Dari semua kuis"));
        stats.addClassName("geo-stats");
        stats.setWidthFull();

        var hariIni = Bangun.values()[LocalDate.now().getDayOfYear() % Bangun.values().length];
        var glyph = new Div(new Span(hariIni.ikon));
        glyph.addClassName("geo-daily-glyph");
        var teksHariIni = new Div(new Span("BANGUN RUANG HARI INI"), new H3(hariIni.label),
                new Paragraph(hariIni.kategori + " • " + hariIni.rumusVolume));
        teksHariIni.addClassName("geo-daily-text");
        var lihat = new Button("Lihat materinya →", e -> keMateri(hariIni));
        lihat.addClassName("geo-card-button");
        var fokus = new Div(glyph, teksHariIni, lihat);
        fokus.addClassName("geo-daily-card");

        int target = Math.min(jumlahKuis, 5);
        var fill = new Div();
        fill.addClassName("geo-progress-fill");
        fill.getStyle().set("width", (target * 20) + "%");
        var bar = new Div(fill);
        bar.addClassName("geo-progress");
        var lencana = new Div(
                badge("🌱", "Pemula", "Selesaikan 1 kuis", jumlahKuis >= 1),
                badge("🧭", "Penjelajah", "Selesaikan 5 kuis", jumlahKuis >= 5),
                badge("🏆", "Ahli Bangun Ruang", "Raih nilai 100", terbaik >= 100));
        lencana.addClassName("geo-badge-row");
        var misi = new Div(new Span("MISI BELAJAR"), new H3("Selesaikan 5 kuis (" + target + "/5)"), bar, lencana);
        misi.addClassName("geo-mission-card");
        var insight = new HorizontalLayout(fokus, misi);
        insight.addClassName("geo-insight-row");
        insight.setWidthFull();

        var head = sectionHeading("Mulai dari sini", "Pilih jalur belajar yang ingin kamu jelajahi.");
        var shortcuts = new HorizontalLayout(actionCard("▦", "Jelajahi materi", "Kenali bentuk, sifat, dan rumus bangun ruang.", "Buka materi", () -> ke(MATERI)),
                actionCard("∑", JUDUL_KALKULATOR, "Masukkan ukuran dan hitung volume secara langsung.", "Coba kalkulator", () -> ke(KALKULATOR)),
                actionCard("✓", "Uji pemahaman", "Kerjakan latihan pilihan ganda dan simpan nilaimu.", "Pilih kuis", () -> ke(MATERI)));
        shortcuts.addClassName("geo-shortcuts");

        var galeriTitle = sectionHeading("Galeri bangun ruang", "Ketuk salah satu bangun untuk langsung melihat materinya.");
        var galeri = new Div();
        galeri.addClassName("geo-shape-gallery");
        for (Bangun b : Bangun.values()) {
            var chip = new Button(b.ikon + "  " + b.label, e -> keMateri(b));
            chip.addClassName("geo-shape-chip");
            chip.addClassName("geo-cat-" + kelasKategori(b));
            galeri.add(chip);
        }

        var recentTitle = sectionHeading("Materi pilihan", "Lanjutkan belajar dengan topik yang tersedia.");
        var cards = new HorizontalLayout();
        cards.addClassName("geo-material-grid");
        for (Materi m : materi.stream().limit(8).toList()) cards.add(materiCard(m));
        var references = new Div();
        references.addClassName("geo-reference-panel");
        references.add(new H3("Referensi belajar tambahan"),
                new Paragraph("Gunakan sumber berikut untuk melihat visualisasi dan memperdalam rumus. Materi inti tetap tersedia di GeoLab."));
        var visual = new Anchor("https://bgtkriau.kemendikdasmen.go.id/simgidu/bangun_ruang/bangun_ruang.html", "Buka visualisasi bangun ruang 3D dan jaring-jaring — Kemendikdasmen");
        visual.setTarget("_blank");
        var book = new Anchor("https://repositori.kemendikdasmen.go.id/6962/1/buku%20guru%20matematika.pdf", "Baca buku panduan matematika — Kemendikdasmen");
        book.setTarget("_blank");
        references.add(visual, book);
        isi.add(hero, stats, insight, head, shortcuts, galeriTitle, galeri, recentTitle, cards, references);
    }

    private Div badge(String ikon, String nama, String syarat, boolean aktif) {
        var d = new Div(new Span(ikon), new H4(nama), new Paragraph(aktif ? "Terbuka ✓" : syarat));
        d.addClassName("geo-badge");
        d.addClassName(aktif ? "geo-badge-on" : "geo-badge-off");
        return d;
    }

    private String kelasKategori(Bangun b) {
        return switch (b.kategori) {
            case "Prisma" -> "prisma";
            case "Limas" -> "limas";
            case "Sisi lengkung" -> "lengkung";
            default -> "beraturan";
        };
    }

    private List<String> daftarKategori() {
        return Arrays.stream(Bangun.values()).map(b -> b.kategori).distinct().toList();
    }

    private String labelUkuran(String ukuran, String satuan) {
        String s = satuan == null ? "cm" : satuan;
        return ukuran + " (" + s + (ukuran.startsWith("luas") ? "²" : "") + ")";
    }

    private Div stat(String no, String title, String value, String note) {
        var d = new Div(new Span(no), new H4(title), new H2(value), new Paragraph(note));
        d.addClassName("geo-stat-card");
        return d;
    }

    private Div actionCard(String icon, String title, String desc, String cta, Runnable action) {
        var d = new Div();
        d.addClassName("geo-action-card");
        d.add(new Span(icon), new H3(title), new Paragraph(desc));
        var b = new Button(cta, e -> action.run());
        b.addClassName("geo-text-action");
        d.add(b);
        return d;
    }

    private Div sectionHeading(String title, String desc) {
        var d = new Div(new H2(title), new Paragraph(desc));
        d.addClassName("geo-section-heading");
        return d;
    }

    private Div materiCard(Materi m) {
        var d = new Div();
        d.addClassName("geo-material-card");
        if (m.imagePath() != null) {
            var img = new Image(m.imagePath(), m.bangun().label);
            img.addClassName("geo-material-image");
            d.add(img);
        } else {
            var ph = new Div(new Span(m.bangun().ikon));
            ph.addClassName("geo-material-placeholder");
            d.add(ph);
        }
        var label = new Span(m.bangun().ikon + "  " + m.bangun().label);
        label.addClassName("geo-topic-label");
        label.addClassName("geo-cat-" + kelasKategori(m.bangun()));
        d.add(label, new H3(m.judul()), new Paragraph(ringkas(m.isi())));
        var b = new Button("Pelajari materi →", e -> ke("materi/" + m.id()));
        b.addClassName("geo-card-button");
        d.add(b);
        return d;
    }

    private String ringkas(String teks) {
        String r = teks.replace('\n', ' ');
        return r.length() > 125 ? r.substring(0, 122) + "..." : r;
    }

    void daftarMateri() {
        daftarMateriFilter(null);
    }

    void daftarMateriFilter(Bangun awal) {
        isi.removeAll();
        isi.add(sectionHeading("Perpustakaan materi", "Pilih topik yang ingin dipelajari. Gunakan pencarian untuk menemukan materi lebih cepat."));
        var cari = new TextField();
        cari.setPlaceholder("Cari materi atau bentuk bangun ruang...");
        cari.setClearButtonVisible(true);
        cari.setWidthFull();
        var urut = new ComboBox<>("Urutkan", UrutMateri.values());
        urut.setItemLabelGenerator(v -> switch (v) { case TERBARU -> "Terbaru"; case JUDUL -> "Nama materi"; case BANGUN -> JENIS_BANGUN; });
        urut.setValue(UrutMateri.TERBARU);
        var filter = new ComboBox<Bangun>(JENIS_BANGUN, Bangun.values());
        filter.setItemLabelGenerator(x -> x.ikon + "  " + x.label);
        filter.setPlaceholder("Semua jenis");
        filter.setClearButtonVisible(true);
        if (awal != null) filter.setValue(awal);
        var kategori = new ComboBox<String>("Kategori");
        kategori.setItems(daftarKategori());
        kategori.setPlaceholder("Semua kategori");
        kategori.setClearButtonVisible(true);
        var tools = new HorizontalLayout(cari, kategori, filter, urut);
        tools.addClassName("geo-filter-bar");
        tools.setWidthFull();
        var hasil = new HorizontalLayout();
        hasil.addClassName("geo-material-grid");
        Runnable muat = () -> {
            hasil.removeAll();
            for (Materi m : geo.materi(cari.getValue(), urut.getValue()))
                if ((filter.getValue() == null || filter.getValue() == m.bangun())
                        && (kategori.getValue() == null || kategori.getValue().equals(m.bangun().kategori))) hasil.add(materiCard(m));
            if (hasil.getComponentCount() == 0) hasil.add(new Paragraph("Materi tidak ditemukan. Coba kata kunci lain."));
        };
        cari.addValueChangeListener(e -> muat.run());
        urut.addValueChangeListener(e -> muat.run());
        filter.addValueChangeListener(e -> muat.run());
        kategori.addValueChangeListener(e -> muat.run());
        if (user.admin()) {
            var tambah = new Button("＋ Tambah materi", e -> ke(KELOLA));
            tambah.addClassName(TOMBOL_UTAMA);
            isi.add(tambah);
        }
        isi.add(tools, hasil);
        muat.run();
    }

    void form(Materi lama) {
        isi.removeAll();
        isi.add(sectionHeading(lama == null ? "Tambah materi baru" : "Perbarui materi", "Lengkapi judul, jenis bangun, isi pembelajaran, dan gambar pendukung."));
        var judul = new TextField("Judul materi");
        judul.setWidthFull();
        var bangun = new ComboBox<Bangun>("Jenis bangun ruang", Bangun.values());
        bangun.setItemLabelGenerator(x -> x.ikon + "  " + x.label);
        bangun.setWidthFull();
        var teks = new TextArea("Isi materi");
        teks.setWidthFull();
        teks.setMinHeight("220px");
        String[] gambar = {lama == null ? null : lama.imagePath()};
        if (lama != null) { judul.setValue(lama.judul()); bangun.setValue(lama.bangun()); teks.setValue(lama.isi()); }
        var simpan = new Button("Simpan materi", e -> Aksi.jalan(() -> {
            geo.simpan(user, new Materi(lama == null ? null : lama.id(), judul.getValue(), bangun.getValue(), teks.getValue(), gambar[0]));
            Notification.show("Materi berhasil disimpan."); ke(MATERI);
        }));
        simpan.addClassName(TOMBOL_UTAMA);
        isi.add(judul, bangun, teks, new Span("Gambar pendukung (PNG/JPG/WEBP, maks. 5 MB)"), Aksi.unggah(storage, gambar),
                new HorizontalLayout(simpan, new Button("Batal", e -> ke(MATERI))));
    }

    void buka(Materi m) {
        isi.removeAll();
        var back = new Button("← Kembali ke materi", e -> ke(MATERI));
        back.addClassName("geo-back-button");
        var intro = new Div(new Span(m.bangun().ikon + "  " + m.bangun().label + " • " + m.bangun().kategori), new H1(m.judul()), new Paragraph("Pelajari konsep dan rumus berikut, lalu kerjakan kuis untuk menguji pemahaman."));
        intro.addClassName("geo-lesson-intro");
        var quizTitle = sectionHeading("Latihan pemahaman", "Pilih satu jawaban yang paling tepat pada setiap soal.");
        var daftarSoal = geo.soal(m.id());
        var pilihan = new ArrayList<RadioButtonGroup<String>>();
        var quiz = daftarKuis(daftarSoal, pilihan);
        isi.add(back, intro, kartuPelajaran(m), formulaCard(m.bangun()), quizTitle, quiz,
                tombolKumpul(m, pilihan), aksiAdmin(m, daftarSoal));
    }

    private Div kartuPelajaran(Materi m) {
        var lesson = new Div();
        lesson.addClassName("geo-lesson-card");
        if (m.imagePath() != null) {
            var img = new Image(m.imagePath(), m.judul());
            img.addClassName("geo-lesson-image");
            img.addClickListener(e -> new ImagePreviewDialog(m.judul(), m.imagePath()).open());
            lesson.add(img);
        }
        lesson.add(new H2("Konsep dasar"));
        for (String baris : m.isi().split("\\n")) {
            if (!baris.isBlank()) lesson.add(new Paragraph(baris));
        }
        return lesson;
    }

    private VerticalLayout daftarKuis(List<Soal> daftarSoal, List<RadioButtonGroup<String>> pilihan) {
        var quiz = new VerticalLayout();
        quiz.addClassName("geo-quiz-list");
        int nomor = 1;
        for (Soal s : daftarSoal) {
            var kartu = new VerticalLayout();
            kartu.addClassName("geo-question-card");
            kartu.add(new H4(String.format("Pertanyaan %02d", nomor++)), new Paragraph(s.pertanyaan()));
            var r = new RadioButtonGroup<String>();
            r.setItems("A. " + s.opsiA(), "B. " + s.opsiB(), "C. " + s.opsiC(), "D. " + s.opsiD());
            r.setWidthFull();
            pilihan.add(r);
            kartu.add(r);
            quiz.add(kartu);
        }
        return quiz;
    }

    private Button tombolKumpul(Materi m, List<RadioButtonGroup<String>> pilihan) {
        var submit = new Button("Kumpulkan jawaban", e -> Aksi.jalan(() -> {
            if (pilihan.isEmpty()) throw new DomainException("Belum ada soal untuk materi ini.");
            var jawaban = pilihan.stream().map(r -> r.getValue() == null ? null : r.getValue().substring(0, 1)).toList();
            tampilHasil(geo.nilai(user, m, jawaban));
        }));
        submit.addClassName(TOMBOL_UTAMA);
        return submit;
    }

    private void tampilHasil(int nilai) {
        var dialog = new Dialog();
        dialog.addClassName("geo-result-dialog");
        var box = new VerticalLayout(new Span("HASIL KUIS"), new H1(nilai + "/100"),
                new H3(pesanNilai(nilai)),
                new Paragraph("Nilai sudah tersimpan di riwayat kuismu."), new Button("Lihat riwayat", ev -> { dialog.close(); ke(RIWAYAT); }),
                new Button("Tutup", ev -> dialog.close()));
        box.setAlignItems(Alignment.CENTER);
        dialog.add(box);
        dialog.open();
    }

    private HorizontalLayout aksiAdmin(Materi m, List<Soal> daftarSoal) {
        var adminActions = new HorizontalLayout();
        if (!user.admin()) return adminActions;
        adminActions.add(new Button("Ubah materi", e -> form(m)),
                new Button("Hapus materi", e -> Aksi.jalan(() -> { geo.hapusMateri(user, m.id()); ke(MATERI); Notification.show("Materi dihapus."); })),
                new Button("Tambah soal", e -> formSoal(m, null)), new Button("Buat soal dengan AI", e -> formAi(m)));
        for (Soal s : daftarSoal) {
            adminActions.add(new Button("Edit soal #" + s.id(), e -> formSoal(m, s)),
                    new Button("Hapus soal #" + s.id(), e -> Aksi.jalan(() -> {
                        geo.hapusSoal(user, s.id()); buka(m); Notification.show("Soal berhasil dihapus.");
                    })));
        }
        return adminActions;
    }

    private static String pesanNilai(int nilai) {
        if (nilai >= 80) return "Hebat! Pemahamanmu sangat baik.";
        if (nilai >= 60) return "Bagus, terus tingkatkan.";
        return "Ayo pelajari kembali materinya.";
    }

    private static String keteranganNilai(int nilai) {
        if (nilai >= 80) return "Sangat baik";
        if (nilai >= 60) return "Terus berlatih";
        return "Perlu mengulang materi";
    }

    private Div formulaCard(Bangun b) {
        String volume = b.rumusVolume;
        String luas = switch (b) {
            case KUBUS -> "L = 6 × s²";
            case BALOK -> "L = 2(pl + pt + lt)";
            case TABUNG -> "L = 2πr(r + t)";
            case KERUCUT -> "L = πr(r + s)";
            case BOLA -> "L = 4 × π × r²";
            case SETENGAH_BOLA -> "L = 3 × π × r²";
            case PRISMA, PRISMA_SEGITIGA_SAMA_SISI, PRISMA_SEGIEMPAT, PRISMA_SEGIENAM, PRISMA_SEGILIMA ->
                    "L = 2 × luas alas + keliling alas × tinggi prisma";
            case KERUCUT_TERPANCUNG -> "L = π(R² + r²) + π(R + r) × s";
            case LIMAS_TERPANCUNG -> "L = luas alas bawah + luas alas atas + jumlah luas sisi tegak";
            case TORUS -> "L = 4π² × R × r";
            case TABUNG_BERONGGA -> "L = 2π(R + r) × t + 2π(R² − r²)";
            case TETRAHEDRON -> "L = √3 × a²";
            case OKTAHEDRON -> "L = 2√3 × a²";
            case ELIPSOID -> "Tidak ada rumus sederhana (membutuhkan integral eliptik)";
            default -> "L = luas alas + jumlah luas sisi tegak";
        };
        var d = new Div(new Span("RUMUS PENTING"), new H3("Volume"), new Paragraph(volume), new H3("Luas permukaan"), new Paragraph(luas),
                new Paragraph("Keterangan: s, a = sisi, p = panjang, l = lebar, t = tinggi, T = tinggi prisma, r dan R = jari-jari, π ≈ 3,14 atau 22/7."));
        d.addClassName("geo-formula-card");
        return d;
    }

    private void formSoal(Materi m, Soal lama) {
        isi.removeAll();
        isi.add(sectionHeading(lama == null ? "Tambah soal" : "Edit soal", "Buat pertanyaan pilihan ganda dengan empat pilihan jawaban."));
        var q = new TextArea("Pertanyaan"); q.setWidthFull();
        var a = new TextField("Opsi A");
        var b = new TextField("Opsi B");
        var c = new TextField("Opsi C");
        var d = new TextField("Opsi D");
        var j = new ComboBox<String>("Jawaban benar", "A", "B", "C", "D");
        if (lama != null) { q.setValue(lama.pertanyaan()); a.setValue(lama.opsiA()); b.setValue(lama.opsiB()); c.setValue(lama.opsiC()); d.setValue(lama.opsiD()); j.setValue(lama.jawaban()); }
        for (var f : List.of(a,b,c,d)) f.setWidthFull();
        isi.add(q, a, b, c, d, j, new Button("Simpan soal", e -> Aksi.jalan(() -> {
            geo.simpan(user, new Soal(lama == null ? null : lama.id(), m.id(), q.getValue(), a.getValue(), b.getValue(), c.getValue(), d.getValue(), j.getValue()));
            buka(m); Notification.show("Soal berhasil disimpan.");
        })), new Button("Batal", e -> buka(m)));
    }

    private void formAi(Materi m) {
        isi.removeAll();
        isi.add(sectionHeading("Asisten pembuat soal AI", "AI akan membuat draf. Periksa dahulu sebelum menyimpannya ke bank soal."));
        var prompt = new TextArea("Instruksi untuk AI");
        prompt.setWidthFull(); prompt.setMinHeight("130px");
        prompt.setValue("Buat 5 soal pilihan ganda tingkat mudah hingga sedang tentang " + m.judul() + ". Pastikan perhitungan dan kunci jawaban benar.");
        var draf = new ArrayList<AiSoal>();
        var pratinjau = new VerticalLayout(); pratinjau.addClassName("geo-quiz-list");
        var simpan = new Button("Simpan semua draf", e -> Aksi.jalan(() -> { geo.simpanSoalAi(user, m.id(), draf); buka(m); Notification.show("Draf AI berhasil disimpan."); }));
        simpan.addClassName(TOMBOL_UTAMA); simpan.setVisible(false);
        var buat = new Button("Buat draf soal", e -> Aksi.jalan(() -> {
            draf.clear(); draf.addAll(geo.buatSoalAi(user, prompt.getValue())); pratinjau.removeAll();
            int i = 1;
            for (AiSoal s : draf) {
                var card = new VerticalLayout(new H4("Draf " + i++), new Paragraph(s.pertanyaan()),
                        new Paragraph("A. " + s.opsiA()), new Paragraph("B. " + s.opsiB()),
                        new Paragraph("C. " + s.opsiC()), new Paragraph("D. " + s.opsiD()),
                        new Span("Kunci jawaban: " + s.jawaban()));
                card.addClassName("geo-question-card"); pratinjau.add(card);
            }
            simpan.setVisible(true);
        }));
        buat.addClassName(TOMBOL_UTAMA);
        isi.add(prompt, new HorizontalLayout(buat, simpan), pratinjau, new Button("Kembali", e -> buka(m)));
    }

    void kalkulator() {
        isi.removeAll();
        isi.add(sectionHeading(JUDUL_KALKULATOR, "Pilih bangun ruang, pilih satuan, masukkan ukuran, dan dapatkan hasil perhitungan."));
        var bangun = new ComboBox<Bangun>("Pilih bangun ruang", Bangun.values());
        bangun.setItemLabelGenerator(x -> x.ikon + "  " + x.label);
        bangun.setWidthFull();
        var satuan = new ComboBox<String>("Satuan panjang", "mm", "cm", "m");
        satuan.setValue("cm");
        var pilih = new HorizontalLayout(bangun, satuan);
        pilih.setWidthFull();
        pilih.expand(bangun);
        var info = new Div();
        info.addClassName("geo-shape-info");
        var kolom = new VerticalLayout();
        kolom.addClassName("geo-calculator-fields");
        var hasil = new Div();
        hasil.addClassName("geo-calculator-result");
        var input = new ArrayList<NumberField>();
        bangun.addValueChangeListener(e -> ubahBangun(e.getValue(), satuan.getValue(), info, kolom, hasil, input));
        satuan.addValueChangeListener(e -> ubahSatuan(bangun.getValue(), satuan.getValue(), input));
        var hitung = new Button("Hitung volume", e -> Aksi.jalan(() -> hitungVolume(bangun.getValue(), satuan.getValue(), input, hasil)));
        hitung.addClassName(TOMBOL_UTAMA);
        var panel = new VerticalLayout(pilih, info, kolom, hitung, hasil);
        panel.addClassName("geo-calculator-panel");
        panel.setMaxWidth("680px");
        isi.add(panel);
    }

    private void ubahBangun(Bangun b, String sat, Div info, VerticalLayout kolom, Div hasil, List<NumberField> input) {
        kolom.removeAll();
        input.clear();
        hasil.removeAll();
        info.removeAll();
        if (b == null) return;
        info.add(new Span(b.ikon), new H3(b.label), new Paragraph(b.kategori + " • " + b.rumusVolume));
        for (String u : b.ukuran()) {
            var f = new NumberField(labelUkuran(u, sat));
            f.setMin(0.000001);
            f.setWidthFull();
            input.add(f);
            kolom.add(f);
        }
    }

    private void ubahSatuan(Bangun b, String sat, List<NumberField> input) {
        if (b == null) return;
        String[] nama = b.ukuran();
        for (int i = 0; i < input.size(); i++) input.get(i).setLabel(labelUkuran(nama[i], sat));
    }

    private static double faktorSatuan(String sat) {
        return switch (sat) { case "mm" -> 0.1; case "m" -> 100.0; default -> 1.0; };
    }

    private void hitungVolume(Bangun b, String satuan, List<NumberField> input, Div hasil) {
        if (b == null) throw new DomainException("Pilih bangun ruang terlebih dahulu.");
        String sat = satuan == null ? "cm" : satuan;
        double[] ukuran = input.stream().mapToDouble(f -> f.getValue() == null ? 0 : f.getValue()).toArray();
        double volume = b.volume(ukuran);
        double faktor = faktorSatuan(sat);
        double liter = volume * faktor * faktor * faktor / 1000.0;
        var idn = Locale.forLanguageTag("id-ID");
        hasil.removeAll();
        hasil.add(new Span("HASIL PERHITUNGAN"), new H1(String.format(idn, "%,.2f %s³", volume, sat)),
                new Paragraph("Volume " + b.label + " berhasil dihitung."),
                new Paragraph(String.format(idn, "Setara dengan %,.4f liter.", liter)));
    }

    void riwayat() {
        isi.removeAll();
        isi.add(sectionHeading(JUDUL_RIWAYAT, "Lihat hasil latihan yang pernah kamu kerjakan."));
        var data = geo.riwayat(user);
        if (data.isEmpty()) { var empty = new Div(new H3("Belum ada riwayat"), new Paragraph("Selesaikan latihan pada salah satu materi untuk melihat hasilnya di sini."), new Button("Cari materi", e -> ke(MATERI))); empty.addClassName("geo-empty-state"); isi.add(empty); return; }
        var grid = new VerticalLayout(); grid.addClassName("geo-history-list");
        for (Hasil h : data) {
            var nilai = new H2(h.nilai() + "/100"); nilai.addClassName("geo-history-score");
            var row = new HorizontalLayout(new VerticalLayout(new H3(h.judul()), new Span(keteranganNilai(h.nilai()))), nilai);
            row.addClassName("geo-history-row"); row.setWidthFull(); row.setAlignItems(Alignment.CENTER); row.expand(row.getComponentAt(0)); grid.add(row);
        }
        isi.add(grid);
    }

    void profil() {
        isi.removeAll();
        isi.add(sectionHeading("Profil akun", "Perbarui informasi pribadi dan keamanan akunmu."));
        var nama = new TextField("Nama lengkap"); nama.setValue(user.fullName()); nama.setWidthFull();
        var foto = new String[]{user.photoPath()};
        if (user.photoPath() != null) { var img = new Image(user.photoPath(), "Foto profil"); img.addClassName("geo-profile-photo"); isi.add(img); }
        var lama = new PasswordField("Password saat ini");
        var baru = new PasswordField("Password baru (minimal 8 karakter)");
        lama.setWidthFull(); baru.setWidthFull();
        var simpanProfil = new Button("Simpan profil", e -> Aksi.jalan(() -> { user = geo.ubahProfil(user, nama.getValue(), foto[0]); Aksi.set(user); Notification.show("Profil berhasil diperbarui."); }));
        simpanProfil.addClassName(TOMBOL_UTAMA);
        var ganti = new Button("Perbarui password", e -> Aksi.jalan(() -> { user = geo.ubahPassword(user, lama.getValue(), baru.getValue()); Aksi.set(user); lama.clear(); baru.clear(); Notification.show("Password berhasil diperbarui."); }));
        ganti.addClassName(TOMBOL_UTAMA);
        var panel = new VerticalLayout(new H3("Informasi akun"), new Span("Username: " + user.username()), new Span("Peran: " + user.role()), nama,
                new Span("Foto profil (PNG/JPG/WEBP, maks. 5 MB)"), Aksi.unggah(storage, foto), simpanProfil,
                new H3("Keamanan"), lama, baru, ganti);
        panel.addClassName("geo-profile-panel"); panel.setMaxWidth("700px"); isi.add(panel);
    }
}