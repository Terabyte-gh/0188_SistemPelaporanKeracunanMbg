package com.example.sistempelaporankeracunanmbg.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiResponseDto<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null,
)

data class SimpleMessageResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
)

data class FieldErrorDto(
    @SerializedName("field") val field: String? = null,
    @SerializedName("message") val message: String? = null,
)

data class ApiErrorResponseDto(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("errors") val errors: List<FieldErrorDto>? = null,
)
