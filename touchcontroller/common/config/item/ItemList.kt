/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.item

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import top.fifthlight.combine.item.data.Item
import top.fifthlight.touchcontroller.common.gal.item.ItemDataComponentType
import top.fifthlight.touchcontroller.common.gal.item.ItemSubclass

@Immutable
data class ItemList(
    val whitelist: PersistentList<Item> = persistentListOf(),
    val blacklist: PersistentList<Item> = persistentListOf(),
    val components: PersistentList<ItemDataComponentType> = persistentListOf(),
    val subclasses: PersistentSet<ItemSubclass> = persistentSetOf(),
) {
    operator fun contains(item: Item) = when {
        blacklist.any { it.matches(item) } -> false
        whitelist.any { it.matches(item) } -> true
        components.any { item in it } -> true
        subclasses.any { item in it } -> true
        else -> false
    }
}
