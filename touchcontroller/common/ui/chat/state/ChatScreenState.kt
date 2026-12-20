/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.chat.state

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import top.fifthlight.combine.core.paint.Color
import top.fifthlight.combine.core.paint.Colors
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem

@Immutable
data class ChatScreenState(
    val text: String = "",
    val lineSpacing: Int = 0,
    val textColor: Color = Colors.WHITE,
    val quickChatExpanded: Boolean = false,
    val quickChatItems: PersistentList<QuickChatItem> = persistentListOf(),
)
