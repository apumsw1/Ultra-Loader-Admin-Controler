package com.ultraloader.admin.ui.devices

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.viewmodel.AdminViewModel

@Composable
fun DevicesScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val state by adminViewModel.state.collectAsState()
    var query by remember { mutableStateOf("") }

    val filtered = remember(state.devices, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) state.devices else state.devices.filter { d ->
            d.deviceId.lowercase().contains(q) ||
                d.deviceName.orEmpty().lowercase().contains(q) ||
                d.keyHint.orEmpty().lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = "Connected Devices",
                canNavigateBack = true,
                onNavigateBack = onBack,
                actions = {
                    IconButton(onClick = { adminViewModel.loadAll() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh devices")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search device ID, name, or key") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filtered) { d ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Device ID: ${d.deviceId}", style = MaterialTheme.typography.titleMedium, color = CyanAccent)
                        Text(
                            "Device: ${d.deviceName ?: "Not supplied"} ${d.deviceModel.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            "OS / App: ${d.osVersion ?: "Not supplied"} / ${d.appVersion ?: "Not supplied"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            "Activation Key: ${d.keyHint ?: "Unknown / Master key"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            "First connected: ${d.createdAt.orEmpty()} | Last seen: ${d.lastSeen.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}
