# iCost 4.7.2 → Android（一比一 UI 重写 · 全功能解锁 · 远程更新）

把 iOS 的 **iCost 4.7.2** 按其 App Store 官方截图逐页复刻成 Android 原生应用：

- **全功能解锁**：原版靠 StoreKit 订阅/买断的 PRO 项全部默认可用，无内购、无订阅、无广告、无登录
- **远程更新**：内置 GitHub Releases 检查 → 下载 APK → 调起安装器
- 仓库：<https://github.com/q825818504/icost-android>

| | |
|---|---|
| 安装包 | `dist/iCost-4.7.6-android-unlocked.apk`（签名 release） |
| 包名 | `com.icost.android` |
| 版本 | `4.7.6-android`（versionCode 47020） |
| 最低 / 目标 | Android 8.0 (26) / Android 14 (34) |
| 技术栈 | Kotlin · Jetpack Compose · Material3 · 原生 SQLite |

---

## 一、UI 一比一还原

对照 App Store 中国区 iCost 4.7.2 的 6 张官方截图逐页重建，不是"功能类似"，是按截图的位置、层级、字号、圆角、间距、配色复刻。

| 官方截图 | 页面 | 还原要点 |
|---|---|---|
| ①账单记录 | 首页账本明细 | `☰ / 账本 / ? / 头像`；`2023年9月 ‹ › 收支日历`；总支出卡（红点+`总支出`+32sp 大数字+`总收入·结余`+三页指示点）；按日折叠分组（`09/08 星期五` + `支出: ¥305.00 ⌄`）；账单行三段式（彩色圆图标 / 分类名+`00:52 备注`+图片缩略 / 金额+账户名）；右下橙色 FAB |
| ②统计图表 | 统计页 | `统计`+头像；`周/月/年` 分段 +`全部/范围/筛选`；`‹ 2023年9月 ›`；收支统计卡 2×2（支出·收入·结余·日均支出，每格浅灰圆角块+`›`）；支出分类详情环形图（环外百分比标注 + 环心总额）+ `支出/收入` 切换 |
| ③资产管理 | 资产页 | 左上蓝色 `+`；净资产卡（`净资产 👁` + 32sp 数字 + `总资产/总负债`，负债红字）；`资金账户  余额: ¥42,458.00 ⌄` 分组可折叠；账户卡（品牌色圆图标 + 名称 + `622X XXXX XXXX XX88` + `储蓄卡` + 金额）；`信用账户  欠款: ¥2,721.00 ⌄` + `[信用卡] N天后出账` + `可用额度` |
| ④存钱计划 | 存钱页 | `存钱`+头像；`定额存钱 / 灵活存钱` 双卡切换；计划卡（圆图标 + 名称 + `💰` + 类型胶囊 + 日期区间 + `目标金额:` + `已存金额/剩余未存` 双格 + 绿色进度条 + 百分比） |
| ⑤账单搜索 | 搜索页 | 搜索框（`🔍 全部` + 清除）+ `取消`；`时间 / 金额 / 更多 / 排序` 筛选胶囊；支出·收入·结余 三列彩色汇总；按日账单列表 |
| ⑥预算管理 | 预算页 | `< 账本   月▾   更多`；总预算卡（`2023年09月 ⌄ / 设为默认 / 合计预算` + `支出总预算` + 金额+✏ + `已用/可用`）；分类预算卡（图标+名称+橙百分比 + `剩余` + `›` + 进度条 + `预算 X | 支出 Y`） |

**设计系统**（从截图实测取值，`ui/theme/Theme.kt`）：

| 项 | 浅色 | 深色 |
|---|---|---|
| 背景 | `#FFFFFF` | `#000000` |
| 卡片 / 次级块 | `#FFFFFF` / `#F2F2F7` | `#1C1C1E` / `#2C2C2E` |
| 分割线 | `#E5E5EA` | `#38383A` |
| 主/次/三级文字 | `#000000` / `#8E8E93` / `#C7C7CC` | `#FFFFFF` / `#8E8E93` / `#48484A` |
| 支出 / 收入 / 转账 | `#FF3B30` / `#34C759` / `#007AFF` | `#FF453A` / `#30D158` / `#0A84FF` |
| 主色 | `#FF9500`（9 套可换） | 同 |

字号：页面标题 28 Bold、卡片大数字 32–34 Bold（字距 -1）、正文 15、辅助 11、分组标题 13 Medium。
圆角：大卡 16、列表卡 14、内部块 10、胶囊 5。
导航（与 iOS 版一致）：

- **底部 Tab Bar 4 个板块**：`账本` / `资产` / `统计` / `我的`
  —— 高 49dp + 导航栏安全区、顶部 0.5dp 分割线、图标 24dp / 文字 10sp、选中 `#FF9500`、未选中 `#8E8E93`
