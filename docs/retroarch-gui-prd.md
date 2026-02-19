# Product Requirements Document: RetroArch GUI - EmuELEC Theme Frontend

**Version**: 1.0
**Date**: 2026-02-13
**Author**: Sarah (Product Owner)
**Quality Score**: 91/100

---

## Executive Summary

本项目旨在为低端 ARM7 32位 Android 设备（Android 7-10）从零构建一个游戏前端应用。该前端能完整解析 EmuELEC/EmulationStation 主题 XML 格式，按照主题定义渲染系统选择界面和游戏列表（支持列表、网格、轮播等视图模式）。游戏通过 RetroArch 或独立模拟器（PSP/N64/DC）启动运行，其中 RetroArch 的原生菜单将被完全替换为自定义的游戏内覆盖菜单，提供存档管理、显示设置和按键映射等功能。

整个系统以手柄/实体按键作为主要输入方式，兼容 EmuELEC 标准目录结构，适用于电视盒子和掌机等设备形态。这是一个个人项目，核心目标是功能完整且运行流畅。

---

## Problem Statement

**Current Situation**: 低端 ARM7 Android 设备缺少一个轻量、美观、手柄友好的游戏前端。现有方案（如 RetroArch 自带界面）对低端设备不够友好，且无法直接使用 EmuELEC 社区丰富的主题资源。独立运行各模拟器缺乏统一的管理和启动体验。

**Proposed Solution**: 开发一个 Android 原生应用（Java/Kotlin），完整解析 EmuELEC 主题格式来渲染 UI，统一管理和启动 RetroArch 及独立模拟器中的游戏，并提供自定义的游戏内菜单替代 RetroArch 原生菜单。

**Business Impact**: 个人项目，不追求用户量。成功标准是：在目标设备上流畅运行，功能完整，界面美观，操作便捷。

---

## Success Metrics

**Primary KPIs:**
- **启动速度**: 应用冷启动到主界面 < 3 秒（目标设备上）
- **UI 帧率**: 主题渲染和列表滚动保持 30fps+（低端设备基准）
- **主题兼容性**: 能正确解析并渲染 80%+ 的主流 EmuELEC 主题
- **游戏启动成功率**: RetroArch 和独立模拟器启动成功率 > 95%

**Validation**: 在实际 ARM7 Android 设备上进行功能测试和性能测试。

---

## User Personas

### Primary: 复古游戏玩家（个人使用）
- **Role**: 使用低端 Android 设备玩复古游戏的用户
- **Goals**: 用一个统一的、美观的界面浏览和启动游戏，享受 EmuELEC 级别的主题体验
- **Pain Points**: RetroArch 原生界面操作复杂、不够直观；低端设备性能有限需要针对性优化
- **Technical Level**: Intermediate（熟悉 ROM 管理和模拟器基本配置）

---

## User Stories & Acceptance Criteria

### Story 1: 浏览游戏系统

**As a** 复古游戏玩家
**I want to** 在主界面通过手柄浏览不同的游戏系统（NES、SNES、GBA 等）
**So that** 我能快速找到想玩的游戏平台

**Acceptance Criteria:**
- [ ] 应用启动后显示系统选择界面，按 EmuELEC 主题定义渲染（轮播/列表等）
- [ ] 手柄左右/上下方向键可在系统间导航
- [ ] 系统图标、背景、名称等元素正确从主题 XML 中加载
- [ ] 仅显示有 ROM 文件的系统

### Story 2: 浏览和选择游戏

**As a** 复古游戏玩家
**I want to** 在某个系统下浏览游戏列表并选择游戏
**So that** 我能找到并启动想玩的游戏

**Acceptance Criteria:**
- [ ] 进入系统后按主题定义显示游戏列表（basic/detailed/grid 视图）
- [ ] 显示游戏封面、名称、描述等 gamelist.xml 中的元数据
- [ ] 手柄方向键导航，A 键确认进入/启动，B 键返回
- [ ] 游戏列表支持快速滚动（长按方向键加速）

### Story 3: 启动游戏

**As a** 复古游戏玩家
**I want to** 选中游戏后一键启动
**So that** 我能尽快开始游戏

**Acceptance Criteria:**
- [ ] 普通系统（NES/SNES/GBA/MD 等）通过 RetroArch + 对应核心启动
- [ ] PSP 游戏通过 PPSSPP 独立模拟器启动
- [ ] N64 游戏通过 Mupen64Plus 独立模拟器启动
- [ ] Dreamcast 游戏通过 Reicast/Flycast 独立模拟器启动
- [ ] 启动失败时显示明确的错误提示

