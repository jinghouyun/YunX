# YunX（云析）构建说明

本仓库是 [CYQawa/YunX](https://github.com/CYQawa/YunX) 的 fork，`glasmio-ui` 分支在做 **iOS 27 液态玻璃 UI 改造**（Glasmio 0.1.8）。

## 一键构建 debug APK

```bash
./build-apk.sh
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

## 构建环境要求

- JDK 21
- Android SDK：`platforms/android-37.1`、`build-tools/37.0.0`、`platform-tools`

云主机 vm 上已装好（如换机器需重装）：

- JDK 21：`/home/user/.local/jdk-21`
- SDK：`/home/user/.local/android-sdk`

## 手动构建（等价命令）

```bash
unset HTTP_PROXY HTTPS_PROXY http_proxy https_proxy ALL_PROXY all_proxy
export JAVA_HOME=/home/user/.local/jdk-21
export ANDROID_HOME=/home/user/.local/android-sdk
export ANDROID_SDK_ROOT=/home/user/.local/android-sdk
export YUNX_USE_MIRROR=false
./gradlew :app:assembleDebug --console=plain --max-workers=1 --no-daemon
```

> 说明：云主机是 2 核 / 3.9G 内存、无 swap，必须 `--no-daemon --max-workers=1` 防 OOM；代理变量会导致 sdkmanager 报 `MalformedURLException`，先 unset。

## 工具链版本

| 项 | 值 |
|---|---|
| AGP | 9.4.1 |
| Gradle | 9.6.0 |
| Kotlin | 2.4.21 |
| KSP | 2.3.16 |
| Room | 2.8.5 |
| compileSdk | 37（minorApiLevel=1） |
| minSdk | 31 |
| targetSdk | 37 |
| Java | 21 |
| Compose BOM | 2026.09.00 |
| material3 | 1.4.0 |
| Glasmio | 0.1.8 |

## 关键约定

- AGP 9 内置 Kotlin：只保留 `org.jetbrains.kotlin.plugin.compose` 插件，已移除 `kotlin.android`。
- `gradle.properties` 需含 `android.builtInKotlin=true`、`android.newDsl=true`。
- `compileSdk` 新写法：`compileSdk { version = release(37) { minorApiLevel = 1 } }`。
- material3 固定在 1.4.0（Glasmio 要求），不能用 1.5.0-alpha 的 Expressive API，否则与 foundation 1.12.1 二进制冲突、启动即崩。
