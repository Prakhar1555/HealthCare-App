# Hilt Dependency Injection Setup Guide

## Overview
This project uses **Hilt** for dependency injection, which is a dependency injection library built on top of Dagger specifically for Android applications. 

### Project Structure
```
app/
├── src/main/java/com/example/healthcareapp/
│   ├── di/
│   │   └── AppModule.kt                 # App-level DI configuration
│   ├── MainActivity.kt
│   └── HealthCareApplication.kt         # Application class with @HiltAndroidApp

auth/
├── src/main/java/com/example/auth/
│   ├── di/
│   │   └── AuthModule.kt                # Auth module DI configuration
│   ├── data/
│   │   └── FirebaseAuthRepository.kt    # @Inject constructor
│   └── presentation/
│       ├── AuthViewModel.kt             # @HiltViewModel
│       ├── LoginActivity.kt             # @AndroidEntryPoint
│       └── SignupActivity.kt            # @AndroidEntryPoint
```

## Setup Components

### 1. Application Class (`HealthCareApplication.kt`)
The entry point for Hilt dependency injection. Must be annotated with `@HiltAndroidApp`.

```kotlin
@HiltAndroidApp
class HealthCareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Hilt automatically initializes here
    }
}
```

### 2. Hilt Modules

#### App Module (`app/di/AppModule.kt`)
Provides app-level singleton dependencies:
- Database instances
- Shared preferences
- Network clients
- Global services

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Define app-level dependencies here
}
```

#### Auth Module (`auth/di/AuthModule.kt`)
Provides auth-related dependencies:
- FirebaseAuth
- FirebaseAuthRepository

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    
    @Provides
    @Singleton
    fun provideFirebaseAuthRepository(firebaseAuth: FirebaseAuth): FirebaseAuthRepository {
        return FirebaseAuthRepository(firebaseAuth)
    }
}
```

## Using Hilt in Different Components

### 1. Repository Class - Constructor Injection
```kotlin
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
)
```

### 2. ViewModel - @HiltViewModel
```kotlin
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: FirebaseAuthRepository
) : ViewModel()
```

### 3. Activity - @AndroidEntryPoint
```kotlin
@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()
}
```

### 4. Fragment - @AndroidEntryPoint
```kotlin
@AndroidEntryPoint
class SomeFragment : Fragment() {
    private val viewModel: MyViewModel by viewModels()
}
```

## Supported Components

Hilt can inject dependencies into:
- **Activity**: `@AndroidEntryPoint`
- **Fragment**: `@AndroidEntryPoint`
- **Service**: `@AndroidEntryPoint`
- **BroadcastReceiver**: `@AndroidEntryPoint`
- **ContentProvider**: `@AndroidEntryPoint`
- **ViewModel**: `@HiltViewModel`
- **LifecycleObserver**: Limited support

## Common Patterns

### 1. Singleton Dependencies
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object SingletonModule {
    @Provides
    @Singleton
    fun provideSingletonService(): MyService = MyService()
}
```

### 2. Activity-Scoped Dependencies
```kotlin
@Module
@InstallIn(ActivityComponent::class)
object ActivityModule {
    @Provides
    fun provideActivityService(): MyService = MyService()
}
```

### 3. ViewModel-Scoped Dependencies
```kotlin
@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {
    // ViewModel scoped dependencies
}
```

### 4. Using Qualifiers for Multiple Implementations
```kotlin
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class LoggingQualifier

@Module
@InstallIn(SingletonComponent::class)
object LoggingModule {
    @Provides
    @Singleton
    @LoggingQualifier
    fun provideFileLogger(): Logger = FileLogger()
    
    @Provides
    @Singleton
    fun provideConsoleLogger(): Logger = ConsoleLogger()
}

// Usage
class MyClass @Inject constructor(
    @LoggingQualifier val logger: Logger
)
```

## Dependency Scope Types

- **SingletonComponent** - Singleton scope (lifetime of application)
- **ActivityComponent** - Activity scope
- **FragmentComponent** - Fragment scope
- **ViewModelComponent** - ViewModel scope
- **ServiceComponent** - Service scope

## Dependencies Added to Project

### libs.versions.toml
```toml
[versions]
hilt = "2.51.1"

[libraries]
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }

[plugins]
hilt-android = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

### Gradle Configuration
- Added `alias(libs.plugins.hilt.android)` plugin to both app and auth modules
- Added `kapt(libs.hilt.compiler)` annotation processor
- Added `kotlin("kapt")` plugin for Kotlin annotation processing

## Testing with Hilt

For unit tests with Hilt:
```kotlin
@HiltAndroidTest
class MyViewModelTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)
    
    @Inject
    lateinit var repository: MyRepository
    
    @Before
    fun setUp() {
        hiltRule.inject()
    }
}
```

## Troubleshooting

### 1. "Unable to create instance of class X"
- Ensure the class has an `@Inject` constructor or a module provides it
- Make sure the dependency it requires is also injectable

### 2. "No binding available for class X"
- Add a `@Provides` method in a Hilt module
- Or add an `@Inject` constructor to the class

### 3. "Multiple bindings for type X"
- Use `@Qualifier` annotations to distinguish between implementations
- Add the qualifier when injecting

### 4. Build errors after adding Hilt
Run `./gradlew clean build` to regenerate Hilt files

## Best Practices

1. **Keep modules focused** - Each module should provide related dependencies
2. **Use singleton scope** - For expensive-to-create instances
3. **Avoid circular dependencies** - Refactor your dependency graph
4. **Document your modules** - Add comments explaining what each module provides
5. **Use interfaces** - Define contracts for dependencies, inject interfaces not implementations
6. **Separate concerns** - Keep data layer, business logic, and UI layers separate

## Next Steps

1. Add database module for Room database injection
2. Add network module for Retrofit client injection
3. Add SharedPreferences module
4. Set up testing with Hilt and mock dependencies
5. Create custom qualifiers for different implementations
6. Add logging and monitoring repositories

## References

- [Hilt Official Documentation](https://developer.android.com/training/dependency-injection/hilt-android)
- [Dagger Documentation](https://dagger.dev/)
- [Android Dependency Injection Patterns](https://developer.android.com/training/dependency-injection)

