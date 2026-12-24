# SRS LOCK — Sistem Pelaporan Keracunan MBG (v0.4)

> Dokumen pengunci spesifikasi dari `SistemPelaporanKeracunanMBG_SRS_0188 (1).pdf` (Version 0.4, Syah Jehan Wonopatih).
> Setiap tahap implementasi (Tahap 1–5) **wajib patuh 100%** terhadap aturan di file ini. Dilarang menambah fitur, field, tabel, atau endpoint di luar ruang lingkup SRS.

---

## 1. Arsitektur & Batasan Teknis (Bab 2 & Bab 6)

- **Aplikasi Mobile:** Android native menggunakan **Kotlin** + **Jetpack Compose** (seluruh UI & animasi wajib Jetpack Compose, tanpa XML screen, tanpa DB lokal Room untuk data laporan).
- **Backend:** **Node.js** + **Express** REST API.
- **Database:** **PostgreSQL** terpusat (hanya boleh diakses melalui backend API; aplikasi Android dilarang mengakses PostgreSQL secara langsung).
- **Bahasa Antarmuka & Pesan API:** Bahasa Indonesia secara konsisten.
- **Batasan Ketat 2 Tabel PostgreSQL:** Hanya boleh ada **2 tabel** di schema `public`, yaitu `admin` dan `laporan` (sesuai ERD & RAT Gambar A2 & A3, hal. 36–37). **Dilarang membuat tabel ke-3** (`sessions`, `revoked_tokens`, `schema_migrations`, dll.). Invalidasi sesi logout dilakukan via **in-memory JWT `jti` revocation blacklist ber-TTL (`exp`)** di Express.

---

## 2. Daftar Lengkap 46 Kebutuhan Fungsional (Bab 3)

Total: **46 ID** (`FR-HOME` 4 + `FR-REPORT` 15 + `FR-AUTH` 7 + `FR-MGMT` 12 + `FR-MON` 8).

### 2.1 Public Home & Reporting Access — `FR-HOME` (4 ID)
- `FR-HOME-01`: Sistem harus menampilkan halaman beranda saat aplikasi dibuka.
- `FR-HOME-02`: Sistem harus mengizinkan pelapor membuka beranda dan form laporan tanpa login.
- `FR-HOME-03`: Sistem harus menyediakan tombol/tautan menuju form laporan publik ("Buat Laporan").
- `FR-HOME-04`: Sistem harus menyediakan akses menuju halaman autentikasi admin tanpa memberikan akses langsung ke fitur admin.

### 2.2 Public Report Submission — `FR-REPORT` (15 ID)
- `FR-REPORT-01`: Sistem harus menyediakan form pengiriman laporan yang dapat digunakan tanpa login.
- `FR-REPORT-02`: Form laporan harus menyediakan kolom nomor telepon pelapor.
- `FR-REPORT-03`: Form laporan harus menyediakan kolom nama sekolah.
- `FR-REPORT-04`: Form laporan harus menyediakan kolom kota.
- `FR-REPORT-05`: Form laporan harus menyediakan input tanggal dan waktu kejadian dugaan keracunan.
- `FR-REPORT-06`: **Sistem tidak boleh meminta data masukan tambahan** dari pelapor di luar empat data (`FR-REPORT-02`..`05`). Dilarang menambah field gejala, catatan, atau upload foto.
- `FR-REPORT-07`: Sistem harus memvalidasi bahwa seluruh kolom wajib telah diisi sebelum laporan dikirim.
- `FR-REPORT-08`: Sistem harus memvalidasi format nomor telepon dan menolak input tidak sesuai format: `^(?:\+62|62|0)[0-9]{8,13}$` (setelah `.trim()`).
- `FR-REPORT-09`: Sistem harus menolak tanggal/waktu kejadian yang berada di masa depan.
- `FR-REPORT-10`: Sistem harus menyimpan laporan yang valid ke penyimpanan terpusat (PostgreSQL).
- `FR-REPORT-11`: Sistem harus memberikan identitas laporan unik (`id_laporan`) otomatis untuk setiap laporan.
- `FR-REPORT-12`: Sistem harus menetapkan status awal laporan menjadi `"Laporan Baru"`.
- `FR-REPORT-13`: Sistem harus mencatat waktu laporan diterima (`waktu_diterima`) secara otomatis.
- `FR-REPORT-14`: Sistem harus menampilkan konfirmasi ketika laporan berhasil disimpan.
- `FR-REPORT-15`: Jika pengiriman gagal karena koneksi atau server, sistem harus menampilkan pesan kegagalan dan tidak menampilkan konfirmasi berhasil.

