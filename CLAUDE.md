# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Thai Bible Reader** (`ThaiBlibleApp`) is an Android app for reading the Thai Standard Version Bible (THSV 2011). The app provides chapter-by-chapter reading, full-text search, and verse pinning/bookmarking with custom colors. It supports three theme modes (Normal, Sepia, Dark) and adaptive layouts for phones and tablets.

**Key Data**: 66 books, 31,102 verses, 1,189 chapters from a pre-populated 18 MB SQLite database bundled as an asset.

## Tech Stack

| Component | Technology |
|---|---|
| Language | Kotlin 2.2.10 |
| UI Framework | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| Database | Room with two separate DBs (read-only Bible + read-write user pins) |
| Navigation | Compose Navigation (single-activity, 5 routes) |
| Dependency Injection | Manual `AppContainer` via `App.kt` (no Hilt/Dagger) |
| User Preferences | DataStore (font size, theme mode) |
| Build System | Gradle 8.x with KSP for Room code generation |
| Android SDK | Min 26, Target 35, Compile 35 |
| JVM Target | Java 17 |

## Build Commands

### Build & Run
```bash
# Debug build and install to device/emulator
./gradlew installDebug

# Release build (minified, optimized)
./gradlew assembleRelease

# Clean build
./gradlew clean build

# Build APK only (no install)
./gradlew assembleDebug
```

### Development
```bash
# Sync Gradle (resolves dependencies, regenerates Room code via KSP)
./gradlew clean build

# Lint (code quality)
# Note: No explicit lint task configured; rely on Kotlin compiler warnings and IDE inspection
```

### Testing
**Note**: No test suite is currently configured. Tests should be added in `app/src/test/` and `app/src/androidTest/` following Android Testing best practices.

### Project Structure
- **Root**: `build.gradle.kts`, `settings.gradle.kts`, Gradle wrapper, properties
- **App Module**: `app/build.gradle.kts` (single-module project)
- **Source Root**: `app/src/main/java/com/opentorah/thaibible/`
- **Resources**: `app/src/main/res/` (drawables, values, layouts)
- **Assets**: `app/src/main/assets/databases/THSV.db` (Bible data, 18 MB)
- **Generated**: `app/schemas/` (Room database schema exports for versioning)

## Architecture & Code Organization

### Two-Database Design

The app uses **two separate Room databases** to isolate mutable user data from static Bible content:

1. **`BibleDatabase`** (`THSV.db`)
   - Read-only, loaded from Android assets via `Room.createFromAsset("databases/THSV.db")`
   - Tables: `OPT_TORAH` (metadata), `OPT_BOOK` (66 books), `OPT_CHAPTER` (1,189 chapters), `OPT_VERSE` (31,102 verses)
   - Uses `fallbackToDestructiveMigration()` so asset updates don't require migration
   - Accessed via `BibleRepository` (single source of truth)

2. **`UserDatabase`** (`user.db`)
   - Read-write, created by Room in app data directory
   - Table: `pins` (user bookmarks with verse ranges and custom colors)
   - Migration: v1→v2 added `color` column with default `#2196F3`
   - Accessed via `PinRepository` (single source of truth)

### Data Layer

**Location**: `data/`

- **`bible/`**
  - `entity/`: `Book`, `Chapter`, `Verse`, `Torah` (Room entities mapping `OPT_*` tables)
  - `dao/`: `BookDao`, `ChapterDao`, `VerseDao` (DAOs returning `Flow<List<T>>` for reactive queries; suspend functions for one-shot reads)
  - `BibleDatabase.kt`: Room database definition with all DAOs

- **`user/`**
  - `entity/Pin.kt`: Bookmarks with verse range (`verseStart..verseEnd`) and color
  - `dao/PinDao.kt`: CRUD and search operations
  - `UserDatabase.kt`: Room database with migration handler

- **`repository/`**
  - `BibleRepository`: Wraps all Bible DB access (books by testament, chapters, verses, search)
  - `PinRepository`: Wraps all pin DB access (toggle, insert, delete, color updates); also hydrates pins with book names and verse text

- **`preferences/`**
  - `UserPreferences`: DataStore wrapper for font size (14–32 sp, default 18) and theme mode (Normal/Sepia/Dark)

### UI Layer

**Location**: `ui/`

- **`navigation/`**
  - `Screen.kt`: Sealed class defining 5 routes: `home`, `chapter/{bookNo}`, `reader/{bookNo}/{chapterNo}?highlightVerse={v}`, `search`, `pins`
  - `NavGraph.kt`: NavGraph composable gluing all screens to navigation controller

- **`screen/{feature}/`**
  - Each feature has a `*ViewModel` (manages state via StateFlow) and a `*Screen` composable
  - Features: `home` (book list), `chapter` (chapter picker), `reader` (verse display), `search` (full-text search), `pins` (bookmarks)
  - ViewModels use `viewModelFactory` helper to inject repositories

