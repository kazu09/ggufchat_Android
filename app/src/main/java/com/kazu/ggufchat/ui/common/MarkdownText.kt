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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazu.ggufchat.ui.theme.custom

/**
 * 太字 (`**テキスト**`) を解析して AnnotatedString を生成する関数
 */
private fun parseMarkdownText(text: String): AnnotatedString {
    return buildAnnotatedString {
        val parts = text.split("**")
        parts.forEachIndexed { index, part ->
            if (index % 2 == 1) {
                // アスタリスクで囲まれた奇数番目の要素を太字に指定
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(part)
                }
            } else {
                append(part)
            }
        }
    }
}

/**
 * 簡易 Markdown 表示対応 Composable Component
 */
@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val customColors = MaterialTheme.colorScheme.custom

    // コードブロック等のマークダウンテキストの表示対応
    if (text.contains("```")) {
        val parts = text.split("```")
        androidx.compose.foundation.layout.Column(modifier = modifier) {
            parts.forEachIndexed { index, part ->
                if (index % 2 == 1) {
                    // コードブロック部分（カスタム定義のエディタ色で視認性・メリハリを向上）
                    val cleanCode = if (part.startsWith("kotlin\n") || part.startsWith("cpp\n")) {
                        part.substringAfter("\n")
                    } else part

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(
                                customColors.codeEditorContainer,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = cleanCode.trim(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = customColors.codeEditorContent
                        )
                    }
                } else {
                    // 通常のテキスト部分 (太字パース適用)
                    if (part.isNotBlank()) {
                        Text(
                            text = parseMarkdownText(part),
                            style = MaterialTheme.typography.bodyMedium,
                            color = color
                        )
                    }
                }
            }
        }
    } else {
        // 通常のテキスト部分 (太字パース適用)
        Text(
            text = parseMarkdownText(text),
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            modifier = modifier
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun MarkdownTextPreview() {
    com.kazu.ggufchat.ui.theme.GgufchatTheme {
        androidx.compose.foundation.layout.Column(modifier = Modifier.padding(16.dp)) {
            MarkdownText(text = "これは **Gemma 3 270M** のような **太字装飾** のテストです。")
            MarkdownText(text = "以下はコードブロックの例です：\n```kotlin\nfun hello() {\n    println(\"Hello, GGUF Chat!\")\n}\n```")
        }
    }
}
