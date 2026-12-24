package com.kazu.ggufchat.ui.chat.viewmodel

import com.kazu.ggufchat.domain.model.ChatMessage

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val selectedModelName: String = "Gemma 3 270M (Mock)",
    val currentTtftMs: Long? = null,
    val currentTokensPerSec: Float? = null,
    val errorMessage: String? = null
)
