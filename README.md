# J-2 Neural Assistant — Native Android Application (Kotlin & Jetpack Compose)

Welcome to **J-2 Neural Assistant**, an expandable personal AI assistant for Android built with Kotlin, Jetpack Compose, Material 3, and Google Gemini.

---

## Quick Features

1. **Futuristic Holographic UI**: Dark blue aesthetic with real-time animated Quantum Core visualizer that pulses to audio.
2. **Secure AI Engine**: Connects via **Firebase Vertex AI / Firebase AI Logic** with App Check (Play Integrity), ensuring **NO API keys are exposed** in your Android APK. Alternatively supports secure Cloud Run backend proxy.
3. **Dedicated Personality Module**: Fully editable system instructions module preserving your customized instructions across every conversation.
4. **Modular Tools Engine**: Dynamic plug-and-play architecture for device hardware (flashlight, battery, haptics, sensors), weather, notes, and external APIs.
5. **Voice & Multimodal Vision**: Native Android SpeechRecognizer for speech-to-text, TextToSpeech engine with custom pitch/rate, and Camera/Gallery image analysis.
6. **Persistent Memory**: Hybrid local Room database + cloud Firebase Firestore synchronization.

---

## How to Build & Install on a Real Device

### Prerequisites:
- **Android Studio Ladybug (2024.2+)** or newer.
- **JDK 17** configured in Android Studio.
- An Android device running **Android 8.0 (API 26)** or higher, or an Android Emulator.

### Step 1: Open in Android Studio
1. Download the ZIP file of this project or copy the files into a directory.
2. In Android Studio, click **File > Open** and select the root directory containing `settings.gradle.kts`.
3. Allow Gradle to sync dependencies automatically.

### Step 2: Configure Firebase (App Check & AI Logic)
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create or select your Firebase project.
3. Add an Android app with package name: `com.j2assistant.app`.
4. Download the `google-services.json` file and place it in the `app/` folder (`app/google-services.json`).
5. In Firebase Console:
   - Enable **Firebase Vertex AI** (or Firebase AI Logic).
   - Enable **App Check** with **Play Integrity** (or Debug Provider for testing).
   - Enable **Firestore Database** and **Firebase Authentication** (Anonymous or Email/Google).

### Step 3: Run & Generate APK
- **To test immediately**: Plug in your Android phone with USB Debugging enabled, select your device in Android Studio, and press **Run (Shift+F10)**.
- **To build an installable APK**:
  - Run terminal command:
    ```bash
    ./gradlew assembleDebug
    ```
  - Locate your APK at: `app/build/outputs/apk/debug/app-debug.apk`.
  - Transfer this APK to your phone and tap to install!

---

## Architectural Breakdown

- **`personality/`**: Dedicated, editable system instructions module. Preserves your custom prompt verbatim and injects it into every Gemini call.
- **`ai/`**: Manages secure AI communication via Firebase Vertex AI and proxy fallbacks.
- **`tools/`**: Extensible `J2Tool` interface and `ToolRegistry` for adding new capabilities in seconds without touching core code.
- **`memory/`**: Conversation history, persistent offline caching, and Firestore synchronization.
- **`audio/`**: Native voice capture, real-time waveform level analysis, and text-to-speech feedback.
- **`ui/`**: Jetpack Compose components, Quantum Core Canvas animation, and holographic styling.
