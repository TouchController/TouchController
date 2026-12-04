/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.layer.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.*
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.update
import top.fifthlight.combine.core.data.Identifier
import top.fifthlight.touchcontroller.common.condition.compound.OrCondition
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer
import top.fifthlight.touchcontroller.common.config.preset.LayoutPreset
import top.fifthlight.touchcontroller.common.config.preset.info.CustomCondition
import top.fifthlight.touchcontroller.common.config.preset.info.LayerCustomConditions
import top.fifthlight.touchcontroller.common.ui.layer.state.LayerEditorState
import top.fifthlight.touchcontroller.common.util.name.TranslatableName
import top.fifthlight.touchcontroller.common.util.uuid.fastRandomUuid
import java.util.*
import kotlin.uuid.Uuid

class LayerEditorComponent(
    componentContext: ComponentContext,
    val screenName: Identifier,
    val preset: Value<Optional<LayoutPreset>>,
    private val initialValue: LayoutLayer,
    private val onCustomConditionsChanged: (LayerCustomConditions) -> Unit,
    private val onValueChanged: (LayoutLayer) -> Unit,
    private val onBack: () -> Unit,
) : ComponentContext by componentContext {
    val state = MutableValue(
        LayerEditorState(
            name = initialValue.name,
            condition = initialValue.condition,
        )
    )

    sealed interface DialogConfig

    sealed interface DialogComponent

    private val dialogNavigation = SlotNavigation<DialogConfig>()

    private var itemListChooserCallback: ((ItemList) -> Unit)? = null

    val dialog: Value<ChildSlot<DialogConfig, DialogComponent>> = childSlot(
        source = dialogNavigation,
        serializer = null,
        handleBackButton = true,
        initialConfiguration = { null },
        childFactory = { config, context ->
            when (config) {
                is ItemListChooserDialogConfig -> ItemListChooserDialogComponent(
                    componentContext = context,
                    initialValue = config.initial,
                    onChanged = { itemListChooserCallback?.invoke(it) },
                )

                is CustomConditionDialogConfig -> CustomConditionDialogComponent(
                    initialName = config.initialName,
                    onDeleted = {
                        onCustomConditionsChanged(
                            currentConditions.remove(config.uuid)
                        )
                    },
                    onSaved = { name ->
                        onCustomConditionsChanged(
                            currentConditions.set(
                                config.uuid,
                                CustomCondition(name = name.takeIf { it.isNotBlank() }),
                            )
                        )
                        closeDialog()
                    },
                )
            }
        },
    )

    fun updateName(newName: String) {
        state.update { it.copy(name = TranslatableName.Literal(newName)) }
    }

    fun updateCondition(newCondition: OrCondition) {
        state.update { it.copy(condition = newCondition) }
    }

    fun openItemListChooser(initialValue: ItemList, onItemListChanged: (ItemList) -> Unit) {
        itemListChooserCallback = onItemListChanged
        dialogNavigation.activate(ItemListChooserDialogConfig(initialValue))
    }

    fun openCustomConditionEditorDialog(uuid: Uuid) {
        dialogNavigation.activate(
            CustomConditionDialogConfig(uuid = uuid, initialName = currentConditions[uuid]?.name)
        )
    }

    fun openCustomConditionCreateDialog() {
        dialogNavigation.activate(
            CustomConditionDialogConfig(uuid = fastRandomUuid(), initialName = null)
        )
    }

    fun closeDialog() {
        itemListChooserCallback = null
        dialogNavigation.dismiss()
    }

    fun save() {
        onValueChanged(
            initialValue.copy(
                name = state.value.name,
                condition = state.value.condition,
            )
        )
        onBack()
    }

    private val currentConditions: LayerCustomConditions
        get() = preset.value.orElse(null)?.controlInfo?.customConditions ?: LayerCustomConditions()

    fun onBack() {
        onBack.invoke()
    }
}
