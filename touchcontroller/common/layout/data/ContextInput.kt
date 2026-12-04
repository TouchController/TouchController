/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.layout.data

import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentSetOf
import top.fifthlight.touchcontroller.common.condition.input.ConditionInput
import top.fifthlight.touchcontroller.common.gal.gamestate.CameraPerspective
import top.fifthlight.touchcontroller.common.gal.gamestate.CameraPerspectiveFactory
import top.fifthlight.touchcontroller.common.gal.player.PlayerHandle
import top.fifthlight.touchcontroller.common.gal.view.CrosshairTarget
import kotlin.uuid.Uuid

data class ContextInput(
    val inGui: Boolean = false,
    override val customCondition: PersistentSet<Uuid> = persistentSetOf(),
    override val crosshairTarget: CrosshairTarget? = null,
    override val playerHandle: PlayerHandle? = null,
    val perspective: CameraPerspective = CameraPerspectiveFactory.firstPerson(),
) : ConditionInput {
    companion object {
        val EMPTY = ContextInput()
    }
}
