package com.sorrowmist.useless.world.dimension;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.sorrowmist.useless.utils.NbtSavedData;
import net.minecraft.server.MinecraftServer;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class UselessDimensionConfigSavedData extends SavedData {
    private static final String FILE_ID = "useless_mod_dimension_generation";
    private static final String DIMENSIONS_TAG = "dimensions";
    private static final SavedDataType<UselessDimensionConfigSavedData> TYPE = new SavedDataType<>(
            Identifier.parse(FILE_ID),
            level -> new UselessDimensionConfigSavedData(),
            level -> NbtSavedData.codec(level.registryAccess(),
                    UselessDimensionConfigSavedData::load, UselessDimensionConfigSavedData::save));

    private final Map<Identifier, DimensionGenerationConfig> configurations = new HashMap<>();

    UselessDimensionConfigSavedData() {
    }

    public static UselessDimensionConfigSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public Optional<DimensionGenerationConfig> get(ResourceKey<Level> dimension) {
        return Optional.ofNullable(configurations.get(dimension.identifier()));
    }

    public boolean isConfigured(ResourceKey<Level> dimension) {
        return configurations.containsKey(dimension.identifier());
    }

    public DimensionGenerationConfig putIfAbsent(
            ResourceKey<Level> dimension, DimensionGenerationConfig config) {
        DimensionGenerationConfig existing = configurations.get(dimension.identifier());
        if (existing != null) return existing;
        DimensionGenerationConfig normalized = normalizeAndValidate(config);
        configurations.put(dimension.identifier(), normalized);
        setDirty();
        return normalized;
    }

    public DimensionGenerationConfig put(
            ResourceKey<Level> dimension, DimensionGenerationConfig config) {
        DimensionGenerationConfig normalized = normalizeAndValidate(config);
        configurations.put(dimension.identifier(), normalized);
        setDirty();
        return normalized;
    }

    private static DimensionGenerationConfig normalizeAndValidate(DimensionGenerationConfig config) {
        DimensionGenerationConfig normalized = config.normalized();
        if (!normalized.hasAllowedBlockIds()) {
            throw new IllegalArgumentException("Useless Dimension configuration contains a blocked block");
        }
        return normalized;
    }

    private static CompoundTag save(UselessDimensionConfigSavedData data, HolderLookup.Provider registries) {
        return data.save(new CompoundTag(), registries);
    }

    private CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag dimensions = new CompoundTag();
        configurations.forEach((id, config) -> dimensions.put(id.toString(), config.save(new CompoundTag())));
        tag.put(DIMENSIONS_TAG, dimensions);
        return tag;
    }

    static UselessDimensionConfigSavedData load(
            CompoundTag tag, HolderLookup.Provider registries) {
        UselessDimensionConfigSavedData data = new UselessDimensionConfigSavedData();
        if (!tag.contains(DIMENSIONS_TAG)) return data;

        CompoundTag dimensions = tag.getCompoundOrEmpty(DIMENSIONS_TAG);
        for (String key : dimensions.keySet()) {
            Identifier id = Identifier.tryParse(key);
            if (id != null) {
                data.configurations.put(id, DimensionGenerationConfig.load(dimensions.getCompoundOrEmpty(key)));
            }
        }
        return data;
    }
}
