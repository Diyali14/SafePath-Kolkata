# SafePath Kolkata — Women's Safety & Smart Navigation

> **"Navigate freely. Travel safer."**  
> Final-Year Computer Science Engineering Project — Production Native Android Application.

SafePath Kolkata is a sophisticated native Android application crafted to help women navigate Kolkata safely, compare travel routes, access emergency services, alert trusted contacts, report urban safety hazards, and maintain personal security preferences.

---

## 1. Application Identity & Architecture

- **Platform:** Native Android (Kotlin & Jetpack Compose)
- **Target Audience:** Women commuting and travelling within Kolkata, West Bengal, India.
- **Architecture:** MVVM with Clean Architecture principles (Separation of Domain, Data, Core, and UI Presentation layers).
- **Security:** AndroidKeyStore-backed AES-GCM encrypted token storage, salted SHA-256 PIN hashing with lockout prevention.
- **Mapping:** MapLibre Native Android SDK with OpenStreetMap-compatible vector and raster tile styling.
- **Backend Ready:** Retrofit + OkHttp REST client structured for integration with an independently developed Spring Boot backend (`http://10.0.2.2:8080/api/v1/` or configurable physical phone LAN IP).
- **Resilience:** Dual-mode architecture featuring seamless online Spring Boot sync alongside an offline Room database demonstration mode.

---

## 2. Technology Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0.21 |
| **UI Framework** | Jetpack Compose (Material3, Dark Theme) |
| **Dependency Injection** | Dagger Hilt 2.51.1 |
| **Navigation** | Jetpack Navigation Compose 2.8.5 |
| **Networking** | Retrofit 2.11.0 + OkHttp 4.12.0 + Logging Interceptor |
| **Serialization** | Kotlinx Serialization JSON 1.7.3 |
| **Local Database** | Room 2.6.1 (with KSP) |
| **Secure Keystore** | Android KeyStore + AES/GCM encryption + SHA-256 Salting |
| **Preferences** | Encrypted Preferences & DataStore |
| **Maps** | MapLibre Native Android SDK 11.5.2 |
| **Location Services** | Google Play Services Location 21.3.0 |
| **Image Loading** | Coil Compose 2.7.0 |
| **Testing** | JUnit 4.13.2, MockK 1.13.13, Kotlinx Coroutines Test 1.9.0 |
| **Build System** | Gradle 8.12 with Version Catalogs (`gradle/libs.versions.toml`) |

---

## 3. Design System & Minimal Dark Palette

The application adheres to an elegant, minimal dark aesthetic:

- **Primary Background:** `#0D0D10`
- **Secondary Background:** `#151519`
- **Card Background:** `#1B1B21`
- **Surface Variant:** `#23232B`
- **Border Color:** `#2C2C38`
- **Primary Accent Red:** `#D93655`
- **Dark Burgundy:** `#851D32`
- **Soft Pink:** `#E9A1AD`
- **Primary Text:** `#F5F1F0`
- **Secondary Text:** `#AAA5AA`
- **Muted Text:** `#77737A`
- **Success / Safe:** `#36B37E`
- **Warning / Alert:** `#E5A33B`
- **Error / Danger:** `#E44D5B`

Centralized design system files:
- `core/designsystem/Color.kt`
- `core/designsystem/Type.kt`
- `core/designsystem/Spacing.kt`
- `core/designsystem/Shape.kt`
- `core/designsystem/Theme.kt`
- `core/designsystem/Components.kt`

---

## 4. Application Modules Implemented

### Module 1: Authentication & PIN Security
- **Splash Screen:** Dynamic routing based on onboarding and authentication state.
- **Onboarding Screen:** 3-step walkthrough introducing Kolkata navigation, SOS protection, and community reporting.
- **Welcome Screen:** Gateway for account creation, sign-in, and terms acceptance.
- **Registration Screen:** Pre-API validation for name, email, 10-digit Indian phone number, and password matching.
- **Login Screen:** Secure token retrieval with session persistence.
- **PIN Creation & Confirmation:** 4-digit numeric keypad with matching validation.
- **PIN Unlock Screen:** Returning user unlock, failed attempt counter, and 5-minute lockout after 5 consecutive failures.
- **PIN Recovery Screen:** Secure account recovery using registered email and 6-digit verification code.
- **Biometric Unlock:** Fingerprint/Biometric unlock toggleable in settings.

