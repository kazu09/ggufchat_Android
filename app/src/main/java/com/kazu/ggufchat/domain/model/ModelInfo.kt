package com.kazu.ggufchat.domain.model

enum class ModelVendor(val displayName: String) {
    GOOGLE("Google"),
    LIQUID_AI("Liquid AI"),
    META("Meta"),
    NII("国立情報学研究所"),
    HUGGING_FACE("Hugging Face"),
    IBM("IBM"),
    MISTRAL_AI("Mistral AI"),
    MICROSOFT("Microsoft"),
    NVIDIA("NVIDIA")
}

enum class PromptFormat {
    CHAT_ML,
    LLAMA_3,
    GEMMA,
    INST
}

/**
 * モデル情報カタログモデル
 */
data class ModelInfo(
    val id: String,
    val vendor: ModelVendor,
    val name: String,
    val sizeDisplay: String,
    val sizeBytes: Long,
    val hfRepo: String,
    val fileName: String,
    val promptFormat: PromptFormat,
    val isDownloaded: Boolean = false,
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
                hfRepo = "bartowski/google_gemma-3-270m-it-GGUF",
                fileName = "google_gemma-3-270m-it-Q4_K_M.gguf",
                promptFormat = PromptFormat.GEMMA
            ),
            ModelInfo(
                id = "lfm2-350m",
                vendor = ModelVendor.LIQUID_AI,
                name = "LFM2 350M",
                sizeDisplay = "229 MB",
                sizeBytes = 229_000_000L,
                hfRepo = "LiquidAI/LFM2-350M-GGUF",
                fileName = "LFM2-350M-Q4_K_M.gguf",
                promptFormat = PromptFormat.CHAT_ML
            ),
            ModelInfo(
                id = "gemma-3-1b",
                vendor = ModelVendor.GOOGLE,
                name = "Gemma 3 1B",
                sizeDisplay = "806 MB",
                sizeBytes = 806_000_000L,
                hfRepo = "bartowski/google_gemma-3-1b-it-GGUF",
                fileName = "google_gemma-3-1b-it-Q4_K_M.gguf",
                promptFormat = PromptFormat.GEMMA
            ),
            ModelInfo(
                id = "llama-3.2-1b",
                vendor = ModelVendor.META,
                name = "Llama 3.2 1B",
                sizeDisplay = "808 MB",
                sizeBytes = 808_000_000L,
                hfRepo = "bartowski/Llama-3.2-1B-Instruct-GGUF",
                fileName = "Llama-3.2-1B-Instruct-Q4_K_M.gguf",
                promptFormat = PromptFormat.LLAMA_3
            ),
            ModelInfo(
                id = "lfm2.5-1.2b-jp",
                vendor = ModelVendor.LIQUID_AI,
                name = "LFM2.5 1.2B JP",
                sizeDisplay = "731 MB",
                sizeBytes = 731_000_000L,
                hfRepo = "LiquidAI/LFM2.5-1.2B-JP-202606-GGUF",
                fileName = "LFM2.5-1.2B-JP-202606-Q4_K_M.gguf",
                promptFormat = PromptFormat.CHAT_ML
            ),
            ModelInfo(
                id = "llm-jp-3.1-1.8b",
                vendor = ModelVendor.NII,
                name = "LLM-jp 3.1 1.8B",
                sizeDisplay = "1.16 GB",
                sizeBytes = 1_160_000_000L,
                hfRepo = "mmnga/llm-jp-3.1-1.8b-instruct4-gguf",
                fileName = "llm-jp-3.1-1.8b-instruct4-Q4_K_M.gguf",
                promptFormat = PromptFormat.INST
            ),
            ModelInfo(
                id = "smollm3-3b",
                vendor = ModelVendor.HUGGING_FACE,
                name = "SmolLM3 3B",
                sizeDisplay = "1.92 GB",
                sizeBytes = 1_920_000_000L,
                hfRepo = "bartowski/HuggingFaceTB_SmolLM3-3B-GGUF",
                fileName = "HuggingFaceTB_SmolLM3-3B-Q4_K_M.gguf",
                promptFormat = PromptFormat.CHAT_ML
            ),
            ModelInfo(
                id = "granite-4.0-micro",
                vendor = ModelVendor.IBM,
                name = "Granite 4.0 Micro",
                sizeDisplay = "2.10 GB",
                sizeBytes = 2_100_000_000L,
                hfRepo = "bartowski/ibm-granite_granite-4.0-micro-GGUF",
                fileName = "ibm-granite_granite-4.0-micro-Q4_K_M.gguf",
                promptFormat = PromptFormat.CHAT_ML
            ),
            ModelInfo(
                id = "ministral-3-3b",
                vendor = ModelVendor.MISTRAL_AI,
                name = "Ministral 3 3B",
                sizeDisplay = "2.15 GB",
                sizeBytes = 2_150_000_000L,
                hfRepo = "bartowski/mistralai_Ministral-3-3B-Instruct-2512-GGUF",
                fileName = "mistralai_Ministral-3-3B-Instruct-2512-Q4_K_M.gguf",
                promptFormat = PromptFormat.INST
            ),
            ModelInfo(
                id = "phi-4-mini",
                vendor = ModelVendor.MICROSOFT,
                name = "Phi-4 Mini",
                sizeDisplay = "2.49 GB",
                sizeBytes = 2_490_000_000L,
                hfRepo = "bartowski/microsoft_Phi-4-mini-instruct-GGUF",
                fileName = "microsoft_Phi-4-mini-instruct-Q4_K_M.gguf",
                promptFormat = PromptFormat.CHAT_ML
            ),
            ModelInfo(
                id = "nemotron-3-nano-4b",
                vendor = ModelVendor.NVIDIA,
                name = "Nemotron 3 Nano 4B",
                sizeDisplay = "2.84 GB",
                sizeBytes = 2_840_000_000L,
                hfRepo = "nvidia/NVIDIA-Nemotron-3-Nano-4B-GGUF",
                fileName = "NVIDIA-Nemotron-3-Nano-4B-Q4_K_M.gguf",
                promptFormat = PromptFormat.CHAT_ML
            ),
            ModelInfo(
                id = "gemma-4-e2b",
                vendor = ModelVendor.GOOGLE,
                name = "Gemma 4 E2B",
                sizeDisplay = "3.46 GB",
                sizeBytes = 3_460_000_000L,
                hfRepo = "bartowski/google_gemma-4-E2B-it-GGUF",
                fileName = "google_gemma-4-E2B-it-Q4_K_M.gguf",
                promptFormat = PromptFormat.GEMMA
            )
        )
    }
}
