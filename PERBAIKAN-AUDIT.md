# Catatan Perbaikan Audit Web Grading

Axe: title (@PageTitle di semua route), main landmark (role=main), h1 (otomatis jika halaman belum punya), konten dalam landmark (navigation/banner/main).
Lighthouse: robots.txt valid, meta description, favicon, font Google dihapus (render-blocking), cache 1 tahun untuk /VAADIN/build/*, kompresi gzip, lang=id.
Belum diuji kompilasi (butuh JDK 25 + Maven). Jalankan: mvn clean verify
