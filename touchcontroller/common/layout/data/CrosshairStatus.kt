/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.layout.data

import top.fifthlight.data.Offset

data class CrosshairStatus(
    val position: Offset,
    val breakPercent: Float,
)
