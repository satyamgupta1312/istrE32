package com.istre3.app.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class NotificationListResponse(
    val notifications: List<NotificationResponse>,
    val total: Int = 0,
    val unreadCount: Int = 0,
)

@JsonClass(generateAdapter = true)
data class NotificationResponse(
    val id: Int,
    val type: String = "",
    val title: String = "",
    val body: String = "",
    val isRead: Boolean = false,
    val createdAt: String = "",
)
