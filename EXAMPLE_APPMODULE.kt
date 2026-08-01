package com.example.healthcareapp.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for app-level singletons and dependencies.
 * This module provides dependencies that are used across the entire application.
 *
 * Examples of what should go here:
 * - Database instances (Room)
 * - Network clients (Retrofit)
 * - SharedPreferences
 * - Analytics
 * - File storage
 * - Other app-wide services
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Provides SharedPreferences instance
     * Usage: Inject in any class with @Inject constructor
     *
     * @param context Application context
     * @return SharedPreferences instance
     */
    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences {
        return context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
    }

    // Add more app-level dependencies below:

    // Example: Database
    // @Provides
    // @Singleton
    // fun provideAppDatabase(
    //     @ApplicationContext context: Context
    // ): AppDatabase {
    //     return Room.databaseBuilder(
    //         context,
    //         AppDatabase::class.java,
    //         "app_database"
    //     ).build()
    // }

    // Example: Retrofit Client
    // @Provides
    // @Singleton
    // fun provideRetrofitClient(): Retrofit {
    //     return Retrofit.Builder()
    //         .baseUrl("https://api.example.com/")
    //         .addConverterFactory(GsonConverterFactory.create())
    //         .build()
    // }

    // Example: Logger
    // @Provides
    // @Singleton
    // fun provideLogger(): Logger {
    //     return Logger(BuildConfig.DEBUG)
    // }
}

