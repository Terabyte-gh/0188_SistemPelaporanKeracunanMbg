package com.example.sistempelaporankeracunanmbg.ui.public_area

import com.example.sistempelaporankeracunanmbg.domain.model.PublicReportReceipt

/**
 * UI state strictly constrained to the 4 mandatory inputs of FR-REPORT-02..06 plus UX states.
 * [submittedReceipt] is non-null ONLY after backend confirms persistence (FR-REPORT-14..15, SRS 5.1.7).
 */
data class PublicReportUiState(
    val nomorTelepon: String = "",
    val namaSekolah: String = "",
    val kota: String = "",
    val waktuKejadianEpochMillis: Long? = null,
    val nomorTeleponError: String? = null,
    val namaSekolahError: String? = null,
    val kotaError: String? = null,
    val waktuKejadianError: String? = null,
    val validationSummary: List<String> = emptyList(),
    val shakeTrigger: Int = 0,
    val isSubmitting: Boolean = false,
    val submitErrorMessage: String? = null,
    val submittedReceipt: PublicReportReceipt? = null,
)
