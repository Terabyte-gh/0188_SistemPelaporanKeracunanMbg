package com.example.sistempelaporankeracunanmbg.domain.model

import com.example.sistempelaporankeracunanmbg.util.IsoTimestampParser

enum class ReportStatus(val apiValue: String) {
    LAPORAN_BARU("Laporan Baru"),
    DIPROSES("Diproses"),
    SELESAI("Selesai");

    companion object {
        fun fromApiValue(raw: String): ReportStatus {
            val clean = raw.trim()
            return entries.firstOrNull { it.apiValue == clean }
                ?: throw IllegalArgumentException("Status laporan tidak dikenal: $raw")
        }
    }
}

/**
 * Strictly 4 mandatory fields for public report submission (FR-REPORT-02..06).
 */
data class CreateReportInput(
    val nomorTelepon: String,
    val namaSekolah: String,
    val kota: String,
    val waktuKejadianIso: String,
) {
    companion object {
        fun fromEpochMillis(
            nomorTelepon: String,
            namaSekolah: String,
            kota: String,
            waktuKejadianEpochMillis: Long,
        ): CreateReportInput = CreateReportInput(
            nomorTelepon = nomorTelepon,
            namaSekolah = namaSekolah,
            kota = kota,
            waktuKejadianIso = IsoTimestampParser.formatUtcIso(waktuKejadianEpochMillis),
        )
    }
}

/**
 * Confirmation receipt returned after public POST /api/reports succeeds (omits nomor_telepon per SRS 5.3.10).
 */
data class PublicReportReceipt(
    val idLaporan: Long,
    val namaSekolah: String,
    val kota: String,
    val waktuKejadianIso: String,
    val waktuKejadianEpochMillis: Long,
    val waktuDiterimaIso: String,
    val waktuDiterimaEpochMillis: Long,
    val status: ReportStatus,
)

/**
 * Full admin report record with all 7 mandatory fields (FR-MGMT-03) plus update audit columns.
 */
data class AdminReport(
    val idLaporan: Long,
    val nomorTelepon: String,
    val namaSekolah: String,
    val kota: String,
    val waktuKejadianIso: String,
    val waktuKejadianEpochMillis: Long,
    val waktuDiterimaIso: String,
    val waktuDiterimaEpochMillis: Long,
    val status: ReportStatus,
    val updatedByAdminId: Long?,
    val updatedAtIso: String?,
    val updatedAtEpochMillis: Long?,
)
