package com.example.sistempelaporankeracunanmbg.ui.admin_area.login

data class AdminLoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val authErrorMessage: String? = null,
    val isSubmitting: Boolean = false,
    val shakeTrigger: Int = 0,
)

sealed interface AdminLoginEvent {
    data object NavigateToAdminArea : AdminLoginEvent
}
