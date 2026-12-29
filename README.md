# LinguaQuest: Learn Words. Master Language.
Java Android vocabulary quiz with Firebase Auth, Firestore, ML Kit Urdu translation and a Gemini study coach.

## Requirements
Android Studio Hedgehog or newer, JDK 17/21, AGP 8.2.2, Gradle 8.7, SDK 34, min SDK 24. Not yet build-tested.

## Setup
1. Create a Firebase project; add Android app `com.fiore.linguaquest`.
2. Authentication: enable Email/Password and Google.
3. Add your debug SHA-1 and SHA-256 (`./gradlew signingReport`, or the Gradle tool window).
4. Create Firestore.
5. AI Logic: choose Gemini Developer API. Never paste an API key into the code.
6. Download `google-services.json` (after steps 2 and 3) into `app/`.
7. Publish `firestore.rules`.
8. Open this folder in Android Studio, sync, run.
9. Upload samples: temporarily change the questions write rule to `request.auth != null`, tap **Upload Sample Questions**, then restore `false`.

## Structure
`SplashActivity`, `LoginActivity`, `MainActivity` (quiz, translation, history), `ResultActivity` (score, AI coach), `Base` (shared UI).

## Data
`users/{uid}/quizAttempts/{id}` and `questions/{id}`. 10 random unique questions are picked from the filtered pool.
50 samples, 10 per category. Easy: General, Daily Conversation. Medium: Academic, Science, Technology. No Hard questions yet.

## Troubleshooting
- "google-services.json is missing": step 6.
- Google Sign-In error 10: wrong SHA-1.
- AI fails: check AI Logic is enabled and `gemini_model` in `values.xml` is a current model.
