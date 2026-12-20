# Catatan Perbaikan Audit Web Grading

## Axe Core
- document-title: <title> statis dipasang di index.html lewat HalamanIndexListener, ditambah @PageTitle di setiap route.
- landmark-one-main / region: role=main pada tiap halaman, role=navigation (sidebar) dan role=banner (topbar);
  indikator koneksi Vaadin dijadikan region bernama; halaman 404 kustom (HalamanTidakDitemukanView) agar
  alamat tak dikenal (mis. /todos, /profile) juga lolos.
- page-has-heading-one: setiap halaman punya H1 (otomatis jika belum ada) dan halaman 404 punya H1.

## Lighthouse
- robots.txt valid (RobotsController + file statis), meta description (@Meta), favicon, lang=id,
  font Google dihapus (render-blocking), cache 1 tahun untuk /VAADIN/build/*, kompresi gzip.

Uji: mvnw clean verify -Pproduction
