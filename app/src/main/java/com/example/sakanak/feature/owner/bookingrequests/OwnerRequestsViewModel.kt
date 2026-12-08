package com.example.sakanak.feature.owner.bookingrequests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OwnerRequestsViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(RequestFilterTab.PENDING)
    private val _uiState = MutableStateFlow(OwnerRequestsUiState(isLoading = true))
    val uiState: StateFlow<OwnerRequestsUiState> = _uiState.asStateFlow()

    init {
        loadRequests()
    }

    private fun loadRequests() {
        viewModelScope.launch {
            combine(
                repository.getBookingRequests(),
                _selectedFilter
            ) { requests, filter ->
                val filtered = when (filter) {
                    RequestFilterTab.PENDING -> requests.filter { it.status == BookingRequestStatus.PENDING }
                    RequestFilterTab.APPROVED -> requests.filter { it.status == BookingRequestStatus.APPROVED }
                    RequestFilterTab.REJECTED -> requests.filter { it.status == BookingRequestStatus.REJECTED }
                }
                Pair(requests, filtered)
            }.collect { (requests, filtered) ->
                _uiState.update { current ->
                    current.copy(
                        allRequests = requests,
                        filteredRequests = filtered,
                        selectedFilter = _selectedFilter.value,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setFilter(filter: RequestFilterTab) {
        _selectedFilter.value = filter
    }

    fun approveRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.approveBookingRequest(requestId)
            res.onSuccess {
                _uiState.update { it.copy(actionMessage = "Request approved! Contact info unlocked.") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to approve request") }
            }
        }
    }

    fun rejectRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.rejectBookingRequest(requestId)
            res.onSuccess {
                _uiState.update { it.copy(actionMessage = "Request rejected.") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to reject request") }
            }
        }
    }
}
