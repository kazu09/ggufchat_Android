package com.kazu.ggufchat.domain.runner

/** 生成トークンごとに 1 回呼ばれる。文字が未完成の場合、[onToken] の引数は空になる。 */
fun interface NativeTokenListener {
    fun onToken(textChunk: String)
}

/**
 * llama.cpp の JNI 窓口。モデルは全インスタンスで共有し、推論ごとにコンテキストを作成する。
 */
class LlamaNativeBridge {
    companion object {
        init {
            System.loadLibrary("ggufchat_native")
        }
    }

    /**
     * llama.cpp バックエンドの初期化 (Android nativeLibraryDir を渡す)
     */
    external fun nativeInitializeBackend(nativeLibraryDir: String)

    external fun getNativeSystemInfo(): String

    external fun nativeLoadModel(modelPath: String): Boolean

    external fun nativeUnloadModel()

    external fun nativeStopGeneration()

    /** プロセス起動後の最大常駐メモリ量。取得できない場合は 0。 */
    external fun peakResidentMemoryKiB(): Long

    /**
     * [prompt] にモデルのチャットテンプレートを適用し、生成中のテキストを [tokenListener] に通知する。
     * 呼び出し元のスレッドで生成を実行するため、UI スレッドからは呼び出さない。
     */
    external fun nativeGenerate(
        prompt: String,
        temperature: Float,
        topP: Float,
        topK: Int,
        maxOutputTokens: Int,
        contextSizeTokens: Int,
        inferenceThreadCount: Int,
        tokenListener: NativeTokenListener
    )
}
