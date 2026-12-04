/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.entity.type

import top.fifthlight.combine.core.data.Text
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.entity.RidingEntityCondition
import top.fifthlight.touchcontroller.common.condition.entity.SelectedEntityCondition
import top.fifthlight.touchcontroller.common.condition.entity.editor.EntityConditionEditor
import top.fifthlight.touchcontroller.common.condition.entity.serialization.JRidingEntityCondition
import top.fifthlight.touchcontroller.common.condition.entity.serialization.JSelectedEntityCondition
import top.fifthlight.touchcontroller.common.condition.type.ConditionType

val RidingEntityConditionType = ConditionType(
    editor = EntityConditionEditor(::RidingEntityCondition),
    name = Text.translatable(Texts.CONDITION_NAME_RIDING_ENTITY),
    converter = JRidingEntityCondition,
    factory = ::RidingEntityCondition,
)

val SelectingEntityConditionType = ConditionType(
    editor = EntityConditionEditor(::SelectedEntityCondition),
    name = Text.translatable(Texts.CONDITION_NAME_SELECTING_ENTITY),
    converter = JSelectedEntityCondition,
    factory = ::SelectedEntityCondition,
)
