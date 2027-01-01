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

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

/**
 * 全项目动效规格（material3 1.4.0 下 MotionScheme 为 internal 不可用，退回 tween）。
 *
 * 顶层函数形式（而非直接读 MaterialTheme）：composable 与普通 lambda 都能调用。
 *
 * 选型约定：`spatial*` = 位置/尺寸/缩放/旋转；`effects*` = 透明度/颜色。
 * `*Default` = 进入与常规变化；`*Fast` = 退出与小范围变化。
 */

/** 移位/尺寸/缩放/旋转的默认规格（进入） */
fun <T> spatialDefault(): FiniteAnimationSpec<T> = tween(durationMillis = 300, easing = FastOutSlowInEasing)

/** 移位/尺寸/缩放/旋转的快速规格（退出、小范围变化） */
fun <T> spatialFast(): FiniteAnimationSpec<T> = tween(durationMillis = 150, easing = FastOutSlowInEasing)

/** 透明度/颜色的默认规格（进入） */
fun <T> effectsDefault(): FiniteAnimationSpec<T> = tween(durationMillis = 300)

/** 透明度/颜色的快速规格（退出、小范围变化） */
fun <T> effectsFast(): FiniteAnimationSpec<T> = tween(durationMillis = 150)
