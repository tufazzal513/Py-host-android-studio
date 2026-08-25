# PY LOCALHOST 🐍📱
**A Real, Native Android Python Development Environment & Localhost Server Runner**

PY LOCALHOST (Package: `com.localhost.py`) is a complete, production-oriented Native Android application built with **Kotlin**, **Jetpack Compose**, and an embedded **Python 3.11/3.12/3.13 Runtime architecture**.

---

## 🚀 Key Features

- **📱 100% Native Jetpack Compose Interface**: Studio-inspired dark IDE theme with multi-tab editor, syntax highlighting, line numbers, search & replace, and file tree.
- **⚡ Embedded On-Device Python Runtime**: Runs Python directly on Android CPU/RAM using Chaquopy / process execution without requiring external cloud servers.
- **🔄 Long-Running Foreground Services**: Run Telegram bots, Discord bots, Flask web servers, FastAPI APIs, and automation scripts continuously even when minimized.
- **🌐 Local Web Server Discovery**: Automatically detects running HTTP ports (5000, 8000, 8080) and displays local loopback (`http://127.0.0.1:8000`) and LAN (`http://192.168.x.x:8000`) access URLs.
- **📦 Smart Dependency Management**: Parses and installs `requirements.txt` packages using embedded pip installer with wheel compatibility verification.
- **🐙 Git & GitHub Integration**: Clone public repositories, create branches, commit, push, pull, and inspect diffs on mobile via embedded JGit engine.
- **🛡️ Sandbox & Zip Traversal Security**: Strict path validation prevents `../` zip slip attacks during archive import/export.
- **📊 Real-time Process & Resource Monitor**: Live CPU percentage, memory allocation (RAM in MB), execution uptime, and multi-channel logging (stdout, stderr, errors, git).

---

## 🛠️ Android Studio Clone & Build Instructions

This repository is ready to clone and run in Android Studio:

### 1. Clone into Android Studio
1. Open **Android Studio** (Ladybug / Hedgehog / Iguana / Koala / Meerkat).
2. Choose **File → New → Project from Version Control...** (or **Get from VCS** on the Welcome screen).
3. Paste your repository URL: `https://github.com/your-username/py-localhost.git`
4. Click **Clone**.

### 2. Gradle Sync & Build
1. Android Studio automatically starts **Gradle Sync** with JDK 17+.
2. Once sync finishes, choose the `:app` run configuration in the toolbar.
3. Select an Android device or emulator running **Android 8.0 (API 26) or higher** (Target SDK 35).
4. Click **Run (Shift + F10)**.

### 3. Command Line Build (Local or CI)
```bash
# Make gradlew executable
chmod +x gradlew

# Run unit tests
./gradlew testDebugUnitTest

# Assemble Debug APK
./gradlew assembleDebug
```
The resulting APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 🏗️ Project Architecture

```
py-localhost/
├── app/
│   ├── build.gradle.kts           # AGP + Kotlin + Compose + Chaquopy plugin configuration (com.localhost.py)
│   ├── proguard-rules.pro         # Proguard/R8 rules for JGit and Python runtime
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml # Permissions (Foreground Service, Network, Notifications)
│       │   ├── java/com/localhost/py/
│       │   │   ├── PyLocalhostApplication.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── theme/           # Compose Material3 Theme, Colors & Typography
│       │   │   ├── domain/model/    # Project, FileItem, ProcessState, GitStatus data classes
│       │   │   ├── runtime/         # PythonRuntimeManager, ProcessManager & Stdout redirection
│       │   │   ├── service/         # PythonExecutionService (Foreground Service + Notification)
│       │   │   ├── storage/         # ProjectStorageManager (SAF, ZIP Security, File Ops)
│       │   │   ├── git/             # GitManager (JGit Clone, Commit, Branch, Pull)
│       │   │   ├── terminal/        # TerminalEngine (REPL & Process Shell)
│       │   │   └── ui/screens/      # HomeScreen, EditorScreen, Dashboard, Terminal, Git, Logs
│       │   └── res/                 # Vector drawables, themes, strings, file providers
│       └── test/                    # Unit tests (Zip security, project creation, dependencies)
├── gradle/
│   ├── libs.versions.toml           # Version Catalog
│   └── wrapper/
├── .github/workflows/
│   ├── android-build.yml            # CI build & APK artifact upload
│   └── android-release.yml          # Release packaging workflow
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## 🔒 Security & Android Restrictions
- **No Path Traversal**: ZIP entries are validated with canonical path assertions before extraction.
- **Secret Masking**: Tokens, passwords, and `.env` secrets are sanitized from logs.
- **Battery Optimization**: Detailed guidance provided to users for disabling aggressive vendor battery killing for long-running services.
- **Realistic Mobile Python**: Clear error reporting for C-extension binary wheels not compiled for Android ABIs (`arm64-v8a`, `armeabi-v7a`, `x86_64`).

---

## 📄 License
Released under the **MIT License**.
