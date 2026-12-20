/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.chat.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.theme.blackstone.widget.AlertDialog
import top.fifthlight.combine.widget.GuideButton
import top.fifthlight.combine.widget.Text
import top.fifthlight.combine.widget.WarningButton
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.ui.chat.component.ChatSettingsComponent
import top.fifthlight.touchcontroller.common.ui.state.subscribeAsState
import top.fifthlight.touchcontroller.common.ui.widget.ColorPreferenceItem
import top.fifthlight.touchcontroller.common.ui.widget.IntSliderPreferenceItem

@Composable
fun ChatSettingsDialog(
    component: ChatSettingsComponent?,
    onClose: () -> Unit,
) = AlertDialog(
    value = component,
    valueTransformer = { it },
    modifier = Modifier.fillMaxWidth(.6f),
    onDismissRequest = onClose,
    actions = { component ->
        WarningButton(onClick = {
            component.resetSettings()
        }) {
            Text(Text.translatable(Texts.SCREEN_CHAT_SETTINGS_RESET))
        }
        GuideButton(onClick = onClose) {
            Text(Text.translatable(Texts.SCREEN_CHAT_SETTINGS_OK))
        }
    },
) { component ->
    val uiState by component.uiState.subscribeAsState()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4)
    ) {
        IntSliderPreferenceItem(
            modifier = Modifier.fillMaxWidth(),
            title = Text.translatable(Texts.SCREEN_CHAT_SETTINGS_LINE_SPACING),
            range = 0..16,
            value = uiState.lineSpacing,
            onValueChanged = {
                component.updateLineSpacing(it)
            }
        )

        ColorPreferenceItem(
            modifier = Modifier.fillMaxWidth(),
            title = Text.translatable(Texts.SCREEN_CHAT_SETTINGS_TEXT_COLOR),
            value = uiState.textColor,
            onValueChanged = {
                component.updateTextColor(it)
            }
        )
    }
}
