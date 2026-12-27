package com.kazu.ggufchat.ui.models.viewmodel

import com.kazu.ggufchat.domain.model.ModelInfo

data class ModelsUiState(
    val models: List<ModelInfo> = ModelInfo.DEFAULT_CATALOG,
    val selectedModelId: String = "gemma-3-270m",
    val loadedModelId: String? = null,
    val isLoadingModel: Boolean = false,
    val loadingModelId: String? = null,
    val availableStorageGb: Float = 42.5f,
    val totalStorageGb: Float = 128.0f,
    val availableRamGb: Float = 3.8f,
    val totalRamGb: Float = 8.0f,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadingModelId: String? = null
)
