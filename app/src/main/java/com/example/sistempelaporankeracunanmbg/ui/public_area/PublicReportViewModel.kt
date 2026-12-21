package com.example.sistempelaporankeracunanmbg.ui.public_area

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.CreateReportInput
import com.example.sistempelaporankeracunanmbg.domain.repository.PublicReportRepository
import com.example.sistempelaporankeracunanmbg.domain.validation.ReportFormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PublicReportViewModel(
    private val repository: PublicReportRepository,
    private val clockMillis: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(PublicReportUiState())
    val uiState: StateFlow<PublicReportUiState> = _uiState.asStateFlow()

    fun onNomorTeleponChanged(value: String) {
        if (value.length > ReportFormValidator.MAX_PHONE_LENGTH + 4) return
        _uiState.update { state ->
            state.copy(
                nomorTelepon = value,
                nomorTeleponError = null,
                validationSummary = emptyList(),
                submitErrorMessage = null,
            )
        }
    }

    fun onNomorTeleponBlur() {
        _uiState.update { state ->
            if (state.nomorTelepon.isBlank()) return@update state
            state.copy(
                nomorTeleponError = ReportFormValidator.validateNomorTelepon(state.nomorTelepon),
            )
        }
    }

    fun onNamaSekolahChanged(value: String) {
        if (value.length > ReportFormValidator.MAX_SCHOOL_LENGTH + 10) return
        _uiState.update { state ->
            state.copy(
                namaSekolah = value,
                namaSekolahError = null,
                validationSummary = emptyList(),
                submitErrorMessage = null,
            )
        }
    }

    fun onNamaSekolahBlur() {
        _uiState.update { state ->
            if (state.namaSekolah.isBlank()) return@update state
            state.copy(
                namaSekolahError = ReportFormValidator.validateNamaSekolah(state.namaSekolah),
            )
        }
    }

    fun onKotaChanged(value: String) {
        if (value.length > ReportFormValidator.MAX_CITY_LENGTH + 10) return
        _uiState.update { state ->
            state.copy(
                kota = value,
                kotaError = null,
                validationSummary = emptyList(),
                submitErrorMessage = null,
            )
        }
    }

    fun onKotaBlur() {
        _uiState.update { state ->
            if (state.kota.isBlank()) return@update state
            state.copy(
                kotaError = ReportFormValidator.validateKota(state.kota),
            )
        }
    }

    fun onWaktuKejadianSelected(epochMillis: Long) {
        val error = ReportFormValidator.validateWaktuKejadian(
            epochMillis = epochMillis,
            nowEpochMillis = clockMillis(),
        )
        _uiState.update { state ->
            state.copy(
                waktuKejadianEpochMillis = epochMillis,
                waktuKejadianError = error,
                validationSummary = emptyList(),
                submitErrorMessage = null,
                shakeTrigger = if (error != null) state.shakeTrigger + 1 else state.shakeTrigger,
            )
        }
    }

    fun submitReport() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val validation = ReportFormValidator.validateAll(
            nomorTelepon = current.nomorTelepon,
            namaSekolah = current.namaSekolah,
            kota = current.kota,
            waktuKejadianEpochMillis = current.waktuKejadianEpochMillis,
            nowEpochMillis = clockMillis(),
        )

        if (!validation.isValid) {
            _uiState.update { state ->
                state.copy(
                    nomorTeleponError = validation.nomorTeleponError,
                    namaSekolahError = validation.namaSekolahError,
                    kotaError = validation.kotaError,
                    waktuKejadianError = validation.waktuKejadianError,
                    validationSummary = validation.summaryErrors,
                    submitErrorMessage = null,
                    submittedReceipt = null,
                    shakeTrigger = state.shakeTrigger + 1,
                )
            }
            return
        }

        val incidentEpochMillis = current.waktuKejadianEpochMillis ?: return

        _uiState.update { state ->
            state.copy(
                isSubmitting = true,
                nomorTeleponError = null,
                namaSekolahError = null,
                kotaError = null,
                waktuKejadianError = null,
                validationSummary = emptyList(),
                submitErrorMessage = null,
                submittedReceipt = null,
            )
        }

        val input = CreateReportInput.fromEpochMillis(
            nomorTelepon = current.nomorTelepon,
            namaSekolah = current.namaSekolah,
            kota = current.kota,
            waktuKejadianEpochMillis = incidentEpochMillis,
        )

        viewModelScope.launch {
            when (val result = repository.submitReport(input)) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            submitErrorMessage = null,
                            submittedReceipt = result.data,
                        )
                    }
                }

                is AppResult.Error -> {
                    val error = result.error
                    val fieldErrors = if (error is AppError.Validation) error.fieldErrors else emptyMap()
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            submittedReceipt = null,
                            nomorTeleponError = fieldErrors["nomor_telepon"] ?: state.nomorTeleponError,
                            namaSekolahError = fieldErrors["nama_sekolah"] ?: state.namaSekolahError,
                            kotaError = fieldErrors["kota"] ?: state.kotaError,
                            waktuKejadianError = fieldErrors["waktu_kejadian"] ?: state.waktuKejadianError,
                            submitErrorMessage = error.userMessage,
                            shakeTrigger = if (error is AppError.Validation) {
                                state.shakeTrigger + 1
                            } else {
                                state.shakeTrigger
                            },
                        )
                    }
                }
            }
        }
    }

    fun retrySubmit() {
        submitReport()
    }

    fun resetForNewReport() {
        _uiState.value = PublicReportUiState()
    }

    companion object {
        fun factory(repository: PublicReportRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(PublicReportViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return PublicReportViewModel(repository = repository) as T
                }
            }
    }
}
