package com.kazu.ggufchat.domain.runner

import com.kazu.ggufchat.domain.model.InferenceChunk
import com.kazu.ggufchat.domain.model.InferenceParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * JNI の同期的な生成処理を IO スレッドで実行し、通知を [Flow] として配信する。
 */
class LlamaInferenceEngineImpl(
    private val nativeBridge: LlamaNativeBridge = LlamaNativeBridge()
) : LlamaInferenceEngine {

    private var currentModelPath: String? = null

    override suspend fun loadModel(modelPath: String): Result<Unit> = withContext(Dispatchers.IO) {
        val success = nativeBridge.nativeLoadModel(modelPath)
        if (success) {
            currentModelPath = modelPath
            Result.success(Unit)
        } else {
            Result.failure(RuntimeException("Failed to load model from path: $modelPath"))
        }
    }

    override suspend fun unloadModel(): Unit = withContext(Dispatchers.IO) {
        nativeBridge.nativeUnloadModel()
        currentModelPath = null
    }

    override fun getLoadedModelPath(): String? = currentModelPath

    override fun generateResponse(
        prompt: String,
        params: InferenceParams
    ): Flow<InferenceChunk> = channelFlow {
        val timer = GenerationTimer(System.nanoTime())
        nativeBridge.nativeGenerate(
            prompt = prompt,
            temperature = params.temperature,
            topP = params.topP,
            topK = params.topK,
            maxOutputTokens = params.maxOutputTokens,
            contextSizeTokens = params.contextSizeTokens,
            inferenceThreadCount = params.inferenceThreadCount
        ) { textChunk ->
            timer.recordToken(System.nanoTime())
            if (textChunk.isNotEmpty() && trySendBlocking(InferenceChunk(textChunk, timer.metrics())).isFailure) {
                nativeBridge.nativeStopGeneration()
            }
        }

        // nativeGenerate は同期実行。戻った時点でネイティブリソースは解放済み。
        val metrics = timer.metrics()?.copy(
            processPeakMemoryKiB = nativeBridge.peakResidentMemoryKiB().takeIf { it > 0 }
        )
        send(InferenceChunk("", metrics, isCompleted = true))
    }.flowOn(Dispatchers.IO)

    override fun stopGeneration() {
        nativeBridge.nativeStopGeneration()
    }
}
