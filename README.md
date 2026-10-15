# Platypus Android

Jetpack Compose starter using Material 3, dynamic colors, dark mode, edge-to-edge
layout, previews, and Material icons (including the extended icon set).

## Included libraries

- Compose dependencies aligned with the Compose BOM.
- Lifecycle-aware state collection, ViewModels, and Kotlin coroutines/Flow.
- Kotlin serialization compiler plugin and JSON runtime.
- Navigation Compose for routing and Preferences DataStore for local settings.
- JUnit, coroutine test utilities, and Compose UI testing.

AGP 9 provides built-in Kotlin support; no `org.jetbrains.kotlin.android` plugin
is needed. Compose and serialization plugins match AGP's Kotlin version. Versions
are centralized in `gradle/libs.versions.toml`. Existing SDK targets are unchanged.

## JSON

Annotate models with `@Serializable` and use the shared `data/AppJson.kt` instance:

```kotlin
import kotlinx.serialization.encodeToString

val json = AppJson.encodeToString(WelcomeMessage("Platypus"))
val message = AppJson.decodeFromString<WelcomeMessage>(json)
```

The starter screen demonstrates both operations in a `viewModelScope` coroutine
and collects its `StateFlow` using `collectAsStateWithLifecycle()`.

## Build and test

Use Android Studio's Gradle JDK (configured by the project's daemon JVM settings)
and install Android SDK 37.

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

The second command requires an emulator or device running API 36 or newer.
