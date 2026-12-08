package com.example.sakanak.feature.owner.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
                _uiState.value = OwnerProfileUiState(
                    ownerName = "Tarek Mansour",
                    email = "tarek.mansour@sakanak.com",
                    phone = "01012345678",
                    isVerified = true,
                    stats = stats,
                    isLoading = false
                )
            }
        }
    }
}
