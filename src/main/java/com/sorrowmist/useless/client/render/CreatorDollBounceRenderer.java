package com.sorrowmist.useless.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sorrowmist.useless.content.blockentities.CreatorDollBlockEntity;
import com.sorrowmist.useless.content.blocks.CreatorDollBlock;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/** 使用当前方块模型绘制弹跳姿态，挤压变换参考 ExtendedAE Plus 提交 3832a827e859807a2fff3857c8719a097181804c。 */
public final class CreatorDollBounceRenderer
        implements BlockEntityRenderer<CreatorDollBlockEntity, CreatorDollBounceRenderer.State> {

    private final BlockModelResolver models;

    public CreatorDollBounceRenderer(BlockEntityRendererProvider.Context context) {
        this.models = context.blockModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CreatorDollBlockEntity doll, State state, float partialTick,
                                   Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(doll, state, partialTick, cameraPos, breakProgress);
        state.squash = doll.getBlockState().getValue(CreatorDollBlock.BOUNCING)
                ? doll.getSquash(partialTick) : 0;
        models.update(state.model, doll.getBlockState(), BlockDisplayContext.create());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5, 0.08F * state.squash, 0.5);
        pose.scale(1 + 0.18F * state.squash, 1 - 0.27F * state.squash, 1 + 0.12F * state.squash);
        pose.translate(-0.5, 0, -0.5);
        state.model.submit(pose, collector, state.lightCoords, 0, 0);
        pose.popPose();
    }

    /** 弹跳挤压量与方块模型，两者都在抽取阶段算好。 */
    public static final class State extends BlockEntityRenderState {
        public final BlockModelRenderState model = new BlockModelRenderState();
        public float squash;
    }
}
