package com.ecore.demo2.feature.auth.forgot

import com.ecore.demo2.core.ui.UiText

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val sent: Boolean = false,
    val error: UiText? = null,
)
