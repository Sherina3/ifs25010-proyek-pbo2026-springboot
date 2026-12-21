# Catatan Perbaikan Audit Web Grading

## Axe Core
- document-title: <title> statis dipasang di index.html (HalamanIndexListener) + @PageTitle di setiap route.
- landmark-one-main / region: role=main pada tiap halaman, role=navigation (sidebar), role=banner (topbar);
  indikator koneksi Vaadin disembunyikan saat online (CSS) dan diberi role=region saat tampil;
  halaman 404 kustom (HalamanTidakDitemukanView) agar alamat tak dikenal (/todos, /profile, /dashboard) lolos.
- page-has-heading-one: setiap halaman punya H1 (otomatis jika belum ada), termasuk halaman 404.

## Lighthouse
- SEO: <title>, meta description (@Meta), robots.txt valid, lang=id.
- Performance: font Google dihapus (render-blocking), kerangka awal ringan (aria-hidden) agar
  FCP/Speed Index lebih cepat, cache 1 tahun untuk /VAADIN/build/*, kompresi gzip.
- Best Practices: favicon tersedia.

Uji: mvnw clean verify -Pproduction
