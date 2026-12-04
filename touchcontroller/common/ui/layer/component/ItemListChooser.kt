/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.layer.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.ui.itemlist.component.ItemListEditorComponent

data class ItemListChooserDialogConfig(
    val initial: ItemList,
) : LayerEditorComponent.DialogConfig

class ItemListChooserDialogComponent(
    componentContext: ComponentContext,
    initialValue: ItemList,
    private val onChanged: (ItemList) -> Unit,
) : LayerEditorComponent.DialogComponent {
    private val _value = MutableValue(initialValue)
    val value: Value<ItemList> = _value

    val component = ItemListEditorComponent(
        componentContext = componentContext,
        itemList = value,
        onItemListChanged = this::setValue,
    )

    fun setValue(newValue: ItemList) {
        _value.value = newValue
        onChanged(newValue)
    }
}
