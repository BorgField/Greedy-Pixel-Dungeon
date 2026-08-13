# 海克斯(Hex)强化系统——开发交接文档

> 交接日期：2026-08-13
> 上一阶段：全面重做（数据层/管理器/UI/存档/测试均已重写并验证）
> 本交接文档面向：继续开发海克斯系统的下一位 AI Agent / 开发者

---

## 1. 项目背景

- 仓库：`E:\GitHub\Greedy-Pixel-Dungeon`
- 分支：`UI-test`（当前工作分支）
- 游戏：基于 Shattered Pixel Dungeon 的深度魔改版，包名 `com.shatteredpixel.shatteredpixeldungeon`
- 技术栈：Java 8、libGDX 1.12.1、Gradle 8.13、无 JUnit 历史基础设施（本阶段新引入）
- 海克斯系统定位：测试模式（TEST_MODE 挑战）下，从英雄界面入口进入的"三选一"强化系统，数据驱动，效果阶段为"占位"（施加既有 buff）

## 2. 本阶段已完成的工作（可直接交付使用）

### 2.1 删除的死代码 / 误导产物
- `hexsystem/HexSelectionScreen.java.bak`（旧的全屏 UI 方案，API 误用，已删）
- `hexsystem/HexCard.java`（旧卡片实现，已删）
- `windows/HextechWindow.java`（旧抽象基类，多面板 Camera 方案过重，已删）
- 根目录 4 份误导文档：`HEX_SYSTEM_SUMMARY.md` / `HEX_SYSTEM_INTEGRATION.md` / `HEX_SYSTEM_QUICK_START.md` / `HEX_SYSTEM_TEST_REPORT.md`
- `core/src/main/resources/com/shatteredpixel/shatteredpixeldungeon/custom/hex/hex_augments.json`（无人引用的残留资产，已删，`resources/` 目录已随之清空删除）

### 2.2 重写的数据层
- `hexsystem/HexAugment.java`：纯数据类。字段：`id/name/desc/icon/rarity/weight` + 占位效果字段 `buff/amount/duration`。含 `writeToBundle/readFromBundle`、`getColor()`（按稀有度配色）、`equals/hashCode`（按 id）。
- `hexsystem/HexDataLoader.java`：仿 `custom/ch/boss/DR.java` 用 `Gdx.files.internal` 读资产（跨平台，Android 上优于类路径）；`Gdx.files==null` 时兜底类路径读取（便于测试）。公开 `parseJson(String)` / `parseSingleHex(JSONObject)` 供纯逻辑测试。数据文件常量 `HEX_DATA_PATH="hex/hex_data.json"`。
- 数据文件 `core/src/main/assets/hex/hex_data.json`：15 个强化（6 普通/5 稀有/4 史诗），每个含 `rarity` 与占位 `buff/amount/duration`。已修正："财富 magnet"→"财富磁铁"、"体力"→能量类描述等文案问题；每个强化 desc 已标注"（占位）"。

### 2.3 重写的管理器 `hexsystem/HexSystemManager.java`
- 单例 `getInstance()` + `resetInstance()`（供测试）。
- 状态：`hexPool`（JSON 池）、`currentOptions`（3 个选项）、`cardRefreshed[]`（每卡刷新状态）、`acquiredIds`（本局已获得）。
- 逻辑：
  - `getCurrentOptions()`：空则 `generateNewOptions()`（加权随机、不重复）。
  - `rollSingleHex()`：从池中抽取一个，排除当前选项。
  - `refreshCard(index)`：每卡本次最多一次（`MAX_REFRESHES=1`），替换后回调 `listener.onHexRefreshed(index,newHex)`。
  - `applySelected(augment)`：施加占位效果 → 记录 `acquiredIds` → 清空 `currentOptions`（下次重新抽取）→ 回调 `listener.onHexSelected(augment)`。
  - `applyEffect(Char, HexAugment)`（静态）：按 `augment.buff` 简单类名经 `Reflection.forName` 解析 buff 类；FlavourBuff 用 `Buff.append(target, clazz, duration)`，ShieldBuff 用 `setShield(amount)`，Barkskin 用 `set(level,time)`，其余直接 `Buff.append`。
  - 存档：`saveToBundle/restoreFromBundle`（键 `hexSystemData`），保存/恢复当前选项 id、刷新状态、已获得 id；无存档数据时 `reset()`。
  - `reset()`：新游戏清空全部运行态。
