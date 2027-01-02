# YunX 液态玻璃（Glasmio 0.1.8）接入进度 · NEXT-STEPS

> 面向接手这份工作的其他 AI / 后续会话。所有改动都在 `glasmio-ui` 分支。
> 构建环境与约束见文末，**动手前先读完**。

## 0. 收尾已全部完成（2027-01-01）

> 剩余项（渐变壁纸、底部弹层、弹窗、卡片、两个 Activity 的宿主）已全部落地，
> 全量 `bash build-apk.sh` → **BUILD SUCCESSFUL in 5m 12s**，Kotlin 编译 0 error。
> 下面第 3 节保留原计划文本 + 实际做法对照，供后续核对。

### 0.1 本次新增内容

| 项 | 做法 |
|---|---|
| 玻璃采样背景 | `YunXGlassHost` 改走 `GlasmioBackdropHost(sampledContent = …)`，采样层是随 `GlasmioTheme.colors.groupedBackground` 经 `lerp` 派生的四色线性渐变壁纸（深色 0xFF3D6B99/0xFF12213A/0xFF4A7FB5，浅色 0xFF7FB3E8/0xFFF4F9FD/0xFF9CC6F0），玻璃的模糊/折射这才真正可见 |
| 底部弹层 14 处 | 全部 `ModalBottomSheet` → `GlasmioBottomSheet(skipPartiallyExpanded = true, fitContent = true)`；`OperationSheet` 的 `rememberOperationSheetState` 改返回 `GlasmioSheetState`（`hide()` 仍 suspend，调用方零改动） |
| 弹窗 77 处 | 新增 `ui/components/GlassDialogs.kt` 的 `YunXGlassAlertDialog`（与 M3 `AlertDialog` 签名一一对应，内部转 `GlasmioAlertDialog`），调用处只做重命名，业务逻辑零改动；`shape/containerColor/properties` 三个 M3 参数保留签名但不再生效 |
| 卡片 55 处 | 全部 `Card(` → `GlasmioCard`；M3 的 `shape` 折叠进 `modifier.clip(shape)` 保形，`colors/elevation/border` 交给玻璃面板统一处理（这两处特殊：`SupportScreen` 的翻牌卡、`HistoryScreen` 的多选行，选中态改由内容层表达） |
| Activity 宿主 | `CrashActivity` / `FloatResolveActivity` 的 `setContent` 内补 `YunXGlassHost` |
| 未做（有意） | `GlasmioTopBar` 替换 `TopAppBar`：需重构各屏 `scrollBehavior` 管线，收益低风险高；且顶栏已套 `GlassSurface` 玻璃面板 |

### 0.2 原两步收尾（已验证）

1. **GitHub 远程分支可编译**：全新 `git clone -b glasmio-ui https://github.com/jinghouyun/YunX.git`
   后执行 `bash build-apk.sh` → `BUILD SUCCESSFUL`（2027-01-01，云主机 vm，6m32s）。
2. **本地分支已对齐远程**：`/home/user/Doubao/chats/38463147445090050/YunX` 已
   `git fetch origin glasmio-ui && git reset --hard origin/glasmio-ui`，HEAD 与远程一致
   （本地原先的 88b6919 与远程 2402056 仅换行/注释/文件权限差异，内容等价）。

## 1. 版本约束（已核实，勿再升级 Compose）

读 `/home/user/.local/glasmio-src` 源码确认：Glasmio 0.1.8 各模块编译基线就是
`compose-bom 2026.09.00` + `foundation 1.12.1` + `material3 1.4.0`，与 YunX 现有版本完全一致。
本次只把 `activity-compose` 从 1.11.0 对齐到 Glasmio 使用的 **1.13.0**（libs.versions.toml）。
- 不要升级 material3（1.5.0-alpha 系列会 `AbstractMethodError` 崩溃）。
- 不要动 `minSdk 31`。
- Glasmio 的 `glasmio-glass` 通过 `api` 暴露了 `glasmio-icons`（`SfSymbol` 等）与 `sfcompose`，
  因此不需要额外声明 icons 依赖。

## 2. 已接入的部分（本次提交，全部编译通过）

