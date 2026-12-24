package com.kazu.ggufchat.ui.chat.viewmodel

sealed interface ChatUiEvent {
    data class SendMessage(val text: String) : ChatUiEvent
    object StopGeneration : ChatUiEvent
    object ClearHistory : ChatUiEvent
}
