package com.example.sakanak.feature.owner.addproperty

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.common.ImageUtils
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
            _uiState.update { it.copy(formState = it.formState.copy(title = title), errorMessage = null) }
        }
    }

    fun updateDescription(description: String) {
        if (description.length <= 500) {
            _uiState.update { it.copy(formState = it.formState.copy(description = description), errorMessage = null) }
        }
    }

    fun updatePropertyType(type: String) {
        _uiState.update { it.copy(formState = it.formState.copy(propertyType = type), errorMessage = null) }
    }

    fun updatePrice(price: String) {
        val digitsOnly = price.filter { it.isDigit() }
        _uiState.update { it.copy(formState = it.formState.copy(monthlyPriceEgp = digitsOnly), errorMessage = null) }
    }

    fun updateUniversity(university: String) {
        _uiState.update { it.copy(formState = it.formState.copy(universityProximity = university), errorMessage = null) }
    }

    fun updateArea(area: String) {
        _uiState.update { it.copy(formState = it.formState.copy(areaDistrict = area), errorMessage = null) }
    }

    fun updateAddress(address: String) {
        _uiState.update { it.copy(formState = it.formState.copy(address = address), errorMessage = null) }
    }

    fun updateGovernorate(governorate: String) {
        _uiState.update { it.copy(formState = it.formState.copy(governorate = governorate), errorMessage = null) }
    }

    fun updateCity(city: String) {
        _uiState.update { it.copy(formState = it.formState.copy(city = city), errorMessage = null) }
    }

    fun updateBedroomsCount(count: Int) {
        val clamped = count.coerceIn(1, 20)
        _uiState.update {
            val adjustedBeds = it.formState.totalBedsCount.coerceAtLeast(clamped)
            it.copy(
                formState = it.formState.copy(bedroomsCount = clamped, totalBedsCount = adjustedBeds),
                errorMessage = null
            )
        }
    }

    fun updateTotalBedsCount(count: Int) {
        val clamped = count.coerceIn(1, 40)
        _uiState.update { it.copy(formState = it.formState.copy(totalBedsCount = clamped), errorMessage = null) }
    }

    fun updateBathroomsCount(count: Int) {
        val clamped = count.coerceIn(1, 10)
        _uiState.update { it.copy(formState = it.formState.copy(bathroomsCount = clamped), errorMessage = null) }
    }

    fun toggleFurnished() {
        _uiState.update { it.copy(formState = it.formState.copy(isFurnished = !it.formState.isFurnished)) }
    }

    fun toggleAmenity(amenity: String) {
        _uiState.update { state ->
            val current = state.formState.amenities.toMutableList()
            if (current.contains(amenity)) {
                current.remove(amenity)
            } else {
                current.add(amenity)
            }
            state.copy(
                formState = state.formState.copy(
                    amenities = current,
                    hasAc = current.any { it.equals("AC", ignoreCase = true) },
                    hasWifi = current.any { it.equals("Wi-Fi", ignoreCase = true) }
                ),
                errorMessage = null
            )
        }
    }

    fun toggleHouseRule(rule: String) {
        _uiState.update { state ->
            val current = state.formState.houseRules.toMutableList()
            if (current.contains(rule)) {
                current.remove(rule)
            } else {
                current.add(rule)
            }
            state.copy(formState = state.formState.copy(houseRules = current), errorMessage = null)
        }
    }

    fun addCustomHouseRule(rule: String) {
        val trimmed = rule.trim()
        if (trimmed.isNotEmpty()) {
            _uiState.update { state ->
                val current = state.formState.houseRules
                if (current.contains(trimmed)) state
                else state.copy(formState = state.formState.copy(houseRules = current + trimmed), errorMessage = null)
            }
        }
    }

    fun toggleImageUrl(url: String) {
        _uiState.update { state ->
            val current = state.formState.imageUrls.toMutableList()
            if (current.contains(url)) {
                current.remove(url)
            } else {
                current.add(url)
            }
            state.copy(formState = state.formState.copy(imageUrls = current), errorMessage = null)
        }
    }

    fun updateLiveLocation(latitude: Double, longitude: Double, address: String) {
        _uiState.update { state ->
            state.copy(
                formState = state.formState.copy(
                    latitude = latitude,
                    longitude = longitude,
                    liveLocationAddress = address
                ),
                errorMessage = null
            )
        }
    }

    fun setLocationServicesEnabled(isEnabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                formState = state.formState.copy(isLocationServicesEnabled = isEnabled)
            )
        }
    }

    fun addUploadedPhotos(urisOrUrls: List<String>) {
        _uiState.update { state ->
            val current = state.formState.imageUrls.toMutableList()
            urisOrUrls.forEach { item ->
                if (!current.contains(item)) {
                    current.add(item)
                }
            }
            state.copy(formState = state.formState.copy(imageUrls = current), errorMessage = null)
        }
    }

    fun nextStep() {
        val currentStep = _uiState.value.formState.currentStep
        val validationError = validateStep(currentStep)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }
        if (currentStep < TOTAL_STEPS) {
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(currentStep = currentStep + 1),
                    errorMessage = null
                )
            }
        }
    }

    fun previousStep() {
        val currentStep = _uiState.value.formState.currentStep
        if (currentStep > 1) {
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(currentStep = currentStep - 1),
                    errorMessage = null
                )
            }
        }
    }

    fun goToStep(step: Int) {
        val currentStep = _uiState.value.formState.currentStep
        if (step in 1..TOTAL_STEPS && step <= currentStep) {
            _uiState.update {
                it.copy(formState = it.formState.copy(currentStep = step), errorMessage = null)
            }
        }
    }

    fun submitProperty(context: Context? = null) {
        for (step in 1..TOTAL_STEPS) {
            val error = validateStep(step)
            if (error != null) {
                _uiState.update { it.copy(errorMessage = error) }
                return
            }
        }

        val form = _uiState.value.formState
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val photoParts = context?.let { ctx ->
                form.imageUrls.mapNotNull { uriStr ->
                    try {
                        val uri = Uri.parse(uriStr)
                        ImageUtils.createMultipartBodyPart(ctx, uri, "attachment")
                    } catch (_: Exception) {
                        null
                    }
                }
            } ?: emptyList()

            val result = repository.addProperty(form, photoParts)
            result.onSuccess { newId ->
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true, createdPropertyId = newId) }
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message ?: "Failed to add property") }
            }
        }
    }

    private fun validateStep(step: Int): String? {
        val form = _uiState.value.formState
        return when (step) {
            1 -> {
                val price = form.monthlyPriceEgp.toIntOrNull()
                when {
                    form.title.isBlank() -> "Please enter a property title"
                    price == null || price <= 0 -> "Please enter a valid monthly price greater than 0"
                    else -> null
                }
            }
            2 -> when {
                form.universityProximity.isBlank() -> "Please specify nearby university"
                form.areaDistrict.isBlank() -> "Please enter the area or district"
                form.address.isBlank() -> "Please enter the street address"
                else -> null
            }
            3 -> when {
                form.bedroomsCount < 1 -> "Property must have at least 1 bedroom"
                form.totalBedsCount < 1 -> "Property must have at least 1 bed"
                form.bathroomsCount < 1 -> "Property must have at least 1 bathroom"
                else -> null
            }
            4 -> if (form.amenities.isEmpty()) "Please select at least 1 amenity" else null
            else -> null
        }
    }

    companion object {
        const val TOTAL_STEPS = 6
    }
}
