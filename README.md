# KonTaku — Mobile Contacts Manager

An Android contacts management app built with Java and Firebase. Users can register, log in, and manage personal contacts with search, category filtering, and favorites.

## Features

- **Authentication** — Email/password login & registration via Firebase Auth
- **CRUD Operations** — Add, edit, delete contacts
- **Search** — Filter contacts by name or phone number
- **Categories** — Organize contacts as Personal, Work, or Family
- **Favorites** — Mark/unmark contacts as favorites
- **Quick Actions** — Call, message, or email directly from contact details
- **Realtime Sync** — Changes reflect instantly via Firebase Realtime Database

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java |
| Min SDK | 24 (Android 7.0) |
| UI | Material Components |
| Auth | Firebase Authentication |
| Database | Firebase Realtime Database |
| Build | Gradle (AGP 8.2.2) |

## Prerequisites

- **Android Studio** (Arctic Fox or later recommended)
- **JDK 8+**
- A **Firebase project** with:
  - Email/Password Authentication enabled
  - Realtime Database enabled

## Setup & Run

### 1. Clone the repository

```bash
git clone https://github.com/VincentSolworx-Olar/KonTaku.git
cd KonTaku
```

### 2. Set up Firebase

This project requires a `google-services.json` file which is **not included** in the repo for security reasons. To generate one:

1. Go to the [Firebase Console](https://console.firebase.google.com/)
2. Create a new project (or use an existing one)
3. Click **Add app** → **Android**
4. Enter the package name: `com.example.mobilecontacts`
5. Download the generated `google-services.json`
6. Place it in the `app/` directory

### 3. Configure Firebase services

In the Firebase Console, enable:

- **Authentication** → Sign-in method → **Email/Password** → Enable
- **Realtime Database** → Create Database → Set these security rules:

```json
{
  "rules": {
    "contacts": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    }
  }
}
```

### 4. Build and run

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Connect an Android device or start an emulator (API 24+)
4. Click **Run ▶**

## Project Structure

```
app/src/main/
├── java/com/example/mobilecontacts/
│   ├── Contact.java              # Data model
│   ├── ContactAdapter.java       # RecyclerView adapter
│   ├── LoginActivity.java        # Login screen
│   ├── RegisterActivity.java     # Registration screen
│   ├── MainActivity.java         # Contact list with search & filters
│   ├── AddEditContactActivity.java  # Add/edit contact form
│   └── ContactDetailActivity.java   # Contact details & actions
├── res/layout/                   # XML layouts for all screens
├── res/drawable/                 # Custom shape drawables
└── res/values/                   # Colors, strings, themes
```

## License

This project is for educational purposes.
