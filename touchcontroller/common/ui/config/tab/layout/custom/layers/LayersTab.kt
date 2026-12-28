/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.layers

import androidx.compose.runtime.*
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.theme.blackstone.widget.AlertDialog
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.theme.blackstone.widget.LocalListButtonTheme
import top.fifthlight.combine.widget.*
import top.fifthlight.data.IntRect
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.config.layout.ControllerLayout
import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer
import top.fifthlight.touchcontroller.common.config.layout.canMoveFolder
import top.fifthlight.touchcontroller.common.config.layout.canMoveLayer
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.layers.component.LayersTabComponent
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.widget.SideBarScaffold
import top.fifthlight.touchcontroller.common.ui.layer.screen.LayerEditorScreen
import top.fifthlight.touchcontroller.common.ui.state.subscribeAsState
import top.fifthlight.touchcontroller.common.util.name.TranslatableName
import kotlin.uuid.Uuid

@Composable
private fun LayerItem(
    modifier: Modifier = Modifier,
    name: Text,
    checked: Boolean,
    onSelected: () -> Unit,
    onLayerEdited: () -> Unit,
    onLayerCopied: () -> Unit,
    onLayerDeleted: () -> Unit,
) = Row(
    modifier = Modifier
        .height(IntrinsicSize.Min)
        .then(modifier)
) {
    ListButton(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        checked = checked,
        onClick = onSelected,
    ) {
        Text(
            modifier = Modifier.alignment(Alignment.CenterLeft),
            text = name,
        )
    }

    var expanded by remember { mutableStateOf(false) }
    var anchor by remember { mutableStateOf(IntRect.ZERO) }
    IconButton(
        modifier = Modifier
            .width(24)
            .minHeight(24)
            .fillMaxHeight()
            .anchor { anchor = it },
        drawableSet = LocalListButtonTheme.current.drawableSet.off,
        colorThemeSet = LocalListButtonTheme.current.colorThemeSet.off,
        onClick = {
            expanded = true
        },
    ) {
        TintedIcon(Textures.icon_menu)
    }

    DropdownMenu(
        expanded = expanded,
        anchor = anchor,
        onDismissRequest = {
            expanded = false
        }
    ) {
        DropdownItemList(
            modifier = Modifier.verticalScroll(),
            onItemSelected = { expanded = false },
            items = persistentListOf(
                Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_EDIT)) {
                    onLayerEdited()
                },
                Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_COPY)) {
                    onLayerCopied()
                },
                Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE)) {
                    onLayerDeleted()
                },
            ),
        )
    }
}

