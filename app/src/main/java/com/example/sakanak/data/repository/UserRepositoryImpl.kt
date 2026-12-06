package com.example.sakanak.data.repository

import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.domain.model.User
import com.example.sakanak.domain.repository.UserRepository

class UserRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : UserRepository {
    override suspend fun getCurrentUser(): User? {
        return User(id = "1", name = "Test User", email = "user@sakanak.com")
    }
}
