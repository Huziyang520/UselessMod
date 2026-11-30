package com.sorrowmist.useless.compat.extradelight;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers Extra Delight's workstation recipes when the optional mod is present. */
public final class ExtraDelightRecipeCompatLoader {
    private ExtraDelightRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
    }
}
