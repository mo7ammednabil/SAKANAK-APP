package com.example.sakanak.domain.repository

import com.example.sakanak.domain.model.User

interface UserRepository {
    suspend fun getCurrentUser(): User?
}
