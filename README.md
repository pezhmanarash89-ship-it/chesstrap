# Chess Academy (آکادمی شطرنج)

An offline-first native Android chess education app built with **Kotlin**, **Jetpack Compose (Material Design 3)**, **MVVM**, **Room**, and **DataStore**, inspired by clean modern chess interfaces and supporting complete **Persian (default, RTL)** and **English (LTR)** localization.

---

## Features

- **100% Offline Educational Library**
  - **54 Verified Chess Openings** across 6 ECO categories (Open Games, Semi-Open Games, Closed Games, Indian Defenses, Flank Openings, Other Systems), each with move-by-move explanations, strategic ideas, White/Black plans, key variations, common mistakes, and cross-linked traps.
  - **104 Verified Chess Traps** with setup moves, opponent mistake analysis, winning continuation, and sound defensive refutation, tagged by attacking side, tactical theme, difficulty, and classical status.
  - **20 Tactical & Opening Quizzes** combining interactive board-move challenges and multiple-choice questions with instant explanations and accuracy tracking.
- **Interactive Staunton Chessboard & Complete FIDE Rules Engine**
  - Bundled scalable vector Staunton chess pieces (`ic_piece_*.xml`) — no Unicode chess characters.
  - Enforces full FIDE rules: legal move generation, castling (kingside/queenside), en passant, pawn promotion dialog, check/checkmate/stalemate/insufficient material/50-move rule/threefold repetition, undo/redo, restart, board flip, and **FEN / PGN import & export**.
  - Board coordinates (`a–h`, `1–8`) and orientation (`h1` bottom-right light, `d1` White Queen, `d8` Black Queen) remain **always LTR** even when the app runs in Persian RTL mode.
  - Customizable board color themes (Chess.com Green, Classic Walnut, Ocean Slate, Tournament Sand) and piece styles.
- **Practice & Progress Tracking**
  - **7 Top-Level Sections**: Home (daily lesson, featured opening/trap, continue learning, progress summary), Openings, Traps, Practice Hub (Quizzes, Attack/Defend Trap Trainer, Opening Drills, FEN/PGN Sandbox), Favorites, My Progress, and Settings.
  - Offline Room database + DataStore preferences preserve progress, streaks, quiz scores, and favorites seamlessly across app restarts and language switches.

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 + Navigation Compose
- **Architecture**: MVVM + Repository Pattern + Kotlin Coroutines / Flow
- **Local Persistence**: Room Database (`Openings`, `Traps`, `Quizzes`, `Progress`, `Favorites`, `StudyHistory`) + Jetpack DataStore Preferences
- **Testing**: JUnit4 + Robolectric + Jetpack Compose UI Testing
- **Min SDK**: Android 8.0 (API 26) | **Compile/Target SDK**: 36

---

## Local Build & Testing

### Prerequisites
- JDK 17+
- Android SDK (API 36)

### Run Unit, Content Integrity & Robolectric UI Tests
```bash
./gradlew :app:testDebugUnitTest
```
The test suite verifies:
- Full FIDE chess engine rules (`ChessEngineTest`)
- All 54 openings, 104 traps (attack + defense lines + side parity + cross-links), and 20 quizzes (`ContentIntegrityTest`)
- Persian RTL / English LTR switching, always-LTR chessboard orientation, favorite persistence, opening step/variation exploration, and sandbox undo/redo (`ChessAcademyUiRobolectricTest`)

### Build Debug APK
```bash
./gradlew :app:assembleDebug
```
The generated APK will be located at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## GitHub Actions APK Artifact

This repository includes `.github/workflows/android-apk.yml`, which automatically runs `:app:testDebugUnitTest` and `:app:assembleDebug` on pushes/pull requests to `main`/`master` (or manual dispatch) and uploads `app-debug.apk` as the **`chess-academy-debug-apk`** workflow artifact.

### Pushing to `pezhmanarash89-ship-it/ChessAcademy`
```bash
git init
git branch -M main
git add .
git commit -m "Build complete offline Chess Academy Android app"
git remote add origin https://github.com/pezhmanarash89-ship-it/ChessAcademy.git
git push -u origin main
```
