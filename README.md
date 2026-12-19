# Before & After Report Pro

Native Android MVP for field crews who need branded before-and-after job reports. Built with Kotlin, Jetpack Compose, Material 3, and Clean MVVM multi-module architecture.

- **Application ID:** `com.beforeafterreport.app`
- **minSdk / targetSdk / compileSdk:** 26 / 35 / 35

## Modules

| Module | Role |
| --- | --- |
| `:app` | Hilt application, splash, navigation, settings, company profile |
| `:core:common` | Dispatchers, `Resource`, click/touch guards, bitmap decode, formatters |
| `:core:designsystem` | Outdoor-readable Material 3 theme and shared UI |
| `:core:database` | Room, DataStore, repositories, starter trade templates |
| `:core:camera` | CameraX preview, gallery import helpers, watermark burner |
| `:core:pdf` | Native `PdfDocument` report generator and FileProvider share |
| `:core:billing` | Play Billing wrapper and Free vs Pro entitlement rules |
| `:core:analytics` | Firebase Analytics + Crashlytics facade (no-ops without config) |
| `:feature:reports` | Dashboard and multi-pair report editor |
| `:feature:capture` | Before/After camera with ghost overlay |
| `:feature:annotate` | Canvas annotator and signature pad |
| `:feature:templates` | Trade template picker and custom templates |
| `:feature:paywall` | Value-timed Pro paywall |

## Open and run

1. Install JDK 17+ and Android SDK 35.
2. Copy `local.properties.example` to `local.properties` and set `sdk.dir`.
3. From the repo root:

```bash
./gradlew testDebugUnitTest
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Firebase (optional for local debug)

Debug builds and unit tests run **without** `app/google-services.json`. Analytics and Crashlytics stay disabled until you add a real config file.

1. Create a Firebase Android app with package `com.beforeafterreport.app`.
2. Download `google-services.json` into `app/google-services.json`.
3. Rebuild. The Google Services and Crashlytics Gradle plugins apply only when that file is present.

A placeholder is in `app/google-services.json.example`. Do not commit a production `google-services.json` if the repository is public.

## Play Billing

Create these in-app products in Play Console:

- `beforeafter_pro_yearly` — $59.99/year anchor
- `beforeafter_pro_monthly`
- `beforeafter_pro_lifetime`

Until products are live, the paywall still shows the yearly anchor price and restore/purchase errors stay on-screen.

## Free vs Pro

- Free: 5 reports, 2 photo pairs per report, General / Handyman + Pressure Washing + Auto Detailing, PDF footer.
- Pro: unlimited reports and pairs, all trade templates, custom templates, company logo, clean branded PDF.
- The paywall never appears on launch. It opens only for Pro outputs.
- No ads. Client/technician signatures stay free.

## Architecture notes

- Strict UDF: `*Route` collects a single `StateFlow<UiState>` with `collectAsStateWithLifecycle()`.
- One-shot events use a buffered `Channel`, collected in `repeatOnLifecycle(STARTED)`.
- Disk and bitmap work run on injected `@IoDispatcher` / `@DefaultDispatcher`.
- Splash times out at 4 seconds and lands on the Reports Dashboard with no login wall.
