package com.nebrasapps.otlb.domain.repository

import com.nebrasapps.otlb.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun login(email: String, password: String): Flow<Result<User>>
    fun signUp(user: User, password: String): Flow<Result<User>>
    fun logout()
    fun getCurrentUser(): User?
    fun observeUser(uid: String): Flow<User?>
}
