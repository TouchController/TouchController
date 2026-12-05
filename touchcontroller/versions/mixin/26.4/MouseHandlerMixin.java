/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.mixin.v26_4;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.fifthlight.touchcontroller.extension.v26_4.MouseHandlerWithRawInput;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin implements MouseHandlerWithRawInput {
    @Shadow
    private double xpos;
    @Shadow
    private double ypos;

    @Unique
    private boolean touchcontroller$leftPressed;

    @Override
    public double touchcontroller$getRawX() {
        return xpos;
    }

    @Override
    public double touchcontroller$getRawY() {
        return ypos;
    }

    @Override
    public boolean touchcontroller$isLeftPressed() {
        return touchcontroller$leftPressed;
    }

    @Inject(
            method = "onButton",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"
            )
    )
    private void trackLeftPressed(long handle, MouseButtonInfo rawButtonInfo, int action, CallbackInfo info) {
        if (rawButtonInfo.isLeftMouse()) {
            touchcontroller$leftPressed = action == 1;
        }
    }
}
