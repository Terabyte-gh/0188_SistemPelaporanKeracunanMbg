package com.example.sistempelaporankeracunanmbg.data.repository

import com.example.sistempelaporankeracunanmbg.data.mapper.ApiErrorMapper
import com.example.sistempelaporankeracunanmbg.data.mapper.AuthErrorContext
import com.example.sistempelaporankeracunanmbg.data.mapper.toDomain
import com.example.sistempelaporankeracunanmbg.data.mapper.toRequestDto
import com.example.sistempelaporankeracunanmbg.data.remote.api.PublicReportApiService
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.CreateReportInput
import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt
import com.example.sistempelaporankeracunanmbg.domain.repository.PublicReportRepository

class PublicReportRepositoryImpl(
    private val publicApi: PublicReportApiService,
    private val errorMapper: ApiErrorMapper = ApiErrorMapper(),
) : PublicReportRepository {

    override suspend fun submitReport(input: CreateReportInput): AppResult<PublicReportReceipt> {
        return try {
            val response = publicApi.submitReport(input.toRequestDto())
            if (response.isSuccessful) {
                val body = response.body()
                val receiptDto = body?.data
                if (body?.success == true && receiptDto != null) {
                    AppResult.Success(
                        data = receiptDto.toDomain(),
                        message = body.message,
                    )
                } else {
                    AppResult.Error(
                        AppError.Server("Server belum mengonfirmasi penyimpanan laporan. Silakan coba lagi."),
                    )
                }
            } else {
                val errorBody = response.errorBody()?.string()
                AppResult.Error(
                    errorMapper.mapHttpError(
                        code = response.code(),
                        errorBody = errorBody,
                        context = AuthErrorContext.PUBLIC,
                    ),
                )
            }
        } catch (throwable: Throwable) {
            AppResult.Error(errorMapper.mapThrowable(throwable))
        }
    }
}