### Module 2: Home Dashboard
- Personalized greeting based on time of day (Morning, Afternoon, Evening, Night).
- Live Kolkata GPS location indicator pill.
- Prominent destination search bar and quick destination chips (Home, Work, Sector V, Howrah).
- Large accessible SOS Emergency Banner.
- Trusted Emergency Contacts horizontal carousel with Primary badge.
- Honest Kolkata Safety Intelligence status card.
- Nearby Kolkata safety resources (SSKM Hospital, Lalbazar Police HQ, WB Women Helpline 181).
- Recent routes and community incident alerts preview.
- 5-tab Bottom Navigation: **Home**, **Explore**, **Reports**, **History**, **Profile**.

### Module 3: Map & Location
- Interactive Kolkata map powered by MapLibre Native Android.
- OpenStreetMap vector tile rendering with legal attribution.
- Camera centering on Kolkata center (`22.5650° N, 88.3550° E`) with bounding box limits.
- Real-time markers for current GPS location, source, destination, and incident hazard reports.
- Floating action buttons for quick route finding and incident reporting.

### Module 4: Source & Destination Search
- Default source set to current GPS location.
- Searchable source and destination fields with instant Swap button.
- 300ms debounced search query processing.
- Kolkata landmark search suggestions (Howrah, Sealdah, Park Street, Salt Lake, Airport, Victoria Memorial, etc.).
- Direct integration with saved places.

### Module 5: Route Generation & Alternatives
- Three distinct routing preference categories:
  1. **Fastest:** Calculated by shortest travel duration via arterial highways.
  2. **Safest:** Prioritizes well-lit, police-patrolled commercial boulevards.
  3. **Balanced:** Balances transit duration with arterial road connectivity.
- Polyline drawing across the map.
- Distance (km), duration (mins), and step-by-step navigation instructions.
- **Honest Safety Disclosure:** Does not invent artificial safety scores; explicitly notes that machine learning prediction models await backend deployment.

### Module 6: Route Details & Active Navigation
- Real-time turn-by-turn guidance instruction cards.
- Remaining distance and ETA calculation.
- Route deviation detection and on-demand route recalculation.
- Integrated `NavigationForegroundService` to satisfy Android background location requirements.
- One-touch emergency SOS button always accessible during navigation.

### Module 7: SOS & Emergency System
- Visually prominent red SOS trigger button.
- Configurable 5-second countdown with visual circular timer and instant cancellation button.
- **Backend Delivery Guarantee:** Explicitly validates whether the server confirmed receipt of the alert.
- Clear fallback to Android phone dialer with India's national emergency number (`112`).
- Emergency Services hub: direct calling for Kolkata Police Lalbazar HQ, SSKM Hospital, Medical College, WB Women Helpline (181), and Ambulance (102).
- Live location sharing intent via WhatsApp, SMS, or system share sheet.

### Module 8: Emergency Contacts Management
- Add, edit, delete, and view trusted contacts.
- Designate primary emergency contact.
- Pre-validation of 10-digit Indian mobile numbers (`6xxxxxxxxx` to `9xxxxxxxxx`).
- Dual synchronization with local Room database and Spring Boot backend.

### Module 9: Community Safety Reporting
- Report categories: Unsafe Location, Incident, Harassment, Poor Lighting, Suspicious Activity, Isolated Area, Other.
- Detailed description, location geocoding, and optional image attachment.
- **Privacy Protection:** Submissions are attributed to an anonymous community alias (e.g., "SafePath User #42") to protect reporter identity.
- Interactive list and map views with category filter chips.
- Community hazard confirmation & verification counter.

