package com.ultraloader.admin.ui.pricing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.theme.*
import com.ultraloader.admin.ui.components.AppTopBar
import com.ultraloader.admin.viewmodel.AdminViewModel

@Composable
fun PricingScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val state by adminViewModel.state.collectAsState()

    var newPlanName by remember { mutableStateOf("") }
    var newPlanDays by remember { mutableStateOf("") }
    var newPlanPrice by remember { mutableStateOf("") }

    var selectedSubadminId by remember(state.subadmins) {
        mutableStateOf(state.subadmins.firstOrNull()?.id.orEmpty())
    }
    var selectedPlanId by remember(state.plans) {
        mutableStateOf(state.plans.firstOrNull()?.id.orEmpty())
    }
    var customRatePrice by remember { mutableStateOf("") }
    var customRateActive by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = DeepNavyBg,
        topBar = {
            AppTopBar(
                title = "Price Management Dashboard",
                canNavigateBack = true,
                onNavigateBack = onBack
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
                Text("Global Pricing Plans", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }

            items(state.plans, key = { it.id }) { plan ->
                var editName by remember(plan.id, plan.name) { mutableStateOf(plan.name) }
                var editDays by remember(plan.id, plan.durationDays) { mutableStateOf(plan.durationDays.toString()) }
                var editPrice by remember(plan.id, plan.price) { mutableStateOf(plan.price.toString()) }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Plan Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editDays,
                                onValueChange = { editDays = it },
                                label = { Text("Days") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = editPrice,
                                onValueChange = { editPrice = it },
                                label = { Text("Price ($)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                adminViewModel.savePlan(
                                    id = plan.id,
                                    name = editName.trim(),
                                    durationDays = editDays.toIntOrNull() ?: plan.durationDays,
                                    price = editPrice.toDoubleOrNull() ?: plan.price,
                                    active = plan.active
                                )
                            }) {
                                Text("Save")
                            }
                            Button(
                                onClick = { adminViewModel.setPlanStatus(plan.id, !plan.active) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (plan.active) DangerRed else SuccessGreen
                                )
                            ) {
                                Text(if (plan.active) "Disable" else "Enable")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Add Custom Duration Plan", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        OutlinedTextField(
                            value = newPlanName,
                            onValueChange = { newPlanName = it },
                            label = { Text("Plan Name (e.g. 60 Days VIP)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newPlanDays,
                                onValueChange = { newPlanDays = it },
                                label = { Text("Duration (Days)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newPlanPrice,
                                onValueChange = { newPlanPrice = it },
                                label = { Text("Price ($)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                val d = newPlanDays.toIntOrNull() ?: 0
                                val p = newPlanPrice.toDoubleOrNull() ?: -1.0
                                if (newPlanName.isNotBlank() && d >= 1 && p >= 0) {
                                    adminViewModel.savePlan(null, newPlanName.trim(), d, p, true)
                                    newPlanName = ""
                                    newPlanDays = ""
                                    newPlanPrice = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add Custom Plan")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Subadmin Custom Pricing Rates", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Select Subadmin:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        state.subadmins.forEach { s ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedSubadminId == s.id, onClick = { selectedSubadminId = s.id })
                                Text("${s.username} ($${s.balance})", color = TextPrimary)
                            }
                        }
                        Text("Select Plan:", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        state.plans.forEach { p ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedPlanId == p.id, onClick = { selectedPlanId = p.id })
                                Text("${p.name} ($${p.price})", color = TextPrimary)
                            }
                        }
                        OutlinedTextField(
                            value = customRatePrice,
                            onValueChange = { customRatePrice = it },
                            label = { Text("Custom Price ($)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = customRateActive, onCheckedChange = { customRateActive = it })
                            Text("Plan Enabled for Selected Subadmin", color = TextSecondary)
                        }
                        Button(
                            onClick = {
                                val price = customRatePrice.toDoubleOrNull()
                                if (selectedSubadminId.isNotBlank() && selectedPlanId.isNotBlank() && price != null) {
                                    adminViewModel.saveSubadminRate(
                                        selectedSubadminId,
                                        selectedPlanId,
                                        price,
                                        customRateActive,
                                        null
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Subadmin Rate")
                        }
                    }
                }
            }

            items(state.subadminRates) { rate ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, ElevatedBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Subadmin: ${rate.subadminUsername ?: rate.subadminId} | Plan: ${rate.planName ?: rate.planId}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Text(
                            "Custom Price: $${rate.price} | Status: ${if (rate.active) "Enabled" else "Disabled"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanAccent
                        )
                        Button(
                            onClick = {
                                adminViewModel.saveSubadminRate(rate.subadminId, rate.planId, null, null, true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                        ) {
                            Text("Reset to Global")
                        }
                    }
                }
            }
        }
    }
}
