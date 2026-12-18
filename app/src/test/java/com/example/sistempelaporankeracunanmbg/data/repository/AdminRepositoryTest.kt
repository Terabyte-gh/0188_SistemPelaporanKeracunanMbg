package com.example.sistempelaporankeracunanmbg.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.sistempelaporankeracunanmbg.data.local.session.DataStoreAdminSessionStore
import com.example.sistempelaporankeracunanmbg.data.remote.NetworkModule
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AdminRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var server: MockWebServer
    private lateinit var dataStoreScope: CoroutineScope
    private lateinit var sessionStore: DataStoreAdminSessionStore
    private lateinit var repository: AdminRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { tempFolder.newFile("admin_test_session.preferences_pb") },
        )
        sessionStore = DataStoreAdminSessionStore(dataStore)
        val okHttp = NetworkModule.createOkHttpClient(
            sessionStore = sessionStore,
            enableLogging = false,
            timeoutSeconds = 2L,
        )
        val retrofit = NetworkModule.createRetrofit(
            okHttpClient = okHttp,
            baseUrl = server.url("/").toString(),
        )
        repository = AdminRepositoryImpl(
            adminApi = NetworkModule.createAdminApi(retrofit),
            sessionStore = sessionStore,
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
        dataStoreScope.cancel()
    }

    @Test
    fun `login 200 saves AdminSession in DataStore and exposes it through sessionFlow`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "success": true,
                      "message": "Login admin berhasil.",
                      "data": {
                        "token": "jwt-token-123",
                        "expires_in": 28800,
                        "admin": {
                          "id_admin": 1,
                          "username": "admin"
                        }
                      }
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.login("admin", "AdminMBG2026!")

        assertTrue(result is AppResult.Success)
        val session = (result as AppResult.Success).data
        assertEquals("jwt-token-123", session.token)
        assertEquals(1L, session.adminId)
        assertEquals("admin", session.username)
        assertEquals(28800L, session.expiresInSeconds)

        val persisted = repository.sessionFlow.first()
        assertEquals(session, persisted)
    }

    @Test
    fun `login 401 maps to InvalidCredentials rather than SessionExpired`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody(
                    """
                    {
                      "success": false,
                      "message": "Username atau kata sandi salah."
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.login("admin", "salah")

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.InvalidCredentials)
        assertEquals("Username atau kata sandi salah.", error.userMessage)
    }

    @Test
    fun `getReports 200 attaches Bearer token and parses Long IDs, nullable audit fields, and Selesai status`() = runBlocking {
        sessionStore.saveSession(
            AdminSession(
                token = "valid-jwt-abc",
                adminId = 1L,
                username = "admin",
                expiresInSeconds = 28800L,
            ),
        )

        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "success": true,
                      "message": "Daftar laporan berhasil diambil.",
                      "data": [
                        {
                          "id_laporan": 10,
                          "nomor_telepon": "081234567890",
                          "nama_sekolah": "SDN 1 Yogyakarta",
                          "kota": "Yogyakarta",
                          "waktu_kejadian": "2026-12-18T06:30:00.000Z",
                          "waktu_diterima": "2026-12-18T07:00:00.000Z",
                          "status": "Laporan Baru",
                          "updated_by_admin_id": null,
                          "updated_at": null
                        },
                        {
                          "id_laporan": 9,
                          "nomor_telepon": "082222222222",
                          "nama_sekolah": "SMPN 2 Sleman",
                          "kota": "Sleman",
                          "waktu_kejadian": "2026-12-18T05:00:00.000Z",
                          "waktu_diterima": "2026-12-18T05:30:00.000Z",
                          "status": "Selesai",
                          "updated_by_admin_id": 1,
                          "updated_at": "2026-12-18T06:15:00.000Z"
                        }
                      ]
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.getReports()
        val recorded = server.takeRequest()
        assertEquals("GET", recorded.method)
        assertEquals("/api/admin/reports", recorded.path)
        assertEquals("Bearer valid-jwt-abc", recorded.getHeader("Authorization"))

        assertTrue(result is AppResult.Success)
        val reports = (result as AppResult.Success).data
        assertEquals(2, reports.size)

        assertEquals(10L, reports[0].idLaporan)
        assertEquals(ReportStatus.LAPORAN_BARU, reports[0].status)
        assertNull(reports[0].updatedByAdminId)
        assertNull(reports[0].updatedAtIso)
        assertNull(reports[0].updatedAtEpochMillis)

        assertEquals(9L, reports[1].idLaporan)
        assertEquals(ReportStatus.SELESAI, reports[1].status)
        assertEquals(1L, reports[1].updatedByAdminId)
        assertNotNull(reports[1].updatedAtEpochMillis)
    }

    @Test
    fun `updateReportStatus 200 sends PATCH payload and returns updated report`() = runBlocking {
        sessionStore.saveSession(
            AdminSession(
                token = "valid-jwt-abc",
                adminId = 1L,
                username = "admin",
                expiresInSeconds = 28800L,
            ),
        )

        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "success": true,
                      "message": "Status laporan berhasil diperbarui.",
                      "data": {
                        "id_laporan": 10,
                        "nomor_telepon": "081234567890",
                        "nama_sekolah": "SDN 1 Yogyakarta",
                        "kota": "Yogyakarta",
                        "waktu_kejadian": "2026-12-18T06:30:00.000Z",
                        "waktu_diterima": "2026-12-18T07:00:00.000Z",
                        "status": "Diproses",
                        "updated_by_admin_id": 1,
                        "updated_at": "2026-12-18T07:30:00.456Z"
                      }
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.updateReportStatus(10L, ReportStatus.DIPROSES)

        val recorded = server.takeRequest()
        assertEquals("PATCH", recorded.method)
        assertEquals("/api/admin/reports/10/status", recorded.path)
        assertEquals("Bearer valid-jwt-abc", recorded.getHeader("Authorization"))
        assertTrue(recorded.body.readUtf8().contains("\"Diproses\""))

        assertTrue(result is AppResult.Success)
        val updated = (result as AppResult.Success).data
        assertEquals(ReportStatus.DIPROSES, updated.status)
        assertEquals(1L, updated.updatedByAdminId)
        assertNotNull(updated.updatedAtEpochMillis)
    }

    @Test
    fun `updateReportStatus rejects reverting to Laporan Baru client-side without network call`() = runBlocking {
        val result = repository.updateReportStatus(10L, ReportStatus.LAPORAN_BARU)
        assertTrue(result is AppResult.Error)
        assertTrue((result as AppResult.Error).error is AppError.Validation)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `getRegionalMonitoring 200 parses meta disclaimer and Int city counts`() = runBlocking {
        sessionStore.saveSession(
            AdminSession(
                token = "valid-jwt-abc",
                adminId = 1L,
                username = "admin",
                expiresInSeconds = 28800L,
            ),
        )

        val expectedDisclaimer =
            "Angka yang ditampilkan merupakan jumlah laporan dugaan keracunan aktif (Laporan Baru dan Diproses), bukan jumlah korban atau kasus yang telah terkonfirmasi secara medis."

        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "success": true,
                      "message": "Data monitoring laporan per kota berhasil diambil.",
                      "meta": {
                        "disclaimer": "$expectedDisclaimer"
                      },
                      "data": [
                        {
                          "kota": "Yogyakarta",
                          "jumlah_laporan": 3,
                          "jumlah_laporan_baru": 2,
                          "jumlah_diproses": 1
                        },
                        {
                          "kota": "Sleman",
                          "jumlah_laporan": 1,
                          "jumlah_laporan_baru": 1,
                          "jumlah_diproses": 0
                        }
                      ]
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.getRegionalMonitoring()
        val recorded = server.takeRequest()
        assertEquals("GET", recorded.method)
        assertEquals("/api/admin/monitoring", recorded.path)
        assertEquals("Bearer valid-jwt-abc", recorded.getHeader("Authorization"))

        assertTrue(result is AppResult.Success)
        val summary = (result as AppResult.Success).data
        assertEquals(expectedDisclaimer, summary.disclaimer)
        assertEquals(2, summary.items.size)
        assertEquals("Yogyakarta", summary.items[0].kota)
        assertEquals(3, summary.items[0].jumlahLaporan)
        assertEquals(2, summary.items[0].jumlahLaporanBaru)
        assertEquals(1, summary.items[0].jumlahDiproses)
    }

    @Test
    fun `401 on protected admin endpoint automatically clears DataStore session and returns SessionExpired`() = runBlocking {
        sessionStore.saveSession(
            AdminSession(
                token = "revoked-jwt",
                adminId = 1L,
                username = "admin",
                expiresInSeconds = 28800L,
            ),
        )
        assertNotNull(sessionStore.getSession())

        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody(
                    """
                    {
                      "success": false,
                      "message": "Sesi tidak valid atau telah berakhir. Silakan login kembali."
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.getReports()

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.SessionExpired)
        assertTrue(error.userMessage.contains("berakhir", ignoreCase = true))
        // Session MUST be cleared in DataStore automatically
        assertNull(sessionStore.getSession())
        assertNull(repository.sessionFlow.first())
    }

    @Test
    fun `logout 200 sends Bearer token and clears DataStore session`() = runBlocking {
        sessionStore.saveSession(
            AdminSession(
                token = "active-jwt-999",
                adminId = 1L,
                username = "admin",
                expiresInSeconds = 28800L,
            ),
        )

        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    {
                      "success": true,
                      "message": "Logout berhasil. Sesi admin telah diakhiri."
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.logout()

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/api/auth/logout", recorded.path)
        assertEquals("Bearer active-jwt-999", recorded.getHeader("Authorization"))

        assertTrue(result is AppResult.Success)
        assertNull(sessionStore.getSession())
    }

    @Test
    fun `logout offline still clears local DataStore session`() = runBlocking {
        sessionStore.saveSession(
            AdminSession(
                token = "offline-jwt",
                adminId = 1L,
                username = "admin",
                expiresInSeconds = 28800L,
            ),
        )
        server.shutdown()

        val result = repository.logout()
        assertTrue(result is AppResult.Success)
        assertNull(sessionStore.getSession())
    }
}
