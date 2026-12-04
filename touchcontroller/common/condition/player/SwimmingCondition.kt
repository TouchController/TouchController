/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.player

import top.fifthlight.touchcontroller.common.condition.input.ConditionInput

data object SwimmingCondition : PlayerCondition {
    override fun isFulfilled(input: ConditionInput) = input.playerHandle?.isTouchingWater ?: false
}
