# Glasmio 全局液态玻璃接入 Playbook

> 本文是给「另一个 Jetpack Compose 应用」做全局液态玻璃（iOS 27 风格）的可复用操作手册，
> 来自给 YunX（云析）做整库换肤时反复踩坑后沉淀的结论。照着顺序走，能少走大部分弯路。
>
> 配套参考：Glasmio 官方 sample 源码、YunX `glasmio-ui` 分支的同名文件。

---

## 0. 先确认工具链基线（最重要，先做）

Glasmio 对 Compose 版本非常敏感，版本不对会直接编译失败或运行期 `AbstractMethodError`。
YunX 实测可用的组合（**不要乱升**）：

| 项 | 值 |
| --- | --- |
| Glasmio | 0.1.8 |
| Compose BOM | 2026.09.00 |
| foundation | 1.12.1 |
| material3 | **1.4.0**（升 1.5.0-alpha18 会 `AbstractMethodError`） |
| minSdk | 31（Glasmio 官方文档写 API 33 起有完整原生材质，低版本自动回退模糊） |

接入前先核对这五项，否则后面所有现象都可能是版本问题。

---

## 1. 全局架构：一层「背景」+ 一层「玻璃」

Glasmio 的核心约束：**被采样的背景** 和 **玻璃控件覆盖层** 必须分层，玻璃控件绝不能放进背景层（否则会递归采样自己）。

标准宿主（YunX `ui/theme/GlassIntegration.kt` 的 `YunXGlassHost`）：

```kotlin
GlasmioBackdropHost(
    sampledContent = { /* 一张随主题派生的柔和渐变"壁纸"，玻璃模糊它才看得出层次 */ },
) {
    CompositionLocalProvider(LocalGlasmioTopBarEffect provides ...) {
        content()  // 所有页面、玻璃控件都在这层
    }
}
```

要点：
- `GlasmioTheme` 必须包在最外层（里面再包一层你自己的 `MaterialTheme`，保留原有配色/字形/形状）。
- `GlassAppearance` 的四项做成持久化设置（下面第 7 步），不要写死。
- 玻璃控件要拿到 `backdrop`，用 `GlasmioBackdropProvider(backdrop) { ... }` 下发，或走组件自身的 `backdrop` 参数。

---

## 2. 顶栏：Material TopAppBar → GlasmioTopBar

照 sample 写一个薄封装（YunX `ui/components/GlassTopBar.kt` 的 `YunXGlassTopBar`）：

```kotlin
Box(modifier = Modifier.fillMaxWidth()) {
    GlassSurface(modifier = Modifier.matchParentSize(), shape = ...) {}
    Column(Modifier.fillMaxWidth().statusBarsPadding()) {
        GlasmioTopBar(title = title, style = ..., navigation = ..., actions = ...)
    }
}
```

**两个必踩的坑：**

1. **标题空白**：`GlasmioTopBar` 的 `collapseProgress` 默认 `1f`，`=1` 才显示小标题。
   如果像 Material 那样传 `collapseProgressProvider = { topAppBarState.collapsedFraction }`，
   顶栏在展开态时该值是 `0`，标题就消失了。**不折叠的静态顶栏，直接不要传 `collapseProgressProvider`。**

2. **页面滑不动**（症状：设置页/账号页列表怎么划都不动，但主题页能滑）：
   顶栏换成 Glasmio 后，Material 的 `TopAppBarState.height` 恒为 `0`，残留的
   `exitUntilCollapsedScrollBehavior` 会把列表的滚动增量全当成"折叠顶栏"吞掉。
   **改成不消费滚动的静态实现**（见第 3 步），或干脆把列表上的 `nestedScroll(...)` 拆掉。

---

## 3. 底部导航栏（Dock）实时模糊：整套层级要照 sample 摆

这是最容易反复返工的部分。正确层级（YunX `MainScreen.kt` 竖屏分支）：

```
Box(fillMaxSize) {
    Scaffold(仅 topBar) {
        Box(fillMaxSize)
            .glassBackdropSource(liveBackdrop)   // ① 整屏录进背板
            .trackBackdropPosition(liveBackdrop) // ② 共享背板必需
            .background(页面底色)                // ③ 底色要写在这两行之后，进录制层
            .padding(top = 顶栏高度)
        { 页面内容，底部留白 = 导航条高度 }
    }
    GlasmioBackdropProvider(sharedBackdrop) {    // ④ 共享背板下发给 Dock
        MainBottomBar(backdrop = sharedBackdrop,
                      modifier = Modifier.align(Alignment.BottomCenter))  // ⑤ 悬浮在内容之上
    }
}
```

背板用共享背板：

```kotlin
val liveBackdrop = rememberLayerBackdrop()
val sharedBackdrop = rememberSharedGlassBackdrop(liveBackdrop, liveBackdrop)
```

**四个必踩的坑（症状都是"Dock 发灰/发黑"）：**

| # | 错误做法 | 现象 | 原因 |
| --- | --- | --- | --- |
| 1 | Dock 放进 `Scaffold` 的 `bottomBar` 槽 | Dock 灰黑 | 内容区在 Dock 上方就截止，背板录不到 Dock 背后 |
| 2 | 换了 `rememberSharedGlassBackdrop` 但漏 `trackBackdropPosition` | Dock 仍是灰黑 | 共享背板找不到源坐标，直接放弃采样 |
| 3 | `.background(...)` 写在 `.glassBackdropSource(...)` 前面 | Dock 发灰 | 底色没被录进背板层 |
| 4 | Dock 不用 `GlasmioBackdropProvider` 下发、也不传 `backdrop` | Dock 采到的是默认壁纸 | 玻璃拿不到真实内容背板 |

