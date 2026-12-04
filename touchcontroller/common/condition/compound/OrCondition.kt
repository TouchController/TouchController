/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.compound

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.plus
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.input.ConditionInput

@Immutable
data class OrCondition(
    val conditions: PersistentList<Condition>,
) : CompoundCondition {
    constructor() : this(persistentListOf())
    constructor(vararg conditions: Condition) : this(conditions.toPersistentList())

    override fun isFulfilled(input: ConditionInput) = conditions.isEmpty() || conditions.any { it.isFulfilled(input) }
}

infix fun Condition.or(other: Condition) = OrCondition(this, other)
infix fun OrCondition.or(other: Condition) = OrCondition(this.conditions + other)
