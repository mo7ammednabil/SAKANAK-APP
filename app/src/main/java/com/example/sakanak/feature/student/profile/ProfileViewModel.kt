package com.example.sakanak.feature.student.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val studentRepository: StudentRepository,
    private val userPreferencesRepository: UserPreferencesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            combine(
                studentRepository.getStudentProfile(),
                studentRepository.getSavedFavorites(),
                studentRepository.getBookings()
            ) { profileData, favorites, bookings ->
                profileData.copy(
                    savedCount = favorites.size,
                    activeLeasesCount = bookings.count { it.status == BookingStatus.APPROVED }
                )
            }.collect { updatedProfile ->
                _uiState.update { it.copy(profile = updatedProfile) }
            }
        }
    }

    fun toggleEditSheet(isVisible: Boolean) {
        _uiState.update { it.copy(isEditSheetVisible = isVisible) }
    }

    fun updateProfile(
        name: String,
        city: String,
        university: String,
        faculty: String,
        avatarUrl: String?,
        phone: String = uiState.value.profile.phone
    ) {
        viewModelScope.launch {
            val updated = uiState.value.profile.copy(
                name = name,
                city = city,
                university = university,
                faculty = faculty,
                avatarUrl = avatarUrl,
                phone = phone
            )
            studentRepository.updateStudentProfile(updated)
            _uiState.update { it.copy(isEditSheetVisible = false) }
        }
    }

    fun toggleLanguage() {
        val newIsEnglish = !_uiState.value.profile.isLanguageEnglish
        _uiState.update { currentState ->
            val updated = currentState.profile.copy(isLanguageEnglish = newIsEnglish)
            currentState.copy(profile = updated)
        }
        viewModelScope.launch {
            userPreferencesRepository?.saveLanguage(!newIsEnglish)
        }
    }

    fun switchRole() {
        _uiState.update {
            it.copy(noticeMessage = "Switching to Property Owner mode...")
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(noticeMessage = null) }
    }
}
