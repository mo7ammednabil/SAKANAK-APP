package com.example.sakanak.data.repository

import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.remote.dto.CheckVerificationRequest
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.LoginResponse
import com.example.sakanak.data.remote.dto.RegisterRequest
import com.example.sakanak.data.remote.dto.RegisterResponse
import com.example.sakanak.data.remote.dto.ResendVerificationRequest
import com.example.sakanak.domain.model.User
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.domain.repository.UserRepository

class UserRepositoryImpl(
    private val remoteDataSource: RemoteDataSource? = null
) : UserRepository {

    private data class MockAccount(
        val id: String,
        val fullName: String,
        val email: String,
        val phone: String,
        val city: String,
        val role: UserRole,
        val gender: String,
        val password: String,
        var isEmailVerified: Boolean
    )

    private val mockAccounts = mutableListOf(
        MockAccount(
            id = "student_1",
            fullName = "Omar Hassan",
            email = "omar.hassan@eng.cu.edu.eg",
            phone = "01098765432",
            city = "Cairo",
            role = UserRole.STUDENT,
            gender = "MALE",
            password = "password123",
            isEmailVerified = true
        ),
        MockAccount(
            id = "owner_1",
            fullName = "Tarek Mansour",
            email = "tarek.mansour@sakanak.com",
            phone = "01012345678",
            city = "Giza",
            role = UserRole.PROPERTY_OWNER,
            gender = "MALE",
            password = "password123",
            isEmailVerified = true
        )
    )

    private var currentAccount: MockAccount? = null

    override suspend fun getCurrentUser(): User? {
        val account = currentAccount ?: return null
        return User(
            id = account.id,
            name = account.fullName,
            email = account.email,
            phone = account.phone,
            city = account.city,
            role = account.role,
            isEmailVerified = account.isEmailVerified
        )
    }

    override suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        city: String,
        role: String,
        gender: String,
        university: String?,
        faculty: String?,
        district: String?,
        password: String
    ): NetworkResult<RegisterResponse> {
        val remote = remoteDataSource
        if (remote == null) {
            val normalizedEmail = email.trim().lowercase()
            val normalizedPhone = phone.trim()
            if (mockAccounts.any { it.email.equals(normalizedEmail, ignoreCase = true) || it.phone == normalizedPhone }) {
                return NetworkResult.Error(409, "An account with this email or phone already exists.")
            }
            val parsedRole = UserRole.fromString(role)
            val newAccount = MockAccount(
                id = "user_${System.currentTimeMillis()}",
                fullName = fullName.trim(),
                email = normalizedEmail,
                phone = normalizedPhone,
                city = city.trim(),
                role = parsedRole,
                gender = gender,
                password = password,
                isEmailVerified = false
            )
            mockAccounts.add(newAccount)
            currentAccount = newAccount
            return NetworkResult.Success(
                RegisterResponse(
                    userId = newAccount.id,
                    email = newAccount.email,
                    requiresVerification = true
                )
            )
        }

        return try {
            val response = remote.register(
                RegisterRequest(
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    city = city,
                    role = role,
                    gender = gender,
                    university = university,
                    faculty = faculty,
                    district = district,
                    password = password
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data ?: RegisterResponse(userId = "1", email = email)
                NetworkResult.Success(data)
            } else {
                val errorMsg = response.body()?.message ?: response.errorBody()?.string() ?: "Registration failed"
                NetworkResult.Error(response.code(), errorMsg)
            }
        } catch (e: Exception) {
            NetworkResult.Exception(e)
        }
    }

    override suspend fun checkEmailVerification(email: String): NetworkResult<Boolean> {
        val remote = remoteDataSource
        if (remote == null) {
            val account = mockAccounts.find { it.email.equals(email.trim(), ignoreCase = true) }
            if (account != null) {
                account.isEmailVerified = true
                currentAccount = account
            }
            return NetworkResult.Success(true)
        }

        return try {
            val response = remote.checkEmailVerification(CheckVerificationRequest(email = email))
            if (response.isSuccessful && response.body()?.success == true) {
                val isVerified = response.body()?.data?.isVerified ?: false
                NetworkResult.Success(isVerified)
            } else {
                val errorMsg = response.body()?.message ?: response.errorBody()?.string() ?: "Verification check failed"
                NetworkResult.Error(response.code(), errorMsg)
            }
        } catch (e: Exception) {
            NetworkResult.Exception(e)
        }
    }

    override suspend fun resendVerificationEmail(email: String): NetworkResult<Unit> {
        val remote = remoteDataSource ?: return NetworkResult.Success(Unit)
        return try {
            val response = remote.resendVerificationEmail(ResendVerificationRequest(email = email))
            if (response.isSuccessful && response.body()?.success == true) {
                NetworkResult.Success(Unit)
            } else {
                val errorMsg = response.body()?.message ?: response.errorBody()?.string() ?: "Failed to resend email"
                NetworkResult.Error(response.code(), errorMsg)
            }
        } catch (e: Exception) {
            NetworkResult.Exception(e)
        }
    }

    override suspend fun loginUser(emailOrPhone: String, password: String): NetworkResult<LoginResponse> {
        val remote = remoteDataSource
        if (remote == null) {
            val input = emailOrPhone.trim()
            val account = mockAccounts.find {
                it.email.equals(input, ignoreCase = true) || it.phone == input
            } ?: return NetworkResult.Error(401, "Invalid email/phone or password.")

            if (account.password != password) {
                return NetworkResult.Error(401, "Invalid email/phone or password.")
            }

            currentAccount = account
            return NetworkResult.Success(
                LoginResponse(
                    userId = account.id,
                    token = null,
                    role = account.role.name,
                    email = account.email,
                    isEmailVerified = account.isEmailVerified
                )
            )
        }

        return try {
            val response = remote.login(LoginRequest(emailOrPhone = emailOrPhone, password = password))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data ?: LoginResponse(
                    userId = "1",
                    token = null,
                    role = UserRole.STUDENT.name,
                    email = emailOrPhone,
                    isEmailVerified = true
                )
                NetworkResult.Success(data)
            } else {
                val errorMsg = response.body()?.message ?: response.errorBody()?.string() ?: "Login failed"
                NetworkResult.Error(response.code(), errorMsg)
            }
        } catch (e: Exception) {
            NetworkResult.Exception(e)
        }
    }

    override suspend fun forgotPassword(email: String): NetworkResult<Unit> {
        val remote = remoteDataSource ?: return NetworkResult.Success(Unit)
        return try {
            val response = remote.forgotPassword(ResendVerificationRequest(email = email))
            if (response.isSuccessful && response.body()?.success == true) {
                NetworkResult.Success(Unit)
            } else {
                val errorMsg = response.body()?.message ?: response.errorBody()?.string() ?: "Failed to send reset code"
                NetworkResult.Error(response.code(), errorMsg)
            }
        } catch (e: Exception) {
            NetworkResult.Exception(e)
        }
    }
}
