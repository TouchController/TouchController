/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.compound.editor

import androidx.compose.runtime.*
import kotlinx.collections.immutable.PersistentList
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.widget.Text
import top.fifthlight.data.IntPadding
import top.fifthlight.data.IntRect
import top.fifthlight.data.IntSize
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor.Context

class ListConditionEditor<C : Condition>(
    val label: Text,
    val listGetter: (C) -> PersistentList<Condition>,
    val builder: (PersistentList<Condition>) -> C,
) : ConditionEditor<C> {
    @Composable
    override fun Editor(
        context: Context,
        condition: C,
        onValueChanged: (C) -> Unit,
        onRemoved: (() -> Unit)?,
    ) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .fillMaxWidth(),
        ) {
            var showingConditionPicker by remember { mutableStateOf(false) }
            var anchor by remember { mutableStateOf(IntRect.ZERO) }
            context.ConditionPicker(
                visible = showingConditionPicker,
                anchor = anchor,
                onConditionPicked = {
                    onValueChanged(builder(listGetter(condition).add(it)))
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
                    modifier = Modifier.alignment(Alignment.Center),
                    text = label,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .minHeight(25),
            ) {
                for ((index, item) in listGetter(condition).withIndex()) {
                    context.getConditionEditor(item::class)?.Editor(
                        context = context,
                        condition = item,
                        onValueChanged = { newItem ->
                            onValueChanged(builder(listGetter(condition).set(index, newItem)))
                        },
                        onRemoved = {
                            onValueChanged(builder(listGetter(condition).removeAt(index)))
                        },
                    )
                }
            }
        }
    }
}
