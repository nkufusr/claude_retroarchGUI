# Sprint Planning Document: RetroArch GUI - EmuELEC Theme Frontend

## Executive Summary
- **Total Scope**: 213 story points
- **Estimated Duration**: 11 sprints (22 weeks)
- **Team Size Assumption**: 1 developer (solo project)
- **Sprint Length**: 2 weeks
- **Velocity Assumption**: 18-22 points/sprint (solo developer, accounting for learning curve)
- **Target Platform**: ARM7 32-bit Android (API 19-29)
- **First Playable Milestone**: End of Sprint 4 (Week 8)

## Epic Breakdown

### Epic 1: Core Theme Engine
**Business Value**: Enable visual rendering of EmuELEC themes for system selection and game browsing
**Total Points**: 60
**Priority**: High

#### User Stories:
1. **S-010**: Parse EmuELEC theme.xml variables + system view tokens (8pts)
2. **S-011**: Render system carousel (8pts)
3. **S-012**: Parse basic view tokens (5pts)
4. **S-013**: Render basic game list view (8pts)
5. **S-050**: Parse colors.xml (5pts)
6. **S-051**: Parse aspect-ratio XML (5pts)
7. **S-052**: Nested variable resolution 8-depth (3pts)
8. **S-053**: Unified dual parser with ThemeFormatDetector (8pts)
9. **S-060**: Detailed view renderer (8pts)
10. **S-061**: Grid view renderer (8pts)

### Epic 2: Game Data Management
**Business Value**: Discover, index, and manage ROM files and metadata
**Total Points**: 47
**Priority**: High

#### User Stories:
1. **S-020**: Room database schema (5pts)
2. **S-021**: Parse gamelist.xml (8pts)
3. **S-022**: ROM scanner with storage priority (8pts)
4. **S-023**: Database import pipeline (excluded, covered in S-022)
5. **S-024**: StoragePermissionHelper (3pts)
6. **S-070**: Favorites system (5pts)
7. **S-071**: Play history tracking (3pts)
8. **S-072**: Cross-system search with virtual keyboard (8pts)
9. **S-110**: Scraper integration ScreenScraper API (8pts)

### Epic 3: Emulator Integration
**Business Value**: Launch games through RetroArch and standalone emulators
**Total Points**: 31
**Priority**: High

#### User Stories:
1. **S-040**: RetroArchLauncher with Intent + appendconfig (8pts)
2. **S-041**: System-to-core mapping (3pts)
3. **S-042**: Launch error handling (2pts)
4. **S-080**: Standalone emulator launchers PPSSPP/Mupen64/Flycast (5pts)
5. **S-081**: Per-system emulator settings (3pts)
6. **S-082**: Return-from-emulator callback (2pts)
7. **S-100**: RetroArchCommander UDP interface (8pts)

### Epic 4: Custom In-Game Menu
**Business Value**: Replace RetroArch native menu with custom overlay for better UX
**Total Points**: 26
**Priority**: Medium

#### User Stories:
1. **S-101**: InGameMenuActivity layout + navigation (8pts)
2. **S-102**: Save state management multi-slot (8pts)
3. **S-103**: Display settings shaders/aspect (5pts)
4. **S-104**: Input remapping (5pts)

### Epic 5: Input & Navigation
**Business Value**: Enable gamepad-driven navigation throughout the app
**Total Points**: 18
**Priority**: High

#### User Stories:
1. **S-030**: D-pad navigation for system view (5pts)
2. **S-031**: D-pad navigation for game list (5pts)
3. **S-032**: StartSelectComboDetector (3pts)
4. **S-062**: Glide integration RGB_565 (5pts)

### Epic 6: Settings & Customization
**Business Value**: Allow users to customize appearance and behavior
**Total Points**: 21
**Priority**: Medium

#### User Stories:
1. **S-090**: Settings fragment + theme switcher (5pts)
2. **S-091**: Color scheme + font size settings (5pts)
3. **S-111**: Theme navigation audio SoundPool (3pts)
4. **S-112**: Video preview (5pts)
5. **S-113**: Performance audit on real ARM7 device (5pts)

### Epic 7: Project Setup & Infrastructure
**Business Value**: Establish build foundation and test infrastructure
**Total Points**: 13
**Priority**: High

#### User Stories:
1. **S-001**: Init multi-module Gradle project (5pts)
2. **S-002**: Test harness (3pts)
3. **S-003**: Bundle default theme + test fixtures (5pts)

## Detailed User Stories

### Sprint 1 (Weeks 1-2) - Project Bootstrap + Theme Parser Foundation

**Sprint Goal**: Establish project structure and implement core theme parsing for system view
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-001: Initialize Multi-Module Gradle Project
**Epic**: Project Setup & Infrastructure
**Points**: 5
**Priority**: High

**User Story**:
As a developer
I want to set up a multi-module Android project structure
So that I can organize code into reusable modules with clear separation of concerns

**Acceptance Criteria**:
- [ ] Multi-module Gradle project created with 4 modules: `app`, `theme-engine`, `game-data`, `emulator-bridge`
- [ ] Build configuration targets API 19 minimum, API 29 target
- [ ] MultiDex enabled for API 19 compatibility
- [ ] Java 17 compilation configured
- [ ] armeabi-v7a ABI specified
- [ ] Dependencies: androidx.appcompat, Room, JUnit configured
- [ ] Gradle builds successfully (`./gradlew assembleDebug`)

**Technical Notes**:
- Implementation approach: Multi-module architecture based on codex-rebuild pattern
- Components affected: Root build.gradle.kts, settings.gradle.kts, module build.gradle.kts files
- API configuration: minSdk=19, targetSdk=29, compileSdk=34
- Build tools: AGP 8.5.2, Gradle 8.x

**Tasks**:
1. **T-001-01**: Create root Gradle project structure (2h)
   - Type: Implementation
   - Dependencies: None
2. **T-001-02**: Configure app module build.gradle.kts (2h)
   - Type: Implementation
   - Dependencies: T-001-01
3. **T-001-03**: Configure theme-engine module (2h)
   - Type: Implementation
   - Dependencies: T-001-01
4. **T-001-04**: Configure game-data module (2h)
   - Type: Implementation
   - Dependencies: T-001-01
5. **T-001-05**: Configure emulator-bridge module (1h)
   - Type: Implementation
   - Dependencies: T-001-01
6. **T-001-06**: Add MultiDex configuration (1h)
   - Type: Implementation
   - Dependencies: T-001-02
7. **T-001-07**: Test build on API 19 emulator (2h)
   - Type: Testing
   - Dependencies: T-001-06

**Definition of Done**:
- [ ] Code completed and follows Android project standards
- [ ] All modules build successfully
- [ ] APK installs and launches on API 19 device/emulator
- [ ] No build warnings or errors
- [ ] README.md updated with build instructions

---

### S-002: Test Harness Setup
**Epic**: Project Setup & Infrastructure
**Points**: 3
**Priority**: High

**User Story**:
As a developer
I want to establish a test harness with JUnit
So that I can write unit tests for core logic

**Acceptance Criteria**:
- [ ] JUnit 4.13.2 configured in all modules
- [ ] Sample test classes created for each module
- [ ] Test runner executes successfully
- [ ] Code coverage reporting enabled (JaCoCo)
- [ ] Test fixtures directory created

**Technical Notes**:
- Implementation approach: Standard Android JUnit testing setup
- Components affected: test/ directories in all modules
- Testing framework: JUnit 4 (compatible with API 19)

**Tasks**:
1. **T-002-01**: Configure JUnit dependencies (1h)
   - Type: Implementation
   - Dependencies: S-001
2. **T-002-02**: Create sample test classes (2h)
   - Type: Implementation
   - Dependencies: T-002-01
3. **T-002-03**: Configure JaCoCo code coverage (1h)
   - Type: Implementation
   - Dependencies: T-002-01
4. **T-002-04**: Run tests and verify reporting (1h)
   - Type: Testing
   - Dependencies: T-002-02, T-002-03

**Definition of Done**:
- [ ] Tests execute via `./gradlew test`
- [ ] Coverage report generated
- [ ] CI-ready test configuration documented
- [ ] Test naming conventions documented

---

### S-003: Bundle Default Theme + Test Fixtures
**Epic**: Project Setup & Infrastructure
**Points**: 5
**Priority**: High

**User Story**:
As a developer
I want to bundle a default EmuELEC theme and test fixtures
So that the app can render UI immediately without external theme setup

**Acceptance Criteria**:
- [ ] es-theme-supersweet or alekfull theme bundled in assets/
- [ ] Test theme fixtures with minimal system definitions
- [ ] Sample gamelist.xml files for testing
- [ ] Theme loads successfully on app startup
- [ ] Asset paths resolve correctly

**Technical Notes**:
- Implementation approach: Copy theme to app/src/main/assets/themes/
- Components affected: app module assets directory
- Theme size: ~3-5MB (consider compression)

**Tasks**:
1. **T-003-01**: Download and prepare default theme (2h)
   - Type: Design
   - Dependencies: None
2. **T-003-02**: Bundle theme in assets/ directory (1h)
   - Type: Implementation
   - Dependencies: T-003-01
3. **T-003-03**: Create minimal test theme fixtures (3h)
   - Type: Implementation
   - Dependencies: None
4. **T-003-04**: Create sample gamelist.xml files (2h)
   - Type: Implementation
   - Dependencies: None
5. **T-003-05**: Verify asset loading (1h)
   - Type: Testing
   - Dependencies: T-003-02, T-003-03, T-003-04

**Definition of Done**:
- [ ] Theme files present in APK
- [ ] AssetManager can access theme files
- [ ] Test fixtures documented
- [ ] Asset size optimized (<5MB total)

---

### S-010: Parse EmuELEC Theme XML Variables + System View Tokens
**Epic**: Core Theme Engine
**Points**: 8
**Priority**: High

**User Story**:
As a developer
I want to parse EmuELEC theme.xml variables and system view definitions
So that I can extract configuration needed to render the system carousel

**Acceptance Criteria**:
- [ ] XML parser extracts `<variables>` section into Map<String, String>
- [ ] System view `<carousel>`, `<image>`, `<text>` elements parsed
- [ ] ${variable} placeholder replacement implemented
- [ ] Normalized coordinates (0-1) parsed correctly
- [ ] Color values (RRGGBB/RRGGBBAA) parsed
- [ ] Font paths and sizes extracted
- [ ] Parser handles missing optional elements gracefully

**Technical Notes**:
- Implementation approach: Based on emuelec-frontend ESThemeParser.java
- Components affected: theme-engine module
- XML parsing: DocumentBuilderFactory (built-in, no external deps)
- API: ESThemeParser.load(Context, themePath, systemTheme) → ESThemeTokens

**Tasks**:
1. **T-010-01**: Create ESThemeParser class skeleton (2h)
   - Type: Implementation
   - Dependencies: S-001
2. **T-010-02**: Implement variable parsing (3h)
   - Type: Implementation
   - Dependencies: T-010-01
3. **T-010-03**: Implement system view element parsing (4h)
   - Type: Implementation
   - Dependencies: T-010-01
4. **T-010-04**: Implement variable substitution logic (3h)
   - Type: Implementation
   - Dependencies: T-010-02
5. **T-010-05**: Write unit tests for parser (4h)
   - Type: Testing
   - Dependencies: T-010-02, T-010-03, T-010-04
