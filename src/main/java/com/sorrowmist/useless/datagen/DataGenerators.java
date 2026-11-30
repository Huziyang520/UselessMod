package com.sorrowmist.useless.datagen;

import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.datagen.providers.ULootTableProvider;
import com.sorrowmist.useless.datagen.providers.recipes.CraftingRecipes;
import com.sorrowmist.useless.datagen.providers.tags.UBlockTagsProvider;
import com.sorrowmist.useless.datagen.providers.tags.UItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = UselessMod.MODID)
public class DataGenerators {

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        var registries = event.getLookupProvider();
        var pack = generator.getVanillaPack(true);

        pack.addProvider(output -> new UBlockTagsProvider(output, registries));
        pack.addProvider(output -> new UItemTagsProvider(output, registries));
        pack.addProvider(output -> new ULootTableProvider(output, registries));
        pack.addProvider(output -> new CraftingRecipesRunner(output, registries));
    }

    /** 26.1.2 的配方生成入口是 {@link RecipeProvider.Runner}，配方类本身只负责内容。 */
    private static final class CraftingRecipesRunner extends RecipeProvider.Runner {
        private CraftingRecipesRunner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new CraftingRecipes(registries, output);
        }

        @Override
        public String getName() {
            return "Useless Mod Recipes";
        }
    }
}
