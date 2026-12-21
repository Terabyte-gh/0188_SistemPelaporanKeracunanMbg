package com.example.sistempelaporankeracunanmbg.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sistempelaporankeracunanmbg.di.AppContainer
import com.example.sistempelaporankeracunanmbg.ui.components.MbgIcons
import com.example.sistempelaporankeracunanmbg.ui.motion.mbgEnterTransition
import com.example.sistempelaporankeracunanmbg.ui.motion.mbgExitTransition
import com.example.sistempelaporankeracunanmbg.ui.motion.mbgPopEnterTransition
import com.example.sistempelaporankeracunanmbg.ui.motion.mbgPopExitTransition
import com.example.sistempelaporankeracunanmbg.ui.motion.rememberReducedMotionEnabled
import com.example.sistempelaporankeracunanmbg.ui.public_area.PublicHomeScreen
import com.example.sistempelaporankeracunanmbg.ui.public_area.PublicReportScreen
import com.example.sistempelaporankeracunanmbg.ui.public_area.PublicReportViewModel

@Composable
fun MbgNavHost(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val reducedMotion = rememberReducedMotionEnabled()

    NavHost(
        navController = navController,
        startDestination = AppRoute.PublicHome.route,
        modifier = modifier.fillMaxSize(),
        enterTransition = { mbgEnterTransition(reducedMotion) },
        exitTransition = { mbgExitTransition(reducedMotion) },
        popEnterTransition = { mbgPopEnterTransition(reducedMotion) },
        popExitTransition = { mbgPopExitTransition(reducedMotion) },
    ) {
        composable(route = AppRoute.PublicHome.route) {
            PublicHomeScreen(
                onNavigateToCreateReport = {
                    navController.navigate(AppRoute.PublicReportForm.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToAdminLogin = {
                    navController.navigate(AppRoute.AdminLogin.route) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = AppRoute.PublicReportForm.route) {
            val reportViewModel: PublicReportViewModel = viewModel(
                factory = PublicReportViewModel.factory(appContainer.publicReportRepository),
            )
            PublicReportScreen(
                viewModel = reportViewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        // Tahap 3 gate: provides access to Login Admin route without exposing any admin features (FR-HOME-04).
        // Full AdminLoginScreen, AdminReportsScreen, and AdminMonitoringScreen are built in Tahap 4.
        composable(route = AppRoute.AdminLogin.route) {
            AdminLoginStageGateScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminLoginStageGateScreen(
    onNavigateBack: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Login Admin",
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = MbgIcons.Back,
                            contentDescription = "Kembali ke Beranda",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = MbgIcons.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp),
                    )
                    Text(
                        text = "Gerbang Autentikasi Admin",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Akses pengelolaan laporan dan monitoring hanya tersedia bagi admin terautentikasi. Halaman Login Admin penuh akan diaktifkan pada Tahap 4.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text(
                            text = "Kembali ke Beranda",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
