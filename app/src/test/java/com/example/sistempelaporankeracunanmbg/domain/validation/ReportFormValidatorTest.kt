package com.example.sistempelaporankeracunanmbg.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportFormValidatorTest {

    private val fixedNow = 1_797_897_600_000L // 2026-12-22T00:00:00Z

    @Test
    fun `accepts valid 4-field input with 08, 62, and +62 phone formats`() {
        for (phone in listOf("081234567890", "6281234567890", "+6281234567890", " 081234567890 ")) {
            val result = ReportFormValidator.validateAll(
                nomorTelepon = phone,
                namaSekolah = "SDN 1 Yogyakarta",
                kota = "Yogyakarta",
                waktuKejadianEpochMillis = fixedNow - 60_000L,
                nowEpochMillis = fixedNow,
            )
            assertTrue("Expected valid for $phone", result.isValid)
            assertTrue(result.summaryErrors.isEmpty())
        }
    }

    @Test
    fun `rejects empty required fields (FR-REPORT-07)`() {
        val result = ReportFormValidator.validateAll(
            nomorTelepon = "   ",
            namaSekolah = "",
            kota = " ",
            waktuKejadianEpochMillis = null,
            nowEpochMillis = fixedNow,
        )

        assertFalse(result.isValid)
        assertNotNull(result.nomorTeleponError)
        assertNotNull(result.namaSekolahError)
        assertNotNull(result.kotaError)
        assertNotNull(result.waktuKejadianError)
        assertEquals(4, result.summaryErrors.size)
    }

    @Test
    fun `rejects invalid Indonesian phone numbers (FR-REPORT-08)`() {
        val invalidPhones = listOf(
            "abc1234567",
            "12345",
            "0812-3456-7890",
            "0812 3456 7890",
            "99999999999",
            "081234567890123456789",
        )
        for (bad in invalidPhones) {
            assertNotNull(
                "Expected invalid phone error for $bad",
                ReportFormValidator.validateNomorTelepon(bad),
            )
        }
    }

    @Test
    fun `rejects future waktu_kejadian timestamp (FR-REPORT-09)`() {
        val futureError = ReportFormValidator.validateWaktuKejadian(
            epochMillis = fixedNow + 60_000L,
            nowEpochMillis = fixedNow,
        )
        assertNotNull(futureError)
        assertTrue(futureError!!.contains("masa depan", ignoreCase = true))

        assertNull(
            ReportFormValidator.validateWaktuKejadian(
                epochMillis = fixedNow,
                nowEpochMillis = fixedNow,
            ),
        )
    }

    @Test
    fun `rejects nama_sekolah exceeding 150 chars and kota exceeding 100 chars`() {
        assertNotNull(ReportFormValidator.validateNamaSekolah("A".repeat(151)))
        assertNull(ReportFormValidator.validateNamaSekolah("A".repeat(150)))

        assertNotNull(ReportFormValidator.validateKota("B".repeat(101)))
        assertNull(ReportFormValidator.validateKota("B".repeat(100)))
    }
}
