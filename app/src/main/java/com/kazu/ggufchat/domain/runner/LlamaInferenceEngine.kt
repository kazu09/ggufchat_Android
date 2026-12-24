package com.kazu.ggufchat.domain.runner

import com.kazu.ggufchat.domain.model.InferenceChunk
import com.kazu.ggufchat.domain.model.InferenceParams
import kotlinx.coroutines.flow.Flow

/**
 * オンデバイス LLM 推論エンジンの抽象インターフェース
 */
interface LlamaInferenceEngine {
    /**
     * GGUFモデルファイルをロード
     */
    suspend fun loadModel(modelPath: String, contextSize: Int = 2048): Result<Unit>

    /**
     * モデルをアンロード（メモリ解放）
     */
    suspend fun unloadModel()

    /**
     * 現在ロードされているモデルのパスを取得
     */
    fun getLoadedModelPath(): String?

    /**
     * テキスト生成（ストリーミング出力）
     */
    fun generateResponse(
        prompt: String,
        params: InferenceParams = InferenceParams()
    ): Flow<InferenceChunk>

    /**
     * 生成の途中キャンセル
     */
    fun stopGeneration()
}
