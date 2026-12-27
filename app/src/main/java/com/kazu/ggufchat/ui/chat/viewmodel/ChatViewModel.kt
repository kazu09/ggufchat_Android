package com.kazu.ggufchat.ui.chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazu.ggufchat.R
import com.kazu.ggufchat.domain.model.ChatMessage
import com.kazu.ggufchat.domain.model.InferenceParams
import com.kazu.ggufchat.domain.model.Sender
import com.kazu.ggufchat.domain.runner.LlamaInferenceEngine
import com.kazu.ggufchat.domain.runner.LlamaInferenceEngineImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/** 画面に表示する会話を保持する。過去の発言は推論に使用しない。 */
class ChatViewModel(
    private val inferenceEngine: LlamaInferenceEngine = LlamaInferenceEngineImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(
                messages = listOf(
                    ChatMessage(
                        sender = Sender.AI,
                        textResId = R.string.chat_init_ai_message
                    )
                )
            )
        }
    }

    private var currentInferenceParams = InferenceParams()

    fun updateLoadedModelName(modelName: String) {
        _uiState.update { it.copy(selectedModelName = modelName) }
    }

    fun updateInferenceParams(params: InferenceParams) {
        currentInferenceParams = params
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

        println("=== ユーザー送信メッセージ: '$text' ===")

        val userMessage = ChatMessage(sender = Sender.USER, text = text)
        val assistantPlaceholder = ChatMessage(sender = Sender.AI, text = "", isStreaming = true)

        _uiState.update {
            it.copy(
                messages = it.messages + userMessage + assistantPlaceholder,
                isGenerating = true
            )
        }

        viewModelScope.launch {
            var accumulatedText = ""
            val assistantMessageId = assistantPlaceholder.id

            // モデル固有のテンプレートは JNI 側で適用するため、今回の発言だけをそのまま渡す。
            inferenceEngine.generateResponse(
                prompt = text,
                params = currentInferenceParams
            ).catch { error ->
                if (error !is IllegalStateException) throw error
                _uiState.update { state ->
                    state.copy(
                        isGenerating = false,
                        messages = state.messages.map { message ->
                            if (message.id != assistantMessageId) message
                            else message.copy(
                                text = listOfNotNull(accumulatedText.takeIf { it.isNotEmpty() }, error.message)
                                    .joinToString("\n"),
                                isStreaming = false
                            )
                        }
                    )
                }
            }.collect { chunk ->
                accumulatedText += chunk.textChunk

                _uiState.update { currentState ->
                    val updatedMessages = currentState.messages.map { message ->
                        if (message.id == assistantMessageId) {
                            message.copy(
                                text = accumulatedText,
                                ttftMs = chunk.metrics?.timeToFirstTokenMs,
                                tokensPerSecond = chunk.metrics?.tokensPerSecond,
                                isStreaming = !chunk.isCompleted
                            )
                        } else message
                    }
                    currentState.copy(
                        messages = updatedMessages,
                        isGenerating = !chunk.isCompleted,
                        lastMetrics = if (chunk.isCompleted) chunk.metrics else currentState.lastMetrics
                    )
                }

                if (chunk.isCompleted) {
                    println("=== AI生成完了 本文 ===")
                    println(accumulatedText)
                    println("=======================")
                }
            }
        }
    }

    private fun stopGeneration() {
        println("=== ユーザーによる生成停止リクエスト ===")
        inferenceEngine.stopGeneration()
    }

    private fun clearHistory() {
        _uiState.update { it.copy(messages = emptyList(), isGenerating = false) }
    }
}
