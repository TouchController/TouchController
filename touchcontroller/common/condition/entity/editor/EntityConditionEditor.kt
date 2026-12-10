/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.entity.editor

import androidx.compose.runtime.*
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.drawing.background
import top.fifthlight.combine.core.modifier.placement.fillMaxHeight
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.core.modifier.placement.minWidth
import top.fifthlight.combine.widget.*
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor.Context
import top.fifthlight.touchcontroller.common.condition.editor.simple.ConditionRow
import top.fifthlight.touchcontroller.common.condition.editor.simple.rememberDeleteButtonState
import top.fifthlight.touchcontroller.common.condition.entity.EntityCondition
import top.fifthlight.touchcontroller.common.ui.entitypicker.EntityPicker
import top.fifthlight.touchcontroller.common.ui.theme.LocalTouchControllerTheme
import top.fifthlight.touchcontroller.common.ui.widget.Scaffold
import top.fifthlight.touchcontroller.common.ui.widget.navigation.AppBar
import top.fifthlight.touchcontroller.common.ui.widget.navigation.BackButton

class EntityConditionEditor<C : EntityCondition>(
    val builder: (EntityCondition.Selector) -> C,
) : ConditionEditor<C> {
    private data class SelectorOption(
        val label: Text,
        val selector: EntityCondition.Selector?,
    )

    private companion object {
        val options = listOf(
            SelectorOption(Text.translatable(Texts.CONDITION_SELECTOR_ANY), EntityCondition.Selector.Any),
            SelectorOption(Text.translatable(Texts.CONDITION_SELECTOR_EMPTY), EntityCondition.Selector.Empty),
            SelectorOption(Text.translatable(Texts.CONDITION_SELECTOR_ENTITY), null),
        )
    }

    private fun selectorLabel(selector: EntityCondition.Selector): Text = when (selector) {
        EntityCondition.Selector.Any -> Text.translatable(Texts.CONDITION_SELECTOR_ANY)
        EntityCondition.Selector.Empty -> Text.translatable(Texts.CONDITION_SELECTOR_EMPTY)
        is EntityCondition.Selector.Entity -> selector.entityType?.name ?: Text.translatable(Texts.CONDITION_SELECTOR_EMPTY)
    }

    @Composable
    override fun Editor(
        context: Context,
        condition: C,
        onValueChanged: (C) -> Unit,
        onRemoved: (() -> Unit)?,
    ) {
        val (showDeleteButton, onToggleClick) = rememberDeleteButtonState(context, condition)
        var expanded by remember { mutableStateOf(false) }
        var showEntityPicker by remember { mutableStateOf(false) }
        ConditionRow(
            name = context.getConditionName(condition),
            showDeleteButton = showDeleteButton,
            onToggleClick = onToggleClick,
            onRemoved = onRemoved,
        ) {
            Select(
                modifier = Modifier
                    .minWidth(80)
                    .fillMaxHeight(),
                expanded = expanded,
                onExpandedChanged = { expanded = it },
                horizontalArrangement = Arrangement.SpaceBetween,
                dropDownContent = {
                    DropdownItemList(
                        items = options,
                        textProvider = SelectorOption::label,
                        selectedIndex = options.indexOfFirst { it.selector == condition.selector },
                        onItemSelected = { option, _ ->
                            expanded = false
                            if (option.selector != null) {
                                onValueChanged(builder(option.selector))
                            } else {
                                showEntityPicker = true
                            }
                        },
                    )
                },
            ) {
                Text(selectorLabel(condition.selector))
                SelectIcon(expanded = expanded)
            }
        }

        if (showEntityPicker) {
            FullScreenDialog(
                onDismissRequest = {
                    showEntityPicker = false
                },
            ) {
                Scaffold(
                    topBar = {
                        AppBar(
                            modifier = Modifier.fillMaxWidth(),
                            leading = {
                                BackButton(
                                    screenName = Text.translatable(Texts.SCREEN_ENTITY_TYPE_LIST_TITLE),
                                    onClick = { showEntityPicker = false },
                                )
                            },
                        )
                    },
                ) { modifier ->
                    EntityPicker(
                        modifier = Modifier
                            .background(LocalTouchControllerTheme.current.background)
                            .then(modifier),
                        onEntityChosen = { entityType ->
                            onValueChanged(builder(EntityCondition.Selector.Entity(entityType)))
                            showEntityPicker = false
                        },
                    )
                }
            }
        }
    }
}
