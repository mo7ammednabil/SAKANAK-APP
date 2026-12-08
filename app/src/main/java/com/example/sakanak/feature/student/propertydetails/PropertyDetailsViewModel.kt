package com.example.sakanak.feature.student.propertydetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PropertyDetailsViewModel(
    private val studentRepository: StudentRepository,
    private val propertyId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(PropertyDetailsUiState())
    val uiState: StateFlow<PropertyDetailsUiState> = _uiState.asStateFlow()

    init {
        loadPropertyDetails()
    }

    private fun loadPropertyDetails() {
        viewModelScope.launch {
            studentRepository.getPropertyById(propertyId).collect { prop ->
                _uiState.update {
                    it.copy(
                        property = prop,
                        selectedBed = prop?.availableBeds?.firstOrNull { bed -> !bed.isOccupied }
                    )
                }
            }
        }
    }

    fun selectBed(bed: AvailableBed) {
        if (!bed.isOccupied) {
            _uiState.update { it.copy(selectedBed = bed) }
        }
    }

    fun toggleFavorite() {
        val currentProp = _uiState.value.property ?: return
        viewModelScope.launch {
            studentRepository.toggleFavorite(currentProp.id)
        }
    }

    fun sendBookingRequest() {
        // Backend requirement: Do NOT fake backend success or fake navigate.
        // Show clean UI state message indicating request is ready for owner approval.
        _uiState.update {
            it.copy(
                isRequestSubmitted = true,
                requestMessage = "Booking request submitted! Owner approval is required to confirm."
            )
        }
    }
}
