package com.sorrowmist.useless.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sorrowmist.useless.content.entities.BeefTimeAccelerationEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Locale;

@OnlyIn(Dist.CLIENT)
public final class BeefTimeAccelerationRenderer
        extends EntityRenderer<BeefTimeAccelerationEntity, BeefTimeAccelerationRenderer.State> {

    private static final float TEXT_SCALE = 0.02F;

    public BeefTimeAccelerationRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BeefTimeAccelerationEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.speedText = String.format(Locale.ROOT, "x%.1f", (float) (1 << entity.getTickSpeed()));
        state.timeText = String.format(Locale.ROOT, "%.2fs", entity.getRemainingTime() / 20.0F);
        state.entityTarget = entity.isEntityTarget();
        state.blockGone = !entity.isEntityTarget()
                && entity.level().getBlockState(entity.getTargetPos()).isAir();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.blockGone) {
            return;
        }
        // 生物目标：载体悬在目标头顶，文字始终朝向摄像机（billboard）。
        if (state.entityTarget) {
            pose.pushPose();
            pose.mulPose(camera.orientation);
            pose.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
            submitLine(pose, collector, state.speedText, -0.28F, 0xFFFFFF, state.lightCoords);
            submitLine(pose, collector, state.timeText, 0.12F, 0xD0D0D0, state.lightCoords);
            pose.popPose();
            return;
        }
        // 方块目标：六个面各画一组，朝向随面固定。
        for (Direction face : Direction.values()) {
            pose.pushPose();
            moveToFace(pose, face);
            pose.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
            submitLine(pose, collector, state.speedText, -0.08F, 0xFFFFFF, state.lightCoords);
            submitLine(pose, collector, state.timeText, 0.12F, 0xD0D0D0, state.lightCoords);
            pose.popPose();
        }
    }

    private void submitLine(PoseStack pose, SubmitNodeCollector collector, String text,
                            float y, int color, int lightCoords) {
        if (text == null || text.isEmpty()) {
            return;
        }
        float x = -this.getFont().width(text) / 2.0F;
        collector.submitText(pose, x, y / TEXT_SCALE, Component.literal(text).getVisualOrderText(),
                false, Font.DisplayMode.NORMAL, lightCoords, color, 0, 0);
    }

    private static void moveToFace(PoseStack pose, Direction face) {
        switch (face) {
            case UP -> {
                pose.translate(0.0D, 0.506D, 0.0D);
                pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            }
            case DOWN -> {
                pose.translate(0.0D, -0.506D, 0.0D);
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            }
            case NORTH -> {
                pose.translate(0.0D, 0.0D, -0.506D);
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            }
            case SOUTH -> pose.translate(0.0D, 0.0D, 0.506D);
            case WEST -> {
                pose.translate(-0.506D, 0.0D, 0.0D);
                pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            }
            case EAST -> {
                pose.translate(0.506D, 0.0D, 0.0D);
                pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            }
        }
    }

    /** 加速进度文字，抽取阶段算好、提交阶段只画。 */
    public static final class State extends EntityRenderState {
        public String speedText = "";
        public String timeText = "";
        public boolean entityTarget;
        public boolean blockGone;
    }
}
