package com.ultraloader.admin.ui.subadmin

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.data.models.SubadminDto
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.ui.components.ConfirmActionDialog
import com.ultraloader.admin.viewmodel.AdminViewModel

@Composable
fun SubadminsScreen(
    adminViewModel: AdminViewModel,
    onOpenSubadminTx: (subadminId: String) -> Unit,
    onBack: () -> Unit
) {
    val state by adminViewModel.state.collectAsState()
    var newUsername by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    var walletTarget by remember { mutableStateOf<Pair<SubadminDto, String>?>(null) }
    var walletAmount by remember { mutableStateOf("10") }
    var walletNote by remember { mutableStateOf("") }

    var resetPassTarget by remember { mutableStateOf<SubadminDto?>(null) }
    var resetPassValue by remember { mutableStateOf("") }

    var deleteTarget by remember { mutableStateOf<SubadminDto?>(null) }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = "Subadmin Management",
                canNavigateBack = true,
                onNavigateBack = onBack,
                actions = {
                    IconButton(onClick = { adminViewModel.loadAll() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh subadmins")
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
            if (!state.statusMessage.isNullOrBlank()) {
                item { Text(state.statusMessage.orEmpty(), color = SuccessGreen) }
            }
            if (!state.error.isNullOrBlank()) {
                item { Text(state.error.orEmpty(), color = DangerRed) }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Create Subadmin", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        OutlinedTextField(
                            value = newUsername,
                            onValueChange = { newUsername = it },
                            label = { Text("New Username") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("Password (8+ characters)") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                adminViewModel.createSubadmin(newUsername.trim(), newPassword)
                                newUsername = ""
                                newPassword = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Subadmin")
                        }
                    }
                }
            }

            items(state.subadmins, key = { it.id }) { s ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.username, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (s.active) "Active" else "Disabled",
                                color = if (s.active) SuccessGreen else DangerRed,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Text(
                            "Balance: $${s.balance} | Total Keys: ${s.totalKeys}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { walletTarget = s to "add"; walletAmount = "10"; walletNote = "" }) {
                                Text("Add $")
                            }
                            OutlinedButton(onClick = { walletTarget = s to "deduct"; walletAmount = "5"; walletNote = "" }) {
                                Text("Deduct")
                            }
                            OutlinedButton(onClick = { walletTarget = s to "reset"; walletAmount = "1"; walletNote = "" }) {
                                Text("Reset $")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { resetPassTarget = s; resetPassValue = "" }) {
                                Text("Reset Pass")
                            }
                            OutlinedButton(onClick = { adminViewModel.setSubadminStatus(s.id, !s.active) }) {
                                Text(if (s.active) "Disable" else "Enable")
                            }
                            OutlinedButton(onClick = { onOpenSubadminTx(s.id) }) {
                                Text("Wallet Tx")
                            }
                        }
                        OutlinedButton(onClick = { deleteTarget = s }) {
                            Text("Permanently Delete", color = DangerRed)
                        }
                    }
                }
            }
        }
    }

    if (walletTarget != null) {
        val (sub, opType) = walletTarget!!
        AlertDialog(
            onDismissRequest = { walletTarget = null },
            containerColor = CharcoalSurface,
            title = { Text("${opType.uppercase()} Balance — ${sub.username}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (opType != "reset") {
                        OutlinedTextField(
                            value = walletAmount,
                            onValueChange = { walletAmount = it },
                            label = { Text("Amount (USD)") }
                        )
                    }
                    OutlinedTextField(
                        value = walletNote,
                        onValueChange = { walletNote = it },
                        label = { Text("Note (optional)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = if (opType == "reset") 1 else (walletAmount.toIntOrNull() ?: 0)
                    if (amt >= 1) {
                        adminViewModel.updateSubadminBalance(sub.id, opType, amt, walletNote)
                        walletTarget = null
                    }
                }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { walletTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (resetPassTarget != null) {
        val sub = resetPassTarget!!
        AlertDialog(
            onDismissRequest = { resetPassTarget = null },
            containerColor = CharcoalSurface,
            title = { Text("Reset Password — ${sub.username}", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = resetPassValue,
                    onValueChange = { resetPassValue = it },
                    label = { Text("New Password (8+ chars)") },
                    visualTransformation = PasswordVisualTransformation()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (resetPassValue.length >= 8) {
                        adminViewModel.resetSubadminPassword(sub.id, resetPassValue)
                        resetPassTarget = null
                    }
                }) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { resetPassTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (deleteTarget != null) {
        val sub = deleteTarget!!
        ConfirmActionDialog(
            title = "Delete Subadmin",
            message = "Delete ${sub.username}? Their keys will be revoked; financial and key history retained.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                adminViewModel.deleteSubadmin(sub.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}
