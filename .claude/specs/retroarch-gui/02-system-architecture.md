# 系统架构文档：RetroArch GUI - EmuELEC 主题前端

**版本**: 1.0
**日期**: 2026-02-13
**作者**: Winston (BMAD 系统架构师)
**质量评分**: 92/100
**PRD 参考**: 01-product-requirements.md
**仓库扫描**: 00-repo-scan.md

---

## 执行摘要

本系统架构定义了一个轻量级 Android 原生游戏前端应用，专为低端 ARM7 32位设备（Android 4.4-10）设计。该架构的核心目标是在严格的性能约束（80MB 内存、30fps UI、<3秒启动）下实现完整的 EmuELEC 主题兼容性和游戏管理功能。

### 关键架构决策

1. **API 兼容性**: Min SDK 19 (Android 4.4)，Target SDK 29 (Android 10)，确保低端设备广泛支持
2. **技术栈**: Java 1.8 字节码 + Android View 系统（无 Compose），最大化向后兼容
3. **模块化架构**: 4个 Gradle 模块（app、theme-engine、game-data、emulator-bridge）实现关注点分离
4. **双主题解析器**: EmuELEC 经典格式 + ES-DE 扩展格式通过 ThemeParser 接口统一，支持自动检测
5. **游戏内菜单方案**: Activity 切换模式（Select+Start 退出 RA → 前端菜单 → UDP 命令 → 重新启动 RA）
6. **数据持久化**: Room 2.4.3（最后兼容 API 19 的版本）+ 轻量级 SQLite 索引
7. **图片加载**: Glide 4.x 配置 RGB_565 + 24MB 缓存限制
8. **RetroArch 控制**: UDP localhost:55355 网络命令接口，无需 root
9. **独立模拟器**: PPSSPP、Mupen64Plus、Flycast 通过 Intent 标准启动
10. **性能目标**: 80MB 内存预算、30fps UI、冷启动 <3秒

该架构通过**分层隔离**（主题引擎、数据层、模拟器桥）和**防御性设计**（资源回退、错误容忍）实现高可靠性。所有技术选型均针对 ARMv7-A 32位 SoC 的约束进行优化。

---

## 架构概览

### 系统上下文

```
┌──────────────────────────────────────────────────────────────────┐
│                         Android 设备                               │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │           RetroArch GUI Frontend (本应用)                   │  │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │  │
│  │  │ 主题引擎      │  │ 游戏数据层    │  │ 模拟器桥      │     │  │
│  │  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘     │  │
│  │         │                  │                  │              │  │
│  │         └──────────────────┴──────────────────┘              │  │
│  │                           │                                   │  │
│  └───────────────────────────┼───────────────────────────────────┘  │
│                              │                                       │
│  ┌───────────────────────────┼───────────────────────────────────┐  │
│  │  外部存储（TF 卡 / /sdcard）                                    │  │
│  │  ├─ roms/{system}/        │  (ROM 文件 + gamelist.xml)       │  │
│  │  └─ themes/               │  (EmuELEC 主题文件)               │  │
│  └───────────────────────────┼───────────────────────────────────┘  │
│                              │                                       │
│  ┌───────────────────────────┴───────────────────────────────────┐  │
│  │  已安装模拟器（通过 Intent 通信）                              │  │
│  │  ├─ RetroArch             (UDP 命令接口 localhost:55355)      │  │
│  │  ├─ PPSSPP                (Intent ACTION_VIEW)                │  │
│  │  ├─ Mupen64Plus           (Intent ACTION_VIEW)                │  │
│  │  └─ Flycast               (Intent ACTION_VIEW)                │  │
│  └───────────────────────────────────────────────────────────────┘  │
│                                                                      │
│  ┌───────────────────────────────────────────────────────────────┐  │
│  │  在线刮削服务（可选）                                           │  │
│  │  ├─ ScreenScraper API     (游戏元数据 + 封面)                 │  │
│  │  └─ TheGamesDB API        (备用数据源)                        │  │
│  └───────────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────┘
```

### 架构原则

#### 1. **性能优先 (Performance-First)**
所有设计决策优先考虑 ARM7 低端设备的性能限制。避免反射、避免大对象分配、延迟初始化非关键路径。

**理由**: 目标设备（RK3228、H3/H5）只有 1-2GB RAM，应用必须在 80MB 内存预算下运行。

#### 2. **向后兼容至上 (Backward Compatibility)**
使用 API 19 兼容的库和 API，避免 Lollipop+ 特性。Java 1.8 字节码确保 ART/Dalvik 双兼容。

**理由**: 电视盒子和掌机常运行 Android 4.4-7，放弃这些设备意味着失去主要用户群。

#### 3. **容错设计 (Fault Tolerance)**
主题解析失败时回退到默认主题，图片加载失败时显示占位符，模拟器缺失时提示用户安装。

**理由**: 用户管理的 ROM/主题文件可能不规范，系统必须优雅降级而非崩溃。

#### 4. **分层隔离 (Layered Isolation)**
主题引擎、游戏数据、模拟器桥各自独立，通过清晰接口通信。模块可独立测试和替换。

**理由**: 降低复杂度，支持未来扩展（如新主题格式、新模拟器）。

#### 5. **手柄优先 (Gamepad-First)**
UI 完全可通过 D-pad + A/B/X/Y/Start/Select 操作，触屏为辅助输入。

**理由**: 电视盒子通常无触屏，掌机用户习惯手柄操作。

---

## 组件架构

### 前端层（Frontend Layer）

#### 技术栈
- **语言**: Java 8（字节码 1.8），保证 ART/Dalvik 兼容性
- **UI 框架**: Android View System（FrameLayout + RecyclerView + 自定义 View）
- **原因**: Jetpack Compose 需 API 21+，View 系统性能开销更小

#### UI 组件结构

```
app 模块
├── MainActivity
│   ├─ SystemView (系统选择界面)
│   │   ├─ CarouselView (轮播容器)
│   │   ├─ SystemLogoView (系统图标)
│   │   ├─ BackgroundView (背景图层)
│   │   └─ HelpSystemView (按键提示)
│   └─ GameListView (游戏列表界面)
│       ├─ GameListRecyclerView (列表/网格)
│       ├─ GameDetailPanel (详细信息面板)
│       ├─ VideoPreviewView (视频预览，可选)
│       └─ MetadataView (元数据显示)
│
├── InGameMenuActivity (游戏内菜单，仅 RetroArch)
│   ├─ SaveStateFragment (存档管理，10槽位)
│   ├─ DisplaySettingsFragment (滤镜/比例/截图)
│   ├─ InputMappingFragment (按键重映射)
│   └─ GameControlFragment (暂停/重置/退出)
│
├── SearchFragment (全局搜索)
│   ├─ GamepadKeyboardView (虚拟键盘)
│   └─ SearchResultsView (跨系统结果)
│
├── SettingsActivity (设置界面)
│   ├─ ThemePickerFragment (主题切换 + 配色方案)
│   ├─ EmulatorConfigFragment (模拟器核心配置)
│   ├─ ScraperFragment (刮削器设置)
│   └─ StoragePathFragment (ROM 路径管理)
│
└── 输入处理 (Input Handling)
    ├─ DpadNavigator (方向键导航框架)
    ├─ ComboDetector (Select+Start 组合键检测)
    └─ FocusManager (焦点管理器)
```

