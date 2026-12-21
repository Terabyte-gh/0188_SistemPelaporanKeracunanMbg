package com.example.sistempelaporankeracunanmbg.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sistempelaporankeracunanmbg.di.AppContainer
import com.example.sistempelaporankeracunanmbg.ui.admin_area.login.AdminLoginScreen
import com.example.sistempelaporankeracunanmbg.ui.admin_area.login.AdminLoginViewModel
import com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring.AdminMonitoringScreen
import com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring.AdminMonitoringViewModel
import com.example.sistempelaporankeracunanmbg.ui.admin_area.reports.AdminReportsScreen
import com.example.sistempelaporankeracunanmbg.ui.admin_area.reports.AdminReportsViewModel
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
    var adminLoginNotice by remember { mutableStateOf<String?>(null) }

    val navigateAfterLogout: () -> Unit = {
        adminLoginNotice = null
        // FR-AUTH-07: Clear entire backstack back to PublicHome so Back button cannot re-enter admin screens.
        navController.navigate(AppRoute.PublicHome.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateOnSessionExpired: (String?) -> Unit = { reason ->
        adminLoginNotice = reason ?: "Sesi admin telah berakhir. Silakan login kembali."
        // Pop all protected admin routes off backstack back to PublicHome, then open AdminLogin.
        navController.navigate(AppRoute.AdminLogin.route) {
            popUpTo(AppRoute.PublicHome.route) { inclusive = false }
            launchSingleTop = true
        }
    }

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
                    adminLoginNotice = null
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

        composable(route = AppRoute.AdminLogin.route) {
            val loginViewModel: AdminLoginViewModel = viewModel(
                factory = AdminLoginViewModel.factory(
                    adminRepository = appContainer.adminRepository,
                    initialNoticeMessage = adminLoginNotice,
                ),
            )
            AdminLoginScreen(
                viewModel = loginViewModel,
                onNavigateBack = {
                    adminLoginNotice = null
                    navController.popBackStack()
                },
                onLoginSuccess = {
                    adminLoginNotice = null
                    navController.navigate(AppRoute.AdminReports.route) {
                        popUpTo(AppRoute.AdminLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(route = AppRoute.AdminReports.route) {
            val reportsViewModel: AdminReportsViewModel = viewModel(
                factory = AdminReportsViewModel.factory(appContainer.adminRepository),
            )
            AdminReportsScreen(
                viewModel = reportsViewModel,
                onSelectMonitoringTab = {
                    navController.navigate(AppRoute.AdminMonitoring.route) {
                        popUpTo(AppRoute.AdminReports.route) { saveState = false }
                        launchSingleTop = true
                    }
                },
                onLogoutComplete = navigateAfterLogout,
                onSessionExpired = navigateOnSessionExpired,
            )
        }

        composable(route = AppRoute.AdminMonitoring.route) {
            val monitoringViewModel: AdminMonitoringViewModel = viewModel(
                factory = AdminMonitoringViewModel.factory(appContainer.adminRepository),
            )
            AdminMonitoringScreen(
                viewModel = monitoringViewModel,
                onSelectReportsTab = {
                    val popped = navController.popBackStack(
                        route = AppRoute.AdminReports.route,
                        inclusive = false,
                    )
                    if (!popped) {
                        navController.navigate(AppRoute.AdminReports.route) {
                            launchSingleTop = true
                        }
                    }
                },
                onLogoutComplete = navigateAfterLogout,
                onSessionExpired = navigateOnSessionExpired,
            )
        }
    }
}
