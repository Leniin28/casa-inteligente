package com.ecore.demo2.feature.auth.register

import com.ecore.demo2.core.ui.UiText

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: UiText? = null,
)
