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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yunx.app.ui.theme.ThemeController
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.ui.GlasmioTopBar
import io.github.neoruaa.glasmio.ui.GlasmioTopBarStyle

/**
 * 照 Glasmio sample 的页面顶栏：底部玻璃面板（GlassSurface）+ 原生 GlasmioTopBar。
 * 子页面原本的 Material TopAppBar 全部改用它：标题字体、返回/动作按钮组与过渡都由 Glasmio 接管，
 * 样式跟随「主题与外观 → 液态玻璃 → 顶栏样式」。
 */
@Composable
fun YunXGlassTopBar(
    title: String,
    modifier: Modifier = Modifier,
    collapseProgressProvider: (() -> Float)? = null,
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Box(modifier = modifier.fillMaxWidth()) {
        GlassSurface(
            modifier = Modifier.matchParentSize(),
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        ) {}
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            GlasmioTopBar(
                title = title,
                style = GlasmioTopBarStyle.entries[
                    ThemeController.glassTopBarStyle.coerceIn(0, GlasmioTopBarStyle.entries.lastIndex)
                ],
                collapseProgressProvider = collapseProgressProvider,
                navigation = navigation,
                actions = actions,
            )
        }
    }
}
