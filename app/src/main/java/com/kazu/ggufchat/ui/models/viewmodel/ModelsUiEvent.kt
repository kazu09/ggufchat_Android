package com.kazu.ggufchat.ui.models.viewmodel

sealed interface ModelsUiEvent {
    data class SelectModel(val modelId: String) : ModelsUiEvent
    data class DownloadModel(val modelId: String) : ModelsUiEvent
    data class DeleteModel(val modelId: String) : ModelsUiEvent
    data class LoadModel(val modelId: String) : ModelsUiEvent
    object UnloadModel : ModelsUiEvent
}
