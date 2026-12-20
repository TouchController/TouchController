/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.quickchat.holder

import kotlinx.collections.immutable.PersistentList
import kotlinx.coroutines.flow.StateFlow
import top.fifthlight.mergetools.api.ExpectFactory
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem

interface QuickChatHolder {
    val items: StateFlow<PersistentList<QuickChatItem>>

    fun load()

    fun update(editor: (PersistentList<QuickChatItem>) -> PersistentList<QuickChatItem>)

    @ExpectFactory
    interface Factory {
        fun of(): QuickChatHolder
    }

    companion object: QuickChatHolder by QuickChatHolderFactory.of()
}
