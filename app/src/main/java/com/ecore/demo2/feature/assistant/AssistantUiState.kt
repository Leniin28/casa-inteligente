package com.ecore.demo2.feature.assistant

import com.ecore.demo2.core.model.AssistantMessage
import com.ecore.demo2.core.ui.UiText

data class AssistantUiState(
    val messages: List<AssistantMessage> = emptyList(),
    val input: String = "",
    val isSending: Boolean = false,
    val error: UiText? = null,
) {
    val canSend: Boolean get() = input.isNotBlank() && !isSending
}
