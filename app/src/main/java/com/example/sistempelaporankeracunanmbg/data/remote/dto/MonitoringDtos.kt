package com.example.sistempelaporankeracunanmbg.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MonitoringMetaDto(
    @SerializedName("disclaimer") val disclaimer: String? = null,
)

data class CityMonitoringItemDto(
    @SerializedName("kota") val kota: String,
    @SerializedName("jumlah_laporan") val jumlahLaporan: Int,
    @SerializedName("jumlah_laporan_baru") val jumlahLaporanBaru: Int,
    @SerializedName("jumlah_diproses") val jumlahDiproses: Int,
)

data class MonitoringResponseDto(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("meta") val meta: MonitoringMetaDto? = null,
    @SerializedName("data") val data: List<CityMonitoringItemDto>? = null,
)
