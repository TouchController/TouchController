package top.fifthlight.combine.core.layout

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import top.fifthlight.data.IntOffset
import top.fifthlight.data.IntSize

fun Alignment(
    horizontalBias: Float,
    verticalBias: Float,
) = object : Alignment {
    override val horizontalBias get() = horizontalBias
    override val verticalBias get() = verticalBias
}

@Immutable
interface AxisAlignment {
    val bias: Float

    fun align(size: Int) = ((bias + 1f) / 2f * size).toInt()

    fun align(size: Int, space: Int): Int {
        val center = (space - size).toFloat() / 2f
        val offset = center * (1 + bias)
        return offset.toInt()
    }
}

@Immutable
interface Alignment {
    val horizontalBias: Float
    val verticalBias: Float

    fun align(size: IntSize) = IntOffset(
        x = ((horizontalBias + 1f) / 2f * size.width).toInt(),
        y = ((verticalBias + 1f) / 2f * size.height).toInt(),
    )

    fun align(size: IntSize, space: IntSize): IntOffset {
        val centerX = (space.width - size.width).toFloat() / 2f
        val centerY = (space.height - size.height).toFloat() / 2f

        val x = centerX * (1 + horizontalBias)
        val y = centerY * (1 + verticalBias)
        return IntOffset(x.toInt(), y.toInt())
    }

    interface Vertical: AxisAlignment
    interface Horizontal: AxisAlignment

    companion object {
        fun Vertical(bias: Float) = object : Vertical {
            override val bias get() = bias
        }

        fun Horizontal(bias: Float) = object : Horizontal {
            override val bias get() = bias
        }

        @Stable
        val TopLeft: Alignment = Alignment(-1f, -1f)
        @Stable
        val TopCenter: Alignment = Alignment(0f, -1f)
        @Stable
        val TopRight: Alignment = Alignment(1f, -1f)
        @Stable
        val CenterLeft: Alignment = Alignment(-1f, 0f)
        @Stable
        val Center: Alignment = Alignment(0f, 0f)
        @Stable
        val CenterRight: Alignment = Alignment(1f, 0f)
        @Stable
        val BottomLeft: Alignment = Alignment(-1f, 1f)
        @Stable
        val BottomCenter: Alignment = Alignment(0f, 1f)
        @Stable
        val BottomRight: Alignment = Alignment(1f, 1f)

        @Stable
        val Top = Vertical(-1f)
        @Stable
        val CenterVertically = Vertical(0f)
        @Stable
        val Bottom = Vertical(1f)

        @Stable
        val Left = Horizontal(-1f)
        @Stable
        val CenterHorizontally = Horizontal(0f)
        @Stable
        val Right = Horizontal(1f)
    }
}
