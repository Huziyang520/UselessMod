package com.sorrowmist.useless.init;

import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipeSerializer;
import com.sorrowmist.useless.content.recipe.BeefUnbreakableRecipe;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;


public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, UselessMod.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AdvancedAlloyFurnaceRecipe>>
            ADVANCED_ALLOY_FURNACE_SERIALIZER =
            RECIPE_SERIALIZERS.register("advanced_alloy_furnace",
                                        () -> AdvancedAlloyFurnaceRecipeSerializer.INSTANCE
            );

    /** 造化杖 + 任意物品 → 该物品的不可破坏版本（特殊配方，无状态）。 */
    private static final BeefUnbreakableRecipe BEEF_UNBREAKABLE_INSTANCE =
            new BeefUnbreakableRecipe();
    private static final MapCodec<BeefUnbreakableRecipe> BEEF_UNBREAKABLE_CODEC =
            MapCodec.unit(BEEF_UNBREAKABLE_INSTANCE);
    private static final StreamCodec<RegistryFriendlyByteBuf, BeefUnbreakableRecipe> BEEF_UNBREAKABLE_STREAM_CODEC =
            StreamCodec.unit(BEEF_UNBREAKABLE_INSTANCE);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BeefUnbreakableRecipe>>
            BEEF_UNBREAKABLE_SERIALIZER =
            RECIPE_SERIALIZERS.register("beef_unbreakable",
                                        () -> new RecipeSerializer<>(BEEF_UNBREAKABLE_CODEC,
                                                                     BEEF_UNBREAKABLE_STREAM_CODEC)
            );
}