6. **T-010-06**: Test with bundled theme (2h)
   - Type: Testing
   - Dependencies: S-003, T-010-05

**Definition of Done**:
- [ ] Code completed and follows standards
- [ ] Unit tests written and passing (>80% coverage)
- [ ] Parser handles malformed XML without crashing
- [ ] Documentation comments added to public methods
- [ ] Tested with es-theme-supersweet

---

### Sprint 2 (Weeks 3-4) - System View Rendering + Database Foundation

**Sprint Goal**: Render functional system carousel and establish game database
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-011: Render System Carousel
**Epic**: Core Theme Engine
**Points**: 8
**Priority**: High

**User Story**:
As a user
I want to see a carousel of game systems on the main screen
So that I can browse available gaming platforms

**Acceptance Criteria**:
- [ ] System carousel displays with theme-defined layout
- [ ] System logos/images loaded from theme
- [ ] Carousel responds to navigation (left/right will be Sprint 3)
- [ ] Only systems with ROMs are shown
- [ ] Background and text elements render per theme
- [ ] Normalized coordinates converted to pixel positions correctly

**Technical Notes**:
- Implementation approach: Based on emuelec-frontend SystemViewRenderer.java
- Components affected: app module, ui package
- Rendering: Direct Android View construction (FrameLayout + ImageView + TextView)
- Coordinate conversion: ResolutionHelper for 0-1 → pixel mapping

**Tasks**:
1. **T-011-01**: Create SystemViewRenderer class (3h)
   - Type: Implementation
   - Dependencies: S-010
2. **T-011-02**: Implement coordinate normalization (2h)
   - Type: Implementation
   - Dependencies: T-011-01
3. **T-011-03**: Implement carousel layout logic (4h)
   - Type: Implementation
   - Dependencies: T-011-01, T-011-02
4. **T-011-04**: Implement image loading with caching (3h)
   - Type: Implementation
   - Dependencies: T-011-03
5. **T-011-05**: Integrate with MainActivity (2h)
   - Type: Implementation
   - Dependencies: T-011-04
6. **T-011-06**: Visual testing on API 19 emulator (2h)
   - Type: Testing
   - Dependencies: T-011-05

**Definition of Done**:
- [ ] Carousel renders visually correctly
- [ ] No memory leaks (bitmap caching works)
- [ ] Performance: 30fps+ on target hardware
- [ ] Code reviewed
- [ ] Visual regression screenshot captured

---

### S-012: Parse Basic View Tokens
**Epic**: Core Theme Engine
**Points**: 5
**Priority**: High

**User Story**:
As a developer
I want to parse theme.xml basic game list view definitions
So that I can render text-based game lists

**Acceptance Criteria**:
- [ ] `<view name="basic">` section parsed
- [ ] `<textlist>` element tokens extracted
- [ ] Font, color, size, alignment parsed
- [ ] Selector bar styling parsed
- [ ] Help system tokens extracted

**Technical Notes**:
- Implementation approach: Extend ESThemeParser with parseBasicView()
- Components affected: theme-engine module
- Output: Add basic view fields to ESThemeTokens

**Tasks**:
1. **T-012-01**: Extend ESThemeParser for basic view (3h)
   - Type: Implementation
   - Dependencies: S-010
2. **T-012-02**: Parse textlist element (2h)
   - Type: Implementation
   - Dependencies: T-012-01
3. **T-012-03**: Parse help system element (1h)
   - Type: Implementation
   - Dependencies: T-012-01
4. **T-012-04**: Write unit tests (2h)
   - Type: Testing
   - Dependencies: T-012-02, T-012-03

**Definition of Done**:
- [ ] Basic view tokens correctly extracted
- [ ] Unit tests passing
- [ ] Tested with multiple themes
- [ ] Documentation updated

---

### S-020: Room Database Schema
**Epic**: Game Data Management
**Points**: 5
**Priority**: High

**User Story**:
As a developer
I want to define a SQLite database schema using Room
So that I can store game metadata persistently

**Acceptance Criteria**:
- [ ] Room database configured with entities: Game, Platform, PlayHistory, Favorite
- [ ] Database version 1 with migration strategy
- [ ] DAOs created for each entity
- [ ] Indexes on frequently queried fields (platform, name)
- [ ] Database instance singleton pattern
- [ ] Export schema to JSON for testing

**Technical Notes**:
- Implementation approach: Room Persistence Library
- Components affected: game-data module
- Schema design: Based on codex-rebuild db-contract.md
- Tables: games (id, name, path, platform, image, desc, developer, publisher, genre, players, releasedate, rating, playcount, lastplayed), platforms (id, name, fullname, path), favorites (game_id), play_history (game_id, timestamp)

**Tasks**:
1. **T-020-01**: Add Room dependencies (1h)
   - Type: Implementation
   - Dependencies: S-001
2. **T-020-02**: Define Game entity (2h)
   - Type: Implementation
   - Dependencies: T-020-01
3. **T-020-03**: Define Platform entity (1h)
   - Type: Implementation
   - Dependencies: T-020-01
4. **T-020-04**: Define Favorite and PlayHistory entities (1h)
   - Type: Implementation
   - Dependencies: T-020-01
5. **T-020-05**: Create DAOs (2h)
   - Type: Implementation
   - Dependencies: T-020-02, T-020-03, T-020-04
6. **T-020-06**: Create database class (1h)
   - Type: Implementation
   - Dependencies: T-020-05
7. **T-020-07**: Write database tests (2h)
   - Type: Testing
   - Dependencies: T-020-06

**Definition of Done**:
- [ ] Database schema validated
- [ ] Room compiler generates code without warnings
- [ ] Unit tests for CRUD operations passing
- [ ] Schema exported for version control
- [ ] Migration strategy documented

---

### S-024: Storage Permission Helper
**Epic**: Game Data Management
**Points**: 3
**Priority**: High

**User Story**:
As a user
I want the app to request storage permissions appropriately
So that it can access my ROM files on different Android versions

**Acceptance Criteria**:
- [ ] Runtime permission request for READ_EXTERNAL_STORAGE (API 23+)
- [ ] MANAGE_EXTERNAL_STORAGE request for API 30+ (optional, fallback to SAF)
- [ ] Permission status checking utility
- [ ] User-friendly permission rationale dialog
- [ ] Handles permission denial gracefully

**Technical Notes**:
- Implementation approach: Wrapper class for permission handling
- Components affected: app module, util package
- API level handling: Different strategies for API 19-22, 23-29, 30+

**Tasks**:
1. **T-024-01**: Create StoragePermissionHelper class (2h)
   - Type: Implementation
   - Dependencies: S-001
2. **T-024-02**: Implement permission request flow (3h)
   - Type: Implementation
   - Dependencies: T-024-01
3. **T-024-03**: Add permission rationale UI (2h)
   - Type: Implementation
   - Dependencies: T-024-02
4. **T-024-04**: Test on API 19, 23, 29, 30 (2h)
   - Type: Testing
   - Dependencies: T-024-03

**Definition of Done**:
- [ ] Permissions requested correctly on all API levels
- [ ] No crashes on permission denial
- [ ] User-friendly messages displayed
- [ ] Tested on multiple Android versions
- [ ] Documentation includes permission flow

---

### Sprint 3 (Weeks 5-6) - Game List Rendering + D-Pad Navigation

**Sprint Goal**: Display game lists and enable gamepad navigation
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-021: Parse gamelist.xml
**Epic**: Game Data Management
**Points**: 8
**Priority**: High

**User Story**:
As a developer
I want to parse gamelist.xml files
So that I can import game metadata into the database

**Acceptance Criteria**:
- [ ] Parser extracts all standard fields (name, path, image, desc, developer, publisher, genre, players, releasedate, rating)
- [ ] Handles missing optional fields gracefully
- [ ] Resolves relative paths to absolute paths
- [ ] Generates unique keyid with duplicate counter
- [ ] Handles Windows path format (C:/ and backslashes)
- [ ] Character encoding detection (UTF-8 fallback)

**Technical Notes**:
- Implementation approach: Based on codex-rebuild EmuElecGamelistParser.java
- Components affected: game-data module
- XML parsing: DocumentBuilderFactory
- Output: List<GameRecord> for database insertion

**Tasks**:
1. **T-021-01**: Create EmuElecGamelistParser class (3h)
   - Type: Implementation
   - Dependencies: S-020
2. **T-021-02**: Implement XML parsing logic (4h)
   - Type: Implementation
   - Dependencies: T-021-01
3. **T-021-03**: Implement path resolution (2h)
   - Type: Implementation
   - Dependencies: T-021-02
4. **T-021-04**: Implement keyid generation with duplicates (2h)
   - Type: Implementation
   - Dependencies: T-021-02
5. **T-021-05**: Write comprehensive parser tests (5h)
   - Type: Testing
   - Dependencies: T-021-04
6. **T-021-06**: Test with real gamelist.xml files (2h)
   - Type: Testing
   - Dependencies: T-021-05

**Definition of Done**:
- [ ] Parser handles all edge cases tested
- [ ] Unit tests covering missing tags, duplicates, encoding issues
- [ ] Performance: Parse 1000-game list in <500ms
- [ ] Code reviewed
- [ ] Documentation with example usage

---

### S-013: Render Basic Game List View with RecyclerView
**Epic**: Core Theme Engine
**Points**: 8
**Priority**: High

**User Story**:
As a user
I want to see a list of games when I select a system
So that I can browse and choose a game to play

**Acceptance Criteria**:
- [ ] Game list displays with RecyclerView for performance
- [ ] Theme styling applied (fonts, colors, alignment)
- [ ] Game names and metadata shown
- [ ] Selector bar highlights selected game
- [ ] List scrolls smoothly (30fps+)
- [ ] Handles empty game list gracefully

**Technical Notes**:
- Implementation approach: RecyclerView with custom adapter
- Components affected: app module, ui package
- Optimization: ViewHolder pattern, async image loading
- Data source: Room database queries

**Tasks**:
1. **T-013-01**: Create GameListAdapter with ViewHolder (3h)
   - Type: Implementation
   - Dependencies: S-012, S-020
2. **T-013-02**: Create BasicViewRenderer class (3h)
   - Type: Implementation
   - Dependencies: T-013-01
3. **T-013-03**: Implement theme styling application (2h)
   - Type: Implementation
   - Dependencies: T-013-02
4. **T-013-04**: Implement selector bar (2h)
   - Type: Implementation
   - Dependencies: T-013-02
5. **T-013-05**: Integrate with database queries (2h)
   - Type: Implementation
   - Dependencies: T-013-04, S-020
6. **T-013-06**: Performance testing (2h)
   - Type: Testing
   - Dependencies: T-013-05

**Definition of Done**:
- [ ] Game list renders correctly
- [ ] Smooth scrolling on target hardware
- [ ] Memory usage acceptable (<50MB)
- [ ] Visual regression test passed
- [ ] Code reviewed

---

### S-030: D-Pad Navigation for System View
**Epic**: Input & Navigation
**Points**: 5
**Priority**: High

**User Story**:
As a user
I want to navigate between systems using D-pad left/right
So that I can select a gaming platform with my gamepad

**Acceptance Criteria**:
- [ ] D-pad left/right moves between systems
- [ ] Selected system visually highlighted
- [ ] Smooth transition animations
- [ ] Wraps around at list ends (last→first, first→last)
- [ ] A button enters selected system (shows game list)
- [ ] B button does nothing on system view (already at top level)

