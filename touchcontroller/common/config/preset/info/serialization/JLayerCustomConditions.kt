/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.preset.info.serialization

import com.ubertob.kondor.json.*
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.config.preset.info.CustomCondition
import top.fifthlight.touchcontroller.common.config.preset.info.LayerCustomConditions
import top.fifthlight.touchcontroller.common.serialization.JPersistentList
import top.fifthlight.touchcontroller.common.serialization.JUuid
import top.fifthlight.touchcontroller.common.serialization.JValueClass
import top.fifthlight.touchcontroller.common.serialization.withFallback
import kotlin.uuid.Uuid

val JLayerCustomConditionsV1 = JValueClass(
    getter = LayerCustomConditions::conditions,
    factory = ::LayerCustomConditions,
    converter = JPersistentList(object : JObj<Pair<Uuid, CustomCondition>>() {
        val uuid by JField(Pair<Uuid, CustomCondition>::first, JUuid)
        val name by JFieldMaybe({ it.second.name }, JString)

        override fun FieldsValues.deserializeOrThrow(path: NodePath) = Pair(
            +uuid,
            CustomCondition(name = +name),
        )
    })
)

val JLayerCustomConditionsV2 = JValueClass(
    getter = LayerCustomConditions::conditions,
    factory = ::LayerCustomConditions,
    converter = JPersistentList(object : JObj<Pair<Uuid, CustomCondition>>() {
        val uuid by JField(Pair<Uuid, CustomCondition>::first, JUuid)
        val condition by JField(Pair<Uuid, CustomCondition>::second, JCustomCondition)

        override fun FieldsValues.deserializeOrThrow(path: NodePath) = Pair(+uuid, +condition)
    })
)

val JLayerCustomConditions = JLayerCustomConditionsV2.withFallback(JLayerCustomConditionsV1)
