package com.kazu.ggufchat.ui.navigation

import android.app.Application
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.kazu.ggufchat.R
import com.kazu.ggufchat.ui.chat.screen.ChatScreen
import com.kazu.ggufchat.ui.chat.viewmodel.ChatViewModel
import com.kazu.ggufchat.ui.models.screen.ModelsScreen
import com.kazu.ggufchat.ui.models.viewmodel.ModelsViewModel
import com.kazu.ggufchat.ui.settings.screen.SettingsScreen
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsViewModel

import androidx.compose.ui.res.stringResource

enum class NavTab(val titleResId: Int, val iconResId: Int) {
    CHAT(R.string.nav_chat, R.drawable.ic_nav_chat),
    MODELS(R.string.nav_models, R.drawable.ic_nav_models),
    SETTINGS(R.string.nav_settings, R.drawable.ic_nav_settings)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavigation(
    chatViewModel: ChatViewModel = remember { ChatViewModel() },
    modelsViewModel: ModelsViewModel = run {
        val application = LocalContext.current.applicationContext as Application
        remember { ModelsViewModel(application) }
    },
    settingsViewModel: SettingsViewModel = run {
        val context = LocalContext.current.applicationContext
        remember { SettingsViewModel(context.getSharedPreferences("inference", Application.MODE_PRIVATE)) }
    }
) {
    var selectedTab by remember { mutableStateOf(NavTab.CHAT) }
    val isImeVisible = WindowInsets.isImeVisible

    val modelsUiState by modelsViewModel.uiState.collectAsState()
    val settingsUiState by settingsViewModel.uiState.collectAsState()

    val unloadedModelLabel = stringResource(id = R.string.chat_model_unloaded)

    // ロード中（使用中）のモデル情報をチャット画面の ViewModel にリアルタイム同期
    LaunchedEffect(modelsUiState.loadedModelId, modelsUiState.models) {
        val loadedModel = modelsUiState.models.find { it.id == modelsUiState.loadedModelId }
        val loadedName = loadedModel?.let {
            "${it.name} (${it.vendor.displayName}モデル)"
        } ?: unloadedModelLabel
        chatViewModel.updateLoadedModelName(loadedName)
    }

    // 設定画面で調整した推論パラメータ（Temperature, Top-P, Top-K, Max Tokens等）をチャット ViewModel にリアルタイム同期
    LaunchedEffect(settingsUiState.params) {
        chatViewModel.updateInferenceParams(settingsUiState.params)
    }

    Scaffold(
        bottomBar = {
            // キーボード（IME）表示中はボトムナビゲーションを隠し、チャット入力バーが画面最下部（キーボード直上）に密着するようにする
            if (!isImeVisible) {
                NavigationBar {
                    NavTab.entries.forEach { tab ->
                        val labelText = stringResource(id = tab.titleResId)
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    painter = painterResource(id = tab.iconResId),
                                    contentDescription = labelText
                                )
                            },
                            label = { Text(labelText) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            NavTab.CHAT -> ChatScreen(
                viewModel = chatViewModel,
                modifier = Modifier.padding(innerPadding)
            )
            NavTab.MODELS -> ModelsScreen(
                viewModel = modelsViewModel,
                modifier = Modifier.padding(innerPadding)
            )
            NavTab.SETTINGS -> {
                val chatState by chatViewModel.uiState.collectAsState()
                SettingsScreen(
                    viewModel = settingsViewModel,
                    lastMetrics = chatState.lastMetrics,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
