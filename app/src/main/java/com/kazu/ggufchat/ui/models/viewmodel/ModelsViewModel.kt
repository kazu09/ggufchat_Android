package com.kazu.ggufchat.ui.models.viewmodel

import android.app.Application
import android.os.Environment
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kazu.ggufchat.domain.runner.LlamaNativeBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ModelsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ModelsUiState())
    val uiState: StateFlow<ModelsUiState> = _uiState.asStateFlow()

    init {
        val app = getApplication<Application>()
        runCatching {
            val nativeLibraryDir = app.applicationInfo.nativeLibraryDir
            println("C++ バックエンド初期化実行 (nativeLibraryDir: $nativeLibraryDir)")
            LlamaNativeBridge().nativeInitializeBackend(nativeLibraryDir)

            // assets 内のファイルを自動スキャンして、配置済みモデルの isInAssets を true に設定
            val assetList = app.assets.list("") ?: emptyArray()
            _uiState.update { currentState ->
                val updatedModels = currentState.models.map { model ->
                    val isPresent = assetList.any { it.equals(model.fileName, ignoreCase = true) }
                    model.copy(isInAssets = isPresent)
                }
                currentState.copy(models = updatedModels)
            }
        }.onFailure {
            println("init エラー: ${it.message}")
        }
    }

    fun onEvent(event: ModelsUiEvent) {
        when (event) {
            is ModelsUiEvent.SelectModel -> selectModel(event.modelId)
            is ModelsUiEvent.DownloadModel -> simulateModelDownload(event.modelId)
            is ModelsUiEvent.DeleteModel -> markModelAsNotDownloaded(event.modelId)
            is ModelsUiEvent.LoadModel -> loadModel(event.modelId)
            is ModelsUiEvent.UnloadModel -> unloadModel()
        }
    }

    private fun selectModel(modelId: String) {
        _uiState.update { it.copy(selectedModelId = modelId) }
    }

    /** 進捗とダウンロード済み表示だけを更新する。通信やファイル保存は行わない。 */
    private fun simulateModelDownload(modelId: String) {
        _uiState.update {
            it.copy(
                isDownloading = true,
                downloadingModelId = modelId,
                downloadProgress = 0f
            )
        }
        viewModelScope.launch {
            for (progress in 1..10) {
                kotlinx.coroutines.delay(200)
                _uiState.update { it.copy(downloadProgress = progress / 10f) }
            }
            _uiState.update { currentState ->
                val updated = currentState.models.map {
                    if (it.id == modelId) it.copy(isDownloaded = true) else it
                }
                currentState.copy(
                    models = updated,
                    isDownloading = false,
                    downloadingModelId = null
                )
            }
        }
    }

    /** ダウンロード済みフラグを解除する。端末のファイルは保持する。 */
    private fun markModelAsNotDownloaded(modelId: String) {
        _uiState.update { currentState ->
            val updated = currentState.models.map {
                if (it.id == modelId) it.copy(isDownloaded = false) else it
            }
            currentState.copy(models = updated)
        }
    }

    private fun loadModel(modelId: String) {
        viewModelScope.launch {
            val model = _uiState.value.models.find { it.id == modelId } ?: return@launch
            val app = getApplication<Application>()

            _uiState.update { it.copy(isLoadingModel = true, loadingModelId = modelId) }

            try {
                val nativeLibraryDir = app.applicationInfo.nativeLibraryDir
                withContext(Dispatchers.IO) {
                    LlamaNativeBridge().nativeInitializeBackend(nativeLibraryDir)
                }

                var targetFile = File(app.filesDir, model.fileName)

                // 同名のファイルが複数ある場合は Download、内部ストレージ、assets の順に優先する。
                val downloadFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), model.fileName)

                if (downloadFile.exists() && downloadFile.length() > 0L) {
                    targetFile = downloadFile
                } else if (!targetFile.exists() || targetFile.length() == 0L) {
                    withContext(Dispatchers.IO) {
                        copyModelFromAssets(model.fileName, targetFile)
                    }
                }

                val modelFilePath = targetFile.absolutePath
                println("読み込み試行フルパス: $modelFilePath")
                println("モデルファイルは実在する？: ${targetFile.exists()} (サイズ: ${targetFile.length()} bytes)")

                if (!targetFile.exists() || targetFile.length() == 0L) {
                    println("エラー: $modelFilePath にモデルファイルが見つかりません。")
                    withContext(Dispatchers.Main) {
                        Toast.makeText(app, "モデルを読み込めませんでした", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val modelLoaded = withContext(Dispatchers.IO) {
                    runCatching {
                        LlamaNativeBridge().nativeLoadModel(modelFilePath)
                    }.getOrDefault(false)
                }
                println("ロード結果: $modelLoaded")

                if (modelLoaded) {
                    _uiState.update { it.copy(loadedModelId = modelId, selectedModelId = modelId) }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(app, "モデルを読み込めませんでした", Toast.LENGTH_SHORT).show()
                    }
                }
            } finally {
                _uiState.update { it.copy(isLoadingModel = false, loadingModelId = null) }
            }
        }
    }

    private fun unloadModel() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                LlamaNativeBridge().nativeUnloadModel()
            }
            _uiState.update { it.copy(loadedModelId = null) }
        }
    }

    /**
     * assets 直下で [assetName] を大文字小文字を区別せずに探し、[destinationFile] にコピーする。
     * 該当ファイルがない場合やコピーに失敗した場合はログに記録する。
     */
    private fun copyModelFromAssets(assetName: String, destinationFile: File) {
        runCatching {
            val app = getApplication<Application>()
            val assetList = app.assets.list("") ?: emptyArray()

            val matchedAsset = assetList.find { it.equals(assetName, ignoreCase = true) }

            if (matchedAsset != null) {
                app.assets.open(matchedAsset).use { input ->
                    destinationFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                println("assets/$matchedAsset の準備が完了しました！(サイズ: ${destinationFile.length()} bytes)")
            } else {
                println("assets 内に対象のモデルファイル ($assetName) が存在しないためスキップしました。")
            }
        }.onFailure {
            println("assets/$assetName の準備中にエラー発生: ${it.message}")
        }
    }
}
