# Repository Scan: RetroArch GUI - EmuELEC Theme Frontend

**Scan Date**: 2026-02-13
**Scan Method**: UltraThink Repository Analysis
**Target**: `/Users/linxi/projects/claude_retroarchGUI`
**Reference Projects**:
- `/Users/linxi/projects/emuelec-frontend` (MVP theme renderer)
- `/Users/linxi/projects/retroarch-gui-codex-rebuild` (Advanced implementation)

---

## Executive Summary

### Current State
- **Main Project**: Empty repository with PRD only (`docs/retroarch-gui-prd.md`)
- **Purpose**: Build RetroArch GUI frontend for low-end ARM7 Android devices (API 19-29)
- **Strategy**: Learn from two reference implementations with different maturity levels

### Reference Projects Assessment

#### 1. `emuelec-frontend` - MVP Baseline (Simpler, Focused)
- **Maturity**: Early MVP - System + Basic views only
- **Architecture**: Minimal Android View rendering
- **Strengths**: Clean, focused codebase; good starting point for understanding theme parsing basics
- **Scope**: System carousel + basic game list rendering

#### 2. `retroarch-gui-codex-rebuild` - Production Ready (Complex, Feature-Complete)
- **Maturity**: Code freeze state with verified APK and test suite
- **Architecture**: Full-featured launcher with theme-core module separation
- **Strengths**: Production patterns, comprehensive test coverage, real-world integration
- **Scope**: Complete launcher with DB import, theme management, game launching

---

## 1. Project Structure Analysis

### Main Project (`claude_retroarchGUI`)
```
/Users/linxi/projects/claude_retroarchGUI/
├── .git/                           # Git repository
├── .claude/                        # Claude agent workspace
│   └── specs/retroarch-gui/       # Specification directory
└── docs/
    └── retroarch-gui-prd.md       # Product requirements (quality: 91/100)
```

**Status**: Greenfield project awaiting implementation.

### Reference: `emuelec-frontend` Structure
```
emuelec-frontend/
├── app/
│   ├── build.gradle.kts           # Gradle config (API 19-34, Java 17)
│   └── src/main/
│       ├── assets/themes/         # Bundled theme (es-theme-supersweet)
│       └── java/com/emuelec/frontend/
│           ├── MainActivity.java          # Main entry point
│           ├── theme/
│           │   ├── ESThemeParser.java     # XML parser (variables + views)
│           │   └── ESThemeTokens.java     # Parsed theme data holder
│           ├── ui/
│           │   ├── SystemViewRenderer.java    # System carousel renderer
│           │   └── BasicViewRenderer.java     # Game list renderer
│           └── util/
│               ├── AssetLoader.java           # Image caching
│               └── ResolutionHelper.java      # Normalized coordinates
├── build.gradle.kts               # Root Gradle (AGP 8.5.2)
└── README.md
```

**Key Characteristics**:
- Single-module app
- Minimal dependencies (androidx.appcompat only)
- Asset-bundled theme (2.9MB supersweet theme)
- No database, no game launching
- D-pad only input handling

