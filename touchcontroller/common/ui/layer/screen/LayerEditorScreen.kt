/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.layer.screen

import androidx.compose.runtime.*
import com.arkivanov.decompose.value.operator.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.core.modifier.placement.padding
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.widget.Button
import top.fifthlight.combine.widget.EditText
import top.fifthlight.combine.widget.FullScreenDialog
import top.fifthlight.combine.widget.Text
import top.fifthlight.data.IntRect
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.compound.OrCondition
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.registry.ConditionRegistry
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.config.preset.info.LayerCustomConditions
import top.fifthlight.touchcontroller.common.ui.itemlist.ItemListEditor
import top.fifthlight.touchcontroller.common.ui.layer.component.ItemListChooserDialogComponent
import top.fifthlight.touchcontroller.common.ui.layer.component.LayerEditorComponent
import top.fifthlight.touchcontroller.common.ui.state.asStateFlow
import top.fifthlight.touchcontroller.common.ui.state.subscribeAsState
import top.fifthlight.touchcontroller.common.ui.theme.LocalTouchControllerTheme
import top.fifthlight.touchcontroller.common.ui.widget.Scaffold
import top.fifthlight.touchcontroller.common.ui.widget.navigation.AppBar
import top.fifthlight.touchcontroller.common.ui.widget.navigation.BackButton
import top.fifthlight.touchcontroller.common.util.state.mapState
import kotlin.reflect.KClass
import kotlin.uuid.Uuid

@Composable
fun LayerEditorScreen(component: LayerEditorComponent) {
    val dialog by component.dialog.subscribeAsState()

    val chooserComponent = (dialog.child?.instance as? ItemListChooserDialogComponent)?.component
    if (chooserComponent != null) {
        val showAppBar by chooserComponent.childStack.map { it.items.size <= 1 }.subscribeAsState()
        FullScreenDialog {
            if (showAppBar) {
                Scaffold(
                    topBar = {
                        AppBar(
                            modifier = Modifier.fillMaxWidth(),
                            leading = {
                                BackButton(
                                    screenName = Text.translatable(Texts.SCREEN_ITEM_LIST_TITLE),
                                    onClick = component::closeDialog,
                                )
                            },
                        )
                    },
                ) { modifier ->
                    Box(modifier) {
                        ItemListEditor(component = chooserComponent)
                    }
                }
            } else {
                ItemListEditor(component = chooserComponent)
            }
        }
    }

    val customConditionDialog = dialog.child?.instance
    CustomConditionDialog(
        component = customConditionDialog,
        onDismissed = component::closeDialog,
    )

    Scaffold(
        topBar = {
            AppBar(
                modifier = Modifier.fillMaxWidth(),
                leading = {
                    BackButton(
                        screenName = Text.translatable(component.screenName),
                        onClick = component::onBack,
                    )
                },
                trailing = {
                    Button(onClick = component::save) {
                        Text(Text.translatable(Texts.SCREEN_LAYER_EDITOR_SAVE))
                    }
                },
            )
        },
    ) { modifier ->
        Column(
            modifier = Modifier
                .padding(8)
                .verticalScroll(background = LocalTouchControllerTheme.current.background)
                .then(modifier),
            verticalArrangement = Arrangement.spacedBy(8),
        ) {
            val state by component.state.subscribeAsState()
            EditText(
                modifier = Modifier.fillMaxWidth(),
                value = state.name.asString(),
                onValueChanged = component::updateName,
                placeholder = Text.translatable(Texts.SCREEN_LAYER_EDITOR_NAME_PLACEHOLDER),
            )

            val condition = state.condition
            val coroutineScope = rememberCoroutineScope()
            val conditionSelection = remember { MutableStateFlow(0L) }
            val context = remember(component, coroutineScope, conditionSelection) {
                val customConditions = component.preset
                    .asStateFlow(coroutineScope, initialValue = component.preset.value)
                    .mapState { it.orElse(null)?.controlInfo?.customConditions ?: LayerCustomConditions() }

                object : ConditionEditor.Context {
                    override val customConditions = customConditions

                    override val conditionSelection = conditionSelection.asStateFlow()

                    override fun selectCondition(): Long = ++conditionSelection.value

                    override fun getConditionName(condition: Condition) =
                        ConditionRegistry[condition::class]?.name
                            ?: Text.translatable(Texts.SCREEN_LAYER_EDITOR_CONDITION_UNKNOWN)

                    override fun <C : Condition> getConditionEditor(clazz: KClass<out C>) =
                        ConditionRegistry.getEditor(clazz)

                    override fun openCustomConditionEditor(uuid: Uuid) =
                        component.openCustomConditionEditorDialog(uuid)

                    override fun openItemListChooser(initialValue: ItemList, onItemListChanged: (ItemList) -> Unit) =
                        component.openItemListChooser(initialValue, onItemListChanged)

                    @Composable
                    override fun ConditionPicker(
                        visible: Boolean,
                        anchor: IntRect,
                        onConditionPicked: (Condition) -> Unit,
                        onDismissRequested: () -> Unit,
                        onDeleted: (() -> Unit)?
                    ) {
                        val conditions by customConditions.collectAsState()
                        ConditionPicker(
                            visible = visible,
                            anchor = anchor,
                            customConditions = conditions,
                            onConditionPicked = onConditionPicked,
                            onDismissRequested = onDismissRequested,
                            onDeleted = onDeleted?.let {
                                {
                                    selectCondition()
                                    it()
                                }
                            },
                            onAddCustomCondition = {
                                component.openCustomConditionCreateDialog()
                                onDismissRequested()
                            },
                        )
                    }
                }
            }
            val editor = ConditionRegistry.getEditor(OrCondition::class)
            editor?.Editor(
                context = context,
                condition = condition,
                onValueChanged = component::updateCondition,
            )
        }
    }
}
