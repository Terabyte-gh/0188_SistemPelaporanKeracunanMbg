# Sistem Pelaporan Keracunan MBG (Android — Jetpack Compose)

Aplikasi Android berbasis **Kotlin** dan **Jetpack Compose** untuk pelaporan dugaan kasus keracunan pada program Makan Bergizi Gratis (MBG), lengkap dengan area pelapor publik tanpa login serta area admin terproteksi untuk pengelolaan status laporan dan monitoring rekap wilayah per kota.

| Informasi | Keterangan |
|---|---|
| **Nama Mahasiswa** | Syah Jehan Wonopatih |
| **NIM** | `20240140188` |
| **Program Studi** | Teknologi Informasi, Fakultas Teknik, Universitas Muhammadiyah Yogyakarta |
| **Mata Kuliah** | Pengembangan Aplikasi Mobile (PAM) |
| **Repositori Mobile** | [0188_SistemPelaporanKeracunanMbg](https://github.com/Terabyte-gh/0188_SistemPelaporanKeracunanMbg) |
| **Repositori API Pendamping** | [0188_API_SistemPelaporanKeracunanMbg](https://github.com/Terabyte-gh/0188_API_SistemPelaporanKeracunanMbg) |

> **Catatan Keselamatan & Medis (SRS 5.2):** Aplikasi ini hanya digunakan untuk pencatatan administratif laporan dugaan keracunan makanan. Aplikasi **bukan alat diagnosis medis** dan **bukan pengganti penanganan darurat**. Jika terdapat gejala keracunan akut, segera hubungi fasilitas kesehatan atau layanan gawat darurat (`119` / IGD terdekat).

---

## 1. Ruang Lingkup & Kepatuhan SRS v0.4

Seluruh implementasi mengacu 1-to-1 pada **46 Functional Requirements (FR)** dan **Non-Functional Requirements (Bab 5–6)** yang terdokumentasi di [SRS_LOCK.md](SRS_LOCK.md) dan [SRS_VERIFICATION_MATRIX.md](SRS_VERIFICATION_MATRIX.md):

- **Beranda Publik (`FR-HOME-01..04`)**: Langsung terbuka tanpa login dengan tombol utama **Buat Laporan**, akses menuju **Login Admin**, serta banner disclaimer keselamatan (`SRS 5.2`).
- **Form Pelaporan Publik (`FR-REPORT-01..15`)**: Tepat **4 field wajib** (`Nomor Telepon`, `Nama Sekolah`, `Kota`, `Tanggal & Waktu Kejadian`) tanpa input tambahan. Validasi client sebelum kirim mencakup pengecekan kolom kosong, format nomor telepon Indonesia (`^(?:\+62|62|0)[0-9]{8,13}$`), dan penolakan tanggal/waktu masa depan (aman zona waktu WIB/UTC). Konfirmasi sukses hanya tampil setelah backend mengembalikan `201 Created`; kegagalan jaringan memunculkan banner gagal + tombol **Coba Kirim Lagi**.
- **Autentikasi Admin (`FR-AUTH-01..07`)**: Login menggunakan username & kata sandi dengan pesan error ramah saat kredensial salah, penyimpanan sesi token via **Jetpack DataStore**, auto-clear sesi otomatis apabila server mengembalikan `401` pada endpoint `/api/admin/*`, serta Logout yang membersihkan token dan seluruh backstack navigasi agar tombol Back tidak dapat kembali ke layar admin.
- **Kelola Laporan Admin (`FR-MGMT-01..12`)**: Daftar laporan terstruktur menampilkan **7 informasi wajib** (`ID Laporan`, `Nomor Telepon`, `Nama Sekolah`, `Kota`, `Waktu Kejadian`, `Waktu Diterima`, `Status`) ditambah `updated_at`, tetap mempertahankan laporan berstatus `"Selesai"`, menyediakan kontrol ubah status hanya ke `"Diproses"` atau `"Selesai"`, tanpa fitur hapus/edit isi laporan.
- **Monitoring Wilayah per Kota (`FR-MON-01..08`)**: Rekap jumlah laporan aktif (`"Laporan Baru"` + `"Diproses"`) per kota dengan pull-to-refresh, tombol refresh manual, empty state jika seluruh laporan telah `"Selesai"`, dan label disclaimer wajib bahwa angka merupakan **jumlah laporan**, bukan jumlah korban atau kasus terkonfirmasi medis.

### Arsitektur & Teknologi Utama
- **UI & Navigasi**: Kotlin, Jetpack Compose, Material 3 (palet klinis healthcare, kontras WCAG AA, ikon vektor penuh tanpa emoji, motion tokens adaptif `prefers-reduced-motion`), Navigation Compose.
- **State & Data Layer**: MVVM (`ViewModel` + `StateFlow` + `Channel`), `PublicReportRepository` & `AdminRepository` terpisah, tanpa database lokal untuk menyimpan data laporan.
- **Jaringan & Keamanan**: Retrofit 2, OkHttp 4 (`AuthInterceptor`, batas timeout `<= 5 detik` sesuai NFR 5.1), Gson, `coreLibraryDesugaring` (`java.time.*` aman untuk `minSdk 24`), `network_security_config.xml` (wajib HTTPS pada build release, cleartext HTTP terbatas pada debug), `allowBackup="false"` dengan pengecualian direktori `datastore/`, serta R8 minification & penghapusan log debug di rilis.

---

## 2. Cara Menjalankan Aplikasi

### Prasyarat
- Android Studio terbaru + JDK 17+
- Backend REST API (`0188_API_SistemPelaporanKeracunanMbg`) dan PostgreSQL sudah berjalan

### Konfigurasi `BASE_URL` (`local.properties`)
Salin contoh konfigurasi dari [local.properties.example](local.properties.example) ke `local.properties` (file diabaikan oleh `.gitignore`):

1. **Android Emulator (default):**
   ```properties
   BASE_URL=http://10.0.2.2:3000/
   ```
2. **HP Fisik Android via Wi-Fi LAN saat demo** (ganti `<IP_LAN>` dengan IPv4 laptop/server yang menjalankan API):
   ```properties
   BASE_URL=http://<IP_LAN>:3000/
   ```
3. **Build Release / Produksi (wajib HTTPS sesuai SRS 5.3.3):**
   ```properties
   PROD_BASE_URL=https://api.pelaporan-mbg.id/
   ```

### Akun Admin Demo Default
- **Username**: `admin`
- **Password**: `AdminMBG2026!` *(dapat diubah di `.env` repositori API sebelum menjalankan seeder)*

---

## 3. Pengujian & Verifikasi

```bash
# 1. Jalankan seluruh 46 JVM unit tests (Repository MockWebServer, DataStore, ISO-8601, Validator, ViewModel, NFR)
./gradlew testDebugUnitTest

# 2. Build APK Debug
./gradlew assembleDebug

# 3. Verifikasi kompilasi Compose UI Instrumented Tests
./gradlew compileDebugAndroidTestKotlin

# 4. Build APK Release (R8 minification + Lint Vital + HTTPS-only guard)
./gradlew assembleRelease
```

---

## 4. Progress Mingguan 

Berikut adalah linimasa pengembangan proyek **Sistem Pelaporan Keracunan MBG (Mobile)** yang direkonstruksi secara riil berdasarkan riwayat git commit (tanggal asli tanpa rekayasa):

📅 **(13 November 2026)**
- **Inisialisasi Proyek Android** ( `7f6e976` , `b819433` ): Pembuatan struktur proyek Android Studio dengan Kotlin + Jetpack Compose, konfigurasi Gradle wrapper, `AndroidManifest.xml`, serta persiapan awal proyek untuk integrasi backend Express & PostgreSQL.

📅 **(24 – 25 November 2026)**
- **Perancangan Sistem & Penyusunan SRS v0.1 – v0.2**: Analisis ruang lingkup sistem pelaporan dugaan keracunan MBG, pemetaan aktor (Pelapor Publik & Admin), serta perumusan kebutuhan fungsional awal *(fase dokumentasi SRS — belum ada commit kode)*.

📅 **(26 – 27 November 2026)**
- **Finalisasi Spesifikasi SRS v0.3 – v0.4**: Penguncian total **46 Functional Requirements** (`FR-HOME`, `FR-REPORT`, `FR-AUTH`, `FR-MGMT`, `FR-MON`), Non-Functional Requirements (Performance, Safety, Security), serta desain ERD/RAT murni 2 tabel (`admin` dan `laporan`) *(fase dokumentasi SRS — belum ada commit kode)*.

📅 **(18 Desember 2026)**
- **Penguncian Spesifikasi SRS** ( `9400d80` ): Penyusunan `SRS_LOCK.md` sebagai acuan tunggal 46 FR, skema 2 tabel terpusat, dan batasan keamanan aplikasi.
- **Konfigurasi Gradle, Keamanan Jaringan & Kontrak Domain/DTO** ( `29e8d0c` , `d8f27f7` , `d7235c4` , `0dd648c` ): Pembersihan dependency Room lokal, setup Retrofit/OkHttp/DataStore & `coreLibraryDesugaring`, kebijakan `network_security_config.xml` (wajib HTTPS di release, cleartext hanya di debug), pemodelan domain (`AppResult`, `AppError`, `IsoTimestampParser` aman `minSdk 24`), serta DTO & mapper 100% sinkron dengan `API_CONTRACT.md`.
- **Manajemen Sesi DataStore, AuthInterceptor, Repository & Unit Test** ( `ce4444c` , `da6f1fd` , `58a20db` , `7ecd805` , `bf1f5db` ): Implementasi `DataStoreAdminSessionStore`, `AuthInterceptor` dengan pembersihan sesi otomatis saat server mengembalikan `401` pada endpoint admin, pemisahan `PublicReportRepository` & `AdminRepository`, `ApiErrorMapper` Bahasa Indonesia anti-kebocoran detail teknis, perbaikan KDoc, serta unit test MockWebServer & DataStore.

📅 **(22 Desember 2026)**
- **Theme Healthcare Material 3, Motion Tokens & Komponen Dasar** ( `40488a4` , `1a87768` , `42a2310` , `2f1bc30` , `4d9aa6d` ): Penambahan Navigation Compose, Lifecycle ViewModel Compose & Material Icons, desain tema klinis Material 3 (terang & gelap, WCAG AA), implementasi motion tokens Compose (`errorStateShake`, `AnimatedSuccessCheck`, `StaggeredReveal` adaptif `prefers-reduced-motion`), katalog ikon vektor `MbgIcons`, `SafetyDisclaimerCard` (`SRS 5.2`), `FeedbackBanner`, serta wiring `AppContainer` & `MbgApplication`.
- **Area Publik — Beranda, Validasi & Form Pelaporan 4 Input** ( `b7564a2` , `672cf67` , `ce83a22` , `ac046c9` , `fcfe1bb` , `79c5371` ): Implementasi `ReportFormValidator` (4 field wajib, regex nomor HP Indonesia, tolak waktu masa depan), `PublicHomeScreen` (`FR-HOME-01..04`), `PublicReportViewModel` (loading, retry, receipt terverifikasi backend), `PublicReportScreen` dengan Material 3 Date & Time Picker aman zona waktu WIB, integrasi `MbgNavHost` & `MainActivity`, serta unit test area publik.
- **Komponen Admin & Autentikasi Login** ( `61ea6c4` , `face4f8` , `8cfa22d` , `9fd7137` , `7e06b39` , `27cfda1` ): Penambahan token warna status laporan & ikon admin, animasi `AdminSkeletonList` & `AnimatedSubtleCounter`, komponen `ReportStatusBadge`, `EmptyStateCard`, `AdminDisclaimerBanner`, implementasi `AdminLoginViewModel` (`Channel` navigation events) & `AdminLoginScreen`, serta `AdminScaffold` (TopAppBar Refresh + Logout, Bottom Navigation `Daftar Laporan` & `Monitoring`).
- **Kelola Laporan, Monitoring per Kota, Proteksi Rute & Unit Test Admin** ( `e6012ca` , `3896d81` , `8251fd5` , `fc41616` , `f62fa31` ): Implementasi `AdminReportsViewModel` & `AdminReportsScreen` (7 info wajib + `updated_at`, retensi laporan `"Selesai"`, kontrol `"Diproses"`/`"Selesai"` tanpa hapus/edit), `AdminMonitoringViewModel` & `AdminMonitoringScreen` (rekap kota aktif, pull-to-refresh, disclaimer `FR-MON-08`), pembersihan penuh backstack saat Logout/`401` pada `MbgNavHost`, serta unit test ViewModel area admin.

📅 **(24 Desember 2026)**
- **Hardening NFR, Keamanan Rilis, Compose UI Test & Matriks Verifikasi 46 FR** ( `778f7b5` , `0addaf7` , `55163fe` , `8df3f63` , `3a9ad6a` ): Penguatan konfigurasi `BASE_URL` (emulator, LAN demo, HTTPS wajib release) + `local.properties.example`, penonaktifan `allowBackup` + eksklusi token DataStore & penghapusan log R8 di rilis, penambahan `NfrComplianceTest`, penambahan instrumented Compose UI test `MbgScreensInstrumentedTest`, serta penyusunan matriks verifikasi 1-to-1 `SRS_VERIFICATION_MATRIX.md`.
- **Pemisahan Repositori & Dokumentasi Akhir**: Pemisahan monorepo menjadi repositori mandiri Mobile (`0188_SistemPelaporanKeracunanMbg`) sesuai ketentuan pengumpulan Tugas Akhir PAM serta penyusunan `README.md` lengkap dengan rekap progress riil Pertemuan 9–16.
- **Perbaikan Izin Jaringan Lokal Android 17 / API 37** ( `bbf2e50` ): Penambahan `ACCESS_LOCAL_NETWORK` khusus build `debug` (`app/src/debug/AndroidManifest.xml`) dan runtime guard di `MainActivity.kt` agar emulator (`10.0.2.2`) dan demo LAN pada Android API 37+ tidak terblokir Local Network Protection, sambil mempertahankan build release tetap minimal izin & wajib HTTPS.
- **Penguncian Status Final `Selesai`** ( `05f0d19` ): Mengunci status `Selesai` sebagai status terminal satu arah pada `ReportStatus`, `AdminRepositoryImpl`, `AdminReportsViewModel`, dan kartu `AdminReportsScreen` (menampilkan label status final tanpa tombol ubah status, tanpa string status hardcode), dilengkapi unit test, Compose UI test, serta pembaruan `SRS_LOCK.md` dan `SRS_VERIFICATION_MATRIX.md`.
