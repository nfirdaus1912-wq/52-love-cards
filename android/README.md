Open `android/` in Android Studio. `app/build.gradle.kts` reads `../shared/parameters.env` into BuildConfig (`PACKS_URL`, IAP ids, legal URLs).

Cards come only from `PACKS_URL` (Netlify). The last download is cached in the app's files folder for offline play; there is no bundled `packs.json`.

Release builds use R8 with resource shrinking (`./gradlew :app:assembleRelease`).
