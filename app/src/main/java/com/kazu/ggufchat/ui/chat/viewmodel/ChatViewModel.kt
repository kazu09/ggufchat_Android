package com.kazu.ggufchat.ui.chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazu.ggufchat.domain.model.ChatMessage
import com.kazu.ggufchat.domain.model.Sender
import com.kazu.ggufchat.domain.runner.LlamaInferenceEngine
import com.kazu.ggufchat.domain.runner.MockInferenceEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val inferenceEngine: LlamaInferenceEngine = MockInferenceEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        // 初期ウェルカムメッセージ
        _uiState.update {
            it.copy(
                messages = listOf(
                    ChatMessage(
                        sender = Sender.AI,
                        text = "こんにちは！オンデバイス AI チャットへようこそ。\nGGUFモデルを使用したプライベートな会話が可能です。"
                    )
                )
            )
        }
    }

    fun onEvent(event: ChatUiEvent) {
        when (event) {
            is ChatUiEvent.SendMessage -> sendMessage(event.text)
            is ChatUiEvent.StopGeneration -> stopGeneration()
            is ChatUiEvent.ClearHistory -> clearHistory()
        }
    }

    private fun sendMessage(text: String) {
        if (text.isBlank() || _uiState.value.isGenerating) return

        val userMsg = ChatMessage(sender = Sender.USER, text = text)
        val aiMsgPlaceholder = ChatMessage(sender = Sender.AI, text = "", isStreaming = true)

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg + aiMsgPlaceholder,
                isGenerating = true
            )
        }

        viewModelScope.launch {
            var accumulatedText = ""
            val aiMsgId = aiMsgPlaceholder.id

            inferenceEngine.generateResponse(prompt = text).collect { chunk ->
                accumulatedText += chunk.tokenText

                _uiState.update { currentState ->
                    val updatedMessages = currentState.messages.map { msg ->
                        if (msg.id == aiMsgId) {
                            msg.copy(
                                text = accumulatedText,
                                ttftMs = chunk.timeToFirstTokenMs,
                                tokensPerSecond = chunk.tokensPerSecond,
                                isStreaming = !chunk.isCompleted
                            )
                        } else msg
                    }
                    currentState.copy(
                        messages = updatedMessages,
                        isGenerating = !chunk.isCompleted,
                        currentTtftMs = chunk.timeToFirstTokenMs,
                        currentTokensPerSec = chunk.tokensPerSecond
                    )
                }
            }
        }
    }

    private fun stopGeneration() {
        inferenceEngine.stopGeneration()
        _uiState.update { it.copy(isGenerating = false) }
    }

    private fun clearHistory() {
        _uiState.update { it.copy(messages = emptyList(), isGenerating = false) }
    }
}
