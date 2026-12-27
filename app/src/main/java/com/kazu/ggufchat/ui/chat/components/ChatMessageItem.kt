package com.kazu.ggufchat.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazu.ggufchat.domain.model.ChatMessage
import com.kazu.ggufchat.domain.model.Sender
import com.kazu.ggufchat.ui.common.MarkdownText

import androidx.compose.foundation.text.selection.SelectionContainer
import com.kazu.ggufchat.ui.theme.custom

import androidx.compose.foundation.border

import androidx.compose.ui.res.stringResource

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val isUser = message.sender == Sender.USER
    val customColors = MaterialTheme.colorScheme.custom
    val displayText = message.textResId?.let { stringResource(id = it) } ?: message.text

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) androidx.compose.foundation.layout.Arrangement.End else androidx.compose.foundation.layout.Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .then(
                    if (!isUser) {
                        Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
                        )
                    } else Modifier
                )
                .background(
                    color = if (isUser) customColors.userBubbleContainer else customColors.aiBubbleContainer,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .padding(12.dp)
        ) {
            Column {
                SelectionContainer {
                    MarkdownText(
                        text = displayText,
                        color = if (isUser) customColors.userBubbleContent else customColors.aiBubbleContent
                    )
                }

                // パフォーマンス指標表示 (AI生成かつ完了時)
                if (!isUser && (message.ttftMs != null || message.tokensPerSecond != null)) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        message.ttftMs?.let { ttft ->
                            Text(
                                text = "TTFT: ${ttft}ms",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                        if (message.ttftMs != null && message.tokensPerSecond != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        message.tokensPerSecond?.let { speed ->
                            Text(
                                text = String.format("%.1f tokens/sec", speed),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ChatMessageItemPreview() {
    com.kazu.ggufchat.ui.theme.GgufchatTheme {
        androidx.compose.foundation.layout.Column(modifier = Modifier.padding(8.dp)) {
            ChatMessageItem(
                message = ChatMessage(
                    sender = Sender.USER,
                    text = "こんにちは！おすすめのAIモデルを教えてください。"
                )
            )
            ChatMessageItem(
                message = ChatMessage(
                    sender = Sender.AI,
                    text = "こんにちは！**Gemma 3 270M** や **LFM2.5 1.2B JP** がオンデバイス動作におすすめです。",
                    ttftMs = 758L,
                    tokensPerSecond = 23.5f
                )
            )
        }
    }
}
