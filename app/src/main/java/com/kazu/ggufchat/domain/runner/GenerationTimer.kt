package com.kazu.ggufchat.domain.runner

import com.kazu.ggufchat.domain.model.InferenceMetrics

/** 単調時計で計測し、生成速度から入力処理の時間を除く。 */
internal class GenerationTimer(private val startedNs: Long) {
    private var firstNs = 0L
    private var lastNs = 0L
    private var count = 0

    fun recordToken(nowNs: Long) {
        if (count == 0) firstNs = nowNs
        lastNs = nowNs
        count++
    }

    fun metrics(): InferenceMetrics? {
        if (count == 0) return null
        val elapsedNs = lastNs - firstNs
        return InferenceMetrics(
            timeToFirstTokenMs = (firstNs - startedNs) / 1_000_000,
            tokensPerSecond = if (elapsedNs > 0) (count - 1) * 1_000_000_000f / elapsedNs else null,
            generatedTokenCount = count
        )
    }
}
