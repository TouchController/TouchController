/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.entity.serialization

import com.ubertob.kondor.json.JField
import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.condition.entity.EntityCondition
import top.fifthlight.touchcontroller.common.gal.entity.serialization.JEntityType
import top.fifthlight.touchcontroller.common.serialization.nullOnFailure
import top.fifthlight.touchcontroller.common.serialization.objectConverter
import top.fifthlight.touchcontroller.common.serialization.sealedByName

object JEntityConditionEntity : JObj<EntityCondition.Selector.Entity>() {
    val entityType by JFieldMaybe(EntityCondition.Selector.Entity::entityType, JEntityType.nullOnFailure())

    override fun FieldsValues.deserializeOrThrow(path: NodePath) =
        EntityCondition.Selector.Entity(+entityType)
}

val JEntityConditionSelector = sealedByName {
    "empty" encodes subtype<EntityCondition.Selector.Empty>(objectConverter(EntityCondition.Selector.Empty))
    "any" encodes subtype<EntityCondition.Selector.Any>(objectConverter(EntityCondition.Selector.Any))
    "entity" encodes subtype<EntityCondition.Selector.Entity>(JEntityConditionEntity)
}
