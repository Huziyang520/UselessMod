package com.sorrowmist.useless.content.recipe;

import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 合金炉序列化器持有类。
 *
 * <p>26.1.2 的 {@link RecipeSerializer} 已改为 final record，只能构造实例、不能被实现。</p>
 */
public final class AdvancedAlloyFurnaceRecipeSerializer {
    public static final RecipeSerializer<AdvancedAlloyFurnaceRecipe> INSTANCE =
            new RecipeSerializer<>(AdvancedAlloyFurnaceRecipe.CODEC, AdvancedAlloyFurnaceRecipe.STREAM_CODEC);

    private AdvancedAlloyFurnaceRecipeSerializer() {
    }
}
