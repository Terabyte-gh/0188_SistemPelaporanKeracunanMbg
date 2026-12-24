package com.example.sistempelaporankeracunanmbg.ui.admin_area.reports

import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.RegionalMonitoringSummary
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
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
class AdminReportsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private fun sampleReport(
        id: Long,
        status: ReportStatus,
        updatedAtIso: String? = null,
        updatedAtMillis: Long? = null,
    ) = AdminReport(
        idLaporan = id,
        nomorTelepon = "081234567890",
        namaSekolah = "SDN $id Yogyakarta",
        kota = "Yogyakarta",
        waktuKejadianIso = "2026-12-21T06:00:00Z",
        waktuKejadianEpochMillis = 1_797_832_800_000L,
        waktuDiterimaIso = "2026-12-21T06:30:00Z",
        waktuDiterimaEpochMillis = 1_797_834_600_000L,
        status = status,
        updatedByAdminId = if (updatedAtIso != null) 1L else null,
        updatedAtIso = updatedAtIso,
        updatedAtEpochMillis = updatedAtMillis,
    )

    private class FakeReportsAdminRepository(
        var reportsResult: AppResult<List<AdminReport>> = AppResult.Success(emptyList()),
        var updateResultProvider: (Long, ReportStatus) -> AppResult<AdminReport> = { _, _ ->
            AppResult.Error(AppError.NotFound())
        },
    ) : AdminRepository {
        val sessionState = MutableStateFlow<AdminSession?>(
            AdminSession("jwt-valid", 1L, "admin", 28800L),
        )
        var logoutCalled = false

        override val sessionFlow: Flow<AdminSession?> = sessionState
        override suspend fun login(username: String, password: String): AppResult<AdminSession> =
            AppResult.Error(AppError.InvalidCredentials())

        override suspend fun logout(): AppResult<Unit> {
            logoutCalled = true
            sessionState.value = null
            return AppResult.Success(Unit)
        }

        override suspend fun getReports(): AppResult<List<AdminReport>> = reportsResult
        override suspend fun updateReportStatus(reportId: Long, targetStatus: ReportStatus): AppResult<AdminReport> =
            updateResultProvider(reportId, targetStatus)

        override suspend fun getRegionalMonitoring(): AppResult<RegionalMonitoringSummary> =
            AppResult.Success(RegionalMonitoringSummary("", emptyList()))
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadReports displays all statuses including Selesai and computes summary counters (FR-MGMT-12)`() = runTest {
        val reports = listOf(
            sampleReport(3L, ReportStatus.LAPORAN_BARU),
            sampleReport(2L, ReportStatus.DIPROSES, "2026-12-21T07:00:00Z", 1_797_836_400_000L),
            sampleReport(1L, ReportStatus.SELESAI, "2026-12-21T08:00:00Z", 1_797_840_000_000L),
        )
        val repo = FakeReportsAdminRepository(reportsResult = AppResult.Success(reports))
        val vm = AdminReportsViewModel(repo)

        vm.loadReports()

        val state = vm.uiState.value
        assertFalse(state.isInitialLoading)
        assertEquals(3, state.totalCount)
        assertEquals(1, state.newCount)
        assertEquals(1, state.inProgressCount)
        assertEquals(1, state.completedCount)
        assertEquals("admin", state.adminUsername)
        assertTrue(state.reports.any { it.status == ReportStatus.SELESAI })
    }

    @Test
    fun `status transition Laporan Baru to Diproses to Selesai retains Selesai row with updated_at`() = runTest {
        val initial = sampleReport(10L, ReportStatus.LAPORAN_BARU)
        val repo = FakeReportsAdminRepository(
            reportsResult = AppResult.Success(listOf(initial)),
            updateResultProvider = { id, status ->
                AppResult.Success(
                    sampleReport(
                        id = id,
                        status = status,
                        updatedAtIso = "2026-12-22T01:00:00Z",
                        updatedAtMillis = 1_797_901_200_000L,
                    ),
                )
            },
        )
        val vm = AdminReportsViewModel(repo)
        vm.loadReports()

        vm.updateStatus(10L, ReportStatus.DIPROSES)
        assertEquals(ReportStatus.DIPROSES, vm.uiState.value.reports.first().status)
        assertNotNull(vm.uiState.value.reports.first().updatedAtIso)

        vm.updateStatus(10L, ReportStatus.SELESAI)
        val afterSelesai = vm.uiState.value
        assertEquals(1, afterSelesai.reports.size)
        assertEquals(ReportStatus.SELESAI, afterSelesai.reports.first().status)
        assertEquals("2026-12-22T01:00:00Z", afterSelesai.reports.first().updatedAtIso)
    }

    @Test
    fun `ReportStatus transition matrix enforces Selesai as terminal final status`() {
        assertFalse(ReportStatus.LAPORAN_BARU.isFinal)
        assertFalse(ReportStatus.DIPROSES.isFinal)
        assertTrue(ReportStatus.SELESAI.isFinal)

        assertTrue(ReportStatus.LAPORAN_BARU.canTransitionTo(ReportStatus.DIPROSES))
        assertTrue(ReportStatus.LAPORAN_BARU.canTransitionTo(ReportStatus.SELESAI))
        assertFalse(ReportStatus.LAPORAN_BARU.canTransitionTo(ReportStatus.LAPORAN_BARU))

        assertTrue(ReportStatus.DIPROSES.canTransitionTo(ReportStatus.SELESAI))
        assertFalse(ReportStatus.DIPROSES.canTransitionTo(ReportStatus.DIPROSES))
        assertFalse(ReportStatus.DIPROSES.canTransitionTo(ReportStatus.LAPORAN_BARU))

        assertFalse(ReportStatus.SELESAI.canTransitionTo(ReportStatus.DIPROSES))
        assertFalse(ReportStatus.SELESAI.canTransitionTo(ReportStatus.SELESAI))
        assertFalse(ReportStatus.SELESAI.canTransitionTo(ReportStatus.LAPORAN_BARU))
    }

    @Test
    fun `Selesai status is final and rejects transition back to Diproses without calling repository`() = runTest {
        var updateCalls = 0
        val completed = sampleReport(
            id = 12L,
            status = ReportStatus.SELESAI,
            updatedAtIso = "2026-12-22T01:00:00Z",
            updatedAtMillis = 1_797_901_200_000L,
        )
        val repo = FakeReportsAdminRepository(
            reportsResult = AppResult.Success(listOf(completed)),
            updateResultProvider = { _, _ ->
                updateCalls += 1
                AppResult.Success(completed)
            },
        )
        val vm = AdminReportsViewModel(repo)
        vm.loadReports()

        vm.updateStatus(12L, ReportStatus.DIPROSES)

        val state = vm.uiState.value
        assertEquals(0, updateCalls)
        assertEquals(ReportStatus.SELESAI, state.reports.first().status)
        assertNull(state.statusSuccessMessage)
        assertEquals(ReportStatus.finalStatusLockedMessage, state.errorMessage)
    }

    @Test
    fun `failed status update preserves old status and surfaces Indonesian error (FR-MGMT-11)`() = runTest {
        val initial = sampleReport(5L, ReportStatus.LAPORAN_BARU)
        val repo = FakeReportsAdminRepository(
            reportsResult = AppResult.Success(listOf(initial)),
            updateResultProvider = { _, _ -> AppResult.Error(AppError.NetworkUnavailable()) },
        )
        val vm = AdminReportsViewModel(repo)
        vm.loadReports()

        vm.updateStatus(5L, ReportStatus.DIPROSES)

        val state = vm.uiState.value
        assertEquals(ReportStatus.LAPORAN_BARU, state.reports.first().status)
        assertNull(state.statusSuccessMessage)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `401 SessionExpired emits SessionInvalidated event`() = runTest {
        val repo = FakeReportsAdminRepository(
            reportsResult = AppResult.Error(AppError.SessionExpired()),
        )
        val vm = AdminReportsViewModel(repo)

        vm.loadReports()

        val event = vm.events.first()
        assertTrue(event is AdminReportsEvent.SessionInvalidated)
    }

    @Test
    fun `logout clears session via repository and emits LoggedOut`() = runTest {
        val repo = FakeReportsAdminRepository()
        val vm = AdminReportsViewModel(repo)

        vm.logout()

        assertTrue(repo.logoutCalled)
        assertEquals(AdminReportsEvent.LoggedOut, vm.events.first())
    }
}
