package com.sorrowmist.useless.content.recipe.adapters.delight.youkaishomecoming;

import com.sorrowmist.useless.api.enums.AlloyFurnaceMode;
import com.sorrowmist.useless.content.recipe.AdapterUtils;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import com.sorrowmist.useless.content.recipe.CountedIngredient;
import com.sorrowmist.useless.content.recipe.IRecipeAdapter;
import com.sorrowmist.useless.content.recipe.LongSizedFluidIngredient;
import com.sorrowmist.useless.content.recipe.RecipeSourceIds;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.crafting.RecipeManager;

/** Converts Lite Youkai's Homecoming kettle recipes. */
    private static final String SOURCE_CLASS =
            "dev.xkmc.youkaishomecoming.content.pot.kettle.KettleRecipe";
    private static final Identifier KETTLE_ID =
            Identifier.fromNamespaceAndPath("youkaisfeasts", "kettle");
    private static final long WATER_AMOUNT = 1_000L;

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
                    && DelightRecipeAdapterUtils.matchesFluids(recipe.inputFluids(), mergedFluids)
                    && (!recipe.inputs().isEmpty() || !recipe.inputFluids().isEmpty())) {
                matches.add(holder);
            }
        }
        return List.copyOf(matches);
    }

    @Nullable
    private static AdvancedAlloyFurnaceRecipe convertSource(Identifier sourceId,
                                                              Object source) {
        @SuppressWarnings("unchecked")
                source, "input", List.class);
                source, "result", FluidStack.class);
        List<CountedIngredient> inputs = AdapterUtils.mergeIngredients(ingredients);
        if (result == null || result.isEmpty() || result.getAmount() <= 0) {
            return null;
        }

        ItemStack bottledOutput = YoukaiRecipeAdapterUtils.bottledOutput(result);
        List<ItemStack> outputs = bottledOutput == null
                ? List.of() : List.of(bottledOutput);
        List<FluidStack> outputFluids = bottledOutput == null
                ? List.of(result.copy()) : List.of();

        return new AdvancedAlloyFurnaceRecipe(
                AdapterUtils.convertedId(sourceId),
                inputs,
                List.of(new LongSizedFluidIngredient(
                        FluidIngredient.tag(FluidTags.WATER), WATER_AMOUNT)),
                List.of(),
                outputs,
                outputFluids,
                List.of(),
                AdapterUtils.DEFAULT_ENERGY,
                        source, "time", AdapterUtils.DEFAULT_PROCESS_TIME)),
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
