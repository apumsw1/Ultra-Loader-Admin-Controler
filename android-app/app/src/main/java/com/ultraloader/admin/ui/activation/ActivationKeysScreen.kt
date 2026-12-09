package com.ultraloader.admin.ui.activation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.data.models.ActivationKeyDto
import com.ultraloader.admin.data.models.PricingPlanDto
import com.ultraloader.admin.data.models.SubadminPricingPreviewResponse
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.ui.components.ConfirmActionDialog

@Composable
fun ActivationKeysScreen(
    title: String,
    isSubadmin: Boolean,
    keys: List<ActivationKeyDto>,
    plans: List<PricingPlanDto>,
    generatedOutput: String?,
    statusMessage: String?,
    errorMessage: String?,
    pricingPreview: SubadminPricingPreviewResponse? = null,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onGeneratePlanKey: (planId: String, maxDevices: Int, suffix: String?) -> Unit,
    onGenerateDurationKey: (minutes: Int, maxDevices: Int, suffix: String?) -> Unit,
    onGenerateExpiryKey: (isoExpiry: String, maxDevices: Int, suffix: String?) -> Unit,
    onSetStatus: (key: String, revoked: Boolean) -> Unit,
    onDelete: (key: String) -> Unit,
    onPreviewUpgradeOrReset: ((key: String, action: String, days: Int) -> Unit)? = null,
    onClearPreview: (() -> Unit)? = null,
    onUpgradeOrReset: (key: String, action: String, days: Int) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val activePlans = remember(plans) { plans.filter { it.active } }

    var mode by remember { mutableStateOf("plan") }
    var selectedPlanId by remember(activePlans) {
        mutableStateOf(activePlans.firstOrNull()?.id.orEmpty())
    }
    var days by remember { mutableStateOf("30") }
    var hours by remember { mutableStateOf("0") }
    var minutes by remember { mutableStateOf("0") }
    var isoExpiry by remember { mutableStateOf("") }
    var maxDevices by remember { mutableStateOf("1") }
    var customSuffix by remember { mutableStateOf("") }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var localError by remember { mutableStateOf<String?>(null) }

    var deleteTarget by remember { mutableStateOf<String?>(null) }
    var actionTarget by remember { mutableStateOf<Pair<String, String>?>(null) } // key to UPGRADE|RESET
    var actionDays by remember { mutableStateOf("30") }

    val filteredKeys = remember(keys, searchQuery, statusFilter) {
        val q = searchQuery.trim().lowercase()
        keys.filter { k ->
            val statusMatch = statusFilter == "ALL" || k.status.equals(statusFilter, ignoreCase = true)
            val queryMatch = q.isEmpty() ||
                k.keyHint.lowercase().contains(q) ||
                k.creatorUsername.orEmpty().lowercase().contains(q)
            statusMatch && queryMatch
        }
    }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = title,
                canNavigateBack = true,
                onNavigateBack = onBack,
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh keys")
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
            if (!statusMessage.isNullOrBlank()) {
                item {
                    Text(text = statusMessage, color = SuccessGreen, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (!errorMessage.isNullOrBlank() || !localError.isNullOrBlank()) {
                item {
                    Text(
                        text = localError ?: errorMessage.orEmpty(),
                        color = DangerRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Generate Activation Key", style = MaterialTheme.typography.titleMedium, color = TextPrimary)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("plan" to "Plan", "duration" to "Duration", "expiry" to "ISO Expiry").forEach { (id, label) ->
                                FilterChip(
                                    selected = mode == id,
                                    onClick = { mode = id },
                                    label = { Text(label) }
                                )
                            }
                        }

                        if (mode == "plan") {
                            if (activePlans.isEmpty()) {
                                Text("No active plans available", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    activePlans.forEach { plan ->
                                        Row {
                                            RadioButton(
                                                selected = selectedPlanId == plan.id,
                                                onClick = { selectedPlanId = plan.id }
                                            )
                                            Text(
                                                text = "${plan.name} — $${plan.price} (${plan.durationDays}d)",
                                                color = TextPrimary,
                                                modifier = Modifier.padding(top = 12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (mode == "duration") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = days,
                                    onValueChange = { days = it },
                                    label = { Text("Days") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = hours,
                                    onValueChange = { hours = it },
                                    label = { Text("Hours") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = minutes,
                                    onValueChange = { minutes = it },
                                    label = { Text("Mins") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = isoExpiry,
                                onValueChange = { isoExpiry = it },
                                label = { Text("Future ISO-8601 Expiry (e.g. 2026-12-31T23:59:00Z)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (!isSubadmin) {
                            OutlinedTextField(
                                value = maxDevices,
                                onValueChange = { maxDevices = it },
                                label = { Text("Device Limit (1–99999)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = customSuffix,
                            onValueChange = { customSuffix = it },
                            label = { Text("Custom Suffix (optional; UL- added automatically)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                localError = null
                                val limit = maxDevices.toIntOrNull() ?: 1
                                when (mode) {
                                    "plan" -> {
                                        if (selectedPlanId.isBlank()) {
                                            localError = "Select a pricing plan"
                                        } else {
                                            onGeneratePlanKey(selectedPlanId, limit, customSuffix.trim().ifBlank { null })
                                        }
                                    }
                                    "duration" -> {
                                        val total = (days.toIntOrNull() ?: 0) * 1440 +
                                            (hours.toIntOrNull() ?: 0) * 60 +
                                            (minutes.toIntOrNull() ?: 0)
                                        if (total < 1 || total > 3650 * 1440) {
                                            localError = "Validity must be 1 minute–3650 days"
                                        } else {
                                            onGenerateDurationKey(total, limit, customSuffix.trim().ifBlank { null })
                                        }
                                    }
                                    else -> {
                                        if (isoExpiry.isBlank()) {
                                            localError = "Enter ISO-8601 expiry timestamp"
                                        } else {
                                            onGenerateExpiryKey(isoExpiry.trim(), limit, customSuffix.trim().ifBlank { null })
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isSubadmin) "Purchase & Generate Key" else "Generate Key")
                        }

                        if (!generatedOutput.isNullOrBlank()) {
                            Text(
                                text = generatedOutput,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanAccent
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search keys or creator") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("ALL", "ACTIVE", "UNUSED", "EXPIRED", "REVOKED").forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st) }
                        )
                    }
                }
            }

            items(filteredKeys, key = { it.keyHint }) { k ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(k.keyHint, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(k.status, style = MaterialTheme.typography.labelMedium, color = CyanAccent)
                        }
                        Text(
                            "Devices: ${k.deviceCount}/${k.maxDevices} | Paid: $${k.paidAmount} (${k.durationDays}d)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (!isSubadmin && !k.creatorType.isNullOrBlank()) {
                            Text(
                                "Created by: ${k.creatorType}" +
                                    (k.creatorUsername?.let { " — $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            "Activated: ${k.activatedAt ?: "Not yet"} | Expiry: ${k.expiresAt}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            OutlinedButton(onClick = {
                                clipboard.setText(AnnotatedString(k.keyHint))
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                            OutlinedButton(onClick = {
                                onClearPreview?.invoke()
                                actionDays = "30"
                                actionTarget = k.keyHint to "UPGRADE"
                            }) {
                                Text("Upgrade")
                            }
                            OutlinedButton(onClick = {
                                onClearPreview?.invoke()
                                actionDays = "30"
                                actionTarget = k.keyHint to "RESET"
                            }) {
                                Text(if (isSubadmin) "Paid Reset" else "Reset")
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            Button(
                                onClick = { onSetStatus(k.keyHint, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                            ) {
                                Text("Disable")
                            }
                            Button(
                                onClick = { onSetStatus(k.keyHint, false) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Enable")
                            }
                            OutlinedButton(onClick = { deleteTarget = k.keyHint }) {
                                Text("Delete", color = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (deleteTarget != null) {
        ConfirmActionDialog(
            title = "Delete Activation Key",
            message = "Delete ${deleteTarget.orEmpty()} and its device records? Financial history is preserved.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                deleteTarget?.let(onDelete)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }

    if (actionTarget != null) {
        val (targetKey, action) = actionTarget!!
        AlertDialog(
            onDismissRequest = { actionTarget = null },
            containerColor = CharcoalSurface,
            title = {
                Text(
                    text = "${if (action == "UPGRADE") "Upgrade" else "Reset"} Key",
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(targetKey, color = CyanAccent, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = actionDays,
                        onValueChange = { actionDays = it },
                        label = { Text("Days (1–3650)") }
                    )
                    if (isSubadmin && onPreviewUpgradeOrReset != null) {
                        OutlinedButton(onClick = {
                            val d = actionDays.toIntOrNull() ?: 30
                            onPreviewUpgradeOrReset(targetKey, action, d)
                        }) {
                            Text("Preview Charge")
                        }
                        if (pricingPreview != null) {
                            Text(
                                text = "Plan: ${pricingPreview.planName}\nNew Price: $${pricingPreview.planPrice} | Prev Paid: $${pricingPreview.previouslyPaid}\nAdditional Charge: $${pricingPreview.additionalCharge}\nAvailable: $${pricingPreview.availableBalance}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (pricingPreview.sufficientBalance) SuccessGreen else DangerRed
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val d = actionDays.toIntOrNull() ?: 30
                        onUpgradeOrReset(targetKey, action, d)
                        actionTarget = null
                    },
                    enabled = !isSubadmin || (pricingPreview?.sufficientBalance == true)
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { actionTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
