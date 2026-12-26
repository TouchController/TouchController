/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.util.uuid

import kotlin.random.Random
import kotlin.uuid.Uuid

// @formatter:off
//                             0                16               32               48
private const val verMask  = 0b1111111111111111_1111111111111111_1111111111111111_0000111111111111uL
private const val verValue = 0b0000000000000000_0000000000000000_0000000000000000_0100000000000000uL
private const val varMask  = 0b0011111111111111_1111111111111111_1111111111111111_1111111111111111uL
private const val varValue = 0b1000000000000000_0000000000000000_0000000000000000_0000000000000000uL
// @formatter:on

/**
 * Generate an uuid using default random generator.
 *
 * Uuid.random() uses secure random number generator, and can block the program.
 * Most cases in Minecraft don't need such a secure uuid generator.
 */
fun fastRandomUuid(): Uuid = Uuid.fromLongs(
    mostSignificantBits = (Random.nextLong() and verMask.toLong()) or verValue.toLong(),
    leastSignificantBits = (Random.nextLong() and varMask.toLong()) or varValue.toLong(),
)
