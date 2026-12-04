/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.editor

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow
import top.fifthlight.combine.core.data.Text
import top.fifthlight.data.IntRect
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.config.preset.info.LayerCustomConditions
import kotlin.reflect.KClass
import kotlin.uuid.Uuid

interface ConditionEditor<C : Condition> {
    interface Context {
        val customConditions: StateFlow<LayerCustomConditions>

        fun getConditionName(condition: Condition): Text

        fun <C : Condition> getConditionEditor(clazz: KClass<out C>): ConditionEditor<C>?

        val conditionSelection: StateFlow<Long>

        fun selectCondition(): Long

        fun openCustomConditionEditor(uuid: Uuid)

        fun openItemListChooser(initialValue: ItemList, onItemListChanged: (ItemList) -> Unit)

        @Composable
        fun ConditionPicker(
            visible: Boolean,
            anchor: IntRect,
            onConditionPicked: (Condition) -> Unit,
            onDismissRequested: () -> Unit,
            onDeleted: (() -> Unit)? = null,
        )
    }

    @Composable
    fun Editor(
        context: Context,
        condition: C,
        onValueChanged: (C) -> Unit,
        onRemoved: (() -> Unit)? = null,
    )
}