- 左上 `☰` 打开侧边抽屉：账本切换（含账本列表直接点选）+ 全部管理入口
- 右下橙色圆形 FAB：记一笔
- `我的` Tab 汇集：预算 / 存钱计划 / 账单搜索 / 周期记账 / 账户·分类·标签·账本管理 / 导出 / 设置 / 关于

### 从 1242×2208 原图逐像素实测的规格

不是"看起来差不多"，是把 App Store 原图放大到 1:1 后量出来的（1pt = 2.244px）：

| 元素 | 实测值 | 实现值 |
|---|---|---|
| 页面底色 | `#F4F4F4` | `pageBg` |
| 卡片底色 | `#FFFFFF` | `cardBg` |
| 卡片圆角 | 26px ≈ 12pt | `12.dp` |
| 主文字 / 次文字 | `#000000` / `#999999` | 同 |
| 分割线 | `#ECECEC` | 同 |
| 珊瑚红（总支出/餐饮图标） | `#EF5441` / `#F0604F` | 同 |
| 橙（交通图标） | `#F6AA51` | 同 |
| 金（页指示点） | `#FAC74E` | 同 |
| 深青（待报销标签底） | `#395B64` | 同 |
| 深色底 / 卡片 / 次级 | `#111111` / `#1C1C1C` / `#232323` | 同 |
| 页面标题「账本/资产/统计」 | 67px ≈ 30pt Bold | `30.sp` |
| 总支出大金额 | 75px ≈ 34pt Bold | `34.sp` |
| 净资产大金额 | 85px ≈ 36pt Bold | `36.sp` |
| 账单分类名 | 45px ≈ 20pt Bold | `20.sp` |
| 账单金额 | 20pt Medium | `20.sp` |
| 账单时间·备注·账户 | 15pt 灰 | `15.sp` |
| 日期分组头 | 15pt 灰 | `15.sp` |
| 统计格子标签 / 数值 | 17pt / 22pt Bold | 同 |
| 分段控件文字 | 17pt，高 38pt | 同 |
| 分类图标圆 | 40pt，彩色实心 + 白色图形 | `40.dp` |
| 账单行内边距 | 垂直 14dp / 水平 16dp | 同 |

配色与尺寸都写进了 `ui/theme/Theme.kt` 的 `IcoSemantic` / `IcoPalette`，改一处全局生效。

## 一·五、从 Assets.car 提取原版图标

界面图标不再用 Material 顶替，原版资源已经取出来（Assets.car 18.9 MB）：

`
BOMStore 容器
 → 扫描到 1937 个 bvx2 块（LZFSE 压缩流）
 → 每块前 8 字节 = [w:u16][h:u16]，前 4 字节 = compressedLen
 → lzfse.decompress() → 校验 len == w*h*4 → BGRA 重组
 → 得 1737 张位图；其中 192 张 294×294 是 2×2 图标图集
 → 切分 768 格 → 与 zh-Hans.lproj/iconTypes.plist(762) 对齐 → 760 个
 → 120px WebP（均 2.9 KB，合计 2.14 MB）打进 assets/icons/
`

同时解析出 **3922 条 rendition key**：

| 前缀 | 数量 | 含义 |
|---|---|---|
| emoji | 1362 | Emoji 图标 |
| color | 823 | 彩色图标（color_ + imageName） |
| icon | 161 | 线性图标 |
| brand | 125 | 品牌图标 |
| Currency | 110 | 货币 |
| food / daily / account | 88 / 80 / 84 | 分类与账户 |

key 表结构：[meta 16B][hash 2B+pad][key slots 16B*n]，按字母序排列。

入口：**设置 → 外观 → 原版图标库**（按分组浏览 760 个图标，全部免费）。

## 二、付费限制是怎么取消的

原版付费链路（从 4.7.2 主二进制逆向确认）：

```
SKProductsRequest / SKReceiptRefreshRequest / XYStoreReceiptVerifier / XYiTunesReceipt
Transaction.currentEntitlements()            ← StoreKit2
updateQualifyWithStoreKit2ProductIds:yearExpireDate: / serverQualifyExpireDateIfCan
isPremiumEnabled / hasIsPremiumEnabled / p_reloadVIPStatus / fetchShortVipStatus()
文案：升级永久会员、会员超值购买、恢复已购买信息、彩色图标(PRO)
```

所有高级功能最终都挂在 `isPremiumEnabled` 一个布尔上，值来自 StoreKit 收据 + 服务端资格校验。

本版处理：

