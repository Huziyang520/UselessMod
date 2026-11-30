package com.sorrowmist.useless.content.recipe.adapters.delight.barbequesdelight;

import com.sorrowmist.useless.api.enums.AlloyFurnaceMode;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.CountedIngredient;
import com.sorrowmist.useless.content.recipe.IRecipeAdapter;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.crafting.RecipeManager;

/** Converts Barbeque's Delight skewer recipes, consuming the skewer as an input. */
    private static final String SOURCE_CLASS =
            "com.mao.barbequesdelight.content.recipe.SimpleSkeweringRecipe";
    private static final Identifier BASIN_ID =
            Identifier.fromNamespaceAndPath("barbequesdelight", "basin");

    @Override
    public String sourceId() {
        return RecipeSourceIds.BARBEQUES_DELIGHT;
    }

    @Override
        return DelightSyntheticRecipe.class;
    }

    @Override
    public ItemStack getMoldItem() {
        return basin == null ? ItemStack.EMPTY : basin.getDefaultInstance();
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
        if (level == null || mergedInputs == null || mergedInputs.isEmpty()
                || !matchesMold(mold)) {
            return List.of();
        }

        for (RecipeHolder<DelightSyntheticRecipe> holder : getGeneratedRecipes(level)) {
            AdvancedAlloyFurnaceRecipe recipe = holder.value().convertedRecipe();
                    recipe.inputs(), mergedInputs, List.of())
                matches.add(holder);
            }
        }
        return List.copyOf(matches);
    }

    @Nullable
    private static AdvancedAlloyFurnaceRecipe convertSource(Identifier sourceId,
                                                              Object source) {
        Ingredient ingredient = DelightRecipeAdapterUtils.fieldValue(source, "ingredient",
                Ingredient.class);
        ItemStack output = DelightRecipeAdapterUtils.fieldValue(source, "output", ItemStack.class);
        int sideCount = DelightRecipeAdapterUtils.intField(source, "sideCount", 0);
        if (AdapterUtils.isIngredientEmpty(tool) || AdapterUtils.isIngredientEmpty(ingredient)
                || ingredientCount <= 0 || (sideCount > 0 && AdapterUtils.isIngredientEmpty(side))
                || output == null || output.isEmpty() || output.getCount() <= 0) {
            return null;
        }

        Map<Ingredient, Long> inputMap = new LinkedHashMap<>();
        AdapterUtils.mergeIngredient(inputMap, tool, 1L);
        AdapterUtils.mergeIngredient(inputMap, ingredient, ingredientCount);
        if (sideCount > 0) {
            AdapterUtils.mergeIngredient(inputMap, side, sideCount);
        }
        List<CountedIngredient> inputs = inputMap.entrySet().stream()
                .map(entry -> new CountedIngredient(entry.getKey(), entry.getValue()))
                .toList();
        if (inputs.isEmpty()) {
            return null;
        }

        return new AdvancedAlloyFurnaceRecipe(
                AdapterUtils.convertedId(sourceId),
                inputs,
                List.of(),
                List.of(),
                List.of(output.copy()),
                List.of(),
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
    private static Item moldItem() {
        return BuiltInRegistries.ITEM.getOptional(BASIN_ID).orElse(null);
    }

    @Nullable
    private static ItemStack moldStack() {
        Item item = moldItem();
        return item == null ? null : item.getDefaultInstance();
    }
}
