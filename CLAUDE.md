# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

WorkTime is an Android application built with Kotlin that tracks work hours and earnings in real-time. The app allows users to input shift times, hourly wages, and break schedules, then provides live updates on work progress and earnings.

**Core Features:**
- Real-time work progress tracking with percentage complete (to 3 decimal places)
- Live earnings calculation (to 2 decimal places)
- Break management with automatic time calculations
- Input validation for all time and wage inputs
- Material Design 3 UI with responsive layout

**Package Structure:**
- `com.aethrix.worktime` - Main application package
- `model/` - Data classes (WorkShift, Break, WorkStats)
- `util/` - Utility classes (TimeCalculator, InputValidator)
- `ui/home/` - Main time tracking interface
- `ui/adapter/` - RecyclerView adapters for breaks
- Uses Android Navigation Component with bottom navigation

## Build and Development Commands

**Build Commands:**
```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK  
./gradlew assembleRelease

# Clean build
./gradlew clean

# Install debug build to connected device
./gradlew installDebug
```

**Testing Commands:**
```bash
# Run unit tests
./gradlew test

# Run instrumentation tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run specific test class
./gradlew test --tests "ExampleUnitTest"
```

**Development Commands:**
```bash
# Lint check
./gradlew lint

# Generate lint report
./gradlew lintDebug

# Check dependencies for updates
./gradlew dependencyUpdates
```

## Architecture

**Navigation Structure:**
- Single Activity (`MainActivity`) with Navigation Component
- Bottom navigation with 3 tabs: Home, Dashboard, Notifications
- Navigation graph defined in `mobile_navigation.xml`

**UI Pattern:**
- Fragment-based UI with ViewBinding
- MVVM architecture using Android Architecture Components
- Each feature has Fragment + ViewModel pair
- LiveData for reactive UI updates

**Key Components:**
- `MainActivity.kt` - Single activity container with bottom navigation setup
- Fragment classes in `ui/[feature]/` directories
- ViewModels for business logic and state management
- Navigation handled via Navigation Component

**Build Configuration:**
- Gradle Version Catalog (`libs.versions.toml`) for dependency management
- Target SDK: 34, Min SDK: 21
- Uses Kotlin with Android extensions
- ViewBinding enabled for layout access

## Project Structure Notes

**Generated Files:**
- ViewBinding classes auto-generated from XML layouts
- Navigation args classes generated from navigation graph

**Resource Organization:**
- Layouts in standard Android structure (`res/layout/`)
- Navigation graph in `res/navigation/mobile_navigation.xml`
- App icons and drawables in appropriate density folders