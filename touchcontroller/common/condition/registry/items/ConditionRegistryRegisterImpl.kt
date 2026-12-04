/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.registry.items

import top.fifthlight.combine.core.data.Text
import top.fifthlight.mergetools.api.ActualConstructor
import top.fifthlight.mergetools.api.ActualImpl
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.ConditionGroup
import top.fifthlight.touchcontroller.common.condition.compound.type.AndConditionType
import top.fifthlight.touchcontroller.common.condition.compound.type.NotConditionType
import top.fifthlight.touchcontroller.common.condition.compound.type.OrConditionType
import top.fifthlight.touchcontroller.common.condition.custom.type.PresetCustomConditionType
import top.fifthlight.touchcontroller.common.condition.entity.type.RidingEntityConditionType
import top.fifthlight.touchcontroller.common.condition.entity.type.SelectingEntityConditionType
import top.fifthlight.touchcontroller.common.condition.item.type.MainHandItemConditionType
import top.fifthlight.touchcontroller.common.condition.item.type.OffHandItemConditionType
import top.fifthlight.touchcontroller.common.condition.player.type.*
import top.fifthlight.touchcontroller.common.condition.registry.ConditionGroupRegistry
import top.fifthlight.touchcontroller.common.condition.registry.ConditionRegistry
import top.fifthlight.touchcontroller.common.condition.registry.ConditionRegistryRegister
import top.fifthlight.touchcontroller.common.condition.type.ConditionType
import top.fifthlight.touchcontroller.common.gal.feature.GameFeaturesProviderFactory

@ActualImpl(ConditionRegistryRegister::class)
object ConditionRegistryRegisterImpl : ConditionRegistryRegister {
    @JvmStatic
    @ActualConstructor
    fun of(): ConditionRegistryRegister = this

    infix fun <C : Condition> ConditionType<C>.id(id: String) = apply {
        ConditionRegistry.register(
            id = id,
            group = null,
            value = this,
        )
    }

    private class ConditionGroupScope(val group: ConditionGroup) {
        infix fun <C : Condition> ConditionType<C>.id(id: String) = apply {
            ConditionRegistry.register(
                id = id,
                group = group,
                value = this,
            )
        }
    }

    private fun group(
        id: String,
        name: Text,
        block: ConditionGroupScope.() -> Unit = {},
    ) = ConditionGroup(name).apply {
        ConditionGroupRegistry.register(id, this)
        ConditionGroupScope(this).block()
    }

    override fun register() {
        group(
            id = "compound",
            name = Text.translatable(Texts.CONDITION_GROUP_COMPOUND)
        ) {
            AndConditionType id "and"
            OrConditionType id "or"
            NotConditionType id "not"
        }
        group(
            id = "player",
            name = Text.translatable(Texts.CONDITION_GROUP_PLAYER),
        ) {
            SwimmingConditionType id "swimming"
            UnderwaterConditionType id "underwater"
            FlyingConditionType id "flying"
            CanFlyConditionType id "can_fly"
            SneakingConditionType id "sneaking"
            SprintingConditionType id "sprinting"
            OnGroundConditionType id "on_ground"
            UsingItemConditionType id "using_item"
            SelectedBlockConditionType id "selecting_block"
        }
        group(
            id = "entity",
            name = Text.translatable(Texts.CONDITION_GROUP_ENTITY),
        ) {
            RidingEntityConditionType id "riding_entity"
            SelectingEntityConditionType id "selecting_entity"
        }
        group(
            id = "item",
            name = Text.translatable(Texts.CONDITION_GROUP_ITEM),
        ) {
            MainHandItemConditionType id "main_hand_item"
            if (GameFeaturesProviderFactory.of().gameFeatures.dualWield) {
                OffHandItemConditionType id "off_hand_item"
            }
        }

        PresetCustomConditionType id "preset_custom"
    }
}
