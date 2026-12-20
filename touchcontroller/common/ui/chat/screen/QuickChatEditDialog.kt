/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.chat.screen

import androidx.compose.runtime.*
import kotlinx.collections.immutable.PersistentList
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.placement.IntrinsicSize
import top.fifthlight.combine.core.modifier.placement.fillMaxHeight
import top.fifthlight.combine.core.modifier.placement.fillMaxWidth
import top.fifthlight.combine.core.modifier.placement.height
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.theme.blackstone.widget.AlertDialog
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.widget.*
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem
import top.fifthlight.touchcontroller.common.ui.chat.component.QuickChatEditComponent
import top.fifthlight.touchcontroller.common.ui.state.subscribeAsState

private fun QuickChatItem.SendMethod.displayText(): Text = when (this) {
    QuickChatItem.SendMethod.SEND_IMMEDIATELY ->
        Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_METHOD_SEND_IMMEDIATELY)

    QuickChatItem.SendMethod.REPLACE ->
        Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_METHOD_REPLACE)

    QuickChatItem.SendMethod.INSERT ->
        Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_METHOD_INSERT)
}

@Composable
private fun QuickChatEditList(
    modifier: Modifier = Modifier,
    items: PersistentList<QuickChatItem>,
    selectedIndex: Int?,
    onItemSelected: (Int) -> Unit,
) {
    if (items.isNotEmpty()) {
        Column(
            modifier = Modifier
                .verticalScroll()
                .then(modifier),
        ) {
            for ((index, item) in items.withIndex()) {
                ListButton(
                    modifier = Modifier.fillMaxWidth(),
                    checked = selectedIndex == index,
                    onClick = { onItemSelected(index) },
                ) {
                    Text(
                        modifier = Modifier.alignment(Alignment.CenterLeft),
                        text = item.text.takeIf { it.isNotEmpty() }?.let(Text::literal)
                            ?: Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_EMPTY_ITEM),
                    )
                }
            }
        }
    } else {
        Box(
            modifier = modifier,
            alignment = Alignment.Center,
        ) {
            Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EMPTY))
        }
    }
}

@Composable
private fun QuickChatEditToolbar(
    modifier: Modifier = Modifier,
    canDelete: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onAdd: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .then(modifier),
    ) {
        IconButton(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            onClick = onAdd,
        ) {
            Icon(Textures.icon_add)
        }
        IconButton(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            enabled = canDelete,
            onClick = onDelete,
        ) {
            Icon(Textures.icon_delete)
        }
        IconButton(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            enabled = canMoveUp,
            onClick = onMoveUp,
        ) {
            Icon(Textures.icon_up)
        }
        IconButton(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            enabled = canMoveDown,
            onClick = onMoveDown,
        ) {
            Icon(Textures.icon_down)
        }
    }
}

@Composable
private fun QuickChatItemDetail(
    modifier: Modifier = Modifier,
    item: QuickChatItem?,
    onTextChanged: (String) -> Unit,
    onMethodChanged: (QuickChatItem.SendMethod) -> Unit,
) {
    if (item == null) {
        Box(modifier = modifier)
        return
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8),
    ) {
        EditText(
            modifier = Modifier.fillMaxWidth(),
            value = item.text,
            onValueChanged = onTextChanged,
            placeholder = Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_PLACEHOLDER),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_METHOD))

            var expanded by remember { mutableStateOf(false) }
            val methods = QuickChatItem.SendMethod.entries
            Select(
                expanded = expanded,
                onExpandedChanged = { expanded = it },
                horizontalArrangement = Arrangement.SpaceBetween,
                dropDownContent = {
                    DropdownItemList(
                        items = methods,
                        textProvider = { it.displayText() },
                        selectedIndex = methods.indexOf(item.method),
                        onItemSelected = { method, _ ->
                            onMethodChanged(method)
                            expanded = false
                        },
                    )
                },
            ) {
                Text(text = item.method.displayText())
                SelectIcon(expanded = expanded)
            }
        }
    }
}

@Composable
fun QuickChatEditDialog(
    component: QuickChatEditComponent?,
    onClose: () -> Unit,
) {
    AlertDialog(
        value = component,
        valueTransformer = { it },
        modifier = Modifier.fillMaxWidth(.8f),
        onDismissRequest = null,
        title = {
            Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_TITLE))
        },
        actions = { component ->
            val uiState by component.uiState.subscribeAsState()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8),
            ) {
                QuickChatEditToolbar(
                    modifier = Modifier.weight(.3f),
                    canDelete = uiState.canDelete,
                    canMoveUp = uiState.canMoveUp,
                    canMoveDown = uiState.canMoveDown,
                    onAdd = component::addItem,
                    onDelete = component::deleteSelectedItem,
                    onMoveUp = component::moveSelectedUp,
                    onMoveDown = component::moveSelectedDown,
                )

                Row(
                    modifier = Modifier.weight(.7f),
                    horizontalArrangement = Arrangement.spacedBy(8, Alignment.Right),
                ) {
                    Button(onClick = onClose) {
                        Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_CANCEL))
                    }
                    GuideButton(
                        onClick = {
                            component.save()
                            onClose()
                        },
                    ) {
                        Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_OK))
                    }
                }
            }
        },
    ) { component ->
        val uiState by component.uiState.subscribeAsState()

        if (uiState.items.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(.6f),
                horizontalArrangement = Arrangement.spacedBy(8),
            ) {
                QuickChatEditList(
                    modifier = Modifier
                        .weight(.3f)
                        .fillMaxWidth(),
                    items = uiState.items,
                    selectedIndex = uiState.selectedIndex,
                    onItemSelected = component::selectItem,
                )

                QuickChatItemDetail(
                    modifier = Modifier
                        .weight(.7f)
                        .fillMaxHeight(),
                    item = uiState.selectedItem,
                    onTextChanged = component::updateSelectedText,
                    onMethodChanged = component::updateSelectedMethod,
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(.6f),
                alignment = Alignment.Center,
            ) {
                Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EDIT_EMPTY))
            }
        }
    }
}
