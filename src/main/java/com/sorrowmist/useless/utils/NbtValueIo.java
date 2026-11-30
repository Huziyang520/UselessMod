package com.sorrowmist.useless.utils;

import com.sorrowmist.useless.utils.NbtValueIo;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 在 {@code CompoundTag} 与 26.1.2 的 {@code ValueInput/ValueOutput} 之间搭桥。
 * <p>
 * 存档接口改成 ValueIO 后，仍以 {@code CompoundTag} 表达中间结果的代码需要一个出入口；
 * 这里的转换不报告解析问题（{@link ProblemReporter#DISCARDING}），与旧代码的静默容错一致。
 */
public final class NbtValueIo {

    /** 26.1.2 删掉了 {@code ListTag.CODEC}，用通用的 NBT 编解码器收窄回来。 */
    public static final com.mojang.serialization.Codec<net.minecraft.nbt.ListTag> LIST_TAG =
            net.minecraft.util.ExtraCodecs.NBT.comapFlatMap(
                    tag -> tag instanceof net.minecraft.nbt.ListTag list
                            ? com.mojang.serialization.DataResult.success(list)
                            : com.mojang.serialization.DataResult.error(() -> "not a list tag"),
                    tag -> tag);

    private NbtValueIo() {
    }

    public static ValueOutput output(HolderLookup.Provider registries) {
        return TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
    }

    public static ValueInput input(HolderLookup.Provider registries, CompoundTag tag) {
        return TagValueInput.create(ProblemReporter.DISCARDING, registries, tag);
    }

    /** 从 ValueInput 取回原始标签；非标签来源（编码器路径）返回空标签。 */
    public static CompoundTag toTag(ValueInput input) {
        if (input instanceof TagValueInput tagInput) {
            return tagInput.input;
        }
        return new CompoundTag();
    }

    /** 把 {@code CompoundTag} 的全部键写进 ValueOutput。 */
    public static void writeAll(ValueOutput out, CompoundTag tag) {
        out.store(tag);
    }

    /** 用一个 ValueOutput 承载旧式「往 CompoundTag 里写」的调用，回读成标签。 */
    public static CompoundTag write(HolderLookup.Provider registries, java.util.function.Consumer<ValueOutput> writer) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        writer.accept(out);
        return out.buildResult();
    }

    /** 同上，但调用方没有注册表时用空上下文（只写不需要注册表的键）。 */
    public static CompoundTag write(java.util.function.Consumer<ValueOutput> writer) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING,
                net.minecraft.core.RegistryAccess.EMPTY);
        writer.accept(out);
        return out.buildResult();
    }

    /** 序列化一个 AE 通用堆叠为独立标签；返回空标签表示写不出。 */
    public static CompoundTag writeStack(HolderLookup.Provider registries, GenericStack stack) {
        if (stack == null) {
            return new CompoundTag();
        }
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        GenericStack.writeTag(out, stack);
        return out.buildResult();
    }

    public static GenericStack readStack(HolderLookup.Provider registries, CompoundTag tag) {
        return GenericStack.readTag(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
    }

    /** 读写流体堆叠；标签形式与旧存档一致（{@code FluidStack.CODEC} 的 NBT 表示）。 */
    public static CompoundTag writeFluid(HolderLookup.Provider registries, net.neoforged.neoforge.fluids.FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new CompoundTag();
        }
        return (CompoundTag) net.neoforged.neoforge.fluids.FluidStack.CODEC
                .encodeStart(net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE, registries), stack)
                .result().orElseGet(CompoundTag::new);
    }

    public static net.neoforged.neoforge.fluids.FluidStack readFluid(
            HolderLookup.Provider registries, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
        }
        return net.neoforged.neoforge.fluids.FluidStack.CODEC
                .parse(net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE, registries), tag)
                .result().orElse(net.neoforged.neoforge.fluids.FluidStack.EMPTY);
    }

    /** 序列化物品堆叠；空栈写成空标签，与旧存档的 {@code saveOptional} 一致。 */
    public static CompoundTag writeItem(HolderLookup.Provider registries, net.minecraft.world.item.ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new CompoundTag();
        }
        return (CompoundTag) net.minecraft.world.item.ItemStack.CODEC
                .encodeStart(net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE, registries), stack)
                .result().orElseGet(CompoundTag::new);
    }

    public static net.minecraft.world.item.ItemStack readItem(
            HolderLookup.Provider registries, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return net.minecraft.world.item.ItemStack.EMPTY;
        }
        return net.minecraft.world.item.ItemStack.CODEC
                .parse(net.minecraft.resources.RegistryOps.create(net.minecraft.nbt.NbtOps.INSTANCE, registries), tag)
                .result().orElse(net.minecraft.world.item.ItemStack.EMPTY);
    }

    /** 序列化一个 AE 键；返回空标签表示写不出。 */
    public static CompoundTag writeKey(HolderLookup.Provider registries, AEKey key) {
        if (key == null) {
            return new CompoundTag();
        }
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        key.toTagGeneric(out);
        return out.buildResult();
    }

    public static AEKey readKey(HolderLookup.Provider registries, CompoundTag tag) {
        return AEKey.fromTagGeneric(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
    }
}
