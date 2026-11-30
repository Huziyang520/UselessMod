package com.sorrowmist.useless.content.recipe.adapters.kaleidoscope.cookery;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.PotRecipe;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public final class PotRecipeAdapter extends AbstractCookeryRecipeAdapter<PotRecipe> {
    private static final Identifier MOLD_ID =
            Identifier.fromNamespaceAndPath("kaleidoscope_cookery", "pot");

    @Override
    public Class<PotRecipe> getRecipeClass() {
        return PotRecipe.class;
    }

    @Override
    protected Identifier moldId() {
        return MOLD_ID;
    }

    @Override
    protected AdvancedAlloyFurnaceRecipe convertSource(
            Identifier recipeId, PotRecipe source, Level level) {
        return createItemRecipe(recipeId, source.ingredients(), source.carrier(),
                source.result(), source.time());
    }
}