### Reference: `retroarch-gui-codex-rebuild` Structure
```
retroarch-gui-codex-rebuild/
├── launcher-android/
│   ├── launcher-app/              # Main Android application
│   │   ├── build.gradle.kts       # App module config (API 19-34)
│   │   └── src/main/java/com/retroarch/launcher/preview/
│   │       ├── MainActivity.java              # Entry point
│   │       ├── GameListActivity.java          # Game list UI
│   │       ├── EmuElecGamelistParser.java     # gamelist.xml parser
│   │       ├── EmuElecImportService.java      # ROM import logic
│   │       ├── GameRepository.java            # DB query layer
│   │       ├── GameFilter.java / GameSort.java
│   │       ├── GameListSessionStore.java      # Session state
│   │       ├── DailyImportPolicy.java         # Auto-import scheduler
│   │       ├── AssetCandidateSelector.java    # Theme asset resolution
│   │       ├── PlatformAssetAliasResolver.java
│   │       ├── GameCoverPathResolver.java     # Cover image finder
│   │       ├── GameGenreIconResolver.java     # Genre icon mapping
│   │       ├── StartSelectComboDetector.java  # Combo key detection
│   │       └── UiPresentationPolicy.java      # Rendering rules
│   └── theme-core/                # Standalone theme engine module
│       └── src/main/java/com/retroarch/theme/
│           ├── ThemeLoader.java               # Advanced XML parser
│           └── ThemeTokens.java               # Theme data model
├── product/importer/              # Python reference implementation
│   ├── import_service.py          # Import logic baseline
│   ├── game_repository.py         # Query logic baseline
│   ├── models.py                  # Data models
│   ├── ImportService.kt           # Kotlin interface stub
│   └── GameRepository.kt          # Kotlin interface stub
├── src/menu_custom/               # RetroArch custom menu (C headers)
│   ├── menu_custom.h              # Menu interface header
│   ├── db/                        # Database integration
│   ├── i18n/                      # Internationalization
│   ├── input/                     # Input handling
│   ├── render/                    # Rendering backend
│   ├── theme/                     # Theme integration
│   └── ui/                        # UI components
├── themes/alekfull-nx-es-de-main/ # Reference theme
│   ├── theme.xml                  # Main theme definition
│   ├── colors.xml                 # Color schemes
│   └── aspect-ratio-*.xml         # Aspect ratio variants
├── docs/
│   ├── architecture/
│   │   ├── db-contract.md         # Database schema rules
│   │   ├── launch-contract.md     # RetroArch launch interface
│   │   ├── ui-style-guide.md      # UI rendering principles
│   │   └── game-list-spec.md      # Game list behavior
│   ├── ui/
│   │   ├── system-view-wireframe.md
│   │   ├── game-list-wireframe.md
│   │   └── in-game-menu-wireframe.md
│   └── checkpoints/
│       └── 2026-02-13-code-freeze-*.md
├── scripts/
│   ├── db/                        # Database tools
│   ├── import/                    # Import scripts
│   ├── bench/                     # Performance benchmarks
│   ├── build/                     # Build automation
│   └── checkpoints/               # Checkpoint management
└── tests/                         # Test suites
```

**Key Characteristics**:
- Multi-module architecture (launcher-app + theme-core separation)
- Python baseline → Java/Kotlin migration pattern
- SQLite database (`pegasus.db`) for game metadata
- Complete EmuELEC gamelist.xml import pipeline
- TF-card ROM scanning with priority fallback
- Theme engine supports colors.xml, aspect-ratio variants, variable substitution
- Production checkpoint system with APK verification

---

## 2. Technology Stack Discovery

### Build Tools & Configuration

#### `emuelec-frontend`
```kotlin
// build.gradle.kts (app)
android {
    namespace = "com.emuelec.frontend"
    compileSdk = 34
    defaultConfig {
        minSdk = 19              // Android 4.4 KitKat
        targetSdk = 34           // Android 14
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    testImplementation("junit:junit:4.13.2")
}
```

**AGP**: 8.5.2
**Language**: Java only
**Min SDK**: API 19 (ARMv7 compatible)

#### `retroarch-gui-codex-rebuild`
```kotlin
// launcher-android/launcher-app/build.gradle.kts
android {
    namespace = "com.retroarch.launcher.preview"
    compileSdk = 34
    defaultConfig {
        minSdk = 19
        targetSdk = 34
    }
}
dependencies {
    implementation(project(":theme-core"))
    testImplementation("junit:junit:4.13.2")
}
```

**AGP**: Same 8.5.2
**Language**: Java (no Kotlin detected in main code)
**Architecture**: Multi-module (app + theme-core)

### Framework & Libraries

#### Core Dependencies (Both Projects)
- **Android View System**: Traditional View hierarchy (no Compose)
- **XML Parsing**: `javax.xml.parsers.DocumentBuilderFactory` (built-in)
- **AppCompat**: androidx.appcompat for compatibility
- **Testing**: JUnit 4.13.2

#### Database (codex-rebuild only)
- **SQLite**: Native Android SQLite (`pegasus.db`)
- **Schema**: Custom tables for games, platforms, metadata
- **Pattern**: Repository layer abstraction

#### Image Loading
- **emuelec-frontend**: Custom `AssetLoader` (simple cache)
- **codex-rebuild**: Not explicitly seen in build.gradle (likely custom implementation)
- **PRD Requirement**: Glide or Coil recommended for production

