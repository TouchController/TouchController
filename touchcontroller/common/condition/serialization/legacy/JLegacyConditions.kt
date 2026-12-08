/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.serialization.legacy

import com.ubertob.kondor.json.JField
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.gal.entity.serialization.JEntityType
import top.fifthlight.touchcontroller.common.serialization.JItem
import top.fifthlight.touchcontroller.common.serialization.JPersistentList
import top.fifthlight.touchcontroller.common.serialization.JUuid
import top.fifthlight.touchcontroller.common.serialization.enumByName
import top.fifthlight.touchcontroller.common.serialization.objectConverter
import top.fifthlight.touchcontroller.common.serialization.sealedByName

val JLegacyBuiltInConditionKey = sealedByName("condition") {
    "swimming" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.Swimming))
    "underwater" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.Underwater))
    "flying" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.Flying))
    "can_fly" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.CanFly))
    "sneaking" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.Sneaking))
    "sprinting" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.Sprinting))
    "on_ground" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.OnGround))
    listOf("not_on_ground", "no_on_ground") encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.NotOnGround))
    "using_item" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.UsingItem))
    "riding" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.Riding))
    "entity_selected" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.EntitySelected))
    "block_selected" encodes subtype(objectConverter(LegacyConditionKey.BuiltIn.BlockSelected))
}

object JLegacyCustomConditionKey : JObj<LegacyConditionKey.Custom>() {
    val key by JField(LegacyConditionKey.Custom::key, JUuid)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = LegacyConditionKey.Custom(+key)
}

object JLegacyHoldingItemConditionKey : JObj<LegacyConditionKey.HoldingItem>() {
    val item by JField(LegacyConditionKey.HoldingItem::item, JItem)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = LegacyConditionKey.HoldingItem(+item)
}

object JLegacyRidingEntityConditionKey : JObj<LegacyConditionKey.RidingEntity>() {
    val entityType by JField(LegacyConditionKey.RidingEntity::entityType, JEntityType)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = LegacyConditionKey.RidingEntity(+entityType)
}

object JLegacySelectEntityConditionKey : JObj<LegacyConditionKey.SelectEntity>() {
    val entityType by JField(LegacyConditionKey.SelectEntity::entityType, JEntityType)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = LegacyConditionKey.SelectEntity(+entityType)
}

val JLegacyConditionKey = sealedByName {
    "builtin" encodes subtype(JLegacyBuiltInConditionKey)
    "custom" encodes subtype(JLegacyCustomConditionKey)
    "holding_item" encodes subtype(JLegacyHoldingItemConditionKey)
    "riding_entity" encodes subtype(JLegacyRidingEntityConditionKey)
    "select_entity" encodes subtype(JLegacySelectEntityConditionKey)
}

val JLegacyConditionValue = enumByName<LegacyConditionValue> {
    "require" encodes LegacyConditionValue.REQUIRED
    "want" encodes LegacyConditionValue.WANT
    "never" encodes LegacyConditionValue.NEVER
}

object JLegacyConditionItem : JObj<LegacyConditionItem>() {
    val key by JField(LegacyConditionItem::key, JLegacyConditionKey)
    val value by JField(LegacyConditionItem::value, JLegacyConditionValue)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = LegacyConditionItem(
        key = +key,
        value = +value,
    )
}

val JLegacyCondition = JPersistentList(JLegacyConditionItem, ignoreFailedItem = true)
