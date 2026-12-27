package com.kazu.ggufchat.ui.chat.viewmodel

import com.kazu.ggufchat.domain.model.ChatMessage
import com.kazu.ggufchat.domain.model.InferenceMetrics

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val selectedModelName: String = "未ロード",
    val lastMetrics: InferenceMetrics? = null,
    val errorMessage: String? = null
)
