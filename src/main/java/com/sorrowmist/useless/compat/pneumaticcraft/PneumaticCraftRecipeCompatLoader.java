package com.sorrowmist.useless.compat.pneumaticcraft;

import com.sorrowmist.useless.content.recipe.AlloyFurnaceRecipeManager;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;


/** Registers PneumaticCraft adapters after the optional mod has been detected. */
public final class PneumaticCraftRecipeCompatLoader {
    private PneumaticCraftRecipeCompatLoader() {
    }

    public static void register() {
        AlloyFurnaceRecipeManager manager = AlloyFurnaceRecipeManager.getInstance();
        manager.registerAdapter(PneumaticCraftRecipeAdapter.fluidMixer(), RecipeSourceIds.PNEUMATICCRAFT);
        manager.registerAdapter(PneumaticCraftRecipeAdapter.pressureChamber(), RecipeSourceIds.PNEUMATICCRAFT);
        manager.registerAdapter(PneumaticCraftRecipeAdapter.thermoPlant(), RecipeSourceIds.PNEUMATICCRAFT);
        manager.registerAdapter(PneumaticCraftSyntheticRecipeAdapter.uvLightBox(), RecipeSourceIds.PNEUMATICCRAFT);
    }
}
