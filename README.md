# GainTrack

## Overview

GainTrack is a modern Android fitness tracking application designed to help users log, manage, and track their workouts and exercises. Built with Jetpack Compose for a declarative UI, Room for local data persistence, Retrofit for weather API integration, and ViewModel for state management, the app provides a seamless and personalized experience. Key features include user authentication, workout and exercise logging, settings management, real-time weather display for Towson, MD, system notifications, and a robust navigation system with a bottom navigation bar.

The project adheres to the Model-View-ViewModel (MVVM) architecture, ensuring a clear separation of concerns across UI, business logic, and data layers. It supports input validation, real-time data updates via Kotlin Flows, user-specific preferences, and secure data management with Room entities and DAOs, making it a comprehensive tool for fitness enthusiasts.

## Features

- **Authentication**: Secure user login with persistent session management using Room and SharedPreferences (`AuthNavGraph.kt`, `User.kt`, `UserDao.kt`, `UserPrefs.kt`).
- **Workout Management**: Add, edit, and delete workouts with details like date, target muscle, duration, training style, and description (`WorkoutScreen.kt`, `EditWorkoutDialog.kt`, `WorkoutViewModel.kt`, `Workout.kt`, `WorkoutDao.kt`).
- **Exercise Logging**: Log exercises for specific workouts, including name, sets, reps, weight, and notes (`ExerciseScreen.kt`, `EditExerciseDialog.kt`, `ExerciseViewModel.kt`, `Exercise.kt`, `ExerciseDao.kt`).
- **Workout History**: View workout and exercise history with selection and filtering capabilities (`LogScreen.kt`, `LogViewModel.kt`).
- **Settings**: Toggle dark mode, enable/disable notifications, log out, or delete the user account (`SettingsScreen.kt`, `SettingsViewModel.kt`).
- **Notifications**: Receive notifications for workout and exercise actions (add, edit, delete) (`NotificationHelper.kt`).
- **Weather Integration**: Display current temperature for Towson, MD, in the top bar of main and auth screens (`MainScreen.kt`, `AuthNavGraph.kt`, `WeatherApiClient.kt`).
- **Navigation**: Seamless navigation between screens with a bottom navigation bar and persistent screen state (`AppNavGraph.kt`, `MainNavGraph.kt`, `BottomBar.kt`, `Routes.kt`).
- **Input Validation**: Ensure valid inputs for workouts and exercises, including date formats and predefined muscle/training style lists (`WorkoutViewModel.kt`, `ExerciseViewModel.kt`).
- **Real-Time Updates**: Use Kotlin Flows for live database updates in the UI (`LogViewModel.kt`, `WorkoutViewModel.kt`, `WorkoutDao.kt`, `ExerciseDao.kt`).
- **Data Persistence**: Store user profiles, workouts, and exercises in a Room database with foreign key relationships (`AppDatabase.kt`, `DatabaseProvider.kt`, `User.kt`, `Workout.kt`, `Exercise.kt`).

## Architecture

The app follows the MVVM architecture, with the following key packages:

- **`data`**: Defines data models, Room database, DAOs, and API client (`User.kt`, `Workout.kt`, `Exercise.kt`, `AppDatabase.kt`, `DatabaseProvider.kt`, `UserDao.kt`, `WorkoutDao.kt`, `ExerciseDao.kt`, `WeatherApiClient.kt`, `UserPrefs.kt`).
- **`nav`**: Manages navigation graphs and bottom bar (`AppNavGraph.kt`, `AuthNavGraph.kt`, `MainNavGraph.kt`, `MainScreen.kt`, `BottomBar.kt`, `Routes.kt`).
- **`ui.auth`**: Handles user authentication (`AuthScreen.kt`, `AuthViewModel.kt`).
- **`ui.workout`**: Manages workout creation and editing (`WorkoutScreen.kt`, `WorkoutCard.kt`, `EditWorkoutDialog.kt`, `WorkoutViewModel.kt`).
- **`ui.exercise`**: Supports exercise logging (`ExerciseScreen.kt`, `ExerciseCard.kt`, `EditExerciseDialog.kt`, `ExerciseViewModel.kt`).
- **`ui.log`**: Displays workout and exercise history (`LogScreen.kt`, `WorkoutCard.kt`, `ExerciseCard.kt`, `LogViewModel.kt`).
- **`ui.settings`**: Manages user settings (`SettingsScreen.kt`, `SettingsViewModel.kt`).
- **`worker`**: Provides notification utilities (`NotificationHelper.kt`).

