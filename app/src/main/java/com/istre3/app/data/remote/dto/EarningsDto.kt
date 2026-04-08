package com.istre3.app.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EarningsResponse(
    val type: String = "ATTENDANCE_SALARY",
    val monthlySalary: Double = 0.0,
    val workingDays: Int = 26,
    val perDayRate: Double = 0.0,
    val currentMonth: CurrentMonthResponse? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentMonthResponse(
    val month: Int = 0,
    val year: Int = 0,
    val amount: Double = 0.0,
    val daysPresent: Int = 0,
    val projectedSalary: Int = 0,
    val status: String = "PENDING",
    val tripsCompleted: Int = 0,
)

@JsonClass(generateAdapter = true)
data class EarningsHistoryResponse(
    val history: List<MonthEarningsResponse>,
    val totalEarned: Double = 0.0,
    val totalTrips: Int = 0,
)

@JsonClass(generateAdapter = true)
data class MonthEarningsResponse(
    val month: Int,
    val year: Int,
    val amount: Double = 0.0,
    val tripsCompleted: Int = 0,
    val daysPresent: Int = 0,
    val workingDays: Int = 26,
)

@JsonClass(generateAdapter = true)
data class UpdateProfileRequest(
    val vehicleType: String? = null,
    val vehicleNumber: String? = null,
    val bankAccountNo: String? = null,
    val bankIfsc: String? = null,
    val upiId: String? = null,
)
