# Key Mapper

An Android utility application built with modern Kotlin and Jetpack Compose that allows users to remap physical hardware buttons and use physical device gestures (like shaking) to trigger custom system actions.

## Features

* **Shake Gestures**: Trigger custom actions by shaking your device. Features adjustable sensitivity (Low, Medium, High) to prevent accidental triggers.
* **Hardware Button Mapping**: Intercept physical button presses (e.g., Volume Up / Volume Down) and remap them to execute custom actions.
* **Custom Actions**:
    * Wake Screen ON
    * Screen Sleep
    * Toggle Flashlight
    * Play / Pause Media
    * Mute / Unmute Ringer
* **Modern UI**: Built entirely with Jetpack Compose using a warm, minimalistic, and adaptive Material Design 3 interface.

## Tech Stack

* Kotlin
* Jetpack Compose (Material 3)
* Android Sensors API (Accelerometer)
* Android Architecture Components (ViewModel, StateFlow)
* SharedPreferences for local persistence
