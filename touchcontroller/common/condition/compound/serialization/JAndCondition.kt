/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.compound.serialization

import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import kotlinx.collections.immutable.persistentListOf
import top.fifthlight.touchcontroller.common.condition.compound.AndCondition
import top.fifthlight.touchcontroller.common.condition.serialization.JCondition
import top.fifthlight.touchcontroller.common.serialization.JPersistentList

object JAndCondition : JObj<AndCondition>() {
    val conditions by JFieldMaybe(AndCondition::conditions, JPersistentList(JCondition, ignoreFailedItem = true))

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = AndCondition(+conditions ?: persistentListOf())
}