| 位置 | 改动 |
|---|---|
| `ui/theme/Theme.kt` | `ComposeEmptyActivityTheme` 最外层包 `GlasmioTheme(isDark, colorScheme, appearance = currentGlassAppearance())`，内层保留原有 `MaterialTheme(colorScheme, ExpressiveShapes, Typography)`，既有观感不变 |
| `ui/theme/GlassIntegration.kt`（新） | `currentGlassAppearance()`（读 ThemeController）与 `YunXGlassHost`（`GlasmioBackdropHost(sampledColor = GlasmioTheme.colors.groupedBackground)`） |
| `MainActivity.kt` | `setContent` 里用 `YunXGlassHost { MainScreen(...); SafetyNoticeDialog() }` 包住 |
| `data/prefs/SettingsRepository.kt` | 新增 4 个持久化项：`liquidGlassEnabled`(默认 true)、`glassDiffusion`(默认 0.5)、`glassReduceTransparency`(默认 false)、`glassAdaptiveColor`(默认 false) + `DEFAULT_GLASS_DIFFUSION` |
| `ui/theme/ThemeController.kt` | 对应 4 个 `mutableStateOf` + init 读取 + setter 落盘；`previewGlassDiffusion()` 拖动时只改内存状态，`setGlassDiffusion()` 在滑块松手时持久化 |
| `ui/components/GlassSettingsSection.kt`（新） | 「液态玻璃」设置分区：`GlasmioCard` + `GlasmioSwitch` ×3 + `GlasmioSlider`(0..1) |
| `ui/screens/ThemeScreen.kt` | 插入 `GlassSettingsSection`；页内 5 张 `Card` 换成 `GlasmioCard`（颜色选择器 Dialog 里那张没动） |
| `ui/MainScreen.kt` | 顶栏：`Box { GlassSurface(matchParentSize, 下圆角 28dp) {} ; TopAppBar(容器色 Color.Transparent) }`；竖屏底部导航：`ShortNavigationBar` → `GlasmioNavigationBar(style = Portrait, iconOverrides = 项目 Material 图标, compactProgress 恒 0)`；横屏侧边栏：`GlassSurface` + `NavigationRail(containerColor = Color.Transparent)`；两个 GitHub 弹窗 → `GlasmioAlertDialog`（Token 弹窗用 content 插槽放原 OutlinedTextField 表单；清空确认用 Destructive 按钮） |
| `ui/screens/SafetyNoticeDialog.kt` | 改为 `GlasmioAlertDialog`（保持组合挂载，`visible` 驱动；官方提示徽标改为 content 里的链接卡片，倒计时逻辑未变） |
| `ui/screens/UpdateSheet.kt` | `ModalBottomSheet` → `GlasmioBottomSheet(visible = true, fitContent = true, skipPartiallyExpanded = true)`；内部 GitHub 下载方式 `AlertDialog` → `GlasmioAlertDialog` |
| `res/values*/strings_glass.xml`（新 ×5） | 新增 9 条文案（简中 / 繁中 / en / ja / fr），独立文件避免动大 strings.xml |

## 3. 原计划清单与最终落地对照

1. **真机验证（仍待做，环境无设备）**：装到 API 33+ 真机看：
   - 启动是否正常（`GlasmioTheme` 包在 `ComposeEmptyActivityTheme` 里；`CrashActivity` / `FloatResolveActivity` 已补 `YunXGlassHost`）；
   - 顶栏玻璃在折叠滚动时的高度/圆角；
   - `GlasmioNavigationBar` 与旧 `ShortNavigationBar` 的高度差（旧 80dp，新胶囊 + navigationBarsPadding），检查内容区 `innerPadding` 是否被挡住；
   - 弹窗关闭动画：`SafetyNoticeDialog` 已按文档保持挂载；MainScreen 里两个 token 弹窗已保持挂载；`UpdateSheet` 仍是在 `if (showUpdateSheet)` 里挂载的（卸载即关，无退出动画，可改为常驻 + `visible` 参数）。
2. **其余底部弹层 → 已全部完成**：实际只有 14 处（不是约 99 处）。`OperationSheet` 先把状态机换成 `GlasmioSheetState`，其余 13 处（`HistoryScreen`、`CloudFileSheets`×3、`ResolveFileActionSheet`、`QuarkAccountSheet`、10 个账号弹层、`DriveScreen`、`DownloadEngineScreen`）逐个转换，原 `sheetNestedScroll` 防抽动逻辑弃用（Glasmio 自带 overscroll 仲裁）。
3. **其余页面卡片 → 已全部完成**：实际 55 处 / 38 文件。`GlasmioCard` 无 `shape/colors`，`shape` 统一折叠成 `modifier.clip(shape)`，`listGroupShape` 在弹层内由 Glasmio 自动分组取代。
4. **其余弹窗 → 已全部完成**：实际 77 处 / 37 文件，见 0.1 的包装器方案。已知取舍：包在 `if (showX)` 里的弹窗关闭时无退场动画（要动画需常驻 + `visible` 驱动）；`MainScreen`/`SafetyNoticeDialog`/`UpdateSheet` 三处文案用 `GlasmioAlertButtonSpec` 胶囊按钮，其余 77 处仍用项目内 M3 `TextButton`，两种风格并存。
5. **玻璃采样背景 → 已完成**：见 0.1，纯色换成四色渐变壁纸。
6. 可选项（未做）：`GlasmioTopBar` 替代 Material `TopAppBar`。

