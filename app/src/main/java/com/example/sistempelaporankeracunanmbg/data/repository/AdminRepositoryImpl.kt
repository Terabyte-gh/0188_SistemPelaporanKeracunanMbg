package com.example.sistempelaporankeracunanmbg.data.repository

import com.example.sistempelaporankeracunanmbg.data.local.session.AdminSessionStore
import com.example.sistempelaporankeracunanmbg.data.mapper.ApiErrorMapper
import com.example.sistempelaporankeracunanmbg.data.mapper.AuthErrorContext
import com.example.sistempelaporankeracunanmbg.data.mapper.toAdminSession
import com.example.sistempelaporankeracunanmbg.data.mapper.toDomain
import com.example.sistempelaporankeracunanmbg.data.remote.api.AdminApiService
import com.example.sistempelaporankeracunanmbg.data.remote.dto.LoginRequestDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.UpdateReportStatusRequestDto
import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.RegionalMonitoringSummary
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class AdminRepositoryImpl(
    private val adminApi: AdminApiService,
    private val sessionStore: AdminSessionStore,
    private val errorMapper: ApiErrorMapper = ApiErrorMapper(),
) : AdminRepository {

    override val sessionFlow: Flow<AdminSession?>
        get() = sessionStore.sessionFlow

    override suspend fun login(username: String, password: String): AppResult<AdminSession> {
        return try {
            val response = adminApi.login(
                LoginRequestDto(
                    username = username.trim(),
                    password = password,
                ),
            )
            if (response.isSuccessful) {
                val body = response.body()
                val loginData = body?.data
                if (body?.success == true && loginData != null) {
                    val session = loginData.toAdminSession()
                    sessionStore.saveSession(session)
                    AppResult.Success(
                        data = session,
                        message = body.message,
                    )
                } else {
                    AppResult.Error(AppError.Server("Respons login dari server tidak lengkap."))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                AppResult.Error(
                    errorMapper.mapHttpError(
                        code = response.code(),
                        errorBody = errorBody,
                        context = AuthErrorContext.LOGIN,
                    ),
                )
            }
        } catch (throwable: Throwable) {
            AppResult.Error(errorMapper.mapThrowable(throwable))
        }
    }

    override suspend fun logout(): AppResult<Unit> {
        return try {
            val response = adminApi.logout()
            val message = if (response.isSuccessful) {
                response.body()?.message ?: "Logout berhasil. Sesi admin telah diakhiri."
            } else {
                "Sesi admin lokal telah diakhiri."
            }
            AppResult.Success(data = Unit, message = message)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Throwable) {
            // Even if network is unreachable during logout, local admin access must close (FR-AUTH-06..07).
            AppResult.Success(data = Unit, message = "Sesi admin lokal telah diakhiri.")
        } finally {
            sessionStore.clearSession()
        }
    }

    override suspend fun getReports(): AppResult<List<AdminReport>> {
        return try {
            val response = adminApi.getAllReports()
            if (response.isSuccessful) {
                val body = response.body()
                val reportsDto = body?.data
                if (body?.success == true && reportsDto != null) {
                    AppResult.Success(
                        data = reportsDto.map { it.toDomain() },
                        message = body.message,
                    )
                } else {
                    AppResult.Error(AppError.Server("Data daftar laporan dari server tidak valid."))
                }
            } else {
                if (response.code() == 401) {
                    sessionStore.clearSession()
                }
                val errorBody = response.errorBody()?.string()
                AppResult.Error(
                    errorMapper.mapHttpError(
                        code = response.code(),
                        errorBody = errorBody,
                        context = AuthErrorContext.PROTECTED_ADMIN,
                    ),
                )
            }
        } catch (throwable: Throwable) {
            AppResult.Error(errorMapper.mapThrowable(throwable))
        }
    }

    override suspend fun updateReportStatus(
        reportId: Long,
        targetStatus: ReportStatus,
    ): AppResult<AdminReport> {
        if (targetStatus == ReportStatus.LAPORAN_BARU) {
            return AppResult.Error(
                AppError.Validation("Status hanya dapat diubah menjadi 'Diproses' atau 'Selesai'."),
            )
        }

        return try {
            val response = adminApi.updateReportStatus(
                reportId = reportId,
                request = UpdateReportStatusRequestDto(status = targetStatus.apiValue),
            )
            if (response.isSuccessful) {
                val body = response.body()
                val updatedDto = body?.data
                if (body?.success == true && updatedDto != null) {
                    AppResult.Success(
                        data = updatedDto.toDomain(),
                        message = body.message,
                    )
                } else {
                    AppResult.Error(AppError.Server("Respons pembaruan status dari server tidak lengkap."))
                }
            } else {
                if (response.code() == 401) {
                    sessionStore.clearSession()
                }
                val errorBody = response.errorBody()?.string()
                AppResult.Error(
                    errorMapper.mapHttpError(
                        code = response.code(),
                        errorBody = errorBody,
                        context = AuthErrorContext.PROTECTED_ADMIN,
                    ),
                )
            }
        } catch (throwable: Throwable) {
            AppResult.Error(errorMapper.mapThrowable(throwable))
        }
    }

    override suspend fun getRegionalMonitoring(): AppResult<RegionalMonitoringSummary> {
        return try {
            val response = adminApi.getMonitoring()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.data != null) {
                    AppResult.Success(
                        data = body.toDomain(),
                        message = body.message,
                    )
                } else {
                    AppResult.Error(AppError.Server("Data monitoring dari server tidak valid."))
                }
            } else {
                if (response.code() == 401) {
                    sessionStore.clearSession()
                }
                val errorBody = response.errorBody()?.string()
                AppResult.Error(
                    errorMapper.mapHttpError(
                        code = response.code(),
                        errorBody = errorBody,
                        context = AuthErrorContext.PROTECTED_ADMIN,
                    ),
                )
            }
        } catch (throwable: Throwable) {
            AppResult.Error(errorMapper.mapThrowable(throwable))
        }
    }
}
