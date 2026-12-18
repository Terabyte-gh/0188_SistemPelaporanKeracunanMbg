package com.example.sistempelaporankeracunanmbg.data.remote.api

import com.example.sistempelaporankeracunanmbg.data.remote.dto.AdminReportDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.ApiResponseDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.LoginDataDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.LoginRequestDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.MonitoringResponseDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.SimpleMessageResponseDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.UpdateReportStatusRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AdminApiService {
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequestDto,
    ): Response<ApiResponseDto<LoginDataDto>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<SimpleMessageResponseDto>

    @GET("api/admin/reports")
    suspend fun getAllReports(): Response<ApiResponseDto<List<AdminReportDto>>>

    @PATCH("api/admin/reports/{id}/status")
    suspend fun updateReportStatus(
        @Path("id") reportId: Long,
        @Body request: UpdateReportStatusRequestDto,
    ): Response<ApiResponseDto<AdminReportDto>>

    @GET("api/admin/monitoring")
    suspend fun getMonitoring(): Response<MonitoringResponseDto>
}
