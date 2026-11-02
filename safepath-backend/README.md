# SafePath Kolkata — Spring Boot Backend

> **Category**: Women's Personal Safety and Smart Navigation  
> **Platform**: Spring Boot 3.3.5 Backend + PostgreSQL / PostGIS Persistence Layer  
> **Geographical Focus**: Kolkata Metropolitan Area, West Bengal, India  
> **Target Frontend**: Android Application (Kotlin / Jetpack Compose)

---

## 1. System Overview

SafePath Kolkata is a mission-critical backend engine designed to empower personal safety, community reporting, distress assistance, and safe navigation across Kolkata. The architecture is engineered according to clean layered principles (`Controller -> Service -> Repository -> Database`) with complete decoupling between database entities, data transfer objects (DTOs), and external routing/geocoding providers.

---

## 2. Technology Stack

- **Java**: 21 LTS (Oracle JDK 21.0.10)
- **Framework**: Spring Boot 3.3.5
- **Security**: Spring Security 6 with JWT (io.jsonwebtoken JJWT 0.12.6) and BCrypt
- **Persistence**: Spring Data JPA & Hibernate Spatial 6.5
- **Database**: PostgreSQL 16+ with PostGIS 3.4+ spatial extension
- **Migrations**: Flyway (12 versioned migrations)
- **Spatial Topology**: JTS (Java Topology Suite) 1.19.0 (SRID 4326)
- **Caching**: Caffeine Cache for geocoding and routing resilience
- **HTTP Client**: Spring Reactive WebClient with bounded timeouts
- **Documentation**: Springdoc OpenAPI / Swagger UI 2.6.0
- **Testing**: JUnit 5, Mockito, AssertJ, Spring Test MockMvc, H2
- **Containerization**: Docker & Docker Compose

---

## 3. Architecture & Package Structure

