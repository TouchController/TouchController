package top.fifthlight.combine.backend.minecraft.util.stack.test

import org.joml.Matrix3x2f
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import top.fifthlight.combine.backend.minecraft.util.stack.MatrixStack

class MatrixStackTest {
    @Test
    fun testPushPopRestoresMatrix() {
        val stack = MatrixStack()
        val current = Matrix3x2f().translate(1f, 2f)
        stack.reset(current)
        val snapshot = Matrix3x2f(current)

        stack.push(current)
        current.translate(3f, 4f)
        stack.pop(current)

        assertEquals(snapshot, current)
    }

    @Test
    fun testPopEmptyThrows() {
        val stack = MatrixStack()
        assertThrows(IllegalStateException::class.java) {
            stack.pop(Matrix3x2f())
        }
    }

    @Test
    fun testGrowsBeyondInitialCapacity() {
        val stack = MatrixStack(2)
        val current = Matrix3x2f()
        stack.reset(current)

        val snapshots = (0 until 100).map {
            val snapshot = Matrix3x2f(current)
            stack.push(current)
            current.translate(1f, 1f)
            snapshot
        }

        for (index in snapshots.indices.reversed()) {
            stack.pop(current)
            assertEquals(snapshots[index], current)
        }
        assertEquals(0, stack.finish(current))
    }

    @Test
    fun testFinishDetectsImbalance() {
        val stack = MatrixStack()
        val current = Matrix3x2f().translate(5f, 6f)
        stack.reset(current)
        val origin = Matrix3x2f(current)

        stack.push(current)
        current.translate(1f, 1f)
        stack.push(current)
        current.translate(2f, 2f)

        assertEquals(2, stack.finish(current))
        assertEquals(origin, current)

        stack.push(current)
        current.translate(3f, 3f)
        stack.pop(current)
        assertEquals(origin, current)
        assertEquals(0, stack.finish(current))
    }
}
