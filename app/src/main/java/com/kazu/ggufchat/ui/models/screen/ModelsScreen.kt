package com.kazu.ggufchat.ui.models.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.kazu.ggufchat.ui.models.viewmodel.ModelsUiEvent
import com.kazu.ggufchat.ui.models.viewmodel.ModelsViewModel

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
        onImportLocalFile = { /* GGUFファイル選択インポート処理 */ },
        modifier = modifier
    )
}
