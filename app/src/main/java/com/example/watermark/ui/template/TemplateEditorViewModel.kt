package com.example.watermark.ui.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.watermark.domain.model.WatermarkCorner
import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.repo.WatermarkTemplateRepository
import com.example.watermark.domain.validation.WatermarkTemplateValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TemplateEditorViewModel(
    private val repository: WatermarkTemplateRepository,
    private val templateId: Long?,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TemplateEditorUiState(isLoading = templateId != null))
    val uiState: StateFlow<TemplateEditorUiState> = _uiState.asStateFlow()

    init {
        if (templateId != null) {
            viewModelScope.launch {
                runCatching { repository.getById(templateId) }
                    .onSuccess { template ->
                        if (template == null) {
                            _uiState.update { it.copy(isLoading = false, errorMessage = "找不到模板") }
                        } else {
                            _uiState.value = TemplateEditorUiState(
                                templateId = template.id,
                                name = template.name,
                                text = template.text,
                                mode = template.mode,
                                corner = template.corner ?: WatermarkCorner.BOTTOM_END,
                                textColorArgb = template.textColorArgb,
                                opacity = template.opacity,
                                fontScaleRatio = template.fontScaleRatio,
                                marginRatioX = template.marginRatioX,
                                marginRatioY = template.marginRatioY,
                                tileRotationDeg = template.tileRotationDeg,
                                tileSpacingRatioX = template.tileSpacingRatioX,
                                tileSpacingRatioY = template.tileSpacingRatioY,
                                isLoading = false,
                            )
                        }
                    }
                    .onFailure { t ->
                        _uiState.update { it.copy(isLoading = false, errorMessage = t.message ?: "載入模板失敗") }
                    }
            }
        }
    }

    fun updateName(value: String) = _uiState.update { it.copy(name = value, nameError = null) }
    fun updateText(value: String) = _uiState.update { it.copy(text = value, textError = null) }
    fun updateMode(value: WatermarkMode) = _uiState.update { it.copy(mode = value) }
    fun updateCorner(value: WatermarkCorner) = _uiState.update { it.copy(corner = value) }
    fun updateColorArgb(value: Long) = _uiState.update { it.copy(textColorArgb = value) }
    fun updateOpacity(value: Float) = _uiState.update { it.copy(opacity = value) }
    fun updateFontScaleRatio(value: Float) = _uiState.update { it.copy(fontScaleRatio = value) }
    fun updateMarginRatioX(value: Float) = _uiState.update { it.copy(marginRatioX = value) }
    fun updateMarginRatioY(value: Float) = _uiState.update { it.copy(marginRatioY = value) }
    fun updateTileRotationDeg(value: Float) = _uiState.update { it.copy(tileRotationDeg = value) }
    fun updateTileSpacingRatioX(value: Float) = _uiState.update { it.copy(tileSpacingRatioX = value) }
    fun updateTileSpacingRatioY(value: Float) = _uiState.update { it.copy(tileSpacingRatioY = value) }
    fun consumeSaveSuccess() = _uiState.update { it.copy(saveSuccess = false) }

    fun save() {
        val current = _uiState.value
        val nameError = WatermarkTemplateValidator.validateName(current.name)
        val textError = WatermarkTemplateValidator.validateText(current.text)
        if (nameError != null || textError != null) {
            _uiState.update { it.copy(nameError = nameError, textError = textError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val nowMs = System.currentTimeMillis()
            val base = current.toTemplate(nowMs)
            val template = if (current.templateId != null) {
                val existing = repository.getById(current.templateId)
                if (existing != null) {
                    base.copy(createdAtEpochMs = existing.createdAtEpochMs, updatedAtEpochMs = nowMs)
                } else {
                    base
                }
            } else {
                base
            }

            val errors = WatermarkTemplateValidator.validateTemplate(template)
            if (errors.isNotEmpty()) {
                _uiState.update { it.copy(isSaving = false, errorMessage = errors.joinToString("\n")) }
                return@launch
            }

            runCatching {
                if (current.templateId == null) repository.create(template) else repository.update(template)
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            }.onFailure { t ->
                _uiState.update { it.copy(isSaving = false, errorMessage = t.message ?: "儲存失敗") }
            }
        }
    }

    companion object {
        fun factory(
            repository: WatermarkTemplateRepository,
            templateId: Long?,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TemplateEditorViewModel(repository, templateId) as T
            }
        }
    }
}

