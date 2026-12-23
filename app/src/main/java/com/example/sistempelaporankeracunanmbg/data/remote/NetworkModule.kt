package com.example.sistempelaporankeracunanmbg.data.remote

import com.example.sistempelaporankeracunanmbg.BuildConfig
import com.example.sistempelaporankeracunanmbg.data.local.session.AdminSessionStore
import com.example.sistempelaporankeracunanmbg.data.remote.api.AdminApiService
import com.example.sistempelaporankeracunanmbg.data.remote.api.PublicReportApiService
import com.example.sistempelaporankeracunanmbg.data.remote.interceptor.AuthInterceptor
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val DEFAULT_TIMEOUT_SECONDS: Long = 5L

    fun createGson(): Gson = GsonBuilder().create()

    /**
     * Validates BASE_URL protocol and enforces HTTPS in non-debug/release builds (SRS 5.3.3).
     */
    fun validateAndNormalizeBaseUrl(
        rawUrl: String,
        allowCleartextHttp: Boolean = BuildConfig.DEBUG,
    ): String {
        val trimmed = rawUrl.trim()
        require(trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            "BASE_URL tidak valid. Gunakan skema http:// (debug) atau https:// (produksi)."
        }
        if (!allowCleartextHttp && !trimmed.startsWith("https://")) {
            throw IllegalArgumentException(
                "Konfigurasi produksi wajib menggunakan koneksi aman HTTPS (SRS 5.3.3).",
            )
        }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    fun createOkHttpClient(
        sessionStore: AdminSessionStore,
        enableLogging: Boolean = BuildConfig.DEBUG,
        timeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .callTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionStore))

        if (enableLogging) {
            // Level.BASIC avoids logging passwords, tokens, and reporter phone numbers (SRS 5.3.9-5.3.10)
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
            }
            builder.addInterceptor(logger)
        }

        return builder.build()
    }

    fun createRetrofit(
        okHttpClient: OkHttpClient,
        baseUrl: String = BuildConfig.BASE_URL,
        gson: Gson = createGson(),
        allowCleartextHttp: Boolean = BuildConfig.DEBUG,
    ): Retrofit {
        val normalizedUrl = validateAndNormalizeBaseUrl(
            rawUrl = baseUrl,
            allowCleartextHttp = allowCleartextHttp,
        )
        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    fun createPublicReportApi(retrofit: Retrofit): PublicReportApiService =
        retrofit.create(PublicReportApiService::class.java)

    fun createAdminApi(retrofit: Retrofit): AdminApiService =
        retrofit.create(AdminApiService::class.java)
}
