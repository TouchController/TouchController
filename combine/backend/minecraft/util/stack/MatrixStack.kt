package top.fifthlight.combine.backend.minecraft.util.stack

import org.joml.Matrix3x2f
import org.slf4j.LoggerFactory

class MatrixStack(initialCapacity: Int = 64) {
    init {
        require(initialCapacity > 0) { "initialCapacity must be positive" }
    }

    private var matrices: Array<Matrix3x2f> = Array(initialCapacity) { Matrix3x2f() }
    private var size = 0
    private val origin = Matrix3x2f()

    fun reset(base: Matrix3x2f) {
        origin.set(base)
        size = 0
    }

    fun push(current: Matrix3x2f) {
        if (size == matrices.size) {
            val old = matrices
            matrices = Array(old.size * 2) { index ->
                if (index < old.size) old[index] else Matrix3x2f()
            }
        }
        matrices[size++].set(current)
    }

    fun pop(current: Matrix3x2f) {
        check(size > 0) { "Matrix stack underflow" }
        current.set(matrices[--size])
    }

    fun finish(current: Matrix3x2f): Int {
        val remaining = size
        if (remaining != 0) {
            logger.warn("Unbalanced matrix stack: {} level(s) left; restoring the origin matrix", remaining)
            current.set(origin)
        }
        size = 0
        return remaining
    }

    inline fun <T> withFrame(pose: Matrix3x2f, block: () -> T): T {
        reset(pose)
        try {
            return block()
        } finally {
            finish(pose)
        }
    }

    companion object {
        private val logger = LoggerFactory.getLogger(MatrixStack::class.java)
    }
}
