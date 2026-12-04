/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.input

import top.fifthlight.touchcontroller.common.gal.player.PlayerHandle
import top.fifthlight.touchcontroller.common.gal.view.CrosshairTarget
import kotlin.uuid.Uuid

interface ConditionInput {
    val playerHandle: PlayerHandle?
    val customCondition: Set<Uuid>
    val crosshairTarget: CrosshairTarget?
}