### Module 10: Saved Places & Trip History
- Save frequently visited locations (Home, Work, College, Favorites).
- Comprehensive route history stored locally in Room.
- One-tap re-routing to past destinations.
- Clear history action.

### Module 11: Safety Intelligence & Monitored Zones
- Detailed breakdown of Kolkata monitored safety zones:
  - *Salt Lake Sector V Commercial Hub:* 24x7 security, CCTV, police kiosks.
  - *Park Street & Camac Street Corridor:* Heavy street lighting and active foot traffic.
  - *Maidan & Victoria Green Belt:* Daylight-preferred open spaces.
  - *Sealdah Transit Perimeter:* High-density railway terminal zone.
- Route risk explanation UI.

### Module 12: User Profile & Security Settings
- Personal profile editing (name, phone, city).
- Change 4-digit security PIN.
- Biometric authentication toggle.
- Configurable Spring Boot Base URL (supports emulator `10.0.2.2` and physical device laptop LAN IP).
- Demonstration / Offline mode toggle for reliable CSE evaluation.
- Secure logout and complete account data deletion.

### Module 13: Future ML Integration Architecture
- Prepared nullable data fields in domain and DTO models:
  - `riskScore: Float?`
  - `riskLevel: RiskLevel?`
  - `confidence: Float?`
  - `riskFactors: List<String>?`
  - `modelVersion: String?`
  - `evaluatedAt: String?`
- When the machine learning microservice is trained and deployed, the UI is architected to display safety predictions without breaking database or presentation logic.

---

## 5. Backend Integration (Spring Boot REST API)

### Base URL Configuration
- **Android Emulator:** `http://10.0.2.2:8080/api/v1/`
- **Physical Phone:** Navigate to `Settings` -> `Spring Boot API Base URL` -> Enter your laptop LAN IP (e.g. `http://192.168.1.15:8080/api/v1/`).

### Implemented Endpoints
- **Authentication:**
  - `POST /api/v1/auth/register`
  - `POST /api/v1/auth/login`
  - `POST /api/v1/auth/refresh`
  - `POST /api/v1/auth/logout`
  - `POST /api/v1/auth/pin/recovery`
- **Users:**
  - `GET /api/v1/users/me`
  - `PUT /api/v1/users/me`
  - `DELETE /api/v1/users/me`
- **Locations & Routing:**
  - `GET /api/v1/locations/search?q={query}`
  - `GET /api/v1/locations/reverse-geocode?lat={lat}&lng={lng}`
  - `POST /api/v1/routes`
  - `GET /api/v1/routes/{routeId}`
  - `POST /api/v1/routes/{routeId}/recalculate`
  - `GET /api/v1/routes/history`
- **Emergency & SOS:**
  - `GET /api/v1/emergency/contacts`
  - `POST /api/v1/emergency/contacts`
  - `PUT /api/v1/emergency/contacts/{id}`
  - `DELETE /api/v1/emergency/contacts/{id}`
  - `POST /api/v1/emergency/sos`
  - `GET /api/v1/emergency/sos/{id}`
- **Community Reports:**
  - `POST /api/v1/reports`
  - `GET /api/v1/reports`
  - `GET /api/v1/reports/nearby`
  - `GET /api/v1/reports/{id}`
  - `POST /api/v1/reports/{id}/verify`
- **Saved Places & Safety Zones:**
  - `GET /api/v1/places/saved`
  - `POST /api/v1/places/saved`
  - `DELETE /api/v1/places/saved/{id}`
  - `GET /api/v1/safety/nearby`
  - `GET /api/v1/safety/zones`

---

## 6. Project Directory Structure

