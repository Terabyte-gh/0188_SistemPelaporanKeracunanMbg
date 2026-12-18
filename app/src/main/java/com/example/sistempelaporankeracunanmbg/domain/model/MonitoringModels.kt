package com.example.sistempelaporankeracunanmbg.domain.model

data class CityMonitoringItem(
    val kota: String,
    val jumlahLaporan: Int,
    val jumlahLaporanBaru: Int,
    val jumlahDiproses: Int,
)

data class RegionalMonitoringSummary(
    val disclaimer: String,
    val items: List<CityMonitoringItem>,
)
