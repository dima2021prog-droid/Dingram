# Dingram

Dingram is an independent Android messaging client project.

## Current status

The initial Android project scaffold includes:
- Kotlin Android application
- Dark welcome screen with phone-number input
- GitHub Actions workflow to build and upload a debug APK

**Telegram authentication and messaging are not connected yet.** The next milestone is integrating the official Telegram client library (TDLib), including its native Android build requirements.

## Build

GitHub Actions builds a debug APK on pushes to `main` and manual workflow runs. Download the `Dingram-debug` artifact from the workflow run.

## App details

- Application ID: `com.dingram.app`
- Minimum Android version: Android 7.0 (API 24)
- Version: `1.0.0`
