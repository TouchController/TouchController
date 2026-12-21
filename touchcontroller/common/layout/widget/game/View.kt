/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.layout.widget.game

import top.fifthlight.data.Offset
import top.fifthlight.touchcontroller.common.gal.key.DefaultKeyBindingType
import top.fifthlight.touchcontroller.common.gal.player.PlayerHandleFactory
import top.fifthlight.touchcontroller.common.gal.view.CrosshairTarget
import top.fifthlight.touchcontroller.common.gal.view.ViewActionProvider
import top.fifthlight.touchcontroller.common.gal.view.ViewActionProviderFactory
import top.fifthlight.touchcontroller.common.layout.Context
import top.fifthlight.touchcontroller.common.layout.data.CrosshairStatus
import top.fifthlight.touchcontroller.common.state.PointerState
import top.fifthlight.touchcontroller.common.util.crosshair.CrosshairTargetHelper
import top.fifthlight.touchcontroller.common.util.offset.fixAspectRadio
import top.fifthlight.touchcontroller.common.util.uuid.fastRandomUuid

private val viewUuid = fastRandomUuid()

fun Context.View() {
    val viewActionProvider: ViewActionProvider = ViewActionProviderFactory.of()

    val attackKeyState = keyBindingHandler.getState(DefaultKeyBindingType.ATTACK)
    val useKeyState = keyBindingHandler.getState(DefaultKeyBindingType.USE)

    attackKeyState.refreshLock(viewUuid, timer.renderTick)
    useKeyState.refreshLock(viewUuid, timer.renderTick)

    var crosshairTarget: CrosshairTarget? = null
    var fetchedCrosshairTarget = false

    fun fetchCrosshairTarget(recalculateOffset: Offset? = null): CrosshairTarget? {
        if (fetchedCrosshairTarget) {
            return crosshairTarget
        }
        if (recalculateOffset != null && !presetControlInfo.splitControls) {
            try {
                CrosshairTargetHelper.crosshairPositionOverride = recalculateOffset
                crosshairTarget = viewActionProvider.recalculateCrosshairTarget()
                fetchedCrosshairTarget = true
            } finally {
                // Finally? If pick() failed, Minecraft will probably crash
                CrosshairTargetHelper.crosshairPositionOverride = null
            }
            /** Persist the offset to next client tick, so [PointerState.Once] position can be passed to next client tick */
            status.lastCrosshairStatus = CrosshairStatus(
                position = recalculateOffset,
                breakPercent = viewActionProvider.getCurrentBreakingProgress(),
            )
            return crosshairTarget
        }
        crosshairTarget = viewActionProvider.getCrosshairTarget()
        fetchedCrosshairTarget = true
        return crosshairTarget
    }

    fun shortClick(recalculateOffset: Offset? = null) {
        when (fetchCrosshairTarget(recalculateOffset)) {
            CrosshairTarget.Block, CrosshairTarget.Miss, null -> {
                // Short click on block or air: use item
                useKeyState.click()
            }

            is CrosshairTarget.Entity -> {
                // Short click on entity: attack the entity
                attackKeyState.click()
            }
        }
    }

    fun Offset.normalizeRatio() = fixAspectRadio(windowSize)

    fun moveDetect(normalizedDelta: Offset): Boolean {
        val length = normalizedDelta.squaredLength
        val threshold = config.controlConfig.viewHoldDetectThreshold * 0.01f
        return length > threshold * threshold
    }

    fun turnView(normalizedMovement: Offset) {
        result.lookDirection = (result.lookDirection ?: Offset.ZERO) +
                normalizedMovement * config.controlConfig.viewMovementSensitivity
    }

    var currentViewPointer = pointers.values.firstOrNull {
        it.state is PointerState.View
    }

    var releasedView = false
    var recalculatedOffset = false
    pointers.values.removeIf { pointer ->
        when (val state = pointer.state) {
            is PointerState.Released -> {
                val previousState = state.previousState
                if (previousState is PointerState.View) {
                    when (previousState.viewState) {
                        PointerState.View.ViewPointerState.CONSUMED -> {}
                        PointerState.View.ViewPointerState.BREAKING -> {
                            attackKeyState.clearLock(viewUuid)
                        }

                        PointerState.View.ViewPointerState.USING -> {
                            useKeyState.clearLock(viewUuid)
                        }

                        PointerState.View.ViewPointerState.INITIAL -> {
                            if (!releasedView) {
                                val pressTime = timer.clientTick - previousState.pressTime
                                var moving = previousState.moving
                                if (!moving) {
                                    // Move detect
                                    moving = moveDetect((pointer.position - previousState.initialPosition).normalizeRatio())
                                }
                                if (!moving) {
                                    // Pressed less than time threshold
                                    if (pressTime < config.controlConfig.viewHoldDetectTicks) {
                                        // Not moving, recognized as short click
                                        shortClick()
                                    }
                                } else {
                                    // Moving, move view
                                    turnView((pointer.position - previousState.lastPosition).normalizeRatio())
                                }
                            }
                        }
                    }
                    releasedView = true
                }
                // Remove all released pointers, because View is the last layout
                true
            }

            is PointerState.Once -> {
                if (currentViewPointer == null) {
                    val normalizedDelta = (pointer.position - state.initialPosition).normalizeRatio()
                    if (!moveDetect(normalizedDelta)) {
                        if (!presetControlInfo.disableTouchGesture) {
                            /** Recalculate the target, rather than using last frame's view target, as
                             * [PointerState.Once] could be emitted when frame rate is very low. */
                            shortClick(recalculateOffset = pointer.position.takeIf { !recalculatedOffset })
                            recalculatedOffset = true
                        }
                    } else {
                        turnView(normalizedDelta)
                    }
                }
                true
            }

            else -> false
        }
    }

    currentViewPointer?.let { pointer ->
        val state = pointer.state as PointerState.View

        // Drop all unhandled pointers
        pointers.values.forEach {
            when (it.state) {
                is PointerState.New -> it.state = PointerState.Invalid
                else -> {}
            }
        }

        var moving = state.moving
        if (!state.moving) {
            // Move detect
            val normalizedDelta = (pointer.position - state.initialPosition).normalizeRatio()
            moving = moveDetect(normalizedDelta)
        }

        val movement = (pointer.position - state.lastPosition).normalizeRatio()
        turnView(movement)

        val player = PlayerHandleFactory.current()
        // Consume the pointer if player is null or touch gesture is disabled
        if (player == null || presetControlInfo.disableTouchGesture) {
            pointer.state = state.copy(
                lastPosition = pointer.position,
                moving = moving,
                viewState = PointerState.View.ViewPointerState.CONSUMED
            )
            return@let
        }

        // Early exit for consumed pointer
        if (state.viewState == PointerState.View.ViewPointerState.CONSUMED) {
            pointer.state = state.copy(lastPosition = pointer.position, moving = moving)
            return@let
        }

        val pressTime = timer.clientTick - state.pressTime
        var viewState = state.viewState
        val crosshairTarget = viewActionProvider.getCrosshairTarget()
        val itemUsable = config.isHandItemUsable(player)

        val holdDetectTicks = if (player.instantBuild && crosshairTarget == CrosshairTarget.Block) {
            config.controlConfig.creativeBreakDetectTicks
        } else {
            config.controlConfig.viewHoldDetectTicks
        }

        // If pointer kept still and held for hold-detecting ticks in config
        if (viewState == PointerState.View.ViewPointerState.INITIAL && pressTime >= holdDetectTicks && !moving) {
            viewState = if (itemUsable) {
                // Trigger item long click
                useKeyState.addLock(viewUuid, timer.renderTick)
                PointerState.View.ViewPointerState.USING
            } else {
                when (crosshairTarget) {
                    CrosshairTarget.Block -> {
                        // Trigger block breaking
                        attackKeyState.addLock(viewUuid, timer.renderTick)
                        PointerState.View.ViewPointerState.BREAKING
                    }

                    is CrosshairTarget.Entity -> {
                        // Trigger item use once and consume
                        useKeyState.click()
                        PointerState.View.ViewPointerState.CONSUMED
                    }

                    CrosshairTarget.Miss, null -> PointerState.View.ViewPointerState.CONSUMED
                }
            }
        }

        pointer.state = state.copy(
            lastPosition = pointer.position,
            moving = moving,
            viewState = viewState
        )
    } ?: run {
        pointers.values.forEach {
            when (it.state) {
                is PointerState.New -> {
                    if (currentViewPointer != null) {
                        it.state = PointerState.Invalid
                    } else {
                        it.state = PointerState.View(
                            initialPosition = it.position,
                            lastPosition = it.position,
                            pressTime = timer.clientTick,
                            viewState = PointerState.View.ViewPointerState.INITIAL
                        )
                        currentViewPointer = it
                    }
                }

                else -> {}
            }
        }
    }

    currentViewPointer?.let { pointer ->
        result.showBlockOutline = true
        // Update current view pointer
        if (!presetControlInfo.splitControls) {
            result.crosshairStatus = CrosshairStatus(
                position = pointer.position,
                breakPercent = viewActionProvider.getCurrentBreakingProgress(),
            )
        }
    } ?: run {
        if (attackKeyState.haveClickCount() || useKeyState.haveClickCount()) {
            // Keep last crosshair status for key handling
            result.crosshairStatus = status.lastCrosshairStatus
        }
    }

    if (presetControlInfo.splitControls) {
        result.showBlockOutline = true
    }

    status.lastCrosshairStatus = result.crosshairStatus
}
