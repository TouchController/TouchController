/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.compound.serialization

import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.condition.compound.NotCondition
import top.fifthlight.touchcontroller.common.condition.serialization.JCondition

object JNotCondition : JObj<NotCondition>() {
    val condition by JFieldMaybe(NotCondition::condition, JCondition)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = NotCondition(+condition)
}
