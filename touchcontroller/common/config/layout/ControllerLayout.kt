/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.layout

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.combine.core.data.Identifier
import top.fifthlight.touchcontroller.common.control.ControllerWidget
import top.fifthlight.touchcontroller.common.util.name.TranslatableName
import top.fifthlight.touchcontroller.common.util.uuid.fastRandomUuid
import kotlin.uuid.Uuid

@Immutable
data class ControllerLayout(
    val items: PersistentList<Item> = persistentListOf(),
) : Iterable<ControllerLayout.Item> by items {
    @Immutable
    sealed interface Item {
        val uuid: Uuid
        val name: TranslatableName

        @Immutable
        data class Layer(
            override val uuid: Uuid,
            val layer: LayoutLayer,
        ) : Item {
            override val name: TranslatableName
                get() = layer.name
        }

        @Immutable
        data class Folder(
            override val uuid: Uuid,
            override val name: TranslatableName,
            val layers: PersistentList<Layer> = persistentListOf(),
        ) : Item
    }

    private fun Item.flatten(): Sequence<LayoutLayer> = when (this) {
        is Item.Layer -> sequenceOf(layer)
        is Item.Folder -> layers.asSequence().map { it.layer }
    }

    val layers: Sequence<LayoutLayer>
        get() = items.asSequence().flatMap { it.flatten() }

    fun mapWidgets(transform: (ControllerWidget) -> ControllerWidget) = mapLayers {
        it.copy(widgets = it.widgets.map(transform).toPersistentList())
    }

    private fun Item.flattenItem(): Sequence<Item> = when (this) {
        is Item.Folder -> sequenceOf(this) + this.layers.asSequence()
        is Item.Layer -> sequenceOf(this)
    }

    val allItems: Sequence<Item>
        get() = items.asSequence().flatMap { it.flattenItem() }

    private val itemsMap by lazy {
        allItems.associateBy { it.uuid }
    }

    operator fun get(uuid: Uuid) = itemsMap[uuid]

    fun getLayer(uuid: Uuid) = get(uuid)
        ?.let { it as? Item.Layer }
        ?.layer

    fun getFolder(uuid: Uuid) = get(uuid) as? Item.Folder

    operator fun plus(item: Item): ControllerLayout =
        ControllerLayout(items.add(item))

    operator fun plus(layer: LayoutLayer): ControllerLayout =
        plus(Item.Layer(uuid = fastRandomUuid(), layer = layer))

    fun set(uuid: Uuid, item: Item, create: Boolean): ControllerLayout {
        val topIndex = items.indexOfFirst { it.uuid == uuid }
        if (topIndex != -1) {
            return ControllerLayout(items.set(topIndex, item))
        }
        if (item is Item.Layer) {
            for ((index, current) in items.withIndex()) {
                if (current is Item.Folder) {
                    val layerIndex = current.layers.indexOfFirst { it.uuid == uuid }
                    if (layerIndex != -1) {
                        return ControllerLayout(
                            items.set(index, current.copy(layers = current.layers.set(layerIndex, item)))
                        )
                    }
                }
            }
        }
        return if (create) plus(item) else this
    }

    fun set(uuid: Uuid, layer: LayoutLayer, create: Boolean): ControllerLayout =
        set(uuid, Item.Layer(uuid, layer), create = create)

    operator fun set(uuid: Uuid, item: Item): ControllerLayout = set(uuid, item, create = true)

    operator fun set(uuid: Uuid, layer: LayoutLayer): ControllerLayout =
        set(uuid, Item.Layer(uuid, layer), create = true)
}

fun ControllerLayout.mapItems(transform: (ControllerLayout.Item) -> ControllerLayout.Item) = ControllerLayout(items.map(transform).toPersistentList())

fun ControllerLayout.mapLayers(transform: (LayoutLayer) -> LayoutLayer) = mapItems { item ->
    when (item) {
        is ControllerLayout.Item.Layer -> item.copy(layer = transform(item.layer))
        is ControllerLayout.Item.Folder -> item.copy(
            layers = item.layers.map { it.copy(layer = transform(it.layer)) }.toPersistentList()
        )
    }
}

fun ControllerLayout.addLayer(
    layer: LayoutLayer,
    folderUuid: Uuid? = null,
): Pair<ControllerLayout, Uuid?> {
    val newLayerItem = ControllerLayout.Item.Layer(uuid = fastRandomUuid(), layer = layer)
    if (folderUuid == null) {
        return plus(newLayerItem) to newLayerItem.uuid
    }
    val folderIndex = items.indexOfFirst { it is ControllerLayout.Item.Folder && it.uuid == folderUuid }
    if (folderIndex == -1) {
        return this to null
    }
    val folder = items[folderIndex] as ControllerLayout.Item.Folder
    return ControllerLayout(items.set(folderIndex, folder.copy(layers = folder.layers.add(newLayerItem)))) to newLayerItem.uuid
}

fun ControllerLayout.remove(uuid: Uuid, keepChildren: Boolean = false): ControllerLayout {
    val topIndex = items.indexOfFirst { it.uuid == uuid }
    if (topIndex != -1) {
        val target = items[topIndex]
        return if (target is ControllerLayout.Item.Folder && keepChildren && target.layers.isNotEmpty()) {
            val newList = items.removeAt(topIndex).addAll(topIndex, target.layers)
            ControllerLayout(newList)
        } else {
            ControllerLayout(items.removeAt(topIndex))
        }
    }
    for ((index, current) in items.withIndex()) {
        if (current is ControllerLayout.Item.Folder) {
            val layerIndex = current.layers.indexOfFirst { it.uuid == uuid }
            if (layerIndex != -1) {
                return ControllerLayout(
                    items.set(index, current.copy(layers = current.layers.removeAt(layerIndex)))
                )
            }
        }
    }
    return this
}

