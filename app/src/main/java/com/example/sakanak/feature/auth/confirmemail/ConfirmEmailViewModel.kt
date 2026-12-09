package com.example.sakanak.feature.auth.confirmemail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.domain.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConfirmEmailViewModel(
    val initialEmail: String = "",
    private val userRepository: UserRepository = UserRepositoryImpl(RemoteDataSource(NetworkModule.apiService)),
    private val userPreferencesRepository: UserPreferencesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfirmEmailUiState(email = initialEmail))
    val uiState: StateFlow<ConfirmEmailUiState> = _uiState.asStateFlow()

    private var cooldownJob: Job? = null

    fun setEmail(email: String) {
        if (email.isNotBlank() && _uiState.value.email != email) {
            _uiState.update { it.copy(email = email) }
        }
    }

    fun checkEmailVerification(onVerificationSuccess: (UserRole) -> Unit) {
        val email = _uiState.value.email
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email address is missing") }
            return
        }

        _uiState.update { it.copy(isCheckingVerification = true, errorMessage = null, resendSuccessMessage = null) }

        viewModelScope.launch {
            when (val result = userRepository.checkEmailVerification(email)) {
                is NetworkResult.Success -> {
                    if (result.data) {
                        val savedRole = userPreferencesRepository?.savedRole?.firstOrNull()
                        val resolvedRole = UserRole.fromString(savedRole)
                        _uiState.update { it.copy(isCheckingVerification = false, isVerified = true) }
                        onVerificationSuccess(resolvedRole)
                    } else {
                        _uiState.update {
                            it.copy(
                                isCheckingVerification = false,
                                errorMessage = "Your email is not verified yet. Please check your inbox and click the verification link."
                            )
                        }
                    }
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingVerification = false,
                            errorMessage = result.message ?: "Failed to verify email status. Please try again."
                        )
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isCheckingVerification = false,
                            errorMessage = result.throwable.localizedMessage ?: "An error occurred while checking verification status."
                        )
                    }
                }
                is NetworkResult.Loading -> {
                    _uiState.update { it.copy(isCheckingVerification = true) }
                }
            }
        }
    }

    fun resendVerificationEmail() {
        val email = _uiState.value.email
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email address is missing") }
            return
        }
        if (_uiState.value.cooldownSeconds > 0) return

        _uiState.update { it.copy(isResendingEmail = true, errorMessage = null, resendSuccessMessage = null) }

        viewModelScope.launch {
            when (val result = userRepository.resendVerificationEmail(email)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isResendingEmail = false,
                            resendSuccessMessage = "Verification email sent! Check your inbox."
                        )
                    }
                    startCooldownTimer()
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isResendingEmail = false,
                            errorMessage = result.message ?: "Failed to resend verification email."
                        )
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isResendingEmail = false,
                            errorMessage = result.throwable.localizedMessage ?: "An error occurred while resending email."
                        )
                    }
                }
                is NetworkResult.Loading -> {
                    _uiState.update { it.copy(isResendingEmail = true) }
                }
            }
        }
    }

    private fun startCooldownTimer(seconds: Int = 60) {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (i in seconds downTo 1) {
                _uiState.update { it.copy(cooldownSeconds = i) }
                delay(1000L)
            }
            _uiState.update { it.copy(cooldownSeconds = 0) }
        }
    }

    override fun onCleared() {
        cooldownJob?.cancel()
    }
}
