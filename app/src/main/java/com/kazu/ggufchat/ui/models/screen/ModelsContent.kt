package com.kazu.ggufchat.ui.models.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kazu.ggufchat.ui.models.components.ModelCardItem
import com.kazu.ggufchat.ui.models.components.StorageInfoCard
import com.kazu.ggufchat.ui.models.viewmodel.ModelsUiState
import com.kazu.ggufchat.ui.theme.GgufchatTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelsContent(
    uiState: ModelsUiState,
    onSelectAndLoadModel: (String) -> Unit,
    onUnloadModel: () -> Unit,
    onImportLocalFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("モデル選択 & リソース") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
        ) {
            StorageInfoCard(
                availableStorageGb = uiState.availableStorageGb,
                totalStorageGb = uiState.totalStorageGb,
                availableRamGb = uiState.availableRamGb,
                totalRamGb = uiState.totalRamGb
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GGUFモデル一覧",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Button(onClick = onImportLocalFile) {
                    Text("GGUFインポート")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(uiState.models, key = { it.id }) { model ->
                    ModelCardItem(
                        model = model,
                        isSelected = model.id == uiState.selectedModelId,
                        isLoaded = model.id == uiState.loadedModelId,
                        onSelectAndLoad = { onSelectAndLoadModel(model.id) },
                        onUnload = onUnloadModel
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ModelsContentPreview() {
    GgufchatTheme {
        ModelsContent(
            uiState = ModelsUiState(),
            onSelectAndLoadModel = {},
            onUnloadModel = {},
            onImportLocalFile = {}
        )
    }
}
