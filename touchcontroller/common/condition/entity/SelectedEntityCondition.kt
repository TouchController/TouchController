/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.entity

import androidx.compose.runtime.Immutable
import top.fifthlight.touchcontroller.common.condition.input.ConditionInput
import top.fifthlight.touchcontroller.common.gal.view.CrosshairTarget

@Immutable
data class SelectedEntityCondition(
    override val selector: EntityCondition.Selector,
) : EntityCondition {
    constructor() : this(EntityCondition.Selector.Any)

    override fun isFulfilled(input: ConditionInput) =
        selector.matches((input.crosshairTarget as? CrosshairTarget.Entity)?.entityType)
}
