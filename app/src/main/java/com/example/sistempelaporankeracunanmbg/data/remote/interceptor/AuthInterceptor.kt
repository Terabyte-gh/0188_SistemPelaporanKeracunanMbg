package com.example.sistempelaporankeracunanmbg.data.remote.interceptor

import com.example.sistempelaporankeracunanmbg.data.local.session.AdminSessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches Admin Bearer JWT only to protected endpoints (/api/admin/* and /api/auth/logout),
 * and immediately clears local DataStore session if a protected endpoint returns 401.
 * Distinguishes 401 on /api/auth/login (invalid credentials) from 401 on protected routes.
 */
class AuthInterceptor(
    private val sessionStore: AdminSessionStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val encodedPath = originalRequest.url.encodedPath
        val isProtectedRoute = isProtectedEndpoint(encodedPath)

        val requestToProceed = if (isProtectedRoute && originalRequest.header("Authorization") == null) {
            val token = runBlocking(Dispatchers.IO) { sessionStore.getToken() }
            if (!token.isNullOrBlank()) {
                originalRequest.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                originalRequest
            }
        } else {
            originalRequest
        }

        val response = chain.proceed(requestToProceed)

        // Clear local session only on 401 from protected endpoints, never on /api/auth/login
        if (response.code == 401 && isProtectedRoute) {
            runBlocking(Dispatchers.IO) { sessionStore.clearSession() }
        }

        return response
    }

    private fun isProtectedEndpoint(encodedPath: String): Boolean {
        return encodedPath.contains("/api/admin/") || encodedPath.endsWith("/api/auth/logout")
    }
}
