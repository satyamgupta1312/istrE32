package com.istre3.app.ui.rider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.EarningsRepository
import com.istre3.app.domain.model.Earnings
import com.istre3.app.domain.model.EarningsHistory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EarningsState(
    val earnings: Earnings? = null,
    val history: List<EarningsHistory> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class EarningsViewModel @Inject constructor(
    private val repo: EarningsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EarningsState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val earnings = repo.getEarnings()
                val history = repo.getHistory()
                _state.value = EarningsState(earnings = earnings, history = history, isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }
}
