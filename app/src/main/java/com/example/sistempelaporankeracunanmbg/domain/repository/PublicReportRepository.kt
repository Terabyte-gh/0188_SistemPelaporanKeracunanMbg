package com.example.sistempelaporankeracunanmbg.domain.repository

import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.CreateReportInput
import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt

interface PublicReportRepository {
    suspend fun submitReport(input: CreateReportInput): AppResult<PublicReportReceipt>
}
