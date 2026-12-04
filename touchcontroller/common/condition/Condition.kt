/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition

import androidx.compose.runtime.Immutable
import top.fifthlight.touchcontroller.common.condition.input.ConditionInput

@Immutable
interface Condition {
    fun isFulfilled(input: ConditionInput): Boolean
}
