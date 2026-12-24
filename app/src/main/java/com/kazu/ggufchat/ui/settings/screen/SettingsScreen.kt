package com.kazu.ggufchat.ui.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsUiEvent
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    SettingsContent(
        uiState = uiState,
        onUpdateTemperature = { v -> viewModel.onEvent(SettingsUiEvent.UpdateTemperature(v)) },
        onUpdateTopP = { v -> viewModel.onEvent(SettingsUiEvent.UpdateTopP(v)) },
        onUpdateTopK = { v -> viewModel.onEvent(SettingsUiEvent.UpdateTopK(v)) },
        onUpdateContextSize = { v -> viewModel.onEvent(SettingsUiEvent.UpdateContextSize(v)) },
        onUpdateMaxTokens = { v -> viewModel.onEvent(SettingsUiEvent.UpdateMaxTokens(v)) },
        onUpdateThreadCount = { v -> viewModel.onEvent(SettingsUiEvent.UpdateThreadCount(v)) },
        onResetToDefaults = { viewModel.onEvent(SettingsUiEvent.ResetToDefaults) },
        modifier = modifier
    )
}
