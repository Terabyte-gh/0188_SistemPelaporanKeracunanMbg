package com.example.sistempelaporankeracunanmbg.ui.navigation

sealed class AppRoute(val route: String) {
    data object PublicHome : AppRoute("public/home")
    data object PublicReportForm : AppRoute("public/report/create")
    data object AdminLogin : AppRoute("admin/login")
    data object AdminReports : AppRoute("admin/reports")
    data object AdminMonitoring : AppRoute("admin/monitoring")
}
