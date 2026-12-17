# GeoLab — Proyek Akhir PBO 2026

GeoLab adalah aplikasi web pembelajaran bangun ruang yang dibuat menggunakan Java 25, Spring Boot 4.1.2, Vaadin 25.3.4, JDBC, dan H2 untuk mode lokal. PostgreSQL disiapkan untuk lingkungan produksi.

## Fitur aplikasi

- Halaman masuk dan daftar akun dengan password BCrypt.
- Hak akses `ADMIN` dan `USER`.
- Dashboard dengan ringkasan materi dan aktivitas kuis.
- Perpustakaan materi dengan pencarian, filter jenis bangun, dan pengurutan.
- Materi bangun ruang, rumus volume dan luas permukaan, gambar pendukung, dan zoom gambar.
- Latihan pilihan ganda yang menghitung nilai dan menyimpan riwayat.
- Kalkulator volume untuk kubus, balok, tabung, kerucut, bola, prisma segitiga, dan limas segi empat.
- Admin dapat menambah, mengubah, dan menghapus materi serta soal.
- Admin dapat meminta AI membuat draf soal, memeriksa pratinjau, lalu menyimpan soal.
- Pengaturan profil, foto profil, dan perubahan password.

## Menjalankan di Windows

1. Pasang JDK 25 dan pastikan `java -version` menunjukkan versi 25.
2. Ekstrak folder proyek.
3. Jalankan `JALANKAN.bat`, atau jalankan perintah berikut dari folder yang berisi `pom.xml`:

   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=lokal"
   ```

4. Tunggu sampai muncul `Started App`, kemudian buka <http://localhost:8080>.

Mode lokal memakai H2 berbasis file di folder `data/`, sehingga PostgreSQL tidak perlu dipasang untuk mencoba aplikasi. Untuk mempertahankan akun, materi, dan riwayat dari instalasi lama, salin folder `data/` dan `uploads/` dari proyek lama ke folder proyek baru sebelum menjalankan aplikasi. Nama file database lokal sengaja dipertahankan agar data lama tetap dapat dibaca.

## Akun admin lokal

- Username: `admin`
- Password: `admin12345`

Ganti password contoh ini sebelum aplikasi dipakai pada lingkungan yang dapat diakses orang lain. Akun yang didaftarkan melalui halaman daftar otomatis mendapat role `USER`.

## Materi bawaan

Aplikasi menyiapkan 21 materi dan 77 soal pilihan ganda: kubus, balok, tabung, kerucut, bola, prisma segitiga, dan limas segi empat. Gambar pendukung untuk bangun ruang juga disertakan. Data awal hanya dimasukkan jika judul materi belum ada, sehingga materi yang sudah ditambahkan pengguna tidak sengaja ditimpa saat aplikasi dimulai kembali.

## Fitur AI

Fitur AI memerlukan layanan AI eksternal yang kompatibel dengan format OpenAI. Salin `.env.example` menjadi `.env`, lalu isi `OPENAI_ENDPOINT`, `OPENAI_KEY`, dan `OPENAI_MODEL` sesuai penyedia yang kamu gunakan. Jangan commit atau membagikan `.env` karena berisi API key.

## PostgreSQL / deployment

Konfigurasi produksi menggunakan variabel `DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USERNAME`, `DB_PASSWORD`, `ROOT_USERNAME`, `ROOT_PASSWORD`, `UPLOAD_DIR`, dan `APP_PORT`. Jenkins, SonarQube, Trivy, dan deployment Delcom tetap memerlukan server serta kredensial dari kelas atau pemilik proyek.

## Panduan Jenkins, SonarQube, dan deploy

Lihat `PANDUAN-DEPLOY.md`. Port bawaan di luar mode lokal adalah 5701 (dapat diubah dengan `APP_PORT`).

## Testing dan status validasi

Unit test awal untuk aturan domain, validasi entitas, perhitungan volume, dan use case sudah ditambahkan. Target JaCoCo 100% dari spesifikasi tugas belum boleh dianggap tercapai sebelum seluruh test dijalankan dengan JDK 25 dan laporan coverage diperiksa. Pipeline Jenkins juga belum dinyatakan lulus. Jalankan `mvn clean verify` di lingkungan JDK 25 untuk melihat hasil aktual.

## Struktur arsitektur

- `domain`: entitas, aturan, exception, dan kontrak repository.
- `usecase`: alur bisnis pembelajaran, akun, kuis, dan AI.
- `adapter`: JDBC, BCrypt, penyimpanan file, dan integrasi AI.
- `framework`: halaman Vaadin, navigasi, dan interaksi pengguna.


## Referensi pembelajaran eksternal

- [SimuMath 3D — Bangun Ruang, Kemendikdasmen](https://bgtkriau.kemendikdasmen.go.id/simgidu/bangun_ruang/bangun_ruang.html): visualisasi bangun ruang, rumus, dan jaring-jaring.
- [Buku Guru Matematika Kelas VIII, repositori Kemendikdasmen](https://repositori.kemendikdasmen.go.id/6962/1/buku%20guru%20matematika.pdf): ringkasan rumus volume dan luas permukaan kubus, balok, prisma, dan limas.
- [Modul Bangun Ruang, repositori Kemendikdasmen](https://repositori.kemendikdasmen.go.id/5571/1/Modul%20SMA%20KK%20D%20rev.1.pdf): pengantar bangun ruang sisi datar dan lengkung.

Referensi eksternal ditampilkan sebagai bahan pendalaman; konten lokal pada aplikasi tetap dapat ditambah atau diedit oleh akun ADMIN.