```
safepath-backend/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── mvn.cmd
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/safepath/kolkata/
    │   │   ├── SafePathApplication.java
    │   │   ├── admin/
    │   │   │   ├── controller/AdminController.java
    │   │   │   ├── dto/ (AdminDashboardResponse, UpdateReportStatusRequest, AuditLogResponse)
    │   │   │   ├── entity/AdminAuditLog.java
    │   │   │   ├── initializer/AdminInitializer.java
    │   │   │   ├── repository/AdminAuditLogRepository.java
    │   │   │   └── service/AdminService.java
    │   │   ├── auth/
    │   │   │   ├── controller/AuthController.java
    │   │   │   ├── dto/ (RegisterRequest, LoginRequest, RefreshTokenRequest, LogoutRequest, PinRecovery...)
    │   │   │   └── service/ (AuthService, PinRecoveryService)
    │   │   ├── common/
    │   │   │   ├── dto/ (ApiResponse, PagedResponse, CoordinatesDto)
    │   │   │   ├── exception/ (GlobalExceptionHandler, ApiErrorResponse, ApiException, ResourceNotFound...)
    │   │   │   ├── security/ (JwtTokenProvider, JwtAuthenticationFilter, RateLimitingFilter, SecurityUtils, UserPrincipal, CustomUserDetailsService)
    │   │   │   └── spatial/GeometryUtil.java
    │   │   ├── config/ (SecurityConfig, OpenApiConfig, WebClientConfig)
    │   │   ├── emergency/
    │   │   │   ├── controller/ (EmergencyContactController, SosController)
    │   │   │   ├── dto/ (EmergencyContactRequest, SosTriggerRequest, SosResponse, SosLocationUpdateRequest...)
    │   │   │   ├── entity/ (EmergencyContact, SosEvent, SosNotification)
    │   │   │   ├── provider/ (NotificationProvider, LogNotificationProvider)
    │   │   │   ├── repository/ (EmergencyContactRepository, SosEventRepository, SosNotificationRepository)
    │   │   │   └── service/ (EmergencyContactService, SosService)
    │   │   ├── history/
    │   │   │   ├── controller/RouteHistoryController.java
    │   │   │   ├── dto/RouteHistoryResponse.java
    │   │   │   └── service/RouteHistoryService.java
    │   │   ├── location/
    │   │   │   ├── controller/LocationController.java
    │   │   │   ├── dto/ (LocationSearchResult, ReverseGeocodeResult)
    │   │   │   ├── provider/ (GeocodingProvider, NominatimGeocodingProvider)
    │   │   │   └── service/LocationService.java
    │   │   ├── report/
    │   │   │   ├── controller/ReportController.java
    │   │   │   ├── dto/ (CreateReportRequest, ReportResponse, VerifyReportRequest, ReportVerificationResponse)
    │   │   │   ├── entity/ (Report, ReportAttachment, ReportVerification)
    │   │   │   ├── repository/ (ReportRepository, ReportAttachmentRepository, ReportVerificationRepository)
    │   │   │   ├── service/ReportService.java
    │   │   │   └── storage/ (AttachmentStorageProvider, LocalAttachmentStorageProvider)
    │   │   ├── route/
    │   │   │   ├── controller/RouteController.java
    │   │   │   ├── dto/ (RouteRequest, RouteResponse, RouteStepDto, RoutePreference, RouteRiskLevel)
    │   │   │   ├── entity/RouteHistory.java
    │   │   │   ├── provider/ (RouteProvider, OsrmRouteProvider)
    │   │   │   ├── repository/RouteHistoryRepository.java
    │   │   │   └── service/RouteService.java
    │   │   ├── safety/
    │   │   │   ├── controller/SafetyController.java
    │   │   │   ├── dto/ (SafetyZoneResponse, NearbySafetySummaryResponse, RiskScoreDto)
    │   │   │   ├── entity/ (SafetyZone, RoadSegment, SafetyZoneType)
    │   │   │   ├── repository/ (SafetyZoneRepository, RoadSegmentRepository)
    │   │   │   ├── scoring/ (SafetyScoringProvider, UnavailableSafetyScoringProvider, FastApiSafetyScoringProvider)
    │   │   │   └── service/SafetyService.java
    │   │   ├── savedplace/
    │   │   │   ├── controller/SavedPlaceController.java
    │   │   │   ├── dto/ (SavedPlaceRequest, SavedPlaceResponse, PlaceType)
    │   │   │   ├── entity/SavedPlace.java
    │   │   │   ├── repository/SavedPlaceRepository.java
    │   │   │   └── service/SavedPlaceService.java
    │   │   └── user/
    │   │       ├── controller/UserController.java
    │   │       ├── dto/ (UserProfileResponse, UpdateUserRequest, UserPreferenceDto)
    │   │       ├── entity/ (User, UserRole, UserSession, UserPreference)
    │   │       ├── repository/ (UserRepository, UserSessionRepository, UserPreferenceRepository)
    │   │       └── service/UserService.java
    │   └── resources/
    │       ├── application.yml
    │       ├── application-local.yml
    │       └── db/migration/
    │           ├── V1__enable_postgis.sql
    │           ├── V2__create_users.sql
    │           ├── V3__create_user_sessions.sql
    │           ├── V4__create_user_preferences.sql
    │           ├── V5__create_emergency_contacts.sql
    │           ├── V6__create_saved_places.sql
    │           ├── V7__create_route_history.sql
    │           ├── V8__create_reports.sql
    │           ├── V9__create_sos_events.sql
    │           ├── V10__create_safety_tables.sql
    │           ├── V11__create_admin_audit_logs.sql
    │           └── V12__seed_initial_kolkata_data.sql
    └── test/
        ├── java/com/safepath/kolkata/
        │   ├── SafePathApplicationTest.java
        │   ├── admin/AdminServiceTest.java
        │   ├── auth/ (AuthServiceTest, AuthControllerTest)
        │   ├── common/ (GeometryUtilTest, JwtTokenProviderTest, GlobalExceptionHandlerTest)
        │   ├── emergency/ (EmergencyContactServiceTest, SosServiceTest)
        │   ├── location/ (LocationServiceTest, NominatimGeocodingProviderTest)
        │   ├── report/ (ReportServiceTest, ReportControllerTest)
        │   ├── route/ (RouteServiceTest, OsrmRouteProviderTest, RouteControllerTest)
        │   ├── safety/ (SafetyServiceTest, SafetyControllerTest)
        │   ├── savedplace/SavedPlaceServiceTest.java
        │   └── user/UserServiceTest.java
        └── resources/application-test.yml
```

---

## 4. Database Schema & Flyway Migrations

The database is built on **PostgreSQL with PostGIS** spatial capabilities. Coordinates use **WGS84 (SRID 4326)** and GiST spatial indexing for high-performance radius queries (`ST_DWithin`, `ST_Distance`).

