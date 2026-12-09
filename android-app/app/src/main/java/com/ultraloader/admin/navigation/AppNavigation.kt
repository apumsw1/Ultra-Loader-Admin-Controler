package com.ultraloader.admin.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ultraloader.admin.security.UserRole
import com.ultraloader.admin.ui.activation.ActivationKeysScreen
import com.ultraloader.admin.ui.dashboard.AdminDashboardScreen
import com.ultraloader.admin.ui.dashboard.SubadminDashboardScreen
import com.ultraloader.admin.ui.devices.DevicesScreen
import com.ultraloader.admin.ui.flashmessage.FlashMessageScreen
import com.ultraloader.admin.ui.history.HistoryScreen
import com.ultraloader.admin.ui.login.AdminLoginScreen
import com.ultraloader.admin.ui.login.RoleSelectionScreen
import com.ultraloader.admin.ui.login.SubadminLoginScreen
import com.ultraloader.admin.ui.pricing.PricingScreen
import com.ultraloader.admin.ui.settings.SettingsScreen
import com.ultraloader.admin.ui.splash.SplashScreen
import com.ultraloader.admin.ui.subadmin.SubadminsScreen
import com.ultraloader.admin.ui.updates.AppUpdateScreen
import com.ultraloader.admin.viewmodel.AdminViewModel
import com.ultraloader.admin.viewmodel.AuthViewModel
import com.ultraloader.admin.viewmodel.SubadminViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel,
    subadminViewModel: SubadminViewModel
) {
    val navController = rememberNavController()
    val session by authViewModel.session.collectAsState()

    val logoutToRoleSelection: () -> Unit = {
        authViewModel.logout()
        navController.navigate(ScreenRoutes.ROLE_SELECTION) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.SPLASH
    ) {
        composable(ScreenRoutes.SPLASH) {
            SplashScreen(
                onFinished = {
                    val nextRoute = when {
                        session.isAuthenticated && session.role == UserRole.ADMIN ->
                            ScreenRoutes.ADMIN_DASHBOARD
                        session.isAuthenticated && session.role == UserRole.SUBADMIN ->
                            ScreenRoutes.SUBADMIN_DASHBOARD
                        else -> ScreenRoutes.ROLE_SELECTION
                    }
                    navController.navigate(nextRoute) {
                        popUpTo(ScreenRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoutes.ROLE_SELECTION) {
            RoleSelectionScreen(
                baseUrl = session.baseUrl,
                onSelectAdmin = { navController.navigate(ScreenRoutes.ADMIN_LOGIN) },
                onSelectSubadmin = { navController.navigate(ScreenRoutes.SUBADMIN_LOGIN) }
            )
        }

        composable(ScreenRoutes.ADMIN_LOGIN) {
            AdminLoginScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLoginSuccess = {
                    navController.navigate(ScreenRoutes.ADMIN_DASHBOARD) {
                        popUpTo(ScreenRoutes.ROLE_SELECTION) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoutes.SUBADMIN_LOGIN) {
            SubadminLoginScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLoginSuccess = {
                    navController.navigate(ScreenRoutes.SUBADMIN_DASHBOARD) {
                        popUpTo(ScreenRoutes.ROLE_SELECTION) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoutes.ADMIN_DASHBOARD) {
            AdminDashboardScreen(
                adminViewModel = adminViewModel,
                onOpenKeys = { navController.navigate(ScreenRoutes.ADMIN_KEYS) },
                onOpenDevices = { navController.navigate(ScreenRoutes.ADMIN_DEVICES) },
                onOpenSubadmins = { navController.navigate(ScreenRoutes.ADMIN_SUBADMINS) },
                onOpenPricing = { navController.navigate(ScreenRoutes.ADMIN_PRICING) },
                onOpenHistory = { navController.navigate(ScreenRoutes.ADMIN_HISTORY) },
                onOpenUpdates = { navController.navigate(ScreenRoutes.ADMIN_UPDATES) },
                onOpenFlash = { navController.navigate(ScreenRoutes.ADMIN_FLASH) },
                onOpenSettings = { navController.navigate(ScreenRoutes.SETTINGS) },
                onLogout = logoutToRoleSelection
            )
        }

        composable(ScreenRoutes.ADMIN_KEYS) {
            val state by adminViewModel.state.collectAsState()
            ActivationKeysScreen(
                title = "Activation Key Management",
                isSubadmin = false,
                keys = state.keys,
                plans = state.plans,
                generatedOutput = state.generatedKeyOutput,
                statusMessage = state.statusMessage,
                errorMessage = state.error,
                onRefresh = { adminViewModel.loadAll(onUnauthorized = logoutToRoleSelection) },
                onBack = {
                    adminViewModel.clearMessages()
                    navController.popBackStack()
                },
                onGeneratePlanKey = { planId, limit, suffix ->
                    adminViewModel.generateKey(planId = planId, maxDevices = limit, customSuffix = suffix)
                },
                onGenerateDurationKey = { mins, limit, suffix ->
                    adminViewModel.generateKey(durationMinutes = mins, maxDevices = limit, customSuffix = suffix)
                },
                onGenerateExpiryKey = { expiry, limit, suffix ->
                    adminViewModel.generateKey(expiresAt = expiry, maxDevices = limit, customSuffix = suffix)
                },
                onSetStatus = { key, revoked -> adminViewModel.setKeyStatus(key, revoked) },
                onDelete = { key -> adminViewModel.deleteKey(key) },
                onUpgradeOrReset = { key, action, days -> adminViewModel.upgradeOrResetKey(key, action, days) }
            )
        }

        composable(ScreenRoutes.ADMIN_DEVICES) {
            DevicesScreen(
                adminViewModel = adminViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.ADMIN_SUBADMINS) {
            SubadminsScreen(
                adminViewModel = adminViewModel,
                onOpenSubadminTx = { subId ->
                    adminViewModel.filterWalletTransactionsBySubadmin(subId)
                    navController.navigate(ScreenRoutes.ADMIN_HISTORY)
                },
                onBack = {
                    adminViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoutes.ADMIN_PRICING) {
            PricingScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    adminViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoutes.ADMIN_HISTORY) {
            val state by adminViewModel.state.collectAsState()
            HistoryScreen(
                title = "Wallet & Key Transaction History",
                walletTransactions = state.walletTransactions,
                keyTransactions = state.keyTransactions,
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.ADMIN_UPDATES) {
            AppUpdateScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    adminViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoutes.ADMIN_FLASH) {
            FlashMessageScreen(
                adminViewModel = adminViewModel,
                onBack = {
                    adminViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoutes.SUBADMIN_DASHBOARD) {
            SubadminDashboardScreen(
                subadminViewModel = subadminViewModel,
                onOpenMyKeys = { navController.navigate(ScreenRoutes.SUBADMIN_KEYS) },
                onOpenHistory = { navController.navigate(ScreenRoutes.SUBADMIN_HISTORY) },
                onOpenSettings = { navController.navigate(ScreenRoutes.SETTINGS) },
                onLogout = logoutToRoleSelection
            )
        }

        composable(ScreenRoutes.SUBADMIN_KEYS) {
            val state by subadminViewModel.state.collectAsState()
            ActivationKeysScreen(
                title = "My Activation Keys",
                isSubadmin = true,
                keys = state.keys,
                plans = state.plans,
                generatedOutput = state.generatedKeyOutput,
                statusMessage = state.statusMessage,
                errorMessage = state.error,
                pricingPreview = state.pricingPreview,
                onRefresh = { subadminViewModel.loadAll(onUnauthorized = logoutToRoleSelection) },
                onBack = {
                    subadminViewModel.clearMessages()
                    navController.popBackStack()
                },
                onGeneratePlanKey = { planId, _, suffix ->
                    subadminViewModel.generateKey(planId = planId, customSuffix = suffix)
                },
                onGenerateDurationKey = { mins, _, suffix ->
                    subadminViewModel.generateKey(durationMinutes = mins, customSuffix = suffix)
                },
                onGenerateExpiryKey = { expiry, _, suffix ->
                    subadminViewModel.generateKey(expiresAt = expiry, customSuffix = suffix)
                },
                onSetStatus = { key, revoked -> subadminViewModel.setKeyStatus(key, revoked) },
                onDelete = { key -> subadminViewModel.deleteKey(key) },
                onPreviewUpgradeOrReset = { key, action, days ->
                    subadminViewModel.previewPricing(key, action, days)
                },
                onClearPreview = { subadminViewModel.clearPreview() },
                onUpgradeOrReset = { key, action, days ->
                    subadminViewModel.upgradeOrResetKey(key, action, days)
                }
            )
        }

        composable(ScreenRoutes.SUBADMIN_HISTORY) {
            val state by subadminViewModel.state.collectAsState()
            HistoryScreen(
                title = "My Financial & Key History",
                walletTransactions = state.walletTransactions,
                keyTransactions = state.keyTransactions,
                onBack = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.SETTINGS) {
            SettingsScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onLogout = logoutToRoleSelection
            )
        }
    }
}
