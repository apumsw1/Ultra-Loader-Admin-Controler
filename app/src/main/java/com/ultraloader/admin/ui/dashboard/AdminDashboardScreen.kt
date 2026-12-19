package com.ultraloader.admin.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.*
import com.ultraloader.admin.viewmodel.AdminViewModel

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    onOpenKeys: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenSubadmins: () -> Unit,
    onOpenPricing: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenFlash: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val state by adminViewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        adminViewModel.loadAll(onUnauthorized = onLogout)
    }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = "Ultra Loader Admin",
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { adminViewModel.loadAll(onUnauthorized = onLogout) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            if (state.loading && state.keys.isEmpty()) {
                item { LoadingView() }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedUltraLoaderLogo(size = 56.dp, iconSize = 28.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("ULTRA LOADER ADMIN", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Continuous Live Backend Sync & FCM", style = MaterialTheme.typography.bodySmall, color = CyanAccent)
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardCard(
                        label = "Total Keys",
                        value = state.totalKeys.toString(),
                        accentColor = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardCard(
                        label = "Active Keys",
                        value = state.activeKeys.toString(),
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardCard(
                        label = "Disabled / Revoked",
                        value = state.revokedKeys.toString(),
                        accentColor = DangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardCard(
                        label = "Expired Keys",
                        value = state.expiredKeys.toString(),
                        accentColor = WarningAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardCard(
                        label = "Subadmins",
                        value = state.subadmins.size.toString(),
                        accentColor = IndigoAccent,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardCard(
                        label = "Connected Devices",
                        value = state.devices.size.toString(),
                        accentColor = CyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Management Modules",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            item {
                MenuItemCard(
                    title = "Activation Key Management",
                    subtitle = "Generate, copy, upgrade, reset, enable/disable & delete keys",
                    icon = Icons.Default.Key,
                    onClick = onOpenKeys
                )
            }
            item {
                MenuItemCard(
                    title = "Connected Device Information",
                    subtitle = "Inspect device IDs, OS/App versions, keys & last seen",
                    icon = Icons.Default.Devices,
                    onClick = onOpenDevices
                )
            }
            item {
                MenuItemCard(
                    title = "Subadmin Management",
                    subtitle = "Create subadmins, manage wallet balances & reset passwords",
                    icon = Icons.Default.Group,
                    onClick = onOpenSubadmins
                )
            }
            item {
                MenuItemCard(
                    title = "Price Management Dashboard",
                    subtitle = "Global pricing plans, custom plans & subadmin pricing rates",
                    icon = Icons.Default.AttachMoney,
                    onClick = onOpenPricing
                )
            }
            item {
                MenuItemCard(
                    title = "Wallet & Key Transaction History",
                    subtitle = "Wallet ledger and key purchase / upgrade history",
                    icon = Icons.Default.History,
                    onClick = onOpenHistory
                )
            }
            item {
                MenuItemCard(
                    title = "App Update Management",
                    subtitle = "Version code, version name, APK URL & force update flag",
                    icon = Icons.Default.SystemUpdate,
                    onClick = onOpenUpdates
                )
            }
            item {
                MenuItemCard(
                    title = "Flash Pop-up Management",
                    subtitle = "In-app notice & optional GitHub Releases APK/ZIP upload",
                    icon = Icons.Default.Campaign,
                    onClick = onOpenFlash
                )
            }
            item {
                MenuItemCard(
                    title = "Settings & Session",
                    subtitle = "Account info, app version & logout",
                    icon = Icons.Default.Settings,
                    onClick = onOpenSettings
                )
            }
        }
    }
}
