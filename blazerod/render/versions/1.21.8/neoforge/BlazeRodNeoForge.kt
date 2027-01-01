package top.fifthlight.blazerod.render.version_1_21_8.neoforge

import com.mojang.blaze3d.opengl.GlRenderPass
import net.minecraft.client.Minecraft
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.lifecycle.ClientStoppingEvent
import net.neoforged.neoforge.common.NeoForge
import org.slf4j.LoggerFactory
import top.fifthlight.blazerod.render.common.BlazeRod
import top.fifthlight.blazerod.render.api.event.RenderEvents
import top.fifthlight.blazerod.render.common.runtime.uniform.UniformBuffer
import top.fifthlight.blazerod.render.common.debug.*
import top.fifthlight.blazerod.render.version_1_21_8.util.dispatchers.BlockableEventLoopDispatcher
import top.fifthlight.blazerod.render.version_1_21_8.runtime.resource.RenderTexture
import javax.swing.SwingUtilities

@Mod("blazerod_render")
@EventBusSubscriber(modid = "blazerod_render", value = [Dist.CLIENT])
class BlazeRodNeoForge(private val container: ModContainer) {
    companion object {
        private val LOGGER = LoggerFactory.getLogger(BlazeRodNeoForge::class.java)

        @SubscribeEvent
        @JvmStatic
        fun onClientSetup(event: FMLClientSetupEvent) {
            BlazeRod.mainDispatcher = BlockableEventLoopDispatcher(Minecraft.getInstance())

            // NeoForge initialize device before us, so no RenderEvents.INITIALIZE_DEVICE here
            event.enqueueWork {
                // GO MAIN THREAD!
                if (System.getProperty("blazerod.debug") == "true") {
                    BlazeRod.debug = true
                    GlRenderPass.VALIDATION = true
                    if (System.getProperty("blazerod.debug.gui") == "true") {
                        ResourceCountTracker.initialize()
                        UniformBufferTracker.initialize()
                        System.setProperty("java.awt.headless", "false")
                        SwingUtilities.invokeLater {
                            try {
                                ResourceCountTrackerFrame().isVisible = true
                                UniformBufferTrackerFrame().isVisible = true
                            } catch (ex: Exception) {
                                LOGGER.info("Failed to show debug windows", ex)
                            }
                        }
                    }
                }

                RenderTexture.WHITE_RGBA_TEXTURE
            }

            RenderEvents.FLIP_FRAME.register {
                UniformBuffer.clear()
            }

            NeoForge.EVENT_BUS.register(object {
                @SubscribeEvent
                fun clientStop(event: ClientStoppingEvent) {
                    UniformBuffer.close()
                }
            })
        }
    }
}