**Technical Notes**:
- Implementation approach: Override dispatchKeyEvent() in MainActivity
- Components affected: app module, MainActivity
- Key codes: KEYCODE_DPAD_LEFT, KEYCODE_DPAD_RIGHT, KEYCODE_BUTTON_A, KEYCODE_BUTTON_B

**Tasks**:
1. **T-030-01**: Implement dispatchKeyEvent override (2h)
   - Type: Implementation
   - Dependencies: S-011
2. **T-030-02**: Implement system selection logic (2h)
   - Type: Implementation
   - Dependencies: T-030-01
3. **T-030-03**: Add transition animations (2h)
   - Type: Implementation
   - Dependencies: T-030-02
4. **T-030-04**: Test with physical gamepad (2h)
   - Type: Testing
   - Dependencies: T-030-03

**Definition of Done**:
- [ ] Navigation responsive (<50ms latency)
- [ ] Animations smooth
- [ ] Tested with Xbox/PS4 gamepad
- [ ] Edge cases handled (empty systems)
- [ ] Code reviewed

---

### Sprint 4 (Weeks 7-8) - ROM Scanner + RetroArch Launch = FIRST PLAYABLE

**Sprint Goal**: Achieve first playable milestone - scan ROMs and launch games
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-022: ROM Scanner with Storage Priority
**Epic**: Game Data Management
**Points**: 8
**Priority**: High

**User Story**:
As a user
I want the app to automatically discover my ROM files
So that I don't have to manually import games

**Acceptance Criteria**:
- [ ] Scans storage paths in priority order: TF card, external storage, sdcard, EmuELEC
- [ ] Discovers gamelist.xml files recursively
- [ ] Imports game metadata into database
- [ ] Scans on first launch and daily thereafter
- [ ] Shows scan progress indicator
- [ ] Handles scan failures gracefully

**Technical Notes**:
- Implementation approach: Based on codex-rebuild EmuElecImportService + DailyImportPolicy
- Components affected: game-data module
- Storage paths: /storage/{volume-id}/roms, /storage/emulated/0/roms, /sdcard/roms, /storage/emulated/0/EmuELEC/roms
- Scan strategy: Breadth-first directory traversal

**Tasks**:
1. **T-022-01**: Create EmuElecImportService class (3h)
   - Type: Implementation
   - Dependencies: S-020, S-021, S-024
2. **T-022-02**: Implement storage path detection (3h)
   - Type: Implementation
   - Dependencies: T-022-01
3. **T-022-03**: Implement recursive gamelist.xml discovery (3h)
   - Type: Implementation
   - Dependencies: T-022-02
4. **T-022-04**: Implement database import logic (2h)
   - Type: Implementation
   - Dependencies: T-022-03, S-021
5. **T-022-05**: Create DailyImportPolicy (2h)
   - Type: Implementation
   - Dependencies: T-022-04
6. **T-022-06**: Add progress UI (2h)
   - Type: Implementation
   - Dependencies: T-022-05
7. **T-022-07**: Test with real ROM directory structure (3h)
   - Type: Testing
   - Dependencies: T-022-06

**Definition of Done**:
- [ ] Scanner discovers ROMs on all storage types
- [ ] Import completes successfully
- [ ] Database populated with games
- [ ] No crashes on missing directories
- [ ] Performance: Import 5000 games in <10 seconds
- [ ] Code reviewed

---

### S-031: D-Pad Navigation for Game List
**Epic**: Input & Navigation
**Points**: 5
**Priority**: High

**User Story**:
As a user
I want to navigate game lists with D-pad up/down
So that I can select a game to launch

**Acceptance Criteria**:
- [ ] D-pad up/down moves through game list
- [ ] Long press accelerates scrolling
- [ ] A button launches selected game
- [ ] B button returns to system view
- [ ] Smooth scrolling animation
- [ ] Selected game always visible (auto-scroll)

**Technical Notes**:
- Implementation approach: RecyclerView focus handling + key event override
- Components affected: app module, GameListActivity
- Key codes: KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN, KEYCODE_BUTTON_A, KEYCODE_BUTTON_B

**Tasks**:
1. **T-031-01**: Implement game list key event handling (2h)
   - Type: Implementation
   - Dependencies: S-013
2. **T-031-02**: Implement long-press acceleration (2h)
   - Type: Implementation
   - Dependencies: T-031-01
3. **T-031-03**: Implement auto-scroll on navigation (2h)
   - Type: Implementation
   - Dependencies: T-031-02
4. **T-031-04**: Test with large game lists (1000+ games) (2h)
   - Type: Testing
   - Dependencies: T-031-03

**Definition of Done**:
- [ ] Navigation smooth and responsive
- [ ] Acceleration feels natural
- [ ] Tested with gamepad
- [ ] No lag with large lists
- [ ] Code reviewed

---

### S-040: RetroArch Launcher with Intent + appendconfig
**Epic**: Emulator Integration
**Points**: 8
**Priority**: High

**User Story**:
As a user
I want to launch games through RetroArch
So that I can play games using emulator cores

**Acceptance Criteria**:
- [ ] Launches RetroArch with correct ROM path
- [ ] Passes core parameter for system
- [ ] Uses --appendconfig to inject custom settings
- [ ] Detects if RetroArch is not installed
- [ ] Returns to frontend after game exit
- [ ] Handles launch errors with user-friendly messages

**Technical Notes**:
- Implementation approach: Intent-based launch with command-line arguments
- Components affected: emulator-bridge module
- Launch mechanism: Activity.startActivityForResult() or command-line via Runtime.exec()
- RetroArch package: com.retroarch
- Config injection: Create temp .cfg file, pass via --appendconfig

**Tasks**:
1. **T-040-01**: Create RetroArchLauncher class (3h)
   - Type: Implementation
   - Dependencies: S-001
2. **T-040-02**: Implement Intent launch logic (3h)
   - Type: Implementation
   - Dependencies: T-040-01
3. **T-040-03**: Implement appendconfig generation (3h)
   - Type: Implementation
   - Dependencies: T-040-02
4. **T-040-04**: Implement error detection and handling (2h)
   - Type: Implementation
   - Dependencies: T-040-03
5. **T-040-05**: Test with real RetroArch installation (3h)
   - Type: Testing
   - Dependencies: T-040-04
6. **T-040-06**: Test return-to-frontend flow (2h)
   - Type: Testing
   - Dependencies: T-040-05

**Definition of Done**:
- [ ] Games launch successfully in RetroArch
- [ ] Custom config applied
- [ ] Returns to frontend correctly
- [ ] Error messages clear and actionable
- [ ] Tested with multiple cores (NES, SNES, GBA)
- [ ] Code reviewed

---

### Sprint 5 (Weeks 9-10) - ES-DE Theme Support

**Sprint Goal**: Add support for ES-DE theme features (colors.xml, aspect-ratio)
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-050: Parse colors.xml
**Epic**: Core Theme Engine
**Points**: 5
**Priority**: Medium

**User Story**:
As a developer
I want to parse colors.xml from ES-DE themes
So that users can switch color schemes

**Acceptance Criteria**:
- [ ] colors.xml file detected and loaded
- [ ] `<colorScheme name="...">` sections parsed
- [ ] Variables from selected scheme override base variables
- [ ] Multiple schemes available for selection
- [ ] Fallback to default if colors.xml missing

**Technical Notes**:
- Implementation approach: Extend ThemeLoader with parseColorScheme()
- Components affected: theme-engine module
- File location: theme root / colors.xml

**Tasks**:
1. **T-050-01**: Create ColorSchemeParser (3h)
   - Type: Implementation
   - Dependencies: S-010
2. **T-050-02**: Integrate with ThemeLoader (2h)
   - Type: Implementation
   - Dependencies: T-050-01
3. **T-050-03**: Add scheme selection logic (2h)
   - Type: Implementation
   - Dependencies: T-050-02
4. **T-050-04**: Write unit tests (2h)
   - Type: Testing
   - Dependencies: T-050-03

**Definition of Done**:
- [ ] Color schemes parsed correctly
- [ ] Scheme switching works
- [ ] Unit tests passing
- [ ] Tested with Alekfull theme
- [ ] Documentation updated

---

### S-051: Parse aspect-ratio XML
**Epic**: Core Theme Engine
**Points**: 5
**Priority**: Medium

**User Story**:
As a developer
I want to parse aspect-ratio-specific XML files
So that themes render correctly on different screen ratios

**Acceptance Criteria**:
- [ ] aspect-ratio-{ratio}.xml files detected (e.g., aspect-ratio-16-9.xml)
- [ ] Screen aspect ratio auto-detected
- [ ] Aspect-specific overrides applied to base theme
- [ ] Fallback to base theme if aspect file missing
- [ ] Common ratios supported: 4-3, 16-9, 16-10, 21-9

**Technical Notes**:
- Implementation approach: Multi-file theme loading
- Components affected: theme-engine module
- Detection: DisplayMetrics for screen dimensions

**Tasks**:
1. **T-051-01**: Implement aspect ratio detection (2h)
   - Type: Implementation
   - Dependencies: S-010
2. **T-051-02**: Implement aspect file loader (3h)
   - Type: Implementation
   - Dependencies: T-051-01
3. **T-051-03**: Implement override merging (2h)
   - Type: Implementation
   - Dependencies: T-051-02
4. **T-051-04**: Write unit tests (2h)
   - Type: Testing
   - Dependencies: T-051-03

**Definition of Done**:
- [ ] Aspect-specific themes load correctly
- [ ] Tested on 16:9 and 4:3 displays
- [ ] Unit tests passing
- [ ] Documentation updated

---

### S-052: Nested Variable Resolution 8-Depth
**Epic**: Core Theme Engine
**Points**: 3
**Priority**: Medium

**User Story**:
As a developer
I want to support nested variable substitution up to 8 levels deep
So that complex ES-DE themes render correctly

**Acceptance Criteria**:
- [ ] Variables can reference other variables (e.g., ${color} = ${baseColor})
- [ ] Resolution iterates up to 8 times
- [ ] Circular references detected and handled
- [ ] Unresolved variables left as-is or logged as warning
- [ ] Performance: Resolution completes in <10ms

**Technical Notes**:
- Implementation approach: Iterative string replacement with depth limit
- Components affected: theme-engine module, ESThemeParser
- Algorithm: Loop up to 8 times, check for changes each iteration

**Tasks**:
1. **T-052-01**: Implement nested resolution algorithm (3h)
   - Type: Implementation
   - Dependencies: S-010, S-050, S-051
2. **T-052-02**: Add circular reference detection (2h)
   - Type: Implementation
   - Dependencies: T-052-01
3. **T-052-03**: Write comprehensive tests (2h)
   - Type: Testing
   - Dependencies: T-052-02

**Definition of Done**:
- [ ] Nested variables resolve correctly
- [ ] Circular references don't cause infinite loop
- [ ] Unit tests with 8-level nesting passing
- [ ] Performance acceptable
- [ ] Code reviewed

---

### S-053: Unified Dual Parser with ThemeFormatDetector
**Epic**: Core Theme Engine
**Points**: 8
**Priority**: Medium

**User Story**:
As a developer
I want to automatically detect theme format (EmuELEC vs ES-DE)
So that the app works with both theme types

