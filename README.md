<div align="center">

# 📘 LinguaQuest

### *Learn Words. Master Language.*

**An AI-powered vocabulary quiz app for Android**

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00)
![Backend](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-6A3FC4)

</div>

---

## ✨ Features

| | Feature | Description |
|---|---|---|
| 🔐 | **Sign-in** | Email/password, Google Sign-In and password reset |
| 📝 | **Quiz** | 10 random, unique questions filtered by category and difficulty |
| 🌐 | **Urdu translation** | On-demand, on-device translation with Google ML Kit |
| 📊 | **Results** | Score, percentage and progress bar |
| 🤖 | **AI Study Coach** | Gemini explains the words you got wrong |
| 🕘 | **History** | Your last 20 attempts, with saved AI feedback |

## 🧭 App Flow

```mermaid
flowchart LR
    A[Splash] --> B{Signed in?}
    B -- No --> C[Login]
    B -- Yes --> D[Home]
    C --> D
    D --> E[Quiz] --> F[Result + AI Coach]
    D --> G[History] --> F
```

## 🛠️ Tech Stack

| Tool | Version |
|---|---|
| Android Gradle Plugin | 8.2.2 |
| Gradle | 8.7 |
| JDK | 17 or 21 |
| Compile / Target SDK | 34 |
| Minimum SDK | 24 (Android 7.0) |
| Firebase BoM | 34.0.0 |
| ML Kit Translate | 17.0.3 |

## 🚀 Getting Started

**You need:** Android Studio Hedgehog or newer, a Firebase project, and a device or emulator with Google Play.

1. Open the `LinguaQuest` folder in Android Studio.
2. In Firebase, add an Android app with the package `com.fiore.linguaquest`.
3. Enable **Authentication** (Email/Password and Google).
4. Add your debug **SHA-1** and **SHA-256** fingerprints.
5. Create a **Cloud Firestore** database.
6. Set up **AI Logic** with the Gemini Developer API.
7. Download `google-services.json` into `app/`.
8. Publish the rules from `firestore.rules`.
9. Sync and click **Run ▶**.

### Load the sample questions

1. In the Firestore rules, under `questions`, temporarily use `allow write: if request.auth != null;`
2. Sign in and tap **Upload Sample Questions**.
3. Restore `allow write: if false;`

| Category | Difficulty | Questions |
|---|---|---|
| General Vocabulary | Easy | 10 |
| Daily Conversation | Easy | 10 |
| Academic English | Medium | 10 |
| Science | Medium | 10 |
| Technology | Medium | 10 |

## 🗂️ Project Structure

```text
app/src/main/
├── java/com/fiore/linguaquest/
│   ├── Base.java              # Shared UI and Firebase helpers
│   ├── SplashActivity.java    # Animated launch screen
│   ├── LoginActivity.java     # Authentication
│   ├── MainActivity.java      # Home, quiz and translation
│   ├── ResultActivity.java    # Score and AI Study Coach
│   └── HistoryActivity.java   # Past attempts (RecyclerView)
├── res/                       # Layouts, drawables, values
└── assets/questions.txt       # Sample questions
```

## 🔥 Database

```text
users/{uid}                     email, name, createdAt
└── quizAttempts/{attemptId}    score, totalQuestions, correctAnswers,
                                wrongAnswers, percentage, wrongWords,
                                category, difficulty, timestamp, aiFeedback
questions/{questionId}          id, word, question, options,
                                correctAnswer, category, difficulty
```

## 🔒 Security

- Each learner can access only their own profile and attempts.
- Questions are read-only for signed-in users, except during setup.
- No Gemini API key is written in the source code.

## 🩺 Troubleshooting

| Problem | Fix |
|---|---|
| Invalid Gradle JDK | Choose **Use Embedded JDK** |
| `reference to R is ambiguous` | Add `import com.fiore.linguaquest.R;` to the file |
| `google-services.json is missing` | Place the file in `app/` |
| Run button disabled | Sync Gradle, then select the `app` configuration and a device |
| Google Sign-In error 10 | Check the SHA-1 fingerprint |
| AI unavailable | Check AI Logic and `gemini_model` in `values.xml` |

## 📸 Screenshots

*Add screenshots of the Login, Quiz, Result and History screens here.*

## 🔮 Future Improvements

- Repository layer with ViewModel and LiveData
- Hard-level questions
- Fuller performance logging
- Automated tests

---

<div align="center">

**Developed by Fiore** · BS Computer Science, KICSIT

</div>
