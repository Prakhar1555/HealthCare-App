# Firebase Authentication Setup Guide

## Overview
The `auth` module contains all authentication-related code separated from the main app module. This includes:
- Login and Signup functionality
- Firebase Authentication integration
- Authentication state management using ViewModel

## Project Structure

```
auth/
├── src/main/
│   ├── java/com/example/auth/
│   │   ├── data/
│   │   │   └── FirebaseAuthRepository.kt          # Firebase integration layer
│   │   └── presentation/
│   │       ├── AuthViewModel.kt                   # Auth state management
│   │       ├── LoginActivity.kt                   # Login UI
│   │       └── SignupActivity.kt                  # Signup UI
│   └── res/
│       ├── layout/
│       │   ├── activity_login.xml
│       │   └── activity_signup.xml
│       └── drawable/
│           └── edittext_background.xml
```

## Setup Instructions

### 1. Firebase Configuration
Ensure you have a `google-services.json` file in the `app/` directory with your Firebase project credentials.

### 2. Update Your Main App Activity
To use authentication, update your MainActivity to check if the user is logged in:

```kotlin
package com.example.healthcareapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.auth.presentation.LoginActivity
import com.example.auth.data.FirebaseAuthRepository

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val authRepository = FirebaseAuthRepository()
        
        // Check if user is authenticated
        if (!authRepository.isUserAuthenticated()) {
            // User is not logged in, show login screen
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            // User is logged in, show main app
            setContentView(R.layout.activity_main)
        }
    }
}
```

### 3. Navigate to Login/Signup from Main App
When you need to logout or navigate to auth screens:

```kotlin
import com.example.auth.presentation.LoginActivity

// Navigate to login
val intent = Intent(this, LoginActivity::class.java)
startActivity(intent)
finish()
```

## Using the Auth Module in Your Code

### Check Authentication Status
```kotlin
val authRepository = FirebaseAuthRepository()
if (authRepository.isUserAuthenticated()) {
    // User is logged in
}
```

### Get Current User
```kotlin
val currentUser = authRepository.getCurrentUser()
val email = currentUser?.email
val uid = currentUser?.uid
```

### Using AuthViewModel
If you want to use the ViewModel in your activities:

```kotlin
import androidx.activity.viewModels
import com.example.auth.presentation.AuthViewModel

class YourActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Observe auth state
        authViewModel.authState.observe(this) { state ->
            when (state) {
                is AuthState.Success -> {
                    // User successfully authenticated
                }
                is AuthState.Error -> {
                    // Error occurred
                }
                // ... handle other states
            }
        }
    }
}
```

## Available Methods in FirebaseAuthRepository

### Register User
```kotlin
val result = authRepository.registerUser(email, password)
result.onSuccess { user ->
    // Registration successful
}.onFailure { exception ->
    // Handle error
}
```

### Login User
```kotlin
val result = authRepository.loginUser(email, password)
result.onSuccess { user ->
    // Login successful
}.onFailure { exception ->
    // Handle error
}
```

### Sign Out
```kotlin
val result = authRepository.signOutUser()
result.onSuccess {
    // Logout successful
}.onFailure { exception ->
    // Handle error
}
```

### Reset Password
```kotlin
val result = authRepository.resetPassword(email)
result.onSuccess {
    // Password reset email sent
}.onFailure { exception ->
    // Handle error
}
```

## UI Customization

### Customize Login/Signup Layouts
Edit the layout files:
- `auth/src/main/res/layout/activity_login.xml`
- `auth/src/main/res/layout/activity_signup.xml`

### Customize Activity Behavior
You can extend or modify:
- `LoginActivity.kt` - Modify `navigateToHome()` to point to your home activity
- `SignupActivity.kt` - Same as above

Example to navigate to your home activity:
```kotlin
private fun navigateToHome() {
    val intent = Intent(this, YourHomeActivity::class.java)
    startActivity(intent)
    finish()
}
```

## Authentication State (AuthState)

The authentication module provides these states:

- **Idle** - Initial state
- **Loading** - Authentication in progress
- **Success** - Authentication successful
- **Error** - Authentication failed
- **SignedOut** - User has been signed out

## Error Handling

The module provides error messages through:
```kotlin
authViewModel.errorMessage.observe(this) { error ->
    error?.let {
        Toast.makeText(this, it, Toast.LENGTH_LONG).show()
    }
}
```

## Important Notes

1. **Minimum Password Length**: 6 characters (enforced by validator)
2. **Email Validation**: Uses Android's built-in email pattern validator
3. **Password Storage**: Passwords are handled securely by Firebase
4. **Session Management**: Firebase automatically manages user sessions

## Troubleshooting

### Build Errors
If you see build errors, run:
```
./gradlew clean build
```

### Firebase Initialization
Ensure:
1. `google-services.json` is in the app directory
2. `com.google.gms.google-services` plugin is applied in app's build.gradle.kts
3. Firebase BoM version is compatible (currently using 35.3.0)

### Authentication Not Working
Check:
1. Internet permission is declared in AndroidManifest.xml
2. Firebase project has Authentication enabled in Firebase Console
3. Email/Password sign-in method is enabled in Firebase Console

## Next Steps

1. Add email verification functionality
2. Add phone authentication
3. Add social authentication (Google, Facebook, etc.)
4. Add two-factor authentication
5. Create user profile management module

