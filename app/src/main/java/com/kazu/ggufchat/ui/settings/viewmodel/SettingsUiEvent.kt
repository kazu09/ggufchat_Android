package com.kazu.ggufchat.ui.settings.viewmodel

sealed interface SettingsUiEvent {
    data class UpdateTemperature(val value: Float) : SettingsUiEvent
    data class UpdateTopP(val value: Float) : SettingsUiEvent
    data class UpdateTopK(val value: Int) : SettingsUiEvent
    data class UpdateContextSize(val value: Int) : SettingsUiEvent
    data class UpdateMaxTokens(val value: Int) : SettingsUiEvent
    data class UpdateThreadCount(val value: Int) : SettingsUiEvent
    object ResetToDefaults : SettingsUiEvent
}
