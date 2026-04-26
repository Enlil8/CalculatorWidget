# One UI 8 Calculator Widget

> Android 16 · Jetpack Compose · Glance · Material You · Glassmorphism

A home screen calculator widget built with One UI 8 design language — glassmorphism
container, squircle buttons, Material You dynamic colors, and haptic feedback.

---

## Get the APK via GitHub Actions (no local setup needed)

### Step 1 — Create the repository

1. Go to **github.com → New repository**
2. Name it `CalculatorWidget`, set it to **Private** (or Public)
3. Do **not** initialize with a README

### Step 2 — Push the source code

```bash
# Unzip the project
unzip CalculatorWidget_OneUI8.zip
cd CalculatorWidget

# Initialize git and push
git init
git add .
git commit -m "Initial commit — One UI 8 Calculator Widget"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/CalculatorWidget.git
git push -u origin main
```

### Step 3 — Watch the build run

1. Open your repo on GitHub
2. Click the **Actions** tab
3. You'll see **"Build & Release APK"** running automatically
4. Wait ~3–4 minutes for it to complete ✅

### Step 4 — Download the APK

1. Click the completed workflow run
2. Scroll to **Artifacts** at the bottom
3. Download **`CalculatorWidget-debug`**
4. Unzip it → you get `app-debug.apk`

### Step 5 — Install on your phone

```
# Via ADB (cable)
adb install app-debug.apk

# Or: copy to phone storage, tap it, allow "Install unknown apps"
```

---

## Optional: Signed Release APK

For a proper signed release APK (required for Play Store), add these
**GitHub Secrets** to your repo (`Settings → Secrets → Actions`):

| Secret name | Value |
|---|---|
| `SIGNING_KEY_BASE64` | Your keystore file, base64-encoded (see below) |
| `KEY_ALIAS` | Your key alias |
| `KEY_STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Key password |

### Generate a keystore (one-time setup)

```bash
# Generate keystore
keytool -genkey -v \
  -keystore calculator-widget.jks \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias calculator-key

# Base64-encode it for the GitHub Secret
base64 -i calculator-widget.jks | pbcopy   # macOS (copies to clipboard)
base64 -i calculator-widget.jks            # Linux (print to terminal)
```

Paste the base64 output as the `SIGNING_KEY_BASE64` secret.

---

## Release a new version

Tag a commit to trigger an automatic GitHub Release with the APK attached:

```bash
git tag v1.0.0
git push origin v1.0.0
```

The Actions workflow will:
1. Build + sign the APK
2. Create a GitHub Release named `Calculator Widget v1.0.0`
3. Attach the signed APK for direct download

---

## Project structure

```
CalculatorWidget/
├── .github/workflows/build.yml           ← CI/CD pipeline
├── app/
│   ├── build.gradle.kts                  ← Dependencies, API 36 config
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/oneui/calculatorwidget/
│           ├── CalculatorApp.kt          ← Material You DynamicColors init
│           ├── glance/
│           │   └── CalculatorWidget.kt   ← Glance widget UI (responsive)
│           ├── provider/
│           │   └── CalculatorWidgetReceiver.kt  ← AppWidgetProvider + haptics
│           ├── logic/
│           │   └── CalculatorEngine.kt   ← Pure Kotlin arithmetic
│           └── ui/
│               ├── MainActivity.kt       ← Full-screen Compose app
│               └── theme/               ← Material You + typography
└── settings.gradle.kts
```

---

## Requirements

- **minSdk 31** (Android 12) — VibratorManager, Material You
- **targetSdk 36** (Android 16) — edge-to-edge, 16 KB page size
- **Android Studio Ladybug** (2024.2+) or newer to build locally