### 2.3 Admin Authentication — `FR-AUTH` (7 ID)
- `FR-AUTH-01`: Sistem harus menyediakan halaman autentikasi admin.
- `FR-AUTH-02`: Halaman login harus menyediakan input `username` dan kata sandi admin.
- `FR-AUTH-03`: Sistem harus memverifikasi kredensial admin sebelum memberikan akses ke fitur admin.
- `FR-AUTH-04`: Sistem harus menolak login apabila kredensial tidak valid (respons seragam untuk mencegah account enumeration).
- `FR-AUTH-05`: Sistem hanya boleh menampilkan halaman pengelolaan laporan dan monitoring kepada admin yang telah terautentikasi.
- `FR-AUTH-06`: Sistem harus menyediakan fungsi logout untuk mengakhiri sesi admin (server membatalkan token + client menghapus sesi lokal).
- `FR-AUTH-07`: Setelah logout, sistem harus mengembalikan admin ke halaman login atau beranda dan menutup akses ke halaman admin (clear backstack).

### 2.4 Report Management & Validation — `FR-MGMT` (12 ID)
- `FR-MGMT-01`: Sistem harus menyediakan halaman admin untuk melihat daftar laporan yang tersimpan.
- `FR-MGMT-02`: Sistem harus menampilkan daftar laporan dalam bentuk tabel atau daftar terstruktur.
- `FR-MGMT-03`: Setiap baris laporan minimal menampilkan 7 informasi wajib: `id_laporan`, `nomor_telepon`, `nama_sekolah`, `kota`, `waktu_kejadian`, `waktu_diterima`, dan `status`.
- `FR-MGMT-04`: Sistem harus menampilkan status `"Laporan Baru"` pada laporan yang belum diperbarui oleh admin.
- `FR-MGMT-05`: Admin yang terautentikasi harus dapat mengubah status laporan menjadi `"Diproses"`.
- `FR-MGMT-06`: Admin yang terautentikasi harus dapat mengubah status laporan menjadi `"Selesai"`.
- `FR-MGMT-07`: Sistem harus menyimpan status terbaru dan menampilkan status tersebut pada daftar laporan.
- `FR-MGMT-08`: Sistem harus mencatat waktu pembaruan status (`updated_at`) secara otomatis (serta `updated_by_admin_id`).
- `FR-MGMT-09`: Sistem harus menolak perubahan status dari pengguna yang tidak memiliki sesi admin yang valid (`401`).
- `FR-MGMT-10`: Jika daftar laporan kosong, sistem harus menampilkan kondisi kosong dengan informasi bahwa belum ada laporan.
- `FR-MGMT-11`: Jika pengambilan data atau penyimpanan status gagal, sistem harus menampilkan pesan kegagalan dan tidak menampilkan perubahan sebagai berhasil.
- `FR-MGMT-12`: Sistem harus tetap menampilkan seluruh laporan yang telah tersimpan, termasuk laporan dengan status `"Selesai"`, pada halaman pengelolaan laporan admin.

> **Aturan Transisi Status Terkunci:**
> - Status awal selalu `"Laporan Baru"`.
> - Admin hanya boleh mengubah status ke `"Diproses"` atau `"Selesai"`:
>   - `"Laporan Baru"` → `"Diproses"` atau `"Selesai"`
>   - `"Diproses"` → `"Selesai"`
>   - `"Selesai"` bersifat **final**: tidak dapat diubah kembali menjadi `"Diproses"`, `"Selesai"`, maupun `"Laporan Baru"` (ditolak `400 Bad Request` secara atomik di server dan dikunci pada UI).
> - Percobaan mengembalikan ke `"Laporan Baru"` atau nilai di luar 3 status valid ditolak `400 Bad Request`.

