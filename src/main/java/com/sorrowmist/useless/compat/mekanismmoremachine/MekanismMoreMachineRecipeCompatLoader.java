package com.sorrowmist.useless.compat.mekanismmoremachine;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers recipe adapters backed by Mekanism More Machine. */
public final class MekanismMoreMachineRecipeCompatLoader {
    private MekanismMoreMachineRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
    }
}