- 已删除旧管理器的死壳 `showSelection/hideSelection/showUI/hideUI`。

### 2.4 重写的 UI `windows/HexChoiceWindow.java`
- 独立继承 `Window`（不再依赖已删的 HextechWindow）。
- 纵向排列 3 张卡片（修复了旧 160x140 窗口 3 面板 ≈250px 的溢出问题），高度按 `TITLE_H + 3*(CARD_H+GAP)` 动态计算。
- 每卡：名称（按稀有度配色）、稀有度标签、描述、`选择`(RedButton)、`刷新`(IconButton, REPEAT 图标，每卡一次)。
- 选择 → `manager.applySelected()` → `WndMessage` 提示 → `hide()`。
- 刷新 → `manager.refreshCard(index)` → 移除旧卡重建新卡。
- 实现 `HexSelectedListener`；`destroy()` 时清空 manager 的 listener（避免悬垂引用）。
- 静态入口 `HexChoiceWindow.show()`。

### 2.5 入口 `windows/WndHero.java`（约 213-227 行）
- 原无条件 `testButton`（Icons.INFO、固定 (60,30)）已改为：`Icons.TALENT` 图标、位于 `title.right()+18` 与 itemButton 同 y、**仅 `Dungeon.isChallenged(Challenges.TEST_MODE)` 时 add**、hover 文本 `M.L(HeroStat.class,"hex_entry")`。

### 2.6 存档集成 `Dungeon.java`
- `init()`：新游戏时 `HexSystemManager.getInstance().reset()`。
- `saveGame()`：`saveToBundle(bundle)`。
- `loadGame()`：`restoreFromBundle(bundle)`。

### 2.7 消息键 `assets/messages/misc/misc_zh.properties`
- 新增 `custom.dict.herostat.hex_entry = 海克斯强化`。

### 2.8 测试（本阶段新引入）
- `core/build.gradle`：新增 `testImplementation 'junit:junit:4.13.2'` + `sourceSets.test.resources.srcDirs += 'src/main/assets'`（让测试能经类路径读到 hex_data.json）。
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/hexsystem/HexSystemManagerTest.java`：10 个用例，覆盖 JSON 解析、无效条目跳过、池加载(15)、稀有度权重、三卡不重复、刷新排除当前选项、每卡仅刷新一次、存档/读档往返、无存档重置、reset 清态。
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/hexsystem/GdxTestHelper.java`：无渲染环境下给 `Gdx.app` 打桩（GLog 依赖），使管理器逻辑可单测。

---

## 3. 验证状态

### 3.1 编译
- `gradlew :core:compileJava` → **BUILD SUCCESSFUL**
- `gradlew :core:compileTestJava` → **BUILD SUCCESSFUL**

### 3.2 测试
- `gradlew :core:test` → **10 tests, OK（全部通过）**
- 也可直接 java 命令跑：classpath = core 的 main/test classes + SPD-classes + services + assets 目录 + junit/hamcrest/json/gdx 四个 jar，入口 `org.junit.runner.JUnitCore ...HexSystemManagerTest`。

### 3.3 已知环境坑（重要）
- 本机默认 JDK 是 21（`D:\Data\JDK\jdk-21.0.7`），存在 Gradle worker 兼容问题；**需用 JDK 17**：`$env:JAVA_HOME="D:\Data\JDK\jdk-17.0.8.101-hotspot"`。
- `gradle.properties` 里 `org.gradle.jvmargs` 含转义写法（`\=`、`kotlin.daemon...`），会导致 `:core:test` 的测试 worker 报 `ClassNotFoundException: GradleWorkerMain`。**运行 test 时必须在命令行覆盖**：
  ```
  gradlew :core:test --no-daemon --max-workers=1 "-Dorg.gradle.jvmargs=-Xmx1536M"
  ```
  用干净的 jvmargs 后 `:core:test` 正常通过。
- 网络可用（mavenCentral 可达），JUnit 已缓存到 gradle modules-2。

---

## 4. 未完成 / 待办

