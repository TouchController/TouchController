/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.player.type

import top.fifthlight.combine.core.data.Text
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.editor.simple.SimpleConditionEditor
import top.fifthlight.touchcontroller.common.condition.player.*
import top.fifthlight.touchcontroller.common.condition.type.ConditionType
import top.fifthlight.touchcontroller.common.serialization.objectConverter

val SwimmingConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_SWIMMING_NAME),
    converter = objectConverter(SwimmingCondition),
    factory = { SwimmingCondition },
)

val UnderwaterConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_UNDERWATER_NAME),
    converter = objectConverter(UnderwaterCondition),
    factory = { UnderwaterCondition },
)

val FlyingConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_FLYING_NAME),
    converter = objectConverter(FlyingCondition),
    factory = { FlyingCondition },
)

val CanFlyConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_CAN_FLY_NAME),
    converter = objectConverter(CanFlyCondition),
    factory = { CanFlyCondition },
)

val SneakingConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_SNEAKING_NAME),
    converter = objectConverter(SneakingCondition),
    factory = { SneakingCondition },
)

val SprintingConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_SPRINTING_NAME),
    converter = objectConverter(SprintingCondition),
    factory = { SprintingCondition },
)

val OnGroundConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_ON_GROUND_NAME),
    converter = objectConverter(OnGroundCondition),
    factory = { OnGroundCondition },
)

val UsingItemConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_USING_ITEM_NAME),
    converter = objectConverter(UsingItemCondition),
    factory = { UsingItemCondition },
)

val SelectedBlockConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_SELECTING_BLOCK_NAME),
    converter = objectConverter(SelectingBlockCondition),
    factory = { SelectingBlockCondition },
)
