package com.example.sistempelaporankeracunanmbg.ui.admin_area.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.model.ReportStatus
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminReportsViewModel(
    private val adminRepository: AdminRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminReportsUiState())
    val uiState: StateFlow<AdminReportsUiState> = _uiState.asStateFlow()

    private val _events = Channel<AdminReportsEvent>(Channel.BUFFERED)
    val events: Flow<AdminReportsEvent> = _events.receiveAsFlow()

    private var sessionEventSent = false

    init {
        viewModelScope.launch {
            adminRepository.sessionFlow.collect { session ->
                if (session != null) {
                    _uiState.update { it.copy(adminUsername = session.username) }
                } else if (!_uiState.value.isLoggingOut && !sessionEventSent) {
                    sessionEventSent = true
                    _events.send(
                        AdminReportsEvent.SessionInvalidated(
                            "Sesi admin telah berakhir atau tidak valid. Silakan login kembali.",
                        ),
                    )
                }
            }
        }
    }

    fun loadReports(isManualRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isLoggingOut) return
        if (isManualRefresh && current.isRefreshing) return

        _uiState.update { state ->
            state.copy(
                isInitialLoading = state.reports.isEmpty() && !isManualRefresh,
                isRefreshing = isManualRefresh || state.reports.isNotEmpty(),
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            when (val result = adminRepository.getReports()) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            reports = result.data,
                            errorMessage = null,
                        )
                    }
                }

                is AppResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            errorMessage = result.error.userMessage,
                        )
                    }
                    if (result.error is AppError.SessionExpired && !sessionEventSent) {
                        sessionEventSent = true
                        _events.send(AdminReportsEvent.SessionInvalidated(result.error.userMessage))
                    }
                }
            }
        }
    }

    fun updateStatus(reportId: Long, targetStatus: ReportStatus) {
        val current = _uiState.value
        if (current.isLoggingOut || current.updatingReportId != null) return
        if (!ReportStatus.isAllowedAdminTarget(targetStatus)) return

        val currentStatus = current.reports.firstOrNull { it.idLaporan == reportId }?.status
        if (currentStatus != null && !currentStatus.canTransitionTo(targetStatus)) {
            if (currentStatus.isFinal) {
                _uiState.update {
                    it.copy(
                        errorMessage = ReportStatus.finalStatusLockedMessage,
                        statusSuccessMessage = null,
                    )
                }
            }
            return
        }

        _uiState.update { state ->
            state.copy(
                updatingReportId = reportId,
                errorMessage = null,
                statusSuccessMessage = null,
            )
        }

        viewModelScope.launch {
            when (val result = adminRepository.updateReportStatus(reportId, targetStatus)) {
                is AppResult.Success -> {
                    val updated = result.data
                    _uiState.update { state ->
                        state.copy(
                            updatingReportId = null,
                            reports = state.reports.map { item ->
                                if (item.idLaporan == updated.idLaporan) updated else item
                            },
                            errorMessage = null,
                            statusSuccessMessage =
                                "Laporan #${updated.idLaporan} berhasil diperbarui menjadi \"${updated.status.apiValue}\".",
                        )
                    }
                }

                is AppResult.Error -> {
                    // FR-MGMT-11: Do NOT mutate status on failure; surface clear error message.
                    _uiState.update { state ->
                        state.copy(
                            updatingReportId = null,
                            errorMessage = result.error.userMessage,
                            statusSuccessMessage = null,
                        )
                    }
                    if (result.error is AppError.SessionExpired && !sessionEventSent) {
                        sessionEventSent = true
                        _events.send(AdminReportsEvent.SessionInvalidated(result.error.userMessage))
                    }
                }
            }
        }
    }

    fun dismissSuccessMessage() {
        _uiState.update { it.copy(statusSuccessMessage = null) }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut) return
        sessionEventSent = true
        _uiState.update { it.copy(isLoggingOut = true, errorMessage = null) }

        viewModelScope.launch {
            adminRepository.logout()
            _events.send(AdminReportsEvent.LoggedOut)
        }
    }

    companion object {
        fun factory(adminRepository: AdminRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(AdminReportsViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return AdminReportsViewModel(adminRepository = adminRepository) as T
                }
            }
    }
}
