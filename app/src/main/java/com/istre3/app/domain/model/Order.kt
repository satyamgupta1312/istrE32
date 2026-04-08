package com.istre3.app.domain.model

data class Order(
    val id: String,
    val orderNumber: String = "",
    val status: OrderStatus = OrderStatus.CREATED,
    val itemCount: Int = 0,
    val consumer: Consumer? = null,
    val hubId: String? = null,
    val createdAt: String = "",
)

data class Earnings(
    val type: String = "ATTENDANCE_SALARY",
    val monthlySalary: Double = 0.0,
    val workingDays: Int = 26,
    val perDayRate: Double = 0.0,
    val currentMonth: CurrentMonthEarnings? = null,
)

data class CurrentMonthEarnings(
    val daysPresent: Int = 0,
    val projectedSalary: Int = 0,
    val status: String = "PENDING",
    val tripsCompleted: Int = 0,
)

data class EarningsHistory(
    val month: Int,
    val year: Int,
    val amount: Double = 0.0,
    val daysPresent: Int = 0,
    val workingDays: Int = 26,
    val status: String = "PENDING",
)

data class HubDashboard(
    val zoneA: Int = 0,
    val ironing: Int = 0,
    val zoneB: Int = 0,
    val dispatched: Int = 0,
    val totalStaff: Int = 0,
    val totalBags: Int = 0,
    val availableBags: Int = 0,
)

data class ZoneBag(
    val id: String,
    val qrCode: String = "",
    val orderId: String? = null,
    val orderNumber: String? = null,
    val status: String = "",
)
