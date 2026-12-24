package com.kazu.ggufchat.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 簡易 Markdown 表示対応 Composable Component
 */
@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier
) {
    // コードブロック等のマークダウンテキストの表示対応
    if (text.contains("```")) {
        val parts = text.split("```")
        androidx.compose.foundation.layout.Column(modifier = modifier) {
            parts.forEachIndexed { index, part ->
                if (index % 2 == 1) {
                    // コードブロック部分
                    val cleanCode = if (part.startsWith("kotlin\n") || part.startsWith("cpp\n")) {
                        part.substringAfter("\n")
                    } else part

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = cleanCode.trim(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    // 通常のテキスト部分
                    if (part.isNotBlank()) {
                        Text(
                            text = part,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    } else {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = modifier
        )
    }
}
