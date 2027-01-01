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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog

/**
 * Material3 `AlertDialog` 的 Glasmio 液态玻璃替身：签名与原版一一对应，
 * 调用处只需把 `AlertDialog(` 改成 `YunXGlassAlertDialog(` 即完成玻璃化，业务逻辑零改动。
 *
 * - title 仍走 composable 插槽（Glasmio 原生 title 只收 String，这里经 [GlasmioAlertDialog.titleContent] 还原）；
 * - icon 保持原样放在标题上方（与 M3 位置一致）；
 * - 按钮统一走 [buttons]（Glasmio 原生胶囊按钮：默认蓝底、取消灰底、破坏性红字），
 *   与 `GlasmioAlertDialog` 的按钮排布 / 自动竖排 / 宽文案换行完全一致；
 * - `confirmButton` / `dismissButton` 两个 M3 插槽只为兼容旧调用保留：仅当 [buttons] 为空时才会渲染；
 * - shape / containerColor / properties 三个 M3 参数仅保留签名兼容：玻璃面板自带
 *   形状、底色与窗口属性，取值不再生效。
 *
 * 若调用处包在 `if (showX)` 里，关闭时立即卸载（无退场动画）；需要动画时
 * 应常驻挂载并用 `visible` 驱动，与 [GlasmioAlertDialog] 的约定一致。
 */
@Composable
fun YunXGlassAlertDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    title: @Composable () -> Unit = {},
    text: (@Composable () -> Unit)? = null,
    buttons: List<GlasmioAlertButtonSpec> = emptyList(),
    confirmButton: @Composable () -> Unit = {},
    dismissButton: @Composable () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") shape: Shape? = null,
    @Suppress("UNUSED_PARAMETER") containerColor: Color? = null,
    @Suppress("UNUSED_PARAMETER") properties: DialogProperties? = null,
) {
    GlasmioAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        visible = visible,
        title = "",
        buttons = buttons,
        titleContent = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                icon?.invoke()
                title()
            }
        },
    ) {
        text?.invoke()
        if (buttons.isEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                dismissButton()
                confirmButton()
            }
        }
    }
}

/**
 * 弹窗按钮的简写工厂：默认按钮（蓝底白字）——「确定 / 保存 / 删除确认」这类主操作。
 * 需要红色破坏性样式时用 [destructiveAlertButton]，取消/关闭用 [cancelAlertButton]。
 */
fun alertButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
): GlasmioAlertButtonSpec = GlasmioAlertButtonSpec(
    label = label,
    onClick = onClick,
    role = GlasmioAlertButtonRole.Default,
    enabled = enabled,
)

/** 取消 / 关闭按钮（灰底深色字）。 */
fun cancelAlertButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
): GlasmioAlertButtonSpec = GlasmioAlertButtonSpec(
    label = label,
    onClick = onClick,
    role = GlasmioAlertButtonRole.Cancel,
    enabled = enabled,
)

/** 破坏性操作按钮（红字）：删除、中断、退出登录等不可恢复动作。 */
fun destructiveAlertButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
): GlasmioAlertButtonSpec = GlasmioAlertButtonSpec(
    label = label,
    onClick = onClick,
    role = GlasmioAlertButtonRole.Destructive,
    enabled = enabled,
)
