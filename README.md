# ArrMate - Sonarr & Radarr Client for Android

A cross-platform native client for managing **Sonarr** (TV) and **Radarr** (Movie) instances with typed v3 API architecture, hardware-backed AndroidKeyStore security, debounced search, library browsing, live download queue, release calendar, and multi-instance management.

---

## Features

1. **Instance Management**
   - Add, edit, test, and delete multiple Sonarr and Radarr servers.
   - Per-instance fields: Name, Type (Sonarr/Radarr), Base URL, API Key, optional HTTP Basic Auth credentials, and self-signed SSL certificate bypass.
   - **Connection Testing**: Calls `GET /api/v3/system/status` to report real server version, branch, and status.
   - **Hardware-Backed Security**: Encrypts API keys and passwords with `AndroidKeyStore` using AES-256 GCM (`AES/GCM/NoPadding`). Never stored in plain text.
   - Authentication via `X-Api-Key` headers on all requests.
   - URL normalization: trims trailing slashes, prepends protocol, and supports base paths like `/sonarr` or `/radarr`.

2. **Search & Add**
   - **Radarr**: Queries `GET /api/v3/movie/lookup?term=...` and posts to `POST /api/v3/movie`.
   - **Sonarr**: Queries `GET /api/v3/series/lookup?term=...` and posts to `POST /api/v3/series`.
   - **Pre-Add Configuration**:
     - Pick root folder (`GET /api/v3/rootfolder`) with free disk space calculation.
     - Pick quality profile (`GET /api/v3/qualityprofile`).
     - Monitored state toggle.
     - Radarr: Minimum availability (`announced`, `inCinemas`, `released`, `deleted`).
     - Sonarr: Series type (`standard`, `daily`, `anime`) & season monitoring options (`all`, `future`, `missing`, etc.).
     - Start search immediately toggle (`searchForMovie` / `searchForMissingEpisodes`).
   - "Already in library" badge detection.
   - Poster, title, year, and overview preview.

3. **Library Management**
   - Fetches movies (`GET /api/v3/movie`) or series (`GET /api/v3/series`).
   - Posters, status badges, season/episode counts, disk size, and monitored indicators.
   - In-library text search and Monitored/Unmonitored filter chips.
   - **Media Detail Sheet**:
     - Overview, path, size on disk, season statistics.
     - Real-time monitoring toggle (`PUT /api/v3/movie/{id}` or `PUT /api/v3/series/{id}`).
     - Trigger interactive search (`POST /api/v3/command` with `MoviesSearch` or `SeriesSearch`).
     - Delete media with confirmation modal and optional "Delete files from disk" checkbox.

4. **Activity (Queue & Calendar)**
   - **Live Download Queue** (`GET /api/v3/queue`):
     - Active downloads, title, download client, protocol (Usenet/Torrent).
     - Progress bar with percentage, downloaded vs total bytes, and estimated time remaining.
   - **Upcoming Releases Calendar** (`GET /api/v3/calendar`):
     - 30-day upcoming release schedule (cinema, digital, physical releases for movies; air dates for TV episodes).
     - Monitored and downloaded (`hasFile`) indicators.

5. **Settings & Defaults**
   - Set default root folder and default quality profile per server.
   - Theme toggle: Dark Mode, Light Mode, or System Default.
   - Instant server switcher accessible from any screen via the top navigation bar.

---

## API Endpoints Used (v3)

| Service | Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **System** | `GET` | `/api/v3/system/status` | Tests connection, returns app name and server version |
| **System** | `GET` | `/api/v3/rootfolder` | Retrieves available root folders and free disk space |
| **System** | `GET` | `/api/v3/qualityprofile` | Retrieves configured quality profiles |
| **System** | `POST` | `/api/v3/command` | Triggers background commands (e.g. `MoviesSearch`, `SeriesSearch`) |
| **Radarr** | `GET` | `/api/v3/movie` | Retrieves all movies in the Radarr library |
| **Radarr** | `GET` | `/api/v3/movie/{id}` | Retrieves movie details |
| **Radarr** | `GET` | `/api/v3/movie/lookup?term={query}` | Searches movies on TMDb via Radarr |
| **Radarr** | `POST` | `/api/v3/movie` | Adds a movie to Radarr library |
| **Radarr** | `PUT` | `/api/v3/movie/{id}` | Updates movie monitoring status or settings |
| **Radarr** | `DELETE`| `/api/v3/movie/{id}?deleteFiles={bool}` | Deletes a movie with optional file removal |
| **Sonarr** | `GET` | `/api/v3/series` | Retrieves all series in the Sonarr library |
| **Sonarr** | `GET` | `/api/v3/series/{id}` | Retrieves series details |
| **Sonarr** | `GET` | `/api/v3/series/lookup?term={query}` | Searches TV series on TheTVDb via Sonarr |
| **Sonarr** | `POST` | `/api/v3/series` | Adds a series to Sonarr library |
| **Sonarr** | `PUT` | `/api/v3/series/{id}` | Updates series monitoring status or settings |
| **Sonarr** | `DELETE`| `/api/v3/series/{id}?deleteFiles={bool}` | Deletes a series with optional file removal |
| **Activity** | `GET` | `/api/v3/queue` | Retrieves downloading items and progress |
| **Activity** | `GET` | `/api/v3/calendar?start={iso}&end={iso}` | Retrieves upcoming release and air dates |