## Prerequisites

- **Android Studio**: Version 2023.3.1 or later (e.g., Android Studio Iguana).
- **JDK**: Version 17 or later.
- **Gradle**: Version 8.0 or later.
- **Android Device/Emulator**: API level 26 (Android 8.0 Oreo) or higher.
- **Internet Connection**: Required for weather API calls.

## Setup Instructions

1. **Clone the Repository**:
   ```bash
   git clone https://kmattox2@bitbucket.org/kmattox22/gaintrack.git
   cd gaintrack
   ```

2. **Open in Android Studio**:
   - Launch Android Studio and select `Open an existing project`.
   - Navigate to the cloned repository folder and open it.

3. **Sync Project with Gradle**:
   - Ensure `libs.versions.toml` and `build.gradle.kts` files are correctly configured (see dependencies below).
   - Click `Sync Project with Gradle Files` in Android Studio to download dependencies.

4. **Configure Emulator/Device**:
   - Set up an Android emulator or connect a physical device with API level 26+.
   - Enable internet access and notification permissions on the device.

5. **Build and Run**:
   - Select `Run > Run 'app'` in Android Studio to build and launch the app on Pixel 8 Pro API 35

## Third-Party Libraries

The project uses the following third-party libraries, configured in `libs.versions.toml` and `build.gradle.kts`:

