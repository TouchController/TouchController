package top.fifthlight.combine.widget

import androidx.compose.runtime.Composable
import top.fifthlight.combine.core.layout.measure.MeasurePolicy
import top.fifthlight.combine.core.layout.measure.fixed
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.paint.Color
import top.fifthlight.combine.core.paint.Drawable
import top.fifthlight.combine.core.paint.withTint
import top.fifthlight.combine.core.widget.Canvas
import top.fifthlight.combine.ui.style.LocalColorTheme
import top.fifthlight.data.IntOffset
import top.fifthlight.data.IntRect
import top.fifthlight.data.IntSize

sealed class ContentScale {
    data object Fit : ContentScale()
    data object Fill : ContentScale()
    data object Center : ContentScale()
}

@Composable
fun Icon(
    drawable: Drawable,
    modifier: Modifier = Modifier,
    size: IntSize = drawable.size,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val contentAspect = size.width.toFloat() / size.height.toFloat()
    Canvas(
        modifier = modifier,
        measurePolicy = MeasurePolicy.fixed(size),
    ) { canvas, node ->
        val nodeWidth = node.width
        val nodeHeight = node.height
        val nodeAspect = nodeWidth.toFloat() / nodeHeight.toFloat()

        val renderRect = when (contentScale) {
            ContentScale.Fit -> {
                val scaledWidth: Int
                val scaledHeight: Int

                if (contentAspect > nodeAspect) {
                    scaledWidth = nodeWidth
                    scaledHeight = (nodeWidth / contentAspect).toInt()
                } else {
                    scaledHeight = nodeHeight
                    scaledWidth = (nodeHeight * contentAspect).toInt()
                }

                IntRect(
                    offset = (node.size - IntSize(scaledWidth, scaledHeight)) / 2,
                    size = IntSize(scaledWidth, scaledHeight),
                )
            }

            ContentScale.Fill -> {
                IntRect(
                    offset = IntOffset.ZERO,
                    size = node.size,
                )
            }

            ContentScale.Center -> {
                val targetWidth: Int
                val targetHeight: Int

                if (size.width <= nodeWidth && size.height <= nodeHeight) {
                    targetWidth = size.width
                    targetHeight = size.height
                } else {
                    if (contentAspect > nodeAspect) {
                        targetWidth = nodeWidth
                        targetHeight = (nodeWidth / contentAspect).toInt()
                    } else {
                        targetHeight = nodeHeight
                        targetWidth = (nodeHeight * contentAspect).toInt()
                    }
                }

                IntRect(
                    offset = (node.size - IntSize(targetWidth, targetHeight)) / 2,
                    size = IntSize(targetWidth, targetHeight),
                )
            }
        }

        drawable.draw(canvas, renderRect)
    }
}


@Composable
fun TintedIcon(
    drawable: Drawable,
    modifier: Modifier = Modifier,
    size: IntSize = drawable.size,
    contentScale: ContentScale = ContentScale.Fit,
    tint: Color = LocalColorTheme.current.foreground,
) = Icon(
    drawable = drawable.withTint(tint),
    modifier = modifier,
    size = size,
    contentScale = contentScale,
)
