package com.sorrowmist.useless.utils;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * 按需调用 Productivity Bees 的刷怪蛋生成。
 *
 * <p>实现类引用该模组的类型，只在模组在场时才经反射加载；不在场时整条路径静默跳过。</p>
 */
public final class ProductiveBeesCaptureBridge {

    private static final String MOD_ID = "productivebees";
    private static final String IMPLEMENTATION = "com.sorrowmist.useless.compat.productivebees.ProductiveBeesCaptureCompat";

    private static volatile boolean initialized;
    @Nullable
    private static volatile Method createSpawnEgg;

    private ProductiveBeesCaptureBridge() {
    }

    /** 该生物对应的刷怪蛋；不是 Productivity Bees 的生物或未加载该模组时返回 {@code null}。 */
    @Nullable
    public static ItemStack tryCreateSpawnEgg(LivingEntity entity) {
        Method method = resolve();
        if (method == null) {
            return null;
        }
        try {
            return (ItemStack) method.invoke(null, entity);
        } catch (ReflectiveOperationException | LinkageError exception) {
            createSpawnEgg = null;
            return null;
        }
    }

    @Nullable
    private static Method resolve() {
        if (!initialized) {
            initialized = true;
            if (ModList.get().isLoaded(MOD_ID)) {
                try {
                    Class<?> implementation = Class.forName(
                            IMPLEMENTATION, true, ProductiveBeesCaptureBridge.class.getClassLoader());
                    createSpawnEgg = implementation.getMethod("tryCreateSpawnEgg", LivingEntity.class);
                } catch (ReflectiveOperationException | LinkageError ignored) {
                    createSpawnEgg = null;
                }
            }
        }
        return createSpawnEgg;
    }
}
