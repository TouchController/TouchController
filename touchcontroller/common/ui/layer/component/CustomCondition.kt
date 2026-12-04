/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.layer.component

import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlin.uuid.Uuid

data class CustomConditionDialogConfig(
    val uuid: Uuid,
    val initialName: String?,
) : LayerEditorComponent.DialogConfig

class CustomConditionDialogComponent(
    initialName: String?,
    private val onDeleted: () -> Unit,
    private val onSaved: (String) -> Unit,
) : LayerEditorComponent.DialogComponent {
    private val _name = MutableValue(initialName ?: "")
    val name: Value<String> = _name

    fun setName(newName: String) {
        _name.value = newName
    }

    fun deleteCondition() {
        onDeleted()
    }

    fun save() {
        onSaved(name.value)
    }
}
