package com.kazu.ggufchat

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.kazu.ggufchat.domain.model.InferenceParams
import com.kazu.ggufchat.domain.runner.LlamaInferenceEngineImpl
import com.kazu.ggufchat.domain.runner.LlamaNativeBridge
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsUiEvent
import com.kazu.ggufchat.ui.settings.viewmodel.SettingsViewModel
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class InferenceSettingsTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun settingsSurviveRecreationAndReset() {
        val preferences = context.getSharedPreferences("settings_test", Context.MODE_PRIVATE)
        preferences.edit().clear().commit()
        val settings = SettingsViewModel(preferences)
        settings.onEvent(SettingsUiEvent.UpdateTemperature(0.2f))
        settings.onEvent(SettingsUiEvent.UpdateTopP(0.8f))
        settings.onEvent(SettingsUiEvent.UpdateTopK(12))
        settings.onEvent(SettingsUiEvent.UpdateMaxOutputTokens(64))
        settings.onEvent(SettingsUiEvent.UpdateContextSize(1024))
        settings.onEvent(SettingsUiEvent.UpdateThreadCount(2))
        val restored = SettingsViewModel(preferences)
        assertEquals(InferenceParams(0.2f, 0.8f, 12, 64, 1024, 2), restored.uiState.value.params)
        restored.onEvent(SettingsUiEvent.ResetToDefaults)
        assertEquals(InferenceParams(), SettingsViewModel(preferences).uiState.value.params)
    }

    @Test
    fun contextLimitAndMetricsApplyToNextGeneration() = runBlocking {
        val name = "LFM2.5-350M-Q4_K_M.gguf"
        assumeTrue(context.assets.list("")!!.contains(name))
        val file = context.cacheDir.resolve("settings-test.gguf")
        val engine = LlamaInferenceEngineImpl()
        LlamaNativeBridge().nativeInitializeBackend(context.applicationInfo.nativeLibraryDir)
        try {
            context.assets.open(name).use { input -> file.outputStream().use { input.copyTo(it) } }
            engine.loadModel(file.absolutePath).getOrThrow()
            val prompt = " hello".repeat(600)
            val params = InferenceParams(contextSizeTokens = 512, inferenceThreadCount = 1, maxOutputTokens = 3)
            val error = runCatching { engine.generateResponse(prompt, params).last() }.exceptionOrNull()
            assertTrue(error?.message?.contains("コンテキスト長") == true)
            val larger = params.copy(contextSizeTokens = 1024, inferenceThreadCount = 2)
            val result = engine.generateResponse(prompt, larger).last()
            assertTrue(result.isCompleted)
            val metrics = requireNotNull(result.metrics)
            assertTrue(metrics.generatedTokenCount in 1..3)
            assertTrue(metrics.timeToFirstTokenMs > 0)
            assertTrue(requireNotNull(metrics.processPeakMemoryKiB) > 0)
        } finally {
            engine.unloadModel()
            file.delete()
        }
    }
}
