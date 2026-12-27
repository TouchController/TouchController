/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.item.editor

import androidx.compose.runtime.Composable
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.fillMaxHeight
import top.fifthlight.combine.widget.IconButton
import top.fifthlight.combine.widget.TintedIcon
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor.Context
import top.fifthlight.touchcontroller.common.condition.editor.simple.ConditionRow
import top.fifthlight.touchcontroller.common.condition.editor.simple.rememberDeleteButtonState
import top.fifthlight.touchcontroller.common.condition.item.HeldItemCondition
import top.fifthlight.touchcontroller.common.config.item.ItemList

class HeldItemConditionEditor<C : HeldItemCondition>(
    val builder: (ItemList) -> C,
) : ConditionEditor<C> {
    @Composable
    override fun Editor(
        context: Context,
        condition: C,
        onValueChanged: (C) -> Unit,
        onRemoved: (() -> Unit)?,
    ) {
        val (showDeleteButton, onToggleClick) = rememberDeleteButtonState(context, condition)
        ConditionRow(
            name = context.getConditionName(condition),
            showDeleteButton = showDeleteButton,
            onToggleClick = onToggleClick,
            onRemoved = onRemoved,
        ) {
            IconButton(
                modifier = Modifier.fillMaxHeight(),
                onClick = {
                    context.openItemListChooser(condition.items) {
                        onValueChanged(builder(it))
                    }
                },
            ) {
                TintedIcon(Textures.icon_edit)
            }
        }
    }
}
