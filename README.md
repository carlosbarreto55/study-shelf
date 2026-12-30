# StudyShelf

A tablet-first Android study planner built with **Jetpack Compose**, **Kotlin**, **MVI**, **Room**, and **Hilt**. Designed around a calm pastel-blush and berry aesthetic, StudyShelf is **100% customizable** so you can organize any exam, certification, or self-study plan at your own pace.

---

## Features

- **Tablet-First Adaptive UI:** Two-column layout (`>= 840.dp`) tailored for tablets in landscape and split-screen (`resizeableActivity="true"`), while gracefully stacking on smaller screens.
- **4-Step Onboarding with Live Preview:** Configure your plan name, optional exam countdown date, daily study hour target, weekly study days, custom subjects (with an 8-color pastel palette), and optional initial goals—all previewed live on the right pane.
- **Daily Schedule & Weekly Calendar Strip:** Navigate week by week (`Sun`–`Sat`) with visual indicators for scheduled days, create/edit/delete goals and subjects inline, and see carried-over pending goals directly in your daily view.
- **One-Tap Resilient Session Timer:** Tap any study goal card to start timing immediately. Uses a monotonic clock (`SystemClock.elapsedRealtime()`) so elapsed time remains accurate across pause/resume, screen sleep, or split-screen multitasking.
- **Session Completion & Pending Carry-Over:** When finishing a session, mark whether you **completed everything** or **left something pending** (with an optional note). Incomplete goals automatically appear in the **"Ficou faltando"** backlog card for quick resumption.
- **Daily Target Progress Ring:** Displays time studied today, dynamically calculates remaining hours/minutes to reach your daily target, and lets you adjust the target on the fly with `−` / `+` steppers.
- **Question Tracking:** Log total, correct, and wrong questions either when finishing a study session or directly from the Summary section, with automatic field calculation and live accuracy percentage.
- **Multiple Study Plans:** Create, switch between, edit, and delete multiple independent study plans (each with its own subjects, schedule, daily targets, sessions, and analytics).
- **Interactive Canvas Donut Charts:** View **Study Time & Questions by Subject** (with ranked legends, percentage bars, and per-subject question counts/accuracy) and **Questions** (overall accuracy rate + per-subject breakdown), filterable across **Day**, **Week**, and **Full Plan**.
- **Fully Customizable Anytime:** Update plan details, exam date, default daily target, and subjects anytime from the Dashboard header.

---

## Tech Stack & Architecture

- **Language:** Kotlin (`2.2.10`) + Coroutines & Flow
- **UI:** Jetpack Compose (BOM `2025.10.00`), Material 3, custom `Canvas` progress ring & donut charts
- **Presentation Pattern:** MVI (`UiState`, `UiIntent`, `UiEffect`) via a reusable `MviViewModel`
- **Local Persistence:** Room (`2.8.2`) with KSP (`StudyPlan`, `DailyTargetOverride`, `Subject`, `StudyGoal`, `StudySession`, `QuestionLog`)
- **Dependency Injection:** Hilt (`2.57.2`) + `hilt-navigation-compose`
- **Navigation:** Jetpack Navigation Compose (`2.9.5`)
- **Testing:** JUnit 4 + `kotlinx-coroutines-test` with an in-memory `FakeStudyRepository`

---

## Project Structure

```text
app/src/main/java/com/studyshelf/app/
├── core/
│   ├── designsystem/   # Pastel/berry palette, typography, theme, Canvas ProgressRing & DonutChart
│   ├── di/             # Hilt DatabaseModule & RepositoryModule
│   ├── mvi/            # Base MviViewModel (StateFlow + Channel effects)
│   ├── time/           # Injectable TimeProvider backed by SystemClock.elapsedRealtime()
│   └── util/           # Duration, stopwatch, and date formatters
├── data/
│   ├── local/          # Room entities, DAOs, converters, StudyShelfDatabase
│   ├── mapper/         # Entity <-> Domain mappers
│   └── repository/     # StudyRepositoryImpl
├── domain/
│   ├── model/          # Clean domain models & analytics aggregations
│   └── repository/     # StudyRepository interface
├── feature/
│   ├── onboarding/     # 4-step Onboarding MVI flow + live tablet preview pane
│   └── dashboard/      # Tablet Dashboard, timer card, pending backlog, summary charts & dialogs
└── navigation/         # AppRootViewModel & StudyShelfRoot NavHost
```

---

## Quick Install (APK via ADB)

Want to install StudyShelf without building the project? Download the prebuilt APK from the [latest GitHub Release](https://github.com/carlosbarreto55/study-shelf/releases/latest) and install it with `adb` (requires Android 8.0+ / API 26+):

```bash
curl -L -o StudyShelf-v1.1.0.apk https://github.com/carlosbarreto55/study-shelf/releases/latest/download/StudyShelf-v1.1.0.apk
adb install -r StudyShelf-v1.1.0.apk
```

---

## Getting Started

### Prerequisites
- **Android Studio** (Ladybug or newer recommended)
- **JDK 17**
- **Android SDK 36** (`minSdk 26`, `targetSdk 36`)

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/carlosbarreto55/study-shelf.git
   cd study-shelf
   ```
2. Open the project in **Android Studio**, select a Tablet emulator (e.g., *Pixel Tablet*) or physical device, and click **Run (`app`)**.

### Run Tests & Build Debug APK via CLI
```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```
