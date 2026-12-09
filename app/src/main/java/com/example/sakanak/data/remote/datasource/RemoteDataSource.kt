package com.example.sakanak.data.remote.datasource

import com.example.sakanak.core.network.ApiService
import com.example.sakanak.data.remote.dto.CheckVerificationRequest
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.RegisterRequest
import com.example.sakanak.data.remote.dto.ResendVerificationRequest

class RemoteDataSource(
    private val apiService: ApiService
) {
    suspend fun checkHealth() = apiService.checkHealth()

    suspend fun register(request: RegisterRequest) = apiService.register(request)

    suspend fun login(request: LoginRequest) = apiService.login(request)

    suspend fun checkEmailVerification(request: CheckVerificationRequest) =
        apiService.checkEmailVerification(request)

    suspend fun resendVerificationEmail(request: ResendVerificationRequest) =
        apiService.resendVerificationEmail(request)

    suspend fun forgotPassword(request: ResendVerificationRequest) =
        apiService.forgotPassword(request)
}