## 4. 硬约束（写进提示词）

- **构建环境**：云主机 vm，2 核 3.9G 无 swap → 必须 `--max-workers=1 --no-daemon`，且先 `unset` 全部代理变量（`HTTP_PROXY/HTTPS_PROXY/ALL_PROXY/http_proxy/https_proxy/all_proxy`）
- **工具链**：`JAVA_HOME=/home/user/.local/jdk-21`、`ANDROID_HOME=/home/user/.local/android-sdk`
- **一键脚本**：仓库根目录 `bash build-apk.sh`（会自己 unset 代理并设环境）；产物 `app/build/outputs/apk/debug/app-debug.apk`；一次全量约 3–5 分钟
- **Glasmio 源码**：`/home/user/.local/glasmio-src`（直接读它的 API 源码，别猜方法名；文档在 `docs/components.md`、`docs/backdrop.md`）
- **分支**：`glasmio-ui`；云主机上没有 GitHub 凭据（`GITHUB_TOKEN` 为空、无 credential helper、无 SSH key），所以 `git push` 用不了。推送有两条路：① 在用户本地电脑（`gh` 已登录 jinghouyun）对补丁做 `git am` 后 push；② GitHub OAuth 插件的 `push_files`（必须传**完整文件内容**，62 个文件约 1.6MB，只能分批多轮推）
- **不要动**：minSdk 31、material3 1.4.0（= compose BOM 2026.09.00、foundation 1.12.1）、已修好的 Motion / Loading / Theme 兼容写法（除非确认 Glasmio 需要）
- **每改一块就编一次**：`bash build-apk.sh`，别攒着一次性编

## 5. 本次验证记录

- 2027-01-01：fresh clone（远程 2402056）+ `build-apk.sh` → SUCCESS（6m32s）
- 2027-01-01：阶段 1（主题 + 宿主）→ SUCCESS（4m33s）
- 2027-01-01：阶段 2（顶栏/导航栏/侧栏 + 设置分区 + 3 个弹窗）→ SUCCESS（4m32s）
- 2027-01-01：阶段 3（ThemeScreen 玻璃卡片 + UpdateSheet 换 GlasmioBottomSheet）→ SUCCESS（3m04s）
- 2027-01-01：阶段 4（滑块预览不落盘 + 文案拆到 strings_glass.xml）→ SUCCESS（3m16s）
- 2027-01-01：可选项轮（按钮统一 → 首次全量 13m14s；弹窗 visible 常驻 → 增量 3m49s）→ SUCCESS，产物 `app/build/outputs/apk/debug/app-debug.apk`（187MB）
- 2027-01-02：照 sample 抄（全量顶栏 GlasmioTopBar + 液态玻璃 DIY 设置 + 壁纸预设，中途修过 IosTypography 包名 / lerp 入参）→ SUCCESS（4m45s）

### 0.3 可选项收尾（2027-01-01 第二轮，编译通过）

- **弹窗按钮统一**：`GlassDialogs.kt` 的 `YunXGlassAlertDialog` 新增 `buttons: List<GlasmioAlertButtonSpec> = emptyList()`，透传给 `GlasmioAlertDialog`；空列表时回退旧 `dismissButton/confirmButton` Row（ResolveScreen / SettingsScreen 两处无按钮加载弹窗走回退）。新增工厂 `alertButton / cancelAlertButton / destructiveAlertButton`。77 处调用中 75 处迁到胶囊按钮（2 处无按钮），原 `TextButton/Button` 的图标与保存中转圈被省略，仅保留文案与 `enabled`。
- **弹窗退场动画**：54 处 `if (cond) { YunXGlassAlertDialog(...) }` 改为常驻挂载 + `visible = cond`（Glasmio 退出动画生效），外层局部 `val` 声明一并提升；DownloadSettingsScreen 的 `options` 重名改为 `retryOptions`。仍未改（保留 `if`/`?.let` 守卫或函数式包装、无退场动画）：`HistoryScreen.pendingDeleteIds`、`MultiAccountDownloadScreen.pendingRisk`、`ResolveScreen.removing`、`DownloadSettingsScreen.speedDialog`，以及 BookmarkScreen/CloudFileSheets/DownloadEngineScreen/DownloadScreen/DownloadSettingsScreen/DriveScreen/SettingsScreen/DownloadLinkDialog/AnnouncementScreen 内以 `@Composable fun XxxDialog(...)` 包装的弹窗（依赖非空 payload，需改签名）。
- **GlasmioTopBar**：按交接单“有意未做”，未替换。
- **构建环境补充**：本机 `JAVA_HOME=/home/user/.local/jdk-21.0.13.1+2`（非 `jdk-21`）；`build-apk.sh` 里 `YUNX_USE_MIRROR=false` 首次拉依赖极慢，直接 `sh ./gradlew :app:assembleDebug` 走 settings 里的 aliyun 镜像即可；JDK 需信任环境 CA（`/home/user/.local/android-truststore.jks`，`JAVA_TOOL_OPTIONS` 指定）；SDK license 已写入 `/home/user/.local/android-sdk/licenses/`。

