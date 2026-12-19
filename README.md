# PDF Work Report

Native Android app for field crews who need client-ready before-and-after job PDFs. Built with Kotlin, Jetpack Compose, Material 3, and Clean MVVM multi-module architecture.

- **In-app name:** `PDF Work Report`
- **Play Store title:** `PDF Work Report: Before After`
- **Launcher label:** `Work Report`
- **Application ID:** `com.beforeafterreport.app`
- **minSdk / targetSdk / compileSdk:** 26 / 35 / 35

## Modules

| Module | Role |
| --- | --- |
| `:app` | Hilt application, onboarding, bottom navigation, settings, PDF preview |
| `:core:common` | Dispatchers, locale catalog, bitmap decode, formatters |
| `:core:designsystem` | Forest teal / electric lime tokens, DM Sans, Space Grotesk |
| `:core:database` | Room, DataStore, sample reports, trade kits |
| `:core:camera` | CameraX preview, gallery import, watermark burner |
| `:core:pdf` | A4 / US Letter PDF generator and FileProvider share |
| `:core:billing` | Play Billing wrapper and Free vs Pro rules |
| `:core:analytics` | Firebase Analytics + Crashlytics facade |
| `:feature:reports` | Reports home and multi-pair editor |
| `:feature:capture` | Before/After camera with ghost overlay |
| `:feature:annotate` | Canvas annotator and signature pad |
| `:feature:templates` | Field kits and custom templates |
| `:feature:paywall` | Contextual Pro paywall |

## Open and run

1. Install JDK 17+ and Android SDK 35.
2. Copy `local.properties.example` to `local.properties` and set `sdk.dir`.
3. From the repo root:

```bash
./gradlew testDebugUnitTest
./gradlew :app:assembleDebug
```

## Firebase (optional for local debug)

Debug builds and unit tests run **without** `app/google-services.json`. See `app/google-services.json.example`.

## Play Billing

- `beforeafter_pro_yearly` — $59.99/year
- `beforeafter_pro_monthly`
- `beforeafter_pro_lifetime`

## Free vs Pro

- Free: 5 active non-sample reports, built-in field kits, client signatures, PDF with a subtle `PDF Work Report` footer.
- Pro: unlimited reports, custom templates, company logo branding, clean PDF.
- Paywall never appears on launch.
