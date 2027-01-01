/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.yunx.app.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost

/**
 * 液态玻璃（Glasmio）接入辅助。
 *
 * Glasmio 0.1.8 的版本基线就是本项目的工具链：compose-bom 2026.09.00 / foundation 1.12.1 /
 * material3 1.4.0（见 glasmio 各模块 build.gradle.kts），因此不需要调整 Compose 版本。
 */
@Composable
fun currentGlassAppearance(): GlassAppearance = GlassAppearance(
    liquidGlassEnabled = ThemeController.liquidGlassEnabled,
    reduceTransparency = ThemeController.glassReduceTransparency,
    adaptiveColorScheme = ThemeController.glassAdaptiveColor,
    glassDiffusion = ThemeController.glassDiffusion,
)

/**
 * 全应用根部的玻璃宿主：
 * - [GlasmioBackdropHost] 把「被采样的背景」与「玻璃控件覆盖层」分成两层；
 * - 这里用主题的 groupedBackground 作为纯色采样源 —— 玻璃控件在它上方做模糊、折射与高光；
 * - 所有 Glasmio 控件（顶栏玻璃、底部导航、弹窗、设置页玻璃卡片）都必须在宿主内部才拿得到 backdrop。
 *
 * 注意：必须包在 GlasmioTheme 内部（ComposeEmptyActivityTheme 已安装）。
 */
@Composable
fun YunXGlassHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val glassColors = GlasmioTheme.colors
    GlasmioBackdropHost(
        sampledColor = glassColors.groupedBackground,
        modifier = modifier.fillMaxSize(),
    ) {
        content()
    }
}
