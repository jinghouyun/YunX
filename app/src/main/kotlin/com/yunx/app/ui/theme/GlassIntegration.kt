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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.glass.GlasmioTopBarEffect
import io.github.neoruaa.glasmio.glass.LocalGlasmioTopBarEffect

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
 * - 采样层是一张随主题色派生的柔和渐变「壁纸」——玻璃控件在它上方做模糊、折射与高光，
 *   即使页面本身是平铺纯色，玻璃也能显示出层次（iOS 27 那种通透感的来源就是背景有变化）；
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
    // 以 groupedBackground 为基色，按用户选择的壁纸配色拉出明暗与色相变化，
    // 保证玻璃的模糊 / 折射在平铺页面下也能看见层次。
    val base = glassColors.groupedBackground
    val isDark = glassColors.isDark
    // 每种预设给两组强调色（深色模式略提亮、浅色模式略降饱和），最后再与基色 lerp。
    val presetAccents: List<Pair<Color, Color>> = when (ThemeController.glassWallpaper.coerceIn(0, 4)) {
        1 -> listOf(Color(0xFF7B5CFF) to Color(0xFFB06AB3)) // 极光紫
        2 -> listOf(Color(0xFF2DD4BF) to Color(0xFF0F766E)) // 薄荷青
        3 -> listOf(Color(0xFFFB923C) to Color(0xFFF43F5E)) // 暖阳橙
        4 -> listOf(Color(0xFF8E8E93) to Color(0xFF3A3A3C)) // 极简灰
        else -> if (isDark) {
            listOf(Color(0xFF3D6B99) to Color(0xFF4A7FB5)) // 海蓝渐变（默认）
        } else {
            listOf(Color(0xFF7FB3E8) to Color(0xFF9CC6F0))
        }
    }
    val wallpaperColors: List<Color> = if (isDark) {
        listOf(
            base,
            lerp(base, presetAccents[0].first, 0.22f),
            lerp(base, Color(0xFF12213A), 0.28f),
            lerp(base, presetAccents[0].second, 0.16f),
        )
    } else {
        listOf(
            base,
            lerp(base, presetAccents[0].first, 0.16f),
            lerp(base, Color(0xFFF4F9FD), 0.45f),
            lerp(base, presetAccents[0].second, 0.13f),
        )
    }
    GlasmioBackdropHost(
        modifier = modifier.fillMaxSize(),
        sampledContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = wallpaperColors,
                            start = Offset.Zero,
                            end = Offset.Infinite,
                        )
                    )
            )
        },
    ) {
        CompositionLocalProvider(
            LocalGlasmioTopBarEffect provides if (ThemeController.glassTopBarEffect == 1) {
                GlasmioTopBarEffect.ProgressiveBlur
            } else {
                GlasmioTopBarEffect.UIKit
            }
        ) {
            content()
        }
    }
}
