package com.sorrowmist.useless.utils.capability;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 把 {@link IItemHandler} 投影成 26.1.2 的 {@link ResourceHandler}。
 * <p>
 * 26.1.2 的方块能力只接受 {@code ResourceHandler}，而本模组内部仍以 {@code IItemHandler} 表达槽位，
 * 这里做单向适配；事务上下文只用于深度判断，不参与回滚。
 */
public final class ItemHandlerResourceAdapter implements ResourceHandler<ItemResource> {

    private final IItemHandler handler;

    public ItemHandlerResourceAdapter(IItemHandler handler) {
        this.handler = handler;
    }

    @Override
    public int size() {
        return handler.getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(handler.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return handler.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return handler.getSlotLimit(index);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return !resource.isEmpty() && handler.isItemValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || resource.isEmpty()) {
            return 0;
        }
        ItemStack remainder = handler.insertItem(index, resource.toStack(amount), true);
        int accepted = amount - remainder.getCount();
        if (accepted <= 0) {
            return 0;
        }
        handler.insertItem(index, resource.toStack(accepted), false);
        return accepted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (amount <= 0 || resource.isEmpty()) {
            return 0;
        }
        ItemStack simulated = handler.extractItem(index, amount, true);
        if (simulated.isEmpty() || !resource.matches(simulated)) {
            return 0;
        }
        int taken = simulated.getCount();
        handler.extractItem(index, taken, false);
        return taken;
    }
}
