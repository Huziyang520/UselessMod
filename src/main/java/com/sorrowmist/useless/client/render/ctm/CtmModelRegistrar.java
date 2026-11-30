package com.sorrowmist.useless.client.render.ctm;

import com.sorrowmist.useless.UselessMod;
import com.sorrowmist.useless.content.blocks.GlowPlasticBlock;
import com.sorrowmist.useless.content.blocks.multiblock.UselessCoilBlock;
import com.sorrowmist.useless.init.ModBlocks;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.Map;
import java.util.function.Function;

/**
 * 26.1.2 的模型替换改为按 {@link BlockState} 索引 {@link BlockStateModel}，
 * 贴图获取器也改用 {@link Identifier} 入参。
 */
public final class CtmModelRegistrar {
    private static final String FURNACE_TEXTURE_ROOT = "block/multiblock_alloy_furnace/";
    private static final String COIL_TEXTURE_ROOT = FURNACE_TEXTURE_ROOT + "coils/";
    private static final String PLASTIC_TEXTURE = "block/plastic_glow_block";
    private static final String PLASTIC_CTM_TEXTURE = "block/plastic_glow_block_ctm";

    private CtmModelRegistrar() {
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Function<Identifier, TextureAtlasSprite> textureGetter = event.getTextureGetter();
        Map<BlockState, BlockStateModel> models = event.getBakingResult().blockStateModels();

        TextureAtlasSprite furnaceBase = sprite(textureGetter, FURNACE_TEXTURE_ROOT + "furnace_casing");
        TextureAtlasSprite furnaceCtm = sprite(textureGetter, FURNACE_TEXTURE_ROOT + "furnace_casing_ctm");
        TextureAtlasSprite uselessCoilActive = sprite(textureGetter, COIL_TEXTURE_ROOT + "useless_coil_active");
        TextureAtlasSprite uselessCoilActiveCtm = sprite(textureGetter, COIL_TEXTURE_ROOT + "useless_coil_active_ctm");
        TextureAtlasSprite usefulCoilActive = sprite(textureGetter, COIL_TEXTURE_ROOT + "useful_coil_active");
        TextureAtlasSprite usefulCoilActiveCtm = sprite(textureGetter, COIL_TEXTURE_ROOT + "useful_coil_active_ctm");

        wrapBlock(models, ModBlocks.MULTIBLOCK_ALLOY_FURNACE_CORE.get(), furnaceBase, furnaceCtm);
        wrapBlock(models, ModBlocks.OMNIVERSAL_FURNACE_CASING.get(), furnaceBase, furnaceCtm);
        wrapBlock(models, ModBlocks.ME_PATTERN_ASSEMBLY.get(), furnaceBase, furnaceCtm);
        wrapBlock(models, ModBlocks.OMNIVERSAL_MOLD_HUB.get(), furnaceBase, furnaceCtm);
        wrapBlock(models, ModBlocks.PASSIVE_CRAFTING_HATCH.get(), furnaceBase, furnaceCtm);

        ModBlocks.USELESS_COILS.forEach((tier, holder) -> {
            String name = UselessCoilBlock.registryName(tier);
            boolean useful = tier == UselessCoilBlock.USEFUL_TIER;
            wrapBlock(models, holder.get(),
                    sprite(textureGetter, COIL_TEXTURE_ROOT + name),
                    sprite(textureGetter, COIL_TEXTURE_ROOT + name + "_ctm"),
                    useful ? usefulCoilActive : uselessCoilActive,
                    useful ? usefulCoilActiveCtm : uselessCoilActiveCtm);
        });

        TextureAtlasSprite plasticBase = sprite(textureGetter, PLASTIC_TEXTURE);
        TextureAtlasSprite plasticCtm = sprite(textureGetter, PLASTIC_CTM_TEXTURE);
        GlowPlasticBlock.PLASTIC_CTM_BLOCKS.values().forEach(block ->
                wrapBlock(models, block.get(), plasticBase, plasticCtm));
        GlowPlasticBlock.GLOW_PLASTIC_CTM_BLOCKS.values().forEach(block ->
                wrapBlock(models, block.get(), plasticBase, plasticCtm));
    }

    private static TextureAtlasSprite sprite(
            Function<Identifier, TextureAtlasSprite> textureGetter, String path) {
        return textureGetter.apply(Identifier.fromNamespaceAndPath(UselessMod.MODID, path));
    }

    private static void wrapBlock(Map<BlockState, BlockStateModel> models, Block block,
                                  TextureAtlasSprite baseSprite, TextureAtlasSprite ctmSprite) {
        wrapBlock(models, block, baseSprite, ctmSprite, null, null);
    }

    private static void wrapBlock(Map<BlockState, BlockStateModel> models, Block block,
                                  TextureAtlasSprite baseSprite, TextureAtlasSprite ctmSprite,
                                  TextureAtlasSprite overlayBaseSprite,
                                  TextureAtlasSprite overlayCtmSprite) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            models.computeIfPresent(state, (ignored, model) ->
                    model instanceof CtmBlockStateModel
                            ? model
                            : new CtmBlockStateModel(model, baseSprite, ctmSprite,
                                    overlayBaseSprite, overlayCtmSprite));
        }
    }
}
