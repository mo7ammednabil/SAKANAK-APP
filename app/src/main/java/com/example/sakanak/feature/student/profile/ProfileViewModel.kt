package com.example.sakanak.feature.student.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            studentRepository.getStudentProfile().collect { profileData ->
                _uiState.update { it.copy(profile = profileData) }
            }
        }
    }

    fun toggleLanguage() {
        _uiState.update { currentState ->
            val updated = currentState.profile.copy(
                isLanguageEnglish = !currentState.profile.isLanguageEnglish
            )
            currentState.copy(profile = updated)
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
