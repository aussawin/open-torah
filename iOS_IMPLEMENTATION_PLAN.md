# iOS Port Implementation Plan: Thai Bible Reader

**Target:** Native SwiftUI iOS app (iPhone + iPad), iOS 17+
**Source:** Android Kotlin/Compose app at `/Users/auuuz/Documents/project OpenTorah/`
**Strategy:** Reuse existing `THSV.db` SQLite file as-is; replicate every feature 1:1.

---

## Context

The existing Android Thai Bible Reader is a single-developer Kotlin/Compose app that reads the Thai Standard Version Bible (THSV 2011, 66 books, 31,102 verses) from a bundled 18MB SQLite asset. It supports full-text search, multi-color verse pinning, three themes (Normal / Sepia / Dark), adjustable font size, and adaptive layouts for phone vs tablet.

This plan ports it to a **native SwiftUI iOS application** with feature parity. Confirmed architecture decisions:

- **Stack:** Native SwiftUI + Swift (no Kotlin Multiplatform)
- **Devices:** iPhone (primary) + iPad with adaptive layouts matching the Android tablet variants
- **Min iOS:** 17.0 — uses `@Observable` macro, `NavigationStack`, `NavigationSplitView`, scroll position APIs, `ContentUnavailableView`
- **Database packaging:** Bundle existing `THSV.db` as-is (no remote update mechanism)
- **Distribution:** App Store

Intended outcome: a polished iOS release that mirrors the Android UX, renders Thai text correctly (including U+200B zero-width word breaks), and feels idiomatic to iOS users.

---

## 1. Xcode Project Setup

### Project metadata
| Setting | Value |
|---|---|
| Project name | `ThaiBibleReader` |
| Display name | `พระคัมภีร์ไทย` |
| Bundle ID | `com.opentorah.thaibible.ios` |
| Devices | Universal (iPhone + iPad) |
| Orientations | Portrait + Landscape (both devices) |
| Min iOS | 17.0 |
| Swift | 5.9 (Xcode 16) |
| Interface | SwiftUI App lifecycle (`@main`) |
| Category | Reference (Books) |

### Dependencies (Swift Package Manager only)
**GRDB.swift 6.x** (`https://github.com/groue/GRDB.swift`) — the only third-party library.

