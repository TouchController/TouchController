/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.layer.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.theme.blackstone.widget.AlertDialog
import top.fifthlight.combine.widget.*
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.ui.layer.component.CustomConditionDialogComponent
import top.fifthlight.touchcontroller.common.ui.layer.component.LayerEditorComponent
import top.fifthlight.touchcontroller.common.ui.state.subscribeAsState

@Composable
fun CustomConditionDialog(
    component: LayerEditorComponent.DialogComponent?,
    onDismissed: () -> Unit,
) {
    AlertDialog(
        modifier = Modifier.fillMaxWidth(.6f),
        value = component,
        valueTransformer = { it as? CustomConditionDialogComponent },
        onDismissRequest = onDismissed,
        title = {
            Text(Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_EDIT))
        },
        actions = { component ->
            WarningButton(onClick = component::deleteCondition) {
                Text(Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_EDIT_DELETE))
            }
            Button(onClick = onDismissed) {
                Text(Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_EDIT_CANCEL))
            }
            GuideButton(onClick = { component.save() }) {
                Text(Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_EDIT_OK))
            }
        },
    ) { component ->
        val name by component.name.subscribeAsState()
        EditText(
            modifier = Modifier.fillMaxWidth(),
            value = name,
            onValueChanged = component::setName,
            placeholder = Text.translatable(Texts.SCREEN_LAYER_EDITOR_CUSTOM_CONDITION_NAME_PLACEHOLDER),
        )
    }
}
