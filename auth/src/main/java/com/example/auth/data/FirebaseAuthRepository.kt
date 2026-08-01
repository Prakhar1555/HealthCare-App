package com.example.auth.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    /**
     * Register a new user with email and password
     */
    suspend fun registerUser(email: String, password: String): Result<FirebaseUser?> = try {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        Result.success(result.user)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Login an existing user with email and password
     */
    suspend fun loginUser(email: String, password: String): Result<FirebaseUser?> = try {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        Result.success(result.user)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Sign out the current user
     */
    suspend fun signOutUser(): Result<Unit> = try {
        firebaseAuth.signOut()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Get the current authenticated user
     */
    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser

    /**
     * Check if user is authenticated
     */
    fun isUserAuthenticated(): Boolean = firebaseAuth.currentUser != null

    /**
     * Reset password for given email
     */
    suspend fun resetPassword(email: String): Result<Unit> = try {
        firebaseAuth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Update user email
     */
    suspend fun updateEmail(newEmail: String): Result<Unit> = try {
        firebaseAuth.currentUser?.updateEmail(newEmail)?.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Update user password
     */
    suspend fun updatePassword(newPassword: String): Result<Unit> = try {
        firebaseAuth.currentUser?.updatePassword(newPassword)?.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Delete user account
     */
    suspend fun deleteAccount(): Result<Unit> = try {
        firebaseAuth.currentUser?.delete()?.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

