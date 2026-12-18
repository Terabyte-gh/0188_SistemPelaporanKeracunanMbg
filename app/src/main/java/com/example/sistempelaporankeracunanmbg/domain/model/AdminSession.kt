package com.example.sistempelaporankeracunanmbg.domain.model

data class AdminSession(
    val token: String,
    val adminId: Long,
    val username: String,
    val expiresInSeconds: Long,
)
