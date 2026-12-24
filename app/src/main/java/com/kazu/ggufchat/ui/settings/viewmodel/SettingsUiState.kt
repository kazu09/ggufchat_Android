package com.kazu.ggufchat.ui.settings.viewmodel

import com.kazu.ggufchat.domain.model.InferenceParams

data class SettingsUiState(
    val params: InferenceParams = InferenceParams(),
    val lastTtftMs: Long? = 180L,
    val lastTokensPerSec: Float? = 18.5f,
    val peakMemoryMb: Float = 1450.0f
)
