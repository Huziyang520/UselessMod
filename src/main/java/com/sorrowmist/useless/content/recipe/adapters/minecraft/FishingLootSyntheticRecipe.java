package com.sorrowmist.useless.content.recipe.adapters.minecraft;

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
import net.minecraft.world.item.crafting.RecipeManager;

/** 原版钓鱼战利品表不是 RecipeManager 配方，这里用合成配方承载转换结果。 */
public final class FishingLootSyntheticRecipe implements Recipe<RecipeInput> {
    private final AdvancedAlloyFurnaceRecipe convertedRecipe;

    public FishingLootSyntheticRecipe(AdvancedAlloyFurnaceRecipe convertedRecipe) {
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
