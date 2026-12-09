package com.example.sakanak.core.di

import com.example.sakanak.core.network.ApiService
import com.example.sakanak.core.network.AuthInterceptor
import com.example.sakanak.core.network.RetrofitClient
import okhttp3.OkHttpClient

object NetworkModule {
    @Volatile
    private var currentToken: String? = null

    fun setAuthToken(token: String?) {
        currentToken = token?.takeIf { it.isNotBlank() }
    }

    val authInterceptor: AuthInterceptor by lazy {
        AuthInterceptor(tokenProvider = { currentToken })
    }

    val okHttpClient: OkHttpClient by lazy {
        RetrofitClient.createOkHttpClient(authInterceptor)
    }

    val apiService: ApiService by lazy {
        RetrofitClient.createApiService(okHttpClient)
    }
}
