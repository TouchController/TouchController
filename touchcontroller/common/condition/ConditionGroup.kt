/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition

import androidx.compose.runtime.Immutable
import top.fifthlight.combine.core.data.Text

@Immutable
class ConditionGroup(val name: Text) {
    override fun toString() = "ConditionGroup(name=$name)"
}
