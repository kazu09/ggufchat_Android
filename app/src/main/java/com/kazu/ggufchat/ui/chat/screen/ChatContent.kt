package com.kazu.ggufchat.ui.chat.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kazu.ggufchat.domain.model.ChatMessage
import com.kazu.ggufchat.domain.model.Sender
import com.kazu.ggufchat.ui.chat.components.ChatInputBar
import com.kazu.ggufchat.ui.chat.components.ChatMessageItem
import com.kazu.ggufchat.ui.chat.viewmodel.ChatUiState
import com.kazu.ggufchat.ui.theme.GgufchatTheme

/**
 * Stateless UI Content Component (IME Padding追従対応)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatContent(
    uiState: ChatUiState,
    onSendMessage: (String) -> Unit,
    onStopGeneration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // 新規メッセージまたは入力追従時に最下部へスクロール
    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ggufchat", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "使用中: ${uiState.selectedModelName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        bottomBar = {
            // キーボード（IME）表示時に入力バーをぴったりキーボードの上に持ち上げる
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                ChatInputBar(
                    isGenerating = uiState.isGenerating,
                    onSendMessage = onSendMessage,
                    onStopGeneration = onStopGeneration
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp)
        ) {
            items(uiState.messages, key = { it.id }) { message ->
                ChatMessageItem(message = message)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChatContentPreview() {
    GgufchatTheme {
        ChatContent(
            uiState = ChatUiState(
                messages = listOf(
                    ChatMessage(sender = Sender.USER, text = "こんにちは！"),
                    ChatMessage(sender = Sender.AI, text = "こんにちは！何かお手伝いしましょうか？")
                )
            ),
            onSendMessage = {},
            onStopGeneration = {}
        )
    }
}
