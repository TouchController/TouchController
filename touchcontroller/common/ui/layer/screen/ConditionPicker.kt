/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.layer.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.layout.Axis
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.fillMaxHeight
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.core.modifier.placement.minWidth
import top.fifthlight.combine.core.modifier.placement.padding
import top.fifthlight.combine.core.modifier.scroll.rememberScrollState
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.paint.Colors
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.theme.LocalTheme
import top.fifthlight.combine.widget.DropdownItem
import top.fifthlight.combine.widget.DropdownItemList
import top.fifthlight.combine.widget.DropdownMenu
import top.fifthlight.combine.widget.Text
import top.fifthlight.data.IntRect
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.custom.PresetCustomCondition
import top.fifthlight.touchcontroller.common.condition.registry.ConditionGroupRegistry
import top.fifthlight.touchcontroller.common.condition.registry.ConditionRegistry
import top.fifthlight.touchcontroller.common.config.preset.info.LayerCustomConditions

@Composable
fun ConditionPicker(
    visible: Boolean,
    anchor: IntRect,
    customConditions: LayerCustomConditions,
    onConditionPicked: (Condition) -> Unit,
    onDismissRequested: () -> Unit,
    onDeleted: (() -> Unit)? = null,
    onAddCustomCondition: (() -> Unit)? = null,
) {
    DropdownMenu(
        anchor = anchor,
        drawableSet = LocalTheme.current.drawables.selectFloatPanel,
        expanded = visible,
        anchorAlignment = Alignment.CenterRight,
        menuAlignment = Alignment.CenterLeft,
        axis = Axis.HORIZONTAL,
        onDismissRequest = onDismissRequested,
    ) {
        Column(
            modifier = Modifier
                .padding(4)
                .verticalScroll(rememberScrollState())
                .fillMaxHeight(.9f)
                .minWidth(120)
                .fillMaxWidth(.3f),
            verticalArrangement = Arrangement.spacedBy(4),
        ) {
            if (onDeleted != null) {
                DropdownItem(
                    modifier = Modifier.fillMaxWidth(),
                    text = Text.translatable(Texts.SCREEN_CUSTOM_CONTROL_LAYOUT_LAYERS_DELETE),
                    onClicked = onDeleted,
                )
            }

            val groups = remember { ConditionGroupRegistry.values.toPersistentList() }
            for (group in groups) {
                Text(
                    text = group.name,
                    color = Colors.SECONDARY_WHITE,
                )
                val items = remember(group) {
                    ConditionRegistry.getGroupItems(group).toPersistentList()
                }
                DropdownItemList(
                    modifier = Modifier.fillMaxWidth(),
                    items = items.mapNotNull { entry ->
                        val name = entry.name ?: return@mapNotNull null
                        val factory = entry.factory ?: return@mapNotNull null
                        name to { onConditionPicked(factory()) }
                    }.toPersistentList()
                )
            }

            Text(
                text = Text.translatable(Texts.CONDITION_GROUP_CUSTOM),
                color = Colors.SECONDARY_WHITE,
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                for ((uuid, condition) in customConditions) {
                    DropdownItem(
                        modifier = Modifier.fillMaxWidth(),
                        text = condition.name?.let(Text::literal)
                            ?: Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_UNNAMED),
                        onClicked = {
                            onConditionPicked(PresetCustomCondition(uuid))
                        },
                    )
                }
                if (onAddCustomCondition != null) {
                    DropdownItem(
                        modifier = Modifier.fillMaxWidth(),
                        text = Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_ADD),
                        onClicked = onAddCustomCondition,
                    )
                }
            }
        }
    }
}
