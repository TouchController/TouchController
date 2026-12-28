/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.layout.serialization

import com.ubertob.kondor.json.JField
import com.ubertob.kondor.json.JList
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.touchcontroller.common.config.layout.ControllerLayout
import top.fifthlight.touchcontroller.common.serialization.*
import top.fifthlight.touchcontroller.common.util.name.serialization.JTranslatableName
import top.fifthlight.touchcontroller.common.util.uuid.fastRandomUuid

const val CONTROLLER_LAYOUT_LAYER_ITEM_SCHEMA_REF = "controller_layout_layer_item"

private val layerItemSerializer = object: JObj<ControllerLayout.Item.Layer>() {
    val uuid by JField(ControllerLayout.Item.Layer::uuid, JUuid)
    val layer by JField(ControllerLayout.Item.Layer::layer, JLayoutLayerV2)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = ControllerLayout.Item.Layer(
        uuid = +uuid,
        layer = +layer,
    )
}

val JControllerLayoutLayerItem = layerItemSerializer.withSchema(refSchema(localReferenceId(CONTROLLER_LAYOUT_LAYER_ITEM_SCHEMA_REF)))
val JControllerLayoutLayerItemSchemaDefinition = CONTROLLER_LAYOUT_LAYER_ITEM_SCHEMA_REF to layerItemSerializer.schema()

object JControllerLayoutFolderItem: JObj<ControllerLayout.Item.Folder>() {
    val uuid by JField(ControllerLayout.Item.Folder::uuid, JUuid)
    val name by JField(ControllerLayout.Item.Folder::name, JTranslatableName)
    val layers by JField(ControllerLayout.Item.Folder::layers, JPersistentList(JControllerLayoutLayerItem))

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = ControllerLayout.Item.Folder(
        uuid = +uuid,
        name = +name,
        layers = +layers,
    )
}

val JControllerLayoutItem = sealedByName {
    "layer" encodes subtype(JControllerLayoutLayerItem)
    "folder" encodes subtype(JControllerLayoutFolderItem)
}

val JControllerLayoutV1 = JList(JLayoutLayer).mapDeserialize {
    ControllerLayout(it.map { layer ->
        ControllerLayout.Item.Layer(
            uuid = fastRandomUuid(),
            layer = layer,
        )
    }.toPersistentList())
}

val JControllerLayoutV2 = JValueClass(
    getter = ControllerLayout::items,
    factory = ::ControllerLayout,
    converter = JPersistentList(JControllerLayoutItem),
)

val JControllerLayout = JControllerLayoutV2.withFallback(JControllerLayoutV1)
