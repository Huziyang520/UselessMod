package com.sorrowmist.useless.utils.capability;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 把 {@link IEnergyStorage} 投影成 26.1.2 的 {@link EnergyHandler}。
 * 用于方块能力注册；事务上下文只用于深度判断，不参与回滚。
 */
public final class EnergyStorageHandlerAdapter implements EnergyHandler {

    private final IEnergyStorage storage;

    public EnergyStorageHandlerAdapter(IEnergyStorage storage) {
        this.storage = storage;
    }

    @Override
    public long getAmountAsLong() {
        return storage.getEnergyStored();
    }

    @Override
    public long getCapacityAsLong() {
        return storage.getMaxEnergyStored();
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        return amount <= 0 ? 0 : storage.receiveEnergy(amount, false);
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        return amount <= 0 ? 0 : storage.extractEnergy(amount, false);
    }
}