```
safepath-android/
├── gradle/
│   └── libs.versions.toml             # Version catalog (AGP, Kotlin 2.0, Compose, Hilt, Room, MapLibre)
├── app/
│   ├── build.gradle.kts               # Module build configuration
│   ├── proguard-rules.pro             # ProGuard / R8 rules
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml    # Permissions (Location, Biometrics, Foreground Service)
│       │   ├── java/com/safepath/kolkata/
│       │   │   ├── SafePathApplication.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── core/
│       │   │   │   ├── common/        # Resource<T> result wrapper
│       │   │   │   ├── database/      # DatabaseModule (Room + Hilt)
│       │   │   │   ├── designsystem/  # Color, Type, Shape, Spacing, Theme, Components
│       │   │   │   ├── location/      # NavigationForegroundService
│       │   │   │   ├── maps/          # MapLibreConfig, MapViewContainer
│       │   │   │   ├── navigation/    # Screen routes, SafePathNavGraph, Bottom Navigation
│       │   │   │   ├── network/       # NetworkModule (OkHttp, Retrofit, Serialization)
│       │   │   │   └── security/      # KeystoreManager (AES/GCM), EncryptedStorage (Salt/Hash)
│       │   │   ├── data/
│       │   │   │   ├── local/         # Entities, DAOs, AppDatabase
│       │   │   │   ├── remote/        # Retrofit API service, DTOs, AuthInterceptor
│       │   │   │   └── repository/    # Repository implementations with offline fallback
│       │   │   ├── domain/
│       │   │   │   ├── model/         # User, Route, LocationPoint, SosEvent, SafetyReport, etc.
│       │   │   │   └── repository/    # Repository interfaces
│       │   │   ├── feature/
│       │   │   │   ├── auth/          # Splash, Onboarding, Welcome, Register, Login, PinScreens
│       │   │   │   ├── contacts/      # EmergencyContactsScreen, AddContactScreen
│       │   │   │   ├── emergency/     # SosScreens (Main, Countdown, Status, Services, LiveShare)
│       │   │   │   ├── history/       # Route History
│       │   │   │   ├── home/          # Home Dashboard
│       │   │   │   ├── map/           # Interactive Explore Map
│       │   │   │   ├── navigation/    # Turn-by-turn Navigation Screen
│       │   │   │   ├── profile/       # Profile, Edit Profile
│       │   │   │   ├── reports/       # Community Reports, Create Report, Report Details
│       │   │   │   ├── route/         # Route Selection & Alternatives (Fastest, Safest, Balanced)
│       │   │   │   ├── safety/        # Safety Intelligence Dashboard
│       │   │   │   ├── savedplaces/   # Saved Places
│       │   │   │   ├── search/        # Route Search (Source, Destination, Debounce)
│       │   │   │   └── settings/      # Security, LAN IP, Demo Mode Settings
│       │   │   └── di/
│       │   │       └── RepositoryModule.kt
│       │   └── res/                   # Drawables, mipmaps, strings, themes, data extraction rules
│       └── test/java/com/safepath/kolkata/
│           ├── AuthViewModelTest.kt
│           ├── EmergencyViewModelTest.kt
│           ├── ReportViewModelTest.kt
│           ├── RouteViewModelTest.kt
│           ├── SecurityAndPinTest.kt
│           ├── ValidationTest.kt
│           └── util/MainDispatcherRule.kt
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 7. Build & Testing Instructions

### Prerequisites
- **JDK:** Java 21 LTS installed (`C:\Program Files\Java\jdk-21.0.10` or configured `JAVA_HOME`).
- **Android SDK:** Compile SDK 35, Build Tools 35.0.0, Platform android-35 installed.

### Commands to Run from Terminal / PowerShell

1. **Clean Project:**
   ```powershell
   .\gradlew.bat clean
   ```

2. **Execute Full Test Suite (21 Unit Tests):**
   ```powershell
   .\gradlew.bat testDebugUnitTest
   ```

3. **Assemble Debug APK:**
   ```powershell
   .\gradlew.bat assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`

---

## 8. How to Open and Run in Android Studio

1. Launch **Android Studio**.
2. Select **Open** and browse to this directory:
   `SafePath-Kolkata(anti)/safepath-android`
3. Allow Gradle to perform project synchronization.
4. Select an Android Emulator (API 30+ recommended) or connect a physical Android phone via USB debugging.
5. Click **Run 'app'** (`Shift + F10`).
