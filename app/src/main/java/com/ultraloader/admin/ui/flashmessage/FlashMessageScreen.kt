package com.ultraloader.admin.ui.flashmessage

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.data.models.FlashConfigDto
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.viewmodel.AdminViewModel

@Composable
fun FlashMessageScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by adminViewModel.state.collectAsState()

    var active by remember { mutableStateOf(state.flashConfig.active) }
    var title by remember { mutableStateOf(state.flashConfig.title) }
    var message by remember { mutableStateOf(state.flashConfig.message) }
    var fileUrl by remember { mutableStateOf(state.flashConfig.fileUrl) }
    var fileName by remember { mutableStateOf(state.flashConfig.fileName) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(state.flashConfig) {
        if (!initialized) {
            active = state.flashConfig.active
            title = state.flashConfig.title
            message = state.flashConfig.message
            fileUrl = state.flashConfig.fileUrl
            fileName = state.flashConfig.fileName
            initialized = true
        } else {
            fileUrl = state.flashConfig.fileUrl
            fileName = state.flashConfig.fileName
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val resolver = context.contentResolver
            var pickedName = "upload.bin"
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    pickedName = cursor.getString(nameIndex) ?: pickedName
                }
            }
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) {
                adminViewModel.uploadFlashFile(
                    fileName = pickedName,
                    bytes = bytes,
                    mimeType = resolver.getType(uri)
                )
            }
        }
    }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = "Flash Pop-up Management",
                canNavigateBack = true,
                onNavigateBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!state.statusMessage.isNullOrBlank()) {
                Text(state.statusMessage.orEmpty(), color = SuccessGreen)
            }
            if (!state.error.isNullOrBlank()) {
                Text(state.error.orEmpty(), color = DangerRed)
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = active, onCheckedChange = { active = it })
                        Text("Enable Flash Pop-up", color = TextPrimary)
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Flash Pop-up Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Flash Pop-up Message") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            filePicker.launch(arrayOf("application/vnd.android.package-archive", "application/zip", "*/*"))
                        },
                        enabled = !state.loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.loading) "Uploading..." else "Select & Upload APK/ZIP to GitHub Releases")
                    }

                    OutlinedTextField(
                        value = fileUrl,
                        onValueChange = { fileUrl = it },
                        label = { Text("Optional GitHub Releases APK/ZIP URL") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = fileName,
                        onValueChange = { fileName = it },
                        label = { Text("Optional File Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                adminViewModel.saveFlashConfig(
                                    FlashConfigDto(
                                        active = active,
                                        title = title,
                                        message = message,
                                        fileUrl = fileUrl.trim(),
                                        fileName = fileName.trim()
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Flash Pop-up")
                        }
                        OutlinedButton(onClick = {
                            fileUrl = ""
                            fileName = ""
                        }) {
                            Text("Clear File", color = DangerRed)
                        }
                    }
                }
            }
        }
    }
}
