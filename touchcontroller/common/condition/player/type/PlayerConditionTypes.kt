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
    name = Text.translatable(Texts.CONDITION_NAME_SWIMMING),
    converter = objectConverter(SwimmingCondition),
    factory = { SwimmingCondition },
)

val UnderwaterConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_UNDERWATER),
    converter = objectConverter(UnderwaterCondition),
    factory = { UnderwaterCondition },
)

val FlyingConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_FLYING),
    converter = objectConverter(FlyingCondition),
    factory = { FlyingCondition },
)

val CanFlyConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_CAN_FLY),
    converter = objectConverter(CanFlyCondition),
    factory = { CanFlyCondition },
)

val SneakingConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_SNEAKING),
    converter = objectConverter(SneakingCondition),
    factory = { SneakingCondition },
)

val SprintingConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_SPRINTING),
    converter = objectConverter(SprintingCondition),
    factory = { SprintingCondition },
)

val OnGroundConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_ON_GROUND),
    converter = objectConverter(OnGroundCondition),
    factory = { OnGroundCondition },
)

val UsingItemConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_USING_ITEM),
    converter = objectConverter(UsingItemCondition),
    factory = { UsingItemCondition },
)

val SelectedBlockConditionType = ConditionType(
    editor = SimpleConditionEditor(),
    name = Text.translatable(Texts.CONDITION_NAME_SELECTING_BLOCK),
    converter = objectConverter(SelectingBlockCondition),
    factory = { SelectingBlockCondition },
)
