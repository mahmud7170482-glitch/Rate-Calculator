# Invoice Calculator - Android App

A modern Android application built with Jetpack Compose and Material 3 for calculating invoices with tier-based rates, bonus products, PDF/JSON export, and receipt generation.

---

## 🚀 Building the APK via GitHub Actions (Automated CI/CD)

This repository includes a preconfigured GitHub Actions workflow located at `.github/workflows/build-apk.yml`.

### How to build and get your APK on GitHub:
1. **Push or Fork this project to GitHub**:
   - In Google AI Studio, use the **Settings** menu at the top-right and select **Push to GitHub** or **Export to ZIP** and push to your GitHub repo.
2. **Trigger Build**:
   - Every `push` to `main` or `master` automatically starts the build.
   - Alternatively, go to the **Actions** tab in your GitHub repository, click **Build Android APK** in the left sidebar, and click **Run workflow**.
3. **Download APK**:
   - Once the workflow completes (takes ~2-3 minutes), click on the completed run.
   - Under the **Artifacts** section at the bottom, download **`app-debug-apk`**.
   - Unzip the downloaded file to find `app-debug.apk` ready to install on your Android device!

---

## 💻 Building the APK Locally

### Requirements:
- **JDK 17 or 21**
- **Android SDK** (API 34/36)

### Steps:

1. **Clone the repository**:
   ```bash
   git clone https://github.com/<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```

2. **Restore debug keystore** (if `debug.keystore` is not already generated):
   ```bash
   # On Linux/macOS:
   base64 -d debug.keystore.base64 > debug.keystore

   # On Windows (PowerShell):
   [IO.File]::WriteAllBytes("debug.keystore", [Convert]::FromBase64String((Get-Content debug.keystore.base64)))
   ```

3. **Ensure environment file exists**:
   ```bash
   cp .env.example .env
   ```

4. **Build the Debug APK**:
   ```bash
   # Linux / macOS:
   chmod +x gradlew
   ./gradlew assembleDebug

   # Windows:
   .\gradlew.bat assembleDebug
   ```

5. **Locate APK**:
   The output APK will be generated at:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 📱 App Highlights
- **Jetpack Compose & Material 3** modern reactive UI
- **Tier-based rate calculations** & bonus items
- **Room Database** for persistent invoice records
- **Edge-to-Edge** layout with dark/light theme support
- **Export & Share** capabilities (PDF, JSON, CSV)
