package com.example.sakanak.core.network

import com.example.sakanak.data.remote.dto.BaseResponse
import com.example.sakanak.data.remote.dto.CheckVerificationRequest
import com.example.sakanak.data.remote.dto.EmailVerificationStatusResponse
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.LoginResponse
import com.example.sakanak.data.remote.dto.RegisterRequest
import com.example.sakanak.data.remote.dto.RegisterResponse
import com.example.sakanak.data.remote.dto.ResendVerificationRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("health")
    suspend fun checkHealth(): Response<Map<String, String>>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<BaseResponse<RegisterResponse>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<BaseResponse<LoginResponse>>

    @POST("auth/verify-email/check")
    suspend fun checkEmailVerification(@Body request: CheckVerificationRequest): Response<BaseResponse<EmailVerificationStatusResponse>>

    @POST("auth/verify-email/resend")
    suspend fun resendVerificationEmail(@Body request: ResendVerificationRequest): Response<BaseResponse<Unit>>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ResendVerificationRequest): Response<BaseResponse<Unit>>
}
