package com.sorrowmist.useless.compat.expandeddelight;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;

/** Registers Expanded Delight's juicer recipe adapter when the optional mod is present. */
public final class ExpandedDelightRecipeCompatLoader {
    private ExpandedDelightRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager.getInstance().registerAdapter(
    }
}
