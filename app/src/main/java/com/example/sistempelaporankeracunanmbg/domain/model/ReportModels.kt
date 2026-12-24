package com.example.sistempelaporankeracunanmbg.domain.model

import com.example.sistempelaporankeracunanmbg.util.IsoTimestampParser

/**
 * Report lifecycle mirrored from the backend `src/constants/reportStatus.js`.
 * The server is the authoritative guard; this model only drives UX so the admin
 * is never offered a transition the API would reject.
 */
enum class ReportStatus(val apiValue: String, val isFinal: Boolean) {
    LAPORAN_BARU("Laporan Baru", isFinal = false),
    DIPROSES("Diproses", isFinal = false),
    SELESAI("Selesai", isFinal = true);

    /** Admin may set [target] only from a non-final status, never back to [LAPORAN_BARU], and never to itself. */
    fun canTransitionTo(target: ReportStatus): Boolean =
        !isFinal && isAllowedAdminTarget(target) && target != this

    companion object {
        val adminTargetStatuses: Set<ReportStatus> = setOf(DIPROSES, SELESAI)

        fun isAllowedAdminTarget(target: ReportStatus): Boolean = target in adminTargetStatuses

        val invalidTargetStatusMessage: String
            get() = "Status hanya dapat diubah menjadi '${DIPROSES.apiValue}' atau '${SELESAI.apiValue}'."

        val finalStatusLockedMessage: String
            get() = "Laporan berstatus ${SELESAI.apiValue} sudah final dan tidak dapat diubah lagi."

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
