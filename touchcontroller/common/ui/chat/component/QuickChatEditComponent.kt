/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.chat.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.update
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem
import top.fifthlight.touchcontroller.common.quickchat.holder.QuickChatHolder
import top.fifthlight.touchcontroller.common.ui.chat.state.QuickChatEditDialogState

class QuickChatEditComponent(
    componentContext: ComponentContext,
) : ComponentContext by componentContext {
    private val _uiState = MutableValue(
        QuickChatHolder.items.value.let { items ->
            QuickChatEditDialogState(
                items = items,
                selectedIndex = if (items.isNotEmpty()) 0 else null,
            )
        }
    )
    val uiState: Value<QuickChatEditDialogState> = _uiState

    fun selectItem(index: Int) {
        _uiState.update { state ->
            if (index in state.items.indices) {
                state.copy(selectedIndex = index)
            } else {
                state
            }
        }
    }

    fun addItem() {
        _uiState.update { state ->
            val newItems = state.items.add(QuickChatItem(text = ""))
            state.copy(
                items = newItems,
                selectedIndex = newItems.lastIndex,
            )
        }
    }

    fun deleteSelectedItem() {
        _uiState.update { state ->
            val index = state.selectedIndex ?: return@update state
            if (index !in state.items.indices) return@update state
            val newItems = state.items.removeAt(index)
            val newSelectedIndex = when {
                newItems.isEmpty() -> null
                index > newItems.lastIndex -> newItems.lastIndex
                else -> index
            }
            state.copy(
                items = newItems,
                selectedIndex = newSelectedIndex,
            )
        }
    }

    fun moveSelectedUp() {
        _uiState.update { state ->
            val index = state.selectedIndex ?: return@update state
            if (index <= 0 || index !in state.items.indices) return@update state
            val current = state.items[index]
            val previous = state.items[index - 1]
            val newItems = state.items.set(index - 1, current).set(index, previous)
            state.copy(
                items = newItems,
                selectedIndex = index - 1,
            )
        }
    }

    fun moveSelectedDown() {
        _uiState.update { state ->
            val index = state.selectedIndex ?: return@update state
            if (index < 0 || index >= state.items.lastIndex) return@update state
            val current = state.items[index]
            val next = state.items[index + 1]
            val newItems = state.items.set(index + 1, current).set(index, next)
            state.copy(
                items = newItems,
                selectedIndex = index + 1,
            )
        }
    }

    private fun updateSelectedItem(updater: QuickChatItem.() -> QuickChatItem) {
        _uiState.update { state ->
            val index = state.selectedIndex ?: return@update state
            val item = state.items.getOrNull(index) ?: return@update state
            state.copy(items = state.items.set(index, item.updater()))
        }
    }

    fun updateSelectedText(text: String) {
        updateSelectedItem { copy(text = text) }
    }

    fun updateSelectedMethod(method: QuickChatItem.SendMethod) {
        updateSelectedItem { copy(method = method) }
    }

    fun save() {
        val items = _uiState.value.items
        QuickChatHolder.update { items }
    }
}
