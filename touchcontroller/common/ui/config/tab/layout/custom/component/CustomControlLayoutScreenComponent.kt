/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.children.ChildNavState.Status
import com.arkivanov.decompose.router.pages.*
import com.arkivanov.decompose.value.*
import com.arkivanov.decompose.value.operator.map
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.collections.immutable.*
import top.fifthlight.touchcontroller.common.config.PresetConfig
import top.fifthlight.touchcontroller.common.config.layout.*
import top.fifthlight.touchcontroller.common.config.preset.LayoutPreset
import top.fifthlight.touchcontroller.common.config.preset.PresetsContainer
import top.fifthlight.touchcontroller.common.control.ControllerWidget
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.layers.component.LayersTabComponent
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.layers.state.LayersTabState
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.presets.component.PresetsTabComponent
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.state.CustomControlLayoutTabState
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.state.UndoStack
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.tab.CustomTabComponent
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.tab.CustomTabConfig
import top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.widgets.component.WidgetsTabComponent
import top.fifthlight.touchcontroller.common.ui.state.subscribeDistinct
import top.fifthlight.touchcontroller.common.ui.state.watchDistinct
import top.fifthlight.touchcontroller.common.util.name.TranslatableName
import top.fifthlight.touchcontroller.common.util.uuid.fastRandomUuid
import java.util.*
import kotlin.jvm.optionals.getOrNull
import kotlin.uuid.Uuid

