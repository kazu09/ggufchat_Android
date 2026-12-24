package com.kazu.ggufchat.ui.chat.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.kazu.ggufchat.ui.chat.viewmodel.ChatUiEvent
import com.kazu.ggufchat.ui.chat.viewmodel.ChatViewModel

/**
 * Stateful Screen (ViewModel & State 接続)
 */
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    ChatContent(
        uiState = uiState,
        onSendMessage = { text -> viewModel.onEvent(ChatUiEvent.SendMessage(text)) },
        onStopGeneration = { viewModel.onEvent(ChatUiEvent.StopGeneration) },
        modifier = modifier
    )
}
