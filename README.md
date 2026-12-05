# Kafe — Food & Beverage Ordering App (Android)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android SDK](https://img.shields.io/badge/Android%20SDK-23%E2%80%9334-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Version](https://img.shields.io/badge/Version-2.0.0-0A7EA4)](app/build.gradle)
[![Firebase](https://img.shields.io/badge/Firebase%20BoM-33.1.2-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Android CI](https://github.com/fauzanabdulhakim/Kafe/actions/workflows/android-ci.yml/badge.svg)](https://github.com/fauzanabdulhakim/Kafe/actions/workflows/android-ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A **100% Kotlin** native Android customer application (`versionName 2.0.0`, `versionCode 2`) for cafe food and beverage ordering. It provides catalog browsing, size and add-on customization, an offline Room (KSP) shopping cart, Cash on Delivery (COD) and Braintree Drop-In checkout, real-time order tracking, non-COD refund requests, and turn-by-turn cafe branch navigation.

This repository is the customer-facing companion app to [**KafeServer**](https://github.com/fauzanabdulhakim/KafeServer) (Android Merchant Admin & Kitchen Display System), connected through shared **Firebase Realtime Database** nodes and **Firebase Cloud Messaging (FCM)**.

---

## Key Features

- **Authentication & User Profile**: Phone (OTP) and Email sign-in via **FirebaseUI Auth**, user registration (`name`, `address`, `phone`), and automatic FCM token synchronization. Braintree token retrieval is non-blocking so customers can sign in, browse menus, and place COD orders even without active Braintree Cloud Functions.
- **Home Discovery & Promotions**: Horizontal *Most Popular* carousel and auto-scrolling *Best Deals* banner powered by a local `LoopingViewPager` implementation.
- **Categories, Search & Live Stock Status**: Adaptive 2-column category grid with local search, category menu listing with real-time **Out-of-Stock (86-ing)** indicators (`isAvailable`), and *Quick Cart* support.
- **Menu Details, Customization & Reviews**: Dynamic `Size` and searchable `Add-on` selectors, quantity controls, customer ratings, and the latest 100 comments per menu item.
- **Offline Cart & Order Validation**: Per-user local persistence backed by **Room Database** (`KafeDB2`) compiled with **KSP (`Room 2.7.2`)**, swipe-to-delete items, total computation via `CalculateCartTotalUseCase`, and client-side order integrity checks via `ValidateOrderPlacementUseCase`.
- **COD & Braintree Checkout with GPS**: Delivery address selection via home address, custom address, or live GPS (`FusedLocationProviderClient` + `Geocoder`) with **COD** or **Braintree Drop-In** payment. The cart is cleared only after Firebase confirms order persistence (`addOnSuccessListener`).
- **Real-time Order Tracking & PCI DSS-Friendly Refunds**: Live order status updates (`Placed`, `Shipping`, `Shipped`, `Cancelled`) with accurate `Calendar.DAY_OF_WEEK` day mapping, COD cancellation, and non-COD refund requests via `RefundRequestModel` without storing raw credit card fields.
- **Cafe Branch Locator**: Five cafe branches with direct Google Maps turn-by-turn navigation intents, fully compatible from Android 6.0 (API 23+).
- **Push Notifications (FCM)**: Real-time status notifications handled by `MyFCMServices` with `POST_NOTIFICATIONS` declared in `AndroidManifest.xml`.

---

## Architecture & Ecosystem Integration

The application follows a hybrid **MVVM + isolated Domain Layer** (`domain/calculator`, `domain/mapper`, `domain/model`, `domain/session`, `domain/usecase`) for independently unit-testable business logic, combined with ViewBinding, Jetpack Navigation, Room (KSP), and Firebase SDKs.

```mermaid
flowchart LR
    subgraph Client["Kafe App (Android - Customer)"]
        UI["UI Layer (Activities/Fragments + ViewBinding)"]
        VM["ViewModels (StateFlow / LiveData)"]
        Domain["Domain Layer (UseCases, Calculator, Mapper)"]
        Room[("Room SQLite (KafeDB2 / KSP)")]
    end

    subgraph Cloud["Firebase & Cloud Functions"]
        Auth["Firebase Auth (Phone & Email)"]
        RTDB[("Firebase Realtime Database")]
        FCM["Firebase Cloud Messaging"]
        CF["Cloud Functions (Braintree /token & /checkout - Optional)"]
    end

    Admin["KafeServer (Android - Admin & KDS)"]

    UI --> VM --> Domain
    UI --> Room
    UI --> Auth
    VM --> RTDB
    UI --> RTDB
    UI --> CF
    FCM --> UI
    Admin <--> RTDB
```

### Shared Firebase Realtime Database Nodes

| RTDB Node | Purpose |
|---|---|
| `Users/{uid}` | Customer profiles (name, address, phone number) |
| `Category/{menu_id}` | Categories and `foods` list (including `isAvailable`, `size`, and `addon`) |
| `MostPopular` & `BestDeals` | Featured items and home promotions |
| `Comments/{foodId}` | Customer ratings and reviews |
| `Order/{orderNumber}` | Orders created by customers and updated live by `KafeServer` |
| `RequestRefund/{orderNumber}` | Non-COD refund requests processed by merchants in `KafeServer` |
| `Tokens/{uid}` | Customer FCM device tokens for push notifications |

---

## Tech Stack

| Category | Technology & Version |
|---|---|
| **Language** | Kotlin `2.2.10` (100% Kotlin, 84 `.kt` files) |
| **SDK & Build** | Android SDK `compileSdk/targetSdk 34`, `minSdk 23`, `versionName 2.0.0` (`versionCode 2`), JDK 17, AGP `9.5.1`, Gradle `9.6.0`, KSP `2.2.10-2.0.2` |
| **UI & Typography** | XML Views, ViewBinding, Material Components `1.12.0`, Navigation Component `2.7.7`, Glide `4.16.0`, **Poppins Medium** font (SIL OFL 1.1) |
| **State & Concurrency** | AndroidX Lifecycle `2.8.3` (`ViewModel`, `LiveData`), Kotlin Coroutines & `StateFlow` `1.8.1`, RxJava 2 (`2.2.21`), EventBus `3.3.1` |
| **Local Persistence** | AndroidX Room `2.7.2` (`room-runtime`, `room-rxjava2`, `room-compiler` via **KSP**) |
| **Cloud & Payments** | Firebase BoM `33.1.2` (Auth, RTDB, FCM), FirebaseUI Auth `8.0.2`, Retrofit `2.9.0`, Braintree Drop-In `4.1.1`, Play Services Location `21.3.0` |
| **Testing & CI** | JUnit `4.13.2`, `kotlinx-coroutines-test` `1.8.1` (41 JVM unit tests), GitHub Actions CI |

---

## Prerequisites

- **JDK 17** (Eclipse Temurin / OpenJDK 17 / JetBrains Runtime 17)
- Latest **Android Studio** compatible with AGP `9.5.1` and Gradle `9.6.0`
- **Android SDK Platform 34** and Build Tools `34.0.0`
- Android device or emulator running **API 23+** (Android 6.0 Marshmallow or higher)
- Active **Firebase** project with Authentication (Phone & Email), Realtime Database, and Cloud Messaging enabled
- *(Optional — Braintree checkout only)* Deployed **Firebase Cloud Functions** exposing `GET /token` and `POST /checkout`

---

## Installation & Configuration

1. **Clone the repository**
   ```bash
   git clone https://github.com/fauzanabdulhakim/Kafe.git
   cd Kafe
   ```

2. **Configure Firebase (`google-services.json`)**
   - By default, `app/google-services.json` contains a **mock configuration** (`kafe-mock-app`) so local builds and CI unit tests run safely without live credentials.
   - To connect your own Firebase project, copy `app/google-services.json.example` or download your real `google-services.json` from Firebase Console for package `com.fauzan.kafe` and replace `app/google-services.json` locally (never commit live credentials to a public repository).

3. **Configure Cloud Functions Endpoint (Optional for Braintree)**
   - If enabling Braintree payments, update `baseUrl` in `app/src/main/java/com/fauzan/kafe/Remote/RetrofitCloudClient.kt` to point to your Firebase Cloud Functions deployment.
   - Without Cloud Functions configured, sign-in, menu browsing, and **COD** checkout still work normally.

4. **Customize Branch Coordinates (Optional)**
   - Update cafe branch locations in `app/src/main/java/com/fauzan/kafe/ui/location/Location.kt`.

---

## Running Tests & Builds

```bash
# Run all 41 JVM unit tests (use gradlew.bat on Windows)
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (configure signingConfig locally before distribution)
./gradlew assembleRelease
```

---

## Known Limitations

1. **Android 13+ Runtime Notification Prompt**: `POST_NOTIFICATIONS` is declared in `AndroidManifest.xml`, but an in-app runtime permission prompt for Android 13/14 (API 33+) should be added (or granted via system settings) before production rollout.
2. **Braintree Backend Dependency**: Cashless Braintree checkout requires active Firebase Cloud Functions (`/token` and `/checkout`). When unavailable, users are notified upon selecting Braintree and can proceed with COD.
3. **Release Signing**: `app/build.gradle` intentionally omits release `signingConfig` to prevent keystores from being committed to version control.

---

## Related Repository

- [**KafeServer**](https://github.com/fauzanabdulhakim/KafeServer) — Companion Android Merchant Admin & Kitchen Display System (KDS) app.

---

## License

The source code in this repository is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

### Font & Third-Party Notices

- **Poppins Medium** (`app/src/main/res/font/poppins_medium.ttf`) is licensed under the **SIL Open Font License 1.1 (OFL)** — see [FONT_LICENSE.txt](FONT_LICENSE.txt).
- Firebase, Google Play Services, and Braintree SDKs/services are subject to their respective provider terms of service.
