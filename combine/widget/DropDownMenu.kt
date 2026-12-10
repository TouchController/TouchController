package top.fifthlight.combine.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import kotlinx.collections.immutable.PersistentList
import top.fifthlight.combine.core.animation.animateFloatAsState
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.input.interaction.MutableInteractionSource
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Axis
import top.fifthlight.combine.core.layout.Layout
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.drawing.border
import top.fifthlight.combine.core.modifier.drawing.clip
import top.fifthlight.combine.core.modifier.focus.focusable
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.modifier.pointer.clickable
import top.fifthlight.combine.core.modifier.pointer.consumePress
import top.fifthlight.combine.core.paint.Drawable
import top.fifthlight.combine.core.widget.Popup
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.theme.LocalTheme
import top.fifthlight.combine.ui.style.OnOffColorSet
import top.fifthlight.combine.ui.style.OnOffDrawableSet
import top.fifthlight.combine.ui.style.get
import top.fifthlight.data.IntOffset
import top.fifthlight.data.IntRect
import top.fifthlight.data.IntSize

@Composable
fun DropdownItem(
    modifier: Modifier = Modifier,
    text: Text,
    selected: Boolean = false,
    drawableSet: OnOffDrawableSet = LocalTheme.current.drawables.selectItem,
    colorThemeSet: OnOffColorSet = LocalTheme.current.colors.selectItem,
    onClicked: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val state by widgetState(interactionSource)
    val drawable = drawableSet[selected].getByState(state)
    val colorTheme = colorThemeSet[selected].getByState(state)
    Text(
        modifier = Modifier
            .border(drawable)
            .clickable(interactionSource, onClicked = onClicked)
            .focusable(interactionSource)
            .then(modifier),
        color = colorTheme.foreground,
        text = text,
    )
}

@JvmName("DropdownMenuListString")
@Composable
fun DropdownMenuScope.DropdownItemList(
    modifier: Modifier = Modifier,
    onItemSelected: (Int) -> Unit = {},
    items: PersistentList<Pair<Text, () -> Unit>>,
) {
    DropdownItemList(
        modifier = modifier,
        items = items,
        textProvider = { it.first },
        onItemSelected = { item, index ->
            onItemSelected(index)
            item.second()
        },
    )
}

@Composable
fun <T> DropdownMenuScope.DropdownItemList(
    modifier: Modifier = Modifier,
    drawableSet: OnOffDrawableSet = LocalTheme.current.drawables.selectItem,
    colorThemeSet: OnOffColorSet = LocalTheme.current.colors.selectItem,
    items: Collection<T>,
    textProvider: (T) -> Text,
    selectedIndex: Int = -1,
    onItemSelected: (T, Int) -> Unit = { _, _ ->},
) {
    Column(
        modifier = Modifier
            .width(IntrinsicSize.Min)
            .minWidth(contentWidth)
            .then(modifier)
    ) {
        for ((index, item) in items.withIndex()) {
            DropdownItem(
                modifier = Modifier.fillMaxWidth(),
                text = textProvider(item),
                selected = selectedIndex == index,
                drawableSet = drawableSet,
                colorThemeSet = colorThemeSet,
                onClicked = { onItemSelected(item, index) },
            )
        }
    }
}

interface DropdownMenuScope {
    val anchor: IntRect
    val panelBorder: Drawable
    val contentWidth: Int
}

private data class DropdownMenuScopeImpl(
    override val anchor: IntRect,
    override val panelBorder: Drawable,
) : DropdownMenuScope {
    override val contentWidth = anchor.size.width - panelBorder.padding.width
}

