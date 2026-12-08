/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.layout.serialization

import top.fifthlight.touchcontroller.common.config.layout.ControllerLayout
import top.fifthlight.touchcontroller.common.serialization.JPersistentList
import top.fifthlight.touchcontroller.common.serialization.JValueClass

val JControllerLayout = JValueClass(
    getter = ControllerLayout::layers,
    factory = ::ControllerLayout,
    converter = JPersistentList(JLayoutLayer),
)
