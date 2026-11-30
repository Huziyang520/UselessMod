package com.sorrowmist.useless.utils.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;


public class DefaultMiningStrategy implements MiningStrategy {
    @Override
    public void handleBreak(PlayerInteractEvent.LeftClickBlock event, ItemStack hand, Player player) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        ServerLevel level = (ServerLevel) event.getLevel();
        BlockPos pos = event.getPos();

        if (MiningUtils.canMineBlock(state, hand, false)) {
            MiningUtils.processBlockBreak(level, pos, state, player, hand, false);
            event.setCanceled(true);
        }
    }
}