### Language & ABI

**Target**: ARMv7-A 32-bit (armeabi-v7a)
**Primary Language**: Java (Java 17 bytecode)
**Minimum API**: 19 (Android 4.4)
**Target API**: 34 (with 29 as PRD requirement for Android 10 compatibility)

---

## 3. Code Patterns & Architecture

### A. Theme Parsing Architecture

#### Pattern 1: `emuelec-frontend` - Simple Parser
```java
// ESThemeParser.java - Key methods
public static ESThemeTokens load(Context context, String themeAssetPath, String systemTheme)
private static void parseVariables(Document doc, Map<String, String> vars)
private static void parseViewElements(Document doc, String viewName, Map<String, String> raw)
private static String resolve(String value, Map<String, String> vars)  // ${variable} expansion
```

**Capabilities**:
- Variables (`${system.theme}`) with single-level substitution
- System + Basic view extraction
- Hardcoded token mapping (carousel, textlist, image, text)
- Asset path resolution (`./` prefix handling)
- Color normalization (RRGGBB format)
- Normalized coordinate parsing (0-1 range)

**Limitations**:
- No colors.xml support
- No aspect-ratio variants
- No nested variable resolution (max depth 1)
- No detailed/grid/video views

#### Pattern 2: `codex-rebuild` - Advanced Parser
```java
// ThemeLoader.java - Key methods
public static ThemeTokens load(Path themeRoot, String aspectRatio, String colorScheme,
                               String fontSize, String systemTheme)
private static void parseVariables(Document doc, Map<String, String> vars)
private static void parseColorScheme(Document doc, String colorScheme, Map<String, String> vars)
private static void parseFontSize(Document doc, String fontSize, Map<String, String> vars)
private static void parseSystemView(Document doc, Map<String, String> raw)
private static void parseGamelistView(Document doc, Map<String, String> raw)
private static String resolveString(String input, Map<String, String> vars, String systemTheme)
private static Path preferRaster(Path source)  // SVG/WebP → PNG/JPG fallback
```

**Capabilities**:
- Multi-file theme loading (theme.xml, colors.xml, aspect-ratio-*.xml)
- colorScheme + fontSize extraction from separate XML sections
- Nested variable resolution (max 8 levels)
- SVG/WebP → PNG/JPG automatic fallback
- Component name-based token mapping (mapSystemToken, mapGamelistToken)
- Path normalization with absolute/relative handling
- View name list matching (comma-separated view names)

**Key Difference**: Separation of concerns with explicit aspect-ratio and color-scheme files matches real-world Alekfull theme structure.

### B. Game Data Management

#### Pattern: `EmuElecGamelistParser.java`
```java
public static List<GameRecord> parse(File xmlFile) throws Exception
private static String sanitizeName(String rawName, String rawPath)
private static String resolvePath(Path baseDir, String rawValue)
```

**Features**:
- gamelist.xml parsing with full metadata (name, path, image, desc, developer, publisher, genre, players, releasedate, rating)
- Automatic `keyid` generation with duplicate counter (`name` → `name#2`, `name#3`)
- Path resolution relative to gamelist.xml parent directory
- Windows path handling (`C:/` and backslash normalization)
- Fallback: name from ROM filename if `<name>` missing

**Database Contract** (`docs/architecture/db-contract.md`):
```
- Source: gamelist.xml discovered from user-selected root
- Import mode: full overwrite by platform
- keyid: <name> with #N suffix on duplicates
- Runtime fields reset: playcount, lastplayed, favorite, hidden, kidgame
```

### C. ROM Scanning & Storage Access

#### Storage Priority (from code + PRD):
```
1. Removable TF card: /storage/{volume-id}/roms  (e.g., /storage/1156-144E/roms)
2. External storage: /storage/emulated/0/roms
3. Legacy: /sdcard/roms
4. EmuELEC compat: /storage/emulated/0/EmuELEC/roms
```

**Pattern**: `EmuElecImportService.java` with `DailyImportPolicy.java`
- Scans directories recursively for `gamelist.xml`
- Runs auto-import once per day on startup
- Manual refresh via START+SELECT combo → settings → import

