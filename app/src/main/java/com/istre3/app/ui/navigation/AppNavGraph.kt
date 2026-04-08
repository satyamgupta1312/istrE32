package com.istre3.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.istre3.app.ui.auth.LoginScreen
import com.istre3.app.ui.rider.*
import com.istre3.app.ui.hub.*
import com.istre3.app.ui.common.DailyCheckInScreen
import com.istre3.app.ui.common.NotificationsScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String,
) {
    NavHost(navController = navController, startDestination = startDestination) {

        // Auth
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    // After login, always go to DailyCheckIn first
                    navController.navigate(Screen.DailyCheckIn.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }

        // Daily Check-in (mandatory selfie attendance)
        composable(Screen.DailyCheckIn.route) {
            DailyCheckInScreen(
                onCheckInComplete = { role ->
                    val dest = if (role == "HUB_STAFF") Screen.HubDashboard.route else Screen.RiderHome.route
                    navController.navigate(dest) {
                        popUpTo(Screen.DailyCheckIn.route) { inclusive = true }
                    }
                },
            )
        }

        // ── Rider ───────────────────────────────────
        composable(Screen.RiderHome.route) {
            RiderHomeScreen(
                onTaskClick = { taskId -> navController.navigate(Screen.RiderTaskDetail.create(taskId)) },
                onNavigate = { route -> navController.navigate(route) },
            )
        }

        composable(
            Screen.RiderTaskDetail.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: return@composable
            // Listen for scanned QR result from ScannerScreen
            val scannedQr = backStackEntry.savedStateHandle.get<String>("scannedQr")
            TaskDetailScreen(
                taskId = taskId,
                scannedQr = scannedQr,
                onBack = { navController.popBackStack() },
                onScanQr = { navController.navigate(Screen.RiderScanner.create(scanOnly = false)) },
                onScanQrOnly = { navController.navigate(Screen.RiderScanner.create(scanOnly = true)) },
            )
        }

        composable(
            Screen.RiderScanner.route,
            arguments = listOf(navArgument("scanOnly") { type = NavType.BoolType; defaultValue = false }),
        ) {
            ScannerScreen(
                onBack = { navController.popBackStack() },
                onQrScanned = { qrCode ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("scannedQr", qrCode)
                    navController.popBackStack()
                },
            )
        }

        composable(Screen.RiderEarnings.route) {
            EarningsScreen()
        }

        composable(Screen.RiderProfile.route) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // ── Hub Staff ───────────────────────────────
        composable(Screen.HubDashboard.route) {
            HubDashboardScreen(
                onNavigate = { route -> navController.navigate(route) },
            )
        }

        composable(Screen.HubOrders.route) {
            HubOrdersScreen()
        }

        composable(Screen.HubCheckIn.route) {
            CheckInScreen(onBack = { navController.popBackStack() })
        }

        composable(
            Screen.HubZone.route,
            arguments = listOf(navArgument("type") { type = NavType.StringType }),
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "a"
            ZoneScreen(zoneType = type)
        }

        composable(Screen.HubProfile.route) {
            com.istre3.app.ui.hub.HubProfileScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // ── Common ──────────────────────────────────
        composable(Screen.Notifications.route) {
            NotificationsScreen()
        }
    }
}