### Story 4: 游戏内菜单（仅 RetroArch）

**As a** 复古游戏玩家
**I want to** 在 RetroArch 运行的游戏中呼出自定义菜单
**So that** 我能方便地存档、调整画面、重新映射按键，而不用面对复杂的 RetroArch 原生菜单

**Acceptance Criteria:**
- [ ] RetroArch 原生菜单被完全禁用/隐藏
- [ ] 通过特定手柄组合键（如 Select+Start）呼出自定义覆盖菜单
- [ ] 菜单提供：即时存档/读档（多槽位）、快进/快退、暂停、重置、退出游戏
- [ ] 菜单提供：滤镜/着色器选择、画面缩放/比例调整、截图
- [ ] 菜单提供：游戏内按键重新映射
- [ ] 菜单操作不影响游戏运行状态（暂停时操作）
- [ ] 独立模拟器（PSP/N64/DC）不受此菜单影响，使用各自原生菜单

### Story 5: 收藏与历史

**As a** 复古游戏玩家
**I want to** 收藏喜欢的游戏，查看最近游玩记录
**So that** 我能快速回到常玩的游戏

**Acceptance Criteria:**
- [ ] 可将任意游戏标记为收藏/取消收藏
- [ ] 有独立的"收藏"虚拟系统入口，显示所有收藏游戏
- [ ] 自动记录游戏启动历史，有"最近游玩"虚拟系统入口
- [ ] 收藏和历史数据持久化存储

### Story 6: 搜索游戏

**As a** 复古游戏玩家
**I want to** 在所有系统中搜索游戏
**So that** 我能快速找到特定游戏而不用逐个系统翻找

**Acceptance Criteria:**
- [ ] 提供全局搜索功能，支持手柄输入的虚拟键盘
- [ ] 搜索结果跨系统显示，标注所属系统
- [ ] 支持拼音/英文模糊匹配

### Story 7: 主题管理

**As a** 复古游戏玩家
**I want to** 切换不同的 EmuELEC 主题
**So that** 我能个性化前端的外观

**Acceptance Criteria:**
- [ ] 在设置中列出所有可用主题（扫描主题目录）
- [ ] 预览并切换主题，切换后立即生效
- [ ] 支持主题的颜色方案（colorScheme）切换
- [ ] 支持字体大小配置

### Story 8: 刮削器

**As a** 复古游戏玩家
**I want to** 自动或手动获取游戏封面和元数据
**So that** 游戏列表有丰富的视觉信息

**Acceptance Criteria:**
- [ ] 支持从在线数据库（如 ScreenScraper/TheGamesDB）获取游戏信息
- [ ] 下载封面、截图、描述等元数据
- [ ] 将结果写入 gamelist.xml 格式，与 EmuELEC 兼容
- [ ] 支持单个游戏手动刮削和批量自动刮削

---

## Functional Requirements

### Core Features

**Feature 1: EmuELEC 主题引擎**
- Description: 完整解析 EmuELEC/EmulationStation 主题 XML 格式（formatVersion 4-7），渲染为 Android 原生 UI
- 支持的视图类型: system（系统选择）、basic（文本列表）、detailed/video（详细信息）、grid（网格）
- 支持的组件: carousel、textlist、image、text、rating、video、helpsystem、imagegrid/gridtile
- 变量系统: 支持 `${variable}` 替换，包括 `${system.theme}`，支持多层嵌套（最多 8 层）
- 颜色方案: 解析 colors.xml，支持 colorScheme 切换
- 分辨率适配: 解析 aspect-ratio XML，支持多种屏幕比例
- 字体: 支持主题自定义字体（TTF）加载
- 音效: 支持主题定义的导航音效
- 资源回退: SVG/WebP 优先查找 PNG/JPG 替代

**Feature 2: 游戏数据管理**
- Description: 扫描并管理 ROM 文件和游戏元数据
- 目录结构: 兼容 EmuELEC 标准 `roms/{system}/` 结构
- 存储扫描路径（按优先级）:
  1. 可移动 TF 卡 `/storage/{volume-id}/roms`
  2. 外部存储 `/storage/emulated/0/roms`
  3. `/sdcard/roms`
  4. `/storage/emulated/0/EmuELEC/roms`
- gamelist.xml 解析: 完整解析游戏名称、路径、封面、描述、开发商、发行商、类型、玩家数、发行日期、评分等字段
- 数据库: 本地 SQLite 存储游戏信息、游玩次数、最后游玩时间、收藏状态

