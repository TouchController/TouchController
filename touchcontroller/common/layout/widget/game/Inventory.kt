/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.layout.widget.game

import top.fifthlight.data.IntSize
import top.fifthlight.touchcontroller.common.gal.feature.GameFeatures
import top.fifthlight.touchcontroller.common.gal.feature.GameFeaturesProviderFactory
import top.fifthlight.touchcontroller.common.gal.key.DefaultKeyBindingType
import top.fifthlight.touchcontroller.common.gal.player.PlayerHandleFactory
import top.fifthlight.touchcontroller.common.layout.Context
import top.fifthlight.touchcontroller.common.layout.align.Align
import top.fifthlight.touchcontroller.common.layout.withAlign
import top.fifthlight.touchcontroller.common.state.PointerState

private const val INVENTORY_SLOT_HOLD_DROP_TIME = 40

private fun Context.InventorySlot(index: Int) {
    val gameFeatures: GameFeatures = GameFeaturesProviderFactory.of().gameFeatures
    val player = PlayerHandleFactory.current() ?: return

    val slot = result.inventory.slots[index]

    fun click() {
        slot.select = true
        if (gameFeatures.dualWield || config.quickHandSwap) {
            if (player.currentSelectedSlot == index) {
                if (status.quickHandSwap.click(timer.clientTick)) {
                    keyBindingHandler.getState(DefaultKeyBindingType.SWAP_HANDS).clicked = true
                }
            }
        } else {
            status.quickHandSwap.clear()
        }
    }

    pointers.values.removeIf { pointer ->
        when (val state = pointer.state) {
            is PointerState.New -> {
                if (!pointer.inRect(size)) return@removeIf false
                pointer.state = PointerState.InventorySlot(index, timer.clientTick)
                false
            }

            is PointerState.Once -> {
                if (!state.inRect(size)) return@removeIf false
                click()
                true
            }

            is PointerState.InventorySlot -> {
                if (!pointer.inRect(size)) return@removeIf false
                if (state.index == index) {
                    val time = timer.clientTick - state.startTick
                    slot.progress = time.toFloat() / INVENTORY_SLOT_HOLD_DROP_TIME
                    if (time == INVENTORY_SLOT_HOLD_DROP_TIME) {
                        slot.drop = true
                        pointer.state = PointerState.Invalid
                    }
                }
                false
            }

            is PointerState.Released -> {
                if (!pointer.inRect(size)) return@removeIf false
                val previousState = state.previousState
                if (previousState is PointerState.InventorySlot && previousState.index == index) {
                    click()
                }
                false
            }

            else -> false
        }
    }
}

fun Context.Inventory() {
    withAlign(align = Align.CENTER_BOTTOM, size = IntSize(182, 22)) {
        withRect(x = 1, y = 1, width = 180, height = 20) {
            for (i in 0 until 9) {
                withRect(x = 20 * i, y = 0, width = 20, height = 20) {
                    InventorySlot(i)
                }
            }
        }
    }
}
