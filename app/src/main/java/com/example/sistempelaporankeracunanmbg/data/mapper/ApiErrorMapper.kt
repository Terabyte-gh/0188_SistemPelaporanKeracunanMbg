package com.example.sistempelaporankeracunanmbg.data.mapper

import com.example.sistempelaporankeracunanmbg.data.remote.dto.ApiErrorResponseDto
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

enum class AuthErrorContext {
    PUBLIC,
    LOGIN,
    PROTECTED_ADMIN,
}

class ApiErrorMapper(
    private val gson: Gson = Gson(),
) {
    fun mapHttpError(
        code: Int,
        errorBody: String?,
        context: AuthErrorContext,
    ): AppError {
        val parsed = parseErrorBody(errorBody)
        return when (code) {
            400 -> {
                val fieldErrors = parsed?.errors
                    .orEmpty()
                    .mapNotNull { item ->
                        val field = item.field?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                        val msg = sanitizeServerMessage(
                            raw = item.message,
                            fallback = "Isian tidak valid.",
                        )
                        field to msg
                    }
                    .toMap()

                val safeMessage = sanitizeServerMessage(
                    raw = parsed?.message,
                    fallback = "Data yang dikirimkan tidak valid. Mohon periksa kembali isian Anda.",
                )
                AppError.Validation(userMessage = safeMessage, fieldErrors = fieldErrors)
            }

            401 -> when (context) {
                AuthErrorContext.LOGIN -> AppError.InvalidCredentials(
                    userMessage = sanitizeServerMessage(
                        raw = parsed?.message,
                        fallback = "Username atau kata sandi salah.",
                    ),
                )

                AuthErrorContext.PROTECTED_ADMIN -> AppError.SessionExpired(
                    userMessage = "Sesi admin telah berakhir atau tidak valid. Silakan login kembali.",
                )

                AuthErrorContext.PUBLIC -> AppError.SessionExpired(
                    userMessage = "Akses tidak diizinkan.",
                )
            }

            403 -> AppError.SessionExpired(
                userMessage = "Akses ditolak oleh server.",
            )

            404 -> AppError.NotFound(
                userMessage = sanitizeServerMessage(
                    raw = parsed?.message,
                    fallback = "Data yang diminta tidak ditemukan.",
                ),
            )

            413 -> AppError.Validation(
                userMessage = "Ukuran data yang dikirim melebihi batas.",
            )

            429 -> AppError.RateLimited(
                userMessage = "Terlalu banyak permintaan dalam waktu singkat. Silakan tunggu beberapa saat lalu coba lagi.",
            )

            in 500..599 -> AppError.Server(
                userMessage = "Terjadi kendala pada server. Silakan coba beberapa saat lagi.",
            )

            else -> AppError.Unknown(
                userMessage = "Permintaan belum berhasil diproses. Silakan coba beberapa saat lagi.",
            )
        }
    }

    fun mapThrowable(throwable: Throwable): AppError {
        if (throwable is CancellationException) {
            throw throwable
        }

        return when (throwable) {
            is SocketTimeoutException, is InterruptedIOException -> AppError.Timeout()
            is UnknownHostException, is ConnectException, is IOException -> AppError.NetworkUnavailable()
            is JsonParseException, is IllegalArgumentException, is IllegalStateException ->
                AppError.Unknown("Format respons dari server tidak dapat diproses. Silakan coba lagi.")
            else -> AppError.Unknown()
        }
    }

    private fun parseErrorBody(errorBody: String?): ApiErrorResponseDto? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            gson.fromJson(errorBody, ApiErrorResponseDto::class.java)
        } catch (_: Exception) {
            null
        }
    }

    private fun sanitizeServerMessage(raw: String?, fallback: String): String {
        val candidate = raw?.trim() ?: return fallback
        if (candidate.isEmpty() || candidate.length > 220) {
            return fallback
        }
        val lower = candidate.lowercase()
        val hasTechnicalLeak = TECHNICAL_LEAK_MARKERS.any { marker -> lower.contains(marker) }
        return if (hasTechnicalLeak) fallback else candidate
    }

    companion object {
        private val TECHNICAL_LEAK_MARKERS = listOf(
            "<html",
            "<!doctype",
            "exception",
            "syntaxerror",
            "typeerror",
            "stack",
            "postgres",
            "psql",
            "fatal:",
            "select ",
            "insert ",
            "update ",
            "delete ",
            "econnrefused",
            "errno",
            "at node:",
            "at java.",
            "at com.",
        )
    }
}
