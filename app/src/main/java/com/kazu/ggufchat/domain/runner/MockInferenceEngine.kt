package com.kazu.ggufchat.domain.runner

import com.kazu.ggufchat.domain.model.InferenceChunk
import com.kazu.ggufchat.domain.model.InferenceParams
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * UI動作テスト・体験用の Mock 推論エンジン
 */
class MockInferenceEngine : LlamaInferenceEngine {

    private var currentLoadedModelPath: String? = null
    private val isCancelled = AtomicBoolean(false)

    override suspend fun loadModel(modelPath: String, contextSize: Int): Result<Unit> {
        delay(500) // ロード擬似待ち時間
        currentLoadedModelPath = modelPath
        return Result.success(Unit)
    }

    override suspend fun unloadModel() {
        delay(200)
        currentLoadedModelPath = null
    }

    override fun getLoadedModelPath(): String? = currentLoadedModelPath

    override fun generateResponse(
        prompt: String,
        params: InferenceParams
    ): Flow<InferenceChunk> = flow {
        isCancelled.set(false)
        val startTime = System.currentTimeMillis()
        var ttftMs = 0L

        val mockResponse = """
            こんにちは！こちらは ggufchat のオンデバイス推論 Mock エンジンです。
            
            ご質問「$prompt」についてお応えいたします。
            
            ```kotlin
            fun helloGgufChat() {
                println("llama.cpp によるオンデバイスAIチャットへようこそ！")
            }
            ```
            
            - **速度**: 約 18.5 tokens/sec
            - **プライバシー**: 完全に端末内でオフライン実行されています。
        """.trimIndent()

        // 初回トークン生成 (TTFT 擬似待ち)
        delay(180)
        ttftMs = System.currentTimeMillis() - startTime

        val tokens = mockResponse.split(Regex("(?<=\\s)|(?=\\s)|(?<=.)"))
        var accumulatedCount = 0

        for (token in tokens) {
            if (isCancelled.get()) {
                emit(
                    InferenceChunk(
                        tokenText = "\n[生成がキャンセルされました]",
                        isCompleted = true,
                        timeToFirstTokenMs = ttftMs,
                        tokensPerSecond = 18.5f,
                        totalTokens = accumulatedCount
                    )
                )
                return@flow
            }

            accumulatedCount++
            delay(25) // トークン出力感覚
            val elapsedTimeSec = (System.currentTimeMillis() - startTime) / 1000.0f
            val currentSpeed = if (elapsedTimeSec > 0) accumulatedCount / elapsedTimeSec else 18.5f

            emit(
                InferenceChunk(
                    tokenText = token,
                    isCompleted = false,
                    timeToFirstTokenMs = ttftMs,
                    tokensPerSecond = currentSpeed,
                    totalTokens = accumulatedCount
                )
            )
        }

        // 完了通知
        val finalTimeSec = (System.currentTimeMillis() - startTime) / 1000.0f
        emit(
            InferenceChunk(
                tokenText = "",
                isCompleted = true,
                timeToFirstTokenMs = ttftMs,
                tokensPerSecond = if (finalTimeSec > 0) accumulatedCount / finalTimeSec else 18.5f,
                totalTokens = accumulatedCount
            )
        )
    }

    override fun stopGeneration() {
        isCancelled.set(true)
    }
}
