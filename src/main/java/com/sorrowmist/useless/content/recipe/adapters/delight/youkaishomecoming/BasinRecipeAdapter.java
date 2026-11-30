package com.sorrowmist.useless.content.recipe.adapters.delight.youkaishomecoming;

import com.sorrowmist.useless.api.enums.AlloyFurnaceMode;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.CountedIngredient;
import com.sorrowmist.useless.content.recipe.IRecipeAdapter;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.crafting.RecipeManager;

/** Converts Youkai's wood-basin recipes into bottled outputs. */
    private static final String SOURCE_CLASS =
            "dev.xkmc.youkaishomecoming.content.pot.basin.SimpleBasinRecipe";
    private static final Identifier BASIN_ID =
            Identifier.fromNamespaceAndPath("youkaisfeasts", "wood_basin");

    @Override
    public String sourceId() {
        return RecipeSourceIds.YOUKAI_HOMECOMING;
    }

    @Override
        return DelightSyntheticRecipe.class;
    }

    @Override
    public ItemStack getMoldItem() {
        return item == null ? ItemStack.EMPTY : item.getDefaultInstance();
    }

    @Override
    public List<AdvancedAlloyFurnaceRecipe> convertAll(
        if (holder == null || holder.value() == null
                || holder.value().convertedRecipe() == null) {
            return List.of();
        }
        return List.of(holder.value().convertedRecipe());
    }

    @Override
        if (level == null) {
            return List.of();
        }

        for (RecipeHolder<?> holder : (RecipeManager) level.recipeAccess().getRecipes()) {
            if (holder.value() == null || !SOURCE_CLASS.equals(holder.value().getClass().getName())) {
                continue;
            }
            AdvancedAlloyFurnaceRecipe converted = convertSource(holder.id(), holder.value());
            if (converted != null) {
            }
        }
        return List.copyOf(generated);
    }

    @Override
            Level level, Map<Ingredient, Long> mergedInputs,
            Map<FluidStack, Long> mergedFluids, @Nullable ItemStack mold) {
        if (level == null || !matchesMold(mold)) {
            return List.of();
        }

        for (RecipeHolder<DelightSyntheticRecipe> holder : getGeneratedRecipes(level)) {
            AdvancedAlloyFurnaceRecipe recipe = holder.value().convertedRecipe();
            if (recipe != null
                    && DelightRecipeAdapterUtils.matchesFluids(recipe.inputFluids(), mergedFluids)) {
                matches.add(holder);
            }
        }
        return List.copyOf(matches);
    }

    @Nullable
    private static AdvancedAlloyFurnaceRecipe convertSource(Identifier sourceId,
                                                              Object source) {
        FluidStack output = DelightRecipeAdapterUtils.fieldValue(source, "output", FluidStack.class);
        if (input == null || input.isEmpty() || output == null || output.isEmpty()
                || output.getAmount() <= 0) {
            return null;
        }

        int operations = YoukaiRecipeAdapterUtils.operationsPerContainer(output);
        ItemStack bottledOutput = YoukaiRecipeAdapterUtils.bottledOutputForOperations(output, operations);
        if (bottledOutput != null && operations > 0) {
            return new AdvancedAlloyFurnaceRecipe(
                    AdapterUtils.convertedId(sourceId),
                    List.of(new CountedIngredient(input, operations)),
                    List.of(),
                    List.of(),
                    List.of(bottledOutput),
                    List.of(),
                    List.of(),
                    Math.max(1L, (long) AdapterUtils.DEFAULT_ENERGY * operations),
                    Math.max(1, AdapterUtils.safeInt(
                            (long) AdapterUtils.DEFAULT_PROCESS_TIME * operations)),
                    Ingredient.of(),
                    0,
                    List.of(AdapterUtils.toMoldIngredient(moldStack())),
                    AlloyFurnaceMode.NORMAL
            );
        }

        return new AdvancedAlloyFurnaceRecipe(
                AdapterUtils.convertedId(sourceId),
                List.of(new CountedIngredient(input, 1L)),
                List.of(),
                List.of(),
                List.of(),
                List.of(output.copy()),
                List.of(),
                AdapterUtils.DEFAULT_ENERGY,
                AdapterUtils.DEFAULT_PROCESS_TIME,
                Ingredient.of(),
                0,
                List.of(AdapterUtils.toMoldIngredient(moldStack())),
                AlloyFurnaceMode.NORMAL
        );
    }

    @Nullable
    private static ItemStack moldStack() {
        return item == null ? null : item.getDefaultInstance();
    }
}
