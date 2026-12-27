package com.kazu.ggufchat.ui.chat.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.kazu.ggufchat.R
import com.kazu.ggufchat.ui.theme.custom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatContent(
    uiState: ChatUiState,
    onSendMessage: (String) -> Unit,
    onStopGeneration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }
    val customColors = MaterialTheme.colorScheme.custom
    val unloadedModelLabel = stringResource(id = R.string.chat_model_unloaded)

    // 新規メッセージ追加時、またはリアルタイムトークン生成時に最下部へ安定スクロール（点滅・チラつきを防止）
    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text) {
        if (uiState.messages.isNotEmpty()) {
            val lastIndex = uiState.messages.size - 1
            listState.scrollToItem(lastIndex)
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(id = R.string.chat_app_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(
                                        color = if (uiState.selectedModelName != unloadedModelLabel) {
                                            customColors.userBubbleContainer.copy(alpha = 0.1f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                        },
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                androidx.compose.foundation.layout.Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            color = if (uiState.selectedModelName != unloadedModelLabel) customColors.success else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiState.selectedModelName,
                                    fontSize = 11.sp,
                                    color = if (uiState.selectedModelName != unloadedModelLabel) customColors.userBubbleContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            }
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
                    isModelLoaded = uiState.selectedModelName != "未ロード",
                    onSendMessage = onSendMessage,
                    onStopGeneration = onStopGeneration
                )
            }
        },
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            focusManager.clearFocus()
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    focusManager.clearFocus()
                }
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
