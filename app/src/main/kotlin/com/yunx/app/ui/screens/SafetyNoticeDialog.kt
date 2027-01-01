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

package com.yunx.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.app.util.TextCipher
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import kotlinx.coroutines.delay

@Composable
fun SafetyNoticeDialog() {
    val context = LocalContext.current
    val lockSeconds = 2
    var visible by remember { mutableStateOf(!isAcknowledged(context)) }
    var seconds by remember { mutableIntStateOf(lockSeconds) }

    LaunchedEffect(Unit) {
        while (seconds > 0) {
            delay(1000)
            seconds--
        }
    }

    // Glasmio 液态玻璃弹窗：保持组合挂载、只切换 visible，关闭动画与背景采样才不会丢。
    GlasmioAlertDialog(
        visible = visible,
        onDismissRequest = {
            if (seconds <= 0) {
                visible = false
                acknowledge(context)
            }
        },
        title = TextCipher.dTitle,
        message = TextCipher.dBody,
        buttons = listOf(
            GlasmioAlertButtonSpec(
                label = TextCipher.dCopy,
                onClick = { copyUrl(context) },
                role = GlasmioAlertButtonRole.Cancel,
            ),
            GlasmioAlertButtonSpec(
                label = if (seconds > 0) {
                    TextCipher.dCountdown.replace("%d", seconds.toString())
                } else {
                    TextCipher.dBtn
                },
                onClick = {
                    visible = false
                    acknowledge(context)
                },
                enabled = seconds <= 0,
            ),
        ),
    ) {
        // 提示链接（原 Material 弹窗 text 里的 Surface，改用玻璃弹窗的 content 插槽）
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Text(
                text = TextCipher.dUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun isAcknowledged(context: Context): Boolean {
    return runCatching {
        context.getSharedPreferences("yunx_settings", Context.MODE_PRIVATE)
            .getBoolean(TextCipher.pNoticeFlag, false)
    }.getOrDefault(false)
}

private fun acknowledge(context: Context) {
    runCatching {
        context.getSharedPreferences("yunx_settings", Context.MODE_PRIVATE)
            .edit()
            .putBoolean(TextCipher.pNoticeFlag, true)
            .apply()
    }
}

private fun copyUrl(context: Context) {
    runCatching {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(TextCipher.dUrl, TextCipher.dUrl))
        Toast.makeText(context, TextCipher.dCopied, Toast.LENGTH_SHORT).show()
    }
}
