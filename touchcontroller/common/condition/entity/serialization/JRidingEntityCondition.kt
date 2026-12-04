/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.entity.serialization

import com.ubertob.kondor.json.JField
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.condition.entity.RidingEntityCondition

object JRidingEntityCondition : JObj<RidingEntityCondition>() {
    val selector by JField(RidingEntityCondition::selector, JEntityConditionSelector)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = RidingEntityCondition(+selector)
}
