package com.sorrowmist.useless.utils.capability;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 把 {@link IFluidHandler} 投影成 26.1.2 的 {@link ResourceHandler}。
 * <p>
 * 26.1.2 的方块能力只接受 {@code ResourceHandler}，而本模组内部仍以 {@code IFluidHandler} 表达罐位，
 * 这里做单向适配；事务上下文只用于深度判断，不参与回滚。
 */
public final class FluidHandlerResourceAdapter implements ResourceHandler<FluidResource> {

    private final IFluidHandler handler;

    public FluidHandlerResourceAdapter(IFluidHandler handler) {
        this.handler = handler;
    }

    @Override
    public int size() {
        return handler.getTanks();
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(handler.getFluidInTank(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return handler.getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return handler.getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return !resource.isEmpty() && handler.isFluidValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || resource.isEmpty()) {
            return 0;
        }
        FluidStack stack = resource.toStack(amount);
        int accepted = handler.fill(stack, IFluidHandler.FluidAction.SIMULATE);
        if (accepted <= 0) {
            return 0;
        }
        return handler.fill(stack.copyWithAmount(accepted), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || resource.isEmpty()) {
            return 0;
        }
        FluidStack simulated = handler.drain(resource.toStack(amount), IFluidHandler.FluidAction.SIMULATE);
        if (simulated.isEmpty()) {
            return 0;
        }
        FluidStack drained = handler.drain(simulated, IFluidHandler.FluidAction.EXECUTE);
        return drained.getAmount();
    }
}
