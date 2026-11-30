package com.sorrowmist.useless.content.recipe.adapters.mekanism.mekanismmoremachine;

import appeng.api.stacks.GenericStack;
import com.jerry.mekmm.common.config.MoreMachineConfig;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.registries.MoreMachineChemicals;
import com.sorrowmist.useless.content.recipe.AdvancedAlloyFurnaceRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Exposes Mekanism More Machine's ambient gas collector as a water-fed recipe. */
    private static final int PROCESS_TICKS = 19;
    private static final Identifier RECIPE_ID =
            Identifier.fromNamespaceAndPath("mekmm", "ambient_gas_collector_water");

    @Override
    public @Nullable ItemStack getMoldItem() {
        return new ItemStack(MoreMachineBlocks.AMBIENT_GAS_COLLECTOR.get());
    }

    @Override
        if (level == null) {
            return List.of();
        }

        int gasAmount = MoreMachineConfig.general.gasCollectAmount.get();
        if (gasAmount <= 0) {
            return List.of();
        }

                MoreMachineChemicals.UNSTABLE_DIMENSIONAL_GAS.asStack(gasAmount));
        if (output == null) {
            return List.of();
        }

                RECIPE_ID,
                List.of(),
                List.of(new FluidStack(Fluids.WATER, gasAmount)),
                List.of(),
                List.of(),
                List.of(),
                List.of(output),
                        MoreMachineConfig.usage.ambientGasCollector.get(), PROCESS_TICKS),
                PROCESS_TICKS,
                getMoldItem());
    }
}
