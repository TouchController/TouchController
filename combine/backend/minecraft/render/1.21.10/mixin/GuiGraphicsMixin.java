package top.fifthlight.combine.backend.minecraft.render.v1_21_10.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import top.fifthlight.combine.backend.minecraft.render.v1_21_10.extension.SpriteAccessibleGuiGraphics;
import top.fifthlight.combine.backend.minecraft.render.v1_21_10.extension.SubmittableGuiGraphics;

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
    private TextureAtlas guiSprites;

    @Override
    public void combine$submitElement(GuiElementRenderState guiElementRenderState) {
        guiRenderState.submitGuiElement(guiElementRenderState);
    }

    @Override
    public ScreenRectangle combine$peekScissorStack() {
        return scissorStack.peek();
    }

    @Override
    public TextureAtlasSprite combine$getSprite(ResourceLocation Identifier) {
        return guiSprites.getSprite(Identifier);
    }
}
