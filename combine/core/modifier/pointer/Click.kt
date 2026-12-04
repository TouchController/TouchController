package top.fifthlight.combine.core.modifier.pointer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import top.fifthlight.combine.core.input.interaction.Interaction
import top.fifthlight.combine.core.input.interaction.MutableInteractionSource
import top.fifthlight.combine.core.input.pointer.PointerEvent
import top.fifthlight.combine.core.input.pointer.PointerEventType
import top.fifthlight.combine.core.input.pointer.PointerIcon
import top.fifthlight.combine.core.layout.measure.Placeable
import top.fifthlight.combine.core.layout.measure.contains
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.drawing.DrawModifierNode
import top.fifthlight.combine.core.node.LayoutNode
import top.fifthlight.combine.core.node.WrapperFactory
import top.fifthlight.combine.core.node.plus
import top.fifthlight.combine.core.paint.Canvas
import top.fifthlight.data.Offset

sealed class ClickInteraction : Interaction {
    data object Empty : ClickInteraction()
    data object Hover : ClickInteraction()
    data object Active : ClickInteraction()
}

class ClickState(
    var pressed: Boolean = false,
    var entered: Boolean = false,
)

@Composable
fun Modifier.clickable(
    interactionSource: MutableInteractionSource? = null,
    clickState: ClickState = remember { ClickState() },
    pointerIcon: PointerIcon = PointerIcon.PointingHand,
    onClicked: () -> Unit,
) = then(ClickableModifierNode(interactionSource, clickState, pointerIcon, onClicked = { onClicked() }))

@Composable
fun Modifier.clickableWithOffset(
    interactionSource: MutableInteractionSource? = null,
    clickState: ClickState = remember { ClickState() },
    pointerIcon: PointerIcon = PointerIcon.PointingHand,
    onClicked: (Offset) -> Unit
) = then(ClickableModifierNode(interactionSource, clickState, pointerIcon, onClicked))

private data class ClickableModifierNode(
    val interactionSource: MutableInteractionSource?,
    val clickState: ClickState,
    val pointerIcon: PointerIcon,
    val onClicked: (Offset) -> Unit,
) : Modifier.Node<ClickableModifierNode>, PointerInputModifierNode, DrawModifierNode {
    override fun onPointerEvent(
        event: PointerEvent,
        node: Placeable,
        layoutNode: LayoutNode,
        children: (PointerEvent) -> Boolean
    ): Boolean {
        when (event.type) {
            PointerEventType.Move -> {}
            PointerEventType.Enter -> clickState.entered = true
            PointerEventType.Leave -> clickState.entered = false
            PointerEventType.Cancel -> clickState.pressed = false

            PointerEventType.Press -> if (event.position in node) {
                clickState.entered = true
                clickState.pressed = true
            }
            PointerEventType.Release -> {
                if (clickState.pressed && clickState.entered) {
                    onClicked(event.position - node.absolutePosition)
                }
                clickState.pressed = false
            }

            else -> return false
        }
        if (interactionSource != null) {
            if (clickState.pressed) {
                if (clickState.entered) {
                    interactionSource.tryEmit(ClickInteraction.Active)
                } else {
                    interactionSource.tryEmit(ClickInteraction.Empty)
                }
            } else {
                if (clickState.entered) {
                    interactionSource.tryEmit(ClickInteraction.Hover)
                } else {
                    interactionSource.tryEmit(ClickInteraction.Empty)
                }
            }
        }
        return true
    }

    override fun renderAfter(canvas: Canvas, wrapperNode: Placeable, node: LayoutNode, cursorPos: Offset) {
        if (clickState.entered && cursorPos in node) {
            canvas.requestPointerIcon(pointerIcon)
        }
    }

    override val wrapperFactory: WrapperFactory<*>
        get() = DrawModifierNode.wrapperFactory + PointerInputModifierNode.wrapperFactory
}
