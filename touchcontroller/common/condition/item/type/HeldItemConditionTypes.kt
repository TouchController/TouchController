/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.item.type

import top.fifthlight.combine.core.data.Text
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.item.MainHandItemCondition
import top.fifthlight.touchcontroller.common.condition.item.OffHandItemCondition
import top.fifthlight.touchcontroller.common.condition.item.editor.HeldItemConditionEditor
import top.fifthlight.touchcontroller.common.condition.item.serialization.JMainHandItemCondition
import top.fifthlight.touchcontroller.common.condition.item.serialization.JOffHandItemCondition
import top.fifthlight.touchcontroller.common.condition.type.ConditionType

val MainHandItemConditionType = ConditionType(
    editor = HeldItemConditionEditor(::MainHandItemCondition),
    name = Text.translatable(Texts.CONDITION_NAME_MAIN_HAND_ITEM),
    converter = JMainHandItemCondition,
    factory = ::MainHandItemCondition,
)

val OffHandItemConditionType = ConditionType(
    editor = HeldItemConditionEditor(::OffHandItemCondition),
    name = Text.translatable(Texts.CONDITION_NAME_OFF_HAND_ITEM),
    converter = JOffHandItemCondition,
    factory = ::OffHandItemCondition,
)