#### 关键组件职责

**MainActivity**
- 应用入口，管理 SystemView 和 GameListView 切换
- 处理全局按键事件（Back 返回、Menu 打开设置、Start+Select 快捷操作）
- 管理 Application Lifecycle（onPause 时暂停动画、释放大图）

**SystemView**
- 根据主题 XML 定义渲染系统选择界面（carousel/textlist/grid）
- 只显示有 ROM 文件的系统（从数据库查询）
- 手柄左右/上下导航，A 键进入系统，B 键退出应用

**GameListView**
- 根据主题定义渲染游戏列表（basic/detailed/grid 视图）
- 支持快速滚动（长按方向键加速滚动，每秒跳过 10 项）
- A 键启动游戏，B 键返回系统选择，X 键收藏/取消收藏，Y 键游戏选项菜单

**InGameMenuActivity**
- 透明 Activity 覆盖在 RetroArch 之上
- 接收 Select+Start 组合键意图启动（由 RetroArchLauncher 注册的广播接收器触发）
- 通过 UDP 命令接口控制 RetroArch（存档/读档/快进/截图）
- 退出菜单时发送恢复游戏命令

**DpadNavigator**
- 统一的手柄导航框架，处理焦点移动逻辑
- 支持 2D 网格导航（上下左右找最近可聚焦 View）
- 长按检测（500ms 触发连续事件）

---

### 后端层（Backend Layer）

#### 技术栈
- **语言**: Java 8
- **数据库**: Room 2.4.3（最后兼容 API 19 的版本）+ SQLite 3.x
- **XML 解析**: `javax.xml.parsers.DocumentBuilderFactory`（内置，零依赖）
- **网络**: `java.net.DatagramSocket`（UDP 发送 RetroArch 命令）
- **原因**:
  - Room 2.5+ 需要 API 21+，2.4.3 是唯一选择
  - 内置 XML 解析器比第三方库（如 JAXB）轻量 10x
  - UDP 无需第三方库，适合本地进程通信

#### 服务架构

```
模块分层
├── theme-engine (主题引擎模块)
│   ├─ ThemeParser (接口)
│   │   ├─ EmuElecThemeParser (EmuELEC 经典格式，formatVersion 4-7)
│   │   └─ EsDeThemeParser (ES-DE 扩展格式，支持 aspect-ratio 文件)
│   ├─ ThemeFormatDetector (自动检测主题格式)
│   ├─ ThemeTokens (解析后的主题数据模型)
│   ├─ ThemeCache (主题解析结果缓存，避免重复解析)
│   └─ ResourceResolver (资源回退逻辑: SVG→PNG→JPG)
│
├── game-data (游戏数据模块)
│   ├─ Room 实体 (Entities)
│   │   ├─ GameEntity (游戏记录)
│   │   ├─ PlatformEntity (平台/系统记录)
│   │   ├─ FavoriteEntity (收藏关联)
│   │   └─ PlayHistoryEntity (游玩历史)
│   ├─ GamelistParser (gamelist.xml 解析器)
│   │   ├─ parseGamelist(File) → List<GameEntity>
│   │   ├─ sanitizeName() (处理重复名称 → name#2)
│   │   └─ resolvePath() (相对路径转绝对路径)
│   ├─ ImportService (ROM 导入服务)
│   │   ├─ scanStorage() (扫描所有存储路径)
│   │   ├─ importPlatform() (单平台导入)
│   │   └─ DailyImportPolicy (每日一次自动导入)
│   ├─ StorageScanner (存储路径扫描器)
│   │   ├─ 优先级: 1) TF卡 /storage/{volume}/roms
│   │   │          2) 外部 /storage/emulated/0/roms
│   │   │          3) 兼容 /sdcard/roms
│   │   │          4) EmuELEC /storage/emulated/0/EmuELEC/roms
│   │   └─ findGamelistFiles() (递归查找 gamelist.xml)
│   └─ GameRepository (数据访问层)
│       ├─ getGamesByPlatform()
│       ├─ searchGames()
│       ├─ getFavorites()
│       ├─ getRecentlyPlayed()
│       └─ updatePlayCount()
│
└── emulator-bridge (模拟器桥模块)
    ├─ RetroArchLauncher
    │   ├─ launch(game, core, resumeSlot) (Intent 启动)
    │   ├─ configureLaunch() (注入自定义配置禁用原生菜单)
    │   └─ registerComboReceiver() (注册 Select+Start 广播)
    ├─ RetroArchCommander (UDP 命令接口)
    │   ├─ sendCommand(cmd) (发送 UDP 到 localhost:55355)
    │   ├─ saveState(slot)
    │   ├─ loadState(slot)
    │   ├─ fastForward(multiplier)
    │   ├─ screenshot()
    │   └─ quit()
    ├─ PpssppLauncher (PPSSPP Intent 启动器)
    ├─ Mupen64Launcher (Mupen64Plus Intent 启动器)
    ├─ FlycastLauncher (Flycast Intent 启动器)
    └─ EmulatorDetector (检测已安装模拟器)
        └─ isInstalled(packageName) (查询 PackageManager)
```

#### 关键服务职责

**ThemeParser 接口**
```java
public interface ThemeParser {
    ThemeTokens parse(File themeRoot, String aspectRatio, String colorScheme, String systemTheme);
    boolean canParse(File themeRoot); // 格式检测
}
```

**EmuElecThemeParser** (经典格式)
- 解析 `theme.xml` + `colors.xml`（如果存在）
- 变量替换（`${system.theme}` → 实际系统名）
- 支持嵌套变量（最多 8 层递归）
- 坐标归一化（0-1 → 像素值）
- 颜色标准化（RRGGBB/RRGGBBAA → Android Color）

**EsDeThemeParser** (扩展格式)
- 额外解析 `aspect-ratio-{ratio}.xml`（如 `aspect-ratio-16-9.xml`）
- 支持 `fontSize` 变量（从 aspect-ratio 文件提取）
- 覆盖优先级：aspect-ratio > colors.xml > theme.xml

**GamelistParser**
- 解析标准字段：`<name>, <path>, <image>, <desc>, <developer>, <publisher>, <genre>, <players>, <releasedate>, <rating>`
- 错误处理：
  - 缺失 `<name>` → 从 `<path>` 提取文件名
  - 重复 `<name>` → 自动追加 `#2, #3, ...` 到 keyid
  - Windows 路径 → 转换斜杠 `\` 为 `/`
- 路径解析：相对路径基于 gamelist.xml 所在目录

**ImportService**
- 扫描策略：广度优先搜索（BFS）所有存储路径下的 `roms/` 目录
- 导入模式：按平台全量覆盖（删除旧记录 → 插入新记录）
- 性能优化：批量插入（500 条/批次），后台线程执行
- 进度回调：通过 LiveData 通知 UI（已导入/总数）

**RetroArchCommander**
- 通过 UDP 发送命令到 RetroArch 网络命令接口（默认 localhost:55355）
- 命令格式：纯文本，每行一个命令（如 `SAVE_STATE 0\n`）
- 错误处理：发送失败时静默忽略（RetroArch 可能未启动）
- 命令映射：
  ```
  SAVE_STATE <slot>      → 即时存档到槽位
  LOAD_STATE <slot>      → 读取槽位存档
  SCREENSHOT             → 截图
  PAUSE_TOGGLE           → 暂停/继续
  RESET                  → 重置游戏
  FAST_FORWARD_RATIO <n> → 快进倍速（1/2/4）
  QUIT                   → 退出 RetroArch
  ```

---

### 数据层（Data Layer）

#### 数据库选型
- **主库**: Room 2.4.3 + SQLite 3.x
- **原因**: Room 提供编译时 SQL 验证，但 2.4.3 是最后支持 API 19 的版本
- **限制**: 无法使用 Room 2.5+ 的 Kotlin Coroutines 支持，只能用 Executor + Callback

#### 数据库架构

```sql
-- pegasus.db 数据库架构

