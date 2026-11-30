package com.sorrowmist.useless.utils.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.FluidResourceHandlerItemAdapter;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

/**
 * 26.1.2 的方块能力统一走 {@code ResourceHandler}，本模组内部仍用旧的 {@code I*Handler} 接口。
 * 这里集中做两个方向的转换，避免调用点各写一遍转型。
 */
public final class CapabilityCompat {

    private CapabilityCompat() {
    }

    @Nullable
    public static IItemHandler itemHandler(Level level, BlockPos pos, @Nullable Direction side) {
        ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, side);
        return handler == null ? null : IItemHandler.of(handler);
    }

    @Nullable
    public static IFluidHandler fluidHandler(Level level, BlockPos pos, @Nullable Direction side) {
        ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, pos, side);
        return handler == null ? null : IFluidHandler.of(handler);
    }

    @Nullable
    public static IEnergyStorage energyStorage(Level level, BlockPos pos, @Nullable Direction side) {
        EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, pos, side);
        return handler == null ? null : IEnergyStorage.of(handler);
    }

    public static ResourceHandler<ItemResource> itemResource(IItemHandler handler) {
        return new ItemHandlerResourceAdapter(handler);
    }

    public static ResourceHandler<FluidResource> fluidResource(IFluidHandler handler) {
        return new FluidHandlerResourceAdapter(handler);
    }

    /** 物品自带的流体能力；第二个参数是物品访问句柄，写回只对玩家交互 / 光标等可变访问生效。 */
    @Nullable
    public static IFluidHandlerItem fluidItemHandler(ItemAccess access) {
        ResourceHandler<FluidResource> handler = access.getCapability(Capabilities.Fluid.ITEM);
        return handler == null ? null : new FluidResourceHandlerItemAdapter(handler, access);
    }

    /** 只读查询用：以物品快照为上下文取流体容器。 */
    @Nullable
    public static IFluidHandlerItem fluidItemHandler(ItemStack stack) {
        return stack.isEmpty() ? null : fluidItemHandler(ItemAccess.forStack(stack));
    }
}
