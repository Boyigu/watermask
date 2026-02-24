package com.example.watermark.ui.compose

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.watermark.domain.model.ComposeJobState
import com.example.watermark.domain.model.ComposeMediaRequest
import com.example.watermark.domain.model.SelectedMedia
import com.example.watermark.domain.repo.WatermarkTemplateRepository
import com.example.watermark.domain.validation.VideoConstraintValidator
import com.example.watermark.media.MediaComposeOrchestrator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ComposeViewModel(
    private val repository: WatermarkTemplateRepository,
    private val orchestrator: MediaComposeOrchestrator,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ComposeUiState())
    val uiState: StateFlow<ComposeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll()
                .catch { t ->
                    _uiState.update { it.copy(mediaErrorMessage = t.message ?: "載入模板失敗") }
                }
                .collect { templates ->
                    _uiState.update { state ->
                        state.copy(
                            templates = templates,
                            selectedTemplateId = state.selectedTemplateId
                                ?.takeIf { id -> templates.any { it.id == id } }
                                ?: templates.firstOrNull()?.id,
                        )
                    }
                }
        }
    }

    fun onMediaPicked(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isReadingMedia = true,
                    mediaErrorMessage = null,
                    composeJobState = ComposeJobState.Idle,
                )
            }
            runCatching { orchestrator.metadataReader.read(uri) }
                .onSuccess { media ->
                    val error = when (media) {
                        is SelectedMedia.Video -> VideoConstraintValidator.validate(media)
                        is SelectedMedia.Image -> null
                    }
                    _uiState.update {
                        it.copy(
                            selectedMedia = if (error == null) media else null,
                            isReadingMedia = false,
                            mediaErrorMessage = error,
                        )
                    }
                }
                .onFailure { t ->
                    _uiState.update {
                        it.copy(
                            selectedMedia = null,
                            isReadingMedia = false,
                            mediaErrorMessage = t.message ?: "讀取媒體失敗",
                        )
                    }
                }
        }
    }

    fun selectTemplate(templateId: Long) {
        _uiState.update { it.copy(selectedTemplateId = templateId) }
    }

    fun clearComposeResult() {
        _uiState.update { it.copy(composeJobState = ComposeJobState.Idle) }
    }

    fun startCompose() {
        val current = _uiState.value
        val media = current.selectedMedia ?: run {
            _uiState.update { it.copy(composeJobState = ComposeJobState.Error("請先選擇圖片或影片")) }
            return
        }
        val template = current.selectedTemplate ?: run {
            _uiState.update { it.copy(composeJobState = ComposeJobState.Error("請先選擇浮水印模板")) }
            return
        }
        if (current.isComposing) return

        viewModelScope.launch {
            runCatching {
                orchestrator.composeToGallery(
                    request = ComposeMediaRequest(
                        selectedMedia = media,
                        template = template,
                        outputDisplayName = buildOutputName(media.displayName),
                    ),
                    onStage = { stage ->
                        _uiState.update { it.copy(composeJobState = stage) }
                    },
                )
            }.onSuccess { uri ->
                _uiState.update { it.copy(composeJobState = ComposeJobState.Success(uri)) }
            }.onFailure { t ->
                _uiState.update { it.copy(composeJobState = ComposeJobState.Error(t.message ?: "合成失敗")) }
            }
        }
    }

    private fun buildOutputName(originalName: String?): String {
        val base = originalName?.substringBeforeLast('.')?.ifBlank { null } ?: "watermark"
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return "${base}_wm_$ts"
    }

    companion object {
        fun factory(
            repository: WatermarkTemplateRepository,
            orchestrator: MediaComposeOrchestrator,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ComposeViewModel(repository, orchestrator) as T
            }
        }
    }
}

