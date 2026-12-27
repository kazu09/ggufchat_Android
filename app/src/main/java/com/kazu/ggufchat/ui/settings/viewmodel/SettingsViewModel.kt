package com.kazu.ggufchat.ui.settings.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.kazu.ggufchat.domain.model.InferenceParams
import com.kazu.ggufchat.domain.runner.LlamaNativeBridge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

import android.util.Log

/** 端末には推論設定だけを保存し、計測結果や会話は保存しない。 */
class SettingsViewModel(private val preferences: SharedPreferences) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SettingsUiState(
            params = readParams()
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        logNativeSystemInfo()
    }

    /**
     * Native C++ (llama.cpp) の接続状態とCPU高速化機能をLogcatへ出力する診断関数
     */
    private fun logNativeSystemInfo() {
        val rawSystemInfo = runCatching { LlamaNativeBridge().getNativeSystemInfo() }.getOrNull()

        Log.d("JNI_Status", "==================================================")
        Log.d("JNI_Status", "📱 GGUF Chat Native/JNI 接続診断・機能解説レポート")
        Log.d("JNI_Status", "--------------------------------------------------")
        if (rawSystemInfo != null) {
            Log.d("JNI_Status", "✅ Native C++ 推論エンジン (llama.cpp) : 正常に接続・初期化完了")
            Log.d("JNI_Status", "💡 【有効になっているCPU高速化機能の用語解説】:")

            val explanations = explainSystemFlags(rawSystemInfo)
            if (explanations.isNotEmpty()) {
                explanations.forEach { exp ->
                    Log.d("JNI_Status", "   $exp")
                }
            } else {
                Log.d("JNI_Status", "   ・標準CPU命令モードで動作中")
            }

            Log.d("JNI_Status", "--------------------------------------------------")
            Log.d("JNI_Status", "ℹ️ C++生のシステム情報: $rawSystemInfo")
        } else {
            Log.e("JNI_Status", "❌ Native C++ 推論エンジン : 接続未完了")
        }
        Log.d("JNI_Status", "==================================================")
    }

    private fun explainSystemFlags(rawInfo: String): List<String> {
        val list = mutableListOf<String>()
        if (rawInfo.contains("NEON = 1")) list.add("・NEON        : スマホCPU(ARM)向けSIMDベクトル並列計算 (推論処理の高速化)")
        if (rawInfo.contains("ARM_FMA = 1")) list.add("・ARM_FMA     : 積加算演算命令 (行列掛け算の高速化)")
        if (rawInfo.contains("FP16_VA = 1")) list.add("・FP16_VA     : 16bit半精度浮動小数点演算 (メモリ消費半減・省電力化)")
        if (rawInfo.contains("DOTPROD = 1")) list.add("・DOTPROD     : 内積(Dot Product)専用演算 (LLM推論コア計算の超高速化)")
        if (rawInfo.contains("OPENMP = 1")) list.add("・OPENMP      : マルチスレッド並列処理 (複数CPUコアの効率的フル活用)")
        if (rawInfo.contains("LLAMAFILE = 1")) list.add("・LLAMAFILE    : 高速化アセンブリコードエンジン")
        if (rawInfo.contains("AVX2 = 1")) list.add("・AVX2        : x86_64 向け256bitベクトル高速演算")
        if (rawInfo.contains("AVX = 1")) list.add("・AVX         : x86_64 向けベクトル高速演算")
        return list
    }

    private fun readParams(): InferenceParams {
        val defaults = InferenceParams()
        return with(preferences) {
            InferenceParams(
                temperature = getFloat("temperature", defaults.temperature),
                topP = getFloat("topP", defaults.topP),
                topK = getInt("topK", defaults.topK),
                contextSizeTokens = getInt("contextSizeTokens", defaults.contextSizeTokens),
                maxOutputTokens = getInt("maxOutputTokens", defaults.maxOutputTokens),
                inferenceThreadCount = getInt("inferenceThreadCount", defaults.inferenceThreadCount)
            )
        }
    }

    fun onEvent(event: SettingsUiEvent) {
        val current = uiState.value.params
        val params = when (event) {
            is SettingsUiEvent.UpdateTemperature -> current.copy(temperature = event.value)
            is SettingsUiEvent.UpdateTopP -> current.copy(topP = event.value)
            is SettingsUiEvent.UpdateTopK -> current.copy(topK = event.value)
            is SettingsUiEvent.UpdateContextSize -> current.copy(contextSizeTokens = event.value)
            is SettingsUiEvent.UpdateMaxOutputTokens -> current.copy(maxOutputTokens = event.value)
            is SettingsUiEvent.UpdateThreadCount -> current.copy(inferenceThreadCount = event.value)
            SettingsUiEvent.ResetToDefaults -> InferenceParams()
        }
        if (params == current) return
        _uiState.value = uiState.value.copy(params = params)
        preferences.edit()
            .putFloat("temperature", params.temperature)
            .putFloat("topP", params.topP)
            .putInt("topK", params.topK)
            .putInt("contextSizeTokens", params.contextSizeTokens)
            .putInt("maxOutputTokens", params.maxOutputTokens)
            .putInt("inferenceThreadCount", params.inferenceThreadCount)
            .apply()
    }
}
