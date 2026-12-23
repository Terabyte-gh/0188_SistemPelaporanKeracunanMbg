package com.example.sistempelaporankeracunanmbg

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.example.sistempelaporankeracunanmbg.ui.navigation.MbgNavHost
import com.example.sistempelaporankeracunanmbg.ui.theme.SistemPelaporanKeracunanMBGTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ensureDebugLocalNetworkPermission()
        val appContainer = (application as MbgApplication).container
        setContent {
            SistemPelaporanKeracunanMBGTheme {
                MbgNavHost(appContainer = appContainer)
            }
        }
    }

    private fun ensureDebugLocalNetworkPermission() {
        if (BuildConfig.DEBUG && Build.VERSION.SDK_INT >= ANDROID_17_API_LEVEL) {
            if (ContextCompat.checkSelfPermission(this, LOCAL_NETWORK_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(LOCAL_NETWORK_PERMISSION), LOCAL_NETWORK_PERMISSION_REQUEST_CODE)
            }
        }
    }

    companion object {
        private const val ANDROID_17_API_LEVEL = 37
        private const val LOCAL_NETWORK_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"
        private const val LOCAL_NETWORK_PERMISSION_REQUEST_CODE = 1001
    }
}
