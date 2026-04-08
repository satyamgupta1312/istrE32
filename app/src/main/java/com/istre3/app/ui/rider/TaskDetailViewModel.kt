package com.istre3.app.ui.rider

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.istre3.app.data.repository.TaskExtras
import com.istre3.app.data.repository.TaskRepository
import com.istre3.app.domain.model.AssignmentStatus
import com.istre3.app.domain.model.AssignmentType
import com.istre3.app.domain.model.RiderTask
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class TaskDetailState(
    val task: RiderTask? = null,
    val isLoading: Boolean = true,
    val isActing: Boolean = false,
    val error: String? = null,
    val actionDone: Boolean = false,
    val scannedQr: String? = null,
    val photoPath: String? = null,
)

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val app: Application,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val taskId: String = savedStateHandle["taskId"] ?: ""
    private val _state = MutableStateFlow(TaskDetailState())
    val state = _state.asStateFlow()

    init { loadTask() }

    fun loadTask() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val task = taskRepo.getTask(taskId)
                _state.value = _state.value.copy(task = task, isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun accept() = act { taskRepo.acceptTask(taskId) }
    fun reject(reason: String?) = act { taskRepo.rejectTask(taskId, reason) }

    fun hubDrop(bagQrCode: String) = act {
        taskRepo.hubDrop(bagQrCode)
    }

    /** Get the rider's current GPS location. Returns null if permission denied or unavailable. */
    private suspend fun getCurrentLocation(): Pair<Double, Double>? {
        return try {
            if (ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
            ) return null

            val fusedClient = LocationServices.getFusedLocationProviderClient(app)
            val location = fusedClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token,
            ).await()
            if (location != null) Pair(location.latitude, location.longitude) else null
        } catch (_: Exception) {
            null
        }
    }

    fun updateStatus(status: AssignmentStatus) = act {
        // Upload photo to backend if exists
        var uploadedUrl = _state.value.photoPath
        val photoPath = _state.value.photoPath
        val orderId = _state.value.task?.orderId
        if (photoPath != null && orderId != null && !photoPath.startsWith("/api/")) {
            try {
                val photoType = if (_state.value.task?.type?.name == "PICKUP") "PICKUP_PROOF" else "DELIVERY_PROOF"
                uploadedUrl = taskRepo.uploadPhoto(photoPath, orderId, photoType)
            } catch (_: Exception) {
                // If upload fails, send local path as fallback
            }
        }

        // Get current location for ARRIVED status (geofence validation)
        var lat: Double? = null
        var lng: Double? = null
        if (status == AssignmentStatus.ARRIVED) {
            val location = getCurrentLocation()
            if (location != null) {
                lat = location.first
                lng = location.second
            }
        }

        val isPickup = _state.value.task?.type == AssignmentType.PICKUP
        taskRepo.updateTaskStatus(
            taskId, status,
            TaskExtras(
                bagQrCode = if (isPickup) _state.value.scannedQr else null,
                photoUrl = uploadedUrl,
                actualItemCount = if (isPickup) _state.value.task?.order?.itemCount else null,
                lat = lat,
                lng = lng,
            ),
        )
    }

    fun setScannedQr(qr: String) {
        _state.value = _state.value.copy(scannedQr = qr)
    }

    fun setPhotoPath(path: String) {
        _state.value = _state.value.copy(photoPath = path)
    }

    private fun act(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isActing = true, error = null)
            try {
                block()
                _state.value = _state.value.copy(isActing = false, actionDone = true)
                loadTask()
            } catch (e: Exception) {
                _state.value = _state.value.copy(isActing = false, error = e.message)
            }
        }
    }
}