- **`adaptive/`**
  - `AdaptiveScaffold.kt`: Responsive layout switching based on `WindowWidthSizeClass`
    - **Compact** (phones): Single-pane with bottom navigation (3 tabs: อ่าน, ค้นหา, บุ๊คมาร์ค)
    - **Medium** (tablets): Two-pane (left: book/chapter picker; center: reader; right: pins sheet)
    - **Expanded** (large tablets): Three-pane (left: books + chapters; center: reader; right: pins)
  - `TabletReaderState.kt`: Manages tab state (selected book, chapter, verse highlight, panel visibility)
  - `BookChapterPane.kt`: Shared left-pane component

- **`components/`**
  - Shared composables: `VerseItem`, `BookListItem`, `SearchResultItem`, color picker, theme toggle, etc.
  - All verse highlighting and pin color UI lives here

- **`theme/`**
  - `Theme.kt`: Three Material 3 color schemes (Light, Dark, Sepia) + composable switch logic
  - `Color.kt`: Material 3 semantic colors (primary, secondary, surface, etc.)
  - `Type.kt`: Material 3 typography configuration
  - `ThemeMode.kt`: Enum for Normal/Sepia/Dark

### Dependency Injection

**No DI framework** (no Hilt, no Dagger). Instead:

1. **`App.kt`** (Application subclass) creates and holds all singletons:
   - Both Room databases
   - Both repositories
   - UserPreferences
   - All passed to ViewModels at creation time

2. **`ViewModelFactory`** generic helper in `di/ViewModelFactory.kt`:
   ```kotlin
   viewModelFactory { SomeViewModel(app.bibleRepository) }
   ```
   Used in both adaptive layouts and single-pane navigation

### Search

**Implementation**: Uses SQLite `LIKE` operator on `OPT_VERSE.CONTENTS` (no Full-Text Search). 

- Query preprocessing in `SearchViewModel`:
  - Strip U+200B (zero-width spaces used for Thai word breaks)
  - Escape LIKE metacharacters (`%`, `_`, `\`)
- DAO query: `WHERE CONTENTS LIKE '%' || :query || '%'`
- Limited to 200 results per search

### Key Conventions

- **Book numbering**: 1-based, Protestant canon order (Genesis=1, Revelation=66)
- **Thai text**: Contains U+200B zero-width spaces between syllables—preserve in all operations
- **OPT_* prefix**: Bible DB table naming convention
- **UI labels**: All in Thai; show English equivalents in documentation
- **DAOs**: 
  - Return `Flow<List<T>>` for observable/reactive queries
  - Use `suspend fun` for one-shot reads
- **StateFlow management**: ViewModels use `SharingStarted.WhileSubscribed(5000)` to avoid holding streams when UI is not active

## Notable Features

1. **Adaptive Multi-Pane Layout**: Three responsive variants (phone single-pane, tablet two-pane, large tablet three-pane) with sliding side panels and animated transitions
2. **Custom Pin Colors**: Each bookmarked verse can have a custom hex color with Material 3 color picker
3. **Three Theme Modes**: Normal (system-aware), Sepia (warm reading), Dark (OLED-friendly)
4. **Font Size Persistence**: User-adjustable text size (14–32 sp) persisted via DataStore
5. **Verse Range Pinning**: Bookmarks can span multiple verses with atomic insertion

## Android Manifest & Configuration

- **Activity**: Single `MainActivity` (ComponentActivity, Compose-based)
- **Application**: Custom `App` subclass for singleton initialization
- **Features**: Edge-to-edge display, soft input mode `adjustResize`
- **Backup**: Disabled (`allowBackup=false`) due to pre-populated asset DB
- **Security**: Custom network security config and data extraction rules

## Proguard/R8 Rules

Key rules in `app/proguard-rules.pro`:

- Keep Room entities and DAOs (field names must match DB columns)
- Keep Kotlin coroutines volatile fields
- Keep DataStore protobuf classes
- Strip Compose tooling in release (safe for previews)

## Git & Version Control

- **Single commit** repo (initial setup)
- **Git info**: Gitignore configured, local.properties for SDK paths
- **Package name**: `com.opentorah.thaibible`
- **Version**: 1.0.0

## Copilot Instructions

The `.github/copilot-instructions.md` file contains the same architectural overview as above. Refer to it for consistent guidance with other AI tools.

## Schema & Database Versioning

Room exports all database schemas to `app/schemas/` for migration tracking and version control. Always commit schema changes:
- Bible DB version 1 (static, fallback-to-destructive)
- User DB version 2 (v1→v2 migration adds color column)

## Future Development Notes

1. **Testing**: Add unit tests in `app/src/test/` and instrumented tests in `app/src/androidTest/`
2. **Localization**: All UI labels are hardcoded Thai; consider extracting to `strings.xml` for future language support
3. **DI Migration**: If complexity grows, consider Hilt for cleaner dependency management
4. **Search Optimization**: If search becomes slow with future data, evaluate FTS (Full-Text Search) or ElasticSearch
5. **Tablet UX**: TabletReaderState is stateful; consider converting to `rememberSaveable` for process-death recovery

