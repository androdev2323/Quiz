# Quiz Arena 🏆

**Quiz Arena** is a premium, high-fidelity Android application built with Jetpack Compose, following modern MVVM architecture guidelines and Android development best practices.

Yt Preview:- https://youtube.com/shorts/532UeLGJV_Q
---

## 🚀 Key Features

### 1. Smart Loading & Splash Transition
* Smoothly animates the splash progress bar to `90%` while loading.
* Automatically accelerates the final `10%` and transitions immediately once Retrofit successfully returns data.

### 2. Horizontal Question Pager
* Uses Jetpack Compose `HorizontalPager` to slide between questions.
* **Review Mode**: Users can swipe backward freely to review answered questions.
* **Safety Lock**: Swiping forward past the current unanswered question is locked to prevent skipping.

### 3. Segmented Progress & countdown Timer
* **Unified Track**: The progress bar is segmented by total questions.
* **Visual Diagnostics**: Completed segments instantly turn **Green** (correct answer) or **Red** (incorrect answer/skipped).
* **2-Second Countdown**: The active question features a purple countdown timer. If the 2 seconds lapse without input, the question registers as skipped (`-1`) and pages forward automatically.

### 4. Pulsating Streak Feedback
* When a user reaches a streak of **greater than 3**, the streak fire emoji (`🔥`) starts pulsating continuously using infinite micro-animations, and the text color shifts to a hot red.

### 5. Summary & Restart Screens
* Shows comprehensive final stats:
  * **Final Score** (e.g. `8 / 10`)
  * **Max Consecutive Streak** achieved during the run
  * **Total Skipped Questions** (either manually skipped or timed out)
* Option to reset state and restart the quiz with a clean deck.

---

## 🛠 Tech Stack & Architecture

* **UI Layer**: Jetpack Compose, Material Design 3, Compose Animations, Foundation Pager.
* **Architecture**: MVVM (Model-View-ViewModel) with Unidirectional Data Flow (UDF) managed via Kotlin state flows.
* **Dependency Injection**: Dagger Hilt (`@HiltViewModel`, `@AndroidEntryPoint`).
* **Asynchronous Execution**: Kotlin Coroutines & Flow.
* **Networking**: Retrofit, Kotlinx Serialization, and OkHttp.

---

## 📂 Project Structure

```text
app/src/main/java/com/example/quiz/
│
├── data/                  # Remote API endpoints and Repository implementations
│   ├── remote/
│   └── repository/
│
├── domain/                # Data models and Repository definitions
│   ├── Model/
│   └── repository/
│
├── di/                    # Dagger Hilt dependency modules
│   └── RetrofitModule.kt
│
└── presentation/          # Composable screens and ViewModel architecture
    └── QuizScreen/
        ├── QuizScreen.kt
        ├── QuizScreenState.kt
        ├── QuizScreenViewmodel.kt
        └── components/
            ├── ProgressBar.kt          # Segmented progress/timer bar
            ├── QuizGameplayScreen.kt   # HorizontalPager gameplay UI
            ├── QuizSuccessScreen.kt    # Stats summary / restart screen
            └── SplashLoadingScreen.kt  # Loading indicator splash UI
```

