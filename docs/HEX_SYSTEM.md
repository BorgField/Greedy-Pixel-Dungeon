# 海克斯(Hex)强化系统

> 本文档是海克斯系统的权威说明，取代早期分散的 4 份 HEX_*.md。
> 适用于：继续开发、调试、测试海克斯系统的开发者 / AI Agent。

---

## 1. 系统定位

- **仓库**：`E:\GitHub\Greedy-Pixel-Dungeon`，分支 `UI-test`
- **游戏**：基于 Shattered Pixel Dungeon 的深度魔改版，包名 `com.shatteredpixel.shatteredpixeldungeon`
- **技术栈**：Java 8 语法、libGDX 1.12.1、Gradle 8.13
- **定位**：**测试模式（TEST_MODE 挑战）**下，从英雄界面入口进入的"三选一"强化系统。
  - 数据驱动：强化条目全部写在 `hex_data.json`，无需改动代码即可扩充池子。
  - 效果阶段为"占位"：目前把 `augment.buff` 解析为既有 buff 施加到英雄（见 §6）。

---

## 2. 架构总览

```
WndHero.java (TEST_MODE 门控入口按钮)
    └─ HexChoiceWindow.show()            # 三卡选择窗口
          ├─ HexSystemManager.getInstance()  # 单例管理器
          │     ├─ HexDataLoader.loadHexData()  # 加载 JSON → hexPool
          │     ├─ getCurrentOptions()          # 加权随机三卡
          │     ├─ refreshCard(index)           # 每卡刷新一次
          │     └─ applySelected(hex)           # 施加占位效果 + 存档
          └─ HexSelectedListener                # 回调接口
Dungeon.java (init / saveGame / loadGame 集成)
```

### 关键设计决策

1. **单例管理器**：`HexSystemManager.getInstance()`，所有运行态集中在管理器，UI 只做展示与回调。
2. **UI 不存业务状态**：窗口销毁时通过 `destroy()` 清空 manager 的 listener，避免悬垂引用。
3. **数据跨平台加载**：`Gdx.files.internal` 读 assets（Android 优于类路径）；`Gdx.files==null` 时兜底类路径读取（便于无渲染测试）。
4. **池子扩充零代码**：JSON 追加条目即可，管理器按稀有度权重自动加权。

---

## 3. 数据文件格式

文件：`core/src/main/assets/hex/hex_data.json`（当前 15 个强化：6 普通 / 5 稀有 / 4 史诗）

```json
[
  {
    "id": "hp_plus_10",
    "name": "生命提升",
    "desc": "获得10点护盾",
    "icon": "hex/hp_plus.png",
    "rarity": "common",
    "buff": "Barrier",
    "amount": 10,
    "duration": 0
  },
  ...
]
```

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | string | 唯一标识符（必填，用于存档与去重） |
| `name` | string | 显示名称（必填） |
| `desc` | string | 描述（选填，默认空） |
| `icon` | string | 图标路径（占位字段，当前未使用） |
| `rarity` | string | 稀有度：`common` / `rare` / `epic`，决定配色与权重 |
| `buff` | string | 占位效果：施加的既有 buff 类简单名（如 `Adrenaline`、`Barkskin`） |
| `amount` | int | 占位效果参数：护盾量 / Barkskin 等级等 |
| `duration` | float | 占位效果参数：持续时长（秒），仅对 FlavourBuff 生效 |

### 稀有度权重（`HexAugment` 构造时自动设置）

| 稀有度 | 权重 | 颜色 |
|---|---|---|
| `common` | 6 | 白色 `0xFFFFFF` |
| `rare` | 3 | 蓝色 `0x3399FF` |
| `epic` | 1 | 紫色 `0x9933FF` |

---

## 4. 核心类说明

### 4.1 `hexsystem/HexAugment.java` — 数据类
- 纯数据字段：`id/name/desc/icon/rarity/weight` + 占位效果字段 `buff/amount/duration`。
- `writeToBundle / readFromBundle`：Bundle 序列化（当前存档未按条目单独保存，仅供未来使用）。
- `getColor()`：按稀有度返回 RGB 整数。
- `equals/hashCode`：按 `id`。

