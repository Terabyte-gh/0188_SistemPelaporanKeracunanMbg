package com.example.sistempelaporankeracunanmbg.ui.admin_area.reports

import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus

/**
 * UI state for Kelola Laporan (FR-MGMT-01..12).
 * [reports] ALWAYS preserves all stored reports including "Selesai" (FR-MGMT-12).
 */
data class AdminReportsUiState(
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoggingOut: Boolean = false,
    val adminUsername: String = "",
    val reports: List<AdminReport> = emptyList(),
    val updatingReportId: Long? = null,
    val errorMessage: String? = null,
    val statusSuccessMessage: String? = null,
) {
    val totalCount: Int get() = reports.size
    val newCount: Int get() = reports.count { it.status == ReportStatus.LAPORAN_BARU }
    val inProgressCount: Int get() = reports.count { it.status == ReportStatus.DIPROSES }
    val completedCount: Int get() = reports.count { it.status == ReportStatus.SELESAI }
}

sealed interface AdminReportsEvent {
    data class SessionInvalidated(val reason: String?) : AdminReportsEvent
    data object LoggedOut : AdminReportsEvent
}
