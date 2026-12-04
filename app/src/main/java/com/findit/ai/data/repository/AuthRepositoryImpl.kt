
package com.findit.ai.data.repository

import com.findit.ai.data.remote.FirebaseProvider
import com.findit.ai.domain.model.User
import com.findit.ai.domain.repository.AuthRepository
import com.findit.ai.domain.repository.ChatRepository
import com.findit.ai.domain.repository.ListingRepository
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl : AuthRepository {

    private val auth = FirebaseProvider.auth
    private val firestore = FirebaseProvider.firestore

    private val listingRepository: ListingRepository =
        ListingRepositoryImpl()

    private val chatRepository: ChatRepository =
        ChatRepositoryImpl()

    override suspend fun register(
        name: String,
        email: String,
        password: String
    ): User {

        val result = auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        val firebaseUser = result.user
            ?: throw Exception("Account creation failed.")

        val user = User(
            uid = firebaseUser.uid,
            name = name.trim(),
            email = email.trim(),
            isVerified = false,
            createdAt = System.currentTimeMillis()
        )

        firestore.collection("users")
            .document(firebaseUser.uid)
            .set(user)
            .await()

        firebaseUser.sendEmailVerification().await()

        return user
    }

    override suspend fun login(
        email: String,
        password: String
    ): User {

        val result = auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        val firebaseUser = result.user
            ?: throw Exception("Login failed.")

        firebaseUser.reload().await()

        val updatedUser = auth.currentUser
            ?: throw Exception("Unable to retrieve user.")

        val document = firestore.collection("users")
            .document(updatedUser.uid)
            .get()
            .await()

        val user = document.toObject(User::class.java)
            ?: User(
                uid = updatedUser.uid,
                email = updatedUser.email ?: email,
                name = updatedUser.displayName ?: ""
            )

        return user.copy(
            isVerified = updatedUser.isEmailVerified
        )
    }

    override suspend fun getCurrentUser(): User? {

        val firebaseUser = auth.currentUser ?: return null

        val document = firestore.collection("users")
            .document(firebaseUser.uid)
            .get()
            .await()

        val user = document.toObject(User::class.java)

        return user?.copy(
            uid = firebaseUser.uid,
            email = firebaseUser.email ?: user.email,
            isVerified = firebaseUser.isEmailVerified
        ) ?: User(
            uid = firebaseUser.uid,
            name = firebaseUser.displayName ?: "",
            email = firebaseUser.email ?: "",
            isVerified = firebaseUser.isEmailVerified
        )
    }

    override suspend fun updateName(newName: String): User {

        val cleanName = newName.trim()

        if (cleanName.isBlank()) {
            throw Exception("Name cannot be empty.")
        }

        val firebaseUser = auth.currentUser
            ?: throw Exception("No signed-in user found.")

        // Update Firebase Authentication profile.
        val profileUpdates = userProfileChangeRequest {
            displayName = cleanName
        }

        firebaseUser.updateProfile(profileUpdates).await()

        // Update Firestore user profile.
        firestore.collection("users")
            .document(firebaseUser.uid)
            .update("name", cleanName)
            .await()

        // Update existing listings.
        listingRepository.updateUserListingsName(
            userId = firebaseUser.uid,
            newName = cleanName
        )

        // Update existing chat conversations and messages.
        chatRepository.updateUserChatNames(
            userId = firebaseUser.uid,
            newName = cleanName
        )

        val existingUser = getCurrentUser()
            ?: throw Exception("Unable to retrieve updated user.")

        return existingUser.copy(name = cleanName)
    }

    override suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    override suspend fun resendVerificationEmail() {
        val currentUser = auth.currentUser
            ?: throw Exception("No signed-in user found.")

        currentUser.sendEmailVerification().await()
    }

    override suspend fun refreshVerificationStatus(): Boolean {
        val currentUser = auth.currentUser ?: return false

        currentUser.reload().await()

        return auth.currentUser?.isEmailVerified == true
    }

    override fun logout() {
        auth.signOut()
    }
}
