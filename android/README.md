# Screen Context AI — Android Companion

Displays suggestions from the desktop app in real-time via Firestore.

## Setup

### 1. Add the android/ folder to your project
Drop the `android/` folder into your existing `ai-assistant-screen-context/` project root.

### 2. Add google-services.json
- Go to Firebase Console → Project Settings → Your apps
- Click "Add app" → Android
- Package name: `com.screencontext.android`
- Download `google-services.json`
- Place it at: `android/app/google-services.json`

### 3. Open in Android Studio
- File → Open → select the `android/` folder
- Let Gradle sync
- Android Studio will detect it as a separate Android project

### 4. Run on emulator
- Tools → Device Manager → Create Device
- Pick any Pixel device, API 26+
- Hit the Run button

## Project Structure

```
android/
├── build.gradle.kts               # Root build file
├── settings.gradle.kts            # Includes :app module
├── app/
│   ├── build.gradle.kts           # App dependencies
│   ├── google-services.json       # YOU ADD THIS — from Firebase Console
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/screencontext/android/
│           ├── MainActivity.kt
│           ├── data/
│           │   ├── Suggestion.kt          # Data model
│           │   └── SuggestionsViewModel.kt # Firestore real-time listener
│           └── ui/
│               ├── SuggestionsScreen.kt   # Main UI
│               └── theme/
│                   └── Theme.kt           # Matches desktop colors
```

## How it works
- `SuggestionsViewModel` opens a Firestore real-time listener on the `suggestions` collection
- New suggestions from the desktop appear instantly — no polling, no refresh needed
- Suggestions are ordered newest-first by timestamp
