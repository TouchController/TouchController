/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.serialization.legacy

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.combine.item.data.Item
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.compound.AndCondition
import top.fifthlight.touchcontroller.common.condition.compound.NotCondition
import top.fifthlight.touchcontroller.common.condition.compound.OrCondition
import top.fifthlight.touchcontroller.common.condition.custom.PresetCustomCondition
import top.fifthlight.touchcontroller.common.condition.entity.EntityCondition
import top.fifthlight.touchcontroller.common.condition.entity.RidingEntityCondition
import top.fifthlight.touchcontroller.common.condition.entity.SelectedEntityCondition
import top.fifthlight.touchcontroller.common.condition.item.MainHandItemCondition
import top.fifthlight.touchcontroller.common.condition.item.OffHandItemCondition
import top.fifthlight.touchcontroller.common.condition.player.CanFlyCondition
import top.fifthlight.touchcontroller.common.condition.player.FlyingCondition
import top.fifthlight.touchcontroller.common.condition.player.OnGroundCondition
import top.fifthlight.touchcontroller.common.condition.player.SelectingBlockCondition
import top.fifthlight.touchcontroller.common.condition.player.SneakingCondition
import top.fifthlight.touchcontroller.common.condition.player.SprintingCondition
import top.fifthlight.touchcontroller.common.condition.player.SwimmingCondition
import top.fifthlight.touchcontroller.common.condition.player.UnderwaterCondition
import top.fifthlight.touchcontroller.common.condition.player.UsingItemCondition
import top.fifthlight.touchcontroller.common.condition.serialization.legacy.LegacyConditionValue.*
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.gal.entity.EntityType
import kotlin.uuid.Uuid

sealed interface LegacyConditionKey {
    fun toCondition(): Condition

    interface BuiltIn : LegacyConditionKey {
        data object Swimming : BuiltIn {
            override fun toCondition() = SwimmingCondition
        }

        data object Underwater : BuiltIn {
            override fun toCondition() = UnderwaterCondition
        }

        data object Flying : BuiltIn {
            override fun toCondition() = FlyingCondition
        }

        data object CanFly : BuiltIn {
            override fun toCondition() = CanFlyCondition
        }

        data object Sneaking : BuiltIn {
            override fun toCondition() = SneakingCondition
        }

        data object Sprinting : BuiltIn {
            override fun toCondition() = SprintingCondition
        }

        data object OnGround : BuiltIn {
            override fun toCondition() = OnGroundCondition
        }

        data object NotOnGround : BuiltIn {
            override fun toCondition() = NotCondition(OnGroundCondition)
        }

        data object UsingItem : BuiltIn {
            override fun toCondition() = UsingItemCondition
        }

        data object Riding : BuiltIn {
            override fun toCondition() = RidingEntityCondition(EntityCondition.Selector.Any)
        }

        data object EntitySelected : BuiltIn {
            override fun toCondition() = SelectedEntityCondition(EntityCondition.Selector.Any)
        }

        data object BlockSelected : BuiltIn {
            override fun toCondition() = SelectingBlockCondition
        }
    }

    data class Custom(val key: Uuid) : LegacyConditionKey {
        override fun toCondition() = PresetCustomCondition(key)
    }

    data class HoldingItem(val item: Item) : LegacyConditionKey {
        override fun toCondition(): Condition {
            val items = ItemList(whitelist = persistentListOf(item))
            return OrCondition(
                MainHandItemCondition(items),
                OffHandItemCondition(items),
            )
        }
    }

    data class RidingEntity(val entityType: EntityType) : LegacyConditionKey {
        override fun toCondition() = RidingEntityCondition(EntityCondition.Selector.Entity(entityType))
    }

    data class SelectEntity(val entityType: EntityType) : LegacyConditionKey {
        override fun toCondition() = SelectedEntityCondition(EntityCondition.Selector.Entity(entityType))
    }
}

enum class LegacyConditionValue {
    REQUIRED,
    WANT,
    NEVER,
}

data class LegacyConditionItem(
    val key: LegacyConditionKey,
    val value: LegacyConditionValue,
)

typealias LegacyCondition = PersistentList<LegacyConditionItem>

fun LegacyCondition.toCondition(): AndCondition? {
    if (isEmpty()) return null
    val requiredCondition = mutableListOf<Condition>()
    val wantCondition = mutableListOf<Condition>()
    val neverCondition = mutableListOf<Condition>()
    forEach {
        val condition = it.key.toCondition()
        when (it.value) {
            REQUIRED -> requiredCondition += condition
            WANT -> wantCondition += condition
            NEVER -> neverCondition += condition
        }
    }
    return AndCondition(buildList {
        addAll(requiredCondition)
        neverCondition.forEach { add(NotCondition(it)) }
        if (wantCondition.isNotEmpty()) {
            add(OrCondition(wantCondition.toPersistentList()))
        }
    }.toPersistentList())
}
