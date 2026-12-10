# Calculator

A clean, no-nonsense Android calculator written in Kotlin, with light and dark themes, a running history of your calculation, and a landscape layout.

![Calculator screenshot](img.png)

## Features

- **Chained calculations**: `2 + 3 × 4 =` evaluates left to right, showing each intermediate result as you go.
- **Calculation history**: the line above the result shows what you've entered so far.
- **Change your mind**: press a different operator straight away and it replaces the last one.
- **Keep going after `=`**: press an operator to carry on from the result, or type a number to start fresh.
- **Full precision**: results are displayed to 6 decimal places, but the full value is kept for the next step, so `1 ÷ 3 = × 3` gives exactly `1`.
- **Big and tiny numbers**: shown in scientific notation (`1.5E20`) rather than overflowing the screen.
- **Graceful errors**: dividing by zero or overflowing shows `Error` instead of crashing; the next key press clears it.
- **Dark mode**: follows your phone's theme until you pick one in Settings.
- **Remembers where you were**: rotations and app restarts don't lose your calculation.
- **Portrait and landscape** layouts.
- **Screen reader friendly**: operator buttons have spoken labels.

## How it's built

| Area | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Android Views with ViewBinding, Material 3 |
| Min / target SDK | 25 (Android 7.1) / 36 |
| Build | Gradle 9.9, Android Gradle Plugin 9.5 |
| Tests | JUnit 4 |

All the calculator logic lives in [`CalculatorEngine`](app/src/main/java/com/felstar/calculator/CalculatorEngine.kt), a plain Kotlin class with no Android dependencies, so it can be unit tested without an emulator. The activities only forward button presses to the engine and display its output.

```text
app/src/main/java/com/felstar/calculator/
├── CalculatorEngine.kt     # calculator state machine (pure Kotlin)
├── MainActivity.kt         # keypad UI, saves/restores state
├── ChangeThemeActivity.kt  # dark mode setting
├── ThemePrefs.kt           # theme persistence + edge-to-edge insets
└── CalculatorApp.kt        # applies the saved theme at startup
```

## Building and running

You'll need a standard JDK 17 or newer and the Android SDK (platform 36). The easiest route is to open the project in Android Studio and press Run.

From the command line:

```bash
./gradlew assembleDebug          # build the debug APK
./gradlew installDebug           # install it on a connected device or emulator
./gradlew testDebugUnitTest      # run the unit tests
```

### Running on an emulator

In Android Studio, open **Device Manager** (phone icon on the right sidebar) to create or start a virtual device, or just press **Run** and pick one.

From the command line, list your virtual devices and start one by name. `emulator.exe` exits immediately if you don't give it `-avd`:

```bash
$ANDROID_HOME/emulator/emulator -list-avds
$ANDROID_HOME/emulator/emulator -avd Pixel_8 &
./gradlew installDebug
```

Then tap the Calculator icon on the emulator.

> **Note:** GraalVM JDKs won't work: their `jlink` can't produce the JDK image the Android build needs. Use Android Studio's bundled JDK or any regular OpenJDK build.

## Tests

[`CalculatorEngineTest`](app/src/test/java/com/felstar/calculator/CalculatorEngineTest.kt) covers chaining, continuing after `=`, operator swapping, decimal entry, delete, divide by zero, overflow, number formatting (including on devices set to comma-decimal languages such as German), and saving/restoring state.
