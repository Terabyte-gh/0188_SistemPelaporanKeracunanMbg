package com.example.sistempelaporankeracunanmbg

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.CityMonitoringItem
import com.example.sistempelaporankeracunanmbg.domain.model.CreateReportInput
import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt
import com.example.sistempelaporankeracunanmbg.domain.model.RegionalMonitoringSummary
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import com.example.sistempelaporankeracunanmbg.domain.repository.PublicReportRepository
import com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring.AdminMonitoringScreen
import com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring.AdminMonitoringViewModel
import com.example.sistempelaporankeracunanmbg.ui.admin_area.reports.AdminReportsScreen
import com.example.sistempelaporankeracunanmbg.ui.admin_area.reports.AdminReportsViewModel
import com.example.sistempelaporankeracunanmbg.ui.public_area.PublicHomeScreen
import com.example.sistempelaporankeracunanmbg.ui.public_area.PublicReportScreen
import com.example.sistempelaporankeracunanmbg.ui.public_area.PublicReportViewModel
import com.example.sistempelaporankeracunanmbg.ui.theme.SistemPelaporanKeracunanMBGTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MbgScreensInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class StubPublicRepo : PublicReportRepository {
        override suspend fun submitReport(input: CreateReportInput): AppResult<PublicReportReceipt> =
            AppResult.Error(AppError.NetworkUnavailable())
    }

    private class StubAdminRepo(
        private val reports: List<AdminReport>,
        private val monitoring: RegionalMonitoringSummary,
    ) : AdminRepository {
        override val sessionFlow: Flow<AdminSession?> = MutableStateFlow(
            AdminSession("jwt-ui-test", 1L, "admin", 28800L),
        )

        override suspend fun login(username: String, password: String): AppResult<AdminSession> =
            AppResult.Error(AppError.InvalidCredentials())

        override suspend fun logout(): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun getReports(): AppResult<List<AdminReport>> = AppResult.Success(reports)
        override suspend fun updateReportStatus(reportId: Long, targetStatus: ReportStatus): AppResult<AdminReport> =
            AppResult.Error(AppError.NotFound())

        override suspend fun getRegionalMonitoring(): AppResult<RegionalMonitoringSummary> =
            AppResult.Success(monitoring)
    }

    @Test
    fun publicHomeScreen_displaysBuatLaporan_loginAdmin_andSafetyDisclaimer() {
        composeRule.setContent {
            SistemPelaporanKeracunanMBGTheme {
                PublicHomeScreen(
                    onNavigateToCreateReport = {},
                    onNavigateToAdminLogin = {},
                )
            }
        }

        composeRule.onNodeWithText("Buat Laporan").assertIsDisplayed()
        composeRule.onNodeWithText("Login Admin").assertIsDisplayed()
        composeRule.onNodeWithText("Informasi Keselamatan & Batasan Layanan").assertIsDisplayed()
    }

    @Test
    fun publicReportScreen_rendersStrictlyFourMandatoryInputs_withoutExtraFields() {
        val vm = PublicReportViewModel(repository = StubPublicRepo())
        composeRule.setContent {
            SistemPelaporanKeracunanMBGTheme {
                PublicReportScreen(
                    viewModel = vm,
                    onNavigateBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Nomor Telepon Pelapor *").assertIsDisplayed()
        composeRule.onNodeWithText("Nama Sekolah *").assertIsDisplayed()
        composeRule.onNodeWithText("Kota / Kabupaten *").assertIsDisplayed()
        composeRule.onNodeWithText("Tanggal & Waktu Kejadian *").assertIsDisplayed()
        composeRule.onNodeWithText("Gejala", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Upload Foto", substring = true).assertDoesNotExist()
    }

    @Test
    fun adminReportsScreen_displaysMandatoryFields_retainsSelesai_andHasNoDeleteAction() {
        val sample = AdminReport(
            idLaporan = 99L,
            nomorTelepon = "081234567890",
            namaSekolah = "SDN 1 Yogyakarta",
            kota = "Yogyakarta",
            waktuKejadianIso = "2026-12-23T06:00:00Z",
            waktuKejadianEpochMillis = 1_798_005_600_000L,
            waktuDiterimaIso = "2026-12-23T07:00:00Z",
            waktuDiterimaEpochMillis = 1_798_009_200_000L,
            status = ReportStatus.SELESAI,
            updatedByAdminId = 1L,
            updatedAtIso = "2026-12-23T08:00:00Z",
            updatedAtEpochMillis = 1_798_012_800_000L,
        )
        val vm = AdminReportsViewModel(
            StubAdminRepo(
                reports = listOf(sample),
                monitoring = RegionalMonitoringSummary("", emptyList()),
            ),
        )

        composeRule.setContent {
            SistemPelaporanKeracunanMBGTheme {
                AdminReportsScreen(
                    viewModel = vm,
                    onSelectMonitoringTab = {},
                    onLogoutComplete = {},
                    onSessionExpired = {},
                )
            }
        }

        composeRule.onNodeWithText("ID Laporan #99").assertIsDisplayed()
        composeRule.onNodeWithText("SDN 1 Yogyakarta").assertIsDisplayed()
        composeRule.onNodeWithText("081234567890").assertIsDisplayed()
        composeRule.onNodeWithText(ReportStatus.finalStatusLockedMessage).assertIsDisplayed()
        composeRule.onNode(hasText(ReportStatus.DIPROSES.apiValue) and hasClickAction()).assertDoesNotExist()
        composeRule.onNodeWithText("Hapus", substring = true).assertDoesNotExist()
    }

    @Test
    fun adminMonitoringScreen_displaysMandatoryDisclaimer_andCityCounts() {
        val disclaimer =
            "Angka yang ditampilkan merupakan jumlah laporan dugaan keracunan aktif (Laporan Baru dan Diproses), bukan jumlah korban atau kasus yang telah terkonfirmasi secara medis."
        val vm = AdminMonitoringViewModel(
            StubAdminRepo(
                reports = emptyList(),
                monitoring = RegionalMonitoringSummary(
                    disclaimer = disclaimer,
                    items = listOf(CityMonitoringItem("Yogyakarta", 3, 2, 1)),
                ),
            ),
        )

        composeRule.setContent {
            SistemPelaporanKeracunanMBGTheme {
                AdminMonitoringScreen(
                    viewModel = vm,
                    onSelectReportsTab = {},
                    onLogoutComplete = {},
                    onSessionExpired = {},
                )
            }
        }

        composeRule.onNodeWithText("Keterangan Angka Monitoring (Wajib Dibaca)").assertIsDisplayed()
        composeRule.onNodeWithText("Yogyakarta").assertIsDisplayed()
    }
}
