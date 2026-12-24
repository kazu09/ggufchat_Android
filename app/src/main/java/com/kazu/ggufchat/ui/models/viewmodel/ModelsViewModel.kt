package com.kazu.ggufchat.ui.models.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kazu.ggufchat.domain.model.ModelInfo
import com.kazu.ggufchat.domain.runner.LlamaInferenceEngine
import com.kazu.ggufchat.domain.runner.MockInferenceEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ModelsViewModel(
    private val inferenceEngine: LlamaInferenceEngine = MockInferenceEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModelsUiState())
    val uiState: StateFlow<ModelsUiState> = _uiState.asStateFlow()

    fun onEvent(event: ModelsUiEvent) {
        when (event) {
            is ModelsUiEvent.SelectModel -> selectModel(event.modelId)
            is ModelsUiEvent.DownloadModel -> downloadModel(event.modelId)
            is ModelsUiEvent.DeleteModel -> deleteModel(event.modelId)
            is ModelsUiEvent.LoadModel -> loadModel(event.modelId)
            is ModelsUiEvent.UnloadModel -> unloadModel()
        }
    }

    private fun selectModel(modelId: String) {
        _uiState.update { it.copy(selectedModelId = modelId) }
    }

    private fun downloadModel(modelId: String) {
        _uiState.update {
            it.copy(
                isDownloading = true,
                downloadingModelId = modelId,
                downloadProgress = 0f
            )
        }
        // 疑似ダウンロード処理
        viewModelScope.launch {
            for (progress in 1..10) {
                kotlinx.coroutines.delay(200)
                _uiState.update { it.copy(downloadProgress = progress / 10f) }
            }
            _uiState.update { currentState ->
                val updated = currentState.models.map {
                    if (it.id == modelId) it.copy(isDownloaded = true) else it
                }
                currentState.copy(
                    models = updated,
                    isDownloading = false,
                    downloadingModelId = null
                )
            }
        }
    }

    private fun deleteModel(modelId: String) {
        _uiState.update { currentState ->
            val updated = currentState.models.map {
                if (it.id == modelId) it.copy(isDownloaded = false) else it
            }
            currentState.copy(models = updated)
        }
    }

    private fun loadModel(modelId: String) {
        viewModelScope.launch {
            val model = _uiState.value.models.find { it.id == modelId } ?: return@launch
            inferenceEngine.loadModel(model.fileName)
            _uiState.update { it.copy(loadedModelId = modelId) }
        }
    }

    private fun unloadModel() {
        viewModelScope.launch {
            inferenceEngine.unloadModel()
            _uiState.update { it.copy(loadedModelId = null) }
        }
    }
}
