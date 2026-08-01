package com.example.auth.di

import com.example.auth.data.FirebaseAuthRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for auth-module level dependencies.
 * This module provides Firebase Auth related dependencies to be used both
 * within the auth module and in the main application.
 */
@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    /**
     * Provides a singleton instance of FirebaseAuth
     */
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    /**
     * Provides a singleton instance of FirebaseAuthRepository
     * with FirebaseAuth dependency injected
     */
    @Provides
    @Singleton
    fun provideFirebaseAuthRepository(firebaseAuth: FirebaseAuth): FirebaseAuthRepository {
        return FirebaseAuthRepository(firebaseAuth)
    }
}

