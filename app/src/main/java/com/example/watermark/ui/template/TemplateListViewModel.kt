package com.example.watermark.ui.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.watermark.domain.model.WatermarkTemplate
import com.example.watermark.domain.repo.WatermarkTemplateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TemplateListViewModel(
    private val repository: WatermarkTemplateRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TemplateListUiState())
    val uiState: StateFlow<TemplateListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll()
                .catch { t ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = t.message ?: "載入模板失敗") }
                }
                .collect { templates ->
                    _uiState.update { it.copy(templates = templates, isLoading = false, errorMessage = null) }
                }
        }
    }

    fun requestDelete(template: WatermarkTemplate) {
        _uiState.update { it.copy(pendingDeleteTemplate = template) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pendingDeleteTemplate = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.pendingDeleteTemplate ?: return
        viewModelScope.launch {
            runCatching { repository.delete(target.id) }
                .onFailure { t ->
                    _uiState.update { it.copy(errorMessage = t.message ?: "刪除模板失敗") }
                }
            _uiState.update { it.copy(pendingDeleteTemplate = null) }
        }
    }

    companion object {
        fun factory(repository: WatermarkTemplateRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TemplateListViewModel(repository) as T
                }
            }
    }
}

