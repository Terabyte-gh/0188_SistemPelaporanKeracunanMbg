package com.example.sistempelaporankeracunanmbg.nfr

import com.example.sistempelaporankeracunanmbg.data.local.session.AdminSessionStore
import com.example.sistempelaporankeracunanmbg.data.mapper.ApiErrorMapper
import com.example.sistempelaporankeracunanmbg.data.mapper.AuthErrorContext
import com.example.sistempelaporankeracunanmbg.data.mapper.DEFAULT_MONITORING_DISCLAIMER
import com.example.sistempelaporankeracunanmbg.data.remote.NetworkModule
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Automated verification of Non-Functional Requirements (SRS 5.1 Performance, 5.2 Safety, 5.3 Security).
 */
class NfrComplianceTest {

    private class DummySessionStore : AdminSessionStore {
        override val sessionFlow: Flow<AdminSession?> = flowOf(null)
        override suspend fun getSession(): AdminSession? = null
        override suspend fun getToken(): String? = null
        override suspend fun saveSession(session: AdminSession) = Unit
        override suspend fun clearSession() = Unit
    }

    @Test
    fun `SRS 5-3-3 allows emulator and LAN HTTP in debug and enforces HTTPS in release`() {
        assertEquals(
            "http://10.0.2.2:3000/",
            NetworkModule.validateAndNormalizeBaseUrl("http://10.0.2.2:3000", allowCleartextHttp = true),
        )
        assertEquals(
            "http://192.168.1.25:3000/",
            NetworkModule.validateAndNormalizeBaseUrl("http://192.168.1.25:3000", allowCleartextHttp = true),
        )
        assertEquals(
            "https://api.pelaporan-mbg.id/",
            NetworkModule.validateAndNormalizeBaseUrl("https://api.pelaporan-mbg.id", allowCleartextHttp = false),
        )

        var rejectedCleartextInRelease = false
        try {
            NetworkModule.validateAndNormalizeBaseUrl(
                rawUrl = "http://192.168.1.25:3000/",
                allowCleartextHttp = false,
            )
        } catch (ex: IllegalArgumentException) {
            rejectedCleartextInRelease = true
            assertTrue(ex.message.orEmpty().contains("HTTPS"))
        }
        assertTrue("Release must reject cleartext HTTP URLs", rejectedCleartextInRelease)
    }

    @Test
    fun `SRS 5-1 OkHttp client enforces maximum 5-second timeout budget for all API operations`() {
        val client = NetworkModule.createOkHttpClient(
            sessionStore = DummySessionStore(),
            enableLogging = false,
        )

        assertTrue(client.connectTimeoutMillis in 1..5000)
        assertTrue(client.readTimeoutMillis in 1..5000)
        assertTrue(client.writeTimeoutMillis in 1..5000)
        assertTrue(client.callTimeoutMillis in 1..5000)
    }

    @Test
    fun `SRS 5-3-9 ApiErrorMapper sanitizes HTML, SQL, and stack traces across error codes`() {
        val mapper = ApiErrorMapper()
        val sensitivePayloads = listOf(
            "<html><body>502 Bad Gateway</body></html>",
            """{"message":"FATAL: password authentication failed for postgres on SELECT * FROM admin"}""",
            """{"message":"SyntaxError: Unexpected token at node:internal/process"}""",
            """{"message":"connect ECONNREFUSED 127.0.0.1:5432"}""",
        )

        for (code in listOf(400, 404, 500, 502)) {
            for (payload in sensitivePayloads) {
                val mapped = mapper.mapHttpError(code, payload, AuthErrorContext.PUBLIC)
                val lower = mapped.userMessage.lowercase()
                assertFalse("Leaked html for code $code", lower.contains("<html"))
                assertFalse("Leaked postgres for code $code", lower.contains("postgres"))
                assertFalse("Leaked SQL for code $code", lower.contains("select "))
                assertFalse("Leaked stack for code $code", lower.contains("at node:"))
                assertFalse("Leaked errno for code $code", lower.contains("econnrefused"))
            }
        }
    }

    @Test
    fun `SRS 5-3-10 PublicReportReceipt contains zero reporter phone number fields`() {
        val fieldNames = PublicReportReceipt::class.java.declaredFields.map { it.name.lowercase() }
        assertFalse(fieldNames.any { it.contains("telepon") || it.contains("phone") })
    }

    @Test
    fun `FR-MON-08 and SRS 5-2 default monitoring disclaimer explicitly distinguishes reports from confirmed cases`() {
        val lower = DEFAULT_MONITORING_DISCLAIMER.lowercase()
        assertTrue(lower.contains("jumlah laporan"))
        assertTrue(lower.contains("bukan jumlah korban"))
        assertTrue(lower.contains("terkonfirmasi"))
    }
}
