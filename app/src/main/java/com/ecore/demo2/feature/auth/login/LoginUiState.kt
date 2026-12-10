package com.ecore.demo2.feature.auth.login

import com.ecore.demo2.core.ui.UiText

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: UiText? = null,
)