### 4.2 `hexsystem/HexDataLoader.java` — 加载器
- `loadHexData()`：`Gdx.files.internal(HEX_DATA_PATH)` 读取；无 Gdx 时类路径兜底。
- `parseJson(String)` / `parseSingleHex(JSONObject)`：公开，供纯逻辑测试。
- 常量：`HEX_DATA_PATH = "hex/hex_data.json"`。
- 无效条目（缺 `id` 或 `name`）自动跳过并 `GLog.w`。

### 4.3 `hexsystem/HexSystemManager.java` — 管理器（单例）
核心状态与方法：

| 成员 | 说明 |
|---|---|
| `hexPool` | 全局池（构造时加载一次） |
| `currentOptions` | 当前 3 个选项 |
| `cardRefreshed[]` | 每卡刷新状态（本次抽取内） |
| `acquiredIds` | 本局已获得强化 id |
| `getCurrentOptions()` | 空则 `generateNewOptions()` 加权抽取 |
| `rollSingleHex()` | 从池中抽一个，排除当前选项 |
| `refreshCard(index)` | 每卡本次最多一次（`MAX_REFRESHES=1`） |
| `applySelected(hex)` | 施加占位效果 → 记录 `acquiredIds` → 清空选项 → 回调 |
| `applyEffect(Char, HexAugment)` | 静态占位效果实现（见 §6） |
| `saveToBundle / restoreFromBundle` | 存档（键 `hexSystemData`） |
| `reset()` | 新游戏清空全部运行态 |

### 4.4 `hexsystem/HexSelectedListener.java` — 回调接口
- `onHexSelected(HexAugment)`：选中时调用（UI 在此关闭窗口）。
- `onHexRefreshed(int, HexAugment)`：刷新时调用（默认空实现）。

### 4.5 `windows/HexChoiceWindow.java` — 选择窗口
- 独立继承 `Window`（`resize(WIDTH, TITLE_H + 3*(CARD_H+GAP) + GAP)`）。
- 每卡：名称（按稀有度配色）、稀有度标签、描述、`选择`(RedButton)、`刷新`(IconButton)。
- 选择 → `applySelected()` → `WndMessage` 提示 → `hide()`。
- 刷新 → `refreshCard(index)` → 移除旧卡重建新卡。
- 实现 `HexSelectedListener`；`destroy()` 清空 manager listener。
- 静态入口 `HexChoiceWindow.show()`。

---

## 5. 入口与 TEST_MODE

- 入口位置：`windows/WndHero.java`（约 213-228 行）。
- 仅当 `Dungeon.isChallenged(Challenges.TEST_MODE)` 时 `add(testButton)`。
- 图标 `Icons.TALENT`，位于 `title.right()+18`，与 itemButton 同 y。
- hover 文本：`M.L(HeroStat.class, "hex_entry")` → 键 `custom.dict.herostat.hex_entry = 海克斯强化`（`core/src/main/assets/messages/misc/misc_zh.properties`）。

### 存档集成（`Dungeon.java`）

| 方法 | 位置 | 说明 |
|---|---|---|
| `init()` | ~289 行 | 新游戏 `HexSystemManager.getInstance().reset()` |
| `saveGame()` | ~700 行 | `saveToBundle(bundle)` |
| `loadGame()` | ~835 行 | `restoreFromBundle(bundle)` |

- 存档键：`hexSystemData`（顶层 Bundle）。
- 保存内容：当前选项 id 数组（`options`）、刷新状态（`refreshed`）、已获得 id（`acquired`）。
- 读档时无该键 → `reset()`（新游戏）。

---

## 6. 占位效果如何替换为真实效果

### 当前占位实现（`HexSystemManager.applyEffect`）

1. `Reflection.forName("...actors.buffs." + augment.buff)` 解析 buff 类。
2. 按类分支施加：
   - `FlavourBuff` → `Buff.append(target, clazz, duration)`（时长默认 30s）
   - `ShieldBuff` → `Buff.append` 后 `setShield(amount)`（护盾量默认 10）
   - `Barkskin` → `Buff.append(...).set(level, time)`（等级默认 5，时长默认 30s）
   - 其余 → `Buff.append(target, clazz)`（无参数）

