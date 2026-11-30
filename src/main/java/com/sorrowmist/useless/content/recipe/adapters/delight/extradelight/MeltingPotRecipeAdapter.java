package com.sorrowmist.useless.content.recipe.adapters.delight.extradelight;

import com.lance5057.extradelight.workstations.meltingpot.MeltingPotRecipe;
import com.sorrowmist.useless.api.enums.AlloyFurnaceMode;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.CountedIngredient;
import com.sorrowmist.useless.content.recipe.IRecipeAdapter;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Converts Extra Delight melting-pot recipes, which produce fluids. */
public final class MeltingPotRecipeAdapter implements IRecipeAdapter<MeltingPotRecipe> {
    private static final Identifier MOLD_ID =
            Identifier.fromNamespaceAndPath("extradelight", "melting_pot");

    @Override
    public String sourceId() {
        return RecipeSourceIds.EXTRA_DELIGHT;
    }

    @Override
    public Class<MeltingPotRecipe> getRecipeClass() {
        return MeltingPotRecipe.class;
    }

    @Override
    public ItemStack getMoldItem() {
        ItemStack mold = ExtraDelightRecipeAdapterUtils.mold(MOLD_ID);
        return mold == null ? ItemStack.EMPTY : mold;
    }

    @Override
    public List<AdvancedAlloyFurnaceRecipe> convertAll(RecipeHolder<MeltingPotRecipe> holder, Level level) {
        if (holder == null || holder.value() == null) {
            return List.of();
        }
        MeltingPotRecipe source = holder.value();
        Ingredient input = source.input;
        FluidStack output = source.result;
        if (input == null || input.isEmpty() || output == null || output.isEmpty()) {
            return List.of();
        }
        int time = ExtraDelightRecipeAdapterUtils.processTime(source.cooktime);
        return List.of(new AdvancedAlloyFurnaceRecipe(
                AdapterUtils.convertedId(holder.id()),
                List.of(new CountedIngredient(input, 1L)), List.of(), List.of(), List.of(),
                List.of(output.copy()), List.of(), ExtraDelightRecipeAdapterUtils.energy(time), time,
                Ingredient.of(), 0, List.of(AdapterUtils.toMoldIngredient(getMoldItem())),
                AlloyFurnaceMode.NORMAL));
    }

    @Override
    public List<RecipeHolder<MeltingPotRecipe>> findMatchingRecipes(Level level,
            Map<Ingredient, Long> mergedInputs, Map<FluidStack, Long> mergedFluids,
            @Nullable ItemStack mold) {
        if (level == null || !matchesMold(mold) || mergedFluids != null && !mergedFluids.isEmpty()) {
            return List.of();
        }
        List<RecipeHolder<MeltingPotRecipe>> matches = new ArrayList<>();
                (RecipeManager) level.recipeAccess(), MeltingPotRecipe.class)) {
            Ingredient input = holder.value().input;
            if (input != null && !input.isEmpty()
                    List.of(new CountedIngredient(input, 1L)), mergedInputs, List.of())) {
                matches.add(holder);
            }
        }
        return List.copyOf(matches);
    }
}
