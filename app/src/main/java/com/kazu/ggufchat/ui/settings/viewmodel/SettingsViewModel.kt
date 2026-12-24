package com.kazu.ggufchat.ui.settings.viewmodel

import androidx.lifecycle.ViewModel
import com.kazu.ggufchat.domain.model.InferenceParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.UpdateTemperature -> _uiState.update { it.copy(params = it.params.copy(temperature = event.value)) }
            is SettingsUiEvent.UpdateTopP -> _uiState.update { it.copy(params = it.params.copy(topP = event.value)) }
            is SettingsUiEvent.UpdateTopK -> _uiState.update { it.copy(params = it.params.copy(topK = event.value)) }
            is SettingsUiEvent.UpdateContextSize -> _uiState.update { it.copy(params = it.params.copy(contextSize = event.value)) }
            is SettingsUiEvent.UpdateMaxTokens -> _uiState.update { it.copy(params = it.params.copy(maxTokens = event.value)) }
            is SettingsUiEvent.UpdateThreadCount -> _uiState.update { it.copy(params = it.params.copy(threadCount = event.value)) }
            is SettingsUiEvent.ResetToDefaults -> _uiState.update { it.copy(params = InferenceParams()) }
        }
    }
}
