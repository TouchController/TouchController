/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.chat.state

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem

@Immutable
data class QuickChatEditDialogState(
    val items: PersistentList<QuickChatItem> = persistentListOf(),
    val selectedIndex: Int? = null,
) {
    val selectedItem: QuickChatItem?
        get() = selectedIndex?.let { items.getOrNull(it) }

    val canDelete: Boolean
        get() = selectedIndex != null && selectedIndex in items.indices

    val canMoveUp: Boolean
        get() = selectedIndex != null && selectedIndex > 0 && selectedIndex in items.indices

    val canMoveDown: Boolean
        get() = selectedIndex != null && selectedIndex >= 0 && selectedIndex < items.lastIndex
}