### 2.5 Regional Report Monitoring — `FR-MON` (8 ID)
- `FR-MON-01`: Sistem harus menyediakan menu `"Monitoring"` pada navbar admin.
- `FR-MON-02`: Sistem harus membatasi halaman monitoring hanya untuk admin yang telah login.
- `FR-MON-03`: Sistem harus mengelompokkan laporan berdasarkan nilai `kota`.
- `FR-MON-04`: Sistem harus menampilkan jumlah laporan keracunan untuk setiap kota yang memiliki status `"Laporan Baru"` atau `"Diproses"`.
- `FR-MON-05`: Sistem harus menghitung jumlah laporan berdasarkan kota dengan hanya menyertakan status `"Laporan Baru"` dan `"Diproses"`, serta tidak menyertakan `"Selesai"`.
- `FR-MON-06`: Sistem harus memperbarui data monitoring ketika halaman dibuka atau ketika admin meminta pemuatan ulang data.
- `FR-MON-07`: Sistem harus menampilkan kondisi kosong pada halaman monitoring apabila tidak terdapat laporan berstatus `"Laporan Baru"` atau `"Diproses"`.
- `FR-MON-08`: Sistem harus memberi label bahwa angka yang ditampilkan merupakan jumlah laporan, bukan jumlah korban atau kasus yang telah dikonfirmasi.

---

## 3. Skema Database PostgreSQL — Murni 2 Tabel (Gambar A2 & A3, Hal. 36–37)

