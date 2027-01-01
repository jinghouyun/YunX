#!/usr/bin/env bash
# 云析 YunX 一键构建 debug APK（云主机 vm 专用）
# 用法：在仓库根目录执行  ./build-apk.sh
# 产物：app/build/outputs/apk/debug/app-debug.apk
set -euo pipefail
cd "$(dirname "$0")"

# 代理变量会导致 sdkmanager/gradle 报 MalformedURLException，必须先清掉
unset HTTP_PROXY HTTPS_PROXY http_proxy https_proxy ALL_PROXY all_proxy

# JDK21 + Android SDK（可用环境变量覆盖）
export JAVA_HOME="${JAVA_HOME:-/home/user/.local/jdk-21}"
export ANDROID_HOME="${ANDROID_HOME:-/home/user/.local/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export YUNX_USE_MIRROR=false

# 环境自检
if [ ! -x "$JAVA_HOME/bin/java" ]; then
  echo "❌ 找不到 JDK21：$JAVA_HOME/bin/java"
  exit 1
fi
if [ ! -d "$ANDROID_HOME/platforms/android-37.1" ]; then
  echo "❌ 找不到 android-37.1 平台：$ANDROID_HOME/platforms"
  exit 1
fi

# 构建：--no-daemon + 单 worker，防止这台 2核/3.9G 小机器 OOM
# 用 sh 调 gradlew，避免新 clone 下来 gradlew 没有执行权限时报错
sh ./gradlew :app:assembleDebug --console=plain --max-workers=1 --no-daemon

echo
echo "✅ 完成。APK 在：app/build/outputs/apk/debug/app-debug.apk"
