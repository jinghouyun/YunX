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

package com.yunx.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceGroupTitle
import io.github.neoruaa.glasmio.preference.GlasmioSwitchPreference
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioPopUpButton
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import io.github.neoruaa.glasmio.core.IosTypography
import com.yunx.app.R
import com.yunx.app.ui.theme.ThemeController

/**
 * 「主题与外观 → 液态玻璃」设置分区，排布照 Glasmio sample 的 DemoSettings：
 * 分组标题（GlasmioPreferenceGroupTitle）+ GlasmioGroupedList + GlasmioSwitchPreference /
 * GlasmioListRow（trailing 里放 GlasmioSlider / GlasmioPopUpButton）。
 *
 * 全部读写 ThemeController（SharedPreferences 持久化），改完立即生效：
 * - 液态玻璃效果（总开关）
 * - 玻璃强度（0 = 通透 .. 1 = 磨砂）
 * - 降低透明度
 * - 按背景自适应明暗
 * - 顶栏效果（UIKit / 渐进模糊）
 * - 顶栏样式（GlasmioTopBarStyle 五种）
 * - 背景壁纸配色（五种渐变预设，玻璃采样它）
 */
@Composable
fun GlassSettingsSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val topBarStyleLabels = listOf(
        R.string.glass_topbar_style_default,
        R.string.glass_topbar_style_compact,
        R.string.glass_topbar_style_large,
        R.string.glass_topbar_style_twoline,
        R.string.glass_topbar_style_twoline_leading,
    )
    val topBarEffectLabels = listOf(
        R.string.glass_topbar_effect_uikit,
        R.string.glass_topbar_effect_blur,
    )
    val wallpaperLabels = listOf(
        R.string.glass_wallpaper_default,
        R.string.glass_wallpaper_aurora,
        R.string.glass_wallpaper_mint,
        R.string.glass_wallpaper_sunset,
        R.string.glass_wallpaper_mono,
    )
    Column(modifier = modifier.fillMaxWidth()) {
        GlasmioPreferenceGroupTitle(stringResource(R.string.section_liquid_glass))
        GlasmioGroupedList {
            GlasmioSwitchPreference(
                title = { Text(stringResource(R.string.glass_enabled_title), style = IosTypography.body) },
                description = stringResource(R.string.glass_enabled_desc),
                checked = ThemeController.liquidGlassEnabled,
                onCheckedChange = { ThemeController.setLiquidGlassEnabled(context, it) },
                showTopSeparator = false,
            )
            GlasmioListRow(
                title = stringResource(R.string.glass_strength_title),
                subtitle = stringResource(R.string.glass_strength_desc),
                trailing = {
                    GlasmioSlider(
                        value = ThemeController.glassDiffusion,
                        onValueChange = { ThemeController.previewGlassDiffusion(it) },
                        onValueChangeFinished = {
                            ThemeController.setGlassDiffusion(context, ThemeController.glassDiffusion)
                        },
                        valueRange = 0f..1f,
                        enabled = ThemeController.liquidGlassEnabled && !ThemeController.glassReduceTransparency,
                        modifier = Modifier.width(150.dp),
                    )
                },
            )
            GlasmioSwitchPreference(
                title = { Text(stringResource(R.string.glass_reduce_transparency_title), style = IosTypography.body) },
                description = stringResource(R.string.glass_reduce_transparency_desc),
                checked = ThemeController.glassReduceTransparency,
                onCheckedChange = { ThemeController.setGlassReduceTransparency(context, it) },
            )
            GlasmioSwitchPreference(
                title = { Text(stringResource(R.string.glass_adaptive_title), style = IosTypography.body) },
                description = stringResource(R.string.glass_adaptive_desc),
                checked = ThemeController.glassAdaptiveColor,
                onCheckedChange = { ThemeController.setGlassAdaptiveColor(context, it) },
            )
            GlasmioListRow(
                title = stringResource(R.string.glass_topbar_effect_title),
                trailing = {
                    GlasmioPopUpButton(
                        selected = ThemeController.glassTopBarEffect,
                        items = topBarEffectLabels.indices.toList(),
                        onSelected = { ThemeController.setGlassTopBarEffect(context, it) },
                        label = { stringResource(topBarEffectLabels[it]) },
                    )
                },
            )
            GlasmioListRow(
                title = stringResource(R.string.glass_topbar_style_title),
                trailing = {
                    GlasmioPopUpButton(
                        selected = ThemeController.glassTopBarStyle,
                        items = topBarStyleLabels.indices.toList(),
                        onSelected = { ThemeController.setGlassTopBarStyle(context, it) },
                        label = { stringResource(topBarStyleLabels[it]) },
                    )
                },
            )
            GlasmioListRow(
                title = stringResource(R.string.glass_wallpaper_title),
                trailing = {
                    GlasmioPopUpButton(
                        selected = ThemeController.glassWallpaper,
                        items = wallpaperLabels.indices.toList(),
                        onSelected = { ThemeController.setGlassWallpaper(context, it) },
                        label = { stringResource(wallpaperLabels[it]) },
                    )
                },
            )
        }
    }
}
