package com.ecore.demo2.feature.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.R
import com.ecore.demo2.core.model.AssistantMessage
import com.ecore.demo2.core.model.MessageRole
import com.ecore.demo2.core.ui.asString
import com.ecore.demo2.core.ui.components.ScreenScaffold
import com.ecore.demo2.core.ui.preview.PreviewData
import com.ecore.demo2.core.ui.theme.SmartHomeTheme
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface

@Composable
fun AssistantRoute(
    onBack: () -> Unit,
    viewModel: AssistantViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AssistantScreen(
        state = state,
        onInputChange = viewModel::onInputChange,
        onSend = viewModel::send,
        onClear = viewModel::clearConversation,
        onBack = onBack,
    )
}

// ---- Diseño (Persona 4) ----

@Composable
fun AssistantScreen(
    state: AssistantUiState,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) listState.animateScrollToItem(state.messages.lastIndex)
    }

    ScreenScaffold(
        title = stringResource(R.string.assistant_title),
        onBack = onBack,
        actions = { TextButton(onClick = onClear) { Text(stringResource(R.string.clear_chat)) } },
    )  { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.messages, key = { it.id }) { message -> MessageItem(message) }
            }

            if (state.isSending) Text(stringResource(R.string.assistant_typing), Modifier.padding(horizontal = 16.dp))
            state.error?.let {
                Text(it.asString(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.input,
                    onValueChange = onInputChange,
                    placeholder = { Text(stringResource(R.string.ask_question)) },
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = onSend, enabled = state.canSend) { Text(stringResource(R.string.send)) }
            }
        }
    }
}

@Composable
private fun MessageItem(message: AssistantMessage) {
    val isFromUser = message.role == MessageRole.USER
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(16.dp),
            color = if (isFromUser) colors.primaryContainer else colors.surfaceVariant,
            contentColor = if (isFromUser) colors.onPrimaryContainer else colors.onSurfaceVariant,
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (isFromUser) stringResource(R.string.chat_you) else stringResource(R.string.chat_assistant),
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(text = if (message.id == "welcome") stringResource(R.string.assistant_welcome) else message.text)
            }
        }
    }
}

@Preview(showBackground = true)

@Composable
private fun AssistantScreenPreview() {
    SmartHomeTheme { AssistantScreen(AssistantUiState(PreviewData.messages, input = "¿Y el agua?"), {}, {}, {}, onBack = {},) }
}
