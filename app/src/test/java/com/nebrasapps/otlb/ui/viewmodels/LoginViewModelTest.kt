package com.nebrasapps.otlb.ui.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseUser
import com.nebrasapps.otlb.data.repositories.AuthRepository
import com.nebrasapps.otlb.data.repositories.UserRepository
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val authRepository = mockk<AuthRepository>()
    private val userRepository = mockk<UserRepository>()
    private lateinit var viewModel: LoginViewModel

    @Test
    fun `login with invalid credentials should set state to Error`() {
        // Given
        val email = "test@example.com"
        val password = "password"
        coEvery { authRepository.signIn(email, password) } throws Exception("Invalid credentials")

        // When
        viewModel = LoginViewModel(authRepository, userRepository) // Need to update VM to accept repositories in constructor
        viewModel.login(email, password)

        // Then
        assertEquals(LoginState.Error("Invalid credentials"), viewModel.loginState.value)
    }

    @Test
    fun `login with success as customer should set state to Success`() {
        // Given
        val email = "customer@example.com"
        val password = "password"
        val user = mockk<FirebaseUser>()
        val authResult = mockk<AuthResult>()

        coEvery { authRepository.signIn(email, password) } returns authResult
        every { authResult.user } returns user
        every { user.uid } returns "user123"
        every { userRepository.verifyCustomerRole("user123", any()) } answers {
            val callback = secondArg<(Boolean, String?) -> Unit>()
            callback(true, null)
        }

        // When
        viewModel = LoginViewModel(authRepository, userRepository)
        viewModel.login(email, password)

        // Then
        assertEquals(LoginState.Success("customer"), viewModel.loginState.value)
    }
}
