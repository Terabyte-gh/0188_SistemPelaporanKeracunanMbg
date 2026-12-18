package com.example.sistempelaporankeracunanmbg.domain.model

sealed interface AppResult<out T> {
    data class Success<T>(
        val data: T,
        val message: String? = null,
    ) : AppResult<T>

    data class Error(
        val error: AppError,
    ) : AppResult<Nothing>
}
