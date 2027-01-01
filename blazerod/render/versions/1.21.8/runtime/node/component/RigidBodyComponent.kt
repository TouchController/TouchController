package top.fifthlight.blazerod.render.version_1_21_8.runtime.node.component

import net.minecraft.util.CommonColors
import org.joml.Matrix4f
import org.joml.Quaternionf
import org.joml.Vector3f
import top.fifthlight.blazerod.model.RigidBody
import top.fifthlight.blazerod.model.TransformId
import top.fifthlight.blazerod.render.version_1_21_8.runtime.ModelInstanceImpl
import top.fifthlight.blazerod.render.version_1_21_8.runtime.node.RenderNodeImpl
import top.fifthlight.blazerod.render.version_1_21_8.runtime.node.UpdatePhase
import top.fifthlight.blazerod.render.version_1_21_8.runtime.node.getTransformMap
import top.fifthlight.blazerod.render.version_1_21_8.runtime.node.getWorldTransform
import top.fifthlight.blazerod.render.version_1_21_8.runtime.node.getWorldTransformNoPhysics

class RigidBodyComponent(
    val rigidBodyIndex: Int,
    val rigidBodyData: RigidBody,
) : RenderNodeComponent<RigidBodyComponent>() {
    override val type: Type<RigidBodyComponent>
        get() = Type.RigidBody

    companion object {
        private val updatePhase = listOf<UpdatePhase.Type>(
            UpdatePhase.Type.DEBUG_RENDER,
        )
    }

    override val updatePhases: List<UpdatePhase.Type>
        get() = updatePhase

    override fun update(
        phase: UpdatePhase,
        node: RenderNodeImpl,
        instance: ModelInstanceImpl,
    ) {
        // Now only show on debug... It will back someday
        when (phase) {
            is UpdatePhase.DebugRender -> {
                val consumers = phase.multiBufferSource
                val vertexBuffer = consumers.getBuffer(DEBUG_RENDER_LAYER)

                val nodeTransformMatrix = instance.getWorldTransform(node)
                val matrix = phase.viewProjectionMatrix.mul(nodeTransformMatrix, Matrix4f())

                val color = when (rigidBodyData.physicsMode) {
                    RigidBody.PhysicsMode.FOLLOW_BONE -> CommonColors.DARK_PURPLE
                    RigidBody.PhysicsMode.PHYSICS -> CommonColors.RED
                    RigidBody.PhysicsMode.PHYSICS_PLUS_BONE -> CommonColors.GREEN
                }

                when (rigidBodyData.shape) {
                    RigidBody.ShapeType.SPHERE -> {
                        vertexBuffer.drawSphereWireframe(
                            matrix = matrix,
                            radius = rigidBodyData.shapeSize.x(),
                            segments = 16,
                            color = color,
                        )
                    }

                    RigidBody.ShapeType.BOX -> {
                        vertexBuffer.drawBoxWireframe(
                            matrix = matrix,
                            width = rigidBodyData.shapeSize.x(),
                            height = rigidBodyData.shapeSize.y(),
                            length = rigidBodyData.shapeSize.z(),
                            color = color,
                        )
                    }

                    RigidBody.ShapeType.CAPSULE -> {
                        vertexBuffer.drawCapsuleWireframe(
                            matrix = matrix,
                            radius = rigidBodyData.shapeSize.x(),
                            height = rigidBodyData.shapeSize.y(),
                            segments = 16,
                            color = color,
                        )
                    }
                }
            }

            else -> {}
        }
    }

    override fun onClosed() {}
}