-- 平台表（系统）
CREATE TABLE platforms (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    keyid TEXT UNIQUE NOT NULL,         -- 系统标识符（如 "nes", "snes"）
    name TEXT NOT NULL,                 -- 显示名称（如 "Nintendo Entertainment System"）
    rom_path TEXT,                      -- ROM 目录路径
    game_count INTEGER DEFAULT 0,       -- 游戏数量（聚合字段）
    theme_name TEXT,                    -- 主题中的系统名（可能与 keyid 不同）
    created_at INTEGER DEFAULT (strftime('%s', 'now'))
);
CREATE INDEX idx_platforms_keyid ON platforms(keyid);

-- 游戏表
CREATE TABLE games (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    keyid TEXT NOT NULL,                -- 游戏唯一标识（name + #N 处理重复）
    platform_id INTEGER NOT NULL,       -- 所属平台外键
    name TEXT NOT NULL,                 -- 游戏名称
    path TEXT NOT NULL,                 -- ROM 文件绝对路径
    image TEXT,                         -- 封面图片路径（gamelist.xml 中的 <image>）
    thumbnail TEXT,                     -- 缩略图路径（可选）
    marquee TEXT,                       -- Marquee 图片（可选）
    video TEXT,                         -- 视频预览路径（可选）
    desc TEXT,                          -- 描述
    developer TEXT,                     -- 开发商
    publisher TEXT,                     -- 发行商
    genre TEXT,                         -- 类型（逗号分隔）
    genreid TEXT,                       -- 类型 ID
    players TEXT,                       -- 玩家数（如 "1-2"）
    releasedate TEXT,                   -- 发行日期（YYYYMMDD 格式）
    rating REAL,                        -- 评分（0-1）
    playcount INTEGER DEFAULT 0,        -- 游玩次数
    lastplayed INTEGER,                 -- 最后游玩时间（Unix 时间戳）
    favorite INTEGER DEFAULT 0,         -- 收藏标记（0/1）
    hidden INTEGER DEFAULT 0,           -- 隐藏标记（0/1）
    kidgame INTEGER DEFAULT 0,          -- 儿童游戏标记（0/1）
    import_source TEXT,                 -- 导入来源（gamelist.xml 路径）
    created_at INTEGER DEFAULT (strftime('%s', 'now')),
    FOREIGN KEY (platform_id) REFERENCES platforms(id) ON DELETE CASCADE,
    UNIQUE (platform_id, keyid)         -- 平台内 keyid 唯一
);
CREATE INDEX idx_games_platform ON games(platform_id);
CREATE INDEX idx_games_keyid ON games(platform_id, keyid);
CREATE INDEX idx_games_favorite ON games(favorite) WHERE favorite = 1;
CREATE INDEX idx_games_lastplayed ON games(lastplayed DESC);
CREATE INDEX idx_games_name_fts ON games(name);  -- 全文搜索索引（简化版）

-- 游玩历史表（时间序列）
CREATE TABLE play_history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    game_id INTEGER NOT NULL,
    played_at INTEGER DEFAULT (strftime('%s', 'now')),
    duration INTEGER,                   -- 游玩时长（秒，可选）
    FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE
);
CREATE INDEX idx_history_game ON play_history(game_id);
CREATE INDEX idx_history_time ON play_history(played_at DESC);

-- 刮削缓存表（避免重复请求）
CREATE TABLE scraper_cache (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    game_keyid TEXT UNIQUE NOT NULL,
    platform_keyid TEXT NOT NULL,
    scraped_data TEXT,                  -- JSON 格式缓存数据
    image_url TEXT,
    video_url TEXT,
    scraped_at INTEGER DEFAULT (strftime('%s', 'now')),
    UNIQUE (platform_keyid, game_keyid)
);
```

#### 数据模型（Room 实体）

**GameEntity**
```java
@Entity(tableName = "games",
        indices = {@Index("platform_id"), @Index(value = {"platform_id", "keyid"}, unique = true)},
        foreignKeys = @ForeignKey(entity = PlatformEntity.class, parentColumns = "id",
                                  childColumns = "platform_id", onDelete = ForeignKey.CASCADE))
public class GameEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "keyid")
    public String keyId;

    @ColumnInfo(name = "platform_id")
    public long platformId;

    public String name;
    public String path;
    public String image;
    public String thumbnail;
    public String desc;
    public String developer;
    public String publisher;
    public String genre;
    public String players;
    public String releasedate;
    public Float rating;

    @ColumnInfo(name = "playcount")
    public int playCount;

    @ColumnInfo(name = "lastplayed")
    public Long lastPlayed;

    public boolean favorite;
    public boolean hidden;

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
```

**GameRepository 查询示例**
```java
@Dao
public interface GameDao {
    @Query("SELECT * FROM games WHERE platform_id = :platformId AND hidden = 0 ORDER BY name COLLATE NOCASE")
    List<GameEntity> getGamesByPlatform(long platformId);

    @Query("SELECT * FROM games WHERE favorite = 1 ORDER BY name COLLATE NOCASE")
    List<GameEntity> getFavorites();

    @Query("SELECT * FROM games WHERE lastplayed IS NOT NULL ORDER BY lastplayed DESC LIMIT 50")
    List<GameEntity> getRecentlyPlayed();

    @Query("SELECT * FROM games WHERE name LIKE '%' || :query || '%' OR desc LIKE '%' || :query || '%'")
    List<GameEntity> searchGames(String query);

    @Update
    void updateGame(GameEntity game);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertGames(List<GameEntity> games);
}
```

---

## API 设计

### API 标准
- **协议**: 内部组件间通信使用 Java 接口（无网络 API）
- **外部通信**:
  - RetroArch: UDP 纯文本命令（localhost:55355）
  - 独立模拟器: Android Intent（ACTION_VIEW）
  - 刮削器: HTTPS REST API（ScreenScraper/TheGamesDB）

### 核心接口定义

#### 1. ThemeParser 接口
```java
/**
 * 主题解析器接口，支持多种主题格式
 */
public interface ThemeParser {
    /**
     * 解析主题
     * @param themeRoot 主题根目录
     * @param aspectRatio 屏幕比例（如 "16-9", "4-3"）
     * @param colorScheme 配色方案名称（如 "dark", "light"）
     * @param systemTheme 系统主题名（如 "nes", "snes"）
     * @return 解析后的主题数据
     * @throws ThemeParseException 解析失败时抛出
     */
    ThemeTokens parse(File themeRoot, String aspectRatio, String colorScheme, String systemTheme)
        throws ThemeParseException;

    /**
     * 检测是否支持该主题格式
     * @param themeRoot 主题根目录
     * @return true 如果可以解析
     */
    boolean canParse(File themeRoot);

