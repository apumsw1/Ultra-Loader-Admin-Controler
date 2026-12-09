package com.ultraloader.admin.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.data.models.KeyTransactionDto
import com.ultraloader.admin.data.models.WalletTransactionDto
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar

@Composable
fun HistoryScreen(
    title: String,
    walletTransactions: List<WalletTransactionDto>,
    keyTransactions: List<KeyTransactionDto>,
    onBack: () -> Unit
) {
    var tab by remember { mutableStateOf("keys") }
    var search by remember { mutableStateOf("") }

    val filteredWallet = remember(walletTransactions, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) walletTransactions else walletTransactions.filter { t ->
            t.username.orEmpty().lowercase().contains(q) ||
                t.type.lowercase().contains(q) ||
                t.keyHint.orEmpty().lowercase().contains(q) ||
                t.note.orEmpty().lowercase().contains(q)
        }
    }

    val filteredKeys = remember(keyTransactions, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) keyTransactions else keyTransactions.filter { t ->
            t.keyHint.lowercase().contains(q) ||
                t.actionType.lowercase().contains(q) ||
                t.ownerName.orEmpty().lowercase().contains(q) ||
                t.note.orEmpty().lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(title = title, canNavigateBack = true, onNavigateBack = onBack)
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == "keys",
                        onClick = { tab = "keys" },
                        label = { Text("Key Transactions (${keyTransactions.size})") }
                    )
                    FilterChip(
                        selected = tab == "wallet",
                        onClick = { tab = "wallet" },
                        label = { Text("Wallet Ledger (${walletTransactions.size})") }
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search transactions") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (tab == "keys") {
                items(filteredKeys) { t ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, ElevatedBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${t.actionType} | ${t.keyHint}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                "Owner: ${t.ownerName ?: t.ownerId.orEmpty()} | Plan: ${t.planName} ($${t.planPrice})",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                "Prev Paid: $${t.previousPaidAmount} | Charged: $${t.chargedAmount} | Total: $${t.newTotalPaid}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanAccent
                            )
                            Text(
                                "Expiry: ${t.previousExpiresAt ?: "-"} -> ${t.newExpiresAt} | ${t.createdAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            if (!t.note.isNullOrBlank()) {
                                Text(t.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            } else {
                items(filteredWallet) { t ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, ElevatedBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${t.username ?: t.subadminId.orEmpty()} | ${t.type} | $${t.amount}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                "Balance: $${t.balanceBefore} -> $${t.balanceAfter}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyanAccent
                            )
                            Text(
                                "${t.createdAt}${t.keyHint?.let { " | Key: $it" } ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            if (!t.note.isNullOrBlank()) {
                                Text(t.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