1. **零计费依赖** —— `app/build.gradle.kts` 无 `billingclient`，全工程无购买/校验/恢复代码，APK 内也无相关类。
2. **显式权限层** —— `data/Feature.kt`：`ALL_UNLOCKED = true`，`isPro()` 恒 `true`；代码里不存在 `if (!isPro) 拦截`。
3. **无配额** —— 账本 / 账户 / 分类 / 标签 / 账单 / 导出次数全不限。
4. **原 PRO 项默认开放** —— 彩色图标、无限账本、多币种、完整报表、CSV/JSON 导出、周期记账、存钱计划、PIN 锁、主题配色。
5. **无广告、无登录、不联网上传**，数据只在本机 SQLite。

## 三、远程更新

`ui/update/UpdateChecker.kt`，双通道互为兜底（GitHub 匿名 API 有 60 次/小时/IP 限制，实测会命中 403）：

| 通道 | 请求 | 拿到什么 |
|---|---|---|
| 1 · API | `GET https://api.github.com/repos/q825818504/icost-android/releases/latest` | tag + 更新说明 + asset 名称/大小/下载地址 |
| 2 · 免 API | `GET /releases/latest` 不跟随重定向，读 `Location` 取 tag | 版本号 |
| 2b · 免 API | `GET /releases/expanded_assets/{tag}` 正则抓 `.apk` 链接 | 下载地址 |

API 返回非 2xx 或超时 → 自动降级到通道 2，不会因为速率限制而检查失败。

- **比较**：`tag_name`（如 `v4.7.2.1`）与当前 `versionName`（`4.7.6-android`）按数字段比较，大则提示更新
- **展示**：设置 → `更新` → `检查更新`；显示新版本号、更新说明、`下载并安装`
- **下载**：系统 `DownloadManager` → `Android/data/com.icost.android/files/Download/updates/`
- **安装**：`FileProvider` + `ACTION_VIEW` 调起系统安装器（需 `REQUEST_INSTALL_PACKAGES`）
- **降级**：下载失败时提示前往 Release 页面手动下载

权限：`INTERNET`、`ACCESS_NETWORK_STATE`、`REQUEST_INSTALL_PACKAGES`。

发布新版本时（发版流程）：

```bash
# 1. 改 app/build.gradle.kts 的 versionCode / versionName
# 2. 构建并签名
gradle assembleRelease
# 3. 打 tag 并创建 Release，把 APK 作为 asset 上传到同名 tag
#    App 端下次检查就能看到更新
```

## 四、从 IPA 抽出来的真实数据

| 来源文件 | 用途 | 量 |
|---|---|---|
| `presetCategory.plist` | 9 套分类模板：默认/旅行/宝宝/汽车/装修/宠物/婚礼/礼物/办公 | 默认组 25 一级 + 23 二级 |
| `banks.plist` | 开户银行选择器 | 506 家 / 27 组 |
| `zh-Hans.lproj/iconTypes.plist` | 线性图标目录（映射 Material Symbols） | 762 |
| `zh-Hans.lproj/colorTypes.plist` | 彩色图标目录 | 762 |
| `zh-Hans.lproj/emojiTypes.plist` | Emoji 图标目录 | 1338 |
| `rate.json` | 币种汇率基准 | 全量 |
| 主二进制 UTF-8 中文字符串 | 文案、功能命名 | 2867 条去重 |
| App Store 截图 ×6 | UI 布局/配色/字号基准 | — |

## 五、功能清单

记账：支出 / 收入 / 转账（双账户、余额联动）· 一级二级分类 · 计算器键盘（`+ -` 连算）· 备注 · 多标签 · 待报销 / 不计预算标记 · 图片附加 · 时间精确到分 · 编辑删除

账本：多账本、币种、归档、复制、切换

资产：现金/储蓄/信用卡/理财/负债/外部 6 类 · 506 家银行 · 信用额度 · 计入资产开关 · 分组折叠 · 金额隐藏
报表：分类环形图（环外百分比）、分类排行、近 12 月收支趋势、账户资产分布、收支统计 2×2

预算：总预算 + 分类预算、进度、超支红色提示、未设置态

存钱：定额 / 灵活两类计划、目标/已存/剩余、进度、日期区间

其他：收支日历（按月、按日点标记、当日汇总）、账单搜索（关键词 + 类型 + 排序）、周期记账（日/周/月/年，启动补记）、CSV 导出、JSON 全量备份恢复、PIN 锁、9 套主题色、深色模式、55 币种、远程更新

未实现（依赖 Apple 生态或无 Android 等价链路）：iCloud 同步、快捷指令智能截图/语音记账（原版靠 iOS Shortcuts + 云端 OCR）、桌面小组件、Apple Watch、Live Activity。

## 六、构建与安装

```bash
# 依赖：JDK 17+，Android SDK Platform 34 + Build-Tools 34.0.0
cd iCostAndroid
echo "sdk.dir=/path/to/android-sdk" > local.properties
gradle assembleRelease
```

