package com.example.sistempelaporankeracunanmbg.domain.validation

data class ReportFormValidationResult(
    val nomorTeleponError: String? = null,
    val namaSekolahError: String? = null,
    val kotaError: String? = null,
    val waktuKejadianError: String? = null,
) {
    val summaryErrors: List<String> = listOfNotNull(
        nomorTeleponError,
        namaSekolahError,
        kotaError,
        waktuKejadianError,
    )

    val isValid: Boolean
        get() = summaryErrors.isEmpty()
}

/**
 * Pure client-side validator synced 1-to-1 with backend reportValidator.js (FR-REPORT-07..09).
 */
object ReportFormValidator {
    val PHONE_REGEX = Regex("^(?:\\+62|62|0)[0-9]{8,13}$")
    const val MAX_PHONE_LENGTH = 20
    const val MAX_SCHOOL_LENGTH = 150
    const val MAX_CITY_LENGTH = 100

    fun validateNomorTelepon(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Nomor telepon pelapor wajib diisi."
            trimmed.length > MAX_PHONE_LENGTH || !PHONE_REGEX.matches(trimmed) ->
                "Format nomor telepon tidak valid. Gunakan format Indonesia (contoh: 081234567890 atau +6281234567890)."
            else -> null
        }
    }

    fun validateNamaSekolah(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Nama sekolah wajib diisi."
            trimmed.length > MAX_SCHOOL_LENGTH -> "Nama sekolah maksimal $MAX_SCHOOL_LENGTH karakter."
            else -> null
        }
    }

    fun validateKota(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "Kota wajib diisi."
            trimmed.length > MAX_CITY_LENGTH -> "Nama kota maksimal $MAX_CITY_LENGTH karakter."
            else -> null
        }
    }

    fun validateWaktuKejadian(
        epochMillis: Long?,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): String? {
        return when {
            epochMillis == null -> "Tanggal dan waktu kejadian wajib dipilih."
            epochMillis > nowEpochMillis -> "Waktu kejadian tidak boleh berada di masa depan."
            else -> null
        }
    }

    fun validateAll(
        nomorTelepon: String,
        namaSekolah: String,
        kota: String,
        waktuKejadianEpochMillis: Long?,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): ReportFormValidationResult = ReportFormValidationResult(
        nomorTeleponError = validateNomorTelepon(nomorTelepon),
        namaSekolahError = validateNamaSekolah(namaSekolah),
        kotaError = validateKota(kota),
        waktuKejadianError = validateWaktuKejadian(waktuKejadianEpochMillis, nowEpochMillis),
    )
}
