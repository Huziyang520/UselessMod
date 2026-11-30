package com.sorrowmist.useless.compat.kaleidoscope.cookery;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers Kaleidoscope Cookery's independent kitchen recipe types. */
public final class KaleidoscopeCookeryRecipeCompatLoader {
    private KaleidoscopeCookeryRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
    }
}