**Acceptance Criteria**:
- [ ] ThemeFormatDetector identifies theme version (EmuELEC formatVersion 4-7 vs ES-DE)
- [ ] Appropriate parser invoked based on detection
- [ ] Unified ThemeTokens output from both parsers
- [ ] Fallback to legacy parser if detection fails
- [ ] Detection based on formatVersion attribute and file structure

**Technical Notes**:
- Implementation approach: Factory pattern with format detection
- Components affected: theme-engine module
- Detection criteria: Check formatVersion, presence of colors.xml, aspect-ratio files

**Tasks**:
1. **T-053-01**: Create ThemeFormatDetector (2h)
   - Type: Implementation
   - Dependencies: S-010
2. **T-053-02**: Create unified ThemeLoader factory (3h)
   - Type: Implementation
   - Dependencies: T-053-01, S-050, S-051, S-052
3. **T-053-03**: Unify ESThemeTokens structure (3h)
   - Type: Implementation
   - Dependencies: T-053-02
4. **T-053-04**: Write integration tests (4h)
   - Type: Testing
   - Dependencies: T-053-03
5. **T-053-05**: Test with EmuELEC and ES-DE themes (2h)
   - Type: Testing
   - Dependencies: T-053-04

**Definition of Done**:
- [ ] Both theme types load successfully
- [ ] Output tokens consistent
- [ ] Integration tests passing
- [ ] Tested with Carbon (EmuELEC) and Alekfull (ES-DE)
- [ ] Code reviewed

---

### Sprint 6 (Weeks 11-12) - Advanced Views + Standalone Emulators

**Sprint Goal**: Implement detailed/grid views and standalone emulator launchers
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-060: Detailed View Renderer
**Epic**: Core Theme Engine
**Points**: 8
**Priority**: Medium

**User Story**:
As a user
I want to see detailed game information (cover, description, metadata)
So that I can learn about games before playing

**Acceptance Criteria**:
- [ ] Detailed view displays game cover image
- [ ] Shows game description, developer, publisher, release date, rating
- [ ] Theme styling applied (fonts, colors, layout)
- [ ] Image loaded asynchronously without blocking UI
- [ ] Graceful fallback for missing images/metadata
- [ ] Smooth transition from basic to detailed view

**Technical Notes**:
- Implementation approach: Custom layout based on theme tokens
- Components affected: app module, ui package
- Image loading: Async with placeholder

**Tasks**:
1. **T-060-01**: Parse detailed view tokens (3h)
   - Type: Implementation
   - Dependencies: S-053
2. **T-060-02**: Create DetailedViewRenderer class (3h)
   - Type: Implementation
   - Dependencies: T-060-01
3. **T-060-03**: Implement layout rendering (3h)
   - Type: Implementation
   - Dependencies: T-060-02
4. **T-060-04**: Implement async image loading (2h)
   - Type: Implementation
   - Dependencies: T-060-03
5. **T-060-05**: Visual testing (2h)
   - Type: Testing
   - Dependencies: T-060-04

**Definition of Done**:
- [ ] Detailed view renders correctly
- [ ] Image loading doesn't block UI
- [ ] Tested with multiple themes
- [ ] Visual regression test passed
- [ ] Code reviewed

---

### S-062: Glide Integration RGB_565
**Epic**: Input & Navigation
**Points**: 5
**Priority**: Medium

**User Story**:
As a developer
I want to use Glide for image loading with RGB_565 format
So that memory usage is optimized for low-end devices

**Acceptance Criteria**:
- [ ] Glide library integrated (v4.x)
- [ ] Default bitmap format set to RGB_565
- [ ] Disk cache enabled
- [ ] Memory cache sized appropriately (20-30MB)
- [ ] Placeholder and error images configured
- [ ] Thumbnail downsampling enabled

**Technical Notes**:
- Implementation approach: GlideModule configuration
- Components affected: app module
- Memory optimization: RGB_565 uses 50% less memory than ARGB_8888
- Disk cache: 100MB limit

**Tasks**:
1. **T-062-01**: Add Glide dependencies (1h)
   - Type: Implementation
   - Dependencies: S-001
2. **T-062-02**: Create GlideModule configuration (2h)
   - Type: Implementation
   - Dependencies: T-062-01
3. **T-062-03**: Replace custom image loading with Glide (3h)
   - Type: Implementation
   - Dependencies: T-062-02, S-011, S-013, S-060
4. **T-062-04**: Test memory usage (2h)
   - Type: Testing
   - Dependencies: T-062-03

**Definition of Done**:
- [ ] Glide integrated successfully
- [ ] Memory usage reduced vs. custom loader
- [ ] Image loading smooth
- [ ] Cache working correctly
- [ ] Code reviewed

---

### S-080: Standalone Emulator Launchers (PPSSPP/Mupen64/Flycast)
**Epic**: Emulator Integration
**Points**: 5
**Priority**: Medium

**User Story**:
As a user
I want to launch PSP, N64, and Dreamcast games through standalone emulators
So that I can play games that don't work well in RetroArch

**Acceptance Criteria**:
- [ ] PPSSPP launcher for PSP games
- [ ] Mupen64Plus launcher for N64 games
- [ ] Flycast launcher for Dreamcast games
- [ ] Detects if emulator is installed
- [ ] Shows install prompt if missing
- [ ] Returns to frontend after game exit

**Technical Notes**:
- Implementation approach: Intent-based launch with emulator-specific parameters
- Components affected: emulator-bridge module
- Package names: org.ppsspp.ppsspp, paulscode.android.mupen64plus, com.reicast.emulator

**Tasks**:
1. **T-080-01**: Create PPSSPPLauncher (2h)
   - Type: Implementation
   - Dependencies: S-040
2. **T-080-02**: Create Mupen64Launcher (2h)
   - Type: Implementation
   - Dependencies: S-040
3. **T-080-03**: Create FlycastLauncher (2h)
   - Type: Implementation
   - Dependencies: S-040
4. **T-080-04**: Create EmulatorDetector utility (2h)
   - Type: Implementation
   - Dependencies: T-080-01, T-080-02, T-080-03
5. **T-080-05**: Test with real emulators (2h)
   - Type: Testing
   - Dependencies: T-080-04

**Definition of Done**:
- [ ] All three emulators launch successfully
- [ ] Missing emulator detection works
- [ ] Returns to frontend correctly
- [ ] Tested on real device
- [ ] Code reviewed

---

### S-032: StartSelectComboDetector
**Epic**: Input & Navigation
**Points**: 3
**Priority**: Medium

**User Story**:
As a developer
I want to detect Start+Select button combo
So that I can trigger special functions (settings, in-game menu)

**Acceptance Criteria**:
- [ ] Detects simultaneous Start+Select press
- [ ] Configurable hold duration (default 500ms)
- [ ] Triggers callback when detected
- [ ] Works with different gamepad types
- [ ] Doesn't interfere with normal button handling

**Technical Notes**:
- Implementation approach: Track button states in dispatchKeyEvent
- Components affected: app module, util package
- Key codes: KEYCODE_BUTTON_START, KEYCODE_BUTTON_SELECT

**Tasks**:
1. **T-032-01**: Create StartSelectComboDetector class (2h)
   - Type: Implementation
   - Dependencies: S-030, S-031
2. **T-032-02**: Implement combo detection logic (2h)
   - Type: Implementation
   - Dependencies: T-032-01
3. **T-032-03**: Integrate with MainActivity (1h)
   - Type: Implementation
   - Dependencies: T-032-02
4. **T-032-04**: Test with gamepad (1h)
   - Type: Testing
   - Dependencies: T-032-03

**Definition of Done**:
- [ ] Combo detected reliably
- [ ] Tested with Xbox/PS4 gamepad
- [ ] No false positives
- [ ] Code reviewed

---

### Sprint 7 (Weeks 13-14) - Grid View + Favorites + History

**Sprint Goal**: Implement grid view and user collection features
**Planned Velocity**: 22 points

#### Committed Stories:

---

### S-061: Grid View Renderer
**Epic**: Core Theme Engine
**Points**: 8
**Priority**: Medium

**User Story**:
As a user
I want to view games in a grid layout with cover art
So that I can browse visually

**Acceptance Criteria**:
- [ ] Grid view displays games in configurable columns
- [ ] Game covers shown as tiles
- [ ] Theme styling applied (tile size, spacing, margins)
- [ ] D-pad navigation (up/down/left/right)
- [ ] Smooth scrolling
- [ ] Selected tile highlighted

**Technical Notes**:
- Implementation approach: GridLayoutManager with RecyclerView
- Components affected: app module, ui package
- Image loading: Glide with thumbnail downsampling

**Tasks**:
1. **T-061-01**: Parse grid view tokens (3h)
   - Type: Implementation
   - Dependencies: S-053
2. **T-061-02**: Create GridViewRenderer class (3h)
   - Type: Implementation
   - Dependencies: T-061-01
3. **T-061-03**: Implement grid layout logic (3h)
   - Type: Implementation
   - Dependencies: T-061-02
4. **T-061-04**: Implement grid navigation (3h)
   - Type: Implementation
   - Dependencies: T-061-03
5. **T-061-05**: Visual testing (2h)
   - Type: Testing
   - Dependencies: T-061-04

**Definition of Done**:
- [ ] Grid view renders correctly
- [ ] Navigation smooth
- [ ] Tested with multiple themes
- [ ] Performance acceptable
- [ ] Code reviewed

---

### S-070: Favorites System
**Epic**: Game Data Management
**Points**: 5
**Priority**: Medium

**User Story**:
As a user
I want to mark games as favorites
So that I can quickly access my preferred games

**Acceptance Criteria**:
- [ ] Long-press (or Y button) toggles favorite status
- [ ] Favorite icon shown on game list
- [ ] "Favorites" virtual platform in system view
- [ ] Favorites list shows all favorited games across systems
- [ ] Favorite status persisted in database
- [ ] Remove from favorites in favorites list

**Technical Notes**:
- Implementation approach: Add favorite column to games table
- Components affected: app module, game-data module
- Virtual platform: Special platform entry with query for favorite=1

**Tasks**:
1. **T-070-01**: Add favorite column to database (1h)
   - Type: Implementation
   - Dependencies: S-020
2. **T-070-02**: Implement toggle favorite logic (2h)
   - Type: Implementation
   - Dependencies: T-070-01
3. **T-070-03**: Create Favorites virtual platform (2h)
   - Type: Implementation
   - Dependencies: T-070-02
4. **T-070-04**: Add favorite icon to UI (2h)
   - Type: Implementation
   - Dependencies: T-070-03
5. **T-070-05**: Test favorite persistence (1h)
   - Type: Testing
   - Dependencies: T-070-04

**Definition of Done**:
- [ ] Favorite toggling works
- [ ] Favorites list populated correctly
- [ ] Data persists across app restarts
- [ ] UI feedback clear
- [ ] Code reviewed

---

### S-071: Play History Tracking
**Epic**: Game Data Management
**Points**: 3
**Priority**: Medium

**User Story**:
As a user
I want to see my recently played games
So that I can quickly resume gaming sessions

**Acceptance Criteria**:
- [ ] Play history recorded on game launch
- [ ] "Recent" virtual platform in system view
- [ ] Recent list shows last 50 played games
- [ ] Sorted by most recent first
- [ ] Shows last played timestamp
- [ ] Play count tracked

**Technical Notes**:
- Implementation approach: Update lastplayed and playcount on game launch
- Components affected: app module, game-data module
- Virtual platform: Query for lastplayed IS NOT NULL ORDER BY lastplayed DESC LIMIT 50

