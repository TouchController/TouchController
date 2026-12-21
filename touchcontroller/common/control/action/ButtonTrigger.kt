/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.control.action

import top.fifthlight.touchcontroller.common.layout.Context
import top.fifthlight.touchcontroller.common.layout.widget.button.ButtonResult
import kotlin.uuid.Uuid

data class ButtonTrigger(
    val down: WidgetTriggerAction? = null,
    val press: String? = null,
    val release: WidgetTriggerAction? = null,
    val doubleClick: DoubleClickTrigger = DoubleClickTrigger(),
) {
    data class DoubleClickTrigger(
        val interval: Int = 7,
        val action: WidgetTriggerAction? = null,
    )

    fun refresh(context: Context, id: Uuid) {
        down?.refresh(id, context.timer.renderTick)
        release?.refresh(id, context.timer.renderTick)
        doubleClick.action?.refresh(id, context.timer.renderTick)
    }

    fun hasLock(id: Uuid) =
        down?.hasLock(id) == true || release?.hasLock(id) == true || doubleClick.action?.hasLock(id) == true

    fun trigger(context: Context, buttonResult: ButtonResult, id: Uuid) {
        val (newPointer, clicked, release, pressCount) = buttonResult
        if (newPointer || pressCount > 0) {
            val finalClickCount = (if (newPointer) 1 else 0) + pressCount
            if (down != null) {
                context.result.pendingAction.add { tick, player ->
                    repeat(finalClickCount) {
                        down.trigger(id, tick.renderTick, player)
                    }
                }
            }
            if (doubleClick.action != null) {
                repeat(finalClickCount) {
                    if (context.status.doubleClickCounter.click(context.timer.clientTick, id, doubleClick.interval)) {
                        context.result.pendingAction.add { tick, player ->
                            doubleClick.action.trigger(id, tick.renderTick, player)
                        }
                    }
                }
            }
        }
        if (press != null && (clicked || pressCount > 0)) {
            val state = context.keyBindingHandler.getState(press)
            if (state != null) {
                if (clicked) {
                    state.clicked = true
                }
                repeat(pressCount) {
                    state.click()
                }
            }
        }
        if ((release || pressCount > 0) && this.release != null) {
            val finalClickCount = (if (release) 1 else 0) + pressCount
            context.result.pendingAction.add { tick, player ->
                repeat(finalClickCount) {
                    this.release.trigger(id, tick.renderTick, player)
                }
            }
        }
    }
}
