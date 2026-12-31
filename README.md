# Habla

Offline-first Spanish course for one Egyptian Arabic-speaking beginner.
Ten structured minutes a day, explanations in Egyptian Arabic, Latin
American Spanish, everything essential bundled in the app.

- Product brief: `docs/PRODUCT_BRIEF.md`
- Mandatory engineering standard: `AI_SOFTWARE_DEVELOPMENT_STANDARD_EN.md`
- Decisions and assumptions: `DECISIONS.md`

Kotlin + Jetpack Compose, Room + DataStore, simplified SM-2 review
scheduling. No accounts, no backend, no ads, no analytics, no INTERNET
permission.

Build and verify:

```
./gradlew testDebugUnitTest lintDebug assembleDebug
```

CI (`.github/workflows/ci.yml`) runs unit tests, lint, assembles the debug
APK and uploads it as an artifact. No release is published from CI.
