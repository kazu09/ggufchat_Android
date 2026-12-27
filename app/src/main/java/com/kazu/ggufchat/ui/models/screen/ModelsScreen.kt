package com.kazu.ggufchat.ui.models.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.kazu.ggufchat.ui.models.viewmodel.ModelsUiEvent
import com.kazu.ggufchat.ui.models.viewmodel.ModelsUiState
import com.kazu.ggufchat.ui.models.viewmodel.ModelsViewModel
import com.kazu.ggufchat.ui.theme.GgufchatTheme

@Composable
fun ModelsScreen(
    viewModel: ModelsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    ModelsContent(
        uiState = uiState,
        onSelectAndLoadModel = { id ->
            viewModel.onEvent(ModelsUiEvent.SelectModel(id))
            viewModel.onEvent(ModelsUiEvent.LoadModel(id))
        },
        onUnloadModel = { viewModel.onEvent(ModelsUiEvent.UnloadModel) },
        modifier = modifier
    )
}
