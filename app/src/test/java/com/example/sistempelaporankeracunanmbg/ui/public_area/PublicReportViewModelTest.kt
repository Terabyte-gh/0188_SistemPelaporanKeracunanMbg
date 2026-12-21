package com.example.sistempelaporankeracunanmbg.ui.public_area

import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.CreateReportInput
import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.domain.repository.PublicReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PublicReportViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val fixedNow = 1_797_897_600_000L

    private class FakePublicReportRepository(
        var nextResult: AppResult<PublicReportReceipt>,
    ) : PublicReportRepository {
        var callCount: Int = 0
        var lastInput: CreateReportInput? = null

        override suspend fun submitReport(input: CreateReportInput): AppResult<PublicReportReceipt> {
            callCount++
            lastInput = input
            return nextResult
        }
    }

    private fun sampleReceipt() = PublicReportReceipt(
        idLaporan = 77L,
        namaSekolah = "SDN 1 Yogyakarta",
        kota = "Yogyakarta",
        waktuKejadianIso = "2026-12-21T23:00:00Z",
        waktuKejadianEpochMillis = fixedNow - 3_600_000L,
        waktuDiterimaIso = "2026-12-22T00:00:00Z",
        waktuDiterimaEpochMillis = fixedNow,
        status = ReportStatus.LAPORAN_BARU,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `invalid form triggers inline errors and shake without calling repository`() {
        val repo = FakePublicReportRepository(AppResult.Success(sampleReceipt()))
        val vm = PublicReportViewModel(repository = repo, clockMillis = { fixedNow })

        vm.onNomorTeleponChanged("tidak-valid")
        vm.onNamaSekolahChanged("")
        vm.onKotaChanged("Yogyakarta")
        vm.onWaktuKejadianSelected(fixedNow + 120_000L) // future time
        vm.submitReport()

        val state = vm.uiState.value
        assertEquals(0, repo.callCount)
        assertNull(state.submittedReceipt)
        assertNotNull(state.nomorTeleponError)
        assertNotNull(state.namaSekolahError)
        assertNull(state.kotaError)
        assertNotNull(state.waktuKejadianError)
        assertTrue(state.validationSummary.size == 3)
        assertTrue(state.shakeTrigger >= 1)
    }

    @Test
    fun `valid submission displays confirmed receipt ONLY after backend success`() {
        val receipt = sampleReceipt()
        val repo = FakePublicReportRepository(AppResult.Success(receipt))
        val vm = PublicReportViewModel(repository = repo, clockMillis = { fixedNow })

        vm.onNomorTeleponChanged("081234567890")
        vm.onNamaSekolahChanged("SDN 1 Yogyakarta")
        vm.onKotaChanged("Yogyakarta")
        vm.onWaktuKejadianSelected(fixedNow - 3_600_000L)
        vm.submitReport()

        val state = vm.uiState.value
        assertEquals(1, repo.callCount)
        assertFalse(state.isSubmitting)
        assertNull(state.submitErrorMessage)
        assertEquals(receipt, state.submittedReceipt)
        assertEquals(ReportStatus.LAPORAN_BARU, state.submittedReceipt?.status)
    }

    @Test
    fun `offline failure shows Indonesian error without false success and retry succeeds when server recovers`() {
        val repo = FakePublicReportRepository(AppResult.Error(AppError.NetworkUnavailable()))
        val vm = PublicReportViewModel(repository = repo, clockMillis = { fixedNow })

        vm.onNomorTeleponChanged("081234567890")
        vm.onNamaSekolahChanged("SDN 1 Yogyakarta")
        vm.onKotaChanged("Yogyakarta")
        vm.onWaktuKejadianSelected(fixedNow - 3_600_000L)
        vm.submitReport()

        val failedState = vm.uiState.value
        assertEquals(1, repo.callCount)
        assertFalse(failedState.isSubmitting)
        // FR-REPORT-15 & SRS 5.1.7 / 5.2.6: NEVER display fake success confirmation on network failure
        assertNull(failedState.submittedReceipt)
        assertNotNull(failedState.submitErrorMessage)
        assertTrue(failedState.submitErrorMessage!!.contains("koneksi", ignoreCase = true))
        // Inputs remain intact for effortless retry
        assertEquals("081234567890", failedState.nomorTelepon)
        assertEquals("SDN 1 Yogyakarta", failedState.namaSekolah)

        // Retry after backend recovers
        val expectedReceipt = sampleReceipt()
        repo.nextResult = AppResult.Success(expectedReceipt)
        vm.retrySubmit()

        val retriedState = vm.uiState.value
        assertEquals(2, repo.callCount)
        assertNull(retriedState.submitErrorMessage)
        assertEquals(expectedReceipt, retriedState.submittedReceipt)
    }

    @Test
    fun `server 400 validation maps field error onto matching input and keeps receipt null`() {
        val repo = FakePublicReportRepository(
            AppResult.Error(
                AppError.Validation(
                    userMessage = "Waktu kejadian tidak boleh berada di masa depan.",
                    fieldErrors = mapOf("waktu_kejadian" to "Waktu kejadian tidak boleh berada di masa depan."),
                ),
            ),
        )
        val vm = PublicReportViewModel(repository = repo, clockMillis = { fixedNow })

        vm.onNomorTeleponChanged("081234567890")
        vm.onNamaSekolahChanged("SDN 1 Yogyakarta")
        vm.onKotaChanged("Yogyakarta")
        vm.onWaktuKejadianSelected(fixedNow - 1_000L)
        vm.submitReport()

        val state = vm.uiState.value
        assertNull(state.submittedReceipt)
        assertEquals("Waktu kejadian tidak boleh berada di masa depan.", state.waktuKejadianError)
        assertEquals("Waktu kejadian tidak boleh berada di masa depan.", state.submitErrorMessage)
        assertTrue(state.shakeTrigger >= 1)
    }

    @Test
    fun `resetForNewReport clears fields and receipt cleanly`() {
        val repo = FakePublicReportRepository(AppResult.Success(sampleReceipt()))
        val vm = PublicReportViewModel(repository = repo, clockMillis = { fixedNow })

        vm.onNomorTeleponChanged("081234567890")
        vm.onNamaSekolahChanged("SDN 1 Yogyakarta")
        vm.onKotaChanged("Yogyakarta")
        vm.onWaktuKejadianSelected(fixedNow - 1_000L)
        vm.submitReport()
        assertNotNull(vm.uiState.value.submittedReceipt)

        vm.resetForNewReport()
        val resetState = vm.uiState.value
        assertEquals("", resetState.nomorTelepon)
        assertEquals("", resetState.namaSekolah)
        assertEquals("", resetState.kota)
        assertNull(resetState.waktuKejadianEpochMillis)
        assertNull(resetState.submittedReceipt)
    }
}
