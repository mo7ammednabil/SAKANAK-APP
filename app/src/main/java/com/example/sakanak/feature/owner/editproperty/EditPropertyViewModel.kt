package com.example.sakanak.feature.owner.editproperty

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.common.ImageUtils
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditPropertyUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val originalProperty: OwnerProperty? = null,
    val title: String = "",
    val description: String = "",
    val monthlyPriceEgp: String = "",
    val university: String = "",
    val area: String = "",
    val address: String = "",
    val amenities: List<String> = emptyList(),
    val houseRules: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class EditPropertyViewModel(
    private val repository: OwnerRepository,
    private val propertyId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditPropertyUiState())
    val uiState: StateFlow<EditPropertyUiState> = _uiState.asStateFlow()

    init {
        loadProperty()
    }

    private fun loadProperty() {
        viewModelScope.launch {
            val prop = repository.getPropertyDetails(propertyId).firstOrNull()
            if (prop == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Property not found") }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        originalProperty = prop,
                        title = prop.title,
                        description = prop.description,
                        monthlyPriceEgp = prop.priceEgp.toString(),
                        university = prop.university,
                        area = prop.area,
                        address = prop.address,
                        amenities = prop.amenities,
                        houseRules = prop.houseRules,
                        images = prop.images
                    )
                }
            }
        }
    }

    fun updateTitle(value: String) {
        if (value.length <= 60) _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun updateDescription(value: String) {
        if (value.length <= 500) _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun updatePrice(value: String) {
        _uiState.update { it.copy(monthlyPriceEgp = value.filter { c -> c.isDigit() }, errorMessage = null) }
    }

    fun updateUniversity(value: String) {
        _uiState.update { it.copy(university = value, errorMessage = null) }
    }

    fun updateArea(value: String) {
        _uiState.update { it.copy(area = value, errorMessage = null) }
    }

    fun updateAddress(value: String) {
        _uiState.update { it.copy(address = value, errorMessage = null) }
    }

    fun toggleAmenity(amenity: String) {
        _uiState.update { state ->
            val updated = state.amenities.toMutableList()
            if (updated.contains(amenity)) updated.remove(amenity) else updated.add(amenity)
            state.copy(amenities = updated, errorMessage = null)
        }
    }

    fun addImages(uris: List<String>) {
        _uiState.update { state ->
            val updated = (state.images + uris).distinct()
            state.copy(images = updated, errorMessage = null)
        }
    }

    fun removeImage(url: String) {
        _uiState.update { state ->
            state.copy(images = state.images - url, errorMessage = null)
        }
    }

    fun saveChanges(context: Context? = null) {
        val state = _uiState.value
        val original = state.originalProperty ?: return
        val price = state.monthlyPriceEgp.toIntOrNull()
        when {
            state.title.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Property title is required") }
                return
            }
            price == null || price <= 0 -> {
                _uiState.update { it.copy(errorMessage = "Monthly price must be greater than zero") }
                return
            }
            state.area.isBlank() || state.address.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Area and address are required") }
                return
            }
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            // 1. Delete removed photos from backend
            val deletedImageUrls = original.images.filter { !state.images.contains(it) }
            val deletedKeys = deletedImageUrls.mapNotNull { extractImageKey(it) }.filter { it.isNotBlank() }
            if (deletedKeys.isNotEmpty()) {
                repository.deletePropertyPhotos(propertyId, deletedKeys)
            }

            // 2. Upload newly added local photos to backend
            val newLocalUris = state.images.filter { it.startsWith("content://") || it.startsWith("file://") }
            if (context != null && newLocalUris.isNotEmpty()) {
                val photoParts = newLocalUris.mapNotNull { uriStr ->
                    try {
                        val uri = Uri.parse(uriStr)
                        ImageUtils.createMultipartBodyPart(context, uri, "attachment")
                    } catch (_: Exception) {
                        null
                    }
                }
                if (photoParts.isNotEmpty()) {
                    repository.uploadPropertyPhotos(propertyId, photoParts)
                }
            }

            // 3. Save property details
            val updatedProperty = original.copy(
                title = state.title.trim(),
                description = state.description.trim(),
                priceEgp = price,
                university = state.university.trim(),
                area = state.area.trim(),
                address = state.address.trim(),
                amenities = state.amenities,
                hasAc = state.amenities.any { it.equals("AC", ignoreCase = true) },
                hasWifi = state.amenities.any { it.equals("Wi-Fi", ignoreCase = true) },
                houseRules = state.houseRules,
                images = state.images
            )
            repository.updateProperty(updatedProperty)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isSuccess = true,
                            successMessage = "Property updated."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = err.message ?: "Failed to update property")
                    }
                }
        }
    }

    private fun extractImageKey(urlOrKey: String): String? {
        if (urlOrKey.isBlank() || urlOrKey.startsWith("content://") || urlOrKey.startsWith("file://")) {
            return null
        }
        return urlOrKey
            .substringAfter("/user/image/", urlOrKey)
            .removePrefix("/")
    }
}