---

## Project Structure Overview

```
app/src/main/java/com/example/
├── ArrMateApp.kt                   # Application entry point with Room & Repo singletons
├── MainActivity.kt                 # Root Composable host, TopBar, BottomNav, Snackbars
├── security/
│   └── KeystoreManager.kt          # AndroidKeyStore AES-256 GCM encryption/decryption
├── data/
│   ├── model/
│   │   ├── Instance.kt             # ServerInstance Room entity & InstanceType enum
│   │   ├── CommonModels.kt         # SystemStatus, RootFolder, QualityProfile, Command
│   │   ├── RadarrModels.kt         # RadarrMovie, MovieAddRequest, MovieAddOptions
│   │   ├── SonarrModels.kt         # SonarrSeries, SeriesAddRequest, SonarrSeason
│   │   ├── QueueModels.kt          # QueueResponse, QueueItem, SonarrEpisode
│   │   └── CalendarModels.kt       # Unified CalendarReleaseItem model
│   ├── db/
│   │   ├── InstanceDao.kt          # Room DAO for instances & default server flags
│   │   ├── AppDatabase.kt          # Room Database definition
│   │   └── Converters.kt           # Room TypeConverters for InstanceType
│   └── repository/
│       ├── InstanceRepository.kt   # Server CRUD, test connection, active instance flow
│       └── ArrRepository.kt        # Network operations delegating to active server
├── network/
│   ├── ArrHttpClientFactory.kt     # OkHttp client builder with X-Api-Key, SSL, timeouts, retries
│   ├── ArrImageHelper.kt           # Media poster and banner URL resolver
│   ├── RadarrApi.kt                # Retrofit interface for Radarr v3 API
│   ├── SonarrApi.kt                # Retrofit interface for Sonarr v3 API
│   └── NetworkResult.kt            # Network result sealed class
├── ui/
│   ├── theme/
│   │   ├── Color.kt                # Arr branded color tokens (Sonarr cyan, Radarr orange, dark surfaces)
│   │   ├── Theme.kt                # ArrMateTheme (Dark/Light/System)
│   │   └── Type.kt                 # Material 3 Typography
│   ├── components/
│   │   ├── ArrTopBar.kt            # App bar with active server switcher & refresh
│   │   ├── ArrBottomNav.kt         # 4-destination navigation bar
│   │   ├── ServerBadge.kt          # Colored badge for Sonarr & Radarr
│   │   ├── StatusBadge.kt          # Colored badge for Downloaded/Missing/Continuing
│   │   ├── AsyncPosterImage.kt     # Cached Coil image component with placeholder
│   │   └── ConfirmationDialog.kt   # Dialog for destructive deletes with file removal toggle
│   ├── screens/
│   │   ├── instances/
│   │   │   ├── InstanceEditDialog.kt # Add/edit dialog with real-time test connection
│   │   │   └── InstanceListScreen.kt # Server management screen with status
│   │   ├── library/
│   │   │   ├── LibraryScreen.kt    # Media grid with search & monitored filters
│   │   │   └── MediaDetailSheet.kt # Media details, monitor toggle, search, delete
│   │   ├── search/
│   │   │   ├── SearchScreen.kt     # Debounced lookup with in-library indicator
│   │   │   └── AddMediaSheet.kt    # Add media modal sheet with root & profile pickers
│   │   ├── activity/
│   │   │   └── ActivityScreen.kt   # Queue and Calendar tabs
│   │   └── settings/
│   │       └── SettingsScreen.kt   # Default folders, profiles, and theme selector
│   └── viewmodel/
│       └── ArrViewModel.kt         # Central ViewModel managing state & coroutines
└── utils/
    ├── Formatters.kt               # Byte formatting (MB/GB), dates, and duration
    └── UrlUtils.kt                 # URL normalization and trailing slash helpers
```

---

## Instructions to Run & Setup

1. **Building the App**:
   The app uses Gradle Kotlin DSL with Jetpack Compose.
   To compile and verify the build:
   ```sh
   gradle :app:assembleDebug
   ```

2. **Connecting your first instance**:
   - Launch the app. If no servers are configured, the **Add Server** modal opens automatically.
   - Choose **Radarr** or **Sonarr**.
   - Enter your server's **Base URL** (e.g., `http://192.168.1.100:7878` or `https://my-domain.com/sonarr`).
   - Enter your **API Key** (found in your Sonarr/Radarr web interface under *Settings > General > Security > API Key*).
   - If using reverse proxy with Basic Authentication, enter username and password.
   - If using HTTPS with a self-signed certificate, enable **Allow Self-Signed Certs**.
   - Tap **Test Connection** to verify connectivity with `GET /api/v3/system/status`.
   - Tap **Save Server**.

3. **Enjoying ArrMate**:
   - Browse your existing library in **Library**.
   - Search for movies or series in **Search & Add** to add them to your collection.
   - Monitor download speed and queue in **Activity > Queue**.
   - Track upcoming air dates and releases in **Activity > Calendar**.