| Migration File | Description & Core Tables |
|---|---|
| `V1__enable_postgis.sql` | Enables `uuid-ossp` and `postgis` extensions |
| `V2__create_users.sql` | `users` (id, full_name, email, phone, password_hash, role, enabled) |
| `V3__create_user_sessions.sql` | `user_sessions` (token hash, expires_at, revoked_at) |
| `V4__create_user_preferences.sql` | `user_preferences` (preference_key, preference_value) |
| `V5__create_emergency_contacts.sql` | `emergency_contacts` (contact_name, phone_number, relationship, is_primary) |
| `V6__create_saved_places.sql` | `saved_places` (name, address, location `GEOMETRY(Point, 4326)`, place_type) with GiST index |
| `V7__create_route_history.sql` | `route_history` (source, destination, distance, duration, route_type) with GiST index |
| `V8__create_reports.sql` | `reports`, `report_attachments`, `report_verifications` with GiST index |
| `V9__create_sos_events.sql` | `sos_events`, `sos_notifications` with GiST index |
| `V10__create_safety_tables.sql` | `road_segments`, `safety_zones` with GiST index |
| `V11__create_admin_audit_logs.sql` | `admin_audit_logs` (admin_user_id, action, entity_type, ip_address) |
| `V12__seed_initial_kolkata_data.sql` | Kolkata police headquarters, Lalbazar, Park Street, SSKM Hospital, Medical College, Esplanade Metro, Howrah Station |

---

## 5. Environment Variables Configuration

| Variable | Description | Default |
|---|---|---|
| `SERVER_PORT` | HTTP server port | `8080` |
| `SPRING_PROFILES_ACTIVE` | Active Spring profile (`local`, `prod`, `test`) | `local` |
| `DB_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/safepath_kolkata` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |
| `JWT_SECRET` | 256-bit+ HMAC SHA key for access tokens | *(Pre-configured secure key)* |
| `JWT_ACCESS_EXPIRATION_MS` | Access token lifespan (15 mins) | `900000` |
| `JWT_REFRESH_EXPIRATION_MS` | Refresh token lifespan (7 days) | `604800000` |
| `AUTH_RATE_LIMIT_PER_MIN` | Rate limit threshold per IP for auth | `20` |
| `INITIAL_ADMIN_EMAIL` | Default administrator email | `admin@safepathkolkata.org` |
| `INITIAL_ADMIN_PASSWORD` | Default administrator password | `Admin@SafePath2026` |
| `NOMINATIM_BASE_URL` | OpenStreetMap Nominatim geocoding URL | `https://nominatim.openstreetmap.org` |
| `OSRM_BASE_URL` | OpenStreetMap OSRM routing engine URL | `https://router.project-osrm.org` |
| `ML_SAFETY_SCORING_ENABLED`| Future Python FastAPI ML service toggle | `false` *(Disabled by default)* |
| `FASTAPI_ML_URL` | Future FastAPI inference service URL | `http://localhost:8000` |
| `STORAGE_LOCAL_DIR` | Image attachment upload storage directory | `./uploads` |

---

## 6. How to Run

### Option A: Using Docker Compose (Recommended for Production/Complete Stack)

1. Ensure Docker Desktop / Docker Engine is running.
2. In the project directory, run:
   ```bash
   docker compose up -d --build
   ```
3. Docker Compose will automatically:
   - Start the PostgreSQL 16 container with PostGIS 3.4 enabled.
   - Wait for the database healthcheck to pass.
   - Build and start the Spring Boot backend container.
   - Execute all Flyway migrations (`V1` to `V12`).
   - Initialize the default admin account.

### Option B: Running Locally with Maven

1. Start your local PostgreSQL server with PostGIS installed and create the database:
   ```sql
   CREATE DATABASE safepath_kolkata;
   ```
2. Build and run tests:
   ```powershell
   .\mvn.cmd clean test
   ```
3. Run the Spring Boot application:
   ```powershell
   .\mvn.cmd spring-boot:run
   ```

---

## 7. Interactive API Documentation (Swagger / OpenAPI)

Once the application is running, access Swagger UI in your browser:
```
http://localhost:8080/swagger-ui/index.html
```
Raw OpenAPI 3.0 specification:
```
http://localhost:8080/v3/api-docs
```

---

## 8. API Endpoint Specification

