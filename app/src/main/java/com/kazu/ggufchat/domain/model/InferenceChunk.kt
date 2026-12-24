package com.kazu.ggufchat.domain.model

/**
 * 推論のストリーミング結果表現
 */
data class InferenceChunk(
    val tokenText: String,               // 生成されたテキスト（トークン）
    val isCompleted: Boolean = false,    // 生成完了フラグ
    val timeToFirstTokenMs: Long = 0L,  // 初回トークン生成時間 (TTFT)
    val tokensPerSecond: Float = 0f,     // 生成速度 (tokens/sec)
    val totalTokens: Int = 0             // 累計生成トークン数
)
