package com.kazu.ggufchat.domain.model

/**
 * 推論ハイパーパラメータ
 */
data class InferenceParams(
    val temperature: Float = 0.7f,
    val topP: Float = 0.9f,
    val topK: Int = 40,
    val maxTokens: Int = 512,
    val contextSize: Int = 2048,
    val threadCount: Int = 4
)
