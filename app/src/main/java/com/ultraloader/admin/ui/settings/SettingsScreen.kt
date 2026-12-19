package com.ultraloader.admin.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.BuildConfig
import com.ultraloader.admin.notification.NotificationPrefs
import com.ultraloader.admin.notification.UltraLoaderMessagingService
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.viewmodel.AuthViewModel

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val session by authViewModel.session.collectAsState()

    var notifEnabled by remember { mutableStateOf(NotificationPrefs.isEnabled(context)) }
    val categoryStates = remember {
        mutableStateMapOf<String, Boolean>().apply {
            NotificationPrefs.categories.keys.forEach { key ->
                put(key, NotificationPrefs.getCategoryPref(context, key))
            }
        }
    }

    var hasPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(title = "Settings & Notifications", canNavigateBack = true, onNavigateBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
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
                    Text(
                        "Session Protection: AES-256 Encrypted Storage",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Instant Push Notifications (FCM)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    
                    if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                        ) {
                            Text("Grant Notification Permission", color = TextPrimary)
                        }
                    } else {
                        Text("Notification Permission: Active", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Enable All Push Notifications", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = notifEnabled,
                            onCheckedChange = {
                                notifEnabled = it
                                NotificationPrefs.setEnabled(context, it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = DangerRed)
                        )
                    }

                    HorizontalDivider(color = ElevatedBorder)

                    Text("Notification Categories", style = MaterialTheme.typography.labelLarge, color = CyanAccent)

                    NotificationPrefs.categories.forEach { (key, label) ->
                        val checked = categoryStates[key] ?: true
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                            Switch(
                                checked = checked,
                                enabled = notifEnabled,
                                onCheckedChange = { isChecked ->
                                    categoryStates[key] = isChecked
                                    NotificationPrefs.setCategoryPref(context, key, isChecked)
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyanAccent)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = {
                            UltraLoaderMessagingService.showNotification(
                                context,
                                "TEST NOTIFICATION",
                                "Ultra Loader Admin push notifications and FCM background events are fully operational.",
                                "system"
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent)
                    ) {
                        Text("Send Test Push Notification")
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
