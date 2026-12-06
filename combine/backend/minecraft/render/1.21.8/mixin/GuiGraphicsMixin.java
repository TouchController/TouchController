package top.fifthlight.combine.backend.minecraft.render.v1_21_8.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.GuiSpriteManager;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import top.fifthlight.combine.backend.minecraft.render.v1_21_8.extension.SpriteAccessibleGuiGraphics;
import top.fifthlight.combine.backend.minecraft.render.v1_21_8.extension.SubmittableGuiGraphics;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin implements SubmittableGuiGraphics, SpriteAccessibleGuiGraphics {
    @Shadow
    @Final
    private GuiRenderState guiRenderState;

    @Shadow
    @Final
    private GuiGraphics.ScissorStack scissorStack;

    @Shadow
    @Final
    private GuiSpriteManager sprites;

    @Override
    public void combine$submitElement(GuiElementRenderState guiElementRenderState) {
        guiRenderState.submitGuiElement(guiElementRenderState);
    }

    @Override
    public ScreenRectangle combine$peekScissorStack() {
        return scissorStack.peek();
    }

    @Override
    public TextureAtlasSprite combine$getSprite(ResourceLocation resourceLocation) {
        return sprites.getSprite(resourceLocation);
    }
}
