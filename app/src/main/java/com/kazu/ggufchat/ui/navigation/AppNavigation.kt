package com.kazu.ggufchat.ui.navigation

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.kazu.ggufchat.R
import com.kazu.ggufchat.ui.chat.screen.ChatScreen
import com.kazu.ggufchat.ui.chat.viewmodel.ChatViewModel
import com.kazu.ggufchat.ui.models.screen.ModelsScreen
import com.kazu.ggufchat.ui.models.viewmodel.ModelsViewModel
import com.kazu.ggufchat.ui.settings.screen.SettingsScreen
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsViewModel

enum class NavTab(val title: String, val iconResId: Int) {
    CHAT("チャット", R.drawable.ic_nav_chat),
    MODELS("モデル", R.drawable.ic_nav_models),
    SETTINGS("設定", R.drawable.ic_nav_settings)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavigation(
    chatViewModel: ChatViewModel = remember { ChatViewModel() },
    modelsViewModel: ModelsViewModel = remember { ModelsViewModel() },
    settingsViewModel: SettingsViewModel = remember { SettingsViewModel() }
) {
    var selectedTab by remember { mutableStateOf(NavTab.CHAT) }
    val isImeVisible = WindowInsets.isImeVisible

    Scaffold(
        bottomBar = {
            // キーボード（IME）表示中はボトムナビゲーションを隠し、チャット入力バーが画面最下部（キーボード直上）に密着するようにする
            if (!isImeVisible) {
                NavigationBar {
                    NavTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    painter = painterResource(id = tab.iconResId),
                                    contentDescription = tab.title
                                )
                            },
                            label = { Text(tab.title) }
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
            NavTab.SETTINGS -> SettingsScreen(
                viewModel = settingsViewModel,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
