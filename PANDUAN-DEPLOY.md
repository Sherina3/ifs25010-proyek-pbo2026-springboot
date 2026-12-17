# Panduan Jenkins, SonarQube, dan Deploy GeoLab

## 1. Alamat halaman (path)
| Menu | Path |
|---|---|
| Beranda | `/` |
| Materi (bisa `?bangun=KUBUS`) | `/materi` |
| Detail materi | `/materi/{id}` |
| Kalkulator | `/kalkulator` |
| Riwayat kuis | `/riwayat` |
| Profil | `/profil` |
| Kelola materi (ADMIN) | `/kelola` |
| Masuk / Daftar | `/login`, `/register` |

## 2. Variabel lingkungan aplikasi (isi di platform deploy)
`DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USERNAME`, `DB_PASSWORD`, `ROOT_USERNAME`, `ROOT_PASSWORD`,
`UPLOAD_DIR`, `APP_PORT` (bawaan 5701), serta opsional `OPENAI_ENDPOINT`, `OPENAI_KEY`, `OPENAI_MODEL`.
Jangan menaruh nilai rahasia di repository. Folder `UPLOAD_DIR` harus dapat ditulis (dan sebaiknya persisten).

## 3. Jenkins (satu kali)
1. Manage Jenkins > System > Global properties > Environment variables, tambahkan:
   `URL_REDEPLOY`, `URL_PROGRESS`, `DEPLOY_TOKEN`, `WEBSITE_ID` (dari Delcom).
2. Manage Jenkins > System > SonarQube servers: nama server harus persis `SonarQube`, lengkap dengan token.
3. Di SonarQube buat webhook ke `http://<jenkins>/sonarqube-webhook/` agar stage Quality Gate tidak menggantung.
4. Plugin yang dibutuhkan: Docker Pipeline, SonarQube Scanner, Warnings Next Generation, Pipeline Utility Steps (`readJSON`), JUnit.
5. Buat job Pipeline (Pipeline script from SCM) yang menunjuk repository ini dan `Jenkinsfile`.

## 4. SonarQube
Pastikan `sonar.projectKey` di `sonar-project.properties` sama dengan project key di SonarQube.
Laporan JaCoCo dibaca dari `target/site/jacoco/jacoco.xml` (dibuat oleh `mvn clean verify`).

## 5. Urutan pipeline
Checkout > Validasi Konfigurasi > Build & Test (JaCoCo 100%) > Trivy > SonarQube > Quality Gate > Package > Publish > Deploy.

## 6. Docker (jika platform menerima Dockerfile)
```
docker build -t geolab .
docker run -p 5701:5701 -e DB_USERNAME=... -e DB_PASSWORD=... -e ROOT_PASSWORD=... geolab
```
