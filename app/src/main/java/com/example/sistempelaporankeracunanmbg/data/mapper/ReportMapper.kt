package com.example.sistempelaporankeracunanmbg.data.mapper

import com.example.sistempelaporankeracunanmbg.data.remote.dto.AdminReportDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.CityMonitoringItemDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.CreateReportRequestDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.LoginDataDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.MonitoringResponseDto
import com.example.sistempelaporankeracunanmbg.data.remote.dto.PublicReportReceiptDto
import com.example.sistempelaporankeracunanmbg.domain.model.AdminReport
import com.example.sistempelaporankeracunanmbg.domain.model.AdminSession
import com.example.sistempelaporankeracunanmbg.domain.model.CityMonitoringItem
import com.example.sistempelaporankeracunanmbg.domain.model.CreateReportInput
import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt
import com.example.sistempelaporankeracunanmbg.domain.model.RegionalMonitoringSummary
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.util.IsoTimestampParser

const val DEFAULT_MONITORING_DISCLAIMER =
    "Angka yang ditampilkan merupakan jumlah laporan dugaan keracunan aktif (Laporan Baru dan Diproses), bukan jumlah korban atau kasus yang telah terkonfirmasi secara medis."

fun CreateReportInput.toRequestDto(): CreateReportRequestDto = CreateReportRequestDto(
    nomorTelepon = nomorTelepon.trim(),
    namaSekolah = namaSekolah.trim(),
    kota = kota.trim(),
    waktuKejadian = waktuKejadianIso.trim(),
)

fun PublicReportReceiptDto.toDomain(): PublicReportReceipt {
    val incidentMillis = IsoTimestampParser.parseToEpochMillis(waktuKejadian)
    val receivedMillis = IsoTimestampParser.parseToEpochMillis(waktuDiterima)
    return PublicReportReceipt(
        idLaporan = idLaporan,
        namaSekolah = namaSekolah,
        kota = kota,
        waktuKejadianIso = waktuKejadian,
        waktuKejadianEpochMillis = incidentMillis,
        waktuDiterimaIso = waktuDiterima,
        waktuDiterimaEpochMillis = receivedMillis,
        status = ReportStatus.fromApiValue(status),
    )
}

fun AdminReportDto.toDomain(): AdminReport {
    val incidentMillis = IsoTimestampParser.parseToEpochMillis(waktuKejadian)
    val receivedMillis = IsoTimestampParser.parseToEpochMillis(waktuDiterima)
    val updatedMillis = updatedAt
        ?.takeIf { it.isNotBlank() }
        ?.let { IsoTimestampParser.parseToEpochMillis(it) }

    return AdminReport(
        idLaporan = idLaporan,
        nomorTelepon = nomorTelepon,
        namaSekolah = namaSekolah,
        kota = kota,
        waktuKejadianIso = waktuKejadian,
        waktuKejadianEpochMillis = incidentMillis,
        waktuDiterimaIso = waktuDiterima,
        waktuDiterimaEpochMillis = receivedMillis,
        status = ReportStatus.fromApiValue(status),
        updatedByAdminId = updatedByAdminId,
        updatedAtIso = updatedAt?.takeIf { it.isNotBlank() },
        updatedAtEpochMillis = updatedMillis,
    )
}

fun LoginDataDto.toAdminSession(): AdminSession {
    require(token.isNotBlank()) { "Token autentikasi dari server tidak valid." }
    return AdminSession(
        token = token,
        adminId = admin.idAdmin,
        username = admin.username,
        expiresInSeconds = expiresIn,
    )
}

fun CityMonitoringItemDto.toDomain(): CityMonitoringItem = CityMonitoringItem(
    kota = kota,
    jumlahLaporan = jumlahLaporan,
    jumlahLaporanBaru = jumlahLaporanBaru,
    jumlahDiproses = jumlahDiproses,
)

fun MonitoringResponseDto.toDomain(): RegionalMonitoringSummary {
    val resolvedDisclaimer = meta?.disclaimer
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: DEFAULT_MONITORING_DISCLAIMER
    val mappedItems = data.orEmpty().map { it.toDomain() }
    return RegionalMonitoringSummary(
        disclaimer = resolvedDisclaimer,
        items = mappedItems,
    )
}
