/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.item.serialization

import com.ubertob.kondor.json.*
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentSet
import top.fifthlight.combine.core.data.Identifier
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.gal.item.ItemDataComponentType
import top.fifthlight.touchcontroller.common.gal.item.ItemDataComponentTypeFactory
import top.fifthlight.touchcontroller.common.gal.item.ItemSubclass
import top.fifthlight.touchcontroller.common.gal.item.ItemSubclassProvider
import top.fifthlight.touchcontroller.common.serialization.JItem
import top.fifthlight.touchcontroller.common.serialization.JPersistentList
import top.fifthlight.touchcontroller.common.serialization.JPersistentSet
import top.fifthlight.touchcontroller.common.serialization.localReferenceId
import top.fifthlight.touchcontroller.common.serialization.refSchema
import top.fifthlight.touchcontroller.common.serialization.withSchema

object JItemDataComponentType : JStringRepresentable<ItemDataComponentType>() {
    override val cons: (String) -> ItemDataComponentType = { id ->
        ItemDataComponentTypeFactory.of(Identifier(id)) ?: error("Unknown item data component type: $id")
    }

    override val render: (ItemDataComponentType) -> String = { type ->
        type.id?.toString() ?: error("Item data component type has no id: $type")
    }
}

object JItemSubclass : JStringRepresentable<ItemSubclass>() {
    private val allSubclasses = ItemSubclassProvider.itemSubclasses

    override val cons: (String) -> ItemSubclass = { configId ->
        allSubclasses.firstOrNull { it.configId == configId } ?: error("Unknown item subclass: $configId")
    }

    override val render: (ItemSubclass) -> String = ItemSubclass::configId
}

const val ITEM_LIST_SCHEMA_REF = "item_list"

private val itemListSerializer = object : JObj<ItemList>() {
    private val whitelist by JFieldMaybe(ItemList::whitelist, JPersistentList(JItem, ignoreFailedItem = true))
    private val blacklist by JFieldMaybe(ItemList::blacklist, JPersistentList(JItem, ignoreFailedItem = true))
    private val components by JFieldMaybe(ItemList::components, JPersistentList(JItemDataComponentType, ignoreFailedItem = true))
    private val subclasses by JFieldMaybe(ItemList::subclasses, JPersistentSet(JItemSubclass, ignoreFailedItem = true))

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = ItemList(
        whitelist = (+whitelist) ?: persistentListOf(),
        blacklist = (+blacklist) ?: persistentListOf(),
        components = (+components) ?: persistentListOf(),
        subclasses = (+subclasses) ?: persistentSetOf(),
    )
}

val JItemList = itemListSerializer.withSchema(
    refSchema(localReferenceId(ITEM_LIST_SCHEMA_REF))
)

val JItemListSchemaDefinition = ITEM_LIST_SCHEMA_REF to itemListSerializer.schema()
