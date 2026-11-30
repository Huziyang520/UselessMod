package com.sorrowmist.useless.compat.ufo;

import com.raishxn.ufo.recipe.UniversalMultiblockMachineKind;
import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers UFO adapters only after the optional UFO mod has been detected. */
public final class UfoRecipeCompatLoader {
    private UfoRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
                UniversalMultiblockMachineKind.QMF), RecipeSourceIds.UFO);
                UniversalMultiblockMachineKind.QUANTUM_CRYOFORGE), RecipeSourceIds.UFO);
    }
}
