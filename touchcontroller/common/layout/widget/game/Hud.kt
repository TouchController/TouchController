/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.layout.widget.game

import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer
import top.fifthlight.touchcontroller.common.layout.Context
import top.fifthlight.touchcontroller.common.layout.withAlign

fun Context.Hud(layers: Sequence<LayoutLayer>) {
    for ((_, widgets, condition) in layers) {
        if (!condition.isFulfilled(input)) {
            continue
        }
        for (widget in widgets) {
            withOpacity(widget.opacity) {
                withAlign(
                    align = widget.align,
                    offset = widget.offset,
                    size = widget.size()
                ) {
                    widget.layout(this)
                }
            }
        }
    }

    if (!input.inGui) {
        Inventory()
        View()
        Crosshair()
        if (config.showPointers) {
            Pointers()
        }
    }
}