### Tabel `admin`
| Kolom | Tipe Data | Constraint |
|---|---|---|
| `id_admin` | `BIGINT` | `PRIMARY KEY` (auto identity) |
| `username` | `VARCHAR(50)` | `NOT NULL UNIQUE` |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` (bcrypt hash, bukan plaintext) |
| `created_at` | `TIMESTAMPTZ` | `NOT NULL DEFAULT NOW()` |

### Tabel `laporan`
| Kolom | Tipe Data | Constraint |
|---|---|---|
| `id_laporan` | `BIGINT` | `PRIMARY KEY` (auto identity) |
| `nomor_telepon` | `VARCHAR(20)` | `NOT NULL` |
| `nama_sekolah` | `VARCHAR(150)` | `NOT NULL` |
| `kota` | `VARCHAR(100)` | `NOT NULL` |
| `waktu_kejadian` | `TIMESTAMPTZ` | `NOT NULL` |
| `waktu_diterima` | `TIMESTAMPTZ` | `NOT NULL DEFAULT NOW()` |
| `status` | `VARCHAR(20)` | `NOT NULL DEFAULT 'Laporan Baru' CHECK (status IN ('Laporan Baru', 'Diproses', 'Selesai'))` |
| `updated_by_admin_id` | `BIGINT` | `NULL REFERENCES admin(id_admin)` (NULL sebelum diperbarui admin) |
| `updated_at` | `TIMESTAMPTZ` | `NULL` (NULL sebelum diperbarui admin) |

Relasi: **1:N** (`admin.id_admin` → `laporan.updated_by_admin_id`).

---

## 4. Non-Functional Requirements & Security Guardrails (Bab 5 & `web-application-security`)

### 4.1 Performance (5.1)
1. Halaman Beranda tampil ≤ 3 detik.
2. Pengiriman laporan, login admin, daftar laporan, dan monitoring ≤ 5 detik pada jaringan stabil.
3. Validasi input form responsif tanpa jeda mengganggu.
4. Wajib indikator loading saat kirim/ambil data.
5. Dilarang menampilkan konfirmasi berhasil sebelum data benar-benar tersimpan di PostgreSQL.
6. Seluruh antarmuka Android wajib menggunakan **Jetpack Compose**.

### 4.2 Safety & Disclaimer Wajib (5.2)
1. Aplikasi adalah sarana pencatatan laporan **dugaan** keracunan MBG, **bukan alat diagnosis medis**.
2. Tidak menyatakan kejadian sebagai keracunan terkonfirmasi medis.
3. Status laporan mencerminkan tindak lanjut administratif admin; status `"Selesai"` bukan bukti konfirmasi medis.
4. Pelaporan melalui aplikasi **tidak menggantikan penanganan medis darurat**.
5. Kegagalan pengiriman tidak boleh ditampilkan sebagai laporan diterima.

### 4.3 Security Controls (5.3 & `web-application-security`)
1. Autentikasi & otorisasi server-side wajib pada setiap request `/api/admin/*` dan `/api/auth/logout`.
2. Password admin disimpan sebagai hash `bcryptjs`, tidak pernah plaintext dan tidak pernah dikembalikan di response/log.
3. HTTPS-ready untuk lingkungan produksi; `Cache-Control: no-store` pada seluruh response `/api/auth/*` dan `/api/admin/*`.
4. Respons gagal login seragam (`401` `"Username atau kata sandi salah."`) + constant-time compare guard untuk mencegah account enumeration.
5. Pengguna publik hanya dapat `POST /api/reports`; dilarang membuat `GET /api/reports`, `POST /api/auth/register`, `DELETE /api/admin/reports/:id`, atau edit isi laporan.
6. Seluruh validasi dijalankan di server-side; query SQL 100% parameterized (`pg`).
7. Nomor telepon pelapor (`nomor_telepon`) dibatasi **hanya** pada response admin terautentikasi (tidak dikembalikan pada endpoint publik `POST /api/reports`).
8. Tidak ada kebocoran stack trace, kredensial database, atau pesan error internal PostgreSQL ke response client.
9. Rate limiting pada login & submit laporan (non-test), `helmet`, CORS berbasis allowlist eksplisit (mengizinkan request mobile tanpa header `Origin`).

---

## 5. Roadmap 5 Tahap, Skill & Target Commit

- **Target Git Commits:** 35–50 Conventional Commits (`feat:`, `chore:`, `test:`, `docs:`, `refactor:`, `fix:`), sekitar ~8–10 commit atomic per tahap.
- **Aturan Berhenti Wajib:** **Wajib berhenti dan meminta konfirmasi user di akhir setiap Tahap 1, 2, 3, 4, dan 5** sebelum melanjut ke tahap berikutnya.
- **Skill Terkunci:**
  - Keamanan: `web-application-security`
  - UI/UX Kesehatan: `ui-ux-pro-max` (`--stack jetpack-compose`, **tanpa** `antislop`)
  - Animasi: `transitions-dev` (motion tokens & pola transisi diimplementasikan native di Android Jetpack Compose)
- **Daftar Tahap:**
  1. **Tahap 1:** Backend Express, Schema PostgreSQL 2 tabel, Seeder Admin, 5 Endpoint Inti, & Jest/Supertest (`backend/`).
  2. **Tahap 2:** Fondasi Android — Data Layer, Retrofit, OkHttp `AuthInterceptor`, DataStore sesi, Repository + Error Mapper & MockWebServer unit tests (bersihkan `room` & `kspver` di `gradle/libs.versions.toml`, tanpa screen UI).
  3. **Tahap 3:** Area Publik Android (Jetpack Compose) — Material 3 Theme kesehatan, Motion Tokens, NavHost, Beranda Publik + Disclaimer 5.2, Form 4 Input + Validasi + State UX lengkap.
  4. **Tahap 4:** Area Admin Android (Jetpack Compose) — Login Admin, Navigasi Admin + Logout clear backstack, Kelola Laporan (7 info wajib + ubah status + `"Selesai"` tetap tampil), Monitoring per Kota + Disclaimer `FR-MON-08`.
  5. **Tahap 5:** Integrasi E2E, Hardening NFR (BASE_URL emulator/LAN/HTTPS, audit 5.1–5.3, seed dummy demo), verifikasi checklist 1-to-1 terhadap 46 FR.
