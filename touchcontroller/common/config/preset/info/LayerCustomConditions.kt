/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.preset.info

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.*
import kotlin.uuid.Uuid

@Immutable
data class LayerCustomConditions(
    val conditions: PersistentList<Pair<Uuid, CustomCondition>> = persistentListOf(),
) : Iterable<Pair<Uuid, CustomCondition>> by conditions {
    private val map by lazy {
        persistentMapOf(*conditions.toTypedArray())
    }

    operator fun get(uuid: Uuid): CustomCondition? = map[uuid]

    fun set(uuid: Uuid, condition: CustomCondition) = if (uuid in map.keys) {
        val index = conditions.indexOfFirst { it.first == uuid }
        require(index >= 0)
        LayerCustomConditions(conditions.set(index, uuid to condition))
    } else {
        LayerCustomConditions(conditions + (uuid to condition))
    }

    fun remove(uuid: Uuid) = LayerCustomConditions(conditions.filter { it.first != uuid }.toPersistentList())

    operator fun plus(item: Pair<Uuid, CustomCondition>) = set(item.first, item.second)
}
