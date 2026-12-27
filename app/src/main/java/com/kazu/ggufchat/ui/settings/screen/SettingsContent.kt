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
import com.kazu.ggufchat.domain.model.InferenceMetrics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kazu.ggufchat.ui.settings.components.ParameterSlider
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsUiState
import com.kazu.ggufchat.ui.theme.GgufchatTheme
import java.util.Locale

import androidx.compose.ui.res.stringResource
import com.kazu.ggufchat.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    onUpdateTemperature: (Float) -> Unit,
    onUpdateTopP: (Float) -> Unit,
    onUpdateTopK: (Int) -> Unit,
    onUpdateContextSize: (Int) -> Unit,
    onUpdateMaxOutputTokens: (Int) -> Unit,
    onUpdateThreadCount: (Int) -> Unit,
    onResetToDefaults: () -> Unit,
    lastMetrics: InferenceMetrics? = null,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(id = R.string.settings_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            }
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
                    Text("直近の応答の計測結果", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (lastMetrics == null) {
                        Text("未計測（応答の生成後に表示されます）", style = MaterialTheme.typography.bodySmall)
                    } else {
                        MetricRow("最初のトークンまで", "${lastMetrics.timeToFirstTokenMs} ms")
                        MetricRow("生成トークン数", lastMetrics.generatedTokenCount.toString())
                        MetricRow("生成速度", lastMetrics.tokensPerSecond?.let {
                            String.format(Locale.getDefault(), "%.1f tokens/sec", it)
                        } ?: "—")
                        MetricRow("アプリ起動後のピークメモリ", lastMetrics.processPeakMemoryKiB?.let {
                            String.format(Locale.getDefault(), "%.1f MiB", it / 1024.0)
                        } ?: "—")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("推論パラメーター設定", style = MaterialTheme.typography.titleMedium)
            Text("変更は自動で保存され、次の送信から反映されます。", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(8.dp))

            ParameterSlider(
                title = stringResource(id = R.string.settings_temp_title),
                description = stringResource(id = R.string.settings_temp_desc),
                valueDisplay = String.format(Locale.getDefault(), "%.2f", uiState.params.temperature),
                value = uiState.params.temperature,
                valueRange = 0.0f..2.0f,
                onValueChange = onUpdateTemperature
            )

            ParameterSlider(
                title = stringResource(id = R.string.settings_top_p_title),
                description = stringResource(id = R.string.settings_top_p_desc),
                valueDisplay = String.format(Locale.getDefault(), "%.2f", uiState.params.topP),
                value = uiState.params.topP,
                valueRange = 0.0f..1.0f,
                onValueChange = onUpdateTopP
            )

            ParameterSlider(
                title = stringResource(id = R.string.settings_top_k_title),
                description = stringResource(id = R.string.settings_top_k_desc),
                valueDisplay = "${uiState.params.topK}",
                value = uiState.params.topK.toFloat(),
                valueRange = 1.0f..100.0f,
                onValueChange = { onUpdateTopK(it.toInt()) }
            )

            ParameterSlider(
                title = stringResource(id = R.string.settings_context_size_title),
                description = stringResource(id = R.string.settings_context_size_desc),
                valueDisplay = "${uiState.params.contextSizeTokens}",
                value = uiState.params.contextSizeTokens.toFloat(),
                valueRange = 512.0f..8192.0f,
                steps = 14,
                onValueChange = { onUpdateContextSize(it.toInt()) }
            )

            ParameterSlider(
                title = stringResource(id = R.string.settings_max_tokens_title),
                description = stringResource(id = R.string.settings_max_tokens_desc),
                valueDisplay = "${uiState.params.maxOutputTokens}",
                value = uiState.params.maxOutputTokens.toFloat(),
                valueRange = 64.0f..2048.0f,
                onValueChange = { onUpdateMaxOutputTokens(it.toInt()) }
            )

            ParameterSlider(
                title = stringResource(id = R.string.settings_threads_title),
                description = stringResource(id = R.string.settings_threads_desc),
                valueDisplay = "${uiState.params.inferenceThreadCount} threads",
                value = uiState.params.inferenceThreadCount.toFloat(),
                valueRange = 1.0f..8.0f,
                steps = 6,
                onValueChange = { onUpdateThreadCount(it.toInt()) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onResetToDefaults,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(id = R.string.settings_reset_btn))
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
            onUpdateMaxOutputTokens = {},
            onUpdateThreadCount = {},
            onResetToDefaults = {}
        )
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}
