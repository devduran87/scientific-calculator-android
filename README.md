# Scientific Calculator (Android)

A scientific calculator app for Android, built with **Kotlin**, styled after the iOS
Calculator's dark theme (orange operator keys, gray function keys, black background).

## Features

**Basic operations**
- Addition, subtraction, multiplication, division

**Scientific functions**
- Trigonometric: sin, cos, tan (input in degrees)
- Logarithmic: log (base 10), ln (natural log)
- Square root (√x)
- Exponentiation (xʸ)
- Factorial (x!)
- Plus/minus toggle and percent (%)

**Error handling**
User-friendly messages are shown (instead of crashing or showing `NaN`/`Infinity`) for:
- Division by zero → "Cannot divide by zero"
- log/ln of a value ≤ 0 → "Log undefined for values ≤ 0" / "Ln undefined for values ≤ 0"
- Square root of a negative number → "Cannot take sqrt of a negative number"
- Factorial of a negative or non-integer number → "Factorial needs a non-negative integer"
- tan of 90°, 270°, etc. → "Undefined for this angle"
- Numbers too large to compute (e.g. factorial > 170) → "Number too large"

The display text turns red and shows `Error` with the reason above it; pressing any digit
or AC clears the error and resumes normal use.

## Project structure

```
ScientificCalculator/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/scientificcalculator/
│       │   └── MainActivity.kt        # All calculator logic
│       └── res/
│           ├── layout/activity_main.xml   # UI layout
│           ├── values/{colors,strings,styles,themes}.xml
│           └── drawable/bg_button_*.xml   # Circular button backgrounds
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## How to open and run

1. Open **Android Studio** (Giraffe/Koala or newer recommended).
2. `File > Open` and select the `ScientificCalculator` folder.
3. If prompted, let Android Studio generate the Gradle wrapper / download Gradle 8.4.
4. Let Gradle sync finish (this downloads the AndroidX/Material dependencies — needs
   internet access the first time).
5. Run on an emulator or device: **Run > Run 'app'** (or the green ▶ button), min SDK 24
   (Android 7.0) and up.

## Pushing to GitHub

From inside the `ScientificCalculator` folder:

```bash
git init
git add .
git commit -m "Scientific calculator app - basic and scientific operations, error handling"
git branch -M main
git remote add origin https://github.com/<your-username>/<repo-name>.git
git push -u origin main
```

Then submit the repository link on Horizon as required.

## Notes / possible extensions

- Currently trig functions operate in **degrees** (matches the everyday-use convention);
  a Deg/Rad toggle could be added the same way the `+/-` button works if you want to
  support radians too.
- The calculator evaluates operations immediately (like the stock iOS/Android calculator)
  rather than parsing full expressions with operator precedence — this keeps the logic in
  `MainActivity.kt` easy to read and to explain in a viva/demo.