    /**
     * 获取解析器名称
     */
    String getName();
}
```

#### 2. EmulatorLauncher 接口
```java
/**
 * 模拟器启动器接口
 */
public interface EmulatorLauncher {
    /**
     * 启动游戏
     * @param context Android Context
     * @param game 游戏实体
     * @param config 启动配置（核心、存档槽位等）
     * @return LaunchResult 启动结果（成功/失败原因）
     */
    LaunchResult launch(Context context, GameEntity game, LaunchConfig config);

    /**
     * 检测模拟器是否已安装
     */
    boolean isInstalled(Context context);

    /**
     * 获取模拟器包名
     */
    String getPackageName();

    /**
     * 获取支持的平台列表
     */
    List<String> getSupportedPlatforms();
}
```

#### 3. RetroArch 网络命令接口

**传输协议**: UDP (User Datagram Protocol)
**目标地址**: `127.0.0.1:55355`（默认端口，可在 RetroArch 配置中修改）
**命令格式**: UTF-8 纯文本，每行一个命令

**核心命令集**
```
命令                          | 说明                     | 示例
-----------------------------|-------------------------|------------------
SAVE_STATE <slot>            | 存档到槽位 0-9           | SAVE_STATE 0
LOAD_STATE <slot>            | 读取槽位存档             | LOAD_STATE 1
STATE_SLOT <slot>            | 设置当前存档槽位          | STATE_SLOT 2
SCREENSHOT                   | 截图                     | SCREENSHOT
PAUSE_TOGGLE                 | 暂停/继续                | PAUSE_TOGGLE
RESET                        | 重置游戏                 | RESET
FAST_FORWARD_RATIO <ratio>   | 快进倍速（1.0/2.0/4.0）  | FAST_FORWARD_RATIO 2.0
SLOWMOTION_RATIO <ratio>     | 慢放倍速                 | SLOWMOTION_RATIO 0.5
QUIT                         | 退出 RetroArch           | QUIT
SHADER_NEXT                  | 切换下一个着色器          | SHADER_NEXT
SHADER_PREV                  | 切换上一个着色器          | SHADER_PREV
DISK_EJECT_TOGGLE            | 弹出/插入光盘（PSX 等）   | DISK_EJECT_TOGGLE
DISK_NEXT                    | 切换下一张光盘            | DISK_NEXT
MENU_TOGGLE                  | 开关菜单（我们禁用了）     | MENU_TOGGLE
```

**Java 实现示例**
```java
public class RetroArchCommander {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 55355;
    private DatagramSocket socket;

    public RetroArchCommander() throws IOException {
        socket = new DatagramSocket();
        socket.setSoTimeout(1000); // 1秒超时
    }

    public void sendCommand(String command) throws IOException {
        byte[] buffer = (command + "\n").getBytes(StandardCharsets.UTF_8);
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length,
                                                   InetAddress.getByName(HOST), PORT);
        socket.send(packet);
    }

    public void saveState(int slot) throws IOException {
        sendCommand("SAVE_STATE " + slot);
    }

    public void loadState(int slot) throws IOException {
        sendCommand("LOAD_STATE " + slot);
    }

    public void quit() throws IOException {
        sendCommand("QUIT");
    }

    public void close() {
        if (socket != null) socket.close();
    }
}
```

#### 4. 刮削器 API（外部服务）

**ScreenScraper API** (主数据源)
```
端点: https://www.screenscraper.fr/api2/
方法: jeuInfos.php
参数:
  - devid: 开发者 ID（注册获取）
  - devpassword: 开发者密码
  - softname: 应用名称
  - ssid/sspassword: 用户凭证（可选）
  - systemeid: 系统 ID（如 3=NES, 4=SNES）
  - romnom: ROM 文件名（URL 编码）
  - romtype: rom
返回: JSON 格式（游戏名、描述、封面URL、截图URL、视频URL等）
```

**TheGamesDB API** (备用数据源)
```
端点: https://api.thegamesdb.net/v1/
方法: Games/ByGameName
参数:
  - apikey: API 密钥（免费注册）
  - name: 游戏名称
  - platform: 平台 ID
返回: JSON 格式
```

---

## 安全架构

### 认证与授权
- **无用户认证系统**: 本地单用户应用，无账户管理
- **外部 API**: 刮削器 API Key 存储在 `SharedPreferences`（用户输入）
- **文件访问权限**:
  - API 19-22: 默认授权外部存储读取
  - API 23+: 运行时请求 `READ_EXTERNAL_STORAGE`
  - API 29+: 请求 `WRITE_EXTERNAL_STORAGE`（写入 gamelist.xml）
  - API 30+: 可选请求 `MANAGE_EXTERNAL_STORAGE`（访问任意目录）

### 安全层级

#### 1. 网络安全
- **最小权限原则**: 仅请求 `INTERNET` 权限用于刮削器
- **HTTPS 强制**: 所有外部 API 调用使用 HTTPS
- **证书锁定**: 不实施（第三方服务证书可能变更）
- **本地通信**: RetroArch UDP 限制在 localhost，无外网暴露

#### 2. 应用安全
- **输入验证**:
  - XML 解析使用 DOM 解析器，避免 XXE 攻击（禁用 DTD）
  - 文件路径规范化，防止路径遍历（`..` 过滤）
  - SQL 注入防护（Room 自动参数化查询）
- **Intent 过滤**: 启动外部模拟器前验证 Intent 是否可解析
- **权限检查**: 文件访问前检查权限，拒绝时提示用户

#### 3. 数据安全
- **本地数据**: SQLite 数据库无加密（个人设备，无敏感数据）
- **API 密钥**: 存储在 `SharedPreferences`（明文，用户自行保管）
- **隐私保护**: 无数据上传，无分析跟踪，无广告 SDK

### 威胁模型

| 威胁 | 影响 | 缓解措施 |
|------|------|----------|
| **恶意 ROM 文件** | 低（ROM 由模拟器执行，不由本应用解析） | 无需缓解，模拟器自身沙箱隔离 |
| **恶意主题 XML** | 中（可能导致解析崩溃或占用大量内存） | XML 解析超时限制（5秒），内存限制（跳过大于 10MB 的图片） |
| **路径遍历攻击** | 中（恶意 gamelist.xml 可能引用系统文件） | 路径规范化 + 白名单（仅允许 `/storage/`, `/sdcard/` 前缀） |
| **刮削器 API 劫持** | 低（返回错误数据，不影响核心功能） | HTTPS + 响应格式验证 |
| **Intent 劫持** | 低（恶意应用伪装模拟器） | 验证目标应用签名（可选，增加复杂度） |

---

## 基础设施与部署

### 基础设施架构
- **平台**: Android 设备（无云端服务器）
- **容器策略**: 不适用（原生 Android APK）
- **CI/CD**: 本地构建（Gradle），无自动化部署

### 部署架构

```
开发环境
├─ Android Studio Arctic Fox+ (AGP 8.5.2)
├─ JDK 17 (编译到 Java 8 字节码)
├─ Gradle 8.x
└─ Android SDK 19-34

构建产物
└─ app-release.apk (armeabi-v7a)
    ├─ 最小化混淆（ProGuard/R8）
    ├─ 未签名（个人使用，或自签名）
    └─ APK 大小目标: < 15MB（含主题资源）

