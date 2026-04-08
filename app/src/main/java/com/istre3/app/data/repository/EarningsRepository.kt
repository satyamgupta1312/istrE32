package com.istre3.app.data.repository

import com.istre3.app.data.remote.ApiService
import com.istre3.app.data.remote.dto.UpdateProfileRequest
import com.istre3.app.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EarningsRepository @Inject constructor(
    private val api: ApiService,
) {
    suspend fun getEarnings(): Earnings {
        val r = api.getEarnings()
        return Earnings(
            type = r.type,
            monthlySalary = r.monthlySalary,
            workingDays = r.workingDays,
            perDayRate = r.perDayRate,
            currentMonth = r.currentMonth?.let {
                CurrentMonthEarnings(
                    daysPresent = it.daysPresent,
                    projectedSalary = it.projectedSalary,
                    status = it.status,
                    tripsCompleted = it.tripsCompleted,
                )
            },
        )
    }

    suspend fun getHistory(): List<EarningsHistory> {
        val r = api.getEarningsHistory()
        return r.history.map {
            EarningsHistory(
                month = it.month,
                year = it.year,
                amount = it.amount,
                daysPresent = it.daysPresent,
                workingDays = it.workingDays,
            )
        }
    }

    suspend fun getRiderProfile() = api.getRiderProfile()

    suspend fun updateProfile(
        vehicleType: String? = null,
        vehicleNumber: String? = null,
        bankAccountNo: String? = null,
        bankIfsc: String? = null,
        upiId: String? = null,
    ) = api.updateRiderProfile(
        UpdateProfileRequest(vehicleType, vehicleNumber, bankAccountNo, bankIfsc, upiId),
    )
}