> 判断标准：Dock 应该透出**身后正在滚动的页面内容**。只透出固定渐变壁纸 = 背板接错了。

---

## 4. 弹窗：用 `buttons` 胶囊按钮 + `visible` 常驻

Material 的 `AlertDialog` 换成 Glasmio 原生弹窗时：

- 按钮用 `GlasmioAlertButtonSpec` 列表（`buttons: List<...>`），不要用旧的 `confirmButton/dismissButton` 插槽。
- 主操作默认蓝底、取消灰底、破坏性红字，用三个工厂函数区分（YunX `GlassDialogs.kt` 的 `alertButton/cancelAlertButton/destructiveAlertButton`）。
- **关闭动画**：弹窗要常驻挂载、用 `visible=` 驱动；用 `if (show)` 包着会在关闭时立即卸载、没有退场动画。

---

## 5. 控件批量替换：先统计参数差异，再动手

Material → Glasmio 的签名对不上，批量替换前先列清楚：

| Material | Glasmio 替身 | 关键差异 |
| --- | --- | --- |
| `Button/TextButton/OutlinedButton` | `GlasmioButton` | 无 `colors/shape/contentPadding`；主操作用 `GlassEmphasis.Prominent`，危险操作用 `destructive=true` |
| `IconButton` | `GlasmioIconButton` | 无 `colors` 参数；内容是 `BoxScope` |
| `Switch` | `GlasmioSwitch` | `onCheckedChange` 不可为 `null`；放可点击整行里由行组件自渲染 |
| `AlertDialog` | `GlasmioAlertDialog`（见第 4 步） | 用 `buttons` 列表 |

---

## 6. 设置页 DIY 面板：把外观做成持久化开关

用户要的是"自由可 DIY、比原版自由度还高"，不是写死一种效果。把库自带的外观参数暴露成设置项：

- `liquidGlassEnabled`（总开关，关掉保留模糊但去掉折射）
- `reduceTransparency`（降透明度，**卡顿时的一键救急**，退回不透明表面）
- `adaptiveColorScheme`（按采样背景自适应明暗）
- `glassDiffusion`（玻璃强度 0 通透 ~ 1 磨砂）
- 顶栏效果 / 顶栏样式 / 壁纸配色

用库自带的 `GlasmioGroupedList + GlasmioListRow + GlasmioSwitchPreference + GlasmioSlider + GlasmioPopUpButton` 呈现（YunX `GlassSettingsSection.kt`），全部界面文案中文化。

---

## 7. 性能与验收

- **一定用 Release（R8）包实测**：debug 包 191MB、Release 85MB，卡顿感受差一个量级。
- 共享背板（第 3 步）减少每帧重复录制/模糊，滚动帧率明显更稳。
- 真机上**截图确认每一处改动**，不要假定"编译通过=生效"。
- 验收顺序：先把**每个页面/弹窗都看一遍**再统一改，避免改一处漏一片。

---

## 高频坑速查表

| 症状 | 根因 | 修法 |
| --- | --- | --- |
| 设置/账号页滑不动 | 残留 Material 折叠 scrollBehavior | 换静态 no-op scrollBehavior 或拆 nestedScroll |
| 主界面顶栏标题空白 | collapseProgress=0 时 GlasmioTopBar 藏标题 | 不传 `collapseProgressProvider` |
| Dock 灰/黑 | 背板接错（见第 3 步四连坑） | 逐条对照第 3 步表格 |
| 全局卡顿 | 用的 debug 包 / 背板未共享 | 换 Release + 共享背板 + 降透明度开关 |
| 编译 AbstractMethodError | material3 升到 1.5.0-alpha | 锁死 material3 1.4.0 |
| 弹窗关闭无动画 | 用 `if(show)` 包裹 | 常驻挂载 + `visible=` 驱动 |

---

## 最小可复制模板

```kotlin
// 1) 主题
GlasmioTheme(isDark = dark, colorScheme = scheme, appearance = appearance) {
    MaterialTheme(colorScheme = scheme, typography = ..., shapes = ...) {
        YunXGlassHost { App() }  // 见第 1 步
    }
}

// 2) 顶栏（静态）
GlasmioTopBar(title = title, style = GlasmioTopBarStyle.Default, actions = { ... })
// 不要传 collapseProgressProvider

// 3) 滚动：静态顶栏用的空 scrollBehavior
private object StaticTopBarScrollBehavior : TopAppBarScrollBehavior {
    override val state = TopAppBarState(0f, 0f, 0f)
    override val isPinned = true
    override val snapAnimationSpec: AnimationSpec<Float> = tween()
    override val flingAnimationSpec: DecayAnimationSpec<Float>? = null
    override val nestedScrollConnection = object : NestedScrollConnection {}
}

// 4) Dock 实时模糊（完整层级见第 3 步）
val live = rememberLayerBackdrop()
val shared = rememberSharedGlassBackdrop(live, live)
```