**Tasks**:
1. **T-071-01**: Add lastplayed and playcount columns (1h)
   - Type: Implementation
   - Dependencies: S-020
2. **T-071-02**: Update history on game launch (2h)
   - Type: Implementation
   - Dependencies: T-071-01, S-040
3. **T-071-03**: Create Recent virtual platform (2h)
   - Type: Implementation
   - Dependencies: T-071-02
4. **T-071-04**: Test history tracking (1h)
   - Type: Testing
   - Dependencies: T-071-03

**Definition of Done**:
- [ ] History tracked correctly
- [ ] Recent list updates on launch
- [ ] Data persists across restarts
- [ ] Tested with multiple launches
- [ ] Code reviewed

---

### S-041: System-to-Core Mapping
**Epic**: Emulator Integration
**Points**: 3
**Priority**: Medium

**User Story**:
As a developer
I want to maintain a mapping of game systems to RetroArch cores
So that games launch with the correct emulator

**Acceptance Criteria**:
- [ ] Hardcoded default mapping (e.g., nes→nestopia_libretro, snes→snes9x_libretro)
- [ ] Mapping covers common systems (NES, SNES, GB, GBA, GBC, MD, SMS, etc.)
- [ ] User can override default core per system
- [ ] Overrides persisted in SharedPreferences
- [ ] Fallback to auto-detect if core not in mapping

**Technical Notes**:
- Implementation approach: Map<String, String> with SharedPreferences overlay
- Components affected: emulator-bridge module
- Default cores: Based on RetroArch buildbot core list

**Tasks**:
1. **T-041-01**: Create SystemCoreMapper class (2h)
   - Type: Implementation
   - Dependencies: S-040
2. **T-041-02**: Define default core mappings (2h)
   - Type: Implementation
   - Dependencies: T-041-01
3. **T-041-03**: Implement override persistence (2h)
   - Type: Implementation
   - Dependencies: T-041-02
4. **T-041-04**: Write unit tests (1h)
   - Type: Testing
   - Dependencies: T-041-03

**Definition of Done**:
- [ ] Default mappings comprehensive
- [ ] Overrides work correctly
- [ ] Unit tests passing
- [ ] Documentation with core list
- [ ] Code reviewed

---

### S-081: Per-System Emulator Settings
**Epic**: Emulator Integration
**Points**: 3
**Priority**: Medium

**User Story**:
As a user
I want to configure emulator settings per system
So that I can optimize performance for each platform

**Acceptance Criteria**:
- [ ] Settings UI for each system
- [ ] Options: core override, video driver, audio latency, save path
- [ ] Settings persisted per system
- [ ] Applied on game launch via appendconfig
- [ ] Defaults can be restored

**Technical Notes**:
- Implementation approach: SharedPreferences with system prefix
- Components affected: app module, emulator-bridge module
- Config generation: Create system-specific .cfg file

**Tasks**:
1. **T-081-01**: Create per-system settings data model (2h)
   - Type: Implementation
   - Dependencies: S-040, S-041
2. **T-081-02**: Implement settings persistence (2h)
   - Type: Implementation
   - Dependencies: T-081-01
3. **T-081-03**: Integrate with appendconfig generation (2h)
   - Type: Implementation
   - Dependencies: T-081-02
4. **T-081-04**: Test with different settings (1h)
   - Type: Testing
   - Dependencies: T-081-03

**Definition of Done**:
- [ ] Settings applied correctly
- [ ] Persists across restarts
- [ ] Settings UI functional (Sprint 8)
- [ ] Tested with multiple systems
- [ ] Code reviewed

---

### Sprint 8 (Weeks 15-16) - Search + Settings + Theme Management

**Sprint Goal**: Implement search, settings UI, and theme management
**Planned Velocity**: 20 points

#### Committed Stories:

---

### S-072: Cross-System Search with Virtual Keyboard
**Epic**: Game Data Management
**Points**: 8
**Priority**: Medium

**User Story**:
As a user
I want to search for games across all systems
So that I can quickly find a specific game

**Acceptance Criteria**:
- [ ] Search UI with virtual keyboard for gamepad input
- [ ] Searches across all game names (fuzzy matching)
- [ ] Results show game name + system
- [ ] Can launch game from search results
- [ ] Search history (last 10 searches)
- [ ] Clear search functionality

**Technical Notes**:
- Implementation approach: Custom virtual keyboard for D-pad input
- Components affected: app module, ui package
- Search: SQL LIKE query with % wildcards
- Virtual keyboard: Grid layout with character selection

**Tasks**:
1. **T-072-01**: Create virtual keyboard layout (3h)
   - Type: Implementation
   - Dependencies: None
2. **T-072-02**: Implement keyboard navigation (3h)
   - Type: Implementation
   - Dependencies: T-072-01
3. **T-072-03**: Implement search query logic (2h)
   - Type: Implementation
   - Dependencies: S-020
4. **T-072-04**: Create search results UI (3h)
   - Type: Implementation
   - Dependencies: T-072-03
5. **T-072-05**: Implement search history (2h)
   - Type: Implementation
   - Dependencies: T-072-04
6. **T-072-06**: Test search functionality (2h)
   - Type: Testing
   - Dependencies: T-072-05

**Definition of Done**:
- [ ] Search finds games correctly
- [ ] Virtual keyboard usable with gamepad
- [ ] Search results navigable
- [ ] History persists
- [ ] Code reviewed

---

### S-090: Settings Fragment + Theme Switcher
**Epic**: Settings & Customization
**Points**: 5
**Priority**: Medium

**User Story**:
As a user
I want to access app settings and switch themes
So that I can customize the app appearance

**Acceptance Criteria**:
- [ ] Settings accessible via Start+Select combo
- [ ] Theme list shows available themes
- [ ] Theme preview (optional)
- [ ] Theme switch takes effect immediately
- [ ] Settings organized in categories (Theme, Emulator, General)
- [ ] Back button returns to previous view

**Technical Notes**:
- Implementation approach: PreferenceFragment or custom settings UI
- Components affected: app module, ui package
- Theme discovery: Scan theme directories for theme.xml

**Tasks**:
1. **T-090-01**: Create SettingsActivity (2h)
   - Type: Implementation
   - Dependencies: S-032
2. **T-090-02**: Implement theme directory scanner (2h)
   - Type: Implementation
   - Dependencies: S-053
3. **T-090-03**: Create theme switcher UI (3h)
   - Type: Implementation
   - Dependencies: T-090-02
4. **T-090-04**: Implement theme reload logic (2h)
   - Type: Implementation
   - Dependencies: T-090-03
5. **T-090-05**: Test theme switching (1h)
   - Type: Testing
   - Dependencies: T-090-04

**Definition of Done**:
- [ ] Settings accessible
- [ ] Theme switching works
- [ ] UI reloads correctly
- [ ] Tested with multiple themes
- [ ] Code reviewed

---

### S-091: Color Scheme + Font Size Settings
**Epic**: Settings & Customization
**Points**: 5
**Priority**: Medium

**User Story**:
As a user
I want to change color schemes and font sizes
So that I can adjust readability and aesthetics

**Acceptance Criteria**:
- [ ] Color scheme dropdown (based on colors.xml)
- [ ] Font size options (small, medium, large)
- [ ] Preview of changes before applying
- [ ] Changes take effect immediately
- [ ] Settings persisted

**Technical Notes**:
- Implementation approach: Settings UI with live preview
- Components affected: app module, theme-engine module
- Settings storage: SharedPreferences

**Tasks**:
1. **T-091-01**: Add color scheme selection UI (2h)
   - Type: Implementation
   - Dependencies: S-050, S-090
2. **T-091-02**: Add font size selection UI (2h)
   - Type: Implementation
   - Dependencies: S-090
3. **T-091-03**: Implement live preview (2h)
   - Type: Implementation
   - Dependencies: T-091-01, T-091-02
4. **T-091-04**: Test setting changes (2h)
   - Type: Testing
   - Dependencies: T-091-03

**Definition of Done**:
- [ ] Color schemes switchable
- [ ] Font sizes adjustable
- [ ] Preview works correctly
- [ ] Settings persist
- [ ] Code reviewed

---

### S-042: Launch Error Handling
**Epic**: Emulator Integration
**Points**: 2
**Priority**: High

**User Story**:
As a user
I want to see clear error messages when game launch fails
So that I know what went wrong and how to fix it

**Acceptance Criteria**:
- [ ] Detects emulator not installed
- [ ] Detects ROM file not found
- [ ] Detects core not available (RetroArch)
- [ ] Shows user-friendly error dialog with actionable steps
- [ ] Logs errors for debugging
- [ ] Doesn't crash on launch failure

**Technical Notes**:
- Implementation approach: Try-catch with specific error types
- Components affected: emulator-bridge module
- Error types: EMULATOR_NOT_FOUND, ROM_NOT_FOUND, CORE_NOT_FOUND, PERMISSION_DENIED, UNKNOWN

**Tasks**:
1. **T-042-01**: Define error types (1h)
   - Type: Implementation
   - Dependencies: S-040, S-080
2. **T-042-02**: Implement error detection (2h)
   - Type: Implementation
   - Dependencies: T-042-01
3. **T-042-03**: Create error dialog UI (2h)
   - Type: Implementation
   - Dependencies: T-042-02
4. **T-042-04**: Test error scenarios (2h)
   - Type: Testing
   - Dependencies: T-042-03

**Definition of Done**:
- [ ] All error types handled
- [ ] Error messages clear
- [ ] No crashes on errors
- [ ] Tested with missing emulators/ROMs
- [ ] Code reviewed

---

### Sprint 9 (Weeks 17-18) - In-Game Menu Core

**Sprint Goal**: Implement RetroArch custom in-game menu foundation
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-100: RetroArchCommander UDP Interface
**Epic**: Custom In-Game Menu
**Points**: 8
**Priority**: High

**User Story**:
As a developer
I want to communicate with RetroArch via UDP network commands
So that I can control save states, speed, and other functions

**Acceptance Criteria**:
- [ ] UDP socket connection to localhost:55355 (RetroArch default)
- [ ] Send commands: SAVE_STATE, LOAD_STATE, QUIT, PAUSE, RESET, FAST_FORWARD, SCREENSHOT
- [ ] Parse command responses
- [ ] Connection retry logic
- [ ] Timeout handling
- [ ] Command queue for rapid fire commands

**Technical Notes**:
- Implementation approach: DatagramSocket for UDP communication
- Components affected: emulator-bridge module
- RetroArch config: Enable network commands in appendconfig (network_cmd_enable = "true")
- Command format: Plain text commands (e.g., "SAVE_STATE_SLOT 1")

**Tasks**:
1. **T-100-01**: Research RetroArch network command protocol (2h)
   - Type: Design
   - Dependencies: None
2. **T-100-02**: Create RetroArchCommander class (3h)
   - Type: Implementation
   - Dependencies: T-100-01
3. **T-100-03**: Implement UDP socket communication (3h)
   - Type: Implementation
   - Dependencies: T-100-02
4. **T-100-04**: Implement command sending (2h)
   - Type: Implementation
   - Dependencies: T-100-03
5. **T-100-05**: Implement response parsing (2h)
   - Type: Implementation
   - Dependencies: T-100-04
6. **T-100-06**: Test with running RetroArch instance (3h)
   - Type: Testing
   - Dependencies: T-100-05
