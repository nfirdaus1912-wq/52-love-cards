# 52 Love Cards

Native **iOS (SwiftUI)** and **Android (Compose)** couple card game. One card chrome; only the question text changes. Romantic tab is free for **one** card; other tabs are blurred until a subscription.

## Layout

- `netlify/` — the card catalog (`public/packs.json`) plus privacy and terms pages, hosted on Netlify
- `shared/` — schema, theme, **`parameters.env`**
- `ios/` — SwiftUI app
- `android/` — Kotlin app

## Cards

The apps have no cards built in. On every launch they download `packs.json` from Netlify and keep the last good copy for offline use, so the very first launch needs internet. See [netlify/README.md](netlify/README.md).

## Parameters

Copy `shared/parameters.env.example` → `shared/parameters.env` and set values. Android Gradle and `scripts/sync-parameters.ps1` (iOS xcconfig) inject them at build time. See [CHECKLIST.md](CHECKLIST.md).

Open `android/` in Android Studio. On a Mac, generate the Xcode project from `ios/project.yml` (`xcodegen generate`).
