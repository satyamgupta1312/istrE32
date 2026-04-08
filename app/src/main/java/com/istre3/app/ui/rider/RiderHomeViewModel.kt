package com.istre3.app.ui.rider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.AuthRepository
import com.istre3.app.data.repository.TaskRepository
import com.istre3.app.domain.model.RiderTask
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RiderHomeState(
    val tasks: List<RiderTask> = emptyList(),
    val isOnline: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val userName: String = "",
    val isBatchPickupLoading: Boolean = false,
    val batchPickupError: String? = null,
    val batchPickupSuccess: Boolean = false,
    val isHubDropLoading: Boolean = false,
    val hubDropError: String? = null,
    val hubDropSuccess: Boolean = false,
)

@HiltViewModel
class RiderHomeViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val authRepo: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RiderHomeState())
    val state = _state.asStateFlow()

    init {
        // Observe cached tasks
        viewModelScope.launch {
            taskRepo.observeTasks().collect { tasks ->
                _state.value = _state.value.copy(tasks = tasks)
            }
        }
        // Set user info
        viewModelScope.launch {
            authRepo.currentUser.collect { user ->
                _state.value = _state.value.copy(
                    userName = user?.name ?: "",
                    isOnline = user?.riderProfile?.isOnline ?: false,
                )
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                taskRepo.refreshTasks()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
            _state.value = _state.value.copy(isLoading = false)
        }
    }

    fun toggleOnline() {
        val newOnline = !_state.value.isOnline
        viewModelScope.launch {
            try {
                taskRepo.setOnline(newOnline)
                _state.value = _state.value.copy(isOnline = newOnline)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun batchPickup(codes: List<String>) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isBatchPickupLoading = true,
                batchPickupError = null,
                batchPickupSuccess = false,
            )
            try {
                taskRepo.batchPickup(codes)
                _state.value = _state.value.copy(
                    isBatchPickupLoading = false,
                    batchPickupSuccess = true,
                )
                refresh()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isBatchPickupLoading = false,
                    batchPickupError = e.message,
                )
            }
        }
    }

    fun hubDropBatch(codes: List<String>) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isHubDropLoading = true, hubDropError = null, hubDropSuccess = false)
            try {
                taskRepo.hubDropBatch(codes)
                _state.value = _state.value.copy(isHubDropLoading = false, hubDropSuccess = true)
                refresh()
            } catch (e: Exception) {
                _state.value = _state.value.copy(isHubDropLoading = false, hubDropError = e.message)
            }
        }
    }

    fun clearHubDropResult() {
        _state.value = _state.value.copy(hubDropError = null, hubDropSuccess = false)
    }

    fun clearBatchPickupResult() {
        _state.value = _state.value.copy(
            batchPickupError = null,
            batchPickupSuccess = false,
        )
    }
}
