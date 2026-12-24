package com.kazu.ggufchat.ui.settings.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kazu.ggufchat.ui.settings.components.ParameterSlider
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsUiState
import com.kazu.ggufchat.ui.theme.GgufchatTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    onUpdateTemperature: (Float) -> Unit,
    onUpdateTopP: (Float) -> Unit,
    onUpdateTopK: (Int) -> Unit,
    onUpdateContextSize: (Int) -> Unit,
    onUpdateMaxTokens: (Int) -> Unit,
    onUpdateThreadCount: (Int) -> Unit,
    onResetToDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("推論設定 & パフォーマンス") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // パフォーマンス指標カード
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("パフォーマンス情報", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        Text("初回生成時間 (TTFT):", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("${uiState.lastTtftMs ?: 0} ms", style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        Text("生成速度:", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(String.format(Locale.getDefault(), "%.1f tokens/sec", uiState.lastTokensPerSec ?: 0f), style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        Text("ピークメモリ消費:", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("${uiState.peakMemoryMb} MB", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("推論パラメーター設定", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(8.dp))

            ParameterSlider(
                title = "Temperature",
                description = "生成の多様性。数値が大きいほどランダムで創造的、小さいほど決定論的で正確な回答になります。",
                valueDisplay = String.format(Locale.getDefault(), "%.2f", uiState.params.temperature),
                value = uiState.params.temperature,
                valueRange = 0.0f..2.0f,
                onValueChange = onUpdateTemperature
            )

            ParameterSlider(
                title = "Top-P",
                description = "累積確率サンプリング。上位P%の確率に入る単語のみに絞り込みます（0.9前後を推奨）。",
                valueDisplay = String.format(Locale.getDefault(), "%.2f", uiState.params.topP),
                value = uiState.params.topP,
                valueRange = 0.0f..1.0f,
                onValueChange = onUpdateTopP
            )

            ParameterSlider(
                title = "Top-K",
                description = "上位K個の確率が高い候補単語から選択します（40前後を推奨）。",
                valueDisplay = "${uiState.params.topK}",
                value = uiState.params.topK.toFloat(),
                valueRange = 1.0f..100.0f,
                onValueChange = { onUpdateTopK(it.toInt()) }
            )

            ParameterSlider(
                title = "Context Size",
                description = "モデルが一度に記憶・参照できる最大会話トークン数（コンテキスト長）。",
                valueDisplay = "${uiState.params.contextSize}",
                value = uiState.params.contextSize.toFloat(),
                valueRange = 512.0f..8192.0f,
                steps = 7,
                onValueChange = { onUpdateContextSize(it.toInt()) }
            )

            ParameterSlider(
                title = "Max Tokens",
                description = "1回の応答メッセージで生成する最大トークン数。",
                valueDisplay = "${uiState.params.maxTokens}",
                value = uiState.params.maxTokens.toFloat(),
                valueRange = 64.0f..2048.0f,
                onValueChange = { onUpdateMaxTokens(it.toInt()) }
            )

            ParameterSlider(
                title = "Thread Count (CPU)",
                description = "推論計算に使用する CPU スレッド数（端末のコア数に合わせた4スレッド前後を推奨）。",
                valueDisplay = "${uiState.params.threadCount} threads",
                value = uiState.params.threadCount.toFloat(),
                valueRange = 1.0f..8.0f,
                steps = 6,
                onValueChange = { onUpdateThreadCount(it.toInt()) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onResetToDefaults,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("デフォルト設定に戻す")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsContentPreview() {
    GgufchatTheme {
        SettingsContent(
            uiState = SettingsUiState(),
            onUpdateTemperature = {},
            onUpdateTopP = {},
            onUpdateTopK = {},
            onUpdateContextSize = {},
            onUpdateMaxTokens = {},
            onUpdateThreadCount = {},
            onResetToDefaults = {}
        )
    }
}
