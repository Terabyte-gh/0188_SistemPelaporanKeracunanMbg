package com.example.sistempelaporankeracunanmbg.domain.repository

import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.RegionalMonitoringSummary
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import kotlinx.coroutines.flow.Flow

interface AdminRepository {
    val sessionFlow: Flow<AdminSession?>
    suspend fun login(username: String, password: String): AppResult<AdminSession>
    suspend fun logout(): AppResult<Unit>
    suspend fun getReports(): AppResult<List<AdminReport>>
    suspend fun updateReportStatus(reportId: Long, targetStatus: ReportStatus): AppResult<AdminReport>
    suspend fun getRegionalMonitoring(): AppResult<RegionalMonitoringSummary>
}
