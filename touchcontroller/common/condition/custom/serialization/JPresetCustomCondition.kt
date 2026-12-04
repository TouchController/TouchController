/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.custom.serialization

import com.ubertob.kondor.json.JField
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.condition.custom.PresetCustomCondition
import top.fifthlight.touchcontroller.common.serialization.JUuid

object JPresetCustomCondition : JObj<PresetCustomCondition>() {
    val uuid by JField(PresetCustomCondition::uuid, JUuid)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = PresetCustomCondition(+uuid)
}
