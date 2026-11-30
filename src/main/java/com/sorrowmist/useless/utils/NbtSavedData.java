package com.sorrowmist.useless.utils;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import java.util.function.BiFunction;

/**
 * 26.1.2 的存档数据改由 {@code SavedDataType} 描述，编解码走 {@code Codec}。
 * 这里把「标签进、对象出」的旧写法包成 Codec，省得每个数据类各写一遍序列化骨架。
 */
public final class NbtSavedData {

    private NbtSavedData() {
    }

    /** 以 {@code CompoundTag} 为载体的 Codec；注册表在创建时固定，随存档级别取。 */
    public static <T> Codec<T> codec(HolderLookup.Provider registries,
                                     BiFunction<CompoundTag, HolderLookup.Provider, T> loader,
                                     BiFunction<T, HolderLookup.Provider, CompoundTag> saver) {
        return CompoundTag.CODEC.xmap(
                tag -> loader.apply(tag, registries),
                value -> saver.apply(value, registries));
    }
}
