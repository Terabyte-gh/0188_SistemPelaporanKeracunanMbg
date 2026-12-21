package com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring

import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.CityMonitoringItem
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AdminMonitoringViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeMonitoringAdminRepository(
        var monitoringResult: AppResult<RegionalMonitoringSummary>,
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

        override suspend fun getReports(): AppResult<List<AdminReport>> = AppResult.Success(emptyList())
        override suspend fun updateReportStatus(reportId: Long, targetStatus: ReportStatus): AppResult<AdminReport> =
            AppResult.Error(AppError.NotFound())

        override suspend fun getRegionalMonitoring(): AppResult<RegionalMonitoringSummary> = monitoringResult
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
    fun `loadMonitoring exposes city items, active totals, and FR-MON-08 disclaimer`() = runTest {
        val disclaimer =
            "Angka yang ditampilkan merupakan jumlah laporan dugaan keracunan aktif (Laporan Baru dan Diproses), bukan jumlah korban atau kasus yang telah terkonfirmasi secara medis."
        val summary = RegionalMonitoringSummary(
            disclaimer = disclaimer,
            items = listOf(
                CityMonitoringItem("Yogyakarta", 3, 2, 1),
                CityMonitoringItem("Sleman", 1, 1, 0),
            ),
        )
        val repo = FakeMonitoringAdminRepository(AppResult.Success(summary))
        val vm = AdminMonitoringViewModel(repo)

        vm.loadMonitoring()

        val state = vm.uiState.value
        assertFalse(state.isInitialLoading)
        assertEquals(disclaimer, state.disclaimer)
        assertEquals(2, state.totalCitiesWithActiveReports)
        assertEquals(4, state.totalActiveReports)
        assertEquals(3, state.maxCityCount)
    }

    @Test
    fun `empty active list when all reports are Selesai preserves disclaimer and exposes empty state (FR-MON-07)`() = runTest {
        val summary = RegionalMonitoringSummary(
            disclaimer = "Angka merupakan jumlah laporan, bukan jumlah korban.",
            items = emptyList(),
        )
        val repo = FakeMonitoringAdminRepository(AppResult.Success(summary))
        val vm = AdminMonitoringViewModel(repo)

        vm.loadMonitoring()

        val state = vm.uiState.value
        assertTrue(state.cityItems.isEmpty())
        assertEquals(0, state.totalActiveReports)
        assertTrue(state.disclaimer.contains("bukan jumlah korban"))
    }

    @Test
    fun `401 SessionExpired emits SessionInvalidated and logout emits LoggedOut`() = runTest {
        val repo = FakeMonitoringAdminRepository(AppResult.Error(AppError.SessionExpired()))
        val vm = AdminMonitoringViewModel(repo)

        vm.loadMonitoring()
        assertTrue(vm.events.first() is AdminMonitoringEvent.SessionInvalidated)

        vm.logout()
        assertTrue(repo.logoutCalled)
        assertEquals(AdminMonitoringEvent.LoggedOut, vm.events.first())
    }
}
