package com.kazu.ggufchat.ui.settings.screen

import com.kazu.ggufchat.domain.model.InferenceMetrics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsUiEvent
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    lastMetrics: InferenceMetrics? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    SettingsContent(
        uiState = uiState,
        lastMetrics = lastMetrics,
        onUpdateTemperature = { v -> viewModel.onEvent(SettingsUiEvent.UpdateTemperature(v)) },
        onUpdateTopP = { v -> viewModel.onEvent(SettingsUiEvent.UpdateTopP(v)) },
        onUpdateTopK = { v -> viewModel.onEvent(SettingsUiEvent.UpdateTopK(v)) },
        onUpdateContextSize = { v -> viewModel.onEvent(SettingsUiEvent.UpdateContextSize(v)) },
        onUpdateMaxOutputTokens = { v -> viewModel.onEvent(SettingsUiEvent.UpdateMaxOutputTokens(v)) },
        onUpdateThreadCount = { v -> viewModel.onEvent(SettingsUiEvent.UpdateThreadCount(v)) },
        onResetToDefaults = { viewModel.onEvent(SettingsUiEvent.ResetToDefaults) },
        modifier = modifier
    )
}