class CustomControlLayoutScreenComponent(
    componentContext: ComponentContext,
    config: Value<PresetConfig>,
    private val onPresetConfigChanged: (editor: PresetConfig.Custom.() -> PresetConfig.Custom) -> Unit,
    private val presets: Value<PresetsContainer>,
    private val onPresetSaved: (Uuid, LayoutPreset, create: Boolean) -> Unit,
    private val onPresetDeleted: (uuid: Uuid) -> Unit,
    private val onPresetOrderChanged: (ImmutableList<Uuid>) -> Unit,
    private val onAddWidgetPreset: (ControllerWidget) -> Unit,
    private val widgetPresets: Value<PersistentList<ControllerWidget>>,
    private val onWidgetPresetsSaved: (PersistentList<ControllerWidget>) -> Unit,
    private val onBack: () -> Unit,
) : ComponentContext by componentContext {
    private val _expandedFolderUuids = MutableValue(persistentSetOf<Uuid>())
    val expandedFolderUuids: Value<PersistentSet<Uuid>> = _expandedFolderUuids

    private val _uiState = MutableValue(
        CustomControlLayoutTabState(
            allPresets = presets.value,
        )
    )
    val uiState: Value<CustomControlLayoutTabState> = _uiState

    private val navigation = PagesNavigation<CustomTabConfig>()
    val childPages: Value<ChildPages<CustomTabConfig, CustomTabComponent>> = childPages(
        source = navigation,
        serializer = null,
        initialPages = {
            Pages(
                items = CustomTabConfig.all,
                selectedIndex = 0,
            )
        },
        pageStatus = { index, pages ->
            when (index) {
                pages.selectedIndex -> Status.RESUMED
                else -> Status.CREATED
            }
        },
        handleBackButton = false,
        childFactory = { config, context ->
            when (config) {
                CustomTabConfig.Layers -> CustomTabComponent.Layers(
                    LayersTabComponent(
                        componentContext = context,
                        uiState = uiState.map {
                            LayersTabState(
                                selectedPreset = it.selectedPreset,
                                selectedLayerUuid = it.selectedLayerUuid,
                            )
                        },
                        expandedFolderUuids = expandedFolderUuids,
                        onLayerSelected = ::selectLayer,
                        onLayerCreated = ::createLayer,
                        onLayerEdited = ::editLayer,
                        onLayerDeleted = ::deleteLayer,
                        onLayerMoved = ::moveLayer,
                        onFolderCreated = ::createFolder,
                        onFolderEdited = ::editFolder,
                        onFolderMoved = ::moveFolder,
                        onFolderDeleted = ::deleteFolder,
                        onCustomConditionsChanged = { conditions ->
                            editPreset(deselectWidget = false) {
                                copy(controlInfo = controlInfo.copy(customConditions = conditions))
                            }
                        },
                        onFolderExpandChanged = { uuid, expanded ->
                            _expandedFolderUuids.update {
                                if (expanded) {
                                    it.add(uuid)
                                } else {
                                    it.remove(uuid)
                                }
                            }
                        }
                    )
                )

                CustomTabConfig.Properties -> CustomTabComponent.Properties

                CustomTabConfig.Widgets -> CustomTabComponent.Widgets(
                    WidgetsTabComponent(
                        componentContext = context,
                        widgetPresets = widgetPresets,
                        selectedWidget = uiState.map { Optional.ofNullable(it.selectedWidget) },
                        onWidgetPresetsChanged = onWidgetPresetsSaved,
                        onWidgetAdded = { newWidget(it) },
                        onAddWidgetPreset = onAddWidgetPreset,
                    )
                )

                CustomTabConfig.Presets -> CustomTabComponent.Presets(
                    PresetsTabComponent(
                        componentContext = context,
                        presets = uiState.map { it.allPresets },
                        selectedPreset = uiState.map { Pair(it.selectedPresetUuid, it.selectedPreset) },
                        onPresetSelected = ::selectPreset,
                        onPresetCreated = { preset ->
                            val uuid = fastRandomUuid()
                            onPresetSaved(uuid, preset, true)
                            selectPreset(uuid)
                        },
                        onPresetEdited = { uuid, name, controlInfo ->
                            val state = uiState.value
                            val newPreset = if (state.selectedPresetUuid == uuid) {
                                editPreset(deselectWidget = false) {
                                    copy(
                                        name = name,
                                        controlInfo = controlInfo,
                                    )
                                }
                            } else {
                                val preset = state.allPresets[uuid] ?: return@PresetsTabComponent
                                preset.copy(
                                    name = name,
                                    controlInfo = controlInfo,
                                )
                            }
                            newPreset?.let { onPresetSaved(uuid, it, false) }
                        },
                        onPresetDeleted = { uuid ->
                            onPresetDeleted(uuid)
                            updateState {
                                if (selectedPresetUuid == uuid) {
                                    copy(
                                        selectedPresetUuid = null,
                                        undoStack = null,
                                    )
                                } else {
                                    this
                                }
                            }
                        },
                        onPresetOrderChanged = onPresetOrderChanged,
                    )
                )
            }
        }
    )

    private fun findFirstLayer(layout: ControllerLayout): Pair<Uuid?, Uuid?> {
        for (item in layout.items) {
            when (item) {
                is ControllerLayout.Item.Folder -> {
                    val firstLayer = item.layers.firstOrNull() ?: continue
                    return item.uuid to firstLayer.uuid
                }

                is ControllerLayout.Item.Layer -> {
                    return null to item.uuid
                }
            }
        }
        return null to null
    }

    init {
        uiState.subscribe(lifecycle) { state ->
            _expandedFolderUuids.update { current ->
                if (current.isEmpty()) {
                    return@update current
                }
                val layout = state.selectedPreset?.layout ?: return@update persistentSetOf()
                current.filter { layout.getFolder(it) != null }.toPersistentSet()
            }
        }
        config.map { Optional.ofNullable((it as? PresetConfig.Custom)?.uuid) }.subscribeDistinct(lifecycle) {
            updateState {
                val presetUuid = it.getOrNull()
                if (presetUuid != null) {
                    val currentPreset = presets.value[presetUuid]
                    val (folderUuid, layerUuid) = currentPreset?.layout
                        ?.let { layout -> findFirstLayer(layout) }
                        ?: (null to null)
                    folderUuid?.let { _expandedFolderUuids.update { current -> current + folderUuid } }
                    copy(
                        selectedPresetUuid = it.getOrNull(),
                        selectedLayerUuid = layerUuid,
                    )
                } else {
                    copy(
                        selectedPresetUuid = null,
                        selectedLayerUuid = null,
                    )
                }
            }
        }

        presets.subscribe(lifecycle) { presets ->
            updateState { copy(allPresets = presets) }
        }

        uiState.subscribe(lifecycle) { state ->
            val uuid = state.selectedPresetUuid
            val presetConfig = config.value
            if (presetConfig is PresetConfig.Custom && presetConfig.uuid != uuid) {
                onPresetConfigChanged { copy(uuid = uuid) }
            }
        }

        uiState.map { Pair(it.selectedPresetUuid, it.selectedPreset) }.watchDistinct { (newUuid, _), old ->
            val (oldUuid, oldPreset) = old ?: Pair(null, null)
            if (oldPreset != null && (oldUuid != newUuid)) {
                onPresetSaved(oldUuid!!, oldPreset, false)
            }
        }

        lifecycle.subscribe(object : Lifecycle.Callbacks {
            override fun onDestroy() {
                val state = _uiState.value
                val preset = state.selectedPreset ?: return
                onPresetSaved(state.selectedPresetUuid!!, preset, false)
            }
        })
    }

    private fun updateState(updater: CustomControlLayoutTabState.() -> CustomControlLayoutTabState) =
        _uiState.updateAndGet { original ->
            val new = updater(original)
            val changedPreset = new.selectedPresetUuid != original.selectedPresetUuid
            val newNull = new.selectedPreset != null
            val originalNull = original.selectedPreset != null

            new.copy(
                undoStack = if (changedPreset || (newNull != originalNull)) {
                    new.selectedPreset?.let { UndoStack(it) }
                } else {
                    new.undoStack ?: new.selectedPreset?.let { UndoStack(it) }
                },
                selectedLayerUuid = new.selectedLayerUuid.takeIf {
                    it != null && new.selectedPreset?.layout?.getLayer(it) != null
                },
            )
        }

    data class EditPresetResult(
        val preset: LayoutPreset,
        val selectedLayerUuid: Optional<Uuid>?,
        val selectedWidgetIndex: Int?,
    )

    private fun editPreset(
        editor: LayoutPreset.() -> EditPresetResult,
    ): LayoutPreset? = updateState {
        val preset = selectedPreset ?: return@updateState this
        val (newPreset, selectLayerUuid, selectWidgetIndex) = editor(preset)
        copy(
            allPresets = PresetsContainer(
                presets = allPresets.put(selectedPresetUuid!!, newPreset),
                order = allPresets.order,
            ),
            selectedLayerUuid = if (selectLayerUuid != null) selectLayerUuid.getOrNull() else selectedLayerUuid,
            selectedWidgetIndex = selectWidgetIndex ?: selectedWidgetIndex,
            undoStack = if (newPreset != preset) {
                undoStack?.plus(newPreset) ?: UndoStack(newPreset)
            } else {
                undoStack
            },
        )
    }.selectedPreset

    private fun editPreset(
        deselectLayer: Boolean = false,
        deselectWidget: Boolean,
        editor: LayoutPreset.() -> LayoutPreset,
    ) = editPreset {
        val newPreset = editor(this)
        EditPresetResult(
            preset = newPreset,
            selectedLayerUuid = if (deselectLayer) Optional.empty() else null,
            selectedWidgetIndex = if (deselectWidget) -1 else null,
        )
    }

    private fun editLayer(
        deselectWidget: Boolean = false,
        editor: LayoutLayer.() -> LayoutLayer,
    ) {
        editPreset(deselectWidget = deselectWidget) {
            val uiState = uiState.value
            val selectedLayerUuid = uiState.selectedLayerUuid ?: return@editPreset this
            val selectedLayer = uiState.selectedLayer ?: return@editPreset this
            copy(layout = layout.set(selectedLayerUuid, editor(selectedLayer), create = false))
        }
    }

    fun selectLayer(uuid: Uuid) {
        updateState {
            copy(
                selectedLayerUuid = uuid,
                selectedWidgetIndex = -1,
            )
        }
    }

    fun createLayer(folderUuid: Uuid?, layer: LayoutLayer) {
        editPreset {
            val (newLayout, uuid) = layout.addLayer(layer, folderUuid)
            uuid ?: return@editPreset EditPresetResult(this, null, null)
            EditPresetResult(
                preset = copy(layout = newLayout),
                selectedLayerUuid = Optional.of(uuid),
                selectedWidgetIndex = -1,
            )
        }
    }

    fun moveLayer(uuid: Uuid, down: Boolean) {
        editPreset(deselectWidget = false) {
            copy(layout = layout.moveLayer(uuid, down))
        }
    }

    fun createFolder(name: TranslatableName) {
        val folder = ControllerLayout.Item.Folder(
            uuid = fastRandomUuid(),
            name = name,
        )
        editPreset(deselectWidget = false) {
            copy(layout = layout + folder)
        }
    }

    fun editFolder(uuid: Uuid, name: TranslatableName) {
        editPreset(deselectWidget = false) {
            val folder = layout.getFolder(uuid) ?: return@editPreset this
            copy(layout = layout.set(uuid, folder.copy(name = name), create = false))
        }
    }

    fun moveFolder(uuid: Uuid, down: Boolean) {
        editPreset(deselectWidget = false) {
            val newLayout = layout.moveFolder(uuid, down)
            copy(layout = newLayout)
        }
    }

    fun deleteFolder(uuid: Uuid, keepChildren: Boolean) {
        val state = uiState.value
        val layout = state.selectedPreset?.layout ?: return
        val folder = layout.getFolder(uuid) ?: return
        val shouldDeselect = !keepChildren && state.selectedLayerUuid != null &&
                folder.layers.any { it.uuid == state.selectedLayerUuid }
        editPreset(deselectLayer = shouldDeselect, deselectWidget = shouldDeselect) {
            copy(layout = layout.remove(uuid, keepChildren = keepChildren))
        }
    }

    fun deleteLayer(uuid: Uuid) {
        val layout = uiState.value.selectedPreset?.layout ?: return
        if (layout.getLayer(uuid) == null) {
            return
        }
        editPreset(deselectLayer = true, deselectWidget = true) {
            copy(layout = layout.remove(uuid))
        }
    }

    fun editLayer(uuid: Uuid, layer: LayoutLayer) {
        editPreset(deselectWidget = false) {
            copy(layout = layout.set(uuid, layer, create = false))
        }
    }

    fun setShowSideBar(showSideBar: Boolean, autoToggle: Boolean = false) {
        updateState {
            copy(
                showSideBar = showSideBar,
                sideBarAutoToggle = autoToggle,
            )
        }
    }

    fun setMoveLocked(moveLocked: Boolean) {
        updateState { copy(moveLocked = moveLocked) }
    }

    fun setHighlight(highlight: Boolean) {
        updateState { copy(highlight = highlight) }
    }

    fun undo() {
        updateState { copy(undoStack = undoStack?.undo()) }
    }

    fun redo() {
        updateState { copy(undoStack = undoStack?.redo()) }
    }

    fun addWidgetPreset(widget: ControllerWidget) {
        onAddWidgetPreset(widget)
    }

    fun newWidget(widget: ControllerWidget): Int {
        val newWidget = widget.newId()
        var index = 0
        this@CustomControlLayoutScreenComponent.editLayer(deselectWidget = true) {
            copy(widgets = widgets.add(newWidget)).also {
                index = it.widgets.size - 1
            }
        }
        updateState { copy(selectedWidgetIndex = index) }
        return index
    }

    fun deleteWidget(index: Int) {
        this@CustomControlLayoutScreenComponent.editLayer(deselectWidget = true) { copy(widgets = widgets.removeAt(index)) }
    }

    fun selectWidget(index: Int) {
        updateState { copy(selectedWidgetIndex = index) }
    }

    fun editWidget(index: Int, widget: ControllerWidget) {
        this@CustomControlLayoutScreenComponent.editLayer { copy(widgets = widgets.set(index, widget)) }
    }

    fun copyWidget(widget: ControllerWidget) {
        updateState { copy(copiedWidget = widget) }
    }

    fun selectPreset(uuid: Uuid) {
        updateState {
            if (uuid == selectedPresetUuid) {
                return@updateState this
            }
            val newPreset = presets.value[uuid] ?: return@updateState this
            val (folderUuid, layerUuid) = findFirstLayer(newPreset.layout)
            folderUuid?.let { _expandedFolderUuids.update { current -> current + folderUuid } }
            copy(
                selectedPresetUuid = uuid,
                selectedLayerUuid = layerUuid,
                selectedWidgetIndex = -1,
                undoStack = null,
            )
        }
    }

    fun selectTab(config: CustomTabConfig) {
        setShowSideBar(true)
        navigation.select(childPages.value.items.indexOfFirst { it.configuration == config })
    }

    fun onBack() {
        onBack.invoke()
    }
}
