package com.example.sistempelaporankeracunanmbg.ui.admin_area.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sistempelaporankeracunanmbg.domain.model.AppResult
import com.example.sistempelaporankeracunanmbg.domain.repository.AdminRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminLoginViewModel(
    private val adminRepository: AdminRepository,
    initialNoticeMessage: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminLoginUiState(authErrorMessage = initialNoticeMessage?.takeIf { it.isNotBlank() }),
    )
    val uiState: StateFlow<AdminLoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<AdminLoginEvent>(Channel.BUFFERED)
    val events: Flow<AdminLoginEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val existingSession = adminRepository.sessionFlow.first()
            if (existingSession != null) {
                _events.send(AdminLoginEvent.NavigateToAdminArea)
            }
        }
    }

    fun onUsernameChanged(value: String) {
        if (value.length > 50) return
        _uiState.update { state ->
            state.copy(
                username = value,
                usernameError = null,
                authErrorMessage = null,
            )
        }
    }

    fun onPasswordChanged(value: String) {
        if (value.length > 128) return
        _uiState.update { state ->
            state.copy(
                password = value,
                passwordError = null,
                authErrorMessage = null,
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { state ->
            state.copy(isPasswordVisible = !state.isPasswordVisible)
        }
    }

    fun submitLogin() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val trimmedUsername = current.username.trim()
        val usernameErr = if (trimmedUsername.isEmpty()) "Username admin wajib diisi." else null
        val passwordErr = if (current.password.isEmpty()) "Kata sandi admin wajib diisi." else null

        if (usernameErr != null || passwordErr != null) {
            _uiState.update { state ->
                state.copy(
                    usernameError = usernameErr,
                    passwordError = passwordErr,
                    authErrorMessage = null,
                    shakeTrigger = state.shakeTrigger + 1,
                )
            }
            return
        }

        _uiState.update { state ->
            state.copy(
                isSubmitting = true,
                usernameError = null,
                passwordError = null,
                authErrorMessage = null,
            )
        }

        viewModelScope.launch {
            when (val result = adminRepository.login(trimmedUsername, current.password)) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            password = "",
                            authErrorMessage = null,
                        )
                    }
                    _events.send(AdminLoginEvent.NavigateToAdminArea)
                }

                is AppResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            authErrorMessage = result.error.userMessage,
                            shakeTrigger = state.shakeTrigger + 1,
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun factory(
            adminRepository: AdminRepository,
            initialNoticeMessage: String? = null,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AdminLoginViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return AdminLoginViewModel(
                    adminRepository = adminRepository,
                    initialNoticeMessage = initialNoticeMessage,
                ) as T
            }
        }
    }
}
