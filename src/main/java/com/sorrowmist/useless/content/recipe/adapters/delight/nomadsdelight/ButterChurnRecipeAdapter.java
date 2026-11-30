package com.sorrowmist.useless.content.recipe.adapters.delight.nomadsdelight;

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

/** Converts Nomad's Delight's JEI-only butter churn recipes. */
    private static final Identifier MOLD_ID =
            Identifier.fromNamespaceAndPath("nomads_delight", "butter_churn");
    private static final Identifier HORSE_MILK_BUCKET_ID =
            Identifier.fromNamespaceAndPath("nomads_delight", "horse_milk_bucket");
    private static final Identifier QUMYZ_BUCKET_ID =
            Identifier.fromNamespaceAndPath("nomads_delight", "qumyz_bucket");
    private static final Identifier CAMEL_MILK_BUCKET_ID =
            Identifier.fromNamespaceAndPath("nomads_delight", "camel_milk_bucket");
    private static final Identifier SHUBAT_BUCKET_ID =
            Identifier.fromNamespaceAndPath("nomads_delight", "shubat_bucket");
    private static final Identifier BUTTER_ID =
            Identifier.fromNamespaceAndPath("nomads_delight", "butter");
    private static final int CHURN_TIME_TICKS = 6000;

    @Override
    public String sourceId() {
        return RecipeSourceIds.NOMADS_DELIGHT;
    }

    @Override
        return DelightSyntheticRecipe.class;
    }

    @Override
    public ItemStack getMoldItem() {
        return itemStack(MOLD_ID);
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

        addRecipe(generated, "horse_milk", HORSE_MILK_BUCKET_ID, QUMYZ_BUCKET_ID);
        addRecipe(generated, "camel_milk", CAMEL_MILK_BUCKET_ID, SHUBAT_BUCKET_ID);
        addRecipe(generated, "milk", Identifier.withDefaultNamespace("milk_bucket"), BUTTER_ID);
        return List.copyOf(generated);
    }

    @Override
            Level level, Map<Ingredient, Long> mergedInputs,
            Map<FluidStack, Long> mergedFluids, @Nullable ItemStack mold) {
        if (level == null || !matchesMold(mold)
                || mergedInputs == null || mergedInputs.isEmpty()
                || (mergedFluids != null && !mergedFluids.isEmpty())) {
            return List.of();
        }

        for (RecipeHolder<DelightSyntheticRecipe> holder : getGeneratedRecipes(level)) {
            AdvancedAlloyFurnaceRecipe recipe = holder.value().convertedRecipe();
                    recipe.inputs(), mergedInputs, List.of())) {
                matches.add(holder);
            }
        }
        return List.copyOf(matches);
    }

                                  String name, Identifier inputId,
                                  Identifier outputId) {
        ItemStack input = itemStack(inputId);
        ItemStack output = itemStack(outputId);
        if (input.isEmpty() || output.isEmpty()) {
            return;
        }

        Identifier sourceId = Identifier.fromNamespaceAndPath(
                "nomads_delight", "butter_churn/" + name);
        AdvancedAlloyFurnaceRecipe converted = new AdvancedAlloyFurnaceRecipe(
                AdapterUtils.convertedId(sourceId),
                AdapterUtils.mergeIngredients(List.of(Ingredient.of(input))),
                List.of(),
                List.of(),
                List.of(output),
                List.of(),
                List.of(),
                Math.max(1L, (long) CHURN_TIME_TICKS * AdapterUtils.DEFAULT_ENERGY / 200L),
                CHURN_TIME_TICKS,
                Ingredient.of(),
                0,
                List.of(AdapterUtils.toMoldIngredient(itemStack(MOLD_ID))),
                AlloyFurnaceMode.NORMAL
        );
    }

    private static ItemStack itemStack(Identifier id) {
        return item == null ? ItemStack.EMPTY : item.getDefaultInstance();
    }
}
