package com.example.sistempelaporankeracunanmbg.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
)

data class AdminUserDto(
    @SerializedName("id_admin") val idAdmin: Long,
    @SerializedName("username") val username: String,
)

data class LoginDataDto(
    @SerializedName("token") val token: String,
    @SerializedName("expires_in") val expiresIn: Long,
    @SerializedName("admin") val admin: AdminUserDto,
)
