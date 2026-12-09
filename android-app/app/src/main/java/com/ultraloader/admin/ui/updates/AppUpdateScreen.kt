package com.ultraloader.admin.ui.updates

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.data.models.AppUpdateDto
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.viewmodel.AdminViewModel

@Composable
fun AppUpdateScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val state by adminViewModel.state.collectAsState()
    var versionCode by remember(state.appUpdate) { mutableStateOf(state.appUpdate.versionCode.toString()) }
    var versionName by remember(state.appUpdate) { mutableStateOf(state.appUpdate.versionName) }
    var downloadUrl by remember(state.appUpdate) { mutableStateOf(state.appUpdate.downloadUrl) }
    var message by remember(state.appUpdate) { mutableStateOf(state.appUpdate.message) }
    var forceUpdate by remember(state.appUpdate) { mutableStateOf(state.appUpdate.forceUpdate) }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = "App Update Management",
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
                    OutlinedTextField(
                        value = versionCode,
                        onValueChange = { versionCode = it },
                        label = { Text("Version Code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = versionName,
                        onValueChange = { versionName = it },
                        label = { Text("Version Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it },
                        label = { Text("GitHub Release APK URL") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Update Message") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = forceUpdate, onCheckedChange = { forceUpdate = it })
                        Text("Force Update", color = TextPrimary)
                    }
                    Button(
                        onClick = {
                            adminViewModel.saveAppUpdate(
                                AppUpdateDto(
                                    versionCode = versionCode.toIntOrNull() ?: 0,
                                    versionName = versionName.trim(),
                                    downloadUrl = downloadUrl.trim(),
                                    message = message,
                                    forceUpdate = forceUpdate
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Update")
                    }
                }
            }
        }
    }
}
