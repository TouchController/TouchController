/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.item

import androidx.compose.runtime.Immutable
import top.fifthlight.combine.item.data.ItemStack
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.input.ConditionInput
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.gal.player.Hand
import top.fifthlight.touchcontroller.common.gal.player.PlayerHandle

sealed interface HeldItemCondition : Condition {
    val items: ItemList

    fun getHeldItem(player: PlayerHandle): ItemStack?

    override fun isFulfilled(input: ConditionInput): Boolean {
        val item = input.playerHandle?.let(::getHeldItem) ?: return false
        return item.item in items
    }
}

@Immutable
data class MainHandItemCondition(
    override val items: ItemList = ItemList(),
) : HeldItemCondition {
    override fun getHeldItem(player: PlayerHandle) =
        player.getItemOnHand(Hand.MAIN).takeUnless { it.isEmpty }
}

@Immutable
data class OffHandItemCondition(
    override val items: ItemList = ItemList(),
) : HeldItemCondition {
    override fun getHeldItem(player: PlayerHandle) =
        player.getItemOnHand(Hand.OFF).takeUnless { it.isEmpty }
}
