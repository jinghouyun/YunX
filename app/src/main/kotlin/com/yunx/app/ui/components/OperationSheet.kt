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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.yunx.app.ui.rememberGlobalSnackbarHostState
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioSheetState
import io.github.neoruaa.glasmio.ui.GlasmioSheetValue
import io.github.neoruaa.glasmio.ui.rememberGlasmioSheetState

internal val LocalFileOperationBusy = staticCompositionLocalOf { false }

/** 在状态迁移前阻止隐藏，避免只拦截回调后面板已经消失。 */
@Composable
internal fun rememberOperationSheetState(busy: Boolean): GlasmioSheetState {
    val currentBusy by rememberUpdatedState(busy)
    return rememberGlasmioSheetState(
        skipPartiallyExpanded = true,
        dragEnabled = !currentBusy,
        confirmValueChange = { it != GlasmioSheetValue.Hidden || !currentBusy }
    )
}

@Composable
internal fun OperationSheet(
    busy: Boolean,
    onDismiss: () -> Unit,
    sheetState: GlasmioSheetState = rememberOperationSheetState(busy),
    content: @Composable ColumnScope.() -> Unit
) {
    GlasmioBottomSheet(
        sheetState = sheetState,
        onDismissRequest = { if (!busy) onDismiss() },
        dismissOnBackPress = !busy,
        dismissOnClickOutside = !busy,
        skipPartiallyExpanded = true,
        fitContent = true,
    ) {
        CompositionLocalProvider(LocalFileOperationBusy provides busy) {
            Column(Modifier.weight(1f, fill = false)) { content() }
            SnackbarHost(rememberGlobalSnackbarHostState())
        }
    }
}
