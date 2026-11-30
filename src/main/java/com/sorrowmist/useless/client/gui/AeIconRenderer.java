package com.sorrowmist.useless.client.gui;

import appeng.util.Icon;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import org.jetbrains.annotations.Nullable;

/**
 * 26.1.2 的 AE2 删掉了 {@code Icon.getBlitter()} 链式绘制，图集位置改为公开字段，
 * 这里按精灵矩形直接 blit，透明度折进顶点颜色。
 */
public final class AeIconRenderer {

    private AeIconRenderer() {
    }

    public static void blit(GuiGraphicsExtractor graphics, @Nullable Icon icon, int x, int y, float opacity) {
        if (icon == null) {
            return;
        }
        int alpha = Math.max(0, Math.min(255, Math.round(opacity * 255.0F)));
        graphics.blit(RenderPipelines.GUI_TEXTURED, Icon.TEXTURE,
                x, y, icon.x, icon.y, icon.width, icon.height,
                Icon.TEXTURE_WIDTH, Icon.TEXTURE_HEIGHT, alpha << 24 | 0xFFFFFF);
    }
}
