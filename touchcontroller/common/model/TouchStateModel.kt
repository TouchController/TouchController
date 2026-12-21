/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.model

import top.fifthlight.data.Offset
import top.fifthlight.touchcontroller.common.state.Pointer
import top.fifthlight.touchcontroller.common.state.PointerState

class TouchStateModel {
    val pointers = linkedMapOf<Int, Pointer>()

    fun addPointer(index: Int, position: Offset) {
        pointers[index]?.let { pointer ->
            pointer.position = position
        } ?: run {
            pointers[index] = Pointer(position = position)
        }
    }

    private fun removePointer(pointer: Pointer) {
        when (val state = pointer.state) {
            is PointerState.New -> {
                pointer.state = PointerState.Once(initialPosition = state.initialPosition)
            }
            is PointerState.Once, is PointerState.Released -> {}
            else -> {
                pointer.state = PointerState.Released(previousPosition = pointer.position, previousState = pointer.state)
            }
        }
    }

    fun removePointer(index: Int) {
        val pointer = pointers[index] ?: return
        removePointer(pointer)
    }

    fun clearPointer(setOnce: Boolean = false) {
        if (setOnce) {
            pointers.forEach { (_, pointer) ->
                removePointer(pointer)
            }
        } else {
            pointers.forEach { (_, pointer) ->
                if (pointer.state !is PointerState.Released) {
                    pointer.state =
                        PointerState.Released(previousPosition = pointer.position, previousState = pointer.state)
                }
            }
        }
    }
}
