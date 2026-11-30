package com.sorrowmist.useless.compat.create;

import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;


/** Optional Create entrypoint. This class is only loaded when Create is present. */
public final class CreateRecipeCompatLoader {
    private CreateRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
    }
}
