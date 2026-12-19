# Mood Garden 🌱

An Android app that turns mood tracking into a garden. Every time you log how you feel, a plant in your garden grows, so you can see your emotional patterns at a glance instead of reading a list of entries.

Individual capstone project for **Mobile Application Development** at the Amsterdam University of Applied Sciences (HvA), 2025. Grade: **8.0**.

<p align="center">
  <img src="screenshots/home.png" width="200" alt="Home screen">
  <img src="screenshots/log-mood.png" width="200" alt="Log mood screen">
  <img src="screenshots/garden.png" width="200" alt="Garden screen">
  <img src="screenshots/history.png" width="200" alt="History screen">
</p>

## Features

- **Home:** a greeting that changes with the time of day and a quick "Log Mood" button.
- **Log mood:** choose from six moods (happy, calm, sad, anxious, angry, excited) and add an optional note.
- **Garden:** each mood has its own plant pot, and the plant grows as you log that mood more often. Tap a plant to see how many times you logged it.
- **History:** a calendar view of your earlier mood entries, with the time and note of each entry. Entries can be deleted.
- **Cloud storage:** mood entries are saved in Firebase Firestore.

## Tech stack

- Kotlin
- Jetpack Compose (Material 3) with Navigation Compose
- Firebase Firestore
- Kizitonwose Calendar for the history view
- Android Studio, Gradle (Kotlin DSL)

## Running the project

1. Clone the repository and open it in Android Studio.
2. This repo does not include `google-services.json`. To run the app, create your own Firebase project, enable Firestore, add an Android app with the package name `com.example.capstone`, and place the downloaded `google-services.json` in the `app/` folder.
3. Sync Gradle and run the app on an emulator or device.

## Author

Kadisha Kelly · [LinkedIn](https://www.linkedin.com/in/kadisha-kelly-485130438)
