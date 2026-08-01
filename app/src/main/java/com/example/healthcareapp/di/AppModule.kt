package com.example.healthcareapp.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt module for app-level singletons and dependencies.
 * This module provides dependencies that are used across the entire application.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Add app-level singleton dependencies here
    // Examples:
    // - Database instances
    // - Shared preferences
    // - Network clients
    // - Other app-wide services
}

