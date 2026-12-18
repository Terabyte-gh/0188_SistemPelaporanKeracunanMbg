package com.example.sistempelaporankeracunanmbg.domain.model

sealed class AppError(open val userMessage: String) {
    data class NetworkUnavailable(
        override val userMessage: String =
            "Tidak dapat terhubung ke server. Periksa koneksi internet Anda lalu coba lagi.",
    ) : AppError(userMessage)

    data class Timeout(
        override val userMessage: String =
            "Waktu koneksi ke server habis. Pastikan jaringan stabil lalu coba lagi.",
    ) : AppError(userMessage)

    data class Validation(
        override val userMessage: String,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : AppError(userMessage)

    data class InvalidCredentials(
        override val userMessage: String = "Username atau kata sandi salah.",
    ) : AppError(userMessage)

    data class SessionExpired(
        override val userMessage: String =
            "Sesi admin telah berakhir atau tidak valid. Silakan login kembali.",
    ) : AppError(userMessage)

    data class NotFound(
        override val userMessage: String = "Data yang diminta tidak ditemukan.",
    ) : AppError(userMessage)

    data class RateLimited(
        override val userMessage: String =
            "Terlalu banyak permintaan dalam waktu singkat. Silakan tunggu beberapa saat.",
    ) : AppError(userMessage)

    data class Server(
        override val userMessage: String =
            "Terjadi kendala pada server. Silakan coba beberapa saat lagi.",
    ) : AppError(userMessage)

    data class Unknown(
        override val userMessage: String =
            "Terjadi kesalahan yang tidak terduga. Silakan coba lagi.",
    ) : AppError(userMessage)
}
