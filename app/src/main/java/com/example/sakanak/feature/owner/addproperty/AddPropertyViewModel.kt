package com.example.sakanak.feature.owner.addproperty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddPropertyViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPropertyUiState())
    val uiState: StateFlow<AddPropertyUiState> = _uiState.asStateFlow()

    fun updateTitle(title: String) {
        if (title.length <= 60) {
            _uiState.update { it.copy(formState = it.formState.copy(title = title)) }
        }
    }

    fun updatePropertyType(type: String) {
        _uiState.update { it.copy(formState = it.formState.copy(propertyType = type)) }
    }

    fun updatePrice(price: String) {
        _uiState.update { it.copy(formState = it.formState.copy(monthlyPriceEgp = price)) }
    }

    fun updateUniversity(university: String) {
        _uiState.update { it.copy(formState = it.formState.copy(universityProximity = university)) }
    }

    fun updateArea(area: String) {
        _uiState.update { it.copy(formState = it.formState.copy(areaDistrict = area)) }
    }

    fun submitProperty() {
        val form = _uiState.value.formState
        if (form.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a property title") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.addProperty(form)
            result.onSuccess { newId ->
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true, createdPropertyId = newId) }
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message ?: "Failed to add property") }
            }
        }
    }
}
