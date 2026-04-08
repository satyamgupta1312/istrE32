package com.istre3.app.data.repository

import com.istre3.app.data.local.dao.TaskDao
import com.istre3.app.data.local.entity.TaskEntity
import com.istre3.app.data.remote.ApiService
import com.istre3.app.data.remote.dto.*
import com.istre3.app.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val api: ApiService,
    private val taskDao: TaskDao,
) {
    fun observeTasks(): Flow<List<RiderTask>> =
        taskDao.getAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun refreshTasks() {
        val tasks = api.getRiderTasks()
        val entities = tasks.map { it.toEntity() }
        taskDao.upsertAll(entities)
        taskDao.deleteStale(entities.map { it.id })
    }

    suspend fun getTask(id: String): RiderTask {
        val response = api.getRiderTask(id)
        return response.toDomain()
    }

    suspend fun acceptTask(id: String) {
        api.acceptTask(id)
        refreshTasks()
    }

    suspend fun rejectTask(id: String, reason: String?) {
        api.rejectTask(id, RejectRequest(reason))
        refreshTasks()
    }

    suspend fun updateTaskStatus(id: String, status: AssignmentStatus, extras: TaskExtras? = null) {
        api.updateTaskStatus(
            id,
            UpdateTaskStatusRequest(
                status = status.name,
                bagQrCode = extras?.bagQrCode,
                actualItemCount = extras?.actualItemCount,
                photoUrl = extras?.photoUrl,
                failureReason = extras?.failureReason,
                lat = extras?.lat,
                lng = extras?.lng,
            ),
        )
        refreshTasks()
    }

    suspend fun setOnline(isOnline: Boolean) {
        api.setOnline(OnlineRequest(isOnline))
    }

    suspend fun scanBag(qrCode: String) = api.scanBag(BagScanRequest(qrCode))

    suspend fun hubDrop(bagQrCode: String) {
        api.hubDrop(BagScanRequest(bagQrCode))
        refreshTasks()
    }

    suspend fun hubDropBatch(bagQrCodes: List<String>) {
        api.hubDropBatch(BatchPickupRequest(bagQrCodes))
        refreshTasks()
    }

    suspend fun batchPickup(bagQrCodes: List<String>) {
        api.batchPickup(BatchPickupRequest(bagQrCodes))
        refreshTasks()
    }

    suspend fun uploadPhoto(filePath: String, orderId: String, type: String): String {
        val file = File(filePath)
        val requestFile = file.asRequestBody("image/jpeg".toMediaType())
        val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)
        val orderIdBody = orderId.toRequestBody("text/plain".toMediaType())
        val typeBody = type.toRequestBody("text/plain".toMediaType())
        api.uploadPhoto(filePart, orderIdBody, typeBody)
        return "/api/files/serve/${file.name}"
    }
}

data class TaskExtras(
    val bagQrCode: String? = null,
    val actualItemCount: Int? = null,
    val photoUrl: String? = null,
    val failureReason: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
)

private fun TaskResponse.toDomain() = RiderTask(
    id = id.toString(),
    orderId = orderId.toString(),
    type = try { AssignmentType.valueOf(type) } catch (_: Exception) { AssignmentType.PICKUP },
    status = try { AssignmentStatus.valueOf(status) } catch (_: Exception) { AssignmentStatus.ASSIGNED },
    order = order?.let {
        TaskOrder(
            id = it.id.toString(),
            orderNumber = it.orderNumber,
            itemCount = it.itemCount,
            consumer = it.consumer?.let { c ->
                Consumer(name = c.name, phone = c.phone, address = c.address, lat = c.lat, lng = c.lng)
            },
        )
    },
    createdAt = createdAt,
)

private fun TaskResponse.toEntity() = TaskEntity(
    id = id.toString(),
    orderId = orderId.toString(),
    type = type,
    status = status,
    consumerName = order?.consumer?.name ?: "",
    consumerPhone = order?.consumer?.phone ?: "",
    consumerAddress = order?.consumer?.address ?: "",
    consumerLat = order?.consumer?.lat,
    consumerLng = order?.consumer?.lng,
    itemCount = order?.itemCount ?: 0,
    createdAt = createdAt,
)

private fun TaskEntity.toDomain() = RiderTask(
    id = id,
    orderId = orderId,
    type = try { AssignmentType.valueOf(type) } catch (_: Exception) { AssignmentType.PICKUP },
    status = try { AssignmentStatus.valueOf(status) } catch (_: Exception) { AssignmentStatus.ASSIGNED },
    order = TaskOrder(
        id = orderId,
        itemCount = itemCount,
        consumer = Consumer(name = consumerName, phone = consumerPhone, address = consumerAddress, lat = consumerLat, lng = consumerLng),
    ),
    createdAt = createdAt,
)
