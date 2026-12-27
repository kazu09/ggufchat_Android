package com.kazu.ggufchat.domain.model

/** 終了トークンを除く生成結果。速度は最初のトークンから最後までの平均。 */
data class InferenceMetrics(
    val timeToFirstTokenMs: Long,
    val tokensPerSecond: Float?,
    val generatedTokenCount: Int,
    val processPeakMemoryKiB: Long? = null
)

/** 表示用の差分。完了時には空文字列と最終計測値を通知する。 */
data class InferenceChunk(
    val textChunk: String,
    val metrics: InferenceMetrics?,
    val isCompleted: Boolean = false
)
