package com.kazu.ggufchat.domain.runner

import com.kazu.ggufchat.domain.model.InferenceChunk
import com.kazu.ggufchat.domain.model.InferenceParams
import kotlinx.coroutines.flow.Flow

/**
 * オンデバイス LLM 推論エンジンの抽象インターフェース
 */
interface LlamaInferenceEngine {
    /**
     * [modelPath] の GGUF ファイルを読み込む。
     */
    suspend fun loadModel(modelPath: String): Result<Unit>

    /**
     * モデルをアンロード（メモリ解放）
     */
    suspend fun unloadModel()

    /**
     * このインスタンスが記録したモデルのパスを返す。JNI を直接呼び出した変更は反映されない。
     */
    fun getLoadedModelPath(): String?

    /**
     * 返された [Flow] を収集すると、[prompt] を今回のユーザー発言として生成を開始する。
     * 応答は追加分だけが順に届く。
     */
    fun generateResponse(
        prompt: String,
        params: InferenceParams = InferenceParams()
    ): Flow<InferenceChunk>

    /**
     * 生成の停止を要求する。停止処理の完了は待たない。
     */
    fun stopGeneration()
}
