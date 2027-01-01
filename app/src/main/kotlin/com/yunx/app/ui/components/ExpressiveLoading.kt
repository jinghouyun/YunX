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

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * 加载 / 进度指示器封装（已从 Material 3 Expressive 退回到稳定 material3 1.4.0）。
 *
 * 为什么包一层：调用点统一走这里，将来换库 / 升级只需改本文件，不用动几十个调用点。
 *
 * 选型约定（避免同一页面里两种加载指示器风格混杂）：
 * - 独立加载态、或尺寸 ≥ 24dp 的行内加载 → [YunXLoading]
 * - 尺寸 < 24dp 的行内小 spinner（通常与 18dp 图标并排）→ 继续用 `CircularProgressIndicator`
 * - 确定进度（下载 / 容量占比等）→ [YunXWavyProgress]；不确定进度 → [YunXWavyLoading]
 */

/** 加载指示器。尺寸由 [modifier] 决定，默认 48dp。 */
@Composable
fun YunXLoading(modifier: Modifier = Modifier) {
    CircularProgressIndicator(modifier = modifier)
}

/**
 * 进度条（确定进度 0f..1f）。
 * 颜色必须显式传入——各调用点原本就各自指定了主色/错误色与轨道色。
 *
 * @param waving 保留参数（稳定版 LinearProgressIndicator 无波浪动画，暂不使用），
 *   为了不破坏既有调用点而保留。
 */
@Composable
fun YunXWavyProgress(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color,
    trackColor: Color,
    waving: Boolean = true
) {
    LinearProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        trackColor = trackColor
    )
}

/** 进度条（不确定进度）：用于"正在加载但无进度"的场景，如 WebView 页面加载。 */
@Composable
fun YunXWavyLoading(modifier: Modifier = Modifier) {
    LinearProgressIndicator(modifier = modifier)
}