### D. UI Rendering Architecture

#### `emuelec-frontend` Pattern: Direct Rendering
```java
// SystemViewRenderer.java
public void render(FrameLayout root)
public void selectNext() / selectPrev()
private void updateCarousel()

// BasicViewRenderer.java
public void render(FrameLayout root)
public void selectNext() / selectPrev()
private void updateList()
```

**Approach**:
- Direct Android View construction (ImageView, TextView)
- Manual layout calculation from normalized coordinates
- Visibility toggling between system/basic views
- No ViewHolder pattern, minimal optimization

#### `codex-rebuild` Pattern: Activity-Based
```java
// MainActivity.java → GameListActivity.java transition
// GameListSessionStore.java for state persistence
// UiPresentationPolicy.java for rendering rules
```

**Approach**:
- Activity navigation (MainActivity → GameListActivity)
- Session state management (selected platform, scroll position)
- Presentation policy abstraction (tier-0 minimal motion)
- Card/carousel rendering with asset candidate selection

### E. Key Helper Utilities

#### 1. Asset Resolution
```java
// AssetCandidateSelector.java
// PlatformAssetAliasResolver.java - Maps missing platform variants
// GameCoverPathResolver.java - Finds cover images with fallback
// GameGenreIconResolver.java - Genre → icon mapping
```

#### 2. Input Handling
```java
// MainActivity.dispatchKeyEvent() - D-pad navigation
// StartSelectComboDetector.java - Combo key detection (START+SELECT)
```

#### 3. Coordinate Normalization
```java
// ResolutionHelper.java (emuelec-frontend)
// Converts 0-1 normalized coords → pixel values
```

---

## 4. Documentation & Workflow

### Documentation Quality

#### `emuelec-frontend`
- **README.md**: Clear MVP scope, build instructions, theme structure
- **No architecture docs**: Code is self-documenting due to simplicity

#### `retroarch-gui-codex-rebuild`
- **Comprehensive docs** in `/docs/` directory:
  - `architecture/`: db-contract.md, launch-contract.md, ui-style-guide.md
  - `ui/`: Wireframes for system/gamelist/in-game-menu views
  - `checkpoints/`: Code freeze documentation with APK SHA256
- **Checkpoint System**: `/scripts/checkpoints/` with manifest + backup
- **AGENTS.md**: Codex/agent integration instructions (deprecated bootstrap flow)

### Build & Testing

#### Build Process
```bash
# emuelec-frontend
./gradlew :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# retroarch-gui-codex-rebuild
cd launcher-android && ./gradlew :launcher-app:assembleDebug
```

#### Test Coverage
- **emuelec-frontend**: No tests present
- **codex-rebuild**: Comprehensive JUnit tests in `launcher-app/src/test/java/`:
  - `EmuElecGamelistParserTest.java`
  - `GameListSessionStoreTest.java`
  - `AssetCandidateSelectorTest.java`
  - `DailyImportPolicyTest.java`
  - `GameQueryPlannerTest.java`
  - `UiPresentationPolicyTest.java`
  - `PlatformAssetAliasResolverTest.java`
  - ...and 13 more test classes

**Testing Pattern**: Unit tests for each logical component, focus on edge cases and state management.

### CI/CD
- **No CI config detected** in either project
- **Manual QA**: Checkpoint system in codex-rebuild with visual verification
- **APK Verification**: SHA256 hash tracking in checkpoint docs

### Branching Strategy
- **emuelec-frontend**: Single-branch (implicit main)
- **codex-rebuild**: Single-branch with checkpoint-based freezes
- **PRD Requirement**: Not specified (individual project)

---

## 5. Key Implementation Patterns

### A. Theme Loading Pipeline

#### MVP Pattern (emuelec-frontend)
```
1. Load theme.xml from assets or file path
2. Parse <variables> → Map<String, String>
3. Parse <view name="system"> → extract carousel/image/text tokens
4. Parse <view name="basic"> → extract textlist tokens
5. Resolve ${variables} in all string values
6. Convert normalized coords (0-1) + colors → ESThemeTokens
7. Pass tokens to SystemViewRenderer / BasicViewRenderer
```

