package com.kazu.ggufchat.domain.model

import java.util.UUID

enum class Sender {
    USER, AI, SYSTEM
}

/**
 * チャット画面に表示する 1 件の発言。
 *
 * @property textResId 初回案内などの文字列リソース。指定時は [text] より優先する。
 * @property isStreaming 応答のテキストを受信中かどうか。
 */
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: Sender,
    val text: String = "",
    val textResId: Int? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val ttftMs: Long? = null,
    val tokensPerSecond: Float? = null,
    val isStreaming: Boolean = false
)
