package com.sorrowmist.useless.client.color;

import com.sorrowmist.useless.content.blocks.TemperatureRegulatorBlock;
import com.sorrowmist.useless.utils.TemperatureColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 温度调节器的内板染色。
 * <p>
 * 只能读 {@link BlockState}：区块网格在 {@code RenderChunkRegion} 上烘焙，那里取不到方块实体。
 * 温度已由方块实体量化成档位写进状态。
 */
public record TemperatureBlockTintSource() implements BlockTintSource {

    @Override
    public int color(BlockState state) {
        if (!state.getValue(TemperatureRegulatorBlock.ENABLED)) {
            return 0xFFFFFFFF;
        }
        long kelvin = TemperatureRegulatorBlock.temperatureForLevel(
                state.getValue(TemperatureRegulatorBlock.TEMPERATURE_LEVEL));
        return TemperatureColors.forTemperature(kelvin);
    }
}
