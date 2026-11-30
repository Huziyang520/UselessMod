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
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.crafting.RecipeManager;

/** Converts Barbeque's Delight grill recipes. */
    private static final String SOURCE_CLASS =
            "com.mao.barbequesdelight.content.recipe.SimpleGrillingRecipe";
    private static final Identifier GRILL_ID =
            Identifier.fromNamespaceAndPath("barbequesdelight", "grill");

    @Override
    public String sourceId() {
        return RecipeSourceIds.BARBEQUES_DELIGHT;
    }

    @Override
        return DelightSyntheticRecipe.class;
    }

    @Override
    public ItemStack getMoldItem() {
        return grill == null ? ItemStack.EMPTY : grill.getDefaultInstance();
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
                Ingredient.class);
        if (AdapterUtils.isIngredientEmpty(ingredient) || output == null || output.isEmpty()
                || output.getCount() <= 0) {
            return null;
        }

                source, "barbecuingTime", AdapterUtils.DEFAULT_PROCESS_TIME));
        int energy = AdapterUtils.safeInt(
                (long) AdapterUtils.DEFAULT_ENERGY * processTime / 200L);
        return new AdvancedAlloyFurnaceRecipe(
                AdapterUtils.convertedId(sourceId),
                List.of(new CountedIngredient(ingredient, 1L)),
                List.of(),
                List.of(),
                List.of(output.copy()),
                List.of(),
                List.of(),
                Math.max(1, energy),
                processTime,
                Ingredient.of(),
                0,
                List.of(AdapterUtils.toMoldIngredient(moldStack())),
                AlloyFurnaceMode.NORMAL
        );
    }

    @Nullable
    private static Item moldItem() {
        return BuiltInRegistries.ITEM.getOptional(GRILL_ID).orElse(null);
    }

    @Nullable
    private static ItemStack moldStack() {
        Item item = moldItem();
        return item == null ? null : item.getDefaultInstance();
    }
}
