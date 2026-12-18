package com.example.sistempelaporankeracunanmbg.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.sistempelaporankeracunanmbg.data.local.session.DataStoreAdminSessionStore
import com.example.sistempelaporankeracunanmbg.data.remote.NetworkModule
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.CreateReportInput
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PublicReportRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var server: MockWebServer
    private lateinit var dataStoreScope: CoroutineScope
    private lateinit var sessionStore: DataStoreAdminSessionStore
    private lateinit var repository: PublicReportRepositoryImpl

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { tempFolder.newFile("public_test_session.preferences_pb") },
        )
        sessionStore = DataStoreAdminSessionStore(dataStore)
        val okHttp = NetworkModule.createOkHttpClient(
            sessionStore = sessionStore,
            enableLogging = false,
            timeoutSeconds = 1L,
        )
        val retrofit = NetworkModule.createRetrofit(
            okHttpClient = okHttp,
            baseUrl = server.url("/").toString(),
        )
        repository = PublicReportRepositoryImpl(NetworkModule.createPublicReportApi(retrofit))
    }

    @After
    fun tearDown() {
        server.shutdown()
        dataStoreScope.cancel()
    }

    @Test
    fun `submitReport 201 sends exact 4 fields without Authorization header and parses receipt`() = runBlocking {
        // Even if an admin session exists locally, public POST /api/reports must NOT attach Authorization header.
        sessionStore.saveSession(
            AdminSession(
                token = "secret-admin-jwt",
                adminId = 1L,
                username = "admin",
                expiresInSeconds = 28800L,
            ),
        )

        server.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setBody(
                    """
                    {
                      "success": true,
                      "message": "Laporan dugaan keracunan berhasil dikirim dan tercatat dengan status Laporan Baru.",
                      "data": {
                        "id_laporan": 42,
                        "nama_sekolah": "SDN 1 Yogyakarta",
                        "kota": "Yogyakarta",
                        "waktu_kejadian": "2026-12-18T06:30:00.000Z",
                        "waktu_diterima": "2026-12-18T07:25:10.123Z",
                        "status": "Laporan Baru"
                      }
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.submitReport(
            CreateReportInput(
                nomorTelepon = " 081234567890 ",
                namaSekolah = " SDN 1 Yogyakarta ",
                kota = " Yogyakarta ",
                waktuKejadianIso = "2026-12-18T06:30:00.000Z",
            ),
        )

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/api/reports", recorded.path)
        assertNull(recorded.getHeader("Authorization"))

        val jsonObj = JsonParser.parseString(recorded.body.readUtf8()).asJsonObject
        assertEquals(
            setOf("nomor_telepon", "nama_sekolah", "kota", "waktu_kejadian"),
            jsonObj.keySet(),
        )
        assertEquals("081234567890", jsonObj["nomor_telepon"].asString)
        assertEquals("SDN 1 Yogyakarta", jsonObj["nama_sekolah"].asString)
        assertEquals("Yogyakarta", jsonObj["kota"].asString)

        assertTrue(result is AppResult.Success)
        val receipt = (result as AppResult.Success).data
        assertEquals(42L, receipt.idLaporan)
        assertEquals("SDN 1 Yogyakarta", receipt.namaSekolah)
        assertEquals("Yogyakarta", receipt.kota)
        assertEquals(ReportStatus.LAPORAN_BARU, receipt.status)
        assertTrue(receipt.waktuKejadianEpochMillis > 0L)
        assertTrue(receipt.waktuDiterimaEpochMillis >= receipt.waktuKejadianEpochMillis)
    }

    @Test
    fun `submitReport 400 maps Indonesian validation message and field errors`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(400)
                .setBody(
                    """
                    {
                      "success": false,
                      "message": "Waktu kejadian tidak boleh berada di masa depan.",
                      "errors": [
                        {
                          "field": "waktu_kejadian",
                          "message": "Waktu kejadian tidak boleh berada di masa depan."
                        }
                      ]
                    }
                    """.trimIndent(),
                ),
        )

        val result = repository.submitReport(
            CreateReportInput(
                nomorTelepon = "081234567890",
                namaSekolah = "SDN 1 Yogyakarta",
                kota = "Yogyakarta",
                waktuKejadianIso = "2027-01-01T00:00:00.000Z",
            ),
        )

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.Validation)
        val validation = error as AppError.Validation
        assertEquals("Waktu kejadian tidak boleh berada di masa depan.", validation.userMessage)
        assertEquals(
            "Waktu kejadian tidak boleh berada di masa depan.",
            validation.fieldErrors["waktu_kejadian"],
        )
    }

    @Test
    fun `submitReport 500 masks raw PostgreSQL or HTML error body with clean Indonesian message`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setBody("FATAL: postgres syntax error at SELECT * FROM laporan"),
        )

        val result = repository.submitReport(
            CreateReportInput(
                nomorTelepon = "081234567890",
                namaSekolah = "SDN 1 Yogyakarta",
                kota = "Yogyakarta",
                waktuKejadianIso = "2026-12-18T06:30:00.000Z",
            ),
        )

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.Server)
        assertFalse(error.userMessage.lowercase().contains("postgres"))
        assertFalse(error.userMessage.lowercase().contains("select"))
        assertTrue(error.userMessage.contains("server"))
    }

    @Test
    fun `submitReport handles offline connection failure with NetworkUnavailable Indonesian error`() = runBlocking {
        server.shutdown()

        val result = repository.submitReport(
            CreateReportInput(
                nomorTelepon = "081234567890",
                namaSekolah = "SDN 1 Yogyakarta",
                kota = "Yogyakarta",
                waktuKejadianIso = "2026-12-18T06:30:00.000Z",
            ),
        )

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.NetworkUnavailable)
        assertTrue(error.userMessage.contains("koneksi", ignoreCase = true))
    }

    @Test
    fun `submitReport handles timeout with Timeout Indonesian error`() = runBlocking {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))

        val result = repository.submitReport(
            CreateReportInput(
                nomorTelepon = "081234567890",
                namaSekolah = "SDN 1 Yogyakarta",
                kota = "Yogyakarta",
                waktuKejadianIso = "2026-12-18T06:30:00.000Z",
            ),
        )

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.Timeout)
        assertTrue(error.userMessage.contains("waktu", ignoreCase = true))
    }
}
