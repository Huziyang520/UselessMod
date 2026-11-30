package com.sorrowmist.useless.compat.youkaishomecoming;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers Youkai's Homecoming recipe adapters after the optional mod is detected. */
public final class YoukaisHomecomingRecipeCompatLoader {
    private YoukaisHomecomingRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
    }
}
