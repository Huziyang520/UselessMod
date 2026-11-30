package com.sorrowmist.useless.init;

import com.sorrowmist.useless.utils.capability.EnergyStorageHandlerAdapter;
import com.sorrowmist.useless.utils.capability.CapabilityCompat;
import com.sorrowmist.useless.content.recipe.AdapterGuards;
import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.content.blockentities.AdvancedAlloyFurnaceBlockEntity;
import com.sorrowmist.useless.content.blockentities.CreatorDollBlockEntity;
import com.sorrowmist.useless.content.blockentities.OreGeneratorBlockEntity;
import com.sorrowmist.useless.content.blockentities.ThermostatBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MePatternAssemblyBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.MultiblockAlloyFurnaceCoreBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.OmniversalMoldHubBlockEntity;
import com.sorrowmist.useless.content.blockentities.multiblock.PassiveCraftingHatchBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.fml.ModList;

import appeng.api.AECapabilities;
import com.sorrowmist.useless.utils.BlockEntityTypes;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UselessMod.MODID);

    private ModBlockEntities() {}

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(ModBlockEntities::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // 注册高级合金炉的物品处理能力（支持方向感知）
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ADVANCED_ALLOY_FURNACE.get(),
                (blockEntity, side) -> CapabilityCompat.itemResource(blockEntity.getItemHandler(side))
        );

        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                MULTIBLOCK_ALLOY_FURNACE_CORE.get(),
                (blockEntity, side) -> new EnergyStorageHandlerAdapter(blockEntity.getEnergyStorage()));
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ME_PATTERN_ASSEMBLY.get(),
                (blockEntity, side) -> CapabilityCompat.itemResource(blockEntity.getPatterns()));
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ME_PATTERN_ASSEMBLY.get(),
                (blockEntity, context) -> blockEntity);
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                OMNIVERSAL_MOLD_HUB.get(),
                (blockEntity, side) -> CapabilityCompat.itemResource(blockEntity.getMolds()));
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                PASSIVE_CRAFTING_HATCH.get(),
                (blockEntity, side) -> CapabilityCompat.itemResource(blockEntity.getPatterns()));
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ORE_GENERATOR.get(),
                (blockEntity, context) -> blockEntity);

        // 注册高级合金炉的能量处理能力
        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ADVANCED_ALLOY_FURNACE.get(),
                (blockEntity, side) -> new EnergyStorageHandlerAdapter(blockEntity.getEnergyStorage())
        );

        // 注册高级合金炉的流体处理能力（支持方向感知）
        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                ADVANCED_ALLOY_FURNACE.get(),
                (blockEntity, side) -> CapabilityCompat.fluidResource(blockEntity.getCombinedFluidHandler(side))
        );

        // 注册高级合金炉的AE网络节点能力（用于连接AE网络）
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ADVANCED_ALLOY_FURNACE.get(),
                (blockEntity, context) -> blockEntity
        );

        if (ModList.get().isLoaded("draconicevolution")) {
        }
        if (ModList.get().isLoaded("mekanism")) {
            invokeOptionalCapabilityLoader(
                    "com.sorrowmist.useless.compat.mekanism.MekanismCompatLoader", event);
        }
        if (ModList.get().isLoaded("pneumaticcraft")) {
            invokeOptionalCapabilityLoader(
                    "com.sorrowmist.useless.compat.pneumaticcraft.ThermostatHeatCompat", event);
        }
    }

    /**
     * Keep optional Mekanism classes out of this always-loaded registry class.  In particular, the
     * JVM must not resolve AppMek's capability types on a server that does not install AppMek.
     */
    private static void invokeOptionalCapabilityLoader(String className, RegisterCapabilitiesEvent event) {
        try {
            Class<?> loader = Class.forName(className, true, ModBlockEntities.class.getClassLoader());
            loader.getMethod("registerCapabilities", RegisterCapabilitiesEvent.class).invoke(null, event);
        } catch (ReflectiveOperationException | LinkageError exception) {
            UselessMod.LOGGER.error("Failed to register optional capabilities from {}; Cause: {}",
                    className, AdapterGuards.describe(exception));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OreGeneratorBlockEntity>> ORE_GENERATOR =
            BLOCK_ENTITY_TYPES.register("ore_generator",
                                        () -> BlockEntityTypes.create(OreGeneratorBlockEntity::new,
                                                                         ModBlocks.ORE_GENERATOR_BLOCK.get()
                                        )
            );


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedAlloyFurnaceBlockEntity>> ADVANCED_ALLOY_FURNACE =
            BLOCK_ENTITY_TYPES.register("advanced_alloy_furnace",
                                        () -> BlockEntityTypes.create(AdvancedAlloyFurnaceBlockEntity::new,
                                                                         ModBlocks.ADVANCED_ALLOY_FURNACE_BLOCK.get()
                                        )
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockAlloyFurnaceCoreBlockEntity>> MULTIBLOCK_ALLOY_FURNACE_CORE =
            BLOCK_ENTITY_TYPES.register("multiblock_alloy_furnace_core",
                    () -> BlockEntityTypes.create(MultiblockAlloyFurnaceCoreBlockEntity::new,
                            ModBlocks.MULTIBLOCK_ALLOY_FURNACE_CORE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MePatternAssemblyBlockEntity>> ME_PATTERN_ASSEMBLY =
            BLOCK_ENTITY_TYPES.register("me_pattern_assembly",
                    () -> BlockEntityTypes.create(MePatternAssemblyBlockEntity::new,
                            ModBlocks.ME_PATTERN_ASSEMBLY.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OmniversalMoldHubBlockEntity>> OMNIVERSAL_MOLD_HUB =
            BLOCK_ENTITY_TYPES.register("omniversal_mold_hub",
                    () -> BlockEntityTypes.create(OmniversalMoldHubBlockEntity::new,
                            ModBlocks.OMNIVERSAL_MOLD_HUB.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PassiveCraftingHatchBlockEntity>> PASSIVE_CRAFTING_HATCH =
            BLOCK_ENTITY_TYPES.register("passive_crafting_hatch",
                    () -> BlockEntityTypes.create(PassiveCraftingHatchBlockEntity::new,
                            ModBlocks.PASSIVE_CRAFTING_HATCH.get()));

    /**
     * 「温度调节器」方块的恒温源状态。
     */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThermostatBlockEntity>> TEMPERATURE_REGULATOR =
            BLOCK_ENTITY_TYPES.register("temperature_regulator",
                    () -> BlockEntityTypes.create(ThermostatBlockEntity::new,
                            ModBlocks.TEMPERATURE_REGULATOR.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreatorDollBlockEntity>> CREATOR_DOLL =
            BLOCK_ENTITY_TYPES.register("creator_doll",
                    () -> BlockEntityTypes.create(CreatorDollBlockEntity::new,
                            ModBlocks.CREATOR_DOLL_BLOCK.get()));

}
