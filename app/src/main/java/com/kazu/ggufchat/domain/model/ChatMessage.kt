package com.kazu.ggufchat.domain.model

import java.util.UUID

enum class Sender {
    USER, AI, SYSTEM
}

/**
 * チャットメッセージデータモデル
 */
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: Sender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val ttftMs: Long? = null,
    val tokensPerSecond: Float? = null,
    val isStreaming: Boolean = false
)
