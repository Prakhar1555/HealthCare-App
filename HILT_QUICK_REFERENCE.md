# Hilt Quick Reference

## Quick DI Patterns

### 1. Inject in Repository
```kotlin
@Singleton
class MyRepository @Inject constructor(
    private val service: MyService
)
```

### 2. Inject in ViewModel
```kotlin
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository
) : ViewModel()
```

### 3. Inject in Activity
```kotlin
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: MyViewModel by viewModels()
}
```

### 4. Inject in Fragment
```kotlin
@AndroidEntryPoint
class MyFragment : Fragment() {
    private val viewModel: MyViewModel by viewModels()
}
```

## Provide Dependencies from Module

### Singleton
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideMyService(): MyService = MyService()
}
```

### Activity-Scoped
```kotlin
@Module
@InstallIn(ActivityComponent::class)
object ActivityModule {
    @Provides
    fun provideMyService(): MyService = MyService()
}
```

## Use Qualifier for Multiple Implementations

```kotlin
// Define qualifier
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RetrofitClient

// Provide with qualifier
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    @RetrofitClient
    fun provideMyService(): MyService = MyService()
}

// Inject with qualifier
class MyClass @Inject constructor(
    @RetrofitClient val service: MyService
)
```

## Inject Named Dependencies

```kotlin
// Provide with named
@Module
@InstallIn(SingletonComponent::class)
object NamedModule {
    @Provides
    @Singleton
    @Named("primary")
    fun providePrimaryService(): MyService = MyService("primary")
    
    @Provides
    @Singleton
    @Named("secondary")
    fun provideSecondaryService(): MyService = MyService("secondary")
}

// Inject with named
class MyClass @Inject constructor(
    @Named("primary") val primaryService: MyService,
    @Named("secondary") val secondaryService: MyService
)
```

## Hilt Annotations at a Glance

| Annotation | Used On | Purpose |
|-----------|---------|---------|
| `@HiltAndroidApp` | Application class | Enables Hilt in app |
| `@AndroidEntryPoint` | Activity/Fragment/Service | Enables injection |
| `@HiltViewModel` | ViewModel | Enables ViewModel injection |
| `@Module` | Class | Defines dependency provider |
| `@InstallIn` | Module class | Specifies component scope |
| `@Provides` | Function | Provides a dependency |
| `@Inject` | Constructor/Field | Requests dependency |
| `@Singleton` | Function | Makes dependency singleton |
| `@Qualifier` | Custom annotation | Distinguishes same-type dependencies |
| `@Named` | String | Names a dependency |

## Current Project Structure

### App Module
- **AppModule.kt** - App-level singletons
- **HealthCareApplication.kt** - @HiltAndroidApp entry point

### Auth Module
- **AuthModule.kt** - Auth-related singletons (FirebaseAuth, FirebaseAuthRepository)
- **LoginActivity.kt** - @AndroidEntryPoint (injects AuthViewModel)
- **SignupActivity.kt** - @AndroidEntryPoint (injects AuthViewModel)
- **AuthViewModel.kt** - @HiltViewModel (injects FirebaseAuthRepository)
- **FirebaseAuthRepository.kt** - @Inject constructor (injects FirebaseAuth)

## Adding New Dependencies

### Step 1: Create Module Provider
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object MyNewModule {
    @Provides
    @Singleton
    fun provideNewService(): NewService = NewService()
}
```

### Step 2: Inject in Repository
```kotlin
class MyRepository @Inject constructor(
    private val newService: NewService
)
```

### Step 3: Use in ViewModel
```kotlin
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository
) : ViewModel()
```

### Step 4: Inject in Activity
```kotlin
@AndroidEntryPoint
class MyActivity : AppCompatActivity() {
    private val viewModel: MyViewModel by viewModels()
}
```

## Hilt Component Scopes

- `SingletonComponent` - Application lifetime
- `ActivityComponent` - Activity lifetime
- `FragmentComponent` - Fragment lifetime
- `ViewModelComponent` - ViewModel lifetime
- `ServiceComponent` - Service lifetime

## Build Configuration

### app/build.gradle.kts
```kotlin
plugins {
    alias(libs.plugins.hilt.android)
    kotlin("kapt")
}

dependencies {
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
}
```

### auth/build.gradle.kts
```kotlin
plugins {
    alias(libs.plugins.hilt.android)
    kotlin("kapt")
}

dependencies {
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
}
```

## Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| "No binding available" | Add @Provides in Module or @Inject constructor |
| "Multiple bindings" | Use @Qualifier or @Named |
| "Unable to create instance" | Ensure all dependencies are injectable |
| Build errors | Run `gradlew clean build` |
| Cannot inject into Activity | Add @AndroidEntryPoint to Activity |
| Cannot inject into Fragment | Add @AndroidEntryPoint to Fragment |

## Tips & Tricks

1. **Always use companion object for modules**
   ```kotlin
   object AppModule { ... }  // Not class
   ```

2. **Use builder for complex objects**
   ```kotlin
   @Provides
   @Singleton
   fun provideComplexObject(): Complex {
       return Complex.Builder()
           .setOption1(value1)
           .setOption2(value2)
           .build()
   }
   ```

3. **Create separate modules for different concerns**
   - AuthModule (auth)
   - DatabaseModule (data)
   - NetworkModule (networking)
   - UtilsModule (utilities)

4. **Use @Qualifier for better readability**
   ```kotlin
   @Qualifier
   annotation class MainDispatcher
   
   @Provides
   fun provideMainDispatcher(): Dispatcher = Dispatchers.Main
   ```

5. **Test with Hilt**
   ```kotlin
   @HiltAndroidTest
   class MyTest {
       @get:Rule
       val hiltRule = HiltAndroidRule(this)
   }
   ```

