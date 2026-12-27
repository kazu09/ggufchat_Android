package com.kazu.ggufchat.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlueDark,
    surface = SlateBackgroundDark,
    onSurface = TextPrimaryDark,
    surfaceContainer = CardSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlueLight,
    surface = SlateBackgroundLight,
    onSurface = TextPrimaryLight,
    surfaceContainer = CardSurfaceLight
)

@Composable
fun GgufchatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

data class CustomColors(
    val modelButtonContainer: Color,
    val onModelButtonContainer: Color,
    val userBubbleContainer: Color,
    val userBubbleContent: Color,
    val aiBubbleContainer: Color,
    val aiBubbleContent: Color,
    val codeEditorContainer: Color,
    val codeEditorContent: Color,
    val assetTagColor: Color,
    val success: Color
)

// ライトモード
val LightCustomColors = CustomColors(
    modelButtonContainer = BrandBlueLight,
    onModelButtonContainer = Color.White,
    userBubbleContainer = BrandBlueLight,
    userBubbleContent = Color.White,
    aiBubbleContainer = CardSurfaceLight,
    aiBubbleContent = TextPrimaryLight,
    codeEditorContainer = CodeEditorBg,
    codeEditorContent = CodeEditorText,
    assetTagColor = StatusRed,
    success = StatusGreen
)

// ダークモード
val DarkCustomColors = CustomColors(
    modelButtonContainer = BrandBlueDark,
    onModelButtonContainer = Color.White,
    userBubbleContainer = BrandBlueDark,
    userBubbleContent = Color.White,
    aiBubbleContainer = CardSurfaceDark,
    aiBubbleContent = TextPrimaryDark,
    codeEditorContainer = CodeEditorBg,
    codeEditorContent = CodeEditorText,
    assetTagColor = StatusRed,
    success = StatusGreen
)

// MaterialTheme.colorScheme.custom で統一色を簡単に呼び出せる拡張プロパティ
val ColorScheme.custom: CustomColors
    @Composable
    get() = if (isSystemInDarkTheme()) DarkCustomColors else LightCustomColors