7. **T-100-07**: Write unit tests (2h)
   - Type: Testing
   - Dependencies: T-100-06

**Definition of Done**:
- [ ] Commands sent successfully
- [ ] Responses received and parsed
- [ ] Tested with real RetroArch instance
- [ ] Error handling robust
- [ ] Unit tests passing
- [ ] Documentation with command list

---

### S-101: InGameMenuActivity Layout + Navigation
**Epic**: Custom In-Game Menu
**Points**: 8
**Priority**: High

**User Story**:
As a user
I want to access a custom in-game menu overlay
So that I can manage saves and settings without RetroArch's native menu

**Acceptance Criteria**:
- [ ] Overlay Activity launched when Start+Select pressed during game
- [ ] Transparent/semi-transparent background (game visible)
- [ ] Menu categories: Save States, Display, Input, Exit
- [ ] D-pad navigation between menu items
- [ ] Resume game on menu close
- [ ] Menu doesn't interfere with game performance

**Technical Notes**:
- Implementation approach: Transparent Activity or WindowManager overlay
- Components affected: app module
- Trigger: Broadcast receiver from background service monitoring Start+Select
- Layout: FrameLayout with menu items

**Tasks**:
1. **T-101-01**: Create InGameMenuActivity (3h)
   - Type: Implementation
   - Dependencies: S-032
2. **T-101-02**: Design menu layout (2h)
   - Type: Design
   - Dependencies: T-101-01
3. **T-101-03**: Implement menu navigation (3h)
   - Type: Implementation
   - Dependencies: T-101-02
4. **T-101-04**: Implement menu show/hide logic (2h)
   - Type: Implementation
   - Dependencies: T-101-03
5. **T-101-05**: Test overlay with running game (3h)
   - Type: Testing
   - Dependencies: T-101-04

**Definition of Done**:
- [ ] Menu overlay displays correctly
- [ ] Navigation works smoothly
- [ ] Game pauses when menu shown
- [ ] Performance impact minimal
- [ ] Code reviewed

---

### S-103: Display Settings (Shaders/Aspect)
**Epic**: Custom In-Game Menu
**Points**: 5
**Priority**: Medium

**User Story**:
As a user
I want to adjust display settings in-game
So that I can optimize visual quality

**Acceptance Criteria**:
- [ ] Shader/filter selection (none, scanlines, CRT, etc.)
- [ ] Aspect ratio options (4:3, 16:9, pixel-perfect, stretch)
- [ ] Screenshot function
- [ ] Settings apply immediately via RetroArchCommander
- [ ] Settings persist for next session

**Technical Notes**:
- Implementation approach: Menu items trigger RetroArchCommander commands
- Components affected: app module, emulator-bridge module
- RetroArch commands: SET_SHADER, ASPECT_RATIO_INDEX, SCREENSHOT

**Tasks**:
1. **T-103-01**: Create display settings menu (2h)
   - Type: Implementation
   - Dependencies: S-101, S-100
2. **T-103-02**: Implement shader selection (2h)
   - Type: Implementation
   - Dependencies: T-103-01
3. **T-103-03**: Implement aspect ratio adjustment (2h)
   - Type: Implementation
   - Dependencies: T-103-01
4. **T-103-04**: Implement screenshot function (1h)
   - Type: Implementation
   - Dependencies: T-103-01
5. **T-103-05**: Test display changes in-game (2h)
   - Type: Testing
   - Dependencies: T-103-04

**Definition of Done**:
- [ ] Display settings functional
- [ ] Changes apply in real-time
- [ ] Settings persist
- [ ] Tested with multiple shaders
- [ ] Code reviewed

---

### Sprint 10 (Weeks 19-20) - In-Game Menu Completion + Polish

**Sprint Goal**: Complete in-game menu features and add audio/video polish
**Planned Velocity**: 21 points

#### Committed Stories:

---

### S-102: Save State Management Multi-Slot
**Epic**: Custom In-Game Menu
**Points**: 8
**Priority**: High

**User Story**:
As a user
I want to save and load game states from multiple slots
So that I can manage multiple save points

**Acceptance Criteria**:
- [ ] At least 10 save slots available
- [ ] Save state to selected slot
- [ ] Load state from selected slot
- [ ] Display slot thumbnails (if available)
- [ ] Show save timestamp for each slot
- [ ] Clear slot functionality
- [ ] Visual indication of empty vs. occupied slots

**Technical Notes**:
- Implementation approach: Menu UI + RetroArchCommander commands
- Components affected: app module, emulator-bridge module
- RetroArch commands: SAVE_STATE_SLOT N, SAVE_STATE, LOAD_STATE_SLOT N, LOAD_STATE
- Thumbnails: RetroArch saves .png in savestate directory

**Tasks**:
1. **T-102-01**: Create save state slot UI (3h)
   - Type: Implementation
   - Dependencies: S-101, S-100
2. **T-102-02**: Implement save state logic (2h)
   - Type: Implementation
   - Dependencies: T-102-01
3. **T-102-03**: Implement load state logic (2h)
   - Type: Implementation
   - Dependencies: T-102-02
4. **T-102-04**: Implement slot thumbnail loading (3h)
   - Type: Implementation
   - Dependencies: T-102-03
5. **T-102-05**: Implement timestamp display (1h)
   - Type: Implementation
   - Dependencies: T-102-04
6. **T-102-06**: Test save/load functionality (3h)
   - Type: Testing
   - Dependencies: T-102-05

**Definition of Done**:
- [ ] Save states work correctly
- [ ] Thumbnails display (if available)
- [ ] Timestamps accurate
- [ ] Tested with multiple games
- [ ] Code reviewed

---

### S-104: Input Remapping
**Epic**: Custom In-Game Menu
**Points**: 5
**Priority**: Medium

**User Story**:
As a user
I want to remap gamepad buttons in-game
So that I can customize controls per game

**Acceptance Criteria**:
- [ ] Shows current button mapping
- [ ] Allows remapping each game button
- [ ] Press button to assign mapping
- [ ] Reset to defaults option
- [ ] Mapping applied via RetroArchCommander
- [ ] Mapping persisted per game

**Technical Notes**:
- Implementation approach: Menu UI with button capture
- Components affected: app module, emulator-bridge module
- RetroArch commands: INPUT_BIND commands or config file modification
- Persistence: Per-game .rmp files or database

**Tasks**:
1. **T-104-01**: Create input remapping UI (3h)
   - Type: Implementation
   - Dependencies: S-101, S-100
2. **T-104-02**: Implement button capture logic (2h)
   - Type: Implementation
   - Dependencies: T-104-01
3. **T-104-03**: Implement mapping application (2h)
   - Type: Implementation
   - Dependencies: T-104-02
4. **T-104-04**: Implement persistence (2h)
   - Type: Implementation
   - Dependencies: T-104-03
5. **T-104-05**: Test remapping (2h)
   - Type: Testing
   - Dependencies: T-104-04

**Definition of Done**:
- [ ] Remapping works correctly
- [ ] Mappings persist per game
- [ ] Reset to defaults works
- [ ] Tested with multiple games
- [ ] Code reviewed

---

### S-082: Return-from-Emulator Callback
**Epic**: Emulator Integration
**Points**: 2
**Priority**: Medium

**User Story**:
As a developer
I want to handle the return from emulator to frontend
So that I can update play history and restore UI state

**Acceptance Criteria**:
- [ ] Detects when user returns from emulator
- [ ] Updates play history (lastplayed, playcount)
- [ ] Restores scroll position in game list
- [ ] Shows "Resume from save state?" prompt if save exists
- [ ] Cleans up temp config files

**Technical Notes**:
- Implementation approach: onActivityResult() or onResume() handling
- Components affected: app module
- State restoration: Use GameListSessionStore pattern

**Tasks**:
1. **T-082-01**: Implement onActivityResult handling (2h)
   - Type: Implementation
   - Dependencies: S-040, S-080
2. **T-082-02**: Update play history on return (1h)
   - Type: Implementation
   - Dependencies: T-082-01, S-071
3. **T-082-03**: Restore UI state (2h)
   - Type: Implementation
   - Dependencies: T-082-02
4. **T-082-04**: Test return flow (1h)
   - Type: Testing
   - Dependencies: T-082-03

**Definition of Done**:
- [ ] Return handling works correctly
- [ ] History updated
- [ ] UI state restored
- [ ] Tested with RetroArch and standalone emulators
- [ ] Code reviewed

---

### S-111: Theme Navigation Audio (SoundPool)
**Epic**: Settings & Customization
**Points**: 3
**Priority**: Low

**User Story**:
As a user
I want to hear navigation sounds when moving through menus
So that the experience feels more polished

**Acceptance Criteria**:
- [ ] Navigation sounds loaded from theme (if available)
- [ ] Sounds play on: system change, game selection, menu open/close
- [ ] SoundPool used for low-latency playback
- [ ] Volume adjustable in settings
- [ ] Sounds can be disabled

**Technical Notes**:
- Implementation approach: SoundPool with theme-defined audio files
- Components affected: app module, theme-engine module
- Audio formats: WAV, OGG
- Theme audio path: theme/sounds/systembrowse.wav, scrollsound.wav, etc.

**Tasks**:
1. **T-111-01**: Parse theme audio paths (1h)
   - Type: Implementation
   - Dependencies: S-053
2. **T-111-02**: Create SoundManager with SoundPool (2h)
   - Type: Implementation
   - Dependencies: T-111-01
3. **T-111-03**: Integrate sounds with navigation (2h)
   - Type: Implementation
   - Dependencies: T-111-02
4. **T-111-04**: Add volume control in settings (1h)
   - Type: Implementation
   - Dependencies: S-090
5. **T-111-05**: Test audio playback (1h)
   - Type: Testing
   - Dependencies: T-111-04

**Definition of Done**:
- [ ] Sounds play correctly
- [ ] No audio lag
- [ ] Volume control works
- [ ] Tested with theme audio
- [ ] Code reviewed

---

### S-112: Video Preview
**Epic**: Settings & Customization
**Points**: 5
**Priority**: Low

**User Story**:
As a user
I want to see video previews of games
So that I can preview gameplay before launching

**Acceptance Criteria**:
- [ ] Video preview plays when game selected (if video exists)
- [ ] Video loops continuously
- [ ] Muted by default (optional audio enable)
- [ ] Video stops when game deselected
- [ ] Graceful fallback if video missing
- [ ] Supports MP4 format

**Technical Notes**:
- Implementation approach: VideoView or ExoPlayer
- Components affected: app module
- Video path: gamelist.xml <video> tag or theme-defined location
- Performance: Consider video resolution limits for low-end devices (480p max)

**Tasks**:
1. **T-112-01**: Parse video paths from gamelist.xml (1h)
   - Type: Implementation
   - Dependencies: S-021
2. **T-112-02**: Create VideoPreviewView component (3h)
   - Type: Implementation
   - Dependencies: T-112-01
3. **T-112-03**: Integrate with game list (2h)
   - Type: Implementation
   - Dependencies: T-112-02, S-013
4. **T-112-04**: Test video playback (2h)
   - Type: Testing
   - Dependencies: T-112-03

**Definition of Done**:
- [ ] Videos play smoothly
- [ ] No performance degradation
- [ ] Fallback works correctly
- [ ] Tested on low-end device
- [ ] Code reviewed

---

### Sprint 11 (Weeks 21-22) - Scraper + Performance Audit

