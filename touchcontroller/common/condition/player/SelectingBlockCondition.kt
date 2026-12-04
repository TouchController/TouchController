/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.player

import top.fifthlight.touchcontroller.common.condition.input.ConditionInput
import top.fifthlight.touchcontroller.common.gal.view.CrosshairTarget

data object SelectingBlockCondition : PlayerCondition {
    override fun isFulfilled(input: ConditionInput) = input.crosshairTarget
        ?.let { it is CrosshairTarget.Block } ?: false
}
