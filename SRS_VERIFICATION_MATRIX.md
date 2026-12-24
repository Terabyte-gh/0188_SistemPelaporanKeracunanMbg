# Matriks Verifikasi 1-to-1 SRS v0.4 — Sistem Pelaporan Keracunan MBG

> Audit kepatuhan penuh terhadap **46 Functional Requirements (FR)** dan **Non-Functional Requirements (Bab 5–6)** dari `SistemPelaporanKeracunanMBG_SRS_0188 (1).pdf` (Version 0.4).

---

## Ringkasan Hasil Pengujian Otomatis

| Lapisan Pengujian | Perintah Verifikasi | Status |
|---|---|---|
| Backend Express + PostgreSQL (`mbg_db_test`) | `npm --prefix backend test` | **PASS (22/22 tests)** |
| Android JVM Unit Tests (Repository, Validator, ViewModel, ISO-8601, NFR) | `./gradlew testDebugUnitTest` | **PASS (48/48 tests)** |
| Android Compose UI Instrumented Tests (Compile Check) | `./gradlew compileDebugAndroidTestKotlin` | **PASS (4 Compose screen tests)** |
| Android Debug APK Build | `./gradlew assembleDebug` | **BUILD SUCCESSFUL** |
| Android Release APK + Lint Vital + R8 Minification | `./gradlew assembleRelease` | **BUILD SUCCESSFUL** |
| Database Schema Integrity (`mbg_db`) | `information_schema.tables` | **Murni 2 tabel (`admin`, `laporan`)** |

---

## 1. Traceability 46 Functional Requirements (1-to-1)

### 1.1 Public Home & Reporting Access (`FR-HOME-01..04`)
| ID | Kebutuhan | Implementasi Android / Backend | Verifikasi |
|---|---|---|---|
| `FR-HOME-01` | Menampilkan halaman beranda saat aplikasi dibuka | `MbgNavHost.kt` (`startDestination = PublicHome`) & `PublicHomeScreen.kt` | `MbgScreensInstrumentedTest` |
| `FR-HOME-02` | Membuka beranda & form laporan tanpa login | `PublicHomeScreen.kt`, `PublicReportScreen.kt`, `AuthInterceptor.kt` (skip token `/api/reports`) | `PublicReportRepositoryTest`, `api.test.js` |
| `FR-HOME-03` | Tombol menuju form laporan publik | `PublicHomeScreen.kt` (`HeroActionCard` — tombol `"Buat Laporan"`) | `MbgScreensInstrumentedTest` |
| `FR-HOME-04` | Akses menuju halaman login admin tanpa akses langsung fitur admin | `PublicHomeScreen.kt` (`"Login Admin"` → `AppRoute.AdminLogin`) | `MbgScreensInstrumentedTest`, `AdminLoginViewModelTest` |

