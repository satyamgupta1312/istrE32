package com.istre3.app.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")

    // Rider
    data object RiderHome : Screen("rider_home")
    data object RiderTaskDetail : Screen("rider_task/{taskId}") {
        fun create(taskId: String) = "rider_task/$taskId"
    }
    data object RiderScanner : Screen("rider_scanner?scanOnly={scanOnly}") {
        fun create(scanOnly: Boolean = false) = "rider_scanner?scanOnly=$scanOnly"
    }
    data object RiderEarnings : Screen("rider_earnings")
    data object RiderProfile : Screen("rider_profile")

    // Hub Staff
    data object HubDashboard : Screen("hub_dashboard")
    data object HubOrders : Screen("hub_orders")
    data object HubCheckIn : Screen("hub_checkin")
    data object HubZone : Screen("hub_zone/{type}") {
        fun create(type: String) = "hub_zone/$type"
    }
    data object HubProfile : Screen("hub_profile")

    // Common
    data object DailyCheckIn : Screen("daily_checkin")
    data object Notifications : Screen("notifications")
}
