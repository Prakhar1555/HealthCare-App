# Auth Module - Quick Reference

## Launch Login Screen
```kotlin
val intent = Intent(context, LoginActivity::class.java)
startActivity(intent)
```

## Launch Signup Screen
```kotlin
val intent = Intent(context, SignupActivity::class.java)
startActivity(intent)
```

## Check if User is Logged In
```kotlin
val isLoggedIn = FirebaseAuthRepository().isUserAuthenticated()
```

## Get Current User Email
```kotlin
val email = FirebaseAuthRepository().getCurrentUser()?.email
```

## Sign Out User
```kotlin
authViewModel.signOut()
```

## Logout and Go to Login Screen
```kotlin
val authViewModel: AuthViewModel by viewModels()
authViewModel.signOut()

authViewModel.authState.observe(this) { state ->
    if (state is AuthState.SignedOut) {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
```

## Handle in MainActivity
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    if (FirebaseAuthRepository().isUserAuthenticated()) {
        setContentView(R.layout.activity_main)
    } else {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
```

## Firebase Console Setup
1. Go to Firebase Console
2. Select your project
3. Go to Authentication → Sign-in method
4. Enable "Email/Password"
5. Enable "Email link (passwordless sign-in)" (optional)

## Dependencies (Already Added)
- Firebase Auth: `com.google.firebase:firebase-auth-ktx`
- Firebase BoM: `35.3.0`
- AndroidX Core KtX: `1.15.0`
- AndroidX AppCompat: `1.8.1`

## File Locations
- **Repository**: `auth/src/main/java/com/example/auth/data/FirebaseAuthRepository.kt`
- **ViewModel**: `auth/src/main/java/com/example/auth/presentation/AuthViewModel.kt`
- **Login UI**: `auth/src/main/java/com/example/auth/presentation/LoginActivity.kt`
- **Signup UI**: `auth/src/main/java/com/example/auth/presentation/SignupActivity.kt`
- **Login Layout**: `auth/src/main/res/layout/activity_login.xml`
- **Signup Layout**: `auth/src/main/res/layout/activity_signup.xml`

## Customization Points
1. **Change Navigation Target**: Update `navigateToHome()` in both activities
2. **Customize UI**: Edit layout files in `auth/src/main/res/layout/`
3. **Add Fields**: Extend `FirebaseAuthRepository` methods
4. **Modify Validation**: Update `validateInputs()` in `AuthViewModel`