#### Production Pattern (codex-rebuild)
```
1. Load theme.xml + colors.xml + aspect-ratio-{ratio}.xml
2. Parse <variables> from theme.xml → base vars
3. Parse <colorScheme name="..."><variables> from colors.xml → override vars
4. Parse <fontSize name="..."><variables> from aspect-ratio XML → override vars
5. Parse system view from theme.xml + aspect-ratio XML (aspect overrides)
6. Parse gamelist view from theme.xml + aspect-ratio XML
7. Resolve variables (nested, max 8 iterations)
8. Resolve paths with SVG/WebP → PNG/JPG fallback
9. Build ThemeTokens with 40+ fields
10. Pass to UI renderers
```

**Key Insight**: Production pattern follows Alekfull/ES-DE theme structure with separate color schemes and aspect-ratio files.

### B. Game List Parsing

```java
// EmuElecGamelistParser.parse(File xmlFile)
// Input: /storage/emulated/0/roms/nes/gamelist.xml
// Output: List<GameRecord> with:
//   - keyid: "Super Mario Bros" (unique, auto-incremented on duplicates)
//   - name: "Super Mario Bros"
//   - path: "/storage/emulated/0/roms/nes/Super Mario Bros.nes" (resolved absolute)
//   - image: "/storage/emulated/0/roms/nes/images/Super Mario Bros.png" (resolved)
//   - desc, developer, publisher, genre, genreid, players, releasedate, rating
```

**Edge Cases Handled**:
- Missing `<name>`: Extract from filename
- Relative paths: Resolve to gamelist.xml parent directory
- Windows paths: `C:/...` and backslash conversion
- Duplicate names: Append `#2`, `#3`, etc. to keyid

### C. RetroArch Integration

#### Launch Contract (`docs/architecture/launch-contract.md`)
```
Required fields:
  - rom_path
  - platform

Optional fields:
  - core_key
  - resume_slot
  - profile=tier0_safe
```

**Not Yet Implemented** in codex-rebuild (launcher placeholder exists, no actual Intent launching code found).

**PRD Requirement**:
- RetroArch: Intent launch with ROM path + core parameter
- PPSSPP/Mupen64Plus/Flycast: Intent launch with ROM path
- Custom menu: RetroArch network command interface (UDP/TCP localhost)

### D. Custom In-Game Menu (RetroArch)

#### Evidence of Planning
- `/src/menu_custom/` directory with C headers
- `menu_custom.h`: Interface header for custom menu
- Subdirectories: db/, i18n/, input/, render/, theme/, ui/

**Status**: Header-only, no implementation code found.

**PRD Strategy**:
1. Disable RetroArch native menu (`menu_driver = "null"`)
2. Use RetroArch network command interface for save states, fast-forward, etc.
3. Android overlay UI for menu rendering
4. Alternative: `--appendconfig` to inject custom menu config

**Risk**: RetroArch Android network command interface availability needs verification.

### E. Storage & Caching

#### Image Caching Pattern (emuelec-frontend)
```java
// AssetLoader.java
private final Map<String, Bitmap> cache = new HashMap<>();

public Bitmap load(String assetPath) {
    if (cache.containsKey(assetPath)) return cache.get(assetPath);
    // Load from assets, decode, cache, return
}

public void evictAll() {
    for (Bitmap bmp : cache.values()) bmp.recycle();
    cache.clear();
}
```

**Pattern**: Simple in-memory LRU-like cache, manual eviction on Activity destroy.

**PRD Requirement**: Use Glide/Coil for production (thumbnail cache, disk cache, OOM protection).

#### Database Pattern (codex-rebuild)
- **File**: `pegasus.db` (SQLite)
- **Location**: Application-writable directory
- **Schema**: Not explicitly documented (inferred from GameRepository queries)
- **Import**: Full platform overwrite on each import
- **Runtime Fields**: playcount, lastplayed, favorite, hidden, kidgame (reset on import)

---

## 6. Integration Points & Constraints

### External Dependencies

#### Required External Apps
1. **RetroArch**: Must be pre-installed (not embedded)
   - Launch via Intent or command-line
   - Network command interface for runtime control