@Composable
fun DropdownMenu(
    anchor: IntRect,
    drawableSet: Drawable = LocalTheme.current.drawables.selectFloatPanel,
    expandProgress: Float = 1f,
    anchorAlignment: Alignment = Alignment.BottomLeft,
    menuAlignment: Alignment = Alignment.TopLeft,
    axis: Axis = Axis.VERTICAL,
    onDismissRequest: () -> Unit,
    content: @Composable DropdownMenuScope.() -> Unit,
) {
    Popup(onDismissRequest = onDismissRequest) {
        Layout(
            modifier = Modifier.fillMaxSize(),
            measurePolicy = { measurables, constraints ->
                val screenSize = IntSize(constraints.maxWidth, constraints.maxHeight)
                val childConstraints = constraints.copy(
                    minWidth = anchor.size.width,
                    minHeight = 0,
                    maxWidth = screenSize.width,
                    maxHeight = screenSize.height,
                )
                val placeables = measurables.map { it.measure(childConstraints) }

                val menuSize = IntSize(
                    width = placeables.maxOfOrNull { it.width } ?: 0,
                    height = (placeables.maxOfOrNull { it.height } ?: 0),
                )

                val displaySize = IntSize(
                    width = if (axis == Axis.HORIZONTAL) (menuSize.width * expandProgress).toInt() else menuSize.width,
                    height = if (axis == Axis.VERTICAL) (menuSize.height * expandProgress).toInt() else menuSize.height,
                )

                val anchorAlignmentOffset = anchorAlignment.align(anchor.size)
                val menuAlignmentOffset = menuAlignment.align(menuSize)
                val offset = anchor.offset + anchorAlignmentOffset - menuAlignmentOffset
                val flippedOffset = anchor.offset + (anchor.size - anchorAlignmentOffset) - (menuSize - menuAlignmentOffset)

                fun fits(offset: Int, size: Int, screenSize: Int) = offset >= 0 && offset + size <= screenSize
                fun fitToScreen(
                    offset: Int,
                    flippedOffset: Int,
                    displayOffset: Int,
                    flippedDisplayOffset: Int,
                    size: Int,
                    screenSize: Int,
                ) = when {
                    fits(offset, size, screenSize) -> displayOffset
                    fits(flippedOffset, size, screenSize) -> flippedDisplayOffset
                    else -> displayOffset.coerceIn(0, (screenSize - size).coerceAtLeast(0))
                }

                val displayAlignmentOffset = menuAlignment.align(displaySize)
                val displayOffset = anchor.offset + anchorAlignmentOffset - displayAlignmentOffset
                val flippedDisplayOffset = anchor.offset + (anchor.size - anchorAlignmentOffset) - (displaySize - displayAlignmentOffset)

                val fittedOffset = IntOffset(
                    x = fitToScreen(
                        offset = offset.x,
                        flippedOffset = flippedOffset.x,
                        displayOffset = displayOffset.x,
                        flippedDisplayOffset = flippedDisplayOffset.x,
                        size = menuSize.width,
                        screenSize = screenSize.width
                    ),
                    y = fitToScreen(
                        offset = offset.y,
                        flippedOffset = flippedOffset.y,
                        displayOffset = displayOffset.y,
                        flippedDisplayOffset = flippedDisplayOffset.y,
                        size = menuSize.height,
                        screenSize = screenSize.height
                    ),
                )

                layout(displaySize) {
                    placeables.forEach { it.placeAt(fittedOffset) }
                }
            },
        ) {
            val scope = DropdownMenuScopeImpl(anchor, drawableSet)
            Box(
                modifier = Modifier
                    .border(drawableSet)
                    .consumePress()
                    .clip(
                        width = if (axis == Axis.HORIZONTAL) expandProgress else 1f,
                        height = if (axis == Axis.VERTICAL) expandProgress else 1f,
                        anchorOffset = anchor.offset
                    )
            ) {
                content(scope)
            }
        }
    }
}

@Composable
fun DropdownMenu(
    anchor: IntRect,
    drawableSet: Drawable = LocalTheme.current.drawables.selectFloatPanel,
    expanded: Boolean,
    anchorAlignment: Alignment = Alignment.BottomLeft,
    menuAlignment: Alignment = Alignment.TopLeft,
    axis: Axis = Axis.VERTICAL,
    onDismissRequest: () -> Unit,
    content: @Composable DropdownMenuScope.() -> Unit,
) {
    val expandProgress by animateFloatAsState(if (expanded) 1f else 0f)
    if (expandProgress != 0f) {
        DropdownMenu(
            anchor = anchor,
            drawableSet = drawableSet,
            expandProgress = expandProgress,
            anchorAlignment = anchorAlignment,
            menuAlignment = menuAlignment,
            axis = axis,
            onDismissRequest = onDismissRequest,
            content = content,
        )
    }
}
