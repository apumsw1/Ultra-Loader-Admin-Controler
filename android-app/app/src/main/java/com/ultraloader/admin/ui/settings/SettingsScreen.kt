package com.ultraloader.admin.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.BuildConfig
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.viewmodel.AuthViewModel

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val session by authViewModel.session.collectAsState()
    var baseUrlInput by remember(session.baseUrl) { mutableStateOf(session.baseUrl) }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(title = "Settings & Session", canNavigateBack = true, onNavigateBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Account & Application", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        "Role: ${session.role?.name ?: "NONE"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanAccent
                    )
                    Text(
                        "App Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backend URL", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    OutlinedTextField(
                        value = baseUrlInput,
                        onValueChange = { baseUrlInput = it },
                        label = { Text("Ultra Loader Backend URL") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (baseUrlInput.startsWith("https://")) {
                                authViewModel.updateBaseUrl(baseUrlInput.trim())
                                savedMsg = "Backend URL updated"
                            } else {
                                savedMsg = "URL must start with https://"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Backend URL")
                    }
                    if (!savedMsg.isNullOrBlank()) {
                        Text(savedMsg.orEmpty(), color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout & Clear Encrypted Session", color = TextPrimary)
            }
        }
    }
}
