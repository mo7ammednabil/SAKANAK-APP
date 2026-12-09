package com.example.sakanak.feature.owner.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OwnerProfileViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerProfileUiState(isLoading = true))
    val uiState: StateFlow<OwnerProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            repository.getDashboardStats().collect { stats ->
                _uiState.update { current ->
                    current.copy(
                        stats = stats,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun toggleEditSheet(isVisible: Boolean) {
        _uiState.update { it.copy(isEditSheetVisible = isVisible) }
    }

    fun toggleLanguage() {
        _uiState.update { it.copy(isLanguageEnglish = !it.isLanguageEnglish) }
    }

    fun updateProfile(
        name: String,
        city: String,
        district: String,
        roleTitle: String,
        avatarUrl: String?,
        phone: String = uiState.value.phone
    ) {
        _uiState.update { current ->
            current.copy(
                ownerName = name,
                city = city,
                district = district,
                roleTitle = roleTitle,
                avatarUrl = avatarUrl,
                phone = phone,
                isEditSheetVisible = false
            )
        }
    }
}
