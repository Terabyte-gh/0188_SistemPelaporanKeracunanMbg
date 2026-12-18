package com.example.sistempelaporankeracunanmbg.data.local.session

import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import kotlinx.coroutines.flow.Flow

interface AdminSessionStore {
    val sessionFlow: Flow<AdminSession?>
    suspend fun getSession(): AdminSession?
    suspend fun getToken(): String?
    suspend fun saveSession(session: AdminSession)
    suspend fun clearSession()
}
