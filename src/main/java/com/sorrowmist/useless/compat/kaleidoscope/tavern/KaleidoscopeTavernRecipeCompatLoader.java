package com.sorrowmist.useless.compat.kaleidoscope.tavern;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers Kaleidoscope Tavern's barrel, pressing-tub, and shaker adapters. */
public final class KaleidoscopeTavernRecipeCompatLoader {
    private KaleidoscopeTavernRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
    }
}