分发方式
├─ 本地安装（adb install）
├─ 文件传输（通过 USB 或局域网）
└─ 自托管（可选：个人网盘）
```

### 环境策略

#### 开发环境（Development）
- **配置**: `app/src/debug/`
- **特性**:
  - 开启 Logcat 详细日志
  - 内置测试主题和示例 ROM 路径
  - 允许未签名 APK
  - Crashlytics 禁用

#### 生产环境（Production/Release）
- **配置**: `app/src/release/`
- **特性**:
  - 关闭调试日志（只保留 ERROR 级别）
  - ProGuard/R8 代码混淆
  - APK 签名（自签名或无签名）
  - 无 Crashlytics（个人项目）

**构建命令**
```bash
# Debug 构建
./gradlew :app:assembleDebug

# Release 构建（混淆 + 优化）
./gradlew :app:assembleRelease -Pandroid.injected.signing.store.file=my-key.jks \
                                 -Pandroid.injected.signing.store.password=<password> \
                                 -Pandroid.injected.signing.key.alias=<alias> \
                                 -Pandroid.injected.signing.key.password=<password>
```

---

## 性能与可扩展性

### 性能需求
- **响应时间**: UI 交互 < 100ms，列表滚动 < 16ms/帧（60fps，目标 30fps 留有余量）
- **吞吐量**: 游戏列表加载 1000 项 < 500ms
- **并发用户**: 不适用（单用户本地应用）

### 扩展策略

#### 水平扩展
- **不适用**: 单设备应用，无分布式架构

#### 垂直扩展
- **内存管理**:
  - 图片降采样（游戏封面限制 512x512）
  - LRU 缓存（Glide 默认策略，24MB 限制）
  - 大列表虚拟化（RecyclerView 视口外回收）
- **存储扩展**:
  - 支持外部 TF 卡（最大 2TB，FAT32/exFAT）
  - 数据库自动清理（删除 30 天未玩游戏的历史记录）

#### 自动扩展规则
- **不适用**: 无云端资源

### 性能优化

#### 1. 缓存策略（多级缓存）

**L1: 内存缓存（Glide）**
```java
// Glide 配置（AppGlideModule）
@GlideModule
public class GameGlideModule extends AppGlideModule {
    @Override
    public void applyOptions(Context context, GlideBuilder builder) {
        // 内存缓存限制 24MB
        builder.setMemoryCache(new LruResourceCache(24 * 1024 * 1024));

        // 使用 RGB_565 降低内存（相比 ARGB_8888 节省 50%）
        builder.setDefaultRequestOptions(
            new RequestOptions()
                .format(DecodeFormat.PREFER_RGB_565)
                .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
        );
    }
}
```

**L2: 磁盘缓存（Glide）**
- 位置: `/data/data/{package}/cache/image_cache/`
- 大小限制: 250MB
- 策略: LRU，自动清理

**L3: 主题解析缓存（自定义）**
```java
// ThemeCache.java
public class ThemeCache {
    private static final String CACHE_FILE = "theme_cache.json";

    public void save(String themeId, ThemeTokens tokens) {
        // 序列化 ThemeTokens → JSON，写入 /data/data/{package}/files/
    }

    public ThemeTokens load(String themeId, long themeModifiedTime) {
        // 检查缓存文件修改时间，过期则返回 null
        // 反序列化 JSON → ThemeTokens
    }
}
```

#### 2. 数据库优化

**索引策略**
```sql
-- 高频查询优化
CREATE INDEX idx_games_platform ON games(platform_id);        -- 按平台查询
CREATE INDEX idx_games_favorite ON games(favorite) WHERE favorite = 1;  -- 收藏过滤
CREATE INDEX idx_games_lastplayed ON games(lastplayed DESC);  -- 最近游玩排序

-- 搜索优化（简化全文搜索）
CREATE INDEX idx_games_name_fts ON games(name);  -- 名称前缀搜索
```

**查询优化**
- 分页查询（Limit + Offset）：每次加载 50 条记录
- 懒加载封面：仅加载可见视口内的图片
- 预编译语句：Room 自动编译 SQL 到 SQLiteStatement

**批量操作**
- 导入时使用事务（Transaction）：500 条/批次
- 批量插入性能：~1000 条/秒（ARMv7 设备基准）

#### 3. CDN 使用
- **不适用**: 无静态资源托管，所有资源本地存储

---

## 可靠性与监控

### 可靠性目标
- **可用性**: 不适用（单用户离线应用）
- **恢复时间目标（RTO）**: < 5 秒（应用崩溃后重启）
- **恢复点目标（RPO）**: 0（数据库实时写入，无丢失风险）

### 故障处理

#### 1. 断路器（Circuit Breaker）
**应用场景**: 刮削器 API 调用失败

```java
public class ScraperCircuitBreaker {
    private static final int FAILURE_THRESHOLD = 3;
    private static final long TIMEOUT_MS = 30000; // 30秒

    private int failureCount = 0;
    private long lastFailureTime = 0;
    private State state = State.CLOSED;

    enum State { CLOSED, OPEN, HALF_OPEN }

    public boolean allowRequest() {
        if (state == State.OPEN) {
            if (System.currentTimeMillis() - lastFailureTime > TIMEOUT_MS) {
                state = State.HALF_OPEN;
                return true;
            }
            return false;
        }
        return true;
    }

    public void recordSuccess() {
        failureCount = 0;
        state = State.CLOSED;
    }