### Authentication & PIN Recovery (`/api/v1/auth`)
- `POST /api/v1/auth/register` — Register a new account (`fullName`, `email`, `phone`, `password`).
- `POST /api/v1/auth/login` — Authenticate credentials; returns access token, refresh token, and user profile.
- `POST /api/v1/auth/refresh` — Rotate refresh token and obtain fresh access token.
- `POST /api/v1/auth/logout` — Revoke active refresh token session.
- `POST /api/v1/auth/pin-recovery/initiate` — Request verified recovery code for Android app-lock.
- `POST /api/v1/auth/pin-recovery/verify` — Verify recovery code and acquire single-use PIN reset token.

### User Profile & Preferences (`/api/v1/users`)
- `GET /api/v1/users/me` — Retrieve authenticated user profile.
- `PUT /api/v1/users/me` — Update name or phone number.
- `DELETE /api/v1/users/me` — Delete account and associated records.
- `GET /api/v1/users/me/preferences` — List user preferences.
- `PUT /api/v1/users/me/preferences` — Set/update preference key-value pair.

### Location & Geocoding (`/api/v1/locations`)
- `GET /api/v1/locations/search?q={query}` — Place search with caching and Kolkata fallback.
- `GET /api/v1/locations/reverse-geocode?lat={lat}&lon={lon}` — Reverse geocode coordinates to street address.

### Routing System (`/api/v1/routes`)
- `POST /api/v1/routes` — Calculate route candidates (`FASTEST`, `SAFEST`, `SHORTEST`). Automatically records route in user history when authenticated. Defaults `riskLevel: UNAVAILABLE` in Phase 1.

### Safety Information (`/api/v1/safety`)
- `GET /api/v1/safety/zones` — List all registered safety zones, police stations, and safe shelters.
- `GET /api/v1/safety/zones/type/{type}` — Filter safety zones by type.
- `GET /api/v1/safety/nearby?lat={lat}&lon={lon}&radiusMeters={radius}` — Radius-based nearby safety infrastructure, incidents count, and risk evaluation.

### Emergency & SOS (`/api/v1/emergency`)
- `GET /api/v1/emergency/contacts` — List current user's emergency contacts.
- `POST /api/v1/emergency/contacts` — Add emergency contact (max 5, primary flag support).
- `PUT /api/v1/emergency/contacts/{id}` — Update emergency contact.
- `DELETE /api/v1/emergency/contacts/{id}` — Remove emergency contact.
- `POST /api/v1/emergency/sos` — Trigger SOS distress event, alert emergency contacts with accurate delivery status.
- `GET /api/v1/emergency/sos/{id}` — Get SOS status and contact dispatch audit log.
- `POST /api/v1/emergency/sos/{id}/cancel` — Cancel an active SOS event.
- `POST /api/v1/emergency/sos/{id}/location` — Stream real-time location updates during active SOS.

### Community Incident Reports (`/api/v1/reports`)
- `POST /api/v1/reports` — Submit safety incident report (`HARASSMENT`, `SUSPICIOUS_ACTIVITY`, `POOR_LIGHTING`, `ISOLATED_AREA`, `UNSAFE_LOCATION`, `OTHER`).
- `GET /api/v1/reports` — Paginated public reports list (reporter identity strictly redacted).
- `GET /api/v1/reports/nearby` — Spatial radius query for active community reports.
- `GET /api/v1/reports/{id}` — Get report details.
- `POST /api/v1/reports/{id}/verify` — Vote to confirm or dispute a report (community consensus auto-moderation).
- `POST /api/v1/reports/attachments` — Upload image evidence (JPEG/PNG/WebP).

### Saved Places (`/api/v1/places/saved`)
- `GET /api/v1/places/saved` — Paginated user saved locations.
- `POST /api/v1/places/saved` — Save a location (`HOME`, `WORK`, `COLLEGE`, `OTHER`).
- `DELETE /api/v1/places/saved/{id}` — Remove a saved place.

### Route History (`/api/v1/routes/history`)
- `GET /api/v1/routes/history` — Paginated user route navigation history.
- `GET /api/v1/routes/history/{id}` — Retrieve trip details.
- `DELETE /api/v1/routes/history/{id}` — Remove navigation trip from history.

