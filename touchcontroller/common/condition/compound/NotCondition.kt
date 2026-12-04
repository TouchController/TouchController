/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.compound

import androidx.compose.runtime.Immutable
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.input.ConditionInput

@Immutable
data class NotCondition(
    val condition: Condition?,
) : CompoundCondition {
    constructor() : this(null)

    override fun isFulfilled(input: ConditionInput) = condition?.isFulfilled(input)?.not() ?: true
}

operator fun Condition.not(): NotCondition = NotCondition(this)
