package com.kazu.ggufchat.ui.settings.viewmodel

import com.kazu.ggufchat.domain.model.InferenceParams

data class SettingsUiState(
    val params: InferenceParams = InferenceParams()
)
