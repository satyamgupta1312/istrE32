package com.istre3.app.domain.model

data class RiderTask(
    val id: String,
    val orderId: String,
    val type: AssignmentType,
    val status: AssignmentStatus,
    val order: TaskOrder? = null,
    val createdAt: String = "",
)

data class TaskOrder(
    val id: String,
    val orderNumber: String = "",
    val itemCount: Int = 0,
    val consumer: Consumer? = null,
)

data class Consumer(
    val name: String,
    val phone: String = "",
    val address: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
)
