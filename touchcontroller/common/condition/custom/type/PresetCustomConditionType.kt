/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.custom.type

import top.fifthlight.touchcontroller.common.condition.custom.editor.PresetCustomConditionEditor
import top.fifthlight.touchcontroller.common.condition.custom.serialization.JPresetCustomCondition
import top.fifthlight.touchcontroller.common.condition.type.ConditionType

val PresetCustomConditionType = ConditionType(
    editor = PresetCustomConditionEditor,
    name = null,
    converter = JPresetCustomCondition,
    factory = null,
)
