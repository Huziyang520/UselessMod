package com.sorrowmist.useless.content.recipe.adapters.exdeorum;

import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.init.ModRecipeSerializers;
import com.sorrowmist.useless.init.ModRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 承载已转换的锤子与压缩锤配方。
 *
 * <p>锤子配方属于 Ex Deorum 自有配方类型，不参与原版配方匹配，因此转换产物由本类型持有，
 * 使 {@link HammerRecipeAdapter#convertAll} 能原样取出转换结果。</p>
 */
public final class HammerSyntheticRecipe implements Recipe<RecipeInput> {
    private final AdvancedAlloyFurnaceRecipe convertedRecipe;

    public HammerSyntheticRecipe(AdvancedAlloyFurnaceRecipe convertedRecipe) {
        this.convertedRecipe = convertedRecipe;
    }

    public AdvancedAlloyFurnaceRecipe convertedRecipe() {
        return convertedRecipe;
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return convertedRecipe != null && convertedRecipe.matches(input, level);
    }

    @Override
    public ItemStack assemble(RecipeInput input) {
        return convertedRecipe == null ? ItemStack.EMPTY : convertedRecipe.assemble(input);
    }

    @Override
    public PlacementInfo placementInfo() {
        return convertedRecipe == null ? PlacementInfo.NOT_PLACEABLE : convertedRecipe.placementInfo();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return convertedRecipe == null
                ? ModRecipeTypes.ADVANCED_ALLOY_FURNACE_CATEGORY
                : convertedRecipe.recipeBookCategory();
    }

    @Override
    public String group() {
        return convertedRecipe == null ? "" : convertedRecipe.group();
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
        return convertedRecipe == null
                ? (RecipeSerializer<? extends Recipe<RecipeInput>>) ModRecipeSerializers.ADVANCED_ALLOY_FURNACE_SERIALIZER.get()
                : convertedRecipe.getSerializer();
    }

    @Override
    public RecipeType<? extends Recipe<RecipeInput>> getType() {
        return convertedRecipe == null
                ? ModRecipeTypes.ADVANCED_ALLOY_FURNACE_TYPE.get()
                : convertedRecipe.getType();
    }
}