**Feature 3: 游戏启动器**
- Description: 统一的游戏启动接口，自动选择 RetroArch 或独立模拟器
- RetroArch 集成: 通过 Intent 或命令行启动 RetroArch，传入 ROM 路径和核心参数
- 独立模拟器映射:
  - PSP → PPSSPP
  - N64 → Mupen64Plus (或 M64Plus FZ)
  - Dreamcast → Flycast (或 Reicast)
- 配置管理: 为每个系统维护默认核心/模拟器配置，支持用户覆盖
- 错误处理: 检测模拟器是否已安装，未安装时提示用户

**Feature 4: 自定义游戏内菜单（RetroArch）**
- Description: 替代 RetroArch 原生菜单的自定义覆盖层 UI
- 技术方案: 通过 RetroArch 的命令接口（network command interface）或 Android overlay 实现
- 功能模块:
  - **存档管理**: 即时存档/读档，支持多槽位（至少 10 个），显示缩略图和时间戳
  - **快进/快退**: 调整模拟速度（1x/2x/4x/暂停）
  - **显示设置**: 滤镜/着色器列表选择、画面比例调整（4:3/16:9/像素完美/拉伸）、截图
  - **按键映射**: 当前游戏的手柄按键重新绑定
  - **基础控制**: 暂停、重置、退出游戏（返回前端）
- RetroArch 配置: 启动时注入配置禁用原生菜单（`menu_driver = "null"` 或 `menu_toggle_gamepad_combo = 0`）

**Feature 5: 收藏/历史/搜索**
- Description: 游戏收藏夹、游玩历史和跨系统搜索
- 收藏: 持久化存储，显示为虚拟系统
- 历史: 自动记录，按时间排序，显示为虚拟系统
- 搜索: 手柄虚拟键盘输入，跨系统模糊搜索

**Feature 6: 主题管理**
- Description: 主题浏览、切换和配置
- 扫描主题目录列出可用主题
- 支持颜色方案和字体大小切换
- 切换后动态重新加载 UI

**Feature 7: 刮削器**
- Description: 从在线数据库获取游戏元数据
- 数据源: ScreenScraper API 或 TheGamesDB API
- 输出: 写入 gamelist.xml 格式文件
- 模式: 单个手动 + 批量自动

### Out of Scope
- 网络联机/多人在线功能
- RetroArch 成就系统集成
- 自定义主题编辑器
- ROM 下载/管理（仅管理本地已有文件）
- iOS 或其他平台支持
- 独立模拟器的游戏内菜单替换
- 触屏优化（手柄优先）

---

## Technical Constraints

### Performance
- **目标设备**: ARM7 (ARMv7-A) 32位处理器，低端 SoC（如 RK3228、Allwinner H3/H5 等）
- **内存**: 预计 512MB-2GB RAM，应用自身内存占用 < 80MB
- **启动速度**: 冷启动 < 3秒，游戏列表加载 < 1秒（已缓存数据库）
- **UI 渲染**: 列表滚动和主题动画 30fps+
- **图片加载**: 游戏封面异步加载，使用缩略图缓存，避免 OOM
- **主题解析**: 首次解析结果缓存，后续启动直接读取缓存

### Security
- 无联网账户系统，无需认证
- 刮削器 API key 需安全存储（不硬编码）
- 文件访问限制在 ROM/主题目录范围内

### Integration
- **RetroArch**: 通过 Android Intent 或命令行启动，支持参数传递（ROM 路径、核心、配置文件）；通过网络命令接口（UDP/TCP localhost）实现运行时控制（存档/读档/快进等）
- **PPSSPP**: 通过 Intent 启动，传入 ROM 路径
- **Mupen64Plus**: 通过 Intent 启动，传入 ROM 路径
- **Flycast**: 通过 Intent 启动，传入 ROM 路径
- **系统间通信**: 游戏退出后返回前端，更新游玩记录

### Technology Stack
- **语言**: Java/Kotlin（Android 原生）
- **最低 SDK**: API 24 (Android 7.0)
- **目标 SDK**: API 29 (Android 10)
- **ABI**: armeabi-v7a（32位 ARM）
- **UI 框架**: Android View 系统（非 Compose，兼容低版本）
- **数据库**: SQLite (Room)
- **图片加载**: Glide 或 Coil（支持缩略图缓存和内存管理）
- **XML 解析**: 内置 XMLPullParser（轻量）
- **构建工具**: Gradle

