package com.example.sistempelaporankeracunanmbg

import android.app.Application
import com.example.sistempelaporankeracunanmbg.di.AppContainer

class MbgApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
