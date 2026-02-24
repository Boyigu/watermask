package com.example.watermark.ui.template

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.watermark.domain.model.WatermarkCorner
import com.example.watermark.domain.model.WatermarkMode
import com.example.watermark.domain.model.WatermarkTemplate
import com.example.watermark.media.overlay.WatermarkLayoutCalculator
import com.example.watermark.ui.common.ColorPresets
import com.example.watermark.ui.common.WatermarkTemplatePreviewCard

@Composable
fun TemplateEditorRoute(
    viewModel: TemplateEditorViewModel,
    layoutCalculator: WatermarkLayoutCalculator,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            viewModel.consumeSaveSuccess()
            onBack()
        }
    }
    TemplateEditorScreen(
        uiState = uiState,
        layoutCalculator = layoutCalculator,
        onBack = onBack,
        onNameChange = viewModel::updateName,
        onTextChange = viewModel::updateText,
        onModeChange = viewModel::updateMode,
        onCornerChange = viewModel::updateCorner,
        onColorChange = viewModel::updateColorArgb,
        onOpacityChange = viewModel::updateOpacity,
        onFontScaleChange = viewModel::updateFontScaleRatio,
        onMarginXChange = viewModel::updateMarginRatioX,
        onMarginYChange = viewModel::updateMarginRatioY,
        onTileRotationChange = viewModel::updateTileRotationDeg,
        onTileSpacingXChange = viewModel::updateTileSpacingRatioX,
        onTileSpacingYChange = viewModel::updateTileSpacingRatioY,
        onSave = viewModel::save,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TemplateEditorScreen(
    uiState: TemplateEditorUiState,
    layoutCalculator: WatermarkLayoutCalculator,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onModeChange: (WatermarkMode) -> Unit,
    onCornerChange: (WatermarkCorner) -> Unit,
    onColorChange: (Long) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onMarginXChange: (Float) -> Unit,
    onMarginYChange: (Float) -> Unit,
    onTileRotationChange: (Float) -> Unit,
    onTileSpacingXChange: (Float) -> Unit,
    onTileSpacingYChange: (Float) -> Unit,
    onSave: () -> Unit,
) {
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val previewTemplate = WatermarkTemplate(
        id = uiState.templateId ?: 0L,
        name = uiState.name.ifBlank { "預覽模板" },
        text = uiState.text.ifBlank { "SCOTT" },
        mode = uiState.mode,
        corner = if (uiState.mode == WatermarkMode.CORNER) uiState.corner else null,
        textColorArgb = uiState.textColorArgb,
        opacity = uiState.opacity,
        fontScaleRatio = uiState.fontScaleRatio,
        marginRatioX = uiState.marginRatioX,
        marginRatioY = uiState.marginRatioY,
        tileRotationDeg = uiState.tileRotationDeg,
        tileSpacingRatioX = uiState.tileSpacingRatioX,
        tileSpacingRatioY = uiState.tileSpacingRatioY,
        createdAtEpochMs = 0L,
        updatedAtEpochMs = 0L,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (uiState.templateId == null) "新增模板" else "編輯模板",
                style = MaterialTheme.typography.headlineSmall,
            )
            TextButton(onClick = onBack) { Text("取消") }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("預覽")
                WatermarkTemplatePreviewCard(
                    template = previewTemplate,
                    layoutCalculator = layoutCalculator,
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                )
            }
        }

        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = { Text("模板名稱") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            supportingText = uiState.nameError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        )

        OutlinedTextField(
            value = uiState.text,
            onValueChange = onTextChange,
            label = { Text("浮水印文字") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            supportingText = uiState.textError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("模式")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WatermarkMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.mode == mode,
                            onClick = { onModeChange(mode) },
                            label = { Text(if (mode == WatermarkMode.CORNER) "角落" else "全畫面平鋪") },
                        )
                    }
                }

                if (uiState.mode == WatermarkMode.CORNER) {
                    Text("角落位置")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WatermarkCorner.entries.forEach { corner ->
                            FilterChip(
                                selected = uiState.corner == corner,
                                onClick = { onCornerChange(corner) },
                                label = {
                                    Text(
                                        when (corner) {
                                            WatermarkCorner.TOP_START -> "左上"
                                            WatermarkCorner.TOP_END -> "右上"
                                            WatermarkCorner.BOTTOM_START -> "左下"
                                            WatermarkCorner.BOTTOM_END -> "右下"
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("顏色")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColorPresets.items.forEach { preset ->
                        FilterChip(
                            selected = uiState.textColorArgb == preset.rgb,
                            onClick = { onColorChange(preset.rgb) },
                            label = { Text(preset.label) },
                        )
                    }
                }
            }
        }

        SliderField("透明度", uiState.opacity, 0.05f..1f, onOpacityChange)
        SliderField("文字大小比例", uiState.fontScaleRatio, 0.02f..0.12f, onFontScaleChange)

        if (uiState.mode == WatermarkMode.CORNER) {
            SliderField("水平邊距比例", uiState.marginRatioX, 0f..0.15f, onMarginXChange)
            SliderField("垂直邊距比例", uiState.marginRatioY, 0f..0.15f, onMarginYChange)
        } else {
            SliderField("旋轉角度", uiState.tileRotationDeg, -60f..60f, onTileRotationChange)
            SliderField("水平間距比例", uiState.tileSpacingRatioX, 0.01f..0.5f, onTileSpacingXChange)
            SliderField("垂直間距比例", uiState.tileSpacingRatioY, 0.01f..0.5f, onTileSpacingYChange)
        }

        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = onSave,
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("儲存模板")
            }
        }
    }
}

@Composable
private fun SliderField(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("$label：${"%.3f".format(value)}")
            Slider(
                value = value.coerceIn(range.start, range.endInclusive),
                onValueChange = onValueChange,
                valueRange = range,
            )
        }
    }
}

