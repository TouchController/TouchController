/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.compound.type

import top.fifthlight.combine.core.data.Text
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.compound.AndCondition
import top.fifthlight.touchcontroller.common.condition.compound.NotCondition
import top.fifthlight.touchcontroller.common.condition.compound.OrCondition
import top.fifthlight.touchcontroller.common.condition.compound.editor.ListConditionEditor
import top.fifthlight.touchcontroller.common.condition.compound.editor.NotConditionEditor
import top.fifthlight.touchcontroller.common.condition.compound.serialization.JAndCondition
import top.fifthlight.touchcontroller.common.condition.compound.serialization.JNotCondition
import top.fifthlight.touchcontroller.common.condition.compound.serialization.JOrCondition
import top.fifthlight.touchcontroller.common.condition.type.ConditionType

val AndConditionType = ConditionType(
    editor = ListConditionEditor(
        label = Text.literal("&"),
        listGetter = AndCondition::conditions,
        builder = ::AndCondition,
    ),
    name = Text.translatable(Texts.CONDITION_NAME_AND),
    converter = JAndCondition,
    factory = ::AndCondition,
)

val OrConditionType = ConditionType(
    editor = ListConditionEditor(
        label = Text.literal("|"),
        listGetter = OrCondition::conditions,
        builder = ::OrCondition,
    ),
    name = Text.translatable(Texts.CONDITION_NAME_OR),
    converter = JOrCondition,
    factory = ::OrCondition,
)

val NotConditionType = ConditionType(
    editor = NotConditionEditor,
    name = Text.translatable(Texts.CONDITION_NAME_NOT),
    converter = JNotCondition,
    factory = ::NotCondition,
)