Why GRDB:
- Supports opening a SQLite file **directly from the read-only app bundle** (SQLite.swift can't do this cleanly)
- `ValueObservation` provides reactive queries — direct analogue of Kotlin's `Flow`
- First-class Swift Concurrency (`async`/`await`, `AsyncSequence`)
- `DatabasePool` for concurrent reads on the Bible DB
- Transactions for atomic pin operations

All UI uses pure SwiftUI; preferences use `UserDefaults`. No other dependencies.

### Folder/group structure

```
ThaiBibleReader/
├── ThaiBibleApp.swift                       # @main entry point
├── Resources/
│   ├── Databases/
│   │   └── THSV.db                          # bundled read-only, 18 MB
│   ├── Assets.xcassets/                     # color sets, app icon
│   └── Info.plist                           # UILaunchScreen dict
├── Data/
│   ├── Models/
│   │   ├── Book.swift
│   │   ├── Chapter.swift
│   │   ├── Verse.swift
│   │   ├── Pin.swift
│   │   ├── PinWithContext.swift
│   │   └── SearchResult.swift
│   ├── Database/
│   │   ├── DatabaseManager.swift            # GRDB pool/queue setup
│   │   ├── BibleSchema.swift                # OPT_* table/column constants
│   │   └── UserSchema.swift                 # pins table + migrations
│   ├── Repositories/
│   │   ├── BibleRepository.swift            # protocol + impl
│   │   └── PinRepository.swift              # protocol + impl
│   └── Preferences/
│       └── UserPreferencesStore.swift       # @Observable wrapping UserDefaults
├── Features/
│   ├── Home/
│   │   ├── HomeView.swift
│   │   └── HomeViewModel.swift
│   ├── ChapterSelect/
│   │   ├── ChapterSelectView.swift
│   │   └── ChapterSelectViewModel.swift
│   ├── Reader/
│   │   ├── ReaderView.swift
│   │   ├── ReaderViewModel.swift
│   │   └── VerseRow.swift
│   ├── Search/
│   │   ├── SearchView.swift
│   │   └── SearchViewModel.swift
│   └── Pins/
│       ├── PinsView.swift
│       └── PinsViewModel.swift
├── Components/
│   ├── BookRow.swift
│   ├── ChapterGridCell.swift
│   ├── SearchResultRow.swift
│   ├── PinRow.swift
│   ├── ColorPickerSheet.swift
│   └── ThemeToggleButton.swift
├── Theme/
│   ├── ThemeMode.swift                      # enum normal/sepia/dark
│   ├── ThemePalette.swift                   # ColorPalette per theme
│   ├── ThemeManager.swift                   # @Observable, environment-injected
│   └── Typography.swift                     # font scaling helpers
├── Navigation/
│   ├── AppRoute.swift                       # Hashable destinations
│   ├── RootView.swift                       # size-class switcher
│   └── TabletReaderState.swift              # @Observable, ports Android state class
├── Adaptive/
│   ├── SinglePaneRoot.swift                 # iPhone TabView
│   ├── TwoPaneRoot.swift                    # iPad medium NavigationSplitView
│   ├── ThreePaneRoot.swift                  # iPad expanded NavigationSplitView
│   └── BookChapterPane.swift                # shared left-pane component
└── Utilities/
    ├── SearchSanitizer.swift                # U+200B strip + LIKE escape
    └── HexColor.swift                       # String → Color extension
```

### Bundling THSV.db

1. **Checkpoint the source file before bundling.** Open `/Users/auuuz/Documents/project OpenTorah/THSV.db` in DB Browser for SQLite → Tools → Compact Database (or `PRAGMA wal_checkpoint(TRUNCATE)`) → Close. This collapses any `-wal`/`-shm` sidecars so the bundled file is self-contained.
2. Drag the cleaned `THSV.db` into Xcode under `Resources/Databases/`. Enable "Copy items if needed" and "Add to target: ThaiBibleReader".
3. Verify in **Build Phases → Copy Bundle Resources** that `THSV.db` is listed.
4. **Do NOT copy to Documents on first launch.** GRDB opens it in-place from the bundle:

```swift
let url = Bundle.main.url(forResource: "THSV", withExtension: "db")!
var config = Configuration()
config.readonly = true                        // mandatory for read-only mount
let biblePool = try DatabasePool(path: url.path, configuration: config)
```

> ⚠️ `Configuration.readonly = true` is **mandatory**. Without it, GRDB tries to create `-wal`/`-shm` sidecars and fails because the bundle is read-only.

The user DB lives in `Application Support`, not Documents (excludes it from Files.app):
```swift
let baseURL = try FileManager.default.url(
    for: .applicationSupportDirectory,
    in: .userDomainMask,
    appropriateFor: nil,
    create: true                              // iOS doesn't auto-create this dir
)
let userURL = baseURL.appendingPathComponent("user.db")
```

---

## 2. Data Layer

### 2.1 Models

Mirror Android entities 1:1 using `Codable + FetchableRecord` (GRDB) with explicit `CodingKeys` to map screaming-snake-case columns.

**`Book.swift`:**
```swift
import GRDB
struct Book: Codable, Hashable, Identifiable, FetchableRecord {
    let bookNo: Int
    let bookType: String      // "O" = Old Testament, "N" = New Testament
    let bookName: String
    let chapterCount: Int

    var id: Int { bookNo }
    enum CodingKeys: String, CodingKey {
        case bookNo = "BOOK_NO"
        case bookType = "BOOK_TYPE"
        case bookName = "BOOK_NM"
        case chapterCount = "CHAPTER_CNT"
    }
}
```

Apply the same pattern to:
- **`Chapter`** (BOOK_NO, CHAPTER_NO, VERSE_CNT)
- **`Verse`** (BOOK_NO, CHAPTER_NO, VERSE_NO, CONTENTS)
- **`Pin`** (lowercase columns: `id`, `book_no`, `chapter_no`, `verse_start`, `verse_end`, `note`, `created_at`, `color`) — also conforms to `MutablePersistableRecord`
- **`SearchResult`** (mirrors Android `SearchResultTuple`: bookNo, chapterNo, verseNo, contents, bookName)
- **`PinWithContext`** (composes Pin + bookName + [Verse])

### 2.2 DatabaseManager

```swift
import GRDB

final class DatabaseManager {
    static let shared = try! DatabaseManager()

    let biblePool: DatabasePool                  // read-only, bundle
    let userQueue: DatabaseQueue                 // read-write, Application Support

    private init() throws {
        // 1. Bible DB — read-only from app bundle
        let bibleURL = Bundle.main.url(forResource: "THSV", withExtension: "db")!
        var bibleConfig = Configuration()
        bibleConfig.readonly = true
        biblePool = try DatabasePool(path: bibleURL.path, configuration: bibleConfig)

        // 2. User DB — read-write in Application Support
        let appSupport = try FileManager.default.url(
            for: .applicationSupportDirectory, in: .userDomainMask,
            appropriateFor: nil, create: true)
        let userURL = appSupport.appendingPathComponent("user.db")
        userQueue = try DatabaseQueue(path: userURL.path)
        try Self.userMigrator.migrate(userQueue)
    }

    static let userMigrator: DatabaseMigrator = {
        var m = DatabaseMigrator()
        m.registerMigration("v1") { db in
            try db.execute(sql: """
                CREATE TABLE pins (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    book_no INTEGER NOT NULL,
                    chapter_no INTEGER NOT NULL,
                    verse_start INTEGER NOT NULL,
                    verse_end INTEGER NOT NULL,
                    note TEXT NOT NULL DEFAULT '',
                    created_at INTEGER NOT NULL,
                    color TEXT NOT NULL DEFAULT '#2196F3'
                );
                CREATE UNIQUE INDEX idx_pins_unique
                    ON pins(book_no, chapter_no, verse_start, verse_end);
                """)
        }
        return m
    }()
}
```

> Note: iOS has zero installed base, so we don't need to replay Android's v1→v2 migration. Ship the merged schema as v1.

### 2.3 BibleRepository

**Protocol:**
```swift
protocol BibleRepository {
    func oldTestamentBooks() -> AsyncStream<[Book]>
    func newTestamentBooks() -> AsyncStream<[Book]>
    func chapters(bookNo: Int) -> AsyncStream<[Chapter]>
    func verses(bookNo: Int, chapterNo: Int) -> AsyncStream<[Verse]>
    func chapterCount(bookNo: Int) async throws -> Int
    func book(bookNo: Int) async throws -> Book?
    func verseRange(bookNo: Int, chapterNo: Int, start: Int, end: Int) async throws -> [Verse]
    func search(_ query: String) async throws -> [SearchResult]
}
```

**Reactive query pattern** (port of Kotlin `Flow`):
```swift
final class BibleRepositoryImpl: BibleRepository {
    private let pool: DatabasePool

    func oldTestamentBooks() -> AsyncStream<[Book]> {
        let observation = ValueObservation.tracking { db in
            try Book.fetchAll(db, sql:
                "SELECT * FROM OPT_BOOK WHERE BOOK_TYPE = 'O' ORDER BY BOOK_NO")
        }
        return AsyncStream { continuation in
            let task = Task {
                do {
                    for try await value in observation.values(in: pool) {
                        continuation.yield(value)
                    }
                    continuation.finish()
                } catch {
                    continuation.finish()
                }
            }
            continuation.onTermination = { _ in task.cancel() }
        }
    }

    func search(_ query: String) async throws -> [SearchResult] {
        try await pool.read { db in
            try SearchResult.fetchAll(db, sql: """
                SELECT v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO, v.CONTENTS,
                       b.BOOK_NM AS bookName
                FROM OPT_VERSE v
                JOIN OPT_BOOK b ON v.BOOK_NO = b.BOOK_NO
                WHERE v.CONTENTS LIKE '%' || ? || '%' ESCAPE '\\'
                ORDER BY v.BOOK_NO, v.CHAPTER_NO, v.VERSE_NO
                LIMIT 200
                """, arguments: [query])
        }
    }
    // ... other methods
}
```

### 2.4 PinRepository

**Protocol:**
```swift
protocol PinRepository {
    func allPins() -> AsyncStream<[Pin]>
    func togglePin(bookNo: Int, chapterNo: Int, verseNo: Int) async throws
    func pinRange(bookNo: Int, chapterNo: Int, start: Int, end: Int) async throws
    func deletePin(_ pin: Pin) async throws
    func updatePinColor(pinId: Int64, color: String) async throws
    func pinWithColor(bookNo: Int, chapterNo: Int, verseNo: Int, color: String) async throws
    func findPinCovering(bookNo: Int, chapterNo: Int, verseNo: Int) async throws -> Pin?
    func isVersePinned(bookNo: Int, chapterNo: Int, verseNo: Int) -> AsyncStream<Bool>
    func pinsWithContext(_ pins: [Pin]) async throws -> [PinWithContext]
}
```

**Atomic toggle** (direct port of Android `@Transaction togglePinAtomic`):
```swift
func togglePin(bookNo: Int, chapterNo: Int, verseNo: Int) async throws {
    try await userQueue.write { db in
        if let existing = try Pin
            .filter(Column("book_no") == bookNo &&
                    Column("chapter_no") == chapterNo &&
                    Column("verse_start") == verseNo &&
                    Column("verse_end") == verseNo)
            .fetchOne(db) {
            try existing.delete(db)
        } else {
            var newPin = Pin(
                id: nil, bookNo: bookNo, chapterNo: chapterNo,
                verseStart: verseNo, verseEnd: verseNo,
                note: "", createdAt: Int64(Date().timeIntervalSince1970 * 1000),
                color: "#2196F3"
            )
            try newPin.insert(db)
        }
    }
}
```

The `pinWithColor` method follows the same pattern but updates color if pin exists, inserts if not.

**Hydration** (port of Android `getPinsWithContext`):
```swift
func pinsWithContext(_ pins: [Pin]) async throws -> [PinWithContext] {
    var results: [PinWithContext] = []
    for pin in pins {
        let book = try await bibleRepo.book(bookNo: pin.bookNo)
        let verses = try await bibleRepo.verseRange(
            bookNo: pin.bookNo, chapterNo: pin.chapterNo,
            start: pin.verseStart, end: pin.verseEnd)
        results.append(PinWithContext(
            pin: pin, bookName: book?.bookName ?? "", verses: verses))
    }
    return results
}
```

### 2.5 SearchSanitizer

Direct port of `SearchViewModel.kt` preprocessing (order matters — escape `\` first to prevent double-escaping):

```swift
enum SearchSanitizer {
    static func sanitize(_ raw: String) -> String {
        raw.replacingOccurrences(of: "\u{200B}", with: "")    // strip zero-width spaces
           .replacingOccurrences(of: "\\", with: "\\\\")      // escape backslash FIRST
           .replacingOccurrences(of: "%",  with: "\\%")       // escape SQL wildcard
           .replacingOccurrences(of: "_",  with: "\\_")       // escape SQL wildcard
    }
}
```

---

## 3. State Management

### 3.1 View models via @Observable

Each Android `ViewModel` becomes `@Observable @MainActor final class`. Properties replace `StateFlow<T>`; SwiftUI auto-tracks reads (equivalent of `collectAsStateWithLifecycle`).

```swift
import Observation

@Observable @MainActor
final class ReaderViewModel {
    let bookNo: Int
    let chapterNo: Int
    let highlightVerse: Int?

    private(set) var book: Book?
    private(set) var verses: [Verse] = []
    private(set) var chapterCount: Int = .max          // sentinel matches Android
    private(set) var pinnedVerseColors: [Int: String] = [:]

    private let bibleRepo: BibleRepository
    private let pinRepo: PinRepository
    private let prefs: UserPreferencesStore
    private var tasks: [Task<Void, Never>] = []

    init(bookNo: Int, chapterNo: Int, highlightVerse: Int?,
         bibleRepo: BibleRepository, pinRepo: PinRepository,
         prefs: UserPreferencesStore) {
        self.bookNo = bookNo
        self.chapterNo = chapterNo
        self.highlightVerse = highlightVerse
        self.bibleRepo = bibleRepo
        self.pinRepo = pinRepo
        self.prefs = prefs
        start()
    }

    func start() {
        tasks.append(Task { [weak self] in
            guard let self else { return }
            for await v in bibleRepo.verses(bookNo: bookNo, chapterNo: chapterNo) {
                self.verses = v
            }
        })
        tasks.append(Task { [weak self] in
            self?.book = try? await self?.bibleRepo.book(bookNo: self?.bookNo ?? 0)
            self?.chapterCount = (try? await self?.bibleRepo.chapterCount(bookNo: self?.bookNo ?? 0)) ?? .max
        })
        // ... similar tasks for pinnedVerseColors
    }

    func togglePin(_ verseNo: Int) async {
        try? await pinRepo.togglePin(bookNo: bookNo, chapterNo: chapterNo, verseNo: verseNo)
    }

    func stop() { tasks.forEach { $0.cancel() }; tasks.removeAll() }
    deinit { tasks.forEach { $0.cancel() } }
}
```

Lifecycle binding in views: `.onAppear { vm.start() } .onDisappear { vm.stop() }` mimics Android's `SharingStarted.WhileSubscribed(5000)`.

### 3.2 UserPreferencesStore

```swift
@Observable @MainActor
final class UserPreferencesStore {
    static let MIN_FONT: CGFloat = 14
    static let MAX_FONT: CGFloat = 32
    static let STEP: CGFloat = 2
    static let DEFAULT_FONT: CGFloat = 18

    var fontSize: CGFloat {
        didSet { UserDefaults.standard.set(Double(fontSize), forKey: "font_size_sp") }
    }
    var themeMode: ThemeMode {
        didSet { UserDefaults.standard.set(themeMode.rawValue, forKey: "theme_mode") }
    }

    init() {
        let raw = UserDefaults.standard.object(forKey: "font_size_sp") as? Double
        self.fontSize = CGFloat(raw ?? Double(Self.DEFAULT_FONT))
        let mode = UserDefaults.standard.string(forKey: "theme_mode") ?? ""
        self.themeMode = ThemeMode(rawValue: mode) ?? .normal
    }

    func increaseFontSize() { fontSize = min(Self.MAX_FONT, fontSize + Self.STEP) }
    func decreaseFontSize() { fontSize = max(Self.MIN_FONT, fontSize - Self.STEP) }
    func cycleThemeMode() {
        themeMode = switch themeMode {
            case .normal: .sepia
            case .sepia:  .dark
            case .dark:   .normal
        }
    }
}
```

Inject at root: `.environment(prefs)`. Consume in views: `@Environment(UserPreferencesStore.self) private var prefs`.

### 3.3 TabletReaderState

Direct port of Android `TabletReaderState.kt`:
```swift
@Observable @MainActor
final class TabletReaderState {
    var bookNo: Int = 1
    var chapterNo: Int = 1
    var highlightVerse: Int? = nil
    var sidePanelVisible: Bool = true
    var bookmarkPanelVisible: Bool = false
    var searchSheetVisible: Bool = false

    func selectBook(_ newBookNo: Int) {
        bookNo = newBookNo; chapterNo = 1; highlightVerse = nil
    }
    func selectChapter(_ newChapterNo: Int, highlight: Int? = nil) {
        chapterNo = newChapterNo; highlightVerse = highlight
    }
    func navigateToPin(bookNo: Int, chapterNo: Int, verseStart: Int) {
        self.bookNo = bookNo; self.chapterNo = chapterNo
        self.highlightVerse = verseStart
        bookmarkPanelVisible = false
    }
    func navigateToSearchResult(bookNo: Int, chapterNo: Int, verseNo: Int) {
        self.bookNo = bookNo; self.chapterNo = chapterNo
        self.highlightVerse = verseNo
        searchSheetVisible = false
    }
    func toggleSidePanel() {
        sidePanelVisible.toggle()
        if sidePanelVisible { bookmarkPanelVisible = false }     // mutual exclusivity
    }
    func toggleBookmarkPanel() {
        bookmarkPanelVisible.toggle()
        if bookmarkPanelVisible { sidePanelVisible = false }
    }
    func toggleSearchSheet() { searchSheetVisible.toggle() }
    func dismissSearchSheet() { searchSheetVisible = false }
}
```

---

## 4. Screens

### 4.1 HomeView

```swift
struct HomeView: View {
    @State private var vm = HomeViewModel()
    @State private var selectedTab = 0           // 0 = OT, 1 = NT

    var body: some View {
        VStack(spacing: 0) {
            Picker("", selection: $selectedTab) {
                Text("พระคัมภีร์ทานัก").tag(0)
                Text("พันธสัญญารื้อฟื้นใหม่").tag(1)
            }
            .pickerStyle(.segmented)
            .padding(.horizontal)
            .padding(.top, 8)

            List(selectedTab == 0 ? vm.otBooks : vm.ntBooks) { book in
                NavigationLink(value: AppRoute.chapterSelect(bookNo: book.bookNo)) {
                    BookRow(book: book)
                }
            }
            .listStyle(.plain)
        }
        .navigationTitle("พระคัมภีร์")
        .toolbar { ToolbarItem(placement: .topBarTrailing) { ThemeToggleButton() } }
        .onAppear { vm.start() }
        .onDisappear { vm.stop() }
    }
}
```

`BookRow` displays: `Text("\(book.bookNo)")` + `Text(book.bookName)` + `Spacer()` + `Text("\(book.chapterCount) บท")` + chevron icon, with `Divider()` at bottom.

### 4.2 ChapterSelectView

```swift
struct ChapterSelectView: View {
    let bookNo: Int
    @State private var vm: ChapterSelectViewModel

    init(bookNo: Int) {
        self.bookNo = bookNo
        self._vm = State(initialValue: ChapterSelectViewModel(bookNo: bookNo))
    }

    var body: some View {
        ScrollView {
            LazyVGrid(
                columns: Array(repeating: GridItem(.flexible(), spacing: 8), count: 4),
                spacing: 8
            ) {
                ForEach(vm.chapters) { chapter in
                    NavigationLink(value: AppRoute.reader(
                        bookNo: chapter.bookNo,
                        chapterNo: chapter.chapterNo,
                        highlightVerse: nil)
                    ) {
                        ChapterGridCell(number: chapter.chapterNo)
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(8)
        }
        .navigationTitle(vm.book?.bookName ?? "")
        .toolbar { ToolbarItem(placement: .topBarTrailing) { ThemeToggleButton() } }
    }
}
```

`ChapterGridCell`: `RoundedRectangle(cornerRadius: 12).fill(theme.colors.primaryContainer).aspectRatio(1, contentMode: .fit).overlay(Text("\(number)").font(.title2.weight(.semibold)))`.

### 4.3 ReaderView

```swift
struct ReaderView: View {
    @State private var vm: ReaderViewModel
    @Environment(UserPreferencesStore.self) private var prefs
    @Environment(ThemeManager.self) private var theme
    @State private var colorPickerVerse: Int? = nil

    var body: some View {
        ScrollViewReader { proxy in
            List(vm.verses) { verse in
                VerseRow(
                    verse: verse,
                    isPinned: vm.pinnedVerseColors[verse.verseNo] != nil,
                    pinColor: vm.pinnedVerseColors[verse.verseNo],
                    isHighlighted: verse.verseNo == vm.highlightVerse,
                    fontSize: prefs.fontSize,
                    onPinTap: { Task { await vm.togglePin(verse.verseNo) } },
                    onPinLongPress: { colorPickerVerse = verse.verseNo }
                )
                .id(verse.verseNo)
                .listRowSeparator(.hidden)
                .listRowInsets(EdgeInsets())
            }
            .listStyle(.plain)
            .onChange(of: vm.verses) { _, newValue in
                if let h = vm.highlightVerse,
                   newValue.contains(where: { $0.verseNo == h }) {
                    withAnimation(.easeInOut(duration: 0.4)) {
                        proxy.scrollTo(h, anchor: .center)
                    }
                }
            }
        }
        .navigationTitle("\(vm.book?.bookName ?? "") \(vm.chapterNo)")
        .toolbar {
            ToolbarItemGroup(placement: .topBarTrailing) {
                ThemeToggleButton()
                Button(action: { prefs.decreaseFontSize() }) {
                    Image(systemName: "textformat.size.smaller")
                }
                Button(action: { prefs.increaseFontSize() }) {
                    Image(systemName: "textformat.size.larger")
                }
            }
            ToolbarItemGroup(placement: .bottomBar) {
                Button(action: { /* prev chapter nav */ }) {
                    Label("บทที่ \(vm.chapterNo - 1)", systemImage: "chevron.left")
                }
                .disabled(vm.chapterNo <= 1)

                Spacer()

                Button(action: { /* next chapter nav */ }) {
                    Label("บทที่ \(vm.chapterNo + 1)", systemImage: "chevron.right")
                        .labelStyle(.titleAndIcon)
                }
                .disabled(vm.chapterCount != .max && vm.chapterNo >= vm.chapterCount)
            }
        }
        .sheet(item: $colorPickerVerse) { verseNo in
            ColorPickerSheet(
                currentColor: vm.pinnedVerseColors[verseNo] ?? "#2196F3",
                onSelect: { color in
                    Task { await vm.pinWithColor(verseNo: verseNo, color: color) }
                    colorPickerVerse = nil
                }
            )
            .presentationDetents([.height(280)])
        }
    }
}
```

**VerseRow** structure:
```swift
struct VerseRow: View {
    let verse: Verse
    let isPinned: Bool
    let pinColor: String?
    let isHighlighted: Bool
    let fontSize: CGFloat
    let onPinTap: () -> Void
    let onPinLongPress: () -> Void
    @Environment(ThemeManager.self) private var theme

    private var backgroundColor: Color {
        if isHighlighted { return theme.colors.tertiaryContainer }
        if let hex = pinColor { return Color(hex: hex).opacity(0.15) }
        return .clear
    }

    var body: some View {
        HStack(alignment: .top) {
            Text(buildAttributed())
                .lineSpacing(fontSize * 0.67)         // Thai: 1.67× line height
                .textSelection(.enabled)
                .frame(maxWidth: .infinity, alignment: .leading)

            Button(action: onPinTap) {
                Image(systemName: isPinned ? "bookmark.fill" : "bookmark")
                    .foregroundStyle(pinColor.map { Color(hex: $0) } ?? theme.colors.onSurfaceVariant)
            }
            .onLongPressGesture(minimumDuration: 0.5, perform: onPinLongPress)
        }
        .padding(12)
        .background(backgroundColor)
        .animation(.easeInOut(duration: 0.5), value: backgroundColor)
    }

    private func buildAttributed() -> AttributedString {
        var num = AttributedString("\(verse.verseNo) ")
        num.font = .system(size: fontSize * 0.6, weight: .bold)
        num.foregroundColor = theme.colors.primary
        num.baselineOffset = fontSize * 0.3                    // superscript
        var body = AttributedString(verse.contents)
        body.font = .system(size: fontSize)
        return num + body
    }
}
```

### 4.4 SearchView

```swift
struct SearchView: View {
    @State private var vm = SearchViewModel()

    var body: some View {
        Group {
            if vm.isSearching {
                ProgressView()
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else if vm.query.count >= 2 && vm.results.isEmpty {
                ContentUnavailableView("ไม่พบผลลัพธ์", systemImage: "magnifyingglass")
            } else {
                List(vm.results) { result in
                    NavigationLink(value: AppRoute.reader(
                        bookNo: result.bookNo,
                        chapterNo: result.chapterNo,
                        highlightVerse: result.verseNo
                    )) {
                        SearchResultRow(result: result, query: vm.cleanQuery)
                    }
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("ค้นหา")
        .searchable(text: $vm.query, prompt: Text("ค้นหาข้อพระคัมภีร์…"))
        .toolbar { ToolbarItem(placement: .topBarTrailing) { ThemeToggleButton() } }
    }
}
```

**Debounce via cancellable Task** (port of `debounce(300).filter(len≥2).mapLatest`):
```swift
@Observable @MainActor
final class SearchViewModel {
    var query: String = "" {
        didSet { scheduleSearch() }
    }
    private(set) var results: [SearchResult] = []
    private(set) var isSearching: Bool = false
    private(set) var cleanQuery: String = ""

    private var searchTask: Task<Void, Never>?
    private let repo: BibleRepository

    init(repo: BibleRepository = BibleRepositoryImpl.shared) {
        self.repo = repo
    }

    private func scheduleSearch() {
        searchTask?.cancel()
        let q = query
        searchTask = Task { [weak self] in
            try? await Task.sleep(for: .milliseconds(300))
            if Task.isCancelled { return }
            guard q.count >= 2 else {
                self?.results = []
                self?.isSearching = false
                self?.cleanQuery = ""
                return
            }
            self?.isSearching = true
            let clean = SearchSanitizer.sanitize(q)
            self?.cleanQuery = clean
            let r = (try? await self?.repo.search(clean)) ?? []
            if Task.isCancelled { return }
            self?.results = r
            self?.isSearching = false
        }
    }
}
```

**SearchResultRow** highlights matches via `AttributedString` ranges:
```swift
struct SearchResultRow: View {
    let result: SearchResult
    let query: String
    @Environment(ThemeManager.self) private var theme

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("\(result.bookName) \(result.chapterNo):\(result.verseNo)")
                .font(.labelMedium)
                .foregroundStyle(theme.colors.primary)
            Text(highlighted())
                .font(.bodyMedium)
                .lineLimit(3)
        }
    }

    private func highlighted() -> AttributedString {
        var attr = AttributedString(result.contents)
        guard !query.isEmpty else { return attr }
        var searchRange = attr.startIndex..<attr.endIndex
        while let range = attr.range(of: query, options: .caseInsensitive, range: searchRange) {
            attr[range].backgroundColor = theme.colors.tertiaryContainer
            searchRange = range.upperBound..<attr.endIndex
        }
        return attr
    }
}
```

### 4.5 PinsView

```swift
struct PinsView: View {
    @State private var vm = PinsViewModel()
    @State private var colorPickerPin: PinWithContext? = nil

    var body: some View {
        Group {
            if vm.pins.isEmpty {
                ContentUnavailableView("ยังไม่มีบุ๊คมาร์ค", systemImage: "bookmark")
            } else {
                List {
                    ForEach(vm.pins, id: \.pin.id) { item in
                        PinRow(item: item, onColorTap: { colorPickerPin = item })
                            .swipeActions(edge: .trailing, allowsFullSwipe: true) {
                                Button(role: .destructive) {
                                    Task { await vm.deletePin(item.pin) }
                                } label: {
                                    Label("ลบ", systemImage: "trash")
                                }
                            }
                    }
                }
                .listStyle(.plain)
            }
        }
        .navigationTitle("บุ๊คมาร์ค")
        .toolbar { ToolbarItem(placement: .topBarTrailing) { ThemeToggleButton() } }
        .sheet(item: $colorPickerPin) { item in
            ColorPickerSheet(
                currentColor: item.pin.color,
                onSelect: { color in
                    Task { await vm.updateColor(pinId: item.pin.id, color: color) }
                    colorPickerPin = nil
                }
            )
            .presentationDetents([.height(280)])
        }
    }
}
```

### 4.6 AppRoute and navigation

```swift
enum AppRoute: Hashable {
    case home
    case chapterSelect(bookNo: Int)
    case reader(bookNo: Int, chapterNo: Int, highlightVerse: Int?)
    case search
    case pins
}
```

Each tab owns its own `NavigationStack(path:)`. Switch tabs preserves the per-tab back stack — direct replacement of Android's `popUpTo(startDest) { saveState=true; restoreState=true }`.

---

## 5. Theming

### 5.1 ThemeMode enum
```swift
enum ThemeMode: String, CaseIterable {
    case normal = "NORMAL"
    case sepia  = "SEPIA"
    case dark   = "DARK"
}
```

### 5.2 ThemePalette

Port hex values from `app/src/main/java/com/opentorah/thaibible/ui/theme/Color.kt`:

```swift
struct ThemePalette {
    let primary, onPrimary, primaryContainer: Color
    let secondary, onSecondary: Color
    let tertiary, tertiaryContainer: Color
    let background, onBackground: Color
    let surface, onSurface, surfaceVariant, onSurfaceVariant: Color
    let outline: Color

    static let light = ThemePalette(
        primary: Color(red: 0x6B/255, green: 0x4C/255, blue: 0x3B/255),
        // ... full mapping from Color.kt
    )
    static let dark = ThemePalette(
        primary: Color(red: 0xFF/255, green: 0xBB/255, blue: 0x7C/255),
        // ...
    )
    static let sepia = ThemePalette(
        surface: Color(red: 0xF5/255, green: 0xE6/255, blue: 0xCA/255),
        onSurface: Color(red: 0x3E/255, green: 0x2C/255, blue: 0x1C/255),
        primary: Color(red: 0x7B/255, green: 0x50/255, blue: 0x35/255),
        primaryContainer: Color(red: 0xE8/255, green: 0xC9/255, blue: 0xA8/255),
        tertiaryContainer: Color(red: 0xD4/255, green: 0xC4/255, blue: 0xA0/255),
        // ... full mapping
    )
}
```

> Sepia cannot use Asset Catalog appearance variants (which only support light/dark), so all sepia colors must be hard-coded.

### 5.3 ThemeManager

```swift
@Observable @MainActor
final class ThemeManager {
    private let prefs: UserPreferencesStore
    private let systemColorScheme: ColorScheme

    var mode: ThemeMode { prefs.themeMode }

    var colors: ThemePalette {
        switch mode {
        case .normal: systemColorScheme == .dark ? .dark : .light
        case .sepia:  .sepia
        case .dark:   .dark
        }
    }

    init(prefs: UserPreferencesStore, systemColorScheme: ColorScheme) {
        self.prefs = prefs
        self.systemColorScheme = systemColorScheme
    }
}
```

At the root: `.environment(themeManager)`. Background applied at root with `.background(themeManager.colors.background)`.

### 5.4 Typography

Match Android's fixed-sp behavior (ignore Dynamic Type) using raw point values:
```swift
extension Font {
    static func body(size: CGFloat) -> Font {
        .system(size: size)
    }
    static func verseNumber(baseSize: CGFloat) -> Font {
        .system(size: baseSize * 0.6, weight: .bold)
    }
}
```

Line spacing for Thai (1.67× total line height): `.lineSpacing(fontSize * 0.67)`.

---

## 6. Adaptive Layouts

### 6.1 RootView dispatcher

```swift
struct RootView: View {
    @Environment(\.horizontalSizeClass) private var hSize

    var body: some View {
        GeometryReader { proxy in
            Group {
                if hSize == .compact {
                    SinglePaneRoot()
                } else if proxy.size.width >= 1024 {
                    ThreePaneRoot()
                } else {
                    TwoPaneRoot()
                }
            }
        }
    }
}
```

Mapping to Android's `WindowWidthSizeClass`:
| Android | iOS detection | Layout |
|---|---|---|
| Compact | `horizontalSizeClass == .compact` | SinglePane |
| Medium | `.regular` + width < 1024 | TwoPane |
| Expanded | `.regular` + width ≥ 1024 | ThreePane |

### 6.2 SinglePaneRoot (iPhone)

```swift
struct SinglePaneRoot: View {
    @State private var selectedTab: Tab = .read
    @State private var readPath = NavigationPath()
    @State private var searchPath = NavigationPath()
    @State private var pinsPath = NavigationPath()

    enum Tab { case read, search, pins }

    var body: some View {
        TabView(selection: $selectedTab) {
            NavigationStack(path: $readPath) {
                HomeView()
                    .navigationDestination(for: AppRoute.self) { route in
                        switch route {
                        case .chapterSelect(let n): ChapterSelectView(bookNo: n)
                        case .reader(let b, let c, let h):
                            ReaderView(bookNo: b, chapterNo: c, highlightVerse: h)
                        default: EmptyView()
                        }
                    }
            }
            .tabItem { Label("อ่าน", systemImage: "book") }
            .tag(Tab.read)

            NavigationStack(path: $searchPath) {
                SearchView()
                    .navigationDestination(for: AppRoute.self) { route in
                        if case .reader(let b, let c, let h) = route {
                            ReaderView(bookNo: b, chapterNo: c, highlightVerse: h)
                        }
                    }
            }
            .tabItem { Label("ค้นหา", systemImage: "magnifyingglass") }
            .tag(Tab.search)

            NavigationStack(path: $pinsPath) {
                PinsView()
                    .navigationDestination(for: AppRoute.self) { route in
                        if case .reader(let b, let c, let h) = route {
                            ReaderView(bookNo: b, chapterNo: c, highlightVerse: h)
                        }
                    }
            }
            .tabItem { Label("บุ๊คมาร์ค", systemImage: "bookmark") }
            .tag(Tab.pins)
        }
    }
}
```

### 6.3 TwoPaneRoot (iPad medium)

```swift
struct TwoPaneRoot: View {
    @State private var tabletState = TabletReaderState()
    @State private var colVis: NavigationSplitViewVisibility = .all

    var body: some View {
        NavigationSplitView(columnVisibility: $colVis) {
            BookChapterPane(state: tabletState)
                .navigationSplitViewColumnWidth(min: 280, ideal: 320)
        } detail: {
            ZStack(alignment: .trailing) {
                ReaderView(tabletState: tabletState)

                if tabletState.bookmarkPanelVisible {
                    PinsListContent(state: tabletState)
                        .frame(width: 320)
                        .transition(.move(edge: .trailing))
                }
            }
            .animation(.easeInOut(duration: 0.3),
                       value: tabletState.bookmarkPanelVisible)
        }
        .sheet(isPresented: $tabletState.searchSheetVisible) {
            SearchContent(state: tabletState)
                .presentationDetents([.large, .fraction(0.75)])
        }
    }
}
```

### 6.4 ThreePaneRoot (iPad expanded)

```swift
struct ThreePaneRoot: View {
    @State private var tabletState = TabletReaderState()
    @State private var colVis: NavigationSplitViewVisibility = .all

    var body: some View {
        NavigationSplitView(columnVisibility: $colVis) {
            BookListPane(state: tabletState)
        } content: {
            ChapterGridPane(state: tabletState)
        } detail: {
            ZStack(alignment: .trailing) {
                ReaderView(tabletState: tabletState)
                if tabletState.bookmarkPanelVisible {
                    PinsListContent(state: tabletState)
                        .frame(width: 320)
                        .transition(.move(edge: .trailing))
                }
            }
            .animation(.easeInOut(duration: 0.3),
                       value: tabletState.bookmarkPanelVisible)
        }
        .sheet(isPresented: $tabletState.searchSheetVisible) {
            SearchContent(state: tabletState)
                .presentationDetents([.large, .fraction(0.75)])
        }
    }
}
```

---

## 7. Pin Color Picker

```swift
struct ColorPickerSheet: View {
    let currentColor: String
    let onSelect: (String) -> Void
    @Environment(\.dismiss) private var dismiss

    static let colors: [(name: String, hex: String)] = [
        ("แดง",   "#F44336"),
        ("ส้ม",   "#FF9800"),
        ("เหลือง","#FFC107"),
        ("เขียว", "#4CAF50"),
        ("น้ำเงิน","#2196F3"),
        ("ม่วง", "#9C27B0"),
    ]

    var body: some View {
        VStack(spacing: 20) {
            Text("เลือกสีบุ๊คมาร์ค")
                .font(.title3.weight(.semibold))

            LazyVGrid(columns: [GridItem(.adaptive(minimum: 56))], spacing: 16) {
                ForEach(Self.colors, id: \.hex) { item in
                    Button(action: { onSelect(item.hex) }) {
                        ZStack {
                            Circle()
                                .fill(Color(hex: item.hex))
                                .frame(width: 48, height: 48)
                            if item.hex == currentColor {
                                Circle()
                                    .stroke(.primary, lineWidth: 3)
                                    .frame(width: 48, height: 48)
                                Image(systemName: "checkmark")
                                    .foregroundStyle(.white)
                            }
                        }
                    }
                }
            }

            Button("ปิด") { dismiss() }
                .buttonStyle(.borderedProminent)
        }
        .padding()
    }
}
```

---

## 8. Splash Screen

Use modern Info.plist-based launch screen (no storyboard):
```xml
<key>UILaunchScreen</key>
<dict>
    <key>UIColorName</key>
    <string>launchBackground</string>
    <key>UIImageName</key>
    <string>AppIconLarge</string>
</dict>
```

Add a color set `launchBackground` in `Assets.xcassets` with sepia base `#F5E6CA`.

---

## 9. Phasing & Effort

| Phase | Scope | Estimate |
|---|---|---|
| **1: Foundation** | Xcode project, GRDB integration, bundle DB, models, repositories, `Home` + `ChapterSelect` screens, navigation skeleton, `ThemeManager` + 3 palettes, `UserPreferencesStore` | **5–6 days** |
| **2: Reader** | `ReaderView` + verse list, font scaling toolbar, theme cycle, pin toggle, color picker, prev/next chapter buttons, auto-scroll to highlight | **5–7 days** |
| **3: Search & Pins** | Search debounce/sanitize/highlight chain, `PinsView` with swipe-to-delete and color editing | **4–5 days** |
| **4: iPad adaptive** | `TwoPaneRoot` + `ThreePaneRoot` via `NavigationSplitView`, `TabletReaderState` wiring, sliding bookmark overlay, search bottom sheet | **5–7 days** |
| **5: Polish & ship** | Animations, VoiceOver labels in Thai, launch screen, app icon, screenshots, privacy manifest, App Store metadata | **4–6 days** |

**Total: ~23–31 working days (5–7 calendar weeks)** + 1 week buffer for App Store review.

---

## 10. Verification

### Unit tests (XCTest)
1. **`SearchSanitizerTests`** — input `"abc%_\\\u{200B}def"` → `"abc\\%\\_\\\\def"`; assert U+200B is stripped before escaping.
2. **`BibleRepositoryTests`** — open bundled `THSV.db` in test target. Assert counts: 66 books, 1,189 chapters, 31,102 verses. Spot-check Genesis 1:1 contents.
3. **`PinRepositoryTests`** — temp `DatabaseQueue` in `/tmp` per test. Verify atomic toggle (toggle creates, second toggle deletes), `pinWithColor` updates existing pin's color.
4. **`HexColorTests`** — `"#F44336"` → RGB (244, 67, 54).
5. **`ThemeManagerTests`** — cycle normal → sepia → dark → normal; verify palette resolution.

### UI tests (XCUITest)
1. iPhone read flow: Home → tap book → tap chapter 1 → verses appear → tap bookmark icon → switch to Pins tab → assert pin row exists → swipe-delete → assert empty state.
2. Search flow: Search tab → type "พระเจ้า" → wait debounce → tap first result → Reader opens → verse is highlighted and scrolled into view.
3. Theme cycling: tap theme toggle 3× → assert background color changes.
4. iPad: launch on iPad Pro 12.9 simulator → assert 3-column layout visible in landscape; iPad mini portrait → 2-column.

### Manual QA checklist
- [ ] Thai glyphs (tone marks, vowels) render correctly in all 3 themes, especially low-contrast Sepia
- [ ] U+200B zero-width spaces preserved in copy-paste; not visible to user; lines wrap at ZWS boundaries
- [ ] Font scaling clamps at 14pt min and 32pt max
- [ ] Verse highlight animation feels smooth (~500ms) on iPhone SE 2 (low-end target)
- [ ] Pin colors persist across app restart
- [ ] Auto-scroll from Search/Pins centers the target verse
- [ ] iPad: side panel and bookmark panel are mutually exclusive
- [ ] Backgrounding and resuming preserves tab + scroll position
- [ ] Cold launch under 2s on iPhone 12

### App Store readiness
- `PrivacyInfo.xcprivacy` declares `NSPrivacyCollectedDataTypes = []`
- `ITSAppUsesNonExemptEncryption = false` in Info.plist
- Primary language `th`; Thai entry in `Localizable.xcstrings`
- App icon (1024×1024 + all required sizes)
- Screenshots for iPhone 6.7", 6.5", iPad 13" — six per device showing Home, Reader (Sepia), Search, Pins, iPad 3-pane
- Thai App Store description, keywords: `พระคัมภีร์, ไบเบิล, THSV, อ่านพระคัมภีร์, บุ๊คมาร์ค`
- Age rating 4+

---

## 11. Critical Compatibility Notes

### Thai text rendering
- iOS SF Pro renders Thai natively via Noto Sans Thai fallback. Full coverage including tone marks, vowels, U+200B (non-printing word-break hint).
- Verify visually: render Genesis 1:1 (`ในปฐมกาล…`) on iOS 17 simulator and real device with both Thai and English system languages.
- Reuse Android's empirically-tuned 1.67× line height ratio for `.lineSpacing(fontSize * 0.67)`.
- Superscript verse number: `.baselineOffset(fontSize * 0.3)` matches Compose's `BaselineShift.Superscript` visually.

### Database paths
- Bundle (read-only): `Bundle.main.bundlePath/THSV.db`
- User DB: `~/Library/Application Support/user.db` — **must create the Application Support directory** (iOS auto-creates Documents but not this).
- Application Support is preferred over Documents because Documents is user-visible in Files.app.
- Backup behavior: by default the user DB is included in iCloud Backup (correct for pins). Set `URLResourceValues.isExcludedFromBackup = true` only if explicit opt-out is wanted.

### GRDB read-only requirement
- `Configuration.readonly = true` is **mandatory** for bundle-mounted DB. Without it, SQLite tries to create `-wal`/`-shm` sidecars and fails on the read-only bundle.

### Font scaling deviation from iOS convention
- Android uses raw `sp` (fixed) values. iOS convention is Dynamic Type. The plan **intentionally ignores Dynamic Type** to match Android behavior exactly.
- Document this in the project README so future maintainers and App Review understand the intent.
- Future v2: add optional Dynamic Type toggle in a Settings screen.

---

## 12. Critical Files to Create First

Scaffold these in order — the rest depends on them:

1. **`Data/Database/DatabaseManager.swift`** — opens bundled DB read-only, creates `user.db` via migrator
2. **`Data/Repositories/BibleRepository.swift`** — ports queries from Android `BibleRepository.kt`
3. **`Data/Repositories/PinRepository.swift`** — ports atomic toggle + hydration from `PinRepository.kt`
4. **`Theme/ThemeManager.swift` + `Theme/ThemePalette.swift`** — port hex values from `Color.kt`
5. **`Navigation/RootView.swift`** — size-class switcher between Single/Two/Three pane roots

### Android source references to consult side-by-side
- `app/src/main/java/com/opentorah/thaibible/data/repository/PinRepository.kt` — atomic toggle semantics
- `app/src/main/java/com/opentorah/thaibible/data/user/dao/PinDao.kt` — `@Transaction` examples
- `app/src/main/java/com/opentorah/thaibible/ui/screen/search/SearchViewModel.kt` — debounce + sanitize chain
- `app/src/main/java/com/opentorah/thaibible/ui/adaptive/AdaptiveScaffold.kt` — iPad layout reference
- `app/src/main/java/com/opentorah/thaibible/ui/adaptive/TabletReaderState.kt` — state machine to port verbatim
- `app/src/main/java/com/opentorah/thaibible/ui/theme/Color.kt` — exact hex values for all 3 themes
- `app/src/main/java/com/opentorah/thaibible/ui/screen/reader/VerseItem.kt` — verse row rendering reference

---

## 13. Architectural Mapping (quick reference)

| Android (Kotlin/Compose) | iOS (Swift/SwiftUI) |
|---|---|
| `App.kt` (Application + manual DI container) | `ThaiBibleApp.swift` (@main) + singleton `AppContainer` |
| Room `@Database` | GRDB `DatabasePool` / `DatabaseQueue` |
| `Flow<T>` / `StateFlow<T>` | `ValueObservation → AsyncStream<T>` + `@Observable` properties |
| `viewModelScope.launch { … }` | `Task { … }` stored on VM, cancelled in `deinit` |
| `collectAsStateWithLifecycle` | direct property read on `@Observable` instance |
| `MutableStateFlow<T>` | `var` on `@Observable` class |
| `LaunchedEffect` | `.task { … }` / `.onChange(of:_:)` |
| Compose `LazyColumn` | SwiftUI `List` or `LazyVStack` |
| Compose `LazyVerticalGrid` | SwiftUI `LazyVGrid` |
| `rememberLazyListState.animateScrollToItem` | `ScrollViewReader` + `proxy.scrollTo(_:anchor:)` |
| `SwipeToDismissBox` | `.swipeActions(edge: .trailing)` |
| `ModalBottomSheet` | `.sheet(isPresented:) { … .presentationDetents }` |
| `AlertDialog` | `.alert(...)` or `.sheet(...)` |
| `WindowWidthSizeClass.{Compact,Medium,Expanded}` | `horizontalSizeClass` + width threshold |
| Material 3 `MaterialTheme.colorScheme` | custom `ThemePalette` + `@Environment(ThemeManager.self)` |
| DataStore | `UserDefaults` wrapped in `@Observable` |
| Compose Navigation `NavController` | `NavigationStack(path: $appPath)` + Hashable enum |
| `popUpTo(start) { saveState=true; restoreState=true }` | per-tab `NavigationStack` (state persists naturally) |
| `combinedClickable(onLongClick:)` | `.onLongPressGesture(minimumDuration:)` |
| `animateColorAsState(tween 500)` | `.animation(.easeInOut(duration: 0.5), value:)` |
| `BaselineShift.Superscript` | `.baselineOffset(_:)` |
| `SelectionContainer` | `.textSelection(.enabled)` |
| Compose splash via `installSplashScreen()` | Info.plist `UILaunchScreen` dict |

---

## Summary

This plan delivers a feature-complete native iOS port in **5–7 weeks** with a single dependency (GRDB), reusing the existing `THSV.db` file directly from the app bundle. All Android behaviors (atomic pin toggles, debounced search with Thai-aware sanitization, three themes including the non-system Sepia, adaptive iPad layouts, font scaling, verse highlight auto-scroll) port cleanly to SwiftUI iOS 17+ APIs with direct semantic equivalents documented in the architectural mapping table.
