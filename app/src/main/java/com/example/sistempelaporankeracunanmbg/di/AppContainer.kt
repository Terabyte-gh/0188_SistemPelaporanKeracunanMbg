package com.example.sistempelaporankeracunanmbg.di

import android.content.Context
import com.example.sistempelaporankeracunanmbg.BuildConfig
import com.example.sistempelaporankeracunanmbg.data.local.session.AdminSessionStore
import com.example.sistempelaporankeracunanmbg.data.local.session.DataStoreAdminSessionStore
import com.example.sistempelaporankeracunanmbg.data.mapper.ApiErrorMapper
import com.example.sistempelaporankeracunanmbg.data.remote.NetworkModule
import com.example.sistempelaporankeracunanmbg.data.repository.AdminRepositoryImpl
import com.example.sistempelaporankeracunanmbg.data.repository.PublicReportRepositoryImpl
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import com.example.sistempelaporankeracunanmbg.domain.repository.PublicReportRepository

/**
 * Lightweight manual dependency container. All network/session clients are initialized lazily
 * so cold start to PublicHomeScreen remains fast (< 3s, SRS 5.1.1).
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val sessionStore: AdminSessionStore by lazy {
        DataStoreAdminSessionStore.create(appContext)
    }

    private val gson by lazy { NetworkModule.createGson() }

    private val errorMapper by lazy { ApiErrorMapper(gson) }

    private val okHttpClient by lazy {
        NetworkModule.createOkHttpClient(
            sessionStore = sessionStore,
            enableLogging = BuildConfig.DEBUG,
        )
    }

    private val retrofit by lazy {
        NetworkModule.createRetrofit(
            okHttpClient = okHttpClient,
            baseUrl = BuildConfig.BASE_URL,
            gson = gson,
        )
    }

    private val publicReportApi by lazy {
        NetworkModule.createPublicReportApi(retrofit)
    }

    private val adminApi by lazy {
        NetworkModule.createAdminApi(retrofit)
    }

    val publicReportRepository: PublicReportRepository by lazy {
        PublicReportRepositoryImpl(
            publicApi = publicReportApi,
            errorMapper = errorMapper,
        )
    }

    val adminRepository: AdminRepository by lazy {
        AdminRepositoryImpl(
            adminApi = adminApi,
            sessionStore = sessionStore,
            errorMapper = errorMapper,
        )
    }
}
