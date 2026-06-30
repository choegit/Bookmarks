# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project state

This is a freshly-scaffolded Android Studio project (the default Empty Compose Activity template) under the `com.example.bookmarks` namespace. There is no Bookmarks feature code yet — `MainActivity` just renders a "Hello Android!" `Greeting`. Treat new feature work as building from this template, not modifying an existing app.

## Stack

- **Language:** Kotlin 2.0.21, JVM target 11
- **UI:** Jetpack Compose (Material 3), single-activity architecture (`MainActivity` extends `ComponentActivity`, edge-to-edge enabled)
- **Build:** Gradle Kotlin DSL with a version catalog. SDK: min 34, target/compile 36 (`compileSdk { version = release(36) }` — note the newer block syntax, not the legacy `compileSdk = 36`)
- **Module layout:** single `:app` module
- Dependencies and versions are centralized in `gradle/libs.versions.toml` and referenced as `libs.*` aliases in `app/build.gradle.kts`. Add new libraries to the catalog rather than hardcoding coordinates in the build file.

## Commands

Use the Gradle wrapper. On Windows shells invoke `./gradlew` (the Bash tool) or `gradlew.bat` (PowerShell).

- Build debug APK: `./gradlew assembleDebug`
- Full build + checks: `./gradlew build`
- Install on a connected device/emulator: `./gradlew installDebug`
- Unit tests (JVM, `app/src/test`): `./gradlew test` — or `./gradlew testDebugUnitTest`
- Single unit test: `./gradlew testDebugUnitTest --tests "com.example.bookmarks.ExampleUnitTest"` (append `.methodName` for one method)
- Instrumented tests (require a device/emulator, `app/src/androidTest`): `./gradlew connectedAndroidTest`
- Clean: `./gradlew clean`

`local.properties` (gitignored) holds the local `sdk.dir`; it must exist for builds to find the Android SDK.

## Conventions

- UI is built with `@Composable` functions; pair public composables with a `@Preview` composable for IDE preview (see `MainActivity.kt`).
- Theming lives in `app/src/main/java/com/example/bookmarks/ui/theme/` (`Theme.kt`, `Color.kt`, `Type.kt`). Wrap screen content in `BookmarksTheme { ... }`.
- Tests split by type: pure-JVM logic in `src/test`, Android-dependent/UI tests in `src/androidTest` (Espresso + Compose UI test).