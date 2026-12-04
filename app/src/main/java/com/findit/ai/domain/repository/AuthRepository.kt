
package com.findit.ai.domain.repository

import com.findit.ai.domain.model.User

interface AuthRepository {

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): User

    suspend fun login(
        email: String,
        password: String
    ): User

    suspend fun sendPasswordReset(email: String)

    suspend fun resendVerificationEmail()

    suspend fun refreshVerificationStatus(): Boolean

    suspend fun getCurrentUser(): User?

    suspend fun updateName(newName: String): User

    fun logout()
}
