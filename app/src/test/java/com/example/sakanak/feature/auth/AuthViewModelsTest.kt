package com.example.sakanak.feature.auth

import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.feature.auth.confirmemail.ConfirmEmailViewModel
import com.example.sakanak.feature.auth.forgotpassword.ForgotPasswordViewModel
import com.example.sakanak.feature.auth.login.LoginViewModel
import com.example.sakanak.feature.auth.signup.SignupViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelsTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val fakeUserRepository = UserRepositoryImpl(remoteDataSource = null)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loginViewModel_validatesEmailAndEgyptianPhone() {
        val vm = LoginViewModel(userRepository = fakeUserRepository)
        var succeeded = false

        vm.onEmailOrPhoneChange("invalid-email")
        vm.onPasswordChange("123456")
        vm.login(onSuccess = { succeeded = true })
        assertFalse(succeeded)
        assertNotNull(vm.uiState.value.errorMessage)

        vm.onEmailOrPhoneChange("01012345678")
        vm.onPasswordChange("password123")
        vm.login(onSuccess = { succeeded = true })
        assertTrue(succeeded)
        assertNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun signupViewModel_validatesEgyptianPhonePrefixAndEmail() {
        val vm = SignupViewModel(userRepository = fakeUserRepository)
        var succeeded = false

        vm.onFullNameChange("Omar Hassan")
        vm.onEmailChange("bad-email")
        vm.onPhoneChange("01012345678")
        vm.onCityChange("Cairo")
        vm.onUniversityChange("Cairo University")
        vm.onFacultyChange("Engineering")
        vm.onPasswordChange("password123")
        vm.onConfirmPasswordChange("password123")
        vm.signup(onSuccess = { succeeded = true })
        assertFalse(succeeded)
        assertNotNull(vm.uiState.value.errorMessage)

        vm.onEmailChange("omar@cu.edu.eg")
        vm.onPhoneChange("01912345678") // invalid prefix
        vm.signup(onSuccess = { succeeded = true })
        assertFalse(succeeded)
        assertNotNull(vm.uiState.value.errorMessage)

        vm.onPhoneChange("01112345678")
        vm.signup(onSuccess = { succeeded = true })
        assertTrue(succeeded)
        assertNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun signupViewModel_handlesStudentAndOwnerDynamicFields() {
        val vm = SignupViewModel(userRepository = fakeUserRepository)

        // Test default Student role
        assertEquals(UserRole.STUDENT, vm.uiState.value.selectedRole)
        vm.onUniversityChange("Cairo University")
        vm.onFacultyChange("Engineering")
        assertEquals("Cairo University", vm.uiState.value.university)
        assertEquals("Engineering", vm.uiState.value.faculty)
        assertNull(vm.uiState.value.profileImageUri)

        // Switch to Property Owner
        vm.onRoleSelect(UserRole.PROPERTY_OWNER)
        assertEquals(UserRole.PROPERTY_OWNER, vm.uiState.value.selectedRole)
        vm.onDistrictChange("Dokki")
        assertEquals("Dokki", vm.uiState.value.district)
    }

    @Test
    fun confirmEmailViewModel_initializesWithGivenEmail() {
        val vm = ConfirmEmailViewModel(
            initialEmail = "test@sakanak.com",
            userRepository = fakeUserRepository
        )
        assertEquals("test@sakanak.com", vm.uiState.value.email)
    }

    @Test
    fun forgotPasswordViewModel_validatesEmailAndSetsDemoSuccessState() {
        val vm = ForgotPasswordViewModel()

        vm.onEmailChange("not-an-email")
        vm.sendResetCode()
        assertFalse(vm.uiState.value.isSuccess)
        assertNotNull(vm.uiState.value.errorMessage)

        vm.onEmailChange("student@cu.edu.eg")
        vm.sendResetCode()
        assertTrue(vm.uiState.value.isSuccess)
        assertNull(vm.uiState.value.errorMessage)
    }
}
