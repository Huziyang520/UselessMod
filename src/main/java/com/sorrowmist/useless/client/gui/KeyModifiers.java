package com.sorrowmist.useless.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

/**
 * 修饰键查询。26.1.2 删掉了 {@code Screen} 上的静态 {@code hasShiftDown/hasControlDown}，
 * 按键状态只能从窗口轮询，这里收口一次。
 */
public final class KeyModifiers {

    private KeyModifiers() {
    }

    public static boolean hasShiftDown() {
        return isDown(InputConstants.KEY_LSHIFT) || isDown(InputConstants.KEY_RSHIFT);
    }

    public static boolean hasControlDown() {
        return isDown(InputConstants.KEY_LCONTROL) || isDown(InputConstants.KEY_RCONTROL);
    }

    public static boolean hasAltDown() {
        return isDown(InputConstants.KEY_LALT) || isDown(InputConstants.KEY_RALT);
    }

    private static boolean isDown(int key) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft != null && minecraft.getWindow() != null
                && InputConstants.isKeyDown(minecraft.getWindow(), key);
    }
}