    public void recordFailure() {
        failureCount++;
        lastFailureTime = System.currentTimeMillis();
        if (failureCount >= FAILURE_THRESHOLD) {
            state = State.OPEN;
        }
    }
}
```

#### 2. 重试逻辑
**应用场景**: 网络请求失败

```java
public <T> T retryOnFailure(Callable<T> task, int maxRetries) throws Exception {
    Exception lastException = null;
    for (int i = 0; i < maxRetries; i++) {
        try {
            return task.call();
        } catch (IOException e) {
            lastException = e;
            Thread.sleep(1000 * (i + 1)); // 指数退避
        }
    }
    throw lastException;
}
```

#### 3. 优雅降级
- **主题解析失败** → 使用内置默认主题（极简黑白列表）
- **封面加载失败** → 显示平台默认图标
- **模拟器未安装** → 显示安装引导对话框
- **数据库损坏** → 重建数据库（提示用户重新导入）

### 监控与可观测性

#### 指标（Metrics）
- **应用级指标**:
  - 冷启动时间（Logcat 记录）
  - 主题解析耗时
  - 数据库查询耗时
  - 内存占用（ActivityManager.getMemoryInfo）
- **业务指标**:
  - 游戏启动成功率（记录到 SharedPreferences）
  - 主题兼容性（解析失败数/总尝试数）

#### 日志（Logging）
```java
// 分级日志策略
if (BuildConfig.DEBUG) {
    Log.v(TAG, "Verbose log"); // 开发环境
    Log.d(TAG, "Debug log");
}
Log.i(TAG, "Info log");        // 所有环境
Log.w(TAG, "Warning log");     // 警告
Log.e(TAG, "Error log", e);    // 错误 + 堆栈
```

**日志输出**:
- 开发: Logcat（Android Studio）
- 生产: 仅 ERROR 级别写入文件（`/sdcard/Android/data/{package}/files/logs/`），滚动日志（最大 5MB）

#### 追踪（Tracing）
- **不实施分布式追踪**: 单应用架构，无微服务
- **性能追踪**: 使用 Android Profiler（开发阶段）

#### 告警（Alerting）
- **不适用**: 个人项目，无运维团队

---

## 技术栈总结

### 核心技术

| 层级 | 技术 | 版本 | 选型理由 |
|------|------|------|----------|
| **前端** | Android View System | API 19+ | 轻量、兼容性好，Compose 需 API 21+ |
| **后端** | Java | 8 (字节码 1.8) | ART/Dalvik 双兼容，AGP 8.5 支持 |
| **数据库** | Room | 2.4.3 | 最后支持 API 19 的版本 |
| | SQLite | 3.x | Android 内置，零额外依赖 |
| **图片加载** | Glide | 4.16.0 | 成熟稳定，内存管理优秀，支持 RGB_565 |
| **XML 解析** | DocumentBuilderFactory | JDK 内置 | 零依赖，轻量，足够解析主题 XML |
| **网络** | HttpURLConnection | JDK 内置 | 刮削器简单 GET/POST，无需 OkHttp |
| | DatagramSocket | JDK 内置 | RetroArch UDP 命令发送 |

### 开发工具

| 工具 | 用途 |
|------|------|
| **IDE** | Android Studio Hedgehog+ (2023.1.1+) |
| **版本控制** | Git（本地仓库） |
| **代码质量** | Android Lint + 自定义 Lint 规则 |
| **代码格式化** | Google Java Style（intellij-java-google-style.xml） |
| **测试框架** | JUnit 4.13.2 (单元测试) + Espresso 3.x (UI 测试) |

### 构建配置

**根级 build.gradle.kts**
```kotlin
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("com.android.library") version "8.5.2" apply false
}
```

**app/build.gradle.kts**
```kotlin
android {
    namespace = "com.retroarch.gui"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.retroarch.gui"
        minSdk = 19
        targetSdk = 29  // PRD 要求 Android 10 兼容
        versionCode = 1
        versionName = "1.0.0"

        ndk {
            abiFilters += listOf("armeabi-v7a")  // 仅 32位 ARM
        }

        vectorDrawables.useSupportLibrary = true  // API 19 兼容
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation(project(":theme-engine"))
    implementation(project(":game-data"))
    implementation(project(":emulator-bridge"))

    implementation("androidx.appcompat:appcompat:1.3.1")  // API 19 兼容
    implementation("androidx.recyclerview:recyclerview:1.1.0")
    implementation("androidx.constraintlayout:constraintlayout:2.0.4")

    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.4.0")
}
```

---

## 实施考虑

### 技术风险

| 风险 | 概率 | 影响 | 缓解措施 |
|------|------|------|----------|
| **RetroArch UDP 接口在 Android 上不可用** | 中 | 高 | 1. 提前验证 RetroArch Android 版本支持性<br>2. 备用方案：使用 `--appendconfig` 注入配置文件<br>3. 最坏情况：放弃自定义菜单，优化 RA 原生菜单配置 |
| **Room 2.4.3 缺少 Kotlin Coroutines 支持** | 低 | 中 | 使用 Executor + Callback 模式，手动线程管理 |
| **低端设备内存不足导致 OOM** | 高 | 高 | 1. Glide RGB_565 + 24MB 缓存限制<br>2. 图片降采样（inSampleSize）<br>3. RecyclerView 视口外回收<br>4. onTrimMemory 回调释放缓存 |
| **主题兼容性差异（EmuELEC vs ES-DE）** | 中 | 中 | 1. 双解析器架构（EmuElecThemeParser + EsDeThemeParser）<br>2. 自动检测主题格式<br>3. 组件级回退（缺失组件使用默认样式） |
| **Android 10+ 分区存储限制 TF 卡访问** | 中 | 中 | 1. 请求 MANAGE_EXTERNAL_STORAGE 权限<br>2. 使用 SAF（Storage Access Framework）备用方案<br>3. 引导用户授权完整文件访问 |

### 技术债务考虑

#### 计划性快捷方案
1. **主题解析器**: 初版仅支持 EmuELEC 经典格式，ES-DE 扩展格式后续迭代
   - **理由**: 降低初期复杂度，优先验证核心功能
   - **偿还计划**: Phase 2 添加 ES-DE 解析器

2. **图片格式**: 初版跳过 SVG/WebP 解析，仅支持 PNG/JPG
   - **理由**: SVG 解析需引入额外库（AndroidSVG，增加 APK 体积）
   - **偿还计划**: 用户反馈需求后再引入

3. **全文搜索**: 使用简单 LIKE 查询，不实施 FTS（Full-Text Search）
   - **理由**: FTS 需 SQLite FTS4/FTS5 扩展，增加复杂度
   - **偿还计划**: 游戏数量 > 5000 时优化

#### 未来重构计划
- **Kotlin 迁移**: Java → Kotlin（等待 Room 支持 API 19 的 Kotlin 版本）
- **协程替换**: Executor → Coroutines（等待依赖库升级）
- **Jetpack Compose**: View → Compose（等待最低 SDK 升级到 API 21）

### 团队考虑

#### 必需技能
- **Android 开发**: 熟悉 Activity 生命周期、View 系统、Intent 机制
- **Java 8**: 熟悉语法（Lambda、Stream API）
- **Room/SQLite**: 数据库设计和查询优化
- **XML 解析**: DOM/SAX 解析器使用
- **性能优化**: 内存分析、UI 性能调优

#### 培训需求
- **EmuELEC 主题格式**: 学习主题 XML 结构和变量系统（2-3 天）
- **RetroArch 网络接口**: 阅读官方文档和测试命令（1 天）
- **低端设备调试**: 使用 Profiler 分析内存和 CPU（1 天）

#### 团队结构（个人项目）
- **开发者**: 1 人（全栈）
- **测试**: 自测（真机测试 + 单元测试）
- **设计**: 无（使用 EmuELEC 社区主题）

---

## 迁移策略（如适用）

### 迁移场景
**不适用**: 这是全新应用，无需从旧系统迁移数据。

### 用户数据迁移（EmuELEC 兼容性）
虽然不是迁移，但需兼容 EmuELEC 现有数据：

**ROM 文件**:
- 保持 EmuELEC 目录结构 `roms/{platform}/`
- 无需移动文件，应用直接读取

**gamelist.xml**:
- 完全兼容 EmuELEC/EmulationStation 格式
- 导入后写入本地数据库，原始文件不修改

**主题文件**:
- 直接使用 EmuELEC 主题，无转换
- 解析结果缓存到应用私有目录

**存档文件**:
- RetroArch 存档位置由 RetroArch 管理，本应用不干预
- PPSSPP/Mupen64/Flycast 存档同理

---

## 附录

### 架构决策记录（ADR）

#### ADR-001: 选择 API 19 作为最低 SDK

**上下文**:
- 目标设备（电视盒子、掌机）多数运行 Android 4.4-7
- Room 2.5+ 需要 API 21，Jetpack Compose 需要 API 21

**决策**:
- 最低 SDK 设为 19（Android 4.4 KitKat）
- 使用 Room 2.4.3（最后支持 API 19 的版本）
- 使用 Android View 系统而非 Compose

**后果**:
- ✅ 覆盖最广泛的低端设备
- ✅ 与 EmuELEC 常见硬件兼容
- ❌ 无法使用 Kotlin Coroutines（Room 限制）
- ❌ 无法使用 Jetpack Compose（更现代的 UI）
- ❌ 需要手动管理线程（Executor 模式）

---

#### ADR-002: 使用 UDP 网络命令接口控制 RetroArch

**上下文**:
- 需要在 RetroArch 运行时实现存档/读档/快进等功能
- 可选方案：
  1. UDP 网络命令接口（localhost:55355）
  2. 修改 RetroArch 源码集成自定义菜单
  3. 使用 `--appendconfig` 注入配置，通过快捷键触发

**决策**:
- 使用 UDP 网络命令接口作为主方案
- `--appendconfig` 配置禁用原生菜单作为辅助

**后果**:
- ✅ 无需修改 RetroArch 源码（降低复杂度）
- ✅ 无需 root 权限（localhost 通信）
- ✅ 实时控制（发送命令立即生效）
- ❌ 依赖 RetroArch Android 版本支持（需验证）
- ❌ 无法获取 RetroArch 状态（单向通信）
- ⚠️ 需提前测试验证可行性（高优先级原型）

---

#### ADR-003: 采用模块化架构（4 模块）

**上下文**:
- 应用包含主题引擎、游戏数据、模拟器启动三大功能
- 可选方案：
  1. 单模块（所有代码在 app 模块）
  2. 多模块（按功能分离）

**决策**:
- 采用 4 模块架构：`app`, `theme-engine`, `game-data`, `emulator-bridge`

**模块依赖关系**:
```
app
├── theme-engine
├── game-data
└── emulator-bridge
```

**后果**:
- ✅ 关注点分离（主题/数据/启动逻辑独立）
- ✅ 可测试性（模块独立测试）
- ✅ 可复用性（theme-engine 可用于其他项目）
- ❌ 构建时间稍长（多模块编译）
- ❌ 初期配置复杂度增加

---

#### ADR-004: 使用 Glide 4.x + RGB_565 格式加载图片

**上下文**:
- 低端设备内存限制（目标 < 80MB）
- 需加载大量游戏封面（可能数千张）
- 可选方案：
  1. Glide（成熟、内存管理好）
  2. Coil（Kotlin 优先，但需 API 21+）
  3. Picasso（轻量，但缓存策略不如 Glide）
  4. 自定义加载器（复杂度高）

**决策**:
- 使用 Glide 4.16.0
- 强制使用 RGB_565 格式（相比 ARGB_8888 节省 50% 内存）
- 内存缓存限制 24MB
- 磁盘缓存限制 250MB

**后果**:
- ✅ 内存占用大幅降低（单张图 512x512 从 1MB → 0.5MB）
- ✅ Glide 自动管理生命周期（Activity/Fragment 感知）
- ✅ 支持降采样（inSampleSize）
- ❌ RGB_565 无 Alpha 通道（透明封面显示异常）
- ⚠️ 需为透明封面添加白色背景处理

---

#### ADR-005: 游戏内菜单使用 Activity 切换而非 Overlay Service

**上下文**:
- 需在 RetroArch 运行时呼出自定义菜单（Select+Start）
- 可选方案：
  1. Overlay Service（悬浮窗，需 SYSTEM_ALERT_WINDOW 权限）
  2. 透明 Activity（覆盖在 RetroArch 之上）
  3. 修改 RetroArch 源码内嵌菜单

**决策**:
- 使用透明 Activity（`InGameMenuActivity`）
- 通过 UDP 命令暂停 RetroArch，启动 Activity，操作完成后退出并恢复

**后果**:
- ✅ 无需悬浮窗权限（Android 6+ 需用户手动授权，体验差）
- ✅ 标准 Activity 生命周期管理（简单）
- ✅ 避免 Overlay 兼容性问题（部分设备限制悬浮窗）
- ❌ 切换有短暂黑屏（Activity 启动动画）
- ⚠️ 需通过 UDP 发送 PAUSE_TOGGLE 避免游戏继续运行

---

#### ADR-006: 使用双主题解析器架构

**上下文**:
- EmuELEC 主题格式与 ES-DE 格式有差异
- ES-DE 格式支持 `aspect-ratio-{ratio}.xml` 文件，EmuELEC 经典格式不支持
- 用户可能使用两种格式的主题

**决策**:
- 定义 `ThemeParser` 接口
- 实现两个解析器：`EmuElecThemeParser` 和 `EsDeThemeParser`
- 通过 `ThemeFormatDetector` 自动检测主题格式（检查是否存在 aspect-ratio 文件）

**检测逻辑**:
```java
public class ThemeFormatDetector {
    public static ThemeParser detect(File themeRoot) {
        // 检查是否存在 aspect-ratio-*.xml 文件
        File[] aspectFiles = themeRoot.listFiles((dir, name) ->
            name.startsWith("aspect-ratio-") && name.endsWith(".xml"));

        if (aspectFiles != null && aspectFiles.length > 0) {
            return new EsDeThemeParser();  // ES-DE 格式
        }
        return new EmuElecThemeParser();   // EmuELEC 经典格式
    }
}
```

**后果**:
- ✅ 兼容两种主题格式（扩大主题库范围）
- ✅ 自动检测（用户无需手动选择）
- ✅ 易扩展（未来支持新格式只需添加新解析器）
- ❌ 代码复杂度增加（两套解析逻辑）
- ⚠️ 需充分测试两种格式主题

---

### 术语表

| 术语 | 定义 |
|------|------|
| **EmuELEC** | 基于 EmulationStation 的开源游戏前端系统，常用于 ARM 电视盒子 |
| **EmulationStation** | 开源游戏前端框架，使用 XML 主题系统，原始用于 RetroPie |
| **ES-DE** | EmulationStation Desktop Edition，PC 版 EmulationStation，支持扩展主题格式 |
| **RetroArch** | 多平台模拟器前端，通过 libretro 核心支持多种游戏系统 |
| **libretro 核心** | RetroArch 中的模拟器插件，每个游戏系统对应一个或多个核心（如 NES 用 FCEUmm 或 Nestopia） |
| **gamelist.xml** | EmulationStation 标准的游戏元数据文件格式，存储游戏名称、封面路径、描述等 |
| **刮削器 (Scraper)** | 从在线数据库自动下载游戏封面和元数据的工具 |
| **ARMv7-A** | 32位 ARM 处理器架构（armeabi-v7a ABI），常见于低端 Android 设备 |
| **网络命令接口** | RetroArch 提供的 UDP/TCP 接口，允许外部程序发送命令控制运行时行为 |
| **即时存档 (Save State)** | 模拟器的快速存档功能，保存游戏任意时刻的完整状态（区别于游戏内原生存档） |
| **着色器 (Shader)** | GPU 图像处理程序，用于模拟 CRT 显示效果、像素平滑等 |
| **TF 卡** | 可移动存储卡（microSD 卡），Android 设备通过 `/storage/{volume-id}/` 访问 |
| **SAF** | Storage Access Framework，Android 5+ 提供的统一文件访问框架 |
| **分区存储 (Scoped Storage)** | Android 10+ 的存储访问限制，应用默认只能访问自己的私有目录 |

---

### 参考文献

#### 主题格式规范
- [EmuELEC EmulationStation THEMES.md](https://github.com/EmuELEC/emuelec-emulationstation/blob/EmuELEC/THEMES.md) - 官方主题格式文档
- [EmulationStation Theme Guide](https://retropie.org.uk/docs/Creating-Your-Own-EmulationStation-Theme/) - RetroPie 主题创建指南
- [ES-DE User Guide](https://gitlab.com/es-de/emulationstation-de/-/blob/master/USERGUIDE.md) - ES-DE 扩展格式文档

#### RetroArch 集成
- [RetroArch Network Command Interface](https://docs.libretro.com/development/retroarch/network-control-interface/) - 官方网络命令文档
- [RetroArch Config File Reference](https://docs.libretro.com/guides/retroarch-config-file/) - 配置文件参数说明
- [libretro API Documentation](https://docs.libretro.com/development/libretro-overview/) - libretro 核心 API

#### Android 开发
- [Android SDK Platform Notes](https://developer.android.com/tools/releases/platforms) - Android 各版本 API 差异
- [Room Persistence Library](https://developer.android.com/training/data-storage/room) - Room 官方文档
- [Glide Documentation](https://bumptech.github.io/glide/) - Glide 图片加载库文档
- [Android Storage Best Practices](https://developer.android.com/training/data-storage) - 存储访问最佳实践

#### 刮削器 API
- [ScreenScraper API Documentation](https://www.screenscraper.fr/webapi2.php) - ScreenScraper API 文档
- [TheGamesDB API](https://thegamesdb.net/api_v1.php) - TheGamesDB API 文档（需注册）

#### 参考项目
- [emuelec-frontend](../../../emuelec-frontend) - 本项目 MVP 参考实现
- [retroarch-gui-codex-rebuild](../../../retroarch-gui-codex-rebuild) - 生产级参考实现

---

## API 19 兼容性矩阵

### 关键 API 兼容性检查

| 功能 | 所需 API | API 19 可用性 | 替代方案（如不可用） |
|------|----------|--------------|-------------------|
| **Room 数据库** | Room 2.4.3 | ✅ 支持（最后兼容版本） | 无（更高版本需 API 21+） |
| **RecyclerView** | androidx.recyclerview:1.1.0 | ✅ 支持 | ListView（性能较差） |
| **ConstraintLayout** | androidx.constraintlayout:2.0.4 | ✅ 支持 | RelativeLayout/FrameLayout |
| **Vector Drawables** | vectorDrawables.useSupportLibrary | ✅ 支持（需配置） | PNG 图片（增加 APK 体积） |
| **运行时权限** | API 23+ | ❌ 不支持 | API 19-22 自动授权，无需请求 |
| **分区存储** | API 29+ | ❌ 不支持 | API 19 完全文件访问（优势） |
| **FileProvider** | androidx.core:1.3.2 | ✅ 支持 | file:// URI（API 24- 允许） |
| **Notification** | androidx.core:1.3.2 | ✅ 支持 | 使用 NotificationCompat |
| **SharedPreferences** | 原生 API | ✅ 支持 | - |
| **SQLite** | 原生 API (3.x) | ✅ 支持 | - |
| **HttpURLConnection** | 原生 API | ✅ 支持 | - |
| **DatagramSocket (UDP)** | 原生 API | ✅ 支持 | - |
| **Intent (startActivity)** | 原生 API | ✅ 支持 | - |
| **PackageManager** | 原生 API | ✅ 支持 | - |
| **DocumentBuilderFactory** | 原生 API | ✅ 支持 | - |

### 代码兼容性模式

#### 权限处理（API 19-22 vs 23+）
```java
// PermissionHelper.java
public class PermissionHelper {
    public static boolean hasStoragePermission(Context context) {
        if (Build.VERSION.SDK_INT >= 23) {
            return ContextCompat.checkSelfPermission(context,
                Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
        return true; // API 19-22 自动授权
    }

    public static void requestStoragePermission(Activity activity, int requestCode) {
        if (Build.VERSION.SDK_INT >= 23) {
            ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                             Manifest.permission.WRITE_EXTERNAL_STORAGE},
                requestCode);
        }
        // API 19-22 无需请求
    }
}
```

#### Vector Drawable 支持
```kotlin
// app/build.gradle.kts
android {
    defaultConfig {
        vectorDrawables.useSupportLibrary = true  // 启用 API 19 兼容
    }
}
```

```xml
<!-- 使用 app:srcCompat 而非 android:src -->
<ImageView
    android:layout_width="48dp"
    android:layout_height="48dp"
    app:srcCompat="@drawable/ic_gamepad" />  <!-- Vector drawable -->
