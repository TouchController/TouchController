/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.custom.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.fillMaxHeight
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.widget.IconButton
import top.fifthlight.combine.widget.TintedIcon
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.condition.custom.PresetCustomCondition
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor.Context
import top.fifthlight.touchcontroller.common.condition.editor.simple.ConditionRow
import top.fifthlight.touchcontroller.common.condition.editor.simple.rememberDeleteButtonState

object PresetCustomConditionEditor : ConditionEditor<PresetCustomCondition> {
    @Composable
    override fun Editor(
        context: Context,
        condition: PresetCustomCondition,
        onValueChanged: (PresetCustomCondition) -> Unit,
        onRemoved: (() -> Unit)?,
    ) {
        val customConditions by context.customConditions.collectAsState()
        val (showDeleteButton, onToggleClick) = rememberDeleteButtonState(context, condition)
        val item = customConditions.conditions
            .firstOrNull { it.first == condition.uuid }
        val name = item?.let { (_, item) ->
            item.name
                ?.let { Text.literal(it) }
                ?: Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_UNNAMED)
        } ?: Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_UNKNOWN)
        ConditionRow(
            modifier = Modifier.fillMaxWidth(),
            name = name,
            showDeleteButton = showDeleteButton,
            onToggleClick = onToggleClick,
            onRemoved = onRemoved,
        ) {
            if (showDeleteButton) {
                IconButton(
                    modifier = Modifier.fillMaxHeight(),
                    onClick = { context.openCustomConditionEditor(condition.uuid) },
                ) {
                    TintedIcon(Textures.icon_edit)
                }
            }
        }
    }
}
