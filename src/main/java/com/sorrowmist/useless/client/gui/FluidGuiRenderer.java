package com.sorrowmist.useless.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * 界面里的流体槽绘制。26.1.2 把流体的静止贴图从 {@code IClientFluidTypeExtensions} 挪到了
 * {@code FluidStateModelSet}，染色改由 {@link FluidTintSource} 给出，这里集中取一次。
 */
public final class FluidGuiRenderer {

    private FluidGuiRenderer() {
    }

    /** 流体的静止贴图；取不到返回 {@code null}。 */
    @Nullable
    public static TextureAtlasSprite stillSprite(FluidStack stack) {
        FluidModel model = model(stack);
        return model == null ? null : model.stillMaterial().sprite();
    }

    /** 流体染色（ARGB）。 */
    public static int tint(FluidStack stack) {
        FluidModel model = model(stack);
        if (model == null) {
            return 0xFFFFFFFF;
        }
        int color = model.fluidTintSource().colorAsStack(stack);
        // 染色只给 RGB 时补成不透明，否则整格会被画成全透明。
        return (color >>> 24) == 0 ? (0xFF000000 | (color & 0xFFFFFF)) : color;
    }

    /** 把流体静止贴图铺满给定矩形，颜色取流体染色。 */
    public static void drawStill(GuiGraphicsExtractor graphics, RenderPipeline pipeline,
                                 FluidStack stack, int x, int y, int width, int height) {
        if (stack.isEmpty() || width <= 0 || height <= 0) {
            return;
        }
        TextureAtlasSprite sprite = stillSprite(stack);
        if (sprite == null) {
            return;
        }
        graphics.blitSprite(pipeline, sprite, x, y, width, height, tint(stack));
    }

    @Nullable
    private static FluidModel model(FluidStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getModelManager() == null) {
            return null;
        }
        FluidModel model = minecraft.getModelManager().getFluidStateModelSet()
                .get(stack.getFluid().defaultFluidState());
        return model == null || model.stillMaterial() == null ? null : model;
    }
}
