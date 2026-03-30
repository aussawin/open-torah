# Copilot Instructions — OpenTorah (THSV)

## Project Overview

Thai Bible Reader Android app (THSV 2011). The data source is `THSV.db` — a pre-populated SQLite database (18 MB, 66 books, 31,102 verses) bundled as an Android asset. The app provides chapter-by-chapter reading, full-text search, and verse pinning/bookmarking.

## Tech Stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| Database | Room (two separate databases) |
| Navigation | Compose Navigation, single-activity |
| DI | Manual `AppContainer` via `App.kt` (no Hilt/Dagger) |
| Build | Gradle KTS with KSP for Room |
| Min SDK / Target SDK | 26 / 35 |
| Package | `com.opentorah.thaibible` |

## Architecture

### Two-Database Design

- **`BibleDatabase`** (`THSV.db`) — Read-only, loaded via `Room.createFromAsset("databases/THSV.db")`. Contains the Bible content tables (`OPT_TORAH`, `OPT_BOOK`, `OPT_CHAPTER`, `OPT_VERSE`). Uses `fallbackToDestructiveMigration()`.
- **`UserDatabase`** (`user.db`) — Read-write, created by Room. Stores user pins/bookmarks in a `pins` table. Separated from Bible DB so asset updates don't destroy user data.

### THSV.db Schema

- **OPT_TORAH** — Single-row metadata: version name (`THSV 2011`), book count (66).
- **OPT_BOOK** — 66 books. `BOOK_TYPE`: `O` (Old Testament, 39 books) or `N` (New Testament, 27 books). `BOOK_NM` is the Thai name. PK: `BOOK_NO`.
- **OPT_CHAPTER** — 1,189 chapters. PK: `(BOOK_NO, CHAPTER_NO)`. `VERSE_CNT` = verse count.
- **OPT_VERSE** — 31,102 verses. PK: `(BOOK_NO, CHAPTER_NO, VERSE_NO)`. `CONTENTS` = Thai text with zero-width spaces (U+200B) as word boundaries.
- **android_metadata** — Android system table (`th_TH`). Do not modify.

### Layer Structure

```
data/bible/entity/     — Room entities mapping to OPT_* tables (Book, Chapter, Verse, Torah)
data/bible/dao/        — DAOs (BookDao, ChapterDao, VerseDao) returning Flow<List<T>>
data/bible/            — BibleDatabase.kt
data/user/entity/      — Pin.kt entity
data/user/dao/         — PinDao.kt
data/user/             — UserDatabase.kt
data/repository/       — BibleRepository, PinRepository (single source of truth)
ui/screen/{feature}/   — Each screen has its own ViewModel + Screen composable
ui/components/         — Shared composables (VerseItem, BookListItem, SearchResultItem)
ui/navigation/         — Screen.kt (sealed route defs), NavGraph.kt
ui/theme/              — Material 3 theme (Color, Type, Theme)
ui/                    — MainScaffold.kt (bottom nav bar)
di/                    — ViewModelFactory.kt (generic factory helper)
```

### Navigation

Five routes: `home`, `chapter/{bookNo}`, `reader/{bookNo}/{chapterNo}?highlightVerse={v}`, `search`, `pins`. Three bottom nav tabs: อ่าน (Read), ค้นหา (Search), บุ๊คมาร์ค (Pins).

### DI Pattern

`App.kt` (Application subclass) creates both Room databases and repositories. ViewModels get repositories via a generic `viewModelFactory` helper — no DI framework.

## Key Conventions

- **Book numbering** is 1-based, Protestant canon order (Genesis=1 through Revelation=66).
- **Thai text** uses Unicode zero-width spaces (U+200B) between syllables for word-break hints. Preserve these in all content operations.
- **`OPT_` table prefix** is the convention for Bible DB tables. Keep it for consistency.
- **All UI labels are in Thai.** When displaying results to a developer/user outside the app, include both Thai and English names for clarity.
- **DAOs return `Flow<List<T>>`** for observable queries and `suspend fun` for one-shot reads.
- **Search** uses `LIKE '%' || :query || '%'` on `OPT_VERSE.CONTENTS` — no FTS. Strip U+200B from query before searching.

## SQL Quick Reference

```sql
-- Look up a verse (Genesis 1:1)
SELECT CONTENTS FROM OPT_VERSE WHERE BOOK_NO = 1 AND CHAPTER_NO = 1 AND VERSE_NO = 1;

-- All Old Testament books
SELECT * FROM OPT_BOOK WHERE BOOK_TYPE = 'O' ORDER BY BOOK_NO;

-- Verse count for a chapter
SELECT VERSE_CNT FROM OPT_CHAPTER WHERE BOOK_NO = 1 AND CHAPTER_NO = 1;

-- Full-text search (strip U+200B from :query first)
SELECT * FROM OPT_VERSE WHERE CONTENTS LIKE '%' || :query || '%' ORDER BY BOOK_NO, CHAPTER_NO, VERSE_NO;
```
