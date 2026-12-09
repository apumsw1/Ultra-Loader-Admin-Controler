package com.ultraloader.admin.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.SupervisedUserCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ultraloader.admin.theme.*

@Composable
fun RoleSelectionScreen(
    baseUrl: String,
    onSelectAdmin: () -> Unit,
    onSelectSubadmin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ULTRA LOADER",
            style = MaterialTheme.typography.headlineLarge,
            color = CyanAccent
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Select your management role to sign in",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(28.dp))

        RoleOptionCard(
            title = "ADMIN LOGIN",
            subtitle = "Full access to keys, devices, subadmins, pricing, updates & flash notices",
            icon = Icons.Default.AdminPanelSettings,
            accent = CyanAccent,
            onClick = onSelectAdmin
        )
        Spacer(modifier = Modifier.height(16.dp))
        RoleOptionCard(
            title = "SUB ADMIN LOGIN",
            subtitle = "Wallet-managed key generation, upgrades, resets & transaction history",
            icon = Icons.Default.SupervisedUserCircle,
            accent = IndigoAccent,
            onClick = onSelectSubadmin
        )

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "Backend: $baseUrl",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
