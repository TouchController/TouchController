/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.layout.serialization

import com.ubertob.kondor.json.JField
import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JList
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.touchcontroller.common.condition.compound.OrCondition
import top.fifthlight.touchcontroller.common.condition.compound.serialization.JOrCondition
import top.fifthlight.touchcontroller.common.condition.serialization.legacy.JLegacyCondition
import top.fifthlight.touchcontroller.common.condition.serialization.legacy.LegacyCondition
import top.fifthlight.touchcontroller.common.condition.serialization.legacy.toCondition
import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer
import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer.Companion.DEFAULT_LAYER_NAME
import top.fifthlight.touchcontroller.common.control.serialization.JControllerWidget
import top.fifthlight.touchcontroller.common.serialization.mapDeserialize
import top.fifthlight.touchcontroller.common.serialization.withFallback
import top.fifthlight.touchcontroller.common.serialization.withForbiddenFields
import top.fifthlight.touchcontroller.common.serialization.writeOnlyFieldMaybe
import top.fifthlight.touchcontroller.common.util.name.serialization.JTranslatableName

val JLayoutLayerV1 = object : JObj<LayoutLayer>() {
    val name by JFieldMaybe(LayoutLayer::name, JTranslatableName)
    val widgets by JFieldMaybe(LayoutLayer::widgets, JList(JControllerWidget))
    val conditions by writeOnlyFieldMaybe(JLegacyCondition.mapDeserialize(LegacyCondition::toCondition))

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = LayoutLayer(
        name = (+name) ?: DEFAULT_LAYER_NAME,
        widgets = (+widgets)?.toPersistentList() ?: persistentListOf(),
        condition = (+conditions)?.let { OrCondition(it) } ?: OrCondition(),
    )
}.withForbiddenFields("type", "uuid", "condition")

object JLayoutLayerV2 : JObj<LayoutLayer>() {
    val name by JFieldMaybe(LayoutLayer::name, JTranslatableName)
    val widgets by JFieldMaybe(LayoutLayer::widgets, JList(JControllerWidget))
    val condition by JField(LayoutLayer::condition, JOrCondition)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = LayoutLayer(
        name = (+name) ?: DEFAULT_LAYER_NAME,
        widgets = (+widgets)?.toPersistentList() ?: persistentListOf(),
        condition = +condition,
    )
}

val JLayoutLayer = JLayoutLayerV2.withFallback(JLayoutLayerV1)