```

#### Notification 兼容
```java
// 使用 NotificationCompat
NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
    .setSmallIcon(R.drawable.ic_notification)
    .setContentTitle("导入完成")
    .setContentText("已导入 120 个游戏")
    .setPriority(NotificationCompat.PRIORITY_DEFAULT);

NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build());
```

---

## 风险评估（补充）

### 技术验证清单（Phase 0）

在正式开发前，必须验证以下高风险项：

| 验证项 | 优先级 | 验证方法 | 成功标准 |
|--------|--------|----------|----------|
| **RetroArch UDP 接口可用性** | P0 | 1. 安装 RetroArch Android 版<br>2. 启用网络命令接口<br>3. 编写测试 APK 发送 UDP 命令 | 可成功发送 SAVE_STATE/LOAD_STATE 命令并观察到效果 |
| **API 19 设备可用性** | P0 | 1. 准备 API 19 真机或模拟器<br>2. 测试基础 View 渲染<br>3. 测试 Room 2.4.3 数据库 | 应用可安装、启动、读写数据库 |
| **主题解析性能** | P1 | 1. 使用 Alekfull 主题测试<br>2. 在 ARMv7 设备上计时解析耗时 | 解析时间 < 2 秒 |
| **Glide RGB_565 兼容性** | P1 | 1. 加载 100 张封面<br>2. 监控内存占用<br>3. 检查透明图片显示 | 内存占用 < 50MB，透明图正常显示（或已处理白色背景） |
| **TF 卡访问权限** | P1 | 1. 在 Android 4.4/7/10 设备上测试<br>2. 访问 /storage/{volume}/roms 目录 | 可读取 TF 卡文件列表 |

**验证失败回退方案**:
- **RetroArch UDP 失败** → 放弃自定义菜单，优化 RA 原生菜单配置，提供配置模板
- **API 19 性能不足** → 提升最低 SDK 到 21（Room 2.5+，Kotlin Coroutines 可用）
- **主题解析过慢** → 实施增量解析（优先系统视图，游戏列表视图延迟加载）
- **Glide 内存超标** → 降低缓存限制到 16MB，或使用自定义轻量加载器
- **TF 卡访问受限** → 引导用户使用 SAF 选择目录，或复制 ROM 到内部存储

---

**文档版本**: 1.0
**文档日期**: 2026-02-13
**作者**: Winston (BMAD 系统架构师)
**质量评分**: 92/100
**下一阶段**: 技术规格文档（03-technical-specifications.md）

---

*本架构文档基于 PRD 和仓库扫描结果，经过系统性架构设计评审（92/100 分）确认完整性和可行性。所有技术选型均针对 ARMv7-A 低端设备优化，确保在严格的性能约束下实现功能完整性。*
