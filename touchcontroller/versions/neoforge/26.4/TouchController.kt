/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.neoforge.v26_4

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.resources.Identifier
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.event.*
import net.neoforged.neoforge.client.event.lifecycle.ClientStartedEvent
import net.neoforged.neoforge.client.event.lifecycle.ClientStoppingEvent
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.client.gui.VanillaHudLayers
import net.neoforged.neoforge.client.settings.KeyModifier
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.level.block.BreakBlockEvent
import org.slf4j.LoggerFactory
import top.fifthlight.combine.backend.minecraft.render.v26_4.CanvasImpl
import top.fifthlight.combine.backend.minecraft.util.stack.MatrixStack
import top.fifthlight.touchcontroller.buildinfo.BuildInfo
import top.fifthlight.touchcontroller.common.config.data.StatusConfig
import top.fifthlight.touchcontroller.common.config.holder.GlobalConfigHolder
import top.fifthlight.touchcontroller.common.event.block.BlockBreakEvents
import top.fifthlight.touchcontroller.common.event.connection.ConnectionEvents
import top.fifthlight.touchcontroller.common.event.key.KeyEvents
import top.fifthlight.touchcontroller.common.event.render.RenderEvents
import top.fifthlight.touchcontroller.common.event.tick.TickEvents
import top.fifthlight.touchcontroller.common.event.window.WindowEvents
import top.fifthlight.touchcontroller.common.model.ControllerHudModel
import top.fifthlight.touchcontroller.common.model.TouchControllerLoadStatus
import top.fifthlight.touchcontroller.common.platform.provider.PlatformProvider
import top.fifthlight.touchcontroller.common.ui.config.screen.getConfigScreen
import top.fifthlight.touchcontroller.common.util.load.ConfigLoader
import top.fifthlight.touchcontroller.gal.gameconfig.v26_4.GameConfigEditorImpl
import top.fifthlight.touchcontroller.gal.key.v26_4.KeyBindingStateImpl

@Mod("touchcontroller_26_4_neoforge", dist = [Dist.CLIENT])
@EventBusSubscriber(modid = "touchcontroller_26_4_neoforge", value = [Dist.CLIENT])
class TouchController(modEventBus: IEventBus, private val container: ModContainer) {
    private val logger = LoggerFactory.getLogger(TouchController::class.java)
    private val matrixStack = MatrixStack()

    init {
        modEventBus.addListener(::onLoadNatives)
        modEventBus.addListener(::onClientSetup)
        modEventBus.addListener(::onRegisterHudHandler)
    }

    private fun onClientSetup(event: FMLClientSetupEvent) {
        logger.info("Loading TouchController…")

        initialize()

        TouchControllerLoadStatus.isLoaded = true
    }

    private fun onLoadNatives(event: AddClientReloadListenersEvent) {
        PlatformProvider.loadNative()
    }

    private fun onRegisterHudHandler(event: RegisterHudLayersEvent) {
        event.registerAbove(
            VanillaHudLayers.BOSS_OVERLAY,
            Identifier.fromNamespaceAndPath(BuildInfo.MOD_ID, "hud")
        ) { guiGraphics ->
            val client = Minecraft.getInstance()
            if (!client.gui.hud.isHidden) {
                matrixStack.withFrame(guiGraphics.pose()) {
                    val canvas = CanvasImpl(guiGraphics, matrixStack)
                    RenderEvents.onHudRender(canvas)
                }
            }
        }
    }

    private fun initialize() {
        container.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { _, parent ->
            getConfigScreen(parent) as Screen
        })

        KeyEvents.addClickHandler { state ->
            val keyBinding = state as KeyBindingStateImpl
            val vanillaBinding = keyBinding.keyBinding

            // Many mods compare the modifier with KeyMapping, so we must emulate them by hacky mixin.
            try {
                currentModifier = vanillaBinding.keyModifier
                @Suppress("UnstableApiUsage")
                NeoForge.EVENT_BUS.post(InputEvent.Key(KeyEvent(vanillaBinding.key.value, 0, 0, false), 0))
            } finally {
                currentModifier = null
            }
        }
    }

    companion object {
        @JvmStatic
        var currentModifier: KeyModifier? = null

        @JvmStatic
        @SubscribeEvent
        private fun onClientStarted(event: ClientStartedEvent) {
            ConfigLoader.load()
            WindowEvents.loadPlatformWindow()
            GameConfigEditorImpl.executePendingCallback()
        }

        @JvmStatic
        @SubscribeEvent
        private fun blockOutlineEvent(event: ExtractBlockOutlineRenderStateEvent) {
            event.isCanceled =
                GlobalConfigHolder.config.value.status.status != StatusConfig.Status.DISABLED && !ControllerHudModel.result.showBlockOutline
        }

        @JvmStatic
        @SubscribeEvent
        private fun clientTick(event: ClientTickEvent.Post) {
            TickEvents.clientTick()
        }

        @JvmStatic
        @SubscribeEvent
        private fun joinWorld(event: ClientPlayerNetworkEvent.LoggingIn) {
            ConnectionEvents.onJoinedWorld()
        }

        @JvmStatic
        @SubscribeEvent
        private fun blockBroken(event: BreakBlockEvent) {
            if (event.level is ClientLevel) {
                BlockBreakEvents.afterBlockBreak()
            }
        }

        @JvmStatic
        @SubscribeEvent
        private fun clientClose(event: ClientStoppingEvent) {
            PlatformProvider.destroy()
        }
    }
}