签名：`app/build.gradle.kts` 的 `signingConfigs.relkey` 读取根目录 `release.keystore`（不入库）。
自己生成一份：

```bash
keytool -genkeypair -v -keystore release.keystore -alias icost \
  -keyalg RSA -keysize 2048 -validity 10950 \
  -storepass icost2026 -keypass icost2026 \
  -dname "CN=iCost Android, OU=Personal, O=iCost, L=Local, ST=Local, C=CN"
```

安装：`adb install -r dist/iCost-4.7.6-android-unlocked.apk`，或传到手机点击安装。

## 七、验收与验证

### 自动化测试：17 / 17 通过

```bash
gradle testDebugUnitTest
```

**UI 行为验收（8 项，驱动真实 AppRoot，Robolectric）**

| 用例 | 断言内容 |
|---|---|
| `bottom_bar_has_all_four_sections` | 底部同时存在 `账本`/`资产`/`统计`/`我的` 四个板块 |
| `home_shows_total_expense_card_and_bill` | 首页显示 `总支出`、`总收入` 卡片与账单行 `12:30 验收用例` |
| `switch_to_assets_tab` | 点「资产」→ 出现 `净资产`、`资金账户`、`总负债` |
| `switch_to_stats_tab` | 点「统计」→ 出现 `收支统计`、`日均支出` |
| `switch_to_mine_and_open_budget` | 点「我的」→ `数据概览`/`账户管理`/`预算`；进预算 → `支出总预算`/`已用` |
| `open_savings_from_mine` | 我的 → 存钱计划 → `灵活存钱`/`定额存钱` |
| `open_record_screen_from_fab` | 点 FAB（contentDescription `记一笔`）→ 记账页 `保存`/`选择分类`/`账户` |
| `tab_switch_back_to_ledger` | 我的 → 账本，回到首页 `总支出` |

**数据层测试（9 项，真实 Android SQLite 语义）**

建库种子 · 支出/收入/转账余额联动 · 月度聚合 · 不计预算排除 · 模板导入 · 删分类保留账单 · 计算器连算 · 金额格式 · 月份半开区间

### 构建与包体

| 项 | 结果 |
|---|---|
| `assembleDebug` / `assembleRelease` | BUILD SUCCESSFUL |
| `apksigner verify` | v2 通过，`CN=iCost Android`，RSA 2048 |
| `aapt2 dump badging` | `com.icost.android` / `4.7.6-android` / minSdk 26 / targetSdk 34 |
| release APK | 10.02 MB |
| assets | 6 个 JSON 数据集已打入 |

### 关于界面截图

本机为 Windows，Robolectric 的 native 渲染库（`nativeruntime-dist-compat:1.0.2`）**只提供 linux / mac 的 `librobolectric-nativeruntime`，没有 Windows DLL**，因此无法在本机构建环境中离屏渲染 PNG 做像素级比对。验收采用「驱动真实组件树 + 断言关键节点存在与可达」的方式，见上表。

## 八、目录

```
iCostAndroid/
├── app/src/main/
│   ├── assets/                        ← IPA 提取的预置数据
│   ├── java/com/icost/android/
│   │   ├── AppVm.kt                   全局状态 + 聚合
│   │   ├── data/{Models,Repo,Feature}.kt
│   │   ├── data/db/Db.kt              建表 + 种子（savings 表 v2）
│   │   ├── ui/
│   │   │   ├── AppRoot.kt             抽屉导航 + 路由 + 覆盖层
│   │   │   ├── home/HomeScreen.kt     ① 账本明细
│   │   │   ├── stats/StatsScreen.kt   ② 统计（环形图带标注）
│   │   │   ├── assets/AssetsScreen.kt ③ 资产
│   │   │   ├── savings/SavingsScreen.kt ④ 存钱计划
│   │   │   ├── bills/SearchScreen.kt  ⑤ 账单搜索
│   │   │   ├── manage/BudgetScreen.kt ⑥ 预算
│   │   │   ├── CalendarSheet.kt       收支日历
│   │   │   ├── record/RecordScreen.kt 记账键盘
│   │   │   ├── components/{Ios,IosBillRow,Common}.kt
│   │   │   ├── update/UpdateChecker.kt  远程更新
│   │   │   └── settings/              设置·导出·关于
│   │   └── util/{Fmt,Backup}.kt
│   └── test/…/CoreLogicTest.kt
└── README.md
```

## 九、说明

功能层重写 + UI 按官方截图复刻，用于在 Android 上获得与 iOS 版一致的记账体验并移除付费限制。未使用原 App 的位图素材（`Assets.car` 内为 CoreUI LZFSE 位图，采用 Material Symbols 线性图标体系等价替换），预置数据来自原包内的公开数据文件。
