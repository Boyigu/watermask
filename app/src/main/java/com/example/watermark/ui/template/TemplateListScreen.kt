package com.example.watermark.ui.template

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.watermark.domain.model.WatermarkTemplate
import com.example.watermark.media.overlay.WatermarkLayoutCalculator
import com.example.watermark.ui.common.WatermarkTemplatePreviewCard

@Composable
fun TemplateListRoute(
    viewModel: TemplateListViewModel,
    layoutCalculator: WatermarkLayoutCalculator,
    onCreateClick: () -> Unit,
    onEditClick: (Long) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TemplateListScreen(
        uiState = uiState,
        layoutCalculator = layoutCalculator,
        onCreateClick = onCreateClick,
        onEditClick = onEditClick,
        onDeleteClick = viewModel::requestDelete,
        onConfirmDelete = viewModel::confirmDelete,
        onDismissDelete = viewModel::dismissDeleteDialog,
    )
}

@Composable
fun TemplateListScreen(
    uiState: TemplateListUiState,
    layoutCalculator: WatermarkLayoutCalculator,
    onCreateClick: () -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteClick: (WatermarkTemplate) -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("浮水印模板", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onCreateClick) { Text("新增模板") }
        }

        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) { CircularProgressIndicator() }
            }
            uiState.templates.isEmpty() -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("尚未建立浮水印模板")
                        Text("先建立第一個模板，例如 SCOTT 右下角")
                        Button(onClick = onCreateClick) { Text("建立模板") }
                    }
                }
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.templates, key = { it.id }) { template ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                WatermarkTemplatePreviewCard(
                                    template = template,
                                    layoutCalculator = layoutCalculator,
                                    modifier = Modifier.size(width = 128.dp, height = 88.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        template.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text("文字：${template.text}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("模式：${if (template.mode.name == "CORNER") "角落" else "平鋪"}")
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onDeleteClick(template) }) { Text("刪除") }
                                        Button(onClick = { onEditClick(template.id) }) { Text("編輯") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.pendingDeleteTemplate?.let { template ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("刪除模板") },
            text = { Text("確定刪除「${template.name}」？") },
            confirmButton = { TextButton(onClick = onConfirmDelete) { Text("刪除") } },
            dismissButton = { TextButton(onClick = onDismissDelete) { Text("取消") } },
        )
    }
}

