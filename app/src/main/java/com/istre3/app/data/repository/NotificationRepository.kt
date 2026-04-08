package com.istre3.app.data.repository

import com.istre3.app.data.remote.ApiService
import com.istre3.app.data.remote.dto.FcmTokenRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val api: ApiService,
) {
    suspend fun getNotifications(skip: Int = 0, take: Int = 20) =
        api.getNotifications(skip, take)

    suspend fun markRead(id: String) = api.markRead(id)

    suspend fun markAllRead() = api.markAllRead()

    suspend fun updateFcmToken(token: String) = api.updateFcmToken(FcmTokenRequest(token))
}
