<div align="center">

<img src="web/icon.svg" width="96" alt="Itinerary Drop icon" />

# Itinerary Drop

An Android app for planning a trip as a group: the schedule, the votes and the money.

**[Website](https://itinerary-drop.vercel.app)** · [Download](#download-for-android) · [Features](#features) · [Build it](#build-it) · [Contact](mailto:hrishabh@quadengineers.online)

</div>

## Download for Android

**[Download itinerary-drop.apk](https://github.com/krhrishabh14/ITINERARY-DROP/releases/latest/download/itinerary-drop.apk)** (Android 7.0 or newer)

1. Open the link on your phone and download the file.
2. Tap the downloaded file. If Android asks, allow your browser to install apps.
3. Tap **Install**, then open **Itinerary Drop**.

This is a debug build for testing. Each build is signed with a new key, so to update you must uninstall the old app first, which also deletes the data saved in it.

## Features

- **Itineraries:** build a schedule day by day, or copy one from another traveller
- **Group planning:** chat and put choices to a poll
- **Budget:** log what each person spends and convert currencies
- **Map and weather:** see landmarks as pins and check the forecast
- **Hotels:** compare hotels and nightly prices
- **PDF export:** save the whole plan as a PDF
- **Photos:** collect trip pictures in a gallery

## Status

In development, and not on Google Play yet. Trips are saved on your own phone for now, and hotel booking is a preview.

## Tech stack

- Kotlin with Jetpack Compose
- Room for on-device storage
- Gradle with the Kotlin DSL
- Android 7.0 (API 24) or newer

## Build it

You need a recent version of Android Studio with Android SDK 36.

1. Clone the repository:

   ```bash
   git clone https://github.com/krhrishabh14/ITINERARY-DROP.git
   cd ITINERARY-DROP
   ```

2. Create the debug signing key. The build looks for it in the project root, and it is not stored in Git:

   ```bash
   keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug"
   ```

3. Copy `.env.example` to `.env`.
4. Open the folder in Android Studio, let Gradle sync, then run the `app` configuration.

The repository does not include the Gradle wrapper, so build from Android Studio or with your own Gradle install.

## Project layout

```text
ITINERARY-DROP/
├── app/          Android app
├── web/          Landing page, deployed to Vercel
├── gradle/       Dependency versions
└── .env.example  Settings template
```

## About

Made by [Hrishabh Kumar](https://github.com/krhrishabh14) as part of [Quad Engineers](https://quadengineers.online).

© 2026 Quad Engineers. All rights reserved.
