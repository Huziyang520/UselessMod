package com.sorrowmist.useless.compat;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.MEStorage;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * AppliedFlux (AppFlux) 兼容层。
 * <p>
 * AppFlux 将 FE 能量以 FluxKey 的形式存入 AE 网络存储；反射访问，缺席时降级为不抽取。
 */
public final class AppFluxCompat {

    private static final String MOD_ID = "appflux";

    @Nullable
    private static Boolean isLoaded;

    private AppFluxCompat() {}

    public static boolean isLoaded() {
        if (isLoaded == null) {
            isLoaded = ModList.get().isLoaded(MOD_ID);
        }
        return isLoaded;
    }

    /**
     * 从 AE 网络存储中抽取 AppFlux 存储的 FE 能量。
     * AppFlux 未安装时静默返回 0。
     *
     * @param amount 期望抽取的 FE 数量
     * @return 实际抽取的 FE 数量
     */
    public static long extractFe(IGrid grid, long amount, IActionSource source) {
        if (amount <= 0 || !isLoaded()) {
            return 0;
        }
        return Impl.extractFe(grid, amount, source);
    }

    /**
     * AppFlux 类引用隔离在内部类中，未安装时不会触发类加载。
     * 26.1.2 没有 AppFlux 构建，这里改为反射访问其 FluxKey，缺席时返回 0。
     */
    private static final class Impl {

        private static final String FLUX_KEY_CLASS = "com.glodblock.github.appflux.common.me.key.FluxKey";
        private static final String ENERGY_TYPE_CLASS = "com.glodblock.github.appflux.common.me.key.type.EnergyType";

        static long extractFe(IGrid grid, long amount, IActionSource source) {
            try {
                Class<?> keyClass = Class.forName(FLUX_KEY_CLASS);
                Class<?> typeClass = Class.forName(ENERGY_TYPE_CLASS);
                Object fe = Enum.valueOf(typeClass.asSubclass(Enum.class), "FE");
                Object key = keyClass.getMethod("of", typeClass).invoke(null, fe);
                MEStorage storage = grid.getStorageService().getInventory();
                Object result = MEStorage.class
                        .getMethod("extract", appeng.api.stacks.AEKey.class, long.class,
                                Actionable.class, IActionSource.class)
                        .invoke(storage, key, amount, Actionable.MODULATE, source);
                return result instanceof Number number ? number.longValue() : 0L;
            } catch (Throwable ignored) {
                return 0L;
            }
        }
    }
}
