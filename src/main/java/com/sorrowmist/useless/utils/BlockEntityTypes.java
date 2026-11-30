package com.sorrowmist.useless.utils;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * 26.1.2 删除了 {@code BlockEntityType.Builder}，构造器改为直接可用的私有构造，
 * 这里提供等价的工厂以替代原来的 {@code Builder.of(...).build(null)} 链式写法。
 */
public final class BlockEntityTypes {

    private BlockEntityTypes() {
    }

    @SafeVarargs
    public static <T extends BlockEntity> BlockEntityType<T> create(
            BlockEntityType.BlockEntitySupplier<? extends T> supplier, Block... blocks) {
        return new BlockEntityType<>(supplier, Set.of(blocks));
    }

    @Nullable
    public static <T extends BlockEntity> BlockEntityType<T> createOrNull(
            BlockEntityType.BlockEntitySupplier<? extends T> supplier, Block... blocks) {
        return create(supplier, blocks);
    }
}
