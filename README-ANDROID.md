# Sign Korean Android

Phase 1 establishes a single-module Kotlin and Jetpack Compose Android app. UI text is resource-backed, with English as the default locale and a Japanese resource set. The initial manifest requests no permissions.

## Build

Use JDK 17 and Android SDK Platform 36. The project uses the Gradle wrapper:

```powershell
./gradlew.bat testDebugUnitTest
./gradlew.bat assembleDebug
```

The app module exposes the standard `debug` and `release` variants. Dependency and plugin versions live in `gradle/libs.versions.toml`.

## Phase 1 contract check

```powershell
./scripts/verify-phase1.ps1
```
