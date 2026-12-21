package com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring

import com.example.sistempelaporankeracunanmbg.data.mapper.DEFAULT_MONITORING_DISCLAIMER
import com.example.sistempelaporankeracunanmbg.domain.model.CityMonitoringItem

data class AdminMonitoringUiState(
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoggingOut: Boolean = false,
    val adminUsername: String = "",
    val disclaimer: String = DEFAULT_MONITORING_DISCLAIMER,
    val cityItems: List<CityMonitoringItem> = emptyList(),
    val errorMessage: String? = null,
) {
    val totalActiveReports: Int get() = cityItems.sumOf { it.jumlahLaporan }
    val totalCitiesWithActiveReports: Int get() = cityItems.size
    val maxCityCount: Int get() = cityItems.maxOfOrNull { it.jumlahLaporan } ?: 1
}

sealed interface AdminMonitoringEvent {
    data class SessionInvalidated(val reason: String?) : AdminMonitoringEvent
    data object LoggedOut : AdminMonitoringEvent
}
