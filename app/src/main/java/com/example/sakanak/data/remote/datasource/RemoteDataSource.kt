package com.example.sakanak.data.remote.datasource

import com.example.sakanak.core.network.ApiService

class RemoteDataSource(
    private val apiService: ApiService
) {
    suspend fun checkHealth() = apiService.checkHealth()
}
