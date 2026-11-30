package com.sorrowmist.useless.init;

import com.sorrowmist.useless.UselessMod;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 兼容配方用到的自定义原料类型注册表。
 *
 * <p>目前没有可注册的类型：三种原料各自绑定了一个尚未支持的联动模组，
 * 类型类也随那些适配器一起排除编译。保留注册表本身，等联动恢复时再往里加。</p>
 */
public final class ModIngredientTypes {
    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, UselessMod.MODID);

    private ModIngredientTypes() {
    }
}
