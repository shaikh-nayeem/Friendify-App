# Friendify

Friendify is an Android app for making new friends safely. Users sign up, verify their email and a selfie, set filters to find people with the same interests, send friend requests and chat in real time. An admin panel lets moderators check users and handle reports.

Final-year university project, built by me in Java with Android Studio and Firebase.

## Features

- **Sign up and login** with Firebase Authentication and email verification
- **Selfie verification** with the phone camera (CameraX); the photo is stored in Firebase Storage
- **Find friends** with filters: gender, age, distance, language and interests
- **Friend requests**: accept or reject
- **Real-time chat** with Firebase Realtime Database
- **Report a user** for harassment, scams, spam or inappropriate content
- **Groups and feedback**: join interest groups and send app feedback
- **Account**: profile photo upload and password change
- **Admin panel**: separate admin login, user list with selfies, remove users, review and delete reports

## Screenshots

**Sign up, login and verification**

<p>
  <img src="screenshots/01-sign-up.png" width="180" alt="Sign up">
  <img src="screenshots/02-login.png" width="180" alt="Login">
  <img src="screenshots/03-verify-profile.png" width="180" alt="Verify your profile">
  <img src="screenshots/04-email-verification.png" width="180" alt="Email verification">
  <img src="screenshots/05-selfie-verification.png" width="180" alt="Selfie verification">
  <img src="screenshots/06-verified.png" width="180" alt="Verified">
  <img src="screenshots/07-verified-app.png" width="180" alt="Verified (app)">
</p>

**Finding friends**

<p>
  <img src="screenshots/08-filters.png" width="180" alt="Filters">
  <img src="screenshots/09-match-options.png" width="180" alt="Match options">
  <img src="screenshots/10-swipe-john.png" width="180" alt="Swipe card">
  <img src="screenshots/11-swipe-alisha.png" width="180" alt="Swipe card">
  <img src="screenshots/12-friend-requests.png" width="180" alt="Friend requests">
</p>

**Chat, groups and account**

<p>
  <img src="screenshots/13-chat-report.png" width="180" alt="Chat and report user">
  <img src="screenshots/14-join-groups.png" width="180" alt="Join groups">
  <img src="screenshots/15-account.png" width="180" alt="Account">
</p>

**Admin panel**

<p>
  <img src="screenshots/16-admin-login.png" width="180" alt="Admin login">
  <img src="screenshots/17-admin-dashboard.png" width="180" alt="Admin dashboard">
</p>

## Tech stack

| Area | Used |
|---|---|
| Language | Java 11 |
| UI | Android XML layouts, Material Components |
| Backend | Firebase Authentication, Cloud Firestore, Realtime Database, Storage |
| Camera | CameraX |
| Images | Glide |
| Networking | Retrofit, Gson |
| Build | Gradle (Kotlin DSL), min SDK 24, target SDK 35 |

## Project structure

```
app/src/main/
├── java/com/example/project_2application/   # Activities, adapters and models
├── res/layout/                              # Screen layouts (22 screens)
├── res/drawable/                            # Icons and backgrounds
└── AndroidManifest.xml
```

## How to run

1. Clone the repo and open the folder in **Android Studio**.
2. Create a project in the [Firebase console](https://console.firebase.google.com/) and add an Android app with the package name `com.example.project_2application`.
3. Turn on **Authentication (Email/Password)**, **Firestore**, **Realtime Database** and **Storage**.
4. Download your own `google-services.json` and put it in the `app/` folder. It is not in this repo because it holds the project's API key.
5. Click **Sync Project with Gradle Files**, then **Run** on an emulator or a phone.

## What I learned

- Building a multi-screen Android app with Activities and Intents
- Using Firebase for login, a database, file storage and real-time chat
- Working with the device camera through CameraX
- Designing user safety features: verification, reporting and an admin review flow
