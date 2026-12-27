package com.kazu.ggufchat.domain.model

enum class ModelVendor(val displayName: String) {
    GOOGLE("Google"),
    IBM("IBM"),
    LIQUID_AI("Liquid AI"),
    RAKUTEN("楽天"),
    NII("国立情報学研究所"),
    META("Meta"),
    MISTRAL_AI("Mistral AI"),
    MICROSOFT("Microsoft"),
    NVIDIA("NVIDIA")
}

/**
 * モデル一覧の 1 項目。
 *
 * @property fileName 端末や assets からモデルを探すときに使う GGUF ファイル名。
 * @property isDownloaded ダウンロードの模擬処理で更新する表示用フラグ。
 * @property isInAssets 同名のファイルがアプリの assets 直下にあるかどうか。
 */
data class ModelInfo(
    val id: String,
    val vendor: ModelVendor,
    val name: String,
    val sizeDisplay: String,
    val sizeBytes: Long,
    val hfRepo: String,
    val fileName: String,
    val isDownloaded: Boolean = false,
    val isInAssets: Boolean = false,
    val localPath: String? = null
) {
    companion object {
        val DEFAULT_CATALOG = listOf(
            ModelInfo(
                id = "gemma-3-270m",
                vendor = ModelVendor.GOOGLE,
                name = "Gemma 3 270M",
                sizeDisplay = "253 MB",
                sizeBytes = 253_000_000L,
                hfRepo = "google/gemma-3-270m-it-GGUF",
                fileName = "google_gemma-3-270m-it-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "granite-4.0-350m",
                vendor = ModelVendor.IBM,
                name = "Granite 4.0 350M",
                sizeDisplay = "237 MB",
                sizeBytes = 237_000_000L,
                hfRepo = "ibm-granite/granite-4.0-350m-GGUF",
                fileName = "granite-4.0-350m-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "lfm2.5-350m",
                vendor = ModelVendor.LIQUID_AI,
                name = "LFM2.5 350M",
                sizeDisplay = "229 MB",
                sizeBytes = 229_000_000L,
                hfRepo = "LiquidAI/LFM2.5-350M-GGUF",
                fileName = "LFM2.5-350M-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "lfm2-700m",
                vendor = ModelVendor.LIQUID_AI,
                name = "LFM2 700M",
                sizeDisplay = "469 MB",
                sizeBytes = 469_000_000L,
                hfRepo = "LiquidAI/LFM2-700M-GGUF",
                fileName = "LFM2-700M-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "gemma-3-1b",
                vendor = ModelVendor.GOOGLE,
                name = "Gemma 3 1B",
                sizeDisplay = "806 MB",
                sizeBytes = 806_000_000L,
                hfRepo = "google/gemma-3-1b-it-GGUF",
                fileName = "google_gemma-3-1b-it-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "granite-4.0-1b",
                vendor = ModelVendor.IBM,
                name = "Granite 4.0 1B",
                sizeDisplay = "1.02 GB",
                sizeBytes = 1_020_000_000L,
                hfRepo = "ibm-granite/granite-4.0-1b-GGUF",
                fileName = "granite-4.0-1b-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "granite-4.0-h-1b",
                vendor = ModelVendor.IBM,
                name = "Granite 4.0 H-1B",
                sizeDisplay = "901 MB",
                sizeBytes = 901_000_000L,
                hfRepo = "ibm-granite/granite-4.0-h-1b-GGUF",
                fileName = "granite-4.0-h-1b-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "lfm2.5-1.2b-jp",
                vendor = ModelVendor.LIQUID_AI,
                name = "LFM2.5 1.2B JP",
                sizeDisplay = "731 MB",
                sizeBytes = 731_000_000L,
                hfRepo = "LiquidAI/LFM2.5-1.2B-JP-202606-GGUF",
                fileName = "LFM2.5-1.2B-JP-202606-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "rakuten-ai-2.0-mini",
                vendor = ModelVendor.RAKUTEN,
                name = "RakutenAI 2.0 Mini",
                sizeDisplay = "936 MB",
                sizeBytes = 936_000_000L,
                hfRepo = "Rakuten/RakutenAI-2.0-mini-instruct-GGUF",
                fileName = "RakutenAI-2.0-mini-instruct-Q4_K_M.gguf"
            ),
            ModelInfo(
                id = "llm-jp-3.1-1.8b",
                vendor = ModelVendor.NII,
                name = "LLM-jp 3.1 1.8B",
                sizeDisplay = "1.16 GB",
                sizeBytes = 1_160_000_000L,
                hfRepo = "mmnga/llm-jp-3.1-1.8b-instruct4-gguf",
                fileName = "llm-jp-3.1-1.8b-instruct4-Q4_K_M.gguf"
            )
        )
    }
}