@Composable
private fun FolderItem(
    modifier: Modifier = Modifier,
    name: Text,
    expanded: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onExpandChanged: () -> Unit,
    onLayerCreated: () -> Unit,
    onFolderEdited: () -> Unit,
    onFolderMovedUp: () -> Unit,
    onFolderMovedDown: () -> Unit,
    onFolderDeleted: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .fillMaxWidth(),
        ) {
            ListButton(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onClick = onExpandChanged,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TintedIcon(
                        modifier = Modifier.padding(right = 4),
                        drawable = if (expanded) Textures.icon_up else Textures.icon_down,
                    )

                    Text(
                        modifier = Modifier.weight(1f),
                        text = name,
                    )
                }
            }

            var menuExpanded by remember { mutableStateOf(false) }
            var anchor by remember { mutableStateOf(IntRect.ZERO) }
            IconButton(
                modifier = Modifier
                    .width(24)
                    .minHeight(24)
                    .fillMaxHeight()
                    .anchor { anchor = it },
                drawableSet = LocalListButtonTheme.current.drawableSet.off,
                colorThemeSet = LocalListButtonTheme.current.colorThemeSet.off,
                onClick = {
                    menuExpanded = true
                },
            ) {
                TintedIcon(Textures.icon_menu)
            }

            DropdownMenu(
                expanded = menuExpanded,
                anchor = anchor,
                onDismissRequest = {
                    menuExpanded = false
                }
            ) {
                DropdownItemList(
                    modifier = Modifier.verticalScroll(),
                    onItemSelected = { menuExpanded = false },
                    items = buildList {
                        add(Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_CREATE_LAYER), onLayerCreated))
                        add(Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_EDIT), onFolderEdited))
                        if (canMoveUp) {
                            add(Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_MOVE_UP), onFolderMovedUp))
                        }
                        if (canMoveDown) {
                            add(Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_MOVE_DOWN), onFolderMovedDown))
                        }
                        add(Pair(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE), onFolderDeleted))
                    }.toPersistentList(),
                )
            }
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .padding(left = 8)
                    .fillMaxWidth(),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun LayersList(
    modifier: Modifier = Modifier,
    layout: ControllerLayout,
    currentSelectedLayoutUuid: Uuid? = null,
    expandedFolderUuids: PersistentSet<Uuid> = persistentSetOf(),
    onFolderExpandChanged: (Uuid) -> Unit = {},
    onFolderCreateLayer: (Uuid) -> Unit = {},
    onFolderEdited: (Uuid) -> Unit = {},
    onFolderMoved: (Uuid, Boolean) -> Unit = { _, _ -> },
    onFolderDeleted: (Uuid) -> Unit = {},
    onLayerSelected: (Uuid, LayoutLayer) -> Unit = { _, _ -> },
    onLayerEdited: (Uuid, LayoutLayer) -> Unit = { _, _ -> },
    onLayerCopied: (folderUuid: Uuid?, LayoutLayer) -> Unit = { _, _ -> },
    onLayerDeleted: (Uuid, LayoutLayer) -> Unit = { _, _ -> },
) {
    @Composable
    fun LayerItem(
        modifier: Modifier = Modifier,
        folder: ControllerLayout.Item.Folder? = null,
        item: ControllerLayout.Item.Layer,
    ) = LayerItem(
        modifier = modifier,
        name = item.name.getText(),
        checked = currentSelectedLayoutUuid == item.uuid,
        onSelected = { onLayerSelected(item.uuid, item.layer) },
        onLayerEdited = { onLayerEdited(item.uuid, item.layer) },
        onLayerCopied = { onLayerCopied(folder?.uuid, item.layer) },
        onLayerDeleted = { onLayerDeleted(item.uuid, item.layer) },
    )

    Column(modifier = modifier) {
        for (item in layout.items) {
            when (item) {
                is ControllerLayout.Item.Folder -> FolderItem(
                    modifier = Modifier.fillMaxWidth(),
                    name = item.name.getText(),
                    expanded = item.uuid in expandedFolderUuids,
                    canMoveUp = layout.canMoveFolder(item.uuid, down = false),
                    canMoveDown = layout.canMoveFolder(item.uuid, down = true),
                    onExpandChanged = { onFolderExpandChanged(item.uuid) },
                    onLayerCreated = { onFolderCreateLayer(item.uuid) },
                    onFolderEdited = { onFolderEdited(item.uuid) },
                    onFolderMovedUp = { onFolderMoved(item.uuid, false) },
                    onFolderMovedDown = { onFolderMoved(item.uuid, true) },
                    onFolderDeleted = { onFolderDeleted(item.uuid) },
                ) {
                    for (subItem in item.layers) {
                        LayerItem(
                            modifier = Modifier.fillMaxWidth(),
                            folder = item,
                            item = subItem,
                        )
                    }
                }

                is ControllerLayout.Item.Layer -> LayerItem(
                    modifier = Modifier.fillMaxWidth(),
                    item = item,
                )
            }
        }
    }
}

@Composable
fun LayersTabActions(component: LayersTabComponent) {
    val uiState by component.uiState.subscribeAsState()
    IconButton(
        enabled = uiState.selectedPreset != null,
        onClick = component::openCreateLayerEditor,
    ) {
        TintedIcon(Textures.icon_add)
    }
    IconButton(
        enabled = uiState.selectedPreset != null,
        onClick = component::openCreateFolderEditor,
    ) {
        TintedIcon(Textures.icon_add_folder)
    }
}

@Composable
fun LayersTab(component: LayersTabComponent) {
    val stack by component.childStack.subscribeAsState()
    when (val instance = stack.active.instance) {
        is LayersTabComponent.StackComponent.List -> LayersScreen(component)
        is LayersTabComponent.StackComponent.Editor -> LayerEditorScreen(instance.component)
    }
}