2. **PPSSPP**: For PSP games (Intent launch)
3. **Mupen64Plus**: For N64 games (Intent launch)
4. **Flycast**: For Dreamcast games (Intent launch)

#### Theme Files
- **Location**: User-provided EmuELEC themes
- **Format**: EmulationStation theme.xml (formatVersion 4-7)
- **Bundled Theme** (emuelec-frontend): es-theme-supersweet (2.9MB in assets)
- **Reference Theme** (codex-rebuild): alekfull-nx-es-de-main

#### ROM Files
- **Organization**: EmuELEC standard (`roms/{platform}/`)
- **Metadata**: gamelist.xml per platform
- **Storage**: TF card / external storage with priority fallback

### Performance Constraints

#### Target Hardware
- **CPU**: ARM7 (ARMv7-A) 32-bit, low-end SoC (RK3228, Allwinner H3/H5)
- **RAM**: 512MB-2GB
- **Target**: 30fps UI rendering, < 3s cold start, < 80MB memory footprint

#### Optimization Patterns Observed
1. **Minimal Rendering** (`emuelec-frontend`):
   - No over-draw
   - Direct View construction
   - Asset-based image loading (no network)
2. **Tier-0 Safe Mode** (`codex-rebuild`):
   - Minimal motion
   - Placeholder on invalid image paths
   - Image fallback chain (SVG → PNG → JPG)
3. **Lazy Loading**:
   - Game covers loaded asynchronously
   - Thumbnail caching required

### Android Version Compatibility

#### API Level Handling
- **Min SDK 19** (Android 4.4): No Lollipop-specific features
- **Target SDK 29** (PRD) / 34 (ref projects): Permission handling differences
- **Storage Access**:
  - API 19-22: Direct file access
  - API 23+: Runtime permissions (READ_EXTERNAL_STORAGE)
  - API 29+: Scoped storage considerations
  - API 30+: MANAGE_EXTERNAL_STORAGE for all-files access

**Pattern**: codex-rebuild targets TF card paths (`/storage/{volume-id}/`) which bypass some scoped storage restrictions.

---

## 7. Risks & Integration Challenges

### High-Risk Items (from PRD + Code Analysis)

| Risk | Evidence | Mitigation Strategy |
|------|----------|---------------------|
| **RetroArch Custom Menu Feasibility** | No working implementation in codex-rebuild, only headers | 1. Verify RetroArch Android network command interface<br>2. Prototype overlay service<br>3. Fallback: Use RetroArch native menu with simplified config |
| **Low-End Device Performance** | No performance benchmarks in codex-rebuild | 1. Image thumbnail pre-generation<br>2. Asset lazy loading<br>3. View recycling (RecyclerView instead of manual list)<br>4. Avoid large bitmaps in memory |
| **EmuELEC Theme Compatibility** | codex-rebuild supports Alekfull only | 1. Test with Carbon theme<br>2. Implement graceful fallback for unsupported components<br>3. Validate variable resolution depth |
| **Storage Permission Fragmentation** | codex-rebuild uses direct paths, no SAF | 1. Request MANAGE_EXTERNAL_STORAGE on API 30+<br>2. Implement SAF fallback for user-selected roots<br>3. Test on API 19, 23, 29, 30 |
| **Theme Asset Resolution** | Complex fallback logic in AssetCandidateSelector | 1. Use codex-rebuild's PlatformAssetAliasResolver<br>2. Log missing assets for debugging<br>3. Always provide default placeholder |

### Medium-Risk Items

| Risk | Mitigation |
|------|------------|
| **Independent Emulator Intent Variations** | Create per-emulator adapter layer, support custom launch args in settings |
| **gamelist.xml Encoding Issues** | Use charset detection, fallback to UTF-8 |
| **Theme XML Parse Failures** | Try-catch with fallback to default theme tokens |
| **ROM Path Resolution Bugs** | Normalize all paths, handle Windows/Linux separators |

---

## 8. Recommended Architecture for Main Project

### Based on Reference Project Analysis

#### Phase 1: Start with `emuelec-frontend` Foundation
**Rationale**: Simpler codebase, easier to understand theme parsing basics.