**Sprint Goal**: Add scraper functionality and optimize for production
**Planned Velocity**: 13 points

#### Committed Stories:

---

### S-110: Scraper Integration (ScreenScraper API)
**Epic**: Game Data Management
**Points**: 8
**Priority**: Low

**User Story**:
As a user
I want to automatically download game metadata and artwork
So that my game library looks complete

**Acceptance Criteria**:
- [ ] ScreenScraper API integration
- [ ] Download: cover image, screenshot, description, metadata
- [ ] Single game manual scrape
- [ ] Batch scrape for entire system
- [ ] Progress indicator during scraping
- [ ] Rate limiting to respect API limits
- [ ] Writes results to gamelist.xml
- [ ] Updates database after scraping

**Technical Notes**:
- Implementation approach: HTTP client (OkHttp) + JSON parsing
- Components affected: app module, game-data module
- API: ScreenScraper.fr (requires free account)
- API key storage: SharedPreferences (user-provided)
- Rate limit: 1 request per second (free tier)

**Tasks**:
1. **T-110-01**: Research ScreenScraper API (2h)
   - Type: Design
   - Dependencies: None
2. **T-110-02**: Create ScraperService class (3h)
   - Type: Implementation
   - Dependencies: T-110-01
3. **T-110-03**: Implement game search logic (3h)
   - Type: Implementation
   - Dependencies: T-110-02
4. **T-110-04**: Implement metadata download (2h)
   - Type: Implementation
   - Dependencies: T-110-03
5. **T-110-05**: Implement gamelist.xml writing (2h)
   - Type: Implementation
   - Dependencies: T-110-04, S-021
6. **T-110-06**: Create scraper UI with progress (3h)
   - Type: Implementation
   - Dependencies: T-110-05
7. **T-110-07**: Test scraping workflow (2h)
   - Type: Testing
   - Dependencies: T-110-06

**Definition of Done**:
- [ ] Scraper downloads metadata correctly
- [ ] gamelist.xml updated
- [ ] Database updated
- [ ] Rate limiting works
- [ ] Progress shown to user
- [ ] Error handling robust
- [ ] Code reviewed

---

### S-113: Performance Audit on Real ARM7 Device
**Epic**: Settings & Customization
**Points**: 5
**Priority**: High

**User Story**:
As a developer
I want to profile the app on real ARM7 hardware
So that I can identify and fix performance bottlenecks

**Acceptance Criteria**:
- [ ] Cold start time measured (target: <3s)
- [ ] UI frame rate measured (target: 30fps+)
- [ ] Memory usage measured (target: <80MB)
- [ ] Theme parsing time measured (target: <500ms)
- [ ] Game list loading time measured (target: <1s for 1000 games)
- [ ] Image loading optimized
- [ ] Performance report documented
- [ ] Critical issues fixed

**Technical Notes**:
- Implementation approach: Android Profiler, Systrace, manual timing logs
- Components affected: All modules
- Test device: ARM7 device (e.g., RK3228 box)
- Benchmarking tools: scripts/bench/ directory

**Tasks**:
1. **T-113-01**: Set up profiling on ARM7 device (2h)
   - Type: Testing
   - Dependencies: All previous stories
2. **T-113-02**: Measure cold start performance (2h)
   - Type: Testing
   - Dependencies: T-113-01
3. **T-113-03**: Measure UI rendering performance (2h)
   - Type: Testing
   - Dependencies: T-113-01
4. **T-113-04**: Measure memory usage (2h)
   - Type: Testing
   - Dependencies: T-113-01
5. **T-113-05**: Identify bottlenecks (2h)
   - Type: Testing
   - Dependencies: T-113-02, T-113-03, T-113-04
6. **T-113-06**: Implement optimizations (6h)
   - Type: Implementation
   - Dependencies: T-113-05
7. **T-113-07**: Re-test and document results (2h)
   - Type: Testing
   - Dependencies: T-113-06

**Definition of Done**:
- [ ] All performance targets met
- [ ] Bottlenecks identified and fixed
- [ ] Performance report documented
- [ ] Optimizations tested
- [ ] Code reviewed

---

## Sprint Plan Summary

### Sprint 1 (Weeks 1-2): Project Bootstrap + Theme Parser Foundation
**Sprint Goal**: Establish project structure and implement core theme parsing for system view
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-001 | Init multi-module Gradle project | 5 | High |
| S-002 | Test harness | 3 | High |
| S-003 | Bundle default theme + test fixtures | 5 | High |
| S-010 | Parse EmuELEC theme.xml variables + system view tokens | 8 | High |

#### Key Deliverables:
- Multi-module Gradle project (app, theme-engine, game-data, emulator-bridge)
- JUnit test infrastructure
- Bundled default theme
- Theme XML parser for variables and system view

#### Dependencies:
- None (greenfield start)

#### Risks:
- MultiDex configuration complexity on API 19
- Theme bundling size constraints

---

### Sprint 2 (Weeks 3-4): System View Rendering + Database Foundation
**Sprint Goal**: Render functional system carousel and establish game database
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-011 | Render system carousel | 8 | High |
| S-012 | Parse basic view tokens | 5 | High |
| S-020 | Room database schema | 5 | High |
| S-024 | StoragePermissionHelper | 3 | High |

#### Key Deliverables:
- Functional system carousel with theme rendering
- Basic game list view parsing
- SQLite database with Room
- Storage permission handling

#### Dependencies:
- Sprint 1 completion (theme parser, project structure)

#### Risks:
- Coordinate normalization accuracy
- Room database performance on API 19

---

### Sprint 3 (Weeks 5-6): Game List Rendering + D-Pad Navigation
**Sprint Goal**: Display game lists and enable gamepad navigation
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-021 | Parse gamelist.xml | 8 | High |
| S-013 | Render basic game list view with RecyclerView | 8 | High |
| S-030 | D-pad navigation for system view | 5 | High |

#### Key Deliverables:
- gamelist.xml parser
- RecyclerView-based game list
- D-pad navigation for system view

#### Dependencies:
- Sprint 2 database schema and basic view parser

#### Risks:
- gamelist.xml encoding issues
- RecyclerView performance on low-end devices

---

### Sprint 4 (Weeks 7-8): ROM Scanner + RetroArch Launch = FIRST PLAYABLE
**Sprint Goal**: Achieve first playable milestone - scan ROMs and launch games
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-022 | ROM scanner with storage priority | 8 | High |
| S-031 | D-pad navigation for game list | 5 | High |
| S-040 | RetroArchLauncher with Intent + appendconfig | 8 | High |

#### Key Deliverables:
- ROM scanner with TF card priority
- Game list navigation
- **FIRST PLAYABLE: Can browse and launch games**

#### Dependencies:
- Sprint 3 gamelist parser and game list UI

#### Risks:
- RetroArch Intent interface compatibility
- Storage path detection on different devices

---

### Sprint 5 (Weeks 9-10): ES-DE Theme Support
**Sprint Goal**: Add support for ES-DE theme features (colors.xml, aspect-ratio)
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-050 | Parse colors.xml | 5 | Medium |
| S-051 | Parse aspect-ratio XML | 5 | Medium |
| S-052 | Nested variable resolution 8-depth | 3 | Medium |
| S-053 | Unified dual parser with ThemeFormatDetector | 8 | Medium |

#### Key Deliverables:
- ES-DE theme support (colors.xml, aspect-ratio variants)
- Nested variable resolution
- Unified theme parser

#### Dependencies:
- Sprint 1 theme parser foundation

#### Risks:
- Theme compatibility differences between EmuELEC and ES-DE

---

### Sprint 6 (Weeks 11-12): Advanced Views + Standalone Emulators
**Sprint Goal**: Implement detailed/grid views and standalone emulator launchers
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-060 | Detailed view renderer | 8 | Medium |
| S-062 | Glide integration RGB_565 | 5 | Medium |
| S-080 | Standalone emulator launchers PPSSPP/Mupen64/Flycast | 5 | Medium |
| S-032 | StartSelectComboDetector | 3 | Medium |

#### Key Deliverables:
- Detailed game view with metadata
- Glide image loading
- Standalone emulator support
- Combo key detection

#### Dependencies:
- Sprint 4 RetroArch launcher pattern

#### Risks:
- Glide memory usage on low-end devices
- Standalone emulator Intent variations

---

### Sprint 7 (Weeks 13-14): Grid View + Favorites + History
**Sprint Goal**: Implement grid view and user collection features
**Planned Velocity**: 22 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-061 | Grid view renderer | 8 | Medium |
| S-070 | Favorites system | 5 | Medium |
| S-071 | Play history tracking | 3 | Medium |
| S-041 | System-to-core mapping | 3 | Medium |
| S-081 | Per-system emulator settings | 3 | Medium |

#### Key Deliverables:
- Grid view with cover art
- Favorites and recent games virtual platforms
- System-to-core mapping
- Per-system settings

#### Dependencies:
- Sprint 6 image loading and emulator launchers

#### Risks:
- Grid view performance with many images

---

### Sprint 8 (Weeks 15-16): Search + Settings + Theme Management
**Sprint Goal**: Implement search, settings UI, and theme management
**Planned Velocity**: 20 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-072 | Cross-system search with virtual keyboard | 8 | Medium |
| S-090 | Settings fragment + theme switcher | 5 | Medium |
| S-091 | Color scheme + font size settings | 5 | Medium |
| S-042 | Launch error handling | 2 | High |

#### Key Deliverables:
- Cross-system search with gamepad keyboard
- Settings UI with theme switcher
- Color scheme and font size customization
- Error handling for launch failures

#### Dependencies:
- Sprint 5 theme features, Sprint 6 combo detection

#### Risks:
- Virtual keyboard usability with gamepad

---

### Sprint 9 (Weeks 17-18): In-Game Menu Core
**Sprint Goal**: Implement RetroArch custom in-game menu foundation
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-100 | RetroArchCommander UDP interface | 8 | High |
| S-101 | InGameMenuActivity layout + navigation | 8 | High |
| S-103 | Display settings shaders/aspect | 5 | Medium |

#### Key Deliverables:
- RetroArch UDP command interface
- In-game menu overlay
- Display settings (shaders, aspect ratio)

#### Dependencies:
- Sprint 4 RetroArch launcher, Sprint 6 combo detection

#### Risks:
- **HIGH RISK**: RetroArch Android network command interface availability unknown
- Overlay performance impact

---

### Sprint 10 (Weeks 19-20): In-Game Menu Completion + Polish
**Sprint Goal**: Complete in-game menu features and add audio/video polish
**Planned Velocity**: 21 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-102 | Save state management multi-slot | 8 | High |
| S-104 | Input remapping | 5 | Medium |
| S-082 | Return-from-emulator callback | 2 | Medium |
| S-111 | Theme navigation audio SoundPool | 3 | Low |
| S-112 | Video preview | 5 | Low |

#### Key Deliverables:
- Multi-slot save state management
- Input remapping
- Return-to-frontend flow
- Navigation audio
- Video previews (stretch goal)

#### Dependencies:
- Sprint 9 in-game menu foundation

#### Risks:
- Video preview performance on low-end devices

---

### Sprint 11 (Weeks 21-22): Scraper + Performance Audit
**Sprint Goal**: Add scraper functionality and optimize for production
**Planned Velocity**: 13 points