### Admin Operations (`/api/v1/admin`) — Requires `ROLE_ADMIN`
- `GET /api/v1/admin/dashboard` — Operational metrics (total users, reports, pending review, SOS events, safety zones).
- `GET /api/v1/admin/users` — Paginated user directory.
- `GET /api/v1/admin/reports` — Filter and review reports for moderation.
- `PUT /api/v1/admin/reports/{id}/status` — Update report status (`VERIFIED`, `REJECTED`, `RESOLVED`, `UNDER_REVIEW`) with audit logging.
- `GET /api/v1/admin/safety-data` — Review all safety zones and metadata.
- `GET /api/v1/admin/audit-logs` — Administrative action audit log history.

---

## 9. Security & Privacy Highlights

1. **No Plaintext Credential Persistence**: Passwords hashed with adaptive BCrypt (12 rounds). Refresh tokens stored as SHA-256 hashes in `user_sessions`.
2. **Reporter Privacy Protection**: All public report endpoints (`/api/v1/reports/**`) redact user identifiers (`user_id`, email, phone, name) to protect whistleblowers and vulnerable individuals from retaliation.
3. **App PIN Recovery Architecture**: 4-digit PINs are exclusively retained on Android clients in encrypted keystore. If forgotten, backend coordinates verified email recovery codes to generate a single-use authorization reset token without exposing backend passwords.
4. **Rate Limiting**: Integrated sliding-window counter protecting `/api/v1/auth/login` and `/api/v1/auth/register` from brute-force dictionary attacks.
5. **Zero Stack Trace Leaks**: Global exception handler transforms all unhandled exceptions into structured `ApiErrorResponse` DTOs, masking internal database errors.

---

## 10. Future Python FastAPI ML Integration Architecture

The backend is fully pre-architected for future Machine Learning integration without requiring any architectural changes to controllers or the Android frontend:

```
Android Frontend
      │
      ▼
Spring Boot Backend (RouteController / SafetyController)
      │
      ├──> OsrmRouteProvider (Candidate Routes & Waypoints)
      │
      ├──> PostGIS (Nearby Police Stations, Safe Shelters, Lighting, Incident History)
      │
      ▼
SafetyScoringProvider (Interface)
      ├── UnavailableSafetyScoringProvider (Active in Phase 1)
      └── FastApiSafetyScoringProvider     (Configurable via ML_SAFETY_SCORING_ENABLED=true)
               │
               ▼ HTTP POST (timeout-bounded WebClient)
          Python FastAPI ML Inference Service (Port 8000)
               │
               ▼
          Scored Safe Routes & Risk Heatmaps
```

When the ML model is ready, simply deploy the FastAPI service and set:
```bash
ML_SAFETY_SCORING_ENABLED=true
FASTAPI_ML_URL=http://your-ml-service:8000
```
No Java code modification is required.

---

## 11. Automated Test Results

Executing `mvn test` runs all automated test suites:

- **Unit Tests**:
  - `AuthServiceTest` (Registration, login, duplicate detection, token rotation)
  - `UserServiceTest` (Profile retrieval, update constraints, duplicate phone prevention)
  - `LocationServiceTest` & `NominatimGeocodingProviderTest` (Place search, fallback logic)
  - `RouteServiceTest` & `OsrmRouteProviderTest` (Route calculation, fallback speed, unavailable risk scores)
  - `SafetyServiceTest` (Nearby safety zones, distance calculations)
  - `EmergencyContactServiceTest` (Primary flag handling, 5 contacts limit)
  - `SosServiceTest` (Distress trigger, NOT_CONFIGURED dispatch state, cancel)
  - `ReportServiceTest` (Submission, reporter privacy, community verification consensus)
  - `SavedPlaceServiceTest` (Ownership filtering, place creation)
  - `AdminServiceTest` (Metrics aggregation, report moderation, audit logs)
  - `GeometryUtilTest` (WGS84 SRID 4326 point creation, coordinate boundaries, Haversine formula)
  - `JwtTokenProviderTest` (Token signing, claim parsing, SHA-256 hash validation)
  - `GlobalExceptionHandlerTest` (Error response structure, sanitization)
- **Integration Tests (MockMvc)**:
  - `SafePathApplicationTest` (Spring context bootstrap, Hibernate Spatial integration, Flyway, Admin initializer)
  - `AuthControllerTest` (Registration validation, login, PIN recovery endpoints)
  - `RouteControllerTest` (Route calculations, risk level validation)
  - `SafetyControllerTest` (Public zones and nearby safety summaries)
  - `ReportControllerTest` (Public reports query, privacy checks)

**Test Summary**:
```
[INFO] Results:
[INFO] Tests run: 47, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