**Initial Structure**:
```
app/
├── src/main/
│   ├── java/com/retroarch/gui/
│   │   ├── MainActivity.java
│   │   ├── theme/
│   │   │   ├── ESThemeParser.java       # From emuelec-frontend
│   │   │   └── ESThemeTokens.java
│   │   ├── ui/
│   │   │   ├── SystemViewRenderer.java  # From emuelec-frontend
│   │   │   └── BasicViewRenderer.java
│   │   └── util/
│   │       ├── AssetLoader.java
│   │       └── ResolutionHelper.java
│   ├── assets/themes/                   # Bundled theme
│   └── res/
└── build.gradle.kts
```

#### Phase 2: Upgrade to `codex-rebuild` Patterns
**Rationale**: Add production features incrementally.

**Migration Path**:
1. **Extract theme-core module**:
   - Move to `ThemeLoader.java` (colors.xml + aspect-ratio support)
   - Add multi-file theme parsing
2. **Add game data layer**:
   - `EmuElecGamelistParser.java`
   - `GameRepository.java` with SQLite backend
   - `EmuElecImportService.java` with storage scanning
3. **Add launcher integration**:
   - RetroArch Intent launcher
   - Independent emulator adapters
4. **Add session management**:
   - `GameListSessionStore.java`
   - Navigation state persistence

#### Phase 3: Custom Features (PRD-Specific)
1. **Favorites & History**: New tables in SQLite, virtual platform entries
2. **Search**: Full-text search across game names
3. **Theme Management**: Theme switcher UI
4. **Scraper**: ScreenScraper/TheGamesDB API integration
5. **Custom In-Game Menu**: RetroArch integration (highest risk, Phase 3+)

### Module Architecture Recommendation

```
retroarch-gui/
├── app/                           # Main launcher app
├── theme-engine/                  # Theme parsing (reusable module)
├── game-data/                     # DB + import logic (reusable module)
└── emulator-bridge/               # RetroArch/PPSSPP/etc. launchers
```

**Benefits**:
- Testable modules
- Separation of concerns
- Future reusability (e.g., theme-engine for other projects)

---

## 9. Code Quality & Testing Patterns

### Testing Strategy from `codex-rebuild`

#### Test Coverage Areas
1. **Parser Tests**: gamelist.xml edge cases (missing tags, encoding, duplicates)
2. **State Management**: Session store persistence, query planner
3. **Asset Resolution**: Platform aliases, cover path fallback
4. **Import Logic**: Daily policy, storage candidate selection
5. **UI Presentation**: Display formatter, genre icon resolver

#### Test Pattern Example
```java
// EmuElecGamelistParserTest.java pattern
@Test
public void testMissingNameFallbackToFilename() {
    // Given: gamelist.xml with no <name> tag
    // When: parse()
    // Then: keyid extracted from <path> filename
}

@Test
public void testDuplicateNameAutoIncrement() {
    // Given: Two games with same <name>
    // When: parse()
    // Then: keyid = "name" and "name#2"
}
```

**Recommendation**: Adopt this test-first approach for core logic (parsers, importers, repositories).

### Code Quality Observations

#### `emuelec-frontend`
- **Strengths**: Clear, readable, minimal complexity
- **Weaknesses**: No tests, hardcoded theme path, no error handling

#### `codex-rebuild`
- **Strengths**: Comprehensive tests, production error handling, checkpoint system
- **Weaknesses**: Some God classes (EmuElecImportService is complex), documentation could be more inline

---

## 10. Next Steps & Recommendations

### Immediate Actions

1. **Bootstrap Project Structure**:
   - Copy `emuelec-frontend` as baseline
   - Rename package to `com.retroarch.gui`
   - Bundle es-theme-supersweet or alekfull theme

2. **Validate Build**:
   - Ensure APK builds on API 19 device/emulator
   - Test D-pad navigation

3. **Incrementally Adopt codex-rebuild Patterns**:
   - Start with `EmuElecGamelistParser.java` (no dependencies)
   - Add SQLite schema (use Room or raw SQLite)
   - Implement storage scanning with TF card priority

4. **Create Architecture Docs**:
   - Borrow from `codex-rebuild/docs/architecture/`
   - Document db-contract, launch-contract, ui-style-guide

### Development Workflow