#### Committed Stories:
| Story ID | Title | Points | Priority |
|----------|-------|--------|----------|
| S-110 | Scraper integration ScreenScraper API | 8 | Low |
| S-113 | Performance audit on real ARM7 device | 5 | High |

#### Key Deliverables:
- ScreenScraper metadata scraping
- Performance optimization for ARM7 hardware
- Production-ready APK

#### Dependencies:
- All previous sprints (complete feature set)

#### Risks:
- ScreenScraper API rate limits
- Performance issues requiring significant refactoring

---

## Critical Path

### Sequence of Critical Tasks:
1. **S-001: Project setup** → Foundation for all development
2. **S-010: Theme parser** → Required for UI rendering
3. **S-011: System carousel** → First visual element
4. **S-020: Database schema** → Required for game data
5. **S-021: gamelist.xml parser** → Required for game metadata
6. **S-022: ROM scanner** → Required for game discovery
7. **S-040: RetroArch launcher** → **FIRST PLAYABLE milestone**
8. **S-100: RetroArch UDP interface** → Required for in-game menu
9. **S-101: In-game menu** → Complete custom menu feature
10. **S-113: Performance audit** → Production readiness

### Potential Bottlenecks:
- **RetroArch UDP Interface (S-100)**: Unknown feasibility, could require significant rework
  - **Mitigation**: Prototype in Sprint 4 (parallel with launcher development), identify fallback options early
- **ROM Scanner Performance (S-022)**: Large ROM collections could cause slow imports
  - **Mitigation**: Implement pagination, background service, progress indicator
- **Theme Compatibility (S-053)**: Complex themes may have edge cases
  - **Mitigation**: Test with 3+ themes early, document unsupported features
- **Low-End Device Performance (S-113)**: May require optimization across multiple modules
  - **Mitigation**: Continuous performance monitoring, RGB_565 images, RecyclerView optimization

---

## Risk Register

| Risk | Probability | Impact | Mitigation Strategy | Owner |
|------|------------|--------|-------------------|--------|
| **RetroArch network command interface unavailable on Android** | Medium | High | 1. Prototype UDP interface early (Sprint 4)<br>2. Fallback: Use RetroArch native menu with simplified UX<br>3. Alternative: Android overlay with limited functionality | Developer |
| **Low-end device performance insufficient** | High | High | 1. RGB_565 image format (S-062)<br>2. RecyclerView with ViewHolder pattern<br>3. Async image loading with Glide<br>4. Theme caching<br>5. Database query optimization<br>6. Continuous profiling | Developer |
| **EmuELEC theme compatibility issues** | Medium | Medium | 1. Support formatVersion 4-7 explicitly<br>2. Test with Carbon, Supersweet, Alekfull themes<br>3. Graceful fallback for unsupported components<br>4. Document known incompatibilities | Developer |
| **Storage permission fragmentation (API 19-30)** | High | Medium | 1. StoragePermissionHelper with API-level branching (S-024)<br>2. Request MANAGE_EXTERNAL_STORAGE on API 30+<br>3. SAF fallback for user-selected directories<br>4. Test on API 19, 23, 29, 30 devices | Developer |
| **Standalone emulator Intent interface variations** | Medium | Low | 1. Per-emulator adapter pattern (S-080)<br>2. Support user-provided custom launch args<br>3. Test with latest versions of PPSSPP, Mupen64Plus, Flycast<br>4. Document emulator version requirements | Developer |
| **ScreenScraper API rate limits** | Low | Low | 1. Implement client-side rate limiting (1 req/sec)<br>2. Queue scraping jobs<br>3. Cache API responses<br>4. Support TheGamesDB as alternative (future) | Developer |
| **gamelist.xml encoding issues** | Medium | Low | 1. Auto-detect charset (UTF-8 fallback)<br>2. Handle malformed XML gracefully<br>3. Log parsing errors for debugging | Developer |
| **RetroArch appendconfig not applied** | Low | Medium | 1. Verify config file creation<br>2. Test with RetroArch verbose logging<br>3. Fallback: Manual config editing instructions | Developer |

---

## Dependencies

### Internal Dependencies:
- **Theme engine** must be functional before UI rendering (S-010 → S-011, S-013)
- **Database schema** required before import (S-020 → S-021, S-022)
- **Game data** required before launching (S-022 → S-040)
- **RetroArch launcher** foundation for custom menu (S-040 → S-100, S-101)
- **Glide integration** before advanced views (S-062 → S-060, S-061)
- **Combo detector** before in-game menu (S-032 → S-101)

### External Dependencies:
- **RetroArch APK**: Pre-installed on device (not bundled)
- **PPSSPP APK**: Pre-installed for PSP games
- **Mupen64Plus APK**: Pre-installed for N64 games
- **Flycast APK**: Pre-installed for Dreamcast games
- **EmuELEC Themes**: User-provided or bundled in assets
- **ROM Files**: User-provided, organized in EmuELEC directory structure
- **ScreenScraper API**: Free account required for scraping

---

## Testing Strategy

### Test Coverage by Sprint:

#### Sprint 1: Foundation Testing
- Unit tests for theme XML parser
- Build system tests (multi-module compilation)
- Asset loading tests

#### Sprint 2: UI Rendering Tests
- System carousel rendering tests
- Database CRUD tests
- Permission request tests

#### Sprint 3: Data Pipeline Tests
- gamelist.xml parser edge cases (missing tags, encoding, duplicates)
- RecyclerView adapter tests
- Navigation tests

#### Sprint 4: Integration Tests (FIRST PLAYABLE)
- ROM scanner integration tests
- RetroArch launch integration tests
- End-to-end workflow test (browse → select → launch)

#### Sprint 5-7: Feature Tests
- Theme compatibility tests (multiple themes)
- Image loading tests (cache, memory)
- Favorites/history persistence tests
- Grid view rendering tests

#### Sprint 8: UI/UX Tests
- Search functionality tests
- Settings persistence tests
- Virtual keyboard usability tests

#### Sprint 9-10: In-Game Menu Tests
- UDP command tests (if available)
- Menu overlay tests
- Save state tests
- Input remapping tests

#### Sprint 11: Performance Tests
- Cold start benchmarks
- Frame rate measurements
- Memory profiling
- Database query performance

### Test Automation Plan:
- **CI/CD pipeline setup**: Sprint 1-2 (GitHub Actions or local script)
- **Automated unit tests**: Run on every commit
- **Integration tests**: Run nightly
- **Performance benchmarks**: Run weekly on real ARM7 device
- **Manual QA**: Each sprint end (visual regression, usability)

### Test Environment:
- **Emulator**: Android API 19, API 29 (x86 for dev speed)
- **Real device**: ARM7 Android device (RK3228 or similar) for performance testing
- **Test data**: Sample ROM collections, multiple themes, test gamelist.xml files

---

## Resource Requirements

### Development Team:
- **Solo Developer**: Full-stack Android developer
- **Time commitment**: 20-25 hours/week (part-time project)
- **Skills required**: Java, Android SDK, XML parsing, RetroArch knowledge

### Support Requirements:
- **DevOps**: Minimal (local build, no cloud deployment)
- **QA**: Self-testing (solo project)
- **UX/UI**: Self-designed (theme-driven UI)

### Hardware Requirements:
- **Development machine**: Standard PC/Mac with Android Studio
- **Test device**: ARM7 Android device (target hardware)
- **Gamepad**: Xbox or PS4 controller for input testing

---

## Success Metrics

### Sprint Success Criteria:
- **Sprint goal achievement rate**: >90% (all committed stories completed)
- **Velocity consistency**: ±10% variation sprint-to-sprint
- **Bug escape rate**: <5% (bugs found after sprint completion)
- **Technical debt ratio**: <20% (time spent on refactoring vs. new features)

### Feature Success Criteria:
- **All acceptance criteria met**: 100% for each story
- **Performance requirements satisfied**: Cold start <3s, 30fps+ UI, <80MB memory
- **Security requirements implemented**: Storage permissions, no hardcoded API keys
- **Documentation complete**: README, architecture docs, API documentation

### Project Success Criteria:
- **First Playable**: End of Sprint 4 (Week 8)
- **Full Feature Complete**: End of Sprint 10 (Week 20)
- **Production Ready**: End of Sprint 11 (Week 22)
- **Theme compatibility**: 80%+ of tested themes render correctly
- **Game launch success rate**: >95% with RetroArch and standalone emulators

---

## Recommendations

### For Product Owner:
- **Prioritize First Playable**: Focus on Sprint 1-4 for rapid prototype
- **Validate RetroArch Integration Early**: Prototype UDP interface in Sprint 4 to de-risk Sprint 9-10
- **Theme Testing**: Test with 3+ themes (Carbon, Supersweet, Alekfull) throughout development
- **Performance Monitoring**: Test on real ARM7 hardware every 2-3 sprints, not just Sprint 11

### For Development Team (Solo Developer):
- **Start Simple**: Use emuelec-frontend pattern for Sprint 1-4, upgrade to codex-rebuild patterns in Sprint 5+
- **Test-Driven Development**: Write tests for parsers and data logic (high complexity, high value)
- **Performance First**: Use RGB_565, RecyclerView, Glide from the start (don't optimize later)
- **Document as You Go**: Update architecture docs in each sprint (don't leave for end)
- **Checkpoint System**: Adopt codex-rebuild checkpoint pattern for safe rollback

### For Stakeholders:
- **MVP Milestone**: Week 8 (First Playable) is critical validation point
- **Feature Creep Risk**: Stick to PRD scope, resist adding features mid-development
- **External Dependency Risk**: RetroArch/emulators must be pre-installed; document setup clearly
- **Theme Quality**: User experience heavily depends on theme quality; bundle a good default theme

---

## Appendix

### Estimation Guidelines Used:

- **1 point**: Trivial change, <2 hours (e.g., add column to database)
- **2 points**: Simple feature, well understood (e.g., permission helper)
- **3 points**: Moderate complexity, some unknowns (e.g., nested variable resolution, combo detector)
- **5 points**: Complex feature, multiple components (e.g., database schema, color scheme parsing)
- **8 points**: Very complex, significant unknowns (e.g., theme parser, ROM scanner, RetroArch launcher)
- **13 points**: Epic level, must be decomposed (none in this plan - all broken down)
- **21 points**: Epic level, must be decomposed (none in this plan - all broken down)

### Velocity Assumptions:

- **Based on**: Solo developer, part-time effort (20-25 hrs/week)
- **Sprint capacity**: 18-22 points/sprint (avg 20 points)
- **Factors considered**:
  - Learning curve for EmuELEC theme format
  - Technical complexity of RetroArch integration
  - Testing overhead on multiple Android API levels
  - Performance optimization iterations
- **Variance**: ±10% sprint-to-sprint based on complexity

### Agile Ceremonies Schedule:

- **Daily Standup**: Not applicable (solo developer)
- **Sprint Planning**: 2 hours at start of each sprint (self-planning)
- **Sprint Review**: 1 hour at end of sprint (demo to self, visual regression check)
- **Sprint Retrospective**: 30 minutes (reflect on what worked, what didn't)
- **Backlog Refinement**: Ongoing during development (refine next sprint stories)

---

**Document Version**: 1.0
**Date**: 2026-02-13
**Author**: BMAD Scrum Master (Automated)
**Based on**:
  - PRD v1.0 (`docs/retroarch-gui-prd.md`)
  - Repository Scan v1.0 (`.claude/specs/retroarch-gui/00-repo-scan.md`)
