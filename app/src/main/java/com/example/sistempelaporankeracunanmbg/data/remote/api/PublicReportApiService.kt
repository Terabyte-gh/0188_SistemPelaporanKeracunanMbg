package com.example.sistempelaporankeracunanmbg.data.remote.api

import com.example.sistempelaporankeracunanmbg.data.remote.dto.ApiResponseDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.CreateReportRequestDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.PublicReportReceiptDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Strictly public reporting API surface (POST only; no public GET per SRS 5.3.5).
 */
interface PublicReportApiService {
    @POST("api/reports")
    suspend fun submitReport(
        @Body request: CreateReportRequestDto,
    ): Response<ApiResponseDto<PublicReportReceiptDto>>
}
