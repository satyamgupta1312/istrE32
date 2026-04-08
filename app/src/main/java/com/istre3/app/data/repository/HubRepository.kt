package com.istre3.app.data.repository

import com.istre3.app.data.remote.ApiService
import com.istre3.app.data.remote.dto.*
import com.istre3.app.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HubRepository @Inject constructor(
    private val api: ApiService,
) {
    suspend fun getDashboard(hubId: String? = null): HubDashboard {
        val r = api.getHubDashboard(hubId)
        return HubDashboard(
            zoneA = r.zoneA,
            ironing = r.ironing,
            zoneB = r.zoneB,
            dispatched = r.dispatched,
            totalStaff = r.totalStaff,
            totalBags = r.totalBags,
            availableBags = r.availableBags,
        )
    }

    suspend fun getOrders(hubId: String? = null, status: String? = null, page: Int = 1) =
        api.getHubOrders(hubId, status, page)

    suspend fun getZoneA(hubId: String? = null): List<ZoneBag> =
        api.getZoneA(hubId).map {
            ZoneBag(
                id = it.id.toString(),
                qrCode = it.qrCode,
                orderId = it.currentOrderId?.toString(),
                orderNumber = it.currentOrder?.orderNumber,
                status = it.status,
            )
        }

    suspend fun getZoneB(hubId: String? = null): List<ZoneBag> =
        api.getZoneB(hubId).map {
            ZoneBag(
                id = it.id.toString(),
                qrCode = it.qrCode,
                orderId = it.currentOrderId?.toString(),
                orderNumber = it.currentOrder?.orderNumber,
                status = it.status,
            )
        }

    suspend fun checkIn(photoUrl: String, lat: Double, lng: Double) =
        api.hubCheckIn(CheckInRequest(photoUrl, lat, lng))

    suspend fun getStaff(hubId: String? = null) = api.getHubStaff(hubId)

    suspend fun scanBag(qrCode: String) = api.hubScanBag(BagScanRequest(qrCode))

    suspend fun updateItemStatus(orderId: String, itemId: String, status: String) {
        api.updateItemStatus(orderId, itemId, UpdateItemStatusRequest(status))
    }

    suspend fun submitOrder(orderId: String) {
        api.submitOrder(orderId)
    }

    suspend fun updateItemStatusWithNote(orderId: String, itemId: String, status: String, note: String) {
        api.updateItemStatus(orderId, itemId, UpdateItemStatusRequest(status, damageNote = note))
    }
}