### 0.4 照 Glasmio sample 抄 + DIY 化（2027-01-02，编译通过）

- **顶栏全部改原生 GlasmioTopBar**：新增 `ui/components/GlassTopBar.kt` 的 `YunXGlassTopBar`（GlassSurface 底 + 状态栏内边距 + GlasmioTopBar）；`MainScreen` 主顶栏与其余 27 个文件的 28 处 Material `TopAppBar` 全部替换（Material `TopAppBar` 调用清零）。标题/动作/返回按钮槽原样迁入 `navigation` / `actions`；主顶栏保留 `collapseProgressProvider = { topAppBarState.collapsedFraction }`，其余页面为静态顶栏。
- **液态玻璃 DIY 设置（照 sample DemoSettings）**：`GlassSettingsSection` 改用 `GlasmioPreferenceGroupTitle + GlasmioGroupedList + GlasmioSwitchPreference + GlasmioListRow(trailing = GlasmioSlider / GlasmioPopUpButton)` 排布；新增 3 项持久化设置（`SettingsRepository` + `ThemeController` + `strings_glass.xml` ×5 语言）：
  - 顶栏效果：`glass_topbar_effect` 0 经典 UIKit / 1 渐进模糊（经 `YunXGlassHost` 里 `LocalGlasmioTopBarEffect` 下发）
  - 顶栏样式：`glass_topbar_style` 0..4（GlasmioTopBarStyle：默认 / 紧凑大标题 / 大标题 / 双行 / 双行居左）
  - 背景壁纸：`glass_wallpaper` 0..4（海蓝渐变 / 极光紫 / 薄荷青 / 暖阳橙 / 极简灰），`YunXGlassHost` 按预设派生渐变采样层
- 2027-01-02 第二轮：设置页行组件照 sample 抄：`SettingsItem` 内部改 `GlasmioListRow`（标题/副标题/前置图标/披露箭头），`SectionLabel`/`ThemeSectionLabel` 改 `GlasmioCardTitle` → SUCCESS（3m12s）
- 2027-01-02 第三轮（继续照 sample 抄控件）：全工程 Material `Button/TextButton/OutlinedButton/FilledTonalButton` 190 处换 `GlasmioButton`（去掉 4 处不支持的 colors/contentPadding/shape，两处主按钮给 `GlassEmphasis.Prominent`，一处错误色按钮改 `destructive = true`），`IconButton` 143 处换 `GlasmioIconButton`（共 73 个文件）；`SettingsItem` 的 checked 行改由自身渲染 `GlasmioSwitch`（去掉 2 处调用方 trailing Switch），Settings/Theme/Drive/NetworkUpdate 里带回调的 `Switch` 换 `GlasmioSwitch`。还留着：带 `onCheckedChange = null` 的行内 M3 Switch、`OutlinedTextField/TextField`（66+68 处，API 差异大需逐处改）、`FilterChip/RadioButton/Checkbox`。构建 SUCCESS（3m16s）。
- 2027-01-02 第四轮（导航栏实时模糊）：主界面竖屏 Scaffold 内容不再 `padding(innerPadding)` 全缩进——只让出顶栏高度、用 `Modifier.glassBackdropSource(navLiveBackdrop)`（`rememberLayerBackdrop()`，Box 先铺 `colorScheme.background` 再录制）把页面内容录进背板，内容延伸到屏幕底部（滚到悬浮导航条后面）；`MainBottomBar` 的 `GlasmioNavigationBar(backdrop = navLiveBackdrop)` 直接对身后真实内容做模糊/折射，不再采样壁纸渐变。四个主 Tab 增加 `bottomContentPadding` 参数（ResolveScreen 透传给 `ResolveInputContent`），列表底部补 `innerPadding.calculateBottomPadding()` 留白。构建 SUCCESS（3m）。
