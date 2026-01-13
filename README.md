# Notepad

A simple, clean notepad app for Android built with Kotlin and Jetpack Compose.

## Features

- **Create & Edit** - Write plain text notes with no formatting distractions
- **Save Files** - Save notes as `.txt` files with custom names
- **Open Files** - Browse and open your saved notes
- **Delete Files** - Long-press any note to delete it
- **Material Design 3** - Modern UI with support for light/dark themes and dynamic colors

## Screenshots

The app features two main screens:

1. **File List** - Shows all your saved notes with timestamps and file sizes
2. **Editor** - Full-screen text editor with save functionality

## Requirements

- Android 7.0 (API 24) or higher
- Android Studio Hedgehog (2023.1.1) or newer

## Building the App

### From Android Studio

1. Open Android Studio
2. Select **File → Open** and navigate to this project folder
3. Wait for Gradle sync to complete
4. Click the green **Run** button or press `Ctrl+R` / `⌘R`

### Build APK

To generate an installable APK file:

1. Go to **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. Find the APK at `app/build/outputs/apk/debug/app-debug.apk`

## Project Structure

```
app/src/main/java/com/notepad/
├── MainActivity.kt          # App entry point and navigation
├── data/
│   └── FileRepository.kt    # File I/O operations
├── viewmodel/
│   └── NotepadViewModel.kt  # UI state management
└── ui/
    ├── theme/
    │   ├── Color.kt         # Color definitions
    │   ├── Theme.kt         # Material 3 theme setup
    │   └── Type.kt          # Typography
    ├── screens/
    │   ├── FileListScreen.kt    # Home screen with file list
    │   └── EditorScreen.kt      # Text editor screen
    └── components/
        └── FileItem.kt      # Reusable file list item
```

## Architecture

The app follows the **MVVM** (Model-View-ViewModel) architecture pattern:

- **Model** - `FileRepository` handles all file system operations
- **View** - Compose UI screens observe state and render UI
- **ViewModel** - `NotepadViewModel` manages UI state and business logic

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Design System**: Material Design 3
- **Navigation**: Navigation Compose
- **Async**: Kotlin Coroutines & Flow
- **Architecture**: MVVM with AndroidViewModel

## File Storage

Notes are stored as `.txt` files in the app's internal storage directory:
```
/data/data/com.notepad/files/
```

This location is private to the app and doesn't require any storage permissions.

## License

This project is open source and available under the MIT License.
