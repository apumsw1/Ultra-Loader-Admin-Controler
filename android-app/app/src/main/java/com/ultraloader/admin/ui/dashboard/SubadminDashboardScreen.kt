package com.ultraloader.admin.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.*
import com.ultraloader.admin.viewmodel.SubadminViewModel

@Composable
fun SubadminDashboardScreen(
    subadminViewModel: SubadminViewModel,
    onOpenMyKeys: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val state by subadminViewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        subadminViewModel.loadAll(onUnauthorized = onLogout)
    }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = "Subadmin Dashboard",
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { subadminViewModel.loadAll(onUnauthorized = onLogout) }) {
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
            if (state.loading && state.username.isBlank()) {
                item { LoadingView() }
            }

            if (!state.error.isNullOrBlank()) {
                item {
                    ErrorView(
                        message = state.error.orEmpty(),
                        onRetry = { subadminViewModel.loadAll(onUnauthorized = onLogout) }
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardCard(
                        label = "User",
                        value = state.username.ifBlank { "-" },
                        accentColor = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardCard(
                        label = "Available Balance",
                        value = "$${state.balance}",
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                DashboardCard(
                    label = "Server Pricing",
                    value = state.plans.joinToString(" • ") { "${it.name} $${it.price}" }.ifBlank { "No plans" },
                    accentColor = CyanAccent,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                MenuItemCard(
                    title = "My Activation Keys (${state.keys.size})",
                    subtitle = "Purchase & generate keys, upgrade plans, paid reset, enable/disable & delete",
                    icon = Icons.Default.Key,
                    onClick = onOpenMyKeys
                )
            }

            item {
                MenuItemCard(
                    title = "Wallet & Key Purchase History",
                    subtitle = "View wallet ledger and key purchase / upgrade transactions",
                    icon = Icons.Default.History,
                    onClick = onOpenHistory
                )
            }

            item {
                MenuItemCard(
                    title = "Settings & Session",
                    subtitle = "Backend URL, version details & logout",
                    icon = Icons.Default.Settings,
                    onClick = onOpenSettings
                )
            }
        }
    }
}