- **Jetpack Navigation Compose** (`androidx.navigation:navigation-compose:2.8.9`):
  - Manages navigation between screens (`AppNavGraph.kt`, `MainNavGraph.kt`, `AuthNavGraph.kt`).
  - [Documentation](https://developer.android.com/jetpack/compose/navigation)

- **Kotlinx Serialization JSON** (`org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3`):
  - Supports JSON serialization/deserialization, potentially for future API extensions.
  - [Documentation](https://github.com/Kotlin/kotlinx.serialization)

- **Room** (`androidx.room:room-runtime:2.6.1`, `room-ktx:2.6.1`, `room-compiler:2.6.1`):
  - Provides local database persistence for users, workouts, and exercises (`AppDatabase.kt`, `DatabaseProvider.kt`, `UserDao.kt`, `WorkoutDao.kt`, `ExerciseDao.kt`).
  - [Documentation](https://developer.android.com/training/data-storage/room)

- **Material Icons Extended** (`androidx.compose.material:material-icons-extended:1.6.0`):
  - Extends Material Design icons for the bottom navigation bar (`BottomBar.kt`).
  - [Documentation](https://developer.android.com/jetpack/compose/designsystems/material)

- **Retrofit** (`com.squareup.retrofit2:retrofit:2.9.0`):
  - Handles HTTP requests for the Open-Meteo weather API (`WeatherApiClient.kt`).
  - [Documentation](https://square.github.io/retrofit/)

- **Gson Converter for Retrofit** (`com.squareup.retrofit2:converter-gson:2.9.0`):
  - Converts JSON weather API responses to Kotlin objects (`WeatherApiClient.kt`).
  - [Documentation](https://github.com/square/retrofit/tree/master/retrofit-converters/gson)

- **Gson** (`com.google.code.gson:gson:2.10.1`):
  - Parses JSON data for weather API responses (`WeatherApiClient.kt`).
  - [Documentation](https://github.com/google/gson)

## Plugins

The project uses the following Gradle plugins, configured in `build.gradle.kts`:

- **Kotlin Serialization Plugin** (`org.jetbrains.kotlin.plugin.serialization:2.0.21`):
  - Enables Kotlin serialization for JSON data handling.
  - [Documentation](https://kotlinlang.org/docs/serialization.html)

- **KSP (Kotlin Symbol Processing)** (`com.google.devtools.ksp:2.0.21-1.0.27`):
  - Processes annotations for Room database compilation (`AppDatabase.kt`).
  - [Documentation](https://kotlinlang.org/docs/ksp-overview.html)

## Android Manifest Permissions

The app declares the following permissions in the Android Manifest:

- **`android.permission.INTERNET`**:
  - Required for fetching weather data from the Open-Meteo API (`WeatherApiClient.kt`).
- **`android.permission.POST_NOTIFICATIONS`**:
  - Enables notifications for workout and exercise actions (`NotificationHelper.kt`).

## External Resources

- **Open-Meteo API**: Provides weather data for Towson, MD, displayed in the top bar (`WeatherApiClient.kt`).
  - [Documentation](https://open-meteo.com/)
  - Note: The API has a daily request limit, and calls are optimized to run once per screen composition.

- **Jetpack Compose**: The primary UI toolkit for building the app’s declarative UI (`MainActivity.kt`, `WorkoutScreen.kt`, etc.).
  - [Documentation](https://developer.android.com/jetpack/compose)

- **Android Notification System**: Used for creating notification channels and displaying notifications (`NotificationHelper.kt`).
  - [Documentation](https://developer.android.com/develop/ui/views/notifications)

- **Kotlin Coroutines and Flow**: Handles asynchronous operations and real-time data updates (`WorkoutViewModel.kt`, `LogViewModel.kt`, `WorkoutDao.kt`, `ExerciseDao.kt`).
  - [Documentation](https://kotlinlang.org/docs/coroutines-guide.html)

- **Material Design**: Provides theming and components for a consistent UI (`MaterialTheme` in composables, `BottomBar.kt`).
  - [Documentation](https://m3.material.io/)

## Project Structure

```
gaintrack/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/gaintrack/
│   │   │   │   ├── data/                   # Data models, Room database, API client
│   │   │   │   │   ├── exercise/           # Exercise models and DAO
│   │   │   │   │   ├── user/               # User models and DAO
│   │   │   │   │   ├── workout/            # Workout models and DAO
│   │   │   │   ├── nav/                    # Navigation graphs and bottom bar
│   │   │   │   ├── ui/
│   │   │   │   │   ├── auth/               # Authentication UI and ViewModel
│   │   │   │   │   ├── workout/            # Workout management UI and ViewModel
│   │   │   │   │   ├── exercise/           # Exercise logging UI and ViewModel
│   │   │   │   │   ├── log/                # Workout/exercise history UI and ViewModel
│   │   │   │   │   ├── settings/           # Settings UI and ViewModel
│   │   │   │   ├── worker/                 # Notification utilities
│   │   │   ├── res/                        # Resources (e.g., gaintrack_logo)
│   │   │   ├── AndroidManifest.xml         # Permissions and app configuration
├── gradle/                                 # Gradle configuration
├── build.gradle.kts                        # Project-level Gradle settings
├── app/build.gradle.kts                    # App-level Gradle settings
├── libs.versions.toml                      # Dependency versions
```

## Known Limitations

- **Open-Meteo API**: Has a daily request limit, which may cause weather data to fail if exceeded (`WeatherApiClient.kt`). Errors are handled gracefully by omitting the temperature display.
- **Notification Icon**: Uses `ic_launcher_round` as a placeholder (`NotificationHelper.kt`), which should be replaced with a custom icon for production.
- **Authentication Details**: `AuthScreen.kt` and `AuthViewModel.kt` were referenced but not provided, limiting insight into the login UI and logic (`AuthNavGraph.kt`).
- **Password Security**: User passwords are stored in plaintext (`User.kt`, `UserDao.kt`), posing a security risk. Hashing passwords (e.g., with BCrypt) is recommended for production.
- **Kotlinx Serialization**: The `kotlinx-serialization-json` library is included but not used in the provided files, suggesting potential future API extensions.
- **Database Migrations**: The Room database uses destructive migrations (`DatabaseProvider.kt`), suitable for development but requiring proper migrations in production to avoid data loss.

## Acknowledgments

- **Jetpack Compose Team**: For providing a modern UI toolkit.
- **Room, Navigation, and Retrofit Teams**: For robust persistence, navigation, and HTTP libraries.
- **Open-Meteo**: For providing free weather API access.
- **Google (Gson)**: For efficient JSON parsing.
- **Kotlin Team**: For Coroutines, Flow, and Serialization libraries.

---
*Generated on May 06, 2025*