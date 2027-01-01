# YunX 液态玻璃（Glasmio 0.1.8）接入进度 · NEXT-STEPS

> 面向接手这份工作的其他 AI / 后续会话。所有改动都在 `glasmio-ui` 分支。
> 构建环境与约束见文末，**动手前先读完**。

## 0. 已完成的两步收尾（本次已验证）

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

## 3. 还没做（下一步按顺序）

1. **真机验证**：本次只做到「编译通过」，没有真机/模拟器。装到 API 33+ 真机看：
   - 启动是否正常（重点：`GlasmioTheme` 包在 `ComposeEmptyActivityTheme` 里；`CrashActivity` / `FloatResolveActivity` 没有 `YunXGlassHost`，目前不用玻璃控件所以没事，若以后在它们里用玻璃控件必须补宿主）；
   - 顶栏玻璃在折叠滚动时的高度/圆角；
   - `GlasmioNavigationBar` 与旧 `ShortNavigationBar` 的高度差（旧 80dp，新胶囊 + navigationBarsPadding），检查内容区 `innerPadding` 是否被挡住；
   - 弹窗关闭动画：`SafetyNoticeDialog` 已按文档保持挂载；MainScreen 里两个 token 弹窗已保持挂载；`UpdateSheet` 仍是在 `if (showUpdateSheet)` 里挂载的（卸载即关，无退出动画，可改为常驻 + `visible` 参数）。
2. **其余底部弹层**：全项目还有约 99 处 `ModalBottomSheet`（`ui/components/OperationSheet.kt` 是公共封装，但调用方直接持有 `SheetState` 并调 `hide()/expand()`，要换成 `GlasmioBottomSheet` 需同步改调用方的状态机，建议先改 `OperationSheet` + 一两个页面试点）。`GlasmioBottomSheet` 的 `SheetState` 是它自己的类型，不要混用 Material3 的 `SheetState`。
3. **其余页面卡片**：约 100 处 `Card(`。建议把常用行容器/卡片换成 `GlasmioCard`（注意其 content 是 `BoxScope`，不带 `shape` 参数，分组列表的 `listGroupShape` 无法直接用），从 `ResolveScreen`、`DownloadScreen`、`SettingsScreen` 的 `SettingsRow` 入手。
4. **其余弹窗**：`AlertDialog(` 还有不少（公告弹窗 `AnnouncementPopupDialog`、`CloudFileSheets`、`ResolveScreen` 等），逐个换 `GlasmioAlertDialog` 时注意：`title/message` 只能是 String，富文本放 content 插槽；富按钮用 `buttons = listOf(GlasmioAlertButtonSpec(...))`；`visible` 驱动才能有退出动画。
5. **玻璃采样背景**：现在 `YunXGlassHost` 采样纯色 `groupedBackground`，玻璃能显示高光/阴影/折射边缘，但页面是平铺纯色所以「模糊」不明显。想要 iOS 27 那种通透感，可把 `sampledContent` 换成柔和的渐变/图案壁纸，或让各页背景半透明露出采样层。
6. 可选项：`GlasmioTopBar` 替代 Material `TopAppBar`（需要重构各屏 `scrollBehavior` 参数，工作量大，暂未动）。

## 4. 硬约束（写进提示词）

- **构建环境**：云主机 vm，2 核 3.9G 无 swap → 必须 `--max-workers=1 --no-daemon`，且先 `unset` 全部代理变量（`HTTP_PROXY/HTTPS_PROXY/ALL_PROXY/http_proxy/https_proxy/all_proxy`）
- **工具链**：`JAVA_HOME=/home/user/.local/jdk-21`、`ANDROID_HOME=/home/user/.local/android-sdk`
- **一键脚本**：仓库根目录 `bash build-apk.sh`（会自己 unset 代理并设环境）；产物 `app/build/outputs/apk/debug/app-debug.apk`；一次全量约 3–5 分钟
- **Glasmio 源码**：`/home/user/.local/glasmio-src`（直接读它的 API 源码，别猜方法名；文档在 `docs/components.md`、`docs/backdrop.md`）
- **分支**：`glasmio-ui`；推 GitHub 走 GitHub OAuth 插件的 `push_files`，不要用 `git push`（没有凭据，会触发设备授权）
- **不要动**：minSdk 31、material3 1.4.0（= compose BOM 2026.09.00、foundation 1.12.1）、已修好的 Motion / Loading / Theme 兼容写法（除非确认 Glasmio 需要）
- **每改一块就编一次**：`bash build-apk.sh`，别攒着一次性编

## 5. 本次验证记录

- 2027-01-01：fresh clone（远程 2402056）+ `build-apk.sh` → SUCCESS（6m32s）
- 2027-01-01：阶段 1（主题 + 宿主）→ SUCCESS（4m33s）
- 2027-01-01：阶段 2（顶栏/导航栏/侧栏 + 设置分区 + 3 个弹窗）→ SUCCESS（4m32s）
- 2027-01-01：阶段 3（ThemeScreen 玻璃卡片 + UpdateSheet 换 GlasmioBottomSheet）→ SUCCESS（3m04s）
- 2027-01-01：阶段 4（滑块预览不落盘 + 文案拆到 strings_glass.xml）→ SUCCESS（3m16s）