@Composable
private fun LayersScreen(component: LayersTabComponent) {
    val uiState by component.uiState.subscribeAsState()
    val selectedPreset = uiState.selectedPreset
    val selectedLayerUuid = uiState.selectedLayerUuid
    val expandedFolderUuids by component.expandedFolderUuids.subscribeAsState()
    val dialog by component.dialog.subscribeAsState()

    AlertDialog(
        value = dialog.child?.instance,
        valueTransformer = { it as? LayersTabComponent.DialogComponent.Delete },
        onDismissRequest = component::closeDialog,
        actions = { state ->
            WarningButton(
                onClick = {
                    state.onDeleted()
                    component.closeDialog()
                },
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_LAYER_DELETE))
            }
            Button(
                onClick = component::closeDialog,
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_LAYER_CANCEL))
            }
        }
    ) { state ->
        Column(
            verticalArrangement = Arrangement.spacedBy(4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_LAYER_1))
            Text(Text.format(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_LAYER_2, state.layerName))
        }
    }

    AlertDialog(
        value = dialog.child?.instance,
        valueTransformer = { it as? LayersTabComponent.DialogComponent.CreateFolder },
        onDismissRequest = component::closeDialog,
        title = {
            Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_CREATE_FOLDER))
        },
        actions = { state ->
            GuideButton(
                onClick = {
                    state.onCreated(state.name.value)
                    component.closeDialog()
                },
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_CREATE_FOLDER_CREATE))
            }
            Button(
                onClick = component::closeDialog,
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_CREATE_FOLDER_CANCEL))
            }
        },
    ) { state ->
        val name by state.name.subscribeAsState()
        Column(
            modifier = Modifier.fillMaxWidth(.5f),
            verticalArrangement = Arrangement.spacedBy(4),
        ) {
            EditText(
                modifier = Modifier.fillMaxWidth(),
                value = name.asString(),
                onValueChanged = { state.name.value = TranslatableName.Literal(it) },
                placeholder = Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_FOLDER_NAME_PLACEHOLDER),
            )
        }
    }

    AlertDialog(
        value = dialog.child?.instance,
        valueTransformer = { it as? LayersTabComponent.DialogComponent.EditFolder },
        onDismissRequest = component::closeDialog,
        title = {
            Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_EDIT_FOLDER))
        },
        actions = { state ->
            GuideButton(
                onClick = {
                    state.onEdited(state.name.value)
                    component.closeDialog()
                },
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_EDIT_FOLDER_OK))
            }
            Button(
                onClick = component::closeDialog,
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_EDIT_FOLDER_CANCEL))
            }
        },
    ) { state ->
        val name by state.name.subscribeAsState()
        Column(
            modifier = Modifier.fillMaxWidth(.5f),
            verticalArrangement = Arrangement.spacedBy(4),
        ) {
            EditText(
                modifier = Modifier.fillMaxWidth(),
                value = name.asString(),
                onValueChanged = { state.name.value = TranslatableName.Literal(it) },
                placeholder = Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_FOLDER_NAME_PLACEHOLDER),
            )
        }
    }

    AlertDialog(
        value = dialog.child?.instance,
        valueTransformer = { it as? LayersTabComponent.DialogComponent.DeleteFolder },
        onDismissRequest = component::closeDialog,
        actions = { state ->
            if (state.hasChildren) {
                WarningButton(
                    onClick = {
                        state.onDeleted(false)
                        component.closeDialog()
                    },
                ) {
                    Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_FOLDER_DELETE_ALL))
                }
                Button(
                    onClick = {
                        state.onDeleted(true)
                        component.closeDialog()
                    },
                ) {
                    Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_FOLDER_KEEP_LAYERS))
                }
            } else {
                WarningButton(
                    onClick = {
                        state.onDeleted(false)
                        component.closeDialog()
                    },
                ) {
                    Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_FOLDER_DELETE))
                }
            }
            Button(
                onClick = component::closeDialog,
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_FOLDER_CANCEL))
            }
        },
    ) { state ->
        Column(
            verticalArrangement = Arrangement.spacedBy(4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_FOLDER_1))
            Text(Text.format(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE_FOLDER_2, state.folderName))
        }
    }

    SideBarScaffold(
        modifier = Modifier.fillMaxSize(),
        title = {
            Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS))
        },
        actions = {
            val canMoveUp = selectedPreset != null && selectedLayerUuid != null &&
                selectedPreset.layout.canMoveLayer(selectedLayerUuid, down = false)
            val canMoveDown = selectedPreset != null && selectedLayerUuid != null &&
                selectedPreset.layout.canMoveLayer(selectedLayerUuid, down = true)
            Button(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                enabled = canMoveUp,
                onClick = {
                    selectedLayerUuid?.let { component.moveLayer(it, down = false) }
                },
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_MOVE_UP))
            }
            Button(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                enabled = canMoveDown,
                onClick = {
                    selectedLayerUuid?.let { component.moveLayer(it, down = true) }
                },
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_MOVE_DOWN))
            }
        },
    ) {
        if (selectedPreset != null) {
            Column(
                modifier = Modifier
                    .verticalScroll()
                    .fillMaxSize()
            ) {
                LayersList(
                    modifier = Modifier
                        .padding(4)
                        .fillMaxWidth(),
                    layout = selectedPreset.layout,
                    currentSelectedLayoutUuid = selectedLayerUuid,
                    expandedFolderUuids = expandedFolderUuids,
                    onFolderExpandChanged = component::toggleFolderExpanded,
                    onFolderCreateLayer = component::openCreateLayerEditor,
                    onFolderEdited = component::openEditFolderEditor,
                    onFolderMoved = component::moveFolder,
                    onFolderDeleted = component::openDeleteFolderDialog,
                    onLayerSelected = { uuid, _ ->
                        component.selectLayer(uuid)
                    },
                    onLayerEdited = { uuid, _ ->
                        component.openEditLayerEditor(uuid)
                    },
                    onLayerCopied = { folderUuid, layer ->
                        component.copyLayer(folderUuid, layer)
                    },
                    onLayerDeleted = { uuid, _ ->
                        component.openDeleteLayerDialog(uuid)
                    },
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                alignment = Alignment.Center,
            ) {
                Text(Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_NO_PRESET_SELECTED))
            }
        }
    }
}