1. **Checkpoint System**: Adopt codex-rebuild's checkpoint pattern
   - Manifest files with APK SHA256
   - Backup before major changes
   - Visual regression testing (screenshot diffs)

2. **Testing**: Add JUnit tests for each new component
   - Parser tests first
   - Integration tests for import pipeline
   - UI tests (Espresso) for critical flows

3. **Performance Benchmarking**:
   - Create `/scripts/bench/` directory
   - Measure cold start time, theme parse time, gamelist import time
   - Test on real ARM7 device (not emulator)

### Critical Path Items

1. **Resolve RetroArch Integration** (Weeks 1-2):
   - Test RetroArch Android network command interface
   - Prototype Intent launch with ROM path
   - Document fallback strategy if custom menu is infeasible

2. **Theme Engine Upgrade** (Weeks 2-3):
   - Migrate to `ThemeLoader.java` pattern
   - Support colors.xml + aspect-ratio variants
   - Test with Alekfull and Carbon themes

3. **Game Data Pipeline** (Weeks 3-4):
   - Implement gamelist.xml import
   - Add storage scanning with TF card detection
   - Create SQLite schema with Room

4. **Launcher Integration** (Weeks 4-5):
   - RetroArch Intent launcher
   - PPSSPP/Mupen64Plus/Flycast adapters
   - Error handling for missing emulators

---

## 11. Appendix: Key Files to Study

### From `emuelec-frontend`
1. `/app/src/main/java/com/emuelec/frontend/theme/ESThemeParser.java` - Theme parsing basics
2. `/app/src/main/java/com/emuelec/frontend/ui/SystemViewRenderer.java` - Carousel rendering
3. `/app/src/main/java/com/emuelec/frontend/MainActivity.java` - Input handling pattern

### From `retroarch-gui-codex-rebuild`
1. `/launcher-android/theme-core/src/main/java/com/retroarch/theme/ThemeLoader.java` - Production theme engine
2. `/launcher-android/launcher-app/src/main/java/com/retroarch/launcher/preview/EmuElecGamelistParser.java` - gamelist.xml parsing
3. `/launcher-android/launcher-app/src/main/java/com/retroarch/launcher/preview/EmuElecImportService.java` - Import pipeline
4. `/launcher-android/launcher-app/src/main/java/com/retroarch/launcher/preview/GameRepository.java` - DB query layer
5. `/docs/architecture/db-contract.md` - Database schema rules
6. `/docs/architecture/launch-contract.md` - RetroArch launch interface
7. `/docs/checkpoints/2026-02-13-code-freeze-*.md` - Production freeze example

### Test Files to Study
1. `/launcher-android/launcher-app/src/test/java/com/retroarch/launcher/preview/EmuElecGamelistParserTest.java`
2. `/launcher-android/launcher-app/src/test/java/com/retroarch/launcher/preview/DailyImportPolicyTest.java`
3. `/launcher-android/launcher-app/src/test/java/com/retroarch/launcher/preview/AssetCandidateSelectorTest.java`

---

## Summary: Technology Stack & Patterns

| Aspect | Recommendation | Source |
|--------|----------------|--------|
| **Language** | Java (Java 17 target) | Both ref projects |
| **Build Tool** | Gradle 8.x + AGP 8.5.2 | Both |
| **Min SDK** | API 19 (ARMv7 compatible) | PRD + both |
| **Target SDK** | API 29 (PRD requirement) | PRD |
| **UI Framework** | Android View System | Both (no Compose) |
| **XML Parsing** | DocumentBuilderFactory | Both |
| **Theme Engine** | ThemeLoader.java pattern | codex-rebuild |
| **Database** | SQLite (Room optional) | codex-rebuild |
| **Image Loading** | Glide (PRD) or custom cache | emuelec-frontend (custom) |
| **Testing** | JUnit 4.13.2 | codex-rebuild |
| **Architecture** | Multi-module (app + theme-engine) | codex-rebuild pattern |
| **Storage Access** | TF card priority + fallback | codex-rebuild |
| **Launcher** | Intent-based (RetroArch/PPSSPP/etc.) | PRD + codex stubs |

---

**End of Repository Scan**

**Prepared by**: BMAD Orchestrator
**Next Phase**: Architect will review this scan and create system architecture document.
