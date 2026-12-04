/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.custom

import androidx.compose.runtime.Immutable
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.input.ConditionInput
import kotlin.uuid.Uuid

@Immutable
data class PresetCustomCondition(
    val uuid: Uuid,
) : Condition {
    override fun isFulfilled(input: ConditionInput) = uuid in input.customCondition
}
