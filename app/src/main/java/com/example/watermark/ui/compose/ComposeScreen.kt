package com.example.watermark.ui.compose

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.watermark.domain.model.ComposeJobState
import com.example.watermark.domain.model.SelectedMedia
import com.example.watermark.media.overlay.WatermarkLayoutCalculator
import com.example.watermark.ui.common.WatermarkOverlayPreview

@Composable
fun ComposeRoute(
    viewModel: ComposeViewModel,
    layoutCalculator: WatermarkLayoutCalculator,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ComposeScreen(
        uiState = uiState,
        layoutCalculator = layoutCalculator,
        onMediaPicked = viewModel::onMediaPicked,
        onTemplateSelected = viewModel::selectTemplate,
        onStartCompose = viewModel::startCompose,
        onClearComposeResult = viewModel::clearComposeResult,
    )
}

@Composable
fun ComposeScreen(
    uiState: ComposeUiState,
    layoutCalculator: WatermarkLayoutCalculator,
    onMediaPicked: (android.net.Uri?) -> Unit,
    onTemplateSelected: (Long) -> Unit,
    onStartCompose: () -> Unit,
    onClearComposeResult: () -> Unit,
) {
    val context = LocalContext.current
    var permissionDeniedMessage by remember { mutableStateOf<String?>(null) }
    var pendingStartAfterPermission by remember { mutableStateOf(false) }

    val pickMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = onMediaPicked,
    )
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }
        onMediaPicked(uri)
    }
    val requestWritePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            if (pendingStartAfterPermission) onStartCompose()
        } else {
            permissionDeniedMessage = "未授權寫入相簿，無法輸出檔案"
        }
        pendingStartAfterPermission = false
    }

    fun startComposeWithPermissionCheck() {
        if (Build.VERSION.SDK_INT > 28) {
            onStartCompose()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onStartCompose()
        } else {
            pendingStartAfterPermission = true
            requestWritePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    fun launchMediaPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pickMediaLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
            )
        } else {
            // Fallback for devices where Photo Picker/backport is unavailable or unstable.
            openDocumentLauncher.launch(arrayOf("image/*", "video/*"))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("合成", style = MaterialTheme.typography.headlineSmall)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. 選擇圖片或影片")
                Button(
                    onClick = { launchMediaPicker() },
                    enabled = !uiState.isComposing,
                ) { Text("從圖庫選擇") }

                if (uiState.isReadingMedia) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("讀取媒體資訊中…")
                    }
                }
                uiState.mediaErrorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                uiState.selectedMedia?.let { MediaInfoCard(it) }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("2. 選擇浮水印模板")
                if (uiState.templates.isEmpty()) {
                    Text("尚無模板，請先到「模板」頁建立")
                } else {
                    uiState.templates.forEach { template ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = uiState.selectedTemplateId == template.id,
                                onClick = { onTemplateSelected(template.id) },
                            )
                            Column {
                                Text(template.name)
                                Text(
                                    "${if (template.mode.name == "CORNER") "角落" else "平鋪"} | ${template.text}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        uiState.selectedMedia?.let { selectedMedia ->
            uiState.selectedTemplate?.let { selectedTemplate ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("3. 套用預覽")
                        when (selectedMedia) {
                            is SelectedMedia.Image -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .background(Color(0xFFEEEEEE)),
                                ) {
                                    AsyncImage(
                                        model = selectedMedia.sourceUri,
                                        contentDescription = "圖片預覽",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    WatermarkOverlayPreview(
                                        template = selectedTemplate,
                                        layoutCalculator = layoutCalculator,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                            is SelectedMedia.Video -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .background(Color(0xFF1E1E1E)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("影片預覽（靜態示意）", color = Color.White)
                                    WatermarkOverlayPreview(
                                        template = selectedTemplate,
                                        layoutCalculator = layoutCalculator,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { startComposeWithPermissionCheck() },
            enabled = !uiState.isComposing && uiState.selectedMedia != null && uiState.selectedTemplate != null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("開始合成")
        }

        when (val state = uiState.composeJobState) {
            is ComposeJobState.Error -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("合成失敗", color = MaterialTheme.colorScheme.error)
                        Text(state.message)
                        TextButton(onClick = onClearComposeResult) { Text("清除訊息") }
                    }
                }
            }
            is ComposeJobState.Success -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("合成完成")
                        Text(state.outputUri.toString(), style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                val mime = when (uiState.selectedMedia) {
                                    is SelectedMedia.Image -> "image/*"
                                    is SelectedMedia.Video -> "video/*"
                                    null -> "*/*"
                                }
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(state.outputUri, mime)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "開啟檔案"))
                            }) { Text("開啟檔案") }
                            OutlinedButton(onClick = {
                                val mime = when (uiState.selectedMedia) {
                                    is SelectedMedia.Image -> "image/*"
                                    is SelectedMedia.Video -> "video/*"
                                    null -> "*/*"
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = mime
                                    putExtra(Intent.EXTRA_STREAM, state.outputUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "分享"))
                            }) { Text("分享") }
                        }
                        TextButton(onClick = onClearComposeResult) { Text("關閉") }
                    }
                }
            }
            else -> Unit
        }
    }

    if (uiState.isComposing) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("處理中") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text(
                        when (uiState.composeJobState) {
                            ComposeJobState.Preparing -> "準備檔案中"
                            ComposeJobState.RenderingOverlay -> "產生浮水印圖層中"
                            ComposeJobState.Exporting -> "FFmpeg 合成輸出中"
                            ComposeJobState.SavingToGallery -> "寫入相簿中"
                            else -> "處理中"
                        },
                    )
                }
            },
            confirmButton = {},
        )
    }

    permissionDeniedMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { permissionDeniedMessage = null },
            title = { Text("需要權限") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { permissionDeniedMessage = null }) { Text("知道了") } },
        )
    }
}

@Composable
private fun MediaInfoCard(media: SelectedMedia) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(media.displayName ?: "未命名檔案")
            Text("MIME: ${media.mimeType}", style = MaterialTheme.typography.bodySmall)
            Text("尺寸: ${media.width} x ${media.height}", style = MaterialTheme.typography.bodySmall)
            if (media is SelectedMedia.Video) {
                val sec = (media.durationMs ?: 0L) / 1000
                Text("長度: ${sec} 秒", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
