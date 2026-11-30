package com.sorrowmist.useless.content.recipe.adapters.kaleidoscope.cookery;

import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.ChoppingBoardRecipe;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

import java.util.List;

public final class ChoppingBoardRecipeAdapter
        extends AbstractCookeryRecipeAdapter<ChoppingBoardRecipe> {
    private static final Identifier MOLD_ID =
            Identifier.fromNamespaceAndPath("kaleidoscope_cookery", "chopping_board");

    @Override
    public Class<ChoppingBoardRecipe> getRecipeClass() {
        return ChoppingBoardRecipe.class;
    }

    @Override
    protected Identifier moldId() {
        return MOLD_ID;
    }

    @Override
    protected AdvancedAlloyFurnaceRecipe convertSource(
            Identifier recipeId, ChoppingBoardRecipe source, Level level) {
        return createItemRecipe(recipeId, List.of(source.getIngredient()),
                source.getResult(), source.getCutCount());
    }
}
