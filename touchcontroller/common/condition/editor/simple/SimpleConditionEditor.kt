/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.editor.simple

import androidx.compose.runtime.Composable
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor.Context

class SimpleConditionEditor<C : Condition> : ConditionEditor<C> {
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
        )
    }
}
