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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.ui.theme.ThemeController
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import io.github.neoruaa.glasmio.ui.GlasmioSwitch

/**
 * 「主题与外观 → 液态玻璃」设置分区：
 * - 总开关（Glasmio liquidGlassEnabled）
 * - 玻璃强度（Glasmio glassDiffusion，0=通透 .. 1=磨砂）
 * - 降低透明度（reduceTransparency）
 * - 按背景自适应明暗（adaptiveColorScheme）
 *
 * 全部读写 ThemeController（SharedPreferences 持久化），Compose 重组后立即生效。
 * 控件直接用 Glasmio 自带的开关/滑块，放在 GlasmioCard 玻璃卡片里（卡片背景会自动成为控件的采样源）。
 */
@Composable
fun GlassSettingsSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.section_liquid_glass),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        GlasmioCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // 总开关
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.glass_enabled_title),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.glass_enabled_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    GlasmioSwitch(
                        checked = ThemeController.liquidGlassEnabled,
                        onCheckedChange = { ThemeController.setLiquidGlassEnabled(context, it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 玻璃强度
                Text(
                    text = stringResource(R.string.glass_strength_title),
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.glass_strength_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlasmioSlider(
                    value = ThemeController.glassDiffusion,
                    onValueChange = { ThemeController.previewGlassDiffusion(it) },
                    onValueChangeFinished = {
                        ThemeController.setGlassDiffusion(context, ThemeController.glassDiffusion)
                    },
                    valueRange = 0f..1f,
                    enabled = ThemeController.liquidGlassEnabled && !ThemeController.glassReduceTransparency,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 降低透明度
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.glass_reduce_transparency_title),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.glass_reduce_transparency_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    GlasmioSwitch(
                        checked = ThemeController.glassReduceTransparency,
                        onCheckedChange = { ThemeController.setGlassReduceTransparency(context, it) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 按背景自适应明暗
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.glass_adaptive_title),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.glass_adaptive_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    GlasmioSwitch(
                        checked = ThemeController.glassAdaptiveColor,
                        onCheckedChange = { ThemeController.setGlassAdaptiveColor(context, it) }
                    )
                }
            }
        }
    }
}