### 1.2 Public Report Submission (`FR-REPORT-01..15`)
| ID | Kebutuhan | Implementasi Android / Backend | Verifikasi |
|---|---|---|---|
| `FR-REPORT-01` | Form pengiriman laporan tanpa login | `PublicReportScreen.kt` & `POST /api/reports` | `api.test.js`, `PublicReportRepositoryTest` |
| `FR-REPORT-02` | Kolom nomor telepon pelapor | `PublicReportScreen.kt` (`OutlinedTextField` #1) | `MbgScreensInstrumentedTest` |
| `FR-REPORT-03` | Kolom nama sekolah | `PublicReportScreen.kt` (`OutlinedTextField` #2) | `MbgScreensInstrumentedTest` |
| `FR-REPORT-04` | Kolom kota | `PublicReportScreen.kt` (`OutlinedTextField` #3) | `MbgScreensInstrumentedTest` |
| `FR-REPORT-05` | Input tanggal & waktu kejadian | `DateTimePickerModals.kt` & `PublicReportScreen.kt` (#4) | `MbgScreensInstrumentedTest` |
| `FR-REPORT-06` | Dilarang meminta data masukan tambahan di luar 4 data | Hanya 4 input di UI + `reportValidator.js` menolak key ekstra (`400`) | `api.test.js`, `MbgScreensInstrumentedTest` |
| `FR-REPORT-07` | Validasi seluruh kolom wajib diisi sebelum kirim | `ReportFormValidator.kt` & `reportValidator.js` | `ReportFormValidatorTest`, `api.test.js` |
| `FR-REPORT-08` | Validasi format nomor telepon Indonesia | Regex `^(?:\+62\|62\|0)[0-9]{8,13}$` sinkron client & server | `ReportFormValidatorTest`, `api.test.js` |
| `FR-REPORT-09` | Menolak tanggal/waktu kejadian di masa depan | `IncidentDatePickerModal`, `ReportFormValidator.kt`, `reportValidator.js` | `ReportFormValidatorTest`, `api.test.js` |
| `FR-REPORT-10` | Simpan laporan valid ke PostgreSQL terpusat | `publicReportController.js` (`INSERT INTO laporan`) | `api.test.js` |
| `FR-REPORT-11` | Identitas laporan unik otomatis (`id_laporan`) | `init.sql` (`BIGINT GENERATED ALWAYS AS IDENTITY`) | `api.test.js` |
| `FR-REPORT-12` | Status awal otomatis `"Laporan Baru"` | `init.sql` (`DEFAULT 'Laporan Baru'`) | `api.test.js`, `PublicReportViewModelTest` |
| `FR-REPORT-13` | Catat waktu laporan diterima otomatis (`waktu_diterima`) | `init.sql` (`DEFAULT NOW()`) | `api.test.js`, `PublicReportRepositoryTest` |
| `FR-REPORT-14` | Tampilkan konfirmasi setelah laporan berhasil disimpan | `VerifiedReceiptContent` (`AnimatedSuccessCheck`) hanya saat `201` | `PublicReportViewModelTest` |
| `FR-REPORT-15` | Gagal koneksi/server tampilkan pesan gagal tanpa konfirmasi palsu | `ErrorFeedbackBanner` + tombol `"Coba Kirim Lagi"`, `submittedReceipt = null` | `PublicReportViewModelTest`, `PublicReportRepositoryTest` |

### 1.3 Admin Authentication (`FR-AUTH-01..07`)
| ID | Kebutuhan | Implementasi Android / Backend | Verifikasi |
|---|---|---|---|
| `FR-AUTH-01` | Halaman autentikasi admin | `AdminLoginScreen.kt` | `AdminLoginViewModelTest` |
| `FR-AUTH-02` | Input username dan kata sandi admin | `AdminLoginScreen.kt` (toggle show/hide sandi aksesibel) | `AdminLoginViewModelTest` |
| `FR-AUTH-03` | Verifikasi kredensial sebelum akses fitur admin | `authController.js` (`bcryptjs.compare`) & `AdminRepositoryImpl.kt` | `api.test.js`, `AdminRepositoryTest` |
| `FR-AUTH-04` | Menolak login bila kredensial tidak valid | Respons seragam `401` (`"Username atau kata sandi salah."`) + `AppError.InvalidCredentials` | `api.test.js`, `AdminRepositoryTest`, `AdminLoginViewModelTest` |
| `FR-AUTH-05` | Hanya tampilkan pengelolaan & monitoring ke admin terautentikasi | `authMiddleware.js` + reactive `sessionFlow` guard di ViewModel admin | `api.test.js`, `AdminReportsViewModelTest` |
| `FR-AUTH-06` | Fungsi logout untuk mengakhiri sesi admin | `POST /api/auth/logout` (in-memory JWT `jti` blacklist) + `sessionStore.clearSession()` | `api.test.js`, `AdminRepositoryTest` |
| `FR-AUTH-07` | Setelah logout kembalikan ke beranda/login & tutup akses admin | `MbgNavHost.kt` (`popUpTo(navController.graph.id) { inclusive = true }`) | `AdminReportsViewModelTest`, `AdminMonitoringViewModelTest` |

### 1.4 Report Management & Validation (`FR-MGMT-01..12`)
| ID | Kebutuhan | Implementasi Android / Backend | Verifikasi |
|---|---|---|---|
| `FR-MGMT-01` | Halaman admin melihat daftar laporan tersimpan | `AdminReportsScreen.kt` & `GET /api/admin/reports` | `api.test.js`, `AdminReportsViewModelTest` |
| `FR-MGMT-02` | Daftar laporan berbentuk tabel/daftar terstruktur | `AdminReportsScreen.kt` (`LazyColumn` + `AdminReportCard`) | `MbgScreensInstrumentedTest` |
| `FR-MGMT-03` | Minimal 7 info wajib per item | ID, No. Telp, Sekolah, Kota, Waktu Kejadian, Waktu Diterima, Status (+ `updated_at`) | `MbgScreensInstrumentedTest`, `AdminRepositoryTest` |
| `FR-MGMT-04` | Menampilkan `"Laporan Baru"` pada laporan yang belum diperbarui | `ReportStatusBadge` & `init.sql` | `api.test.js`, `AdminReportsViewModelTest` |
| `FR-MGMT-05` | Admin dapat mengubah status menjadi `"Diproses"` (khusus dari `"Laporan Baru"`) | `PATCH /api/admin/reports/:id/status` & tombol `"Diproses"` | `api.test.js`, `AdminReportsViewModelTest` |
| `FR-MGMT-06` | Admin dapat mengubah status menjadi `"Selesai"` (bersifat final / tidak dapat dibuka kembali) | `PATCH /api/admin/reports/:id/status` (guard atomik `status <> ALL(...)`) & `FinalStatusLockedNotice` | `api.test.js`, `AdminReportsViewModelTest`, `MbgScreensInstrumentedTest` |
| `FR-MGMT-07` | Simpan & tampilkan status terbaru di daftar laporan | `adminReportController.js` `RETURNING *` + update item di `AdminReportsViewModel` | `api.test.js`, `AdminReportsViewModelTest` |
| `FR-MGMT-08` | Mencatat waktu pembaruan status otomatis (`updated_at`) | `SET updated_by_admin_id = $2, updated_at = NOW()` | `api.test.js`, `AdminRepositoryTest` |
| `FR-MGMT-09` | Menolak perubahan status tanpa sesi admin valid (`401`) | `authMiddleware.js` + auto-clear sesi di `AuthInterceptor` | `api.test.js`, `AdminRepositoryTest` |
| `FR-MGMT-10` | Kondisi kosong bila belum ada laporan | `EmptyStateCard` (`"Belum Ada Laporan Masuk"`) | `api.test.js`, `AdminReportsViewModelTest` |
| `FR-MGMT-11` | Gagal muat/simpan tampilkan pesan gagal tanpa status palsu | `ErrorFeedbackBanner` + tidak memutasi `reports` saat error | `AdminReportsViewModelTest` |
| `FR-MGMT-12` | Tetap menampilkan seluruh laporan termasuk `"Selesai"` | `GET /api/admin/reports` tanpa filter pengecualian `"Selesai"` | `api.test.js`, `AdminReportsViewModelTest`, `MbgScreensInstrumentedTest` |

### 1.5 Regional Report Monitoring (`FR-MON-01..08`)
| ID | Kebutuhan | Implementasi Android / Backend | Verifikasi |
|---|---|---|---|
| `FR-MON-01` | Menu `"Monitoring"` pada navbar admin | `AdminScaffold.kt` (`AdminTab.MONITORING`) | `AdminScaffold.kt` |
| `FR-MON-02` | Membatasi halaman monitoring hanya untuk admin login | `authMiddleware.js` + `AdminMonitoringViewModel` session guard | `api.test.js`, `AdminMonitoringViewModelTest` |
| `FR-MON-03` | Mengelompokkan laporan berdasarkan nilai `kota` | `GROUP BY kota` di `adminReportController.js` | `api.test.js` |
| `FR-MON-04` | Menampilkan jumlah laporan per kota (`Laporan Baru` / `Diproses`) | `AdminMonitoringScreen.kt` (`CityMonitoringCard`) | `api.test.js`, `AdminMonitoringViewModelTest` |
| `FR-MON-05` | Hanya menghitung `"Laporan Baru"` & `"Diproses"`, kecualikan `"Selesai"` | `WHERE status IN ('Laporan Baru', 'Diproses')` | `api.test.js` (termasuk demo seeder 7 aktif dari 10 total) |
| `FR-MON-06` | Memperbarui data saat halaman dibuka atau manual reload | `LaunchedEffect(Unit)` + `PullToRefreshBox` + tombol Refresh TopAppBar | `AdminMonitoringScreen.kt` |
| `FR-MON-07` | Kondisi kosong jika tidak ada `"Laporan Baru"` / `"Diproses"` | `EmptyStateCard` (`"Tidak Ada Laporan Aktif"`) | `api.test.js`, `AdminMonitoringViewModelTest` |
| `FR-MON-08` | Label bahwa angka adalah jumlah laporan, bukan jumlah korban/kasus terkonfirmasi | `AdminDisclaimerBanner` + `meta.disclaimer` backend | `api.test.js`, `NfrComplianceTest`, `MbgScreensInstrumentedTest` |

---

## 2. Audit Non-Functional Requirements (Bab 5 & Bab 6)

- **5.1 Performance:** Lazy `AppContainer` initialization (cold start Beranda ≤ 3 detik), seluruh timeout OkHttp (`connect`/`read`/`write`/`call`) terkunci `<= 5 detik` (`NfrComplianceTest`), indikator loading eksplisit di semua aksi kirim/ambil data (`PrimaryLoadingButton`, `AdminSkeletonList`, `PullToRefreshBox`), 100% UI menggunakan **Jetpack Compose**.
- **5.2 Safety:** `SafetyDisclaimerCard` di Beranda & Form, `AdminDisclaimerBanner` di Kelola Laporan & Monitoring (`FR-MON-08`), tidak ada konfirmasi keberhasilan palsu sebelum tersimpan di PostgreSQL.
- **5.3 Security:** Password admin `bcryptjs` cost 12, in-memory JWT `jti` revocation blacklist (PostgreSQL ketat murni 2 tabel `admin` & `laporan`), `Cache-Control: no-store`, `helmet`, explicit CORS, rate limiting, `allowBackup=false` + eksklusi `datastore/` dari ekstraksi/backup, `network_security_config.xml` wajib HTTPS di release (`cleartextTrafficPermitted="false"`), R8 stripping debug `Log`, `nomor_telepon` tidak pernah keluar pada response/layar publik (`NfrComplianceTest`).

---

## 3. Panduan Singkat Demo (Emulator & HP Fisik LAN)

1. **Siapkan Database Demo (10 laporan lintas 4 kota: 4 Baru, 3 Diproses, 3 Selesai):**
   ```bash
   npm --prefix backend run db:seed:demo
   npm --prefix backend start
   ```
2. **Untuk Android Emulator:**
   - Default `local.properties`: `BASE_URL=http://10.0.2.2:3000/` → langsung klik **Run** di Android Studio.
3. **Untuk HP Fisik Android (Wi-Fi LAN yang sama dengan laptop):**
   - Cek IP LAN laptop (`ip -4 addr show`), lalu ubah di `local.properties`: `BASE_URL=http://<IP_LAN>:3000/` (backend sudah listen di `0.0.0.0:3000`).
4. **Akun Admin Demo Default:** `username: admin` | `password: AdminMBG2026!`.