### 真实效果建议方向

占位效果是一次性挂 buff。真实效果建议引入**效果注册表 / 回调**：

- **被动常驻类**（如 `hp_plus_10` 增加最大生命、`damage_plus` 伤害加成）：
  - 给英雄施加自定义 Buff（在 `act()` / `remove()` 中增减属性），或用 `Hero` 钩子（如 `Hero.damageRoll`）。
- **事件触发类**（如 `life_steal` 吸血、`boss_aura` 首领光环）：
  - 监听对应事件，或实现自定义 Buff 的 `act()` 周期性触发。
- **推荐架构**：把 `HexAugment` 的占位字段替换为"效果 ID"，管理器维护 `Map<效果ID, 效果实现>`，`applySelected` 查表调用。

> 扩充池子：只需在 `hex_data.json` 追加条目，管理器按稀有度自动加权；无需改动管理器代码。

---

## 7. 测试

### 测试文件
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/hexsystem/HexSystemManagerTest.java` — 10 个用例：
  JSON 解析、无效条目跳过、池加载(15)、稀有度权重、三卡不重复、刷新排除当前选项、每卡仅刷新一次、存档/读档往返、无存档重置、reset 清态。
- `GdxTestHelper.java` — 无渲染环境下给 `Gdx.app` 打桩（GLog 依赖）。

### 运行方式

```bash
# 本机需用 JDK 17（默认 JDK 21 与 Gradle worker 不兼容）
$env:JAVA_HOME="D:\Data\JDK\jdk-17.0.8.101-hotspot"

# 注意：gradle.properties 的 jvmargs 含转义写法，跑 test 必须命令行覆盖
.\gradlew.bat :core:test --no-daemon --max-workers=1 "-Dorg.gradle.jvmargs=-Xmx1536M"
```

### 测试环境配置（`core/build.gradle`）
- `testImplementation 'junit:junit:4.13.2'`
- `sourceSets.test.resources.srcDirs += 'src/main/assets'`（测试可经类路径读到 `hex_data.json`）

---

## 8. 文件清单

### hexsystem 包（`core/src/main/java/.../hexsystem/`）
| 文件 | 说明 |
|---|---|
| HexAugment.java | 数据类 + 序列化 |
| HexDataLoader.java | JSON 加载 + 可测 parseJson |
| HexSystemManager.java | 单例核心逻辑 + 占位效果 |
| HexSelectedListener.java | 回调接口 |

### 窗口（`core/src/main/java/.../windows/`）
| 文件 | 说明 |
|---|---|
| HexChoiceWindow.java | 三卡选择窗口 |

### 集成点
| 文件 | 改动 |
|---|---|
| `Dungeon.java` | init / saveGame / loadGame 三处接入 |
| `WndHero.java` | TEST_MODE 门控入口按钮 |
| `core/src/main/assets/messages/misc/misc_zh.properties` | `hex_entry` 键 |
| `core/build.gradle` | junit 依赖 + test resources srcDir |

### 数据
| 文件 | 说明 |
|---|---|
| `core/src/main/assets/hex/hex_data.json` | 15 个强化 + 占位 buff 字段 |

### 测试
| 文件 | 说明 |
|---|---|
| `HexSystemManagerTest.java` | 10 用例 |
| `GdxTestHelper.java` | Gdx.app 桩 |

### 已删除（无残留引用）
- `HexSelectionScreen.java.bak` / `HexCard.java` / `HextechWindow.java`
- 根目录 4 份 `HEX_*.md`、`resources/` 残留 `hex_augments.json`

---

## 9. 手动验证清单（真机/桌面）

1. 进入 TEST_MODE 挑战 → 英雄界面右上角 TALENT 图标按钮出现。
2. 点击后弹出三卡窗口；选择一张后出现 WndMessage 且关闭。
3. 刷新按钮每卡仅一次；刷新后卡片内容更新。
4. 读档后选项 / 刷新状态 / 已获得是否恢复。
5. 占位 buff 是否真正挂到英雄身上（看 buff 栏）。