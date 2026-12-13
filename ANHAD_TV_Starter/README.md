# ANHAD — Android TV starter

A runnable Android TV music-player prototype with:
- Home, Discover, For You, Library, Now Playing and Lyrics screens
- D-pad friendly navigation and visible focus states
- Search/filtering of demo catalog
- Local audio file playback using Android's document picker and Media3
- Album-art-inspired gradient placeholder
- Demo lyrics (not copyrighted song lyrics)

## Requirements
- Android Studio (current stable)
- JDK 17
- Android SDK Platform 35
- Internet connection for Gradle dependency downloads
- An Android TV emulator/device or Fire TV device for testing

## Run
1. Extract the ZIP.
2. Open the `ANHAD_TV_Starter` folder in Android Studio.
3. Let Gradle sync finish.
4. Choose an Android TV emulator/device.
5. Press Run.

For an ordinary Android phone emulator, the app can also run for development, but the layout is designed for TV.

## Play your own audio
1. Open My Library.
2. Choose "Open audio file".
3. Select an audio file you own or are authorized to play.
4. The app will play it using Media3.

The demo catalog entries are illustrative and do not contain music files. The app does not stream commercial songs yet.

## Before a public launch
This is a starter prototype, not a production streaming service. You still need:
- Written streaming rights for every recording and composition in each territory
- A licensed audio catalog and secure streaming delivery
- Licensed lyrics provider and display rights
- Backend, accounts, privacy policy, security rules and moderation/support
- Billing/subscription integration if monetized
- DRM / license-provider requirements where applicable
- Testing on actual Android TV and Fire TV hardware

Spotify and YouTube playlist import/playback are intentionally not implemented. Their APIs and terms do not permit simply extracting or re-streaming their audio in an independent app.

## Project structure
- `MainActivity.kt` — UI, navigation, demo catalog, local audio picker and Media3 player
- `Theme.kt` — colors and typography
- `AndroidManifest.xml` — TV launcher configuration