---

## MVP Scope & Phasing

由于用户要求完整体验，以下按实现难度和依赖关系分阶段：

### Phase 1: 核心框架（基础可用）
- EmuELEC 主题引擎（system/basic 视图）
- gamelist.xml 解析和 ROM 扫描
- RetroArch 游戏启动（基础 Intent 启动）
- 手柄导航框架
- 本地 SQLite 数据库

### Phase 2: 完整浏览体验
- 主题引擎扩展（detailed/grid 视图）
- 颜色方案和字体大小支持
- 主题切换功能
- 收藏/历史/搜索功能
- 独立模拟器启动（PSP/N64/DC）

### Phase 3: 游戏内菜单
- RetroArch 原生菜单禁用
- 自定义覆盖菜单 UI
- 存档管理（多槽位 + 缩略图）
- 显示设置（滤镜/比例）
- 按键映射

### Phase 4: 完善与优化
- 刮削器集成
- 性能优化（低端设备针对性调优）
- 音效支持
- 视频预览支持
- 边缘情况处理和稳定性提升

---

## Risk Assessment

| Risk | Probability | Impact | Mitigation Strategy |
|------|------------|--------|---------------------|
| RetroArch 菜单替换技术可行性 | Medium | High | 调研 RetroArch network command interface 和 `--appendconfig` 方式；备选方案为 Android overlay service |
| 低端设备性能不足 | High | High | 主题资源异步加载、图片缩略图缓存、延迟初始化；避免大图同时加载 |
| EmuELEC 主题兼容性差异 | Medium | Medium | 以 formatVersion 4-7 为基准，先支持主流主题（Carbon、Supersweet），逐步扩展 |
| 独立模拟器 Intent 接口不统一 | Medium | Low | 针对每个模拟器单独实现启动适配层，提供用户自定义启动参数选项 |
| Android 7-10 存储权限差异 | High | Medium | 使用 SAF（Storage Access Framework）兼容方案，或请求 MANAGE_EXTERNAL_STORAGE（Android 10+） |
| 刮削器 API 限流/不可用 | Low | Low | 实现请求限流和离线缓存，支持多数据源切换 |

---

## Dependencies & Blockers

**Dependencies:**
- RetroArch APK 已安装在设备上（非内嵌）
- PPSSPP / Mupen64Plus / Flycast APK 已安装（对应系统需要时）
- EmuELEC 主题文件已放置在设备存储中
- ROM 文件已按 EmuELEC 目录结构组织

**Known Blockers:**
- RetroArch network command interface 在 Android 版本上的可用性需验证
- 低端设备上 Android overlay service 的性能表现需评估

---

## Appendix

### Glossary
- **EmuELEC**: 基于 EmulationStation 的开源游戏前端系统，常用于电视盒子
- **EmulationStation**: 开源的游戏前端框架，使用 XML 主题系统
- **RetroArch**: 多平台模拟器前端，通过 libretro 核心支持多种游戏系统
- **gamelist.xml**: EmulationStation 标准的游戏元数据文件格式
- **刮削器 (Scraper)**: 从在线数据库自动下载游戏封面和元数据的工具
- **ARM7 (ARMv7-A)**: 32位 ARM 处理器架构
- **核心 (Core)**: RetroArch 中的模拟器插件，每个游戏系统对应一个或多个核心

### EmuELEC Theme XML Structure Reference
- **格式版本**: formatVersion 4-7
- **视图类型**: system, basic, detailed, video, grid
- **组件类型**: carousel, textlist, image, text, rating, video, helpsystem, imagegrid, gridtile
- **属性**: pos, size, origin, color, path, fontSize, zIndex, alignment, fontPath
- **变量**: `${variableName}` 支持嵌套替换
- **颜色**: RRGGBB 或 RRGGBBAA 格式
- **坐标**: 0-1 归一化坐标系

### References
- [EmuELEC EmulationStation THEMES.md](https://github.com/EmuELEC/emuelec-emulationstation/blob/EmuELEC/THEMES.md)
- [EmuELEC Carbon Theme](https://github.com/EmuELEC/es-theme-EmuELEC-carbon)
- [EmulationStation Theme Guide](https://retropie.org.uk/docs/Creating-Your-Own-EmulationStation-Theme/)
- 已有项目参考: `emuelec-frontend`、`retroarch-gui-codex-rebuild`

---

*This PRD was created through interactive requirements gathering with quality scoring (91/100) to ensure comprehensive coverage of business, functional, UX, and technical dimensions.*
