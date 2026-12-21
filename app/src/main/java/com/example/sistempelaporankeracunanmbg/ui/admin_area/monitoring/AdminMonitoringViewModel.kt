package com.example.sistempelaporankeracunanmbg.ui.admin_area.monitoring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sistempelaporankeracunanmbg.domain.model.AppError
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminMonitoringViewModel(
    private val adminRepository: AdminRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminMonitoringUiState())
    val uiState: StateFlow<AdminMonitoringUiState> = _uiState.asStateFlow()

    private val _events = Channel<AdminMonitoringEvent>(Channel.BUFFERED)
    val events: Flow<AdminMonitoringEvent> = _events.receiveAsFlow()

    private var sessionEventSent = false

    init {
        viewModelScope.launch {
            adminRepository.sessionFlow.collect { session ->
                if (session != null) {
                    _uiState.update { it.copy(adminUsername = session.username) }
                } else if (!_uiState.value.isLoggingOut && !sessionEventSent) {
                    sessionEventSent = true
                    _events.send(
                        AdminMonitoringEvent.SessionInvalidated(
                            "Sesi admin telah berakhir atau tidak valid. Silakan login kembali.",
                        ),
                    )
                }
            }
        }
    }

    fun loadMonitoring(isManualRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isLoggingOut) return
        if (isManualRefresh && current.isRefreshing) return

        _uiState.update { state ->
            state.copy(
                isInitialLoading = state.cityItems.isEmpty() && !isManualRefresh,
                isRefreshing = isManualRefresh || state.cityItems.isNotEmpty(),
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            when (val result = adminRepository.getRegionalMonitoring()) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            disclaimer = result.data.disclaimer,
                            cityItems = result.data.items,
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
                        _events.send(AdminMonitoringEvent.SessionInvalidated(result.error.userMessage))
                    }
                }
            }
        }
    }

    fun logout() {
        if (_uiState.value.isLoggingOut) return
        sessionEventSent = true
        _uiState.update { it.copy(isLoggingOut = true, errorMessage = null) }

        viewModelScope.launch {
            adminRepository.logout()
            _events.send(AdminMonitoringEvent.LoggedOut)
        }
    }

    companion object {
        fun factory(adminRepository: AdminRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(AdminMonitoringViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return AdminMonitoringViewModel(adminRepository = adminRepository) as T
                }
            }
    }
}
