/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.editor.simple

import androidx.compose.runtime.*
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.core.widget.layout.RowScope
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.widget.IconButton
import top.fifthlight.combine.widget.Text
import top.fifthlight.combine.widget.TintedIcon
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor

@Composable
fun rememberDeleteButtonState(
    context: ConditionEditor.Context,
    condition: Condition,
): Pair<Boolean, () -> Unit> {
    var showDeleteButton by remember(condition) { mutableStateOf(false) }
    var myRevision by remember(condition) { mutableStateOf(Long.MIN_VALUE) }
    val revision by context.conditionSelection.collectAsState()
    LaunchedEffect(revision) {
        if (revision != myRevision) {
            showDeleteButton = false
        }
    }
    return showDeleteButton to {
        if (!showDeleteButton) {
            myRevision = context.selectCondition()
            showDeleteButton = true
        } else {
            showDeleteButton = false
        }
    }
}

@Composable
fun ConditionRow(
    modifier: Modifier = Modifier,
    name: Text,
    showDeleteButton: Boolean,
    onToggleClick: () -> Unit,
    onRemoved: (() -> Unit)?,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .minHeight(25),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ListButton(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            checked = showDeleteButton,
            onClick = onToggleClick,
        ) {
            Text(name)
        }
        trailing()
        if (showDeleteButton && onRemoved != null) {
            IconButton(
                modifier = Modifier.fillMaxHeight(),
                onClick = onRemoved,
            ) {
                TintedIcon(Textures.icon_delete)
            }
        }
    }
}