### 4.1 ✅ 已完成（2026-08-13 续接）
1. **android 模块完整编译验证**：`gradlew :android:compileDebugJavaWithJavac` → **BUILD SUCCESSFUL**（34s）。`desktop:compileJava` 亦通过。
2. **文档重写**：已产出单份权威说明 `docs/HEX_SYSTEM.md`（含数据格式 / 架构 / TEST_MODE 入口 / 占位效果替换方向 / 测试方式 / 存档键）。
3. **陈旧引用清理**：`.cursor/rules/spd-development.mdc` 与 `docs/Agent-代码开发规范.md` 中已删 `HexCard` 的示例引用已更新为中性示例名 / 当前实际实现。

### 4.2 待办
1. **在真机/桌面端实测 UI**（需运行游戏，无法自动化）：
   - 进入 TEST_MODE 挑战 → 英雄界面右上角 TALENT 图标按钮出现。
   - 点击后弹出三卡窗口；选择一张后出现 WndMessage 且关闭。
   - 刷新按钮每卡仅一次；刷新后卡片内容更新。
   - 读档后选项/刷新状态/已获得是否恢复。
   - 占位 buff 是否真正挂到英雄身上（看 buff 栏）。

### 4.3 后续真实效果设计（占位效果的替换方向）
- 占位效果目前是把 `augment.buff` 解析为既有 buff 施加到英雄。真实效果建议改用"效果注册表/回调"，例如：
  - 被动常驻类（`hp_plus_10` 增加最大生命、`damage_plus` 伤害加成）→ 改为给英雄加一个自定义 Buff 或用 `Hero` 钩子（如 `Hero.damageRoll` 等）。
  - 需要事件触发的（`life_steal` 吸血、`boss_aura` 首领光环）→ 监听对应事件或实现自定义 Buff 的 `act()`。
- 若要扩充池子，只需在 `hex_data.json` 追加条目并配 `buff`/效果；管理器按稀有度自动加权。

---

## 5. 文件清单（当前相关）

### hexsystem 包（`core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/hexsystem/`）
| 文件 | 状态 | 说明 |
|---|---|---|
| HexAugment.java | 重写完成 | 数据类 + 序列化 |
| HexDataLoader.java | 重写完成 | Gdx.files.internal 加载 + 可测 parseJson |
| HexSystemManager.java | 重写完成 | 单例核心逻辑 + 占位效果 |
| HexSelectedListener.java | 重写完成 | 回调接口（onHexSelected / onHexRefreshed） |

### 窗口（`core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows/`）
| 文件 | 状态 | 说明 |
|---|---|---|
| HexChoiceWindow.java | 重写完成 | 三卡选择窗口（untracked，新增） |

### 集成点（已修改）
| 文件 | 改动 |
|---|---|
| `Dungeon.java` | init/saveGame/loadGame 三处接入 |
| `WndHero.java` | TEST_MODE 门控入口按钮 |
| `assets/messages/misc/misc_zh.properties` | 新增 hex_entry 键 |
| `core/build.gradle` | 新增 junit 依赖 + test resources srcDir |

### 测试（`core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/hexsystem/`）
| 文件 | 说明 |
|---|---|
| HexSystemManagerTest.java | 10 用例全通过 |
| GdxTestHelper.java | Gdx.app 桩 |

### 数据
| 文件 | 说明 |
|---|---|
| `core/src/main/assets/hex/hex_data.json` | 15 个强化 + 占位 buff 字段 |

### 已删除（git 未跟踪，不会出现在删除清单，但物理已删）
- HexSelectionScreen.java.bak / HexCard.java / HextechWindow.java
- 根目录 4 份 HEX_*.md
- resources/ 残留 hex_augments.json

---

## 6. git 状态提示
- 当前工作区（未提交）：
  - 已修改：`core/build.gradle`、`misc_zh.properties`、`Dungeon.java`、`WndHero.java`
  - 未跟踪：`.cursor/`、`core/src/main/assets/hex/`、`hexsystem/`、`HexChoiceWindow.java`、`core/src/test/`、`docs/Agent-代码开发规范.md`
- 若要提交，建议拆分为：依赖+构建（core/build.gradle）、核心系统（hexsystem + 数据 + 集成）、测试、UI 入口。
