package com.sorrowmist.useless.compat.nomadsdelight;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers Nomad's Delight's butter churn and curd bag adapters. */
public final class NomadsDelightRecipeCompatLoader {
    private NomadsDelightRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
    }
}
