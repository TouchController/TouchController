/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.compound.editor

import androidx.compose.runtime.*
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.widget.Text
import top.fifthlight.data.IntPadding
import top.fifthlight.data.IntRect
import top.fifthlight.data.IntSize
import top.fifthlight.touchcontroller.common.condition.compound.NotCondition
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor.Context

object NotConditionEditor : ConditionEditor<NotCondition> {
    @Composable
    override fun Editor(
        context: Context,
        condition: NotCondition,
        onValueChanged: (NotCondition) -> Unit,
        onRemoved: (() -> Unit)?,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .minHeight(25),
        ) {
            var showingConditionPicker by remember { mutableStateOf(false) }
            var anchor by remember { mutableStateOf(IntRect.ZERO) }
            context.ConditionPicker(
                visible = showingConditionPicker,
                anchor = anchor,
                onConditionPicked = {
                    onValueChanged(NotCondition(it))
                    showingConditionPicker = false
                },
                onDismissRequested = {
                    showingConditionPicker = false
                },
                onDeleted = onRemoved,
            )
            ListButton(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(16)
                    .anchor { anchor = it },
                minSize = IntSize(0, 0),
                padding = IntPadding(0),
                onClick = {
                    showingConditionPicker = true
                },
            ) {
                Text(
                    text = Text.literal("!"),
                    modifier = Modifier.alignment(Alignment.Center),
                )
            }
            Box(
                modifier = Modifier.weight(1f),
            ) {
                condition.condition?.let { child ->
                    context.getConditionEditor(child::class)?.Editor(
                        context = context,
                        condition = child,
                        onValueChanged = { newItem ->
                            onValueChanged(NotCondition(newItem))
                        },
                        onRemoved = {
                            onValueChanged(NotCondition(null))
                        },
                    )
                }
            }
        }
    }
}
