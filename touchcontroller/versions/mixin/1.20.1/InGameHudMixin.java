/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.mixin.v1_20_1;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.fifthlight.touchcontroller.common.config.data.StatusConfig;
import top.fifthlight.touchcontroller.common.config.holder.GlobalConfigHolder;
import top.fifthlight.touchcontroller.common.event.render.RenderEvents;
import top.fifthlight.touchcontroller.common.model.ControllerHudModel;

@Mixin(Gui.class)
public abstract class InGameHudMixin {

    @Shadow
    private int screenWidth;

    @Shadow
    private int screenHeight;

    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private boolean touchcontroller$shouldRenderCrosshair = true;

    // 1.20.1 Forge has no MixinExtras; Hope nobody mixin into this method
    @Redirect(
            method = "renderCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V",
                    ordinal = 0
            )
    )
    public void blitCrosshairSprite(GuiGraphics instance, ResourceLocation location, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight) {
        var config = GlobalConfigHolder.INSTANCE.getConfig().getValue();
        if (config.getStatus().getStatus() == StatusConfig.Status.DISABLED) {
            touchcontroller$shouldRenderCrosshair = true;
            instance.blit(location, x, y, uOffset, vOffset, uWidth, vHeight);
            return;
        }
        touchcontroller$shouldRenderCrosshair = RenderEvents.INSTANCE.shouldRenderCrosshair();
    }

    @ModifyVariable(
            method = "renderCrosshair",
            ordinal = 1,
            at = @At("STORE")
    )
    public int modifyAttackIndicatorY(int y) {
        if (touchcontroller$shouldRenderCrosshair) {
            return y;
        }
        // Original is graphics.guiHeight() / 2 + 9, so here changes it to graphics.guiHeight() / 2 - 2
        return y - 11;
    }

    @Inject(
            method = "renderHotbar",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V",
                    ordinal = 0
            )
    )
    private void renderHotbar(float tickDelta, GuiGraphics context, CallbackInfo ci) {
        var config = GlobalConfigHolder.INSTANCE.getConfig().getValue();
        if (config.getStatus().getStatus() == StatusConfig.Status.DISABLED) {
            return;
        }
        var player = minecraft.player;
        if (player != null) {
            var controllerHudModel = ControllerHudModel.Global;
            var inventory = controllerHudModel.getResult().getInventory();
            var slots = inventory.getSlots();
            var x = (screenWidth - 182) / 2 + 1;
            var y = screenHeight - 22 + 1;
            for (int i = 0; i < 9; i++) {
                var stack = player.getInventory().getItem(i);
                if (stack.isEmpty()) {
                    continue;
                }
                var slot = slots[i];
                var progress = slot.getProgress();
                var height = (int) (16 * progress);
                context.fill(x + 20 * i + 2, y + 18 - height, x + 20 * i + 18, y + 18, 0xFF00BB00);
            }
        }
    }
}
