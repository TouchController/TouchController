/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.layers.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.*
import com.arkivanov.decompose.router.stack.*
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.operator.map
import kotlinx.collections.immutable.PersistentSet
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer
import top.fifthlight.touchcontroller.common.config.layout.findParentFolderUuid
import top.fifthlight.touchcontroller.common.config.preset.info.LayerCustomConditions
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.layers.state.LayersTabState
import top.fifthlight.touchcontroller.common.ui.layer.component.LayerEditorComponent
import top.fifthlight.touchcontroller.common.util.name.TranslatableName
import java.util.*
import kotlin.uuid.Uuid

class LayersTabComponent(
    componentContext: ComponentContext,
    val uiState: Value<LayersTabState>,
    val expandedFolderUuids: Value<PersistentSet<Uuid>>,
    private val onLayerSelected: (Uuid) -> Unit,
    private val onLayerCreated: (folderUuid: Uuid?, layer: LayoutLayer) -> Unit,
    private val onLayerEdited: (Uuid, LayoutLayer) -> Unit,
    private val onLayerDeleted: (Uuid) -> Unit,
    private val onLayerMoved: (Uuid, down: Boolean) -> Unit,
    private val onFolderCreated: (TranslatableName) -> Unit,
    private val onFolderEdited: (Uuid, TranslatableName) -> Unit,
    private val onFolderMoved: (Uuid, down: Boolean) -> Unit,
    private val onFolderDeleted: (Uuid, keepChildren: Boolean) -> Unit,
    private val onCustomConditionsChanged: (LayerCustomConditions) -> Unit,
    private val onFolderExpandChanged: (Uuid, Boolean) -> Unit,
) : ComponentContext by componentContext {
    sealed interface StackConfig {
        data object List : StackConfig

        data class Create(val folderUuid: Uuid? = null) : StackConfig

        data class Edit(val uuid: Uuid) : StackConfig
    }

    sealed interface StackComponent {
        data object List : StackComponent

        data class Editor(val component: LayerEditorComponent) : StackComponent
    }

    sealed interface DialogConfig {
        data class Delete(val uuid: Uuid) : DialogConfig

        data object CreateFolder : DialogConfig

        data class EditFolder(val uuid: Uuid) : DialogConfig

        data class DeleteFolder(val uuid: Uuid) : DialogConfig
    }

    sealed interface DialogComponent {
        data class Delete(
            val layerName: String,
            val onDeleted: () -> Unit,
        ) : DialogComponent

        class CreateFolder(
            val onCreated: (TranslatableName) -> Unit,
        ) : DialogComponent {
            val name = MutableValue<TranslatableName>(TranslatableName.Translatable(Texts.FOLDER_NAME_UNNAMED))
        }

        class EditFolder(
            initialName: TranslatableName,
            val onEdited: (TranslatableName) -> Unit,
        ) : DialogComponent {
            val name = MutableValue(initialName)
        }

        data class DeleteFolder(
            val folderName: String,
            val hasChildren: Boolean,
            val onDeleted: (keepChildren: Boolean) -> Unit,
        ) : DialogComponent
    }

    private val stackNavigation = StackNavigation<StackConfig>()

    val childStack: Value<ChildStack<StackConfig, StackComponent>> = childStack(
        source = stackNavigation,
        serializer = null,
        initialStack = { listOf(StackConfig.List) },
        handleBackButton = true,
        childFactory = { config, context ->
            when (config) {
                StackConfig.List -> StackComponent.List

                is StackConfig.Create -> StackComponent.Editor(
                    LayerEditorComponent(
                        componentContext = context,
                        screenName = Texts.SCREEN_LAYER_EDITOR_CREATE,
                        preset = uiState.map { Optional.ofNullable(it.selectedPreset) },
                        initialValue = LayoutLayer(),
                        onCustomConditionsChanged = onCustomConditionsChanged,
                        onValueChanged = { layer ->
                            onLayerCreated(config.folderUuid, layer)
                            config.folderUuid?.let { folderUuid ->
                                onFolderExpandChanged(folderUuid, true)
                            }
                        },
                        onBack = { stackNavigation.pop() },
                    )
                )

                is StackConfig.Edit -> {
                    val layer = uiState.value.selectedPreset?.layout?.getLayer(config.uuid)
                    if (layer == null) {
                        StackComponent.List
                    } else {
                        StackComponent.Editor(
                            LayerEditorComponent(
                                componentContext = context,
                                screenName = Texts.SCREEN_LAYER_EDITOR_EDIT,
                                preset = uiState.map { Optional.ofNullable(it.selectedPreset) },
                                initialValue = layer,
                                onCustomConditionsChanged = onCustomConditionsChanged,
                                onValueChanged = { onLayerEdited(config.uuid, it) },
                                onBack = { stackNavigation.pop() },
                            )
                        )
                    }
                }
            }
        },
    )

    private val dialogNavigation = SlotNavigation<DialogConfig>()

    val dialog: Value<ChildSlot<DialogConfig, DialogComponent>> = childSlot(
        source = dialogNavigation,
        serializer = null,
        handleBackButton = true,
        initialConfiguration = { null },
        childFactory = { config, _ ->
            when (config) {
                is DialogConfig.Delete -> DialogComponent.Delete(
                    layerName = uiState.value.selectedPreset
                        ?.layout?.getLayer(config.uuid)?.name
                        ?.asString() ?: "",
                    onDeleted = { onLayerDeleted(config.uuid) },
                )

                DialogConfig.CreateFolder -> DialogComponent.CreateFolder(
                    onCreated = { name -> onFolderCreated(name) },
                )

                is DialogConfig.EditFolder -> {
                    val folder = uiState.value.selectedPreset?.layout?.getFolder(config.uuid)
                    DialogComponent.EditFolder(
                        initialName = folder?.name ?: TranslatableName.Translatable(Texts.FOLDER_NAME_UNNAMED),
                        onEdited = { name -> onFolderEdited(config.uuid, name) },
                    )
                }

                is DialogConfig.DeleteFolder -> {
                    val folder = uiState.value.selectedPreset?.layout?.getFolder(config.uuid)
                    DialogComponent.DeleteFolder(
                        folderName = folder?.name?.asString() ?: "",
                        hasChildren = folder?.layers?.isNotEmpty() == true,
                        onDeleted = { keepChildren ->
                            onFolderExpandChanged(config.uuid, false)
                            onFolderDeleted(config.uuid, keepChildren)
                        },
                    )
                }
            }
        },
    )

    fun toggleFolderExpanded(uuid: Uuid) {
        onFolderExpandChanged(uuid, !expandedFolderUuids.value.contains(uuid))
    }

    fun selectLayer(uuid: Uuid) {
        onLayerSelected(uuid)
    }

    fun openCreateLayerEditor(folderUuid: Uuid? = null) {
        stackNavigation.pushNew(StackConfig.Create(folderUuid))
    }

    fun openCreateFolderEditor() {
        dialogNavigation.activate(DialogConfig.CreateFolder)
    }

    fun openEditFolderEditor(uuid: Uuid) {
        dialogNavigation.activate(DialogConfig.EditFolder(uuid))
    }

    fun openDeleteFolderDialog(uuid: Uuid) {
        dialogNavigation.activate(DialogConfig.DeleteFolder(uuid))
    }

    fun openEditLayerEditor(uuid: Uuid) {
        stackNavigation.pushNew(StackConfig.Edit(uuid))
    }

    fun openDeleteLayerDialog(uuid: Uuid) {
        dialogNavigation.activate(DialogConfig.Delete(uuid))
    }

    fun copyLayer(folderUuid: Uuid?, layer: LayoutLayer) {
        onLayerCreated(folderUuid, layer)
    }

    fun moveLayer(uuid: Uuid, down: Boolean) {
        val beforeFolder = uiState.value.selectedPreset?.layout?.findParentFolderUuid(uuid)
        onLayerMoved(uuid, down)
        val afterFolder = uiState.value.selectedPreset?.layout?.findParentFolderUuid(uuid)
        if (afterFolder != null && afterFolder != beforeFolder) {
            onFolderExpandChanged(afterFolder, true)
        }
    }

    fun moveFolder(uuid: Uuid, down: Boolean) {
        onFolderMoved(uuid, down)
    }

    fun closeDialog() {
        dialogNavigation.dismiss()
    }
}
