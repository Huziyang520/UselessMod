package com.sorrowmist.useless.client.gui;

import appeng.client.gui.widgets.AE2Button;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

final class PressableAE2Button extends AE2Button {
    private boolean pressed;

    PressableAE2Button(int x, int y, int width, int height,
                       Component message, OnPress onPress) {
        super(x, y, width, height, message, onPress);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean handled = super.mouseClicked(event, doubleClick);
        if (handled) {
            pressed = true;
        }
        return handled;
    }

    /**
     * 触发点击并复位按下状态。
     *
     * <p>按下态若只依赖屏幕的 {@code mouseReleased} 复位，在鼠标移出界面后松开等路径下不会触发，
     * 按钮将停留在按下态。此处以点击回调作为复位兜底，保证任何一次成功点击后都会弹起。</p>
     */
    @Override
    public void onPress(InputWithModifiers modifiers) {
        releaseVisualState();
        super.onPress(modifiers);
    }

    void releaseVisualState() {
        pressed = false;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITES.get(active, pressed),
                getX(), getY(), getWidth(), getHeight());

        int alphaChannel = Mth.ceil(alpha * 255.0F) << 24;
        if (!active) {
            renderButtonText(graphics, minecraft.font, 2,
                    0x413F54 | alphaChannel, -1);
        } else if (pressed) {
            renderButtonText(graphics, minecraft.font, 2,
                    0x517497 | alphaChannel, 0);
        } else {
            renderButtonText(graphics, minecraft.font, 2,
                    0xF2F2F2 | alphaChannel, 1);
        }
    }
}
