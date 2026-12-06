# FindIt AI – AI-Powered Lost & Found Android Application

FindIt AI is an Android application designed to make reporting and recovering lost belongings easier. It connects people who have lost items with those who have found them, using AI-powered matching to suggest potentially related listings.

## Features

- **User Authentication:** Register, sign in, email verification and password recovery using Firebase Authentication.
- **Lost & Found Listings:** Report lost or found items with descriptions, categories, locations and images.
- **AI-Powered Matching:** Uses Gemini AI to suggest potential matches between lost and found listings.
- **Image Uploads:** Upload and display item images using Cloudinary.
- **Claim Management:** Submit, approve, reject and complete item recovery requests.
- **In-App Messaging:** Communicate with other users through conversations and image messages.
- **Resolution Tracking:** Mark recovered items as resolved and keep completed conversations read-only.
- **Search & Filters:** Browse and filter listings by status, category and ownership.


## Screenshots

### Home Screen
<img src="C:\Users\PC\AndroidStudioProjects\FindItAI\screenshots\home.png" width="250" />

### Browse Listings
<img src="C:\Users\PC\AndroidStudioProjects\FindItAI\screenshots\listings.png" width="250" />

### Report Item
<img src="C:\Users\PC\AndroidStudioProjects\FindItAI\screenshots\report-item.png" width="250" />

### AI Matching
<img src="C:\Users\PC\AndroidStudioProjects\FindItAI\screenshots\ai-matching.png" width="250" />

### Claim Management
<img src="C:\Users\PC\AndroidStudioProjects\FindItAI\screenshots\claims.png" width="250" />

### Messages
<img src="C:\Users\PC\AndroidStudioProjects\FindItAI\screenshots\messages.png" width="250" />

### In-App Chat
<img src="C:\Users\PC\AndroidStudioProjects\FindItAI\screenshots\in-app-chat.png" width="250" />

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Architecture:** MVVM
- **Backend:** Firebase Authentication, Cloud Firestore
- **AI:** Gemini AI through Firebase AI Logic
- **Image Hosting:** Cloudinary
- **Development Tools:** Android Studio, Gradle, Android SDK

## Getting Started

### Prerequisites

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- A Firebase project
- A Cloudinary account

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/Archita13Mystic/FindIt-AI.git
   ```

2. Open the project in Android Studio.

3. Configure Firebase:
    - Create a Firebase project.
    - Register an Android app with package name `com.findit.ai`.
    - Download your `google-services.json` file and place it inside the `app/` directory.
    - Enable Email/Password authentication.
    - Set up Cloud Firestore and the required security rules.
    - Enable Firebase AI Logic and configure Gemini.

4. Configure Cloudinary:
    - Create a Cloudinary account.
    - Create an unsigned upload preset.
    - Configure the Cloudinary cloud name and upload preset in `CloudinaryImageService.kt`.

5. Sync the project with Gradle and run the application on an Android device or emulator.

## Security Notes

- Do not commit `local.properties`, signing keystores, passwords, service account credentials or private API secrets.
- Configure Firebase Security Rules and App Check appropriately.
- Restrict Firebase API keys to the required Android application and APIs.
- Use your own Firebase and Cloudinary configuration when setting up a separate instance.

## Project Status

Developed as an Android application project using Kotlin, Jetpack Compose, Firebase and Gemini AI.

---

**Developed by:** Archita Dubey