private fun ControllerLayout.findLayerPosition(uuid: Uuid): Pair<Int, Int?>? {
    for ((index, item) in items.withIndex()) {
        if (item is ControllerLayout.Item.Layer && item.uuid == uuid) {
            return index to null
        }
        if (item is ControllerLayout.Item.Folder) {
            val layerIndex = item.layers.indexOfFirst { it.uuid == uuid }
            if (layerIndex != -1) {
                return index to layerIndex
            }
        }
    }
    return null
}

fun ControllerLayout.findParentFolderUuid(layerUuid: Uuid): Uuid? {
    for (item in items) {
        if (item is ControllerLayout.Item.Folder && item.layers.any { it.uuid == layerUuid }) {
            return item.uuid
        }
    }
    return null
}

fun ControllerLayout.canMoveLayer(uuid: Uuid, down: Boolean): Boolean {
    val (topIndex, layerIndex) = findLayerPosition(uuid) ?: return false
    return if (layerIndex == null) {
        if (down) topIndex < items.lastIndex else topIndex > 0
    } else {
        true
    }
}

fun ControllerLayout.moveLayer(uuid: Uuid, down: Boolean): ControllerLayout {
    val (topIndex, layerIndex) = findLayerPosition(uuid) ?: return this
    if (layerIndex == null) {
        val layerItem = items[topIndex] as ControllerLayout.Item.Layer
        val neighborIndex = if (down) topIndex + 1 else topIndex - 1
        if (neighborIndex !in items.indices) {
            return this
        }
        return when (val neighbor = items[neighborIndex]) {
            is ControllerLayout.Item.Layer -> {
                val newItems = items.removeAt(topIndex).add(neighborIndex, layerItem)
                ControllerLayout(newItems)
            }

            is ControllerLayout.Item.Folder -> {
                val updatedFolder = if (down) {
                    neighbor.copy(layers = neighbor.layers.add(0, layerItem))
                } else {
                    neighbor.copy(layers = neighbor.layers.add(layerItem))
                }
                val adjustedIndex = if (down) neighborIndex - 1 else neighborIndex
                ControllerLayout(items.removeAt(topIndex).set(adjustedIndex, updatedFolder))
            }
        }
    } else {
        val folder = items[topIndex] as ControllerLayout.Item.Folder
        val layerItem = folder.layers[layerIndex]
        val targetIndex = if (down) layerIndex + 1 else layerIndex - 1
        if (targetIndex in folder.layers.indices) {
            val newLayers = folder.layers.removeAt(layerIndex).add(targetIndex, layerItem)
            return ControllerLayout(items.set(topIndex, folder.copy(layers = newLayers)))
        }
        val updatedFolder = folder.copy(layers = folder.layers.removeAt(layerIndex))
        val insertIndex = if (down) topIndex + 1 else topIndex
        val newItems = items.set(topIndex, updatedFolder).add(insertIndex, layerItem)
        return ControllerLayout(newItems)
    }
}

fun ControllerLayout.canMoveFolder(uuid: Uuid, down: Boolean): Boolean {
    val index = items.indexOfFirst { it is ControllerLayout.Item.Folder && it.uuid == uuid }
    if (index == -1) {
        return false
    }
    return if (down) index < items.lastIndex else index > 0
}

fun ControllerLayout.moveFolder(uuid: Uuid, down: Boolean): ControllerLayout {
    val index = items.indexOfFirst { it is ControllerLayout.Item.Folder && it.uuid == uuid }
    if (index == -1) {
        return this
    }
    val targetIndex = if (down) index + 1 else index - 1
    if (targetIndex !in items.indices) {
        return this
    }
    val folder = items[index]
    return ControllerLayout(items.removeAt(index).add(targetIndex, folder))
}

class ControllerLayerBuilderScope internal constructor(
    private val items: MutableList<ControllerLayout.Item> = mutableListOf(),
) {
    class FolderScope internal constructor(
        private val name: TranslatableName,
        private val items: MutableList<ControllerLayout.Item.Layer> = mutableListOf(),
    ) {
        fun layer(layer: LayoutLayer) {
            items.add(
                ControllerLayout.Item.Layer(
                    uuid = fastRandomUuid(),
                    layer = layer,
                )
            )
        }

        internal fun build() = ControllerLayout.Item.Folder(
            uuid = fastRandomUuid(),
            name = name,
            layers = items.toPersistentList(),
        )
    }

    fun layer(layer: LayoutLayer) {
        items.add(
            ControllerLayout.Item.Layer(
                uuid = fastRandomUuid(),
                layer = layer,
            )
        )
    }

    fun folder(
        name: TranslatableName,
        block: FolderScope.() -> Unit,
    ) {
        items.add(FolderScope(name = name).apply { block() }.build())
    }

    fun folder(
        identifier: Identifier,
        block: FolderScope.() -> Unit,
    ) = folder(
        name = TranslatableName.Translatable(identifier),
        block = block,
    )

    internal fun build() = ControllerLayout(items.toPersistentList())
}

fun controllerLayout(block: ControllerLayerBuilderScope.() -> Unit) =
    ControllerLayerBuilderScope().apply { block() }.build()
