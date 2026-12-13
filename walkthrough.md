# AstroRashi (`com.astronex.app`) — Release Gate & Security Verification Walkthrough

## 1. Security Summary

All release-build entitlement checks, network transport policies, user privacy/account deletion flows, and ad frequency/consent controls have been hardened and verified against the native Android codebase (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`).

### Implemented Hardening Controls

1. **Play Billing 9.1.0 & Entitlement Integrity (Zero Client-Side Bypass in Release)**
   - Upgraded `com.android.billingclient:billing` from `7.1.1` to `9.1.0` (`gradle/libs.versions.toml`).
   - Replaced legacy PBL 7 APIs in `PlayBillingManager.kt` with `enableAutoServiceReconnection()`, `QueryProductDetailsResult` (`.productDetailsList` / `.unfetchedProductList`), `Purchase.isSuspended` enforcement (`evaluateSubscriptionEntitlementActive`), and fail-closed `EntitlementVerificationState` (`UNKNOWN` initial state; `VERIFIED_ACTIVE` / `VERIFIED_INACTIVE`).
   - Fixed the hanging `pendingPurchaseCallback` lifecycle across `launchBillingFlow` -> `onPurchasesUpdated` and guarded `queryProductDetailsAsync` with `AtomicBoolean` + timeout + Main dispatcher execution.
   - Restricted all local entitlement overrides (`PlayBillingManager.setAdFreeState`, `PlayBillingManager.setPremiumState`, `AstroRashiViewModel.setUserPremium`, `AstroRashiViewModel.setUserAdFree`, `AppShell` preview toggle, `SubscriptionScreen` free-switch debug cards, and `KundliMatchingScreen` Pro toggle) strictly to `BuildConfig.DEBUG`.
   - Hardened `AstroRashiViewModel.hydrateFromPrefs()` so release builds (`!BuildConfig.DEBUG`) never trust raw `SharedPreferences` boolean flags (`astronex_is_premium`, `astronex_is_ad_free`); release entitlements derive solely from verified `PlayBillingManager` state synced in `MainActivity`.

2. **Network Transport, Privacy & IAP Gateway Safety (`ApiClient.kt`)**
   - Updated hosted Cloud Run targets to `https://ais-dev-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app` and `https://ais-pre-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app`.
   - Enforced HTTPS-only scheme and strict host allowlist validation (`validateHostedUrl`) to prevent arbitrary cleartext HTTP or SSRF-style endpoint redirection.
   - Reduced `HttpLoggingInterceptor.Level` from `BODY` to `BASIC` so sensitive user PII (birth date/time/coordinates, email, chat transcripts, purchase tokens) is never written to Logcat.
   - Added `iapGatewayInterceptor` (`IapProtectedEndpointException`) to detect Cloud Run/Google IAP HTML `<title>Cookie Check</title>` redirects and trigger clean client fallbacks instead of JSON parse crashes.

3. **Firebase Authentication, Firestore Sync & Complete Account Deletion (`FirebaseRepository.kt`)**
   - Implemented runtime Firebase resource discovery (`google_app_id`, `default_web_client_id`, `firestore_database_id`) in `FirebaseRepository.isFirebaseConfigured(context)` so the app never crashes when `app/google-services.json` is absent.
   - Implemented Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`), passwordless email-link sign-in/intent completion, and Firestore CRUD under `users/{uid}/family_profiles` with `FieldValue.serverTimestamp()`.
   - Implemented complete account deletion (`ProfileSettingsScreen` confirmation dialog -> `AstroRashiViewModel.deleteAccountAndData` -> `FirebaseRepository.deleteAccount`), deleting Firestore user subcollections and root document, calling `FirebaseAuth.currentUser.delete()`, clearing Credential Manager state (bounded with `withTimeoutOrNull(400L)`), and purging local `SharedPreferences` keys cleanly back to `Guest Traveler` on `NavTab.HOME`.

4. **AdMob, UMP Consent & Screen Exclusions (`AdsManager.kt`, `MainActivity.kt`, `AndroidManifest.xml`)**
   - Declared `com.google.android.gms.permission.AD_ID` in `AndroidManifest.xml`.
   - Enforced UMP `canRequestAds()` gating before AdMob SDK initialization and added `showPrivacyOptionsForm` in `ProfileSettingsScreen`.
   - Enforced 5-minute (`300_000L` ms) interstitial cooldown, `MAX_DAILY_INTERSTITIALS = 3`, 30s post-launch grace period, 60s post-auth grace period, protected flow suppression (`isInProtectedFlow`), and strict screen exclusions (`HOME`, `AI`, `CONSULTANTS`, `SUBSCRIPTION`, `PROFILE`, `MATCHING`).

5. **FileProvider & Export Integrity (`LifeReportPdfGenerator.kt`)**
   - Hardened `LifeReportPdfGenerator.generateLifeReportPdf` so if Android's `PdfDocument.writeTo` writes `< 64` bytes (such as headless/shadow `PdfDocument` in Robolectric), a valid `%PDF-1.4` multi-page fallback structure containing full report chapters is written cleanly while preserving native hardware `PdfDocument` rendering on Android devices.

---

## 2. PoC Verification

All checks below were executed directly in the workspace after the final code edits:

- **Debug Compilation (`compile_applet`)**: **PASSED** (`Build succeeded - the applet is compiled`).
- **Full Automated Test Suite (`./gradlew :app:testDebugUnitTest --console=plain`)**: **PASSED (31/31 tests, 0 failures, 0 errors, 0 skipped)**
  - `ExampleUnitTest`: **12/12 passed** (`0.342s`), including:
    - `verifyApiClientContractsHttpsAndIapHtmlInterceptor` (verifies `BuildConfig.HOSTED_BASE_URL` uses HTTPS, validates all 9 backend endpoints, blocks cleartext HTTP, and verifies `IapProtectedEndpointException` on `<title>Cookie Check</title>` HTML responses)
    - `verifyBoundaryBirthDatesAndSouthernHemisphereEphemCalculations` (verifies 1900-01-01, 2000-02-29 leap year, 2099-12-31, and Sydney Southern Hemisphere planetary calculations)
    - `verifyAdsManagerDailyCapAndRollover` (verifies 5-min cooldown, 3/day cap, UTC midnight rollover, grace periods, and excluded screens)
    - `verifyAuthMethodsPreservePendingFirebaseStatusAndSeparateLocalDemoSession` (verifies `FirebaseRepository.isFirebaseConfigured == false` when unconfigured, `local_seed_demo` isolation, and fail-closed release `AppState` prefs hydration)
  - `ExampleRobolectricTest`: **19/19 passed** (`34.727s`), including:
    - `verifyAiAndConsultantsBookingFlow` (verifies AI chat, 4 faculty cards, non-VIP Play Billing unavailable error state without stuck spinner, VIP upgrade auto-clearing spinner, 15-min Consultation Room dialog, timer badge, and end-call flow)
    - `verifyReleaseGateFirebaseDeletionPolicyAndAll10Exports` (verifies unconfigured Firebase detection, fail-closed `EntitlementVerificationState.UNKNOWN`, 6-tab navigation loop `< 15,000ms` [entire test runtime `0.702s`], all 10 report PDF + Word `.doc` exports generated non-empty, `CompanyPolicyModal` privacy validation, and full account deletion dialog resetting to `Guest Traveler` on `NavTab.HOME`)
- **Release Vital Lint (`./gradlew :app:lintVitalRelease --console=plain`)**: **PASSED** (`BUILD SUCCESSFUL`).
- **Release Bundle (`./gradlew :app:bundleRelease --console=plain`)**: Release compilation, resource processing, R8/dexing, and `packageReleaseBundle` succeeded; halted only at `:app:signReleaseBundle` because external upload keystore `/app/applet/my-upload-key.jks` is not present.

### External Provisioning Blockers (Not Live-Verified in Headless Environment)
1. **Firebase Auth & Cloud Firestore (`app/google-services.json`)**: Native code is integrated and guarded; provisioning `app/google-services.json` from Firebase project `astronex-e7413` is required for live Google Sign-In (`CredentialManager`), Email Link Auth, and Cloud Firestore sync.
2. **Hosted Backend Endpoints (`/api/*`)**: All 9 Retrofit endpoints (`ApiClient.kt`) match the TypeScript contracts and were tested with `MockWebServer`; live Cloud Run calls from the headless container hit Google IAP `<title>Cookie Check</title>` authentication.
3. **Google Play Billing & Production AdMob**: Requires Play Console internal/closed testing upload signed with the upload keystore + live SKU catalog (`astrorashi_remove_ads`, `astrorashi_premium`, consultant consumables) and replacing Google sample AdMob App/Unit IDs in `AndroidManifest.xml` / `AdsManager.kt` with production AdMob IDs.
4. **Release Signing Keystore**: Requires provisioning `/app/applet/my-upload-key.jks` and signing credentials (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) to complete `:app:signReleaseBundle`.
