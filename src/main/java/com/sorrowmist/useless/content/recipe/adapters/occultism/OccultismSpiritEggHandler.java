package com.sorrowmist.useless.content.recipe.adapters.occultism;

import com.sorrowmist.useless.utils.NbtValueIo;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.klikli_dev.occultism.common.entity.job.SpiritJob;
import com.klikli_dev.occultism.common.entity.job.SpiritJobFactory;
import com.klikli_dev.occultism.registry.OccultismSpiritJobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TypedEntityData;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Runtime-only handling for the component-bearing Occultism job spirit eggs. */
public final class OccultismSpiritEggHandler {
    private OccultismSpiritEggHandler() {
    }

    public static InteractionResult trySpawn(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof SpawnEggItem egg)) {
            return InteractionResult.PASS;
        }
        CustomData marker = stack.get(DataComponents.CUSTOM_DATA);
        if (marker == null || !marker.copyTag().getBooleanOr(OccultismRitualRecipeAdapter.AUTO_TAME_MARKER, false)) {
            return InteractionResult.PASS;
        }
        if (event.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        Entity entity = egg.getType(stack).create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE);
        TypedEntityData<EntityType<?>> entityComponent = stack.get(DataComponents.ENTITY_DATA);
        if (entity == null) {
            return InteractionResult.FAIL;
        }

        CompoundTag jobData = new CompoundTag();
        if (entityComponent != null) {
            CompoundTag entityData = entityComponent.copyTagWithoutId();
            if (entityData.contains("spiritJob")) {
                jobData = entityData.getCompoundOrEmpty("spiritJob").copy();
                entityData.remove("spiritJob");
            }
            entity.load(NbtValueIo.input(serverLevel.registryAccess(), entityData));
        }
        if (entity instanceof TamableAnimal tamable) {
            tamable.tame(event.getEntity());
        }

        BlockPos pos = event.getPos();
        Direction face = event.getFace() == null ? Direction.UP : event.getFace();
        if (!event.getLevel().getBlockState(pos).getCollisionShape(event.getLevel(), pos).isEmpty()) {
            pos = pos.relative(face);
        }
        entity.snapTo(pos.getX() + 0.5D, pos.getY() + 0.0D, pos.getZ() + 0.5D,
                event.getEntity().getYRot(), 0.0F);

        if (entity instanceof SpiritEntity spirit) {
            restoreSpiritJob(spirit, jobData);
            spirit.init();
        }

        if (!event.getLevel().addFreshEntity(entity)) {
            return InteractionResult.FAIL;
        }
        if (!event.getEntity().getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    private static void restoreSpiritJob(SpiritEntity spirit, CompoundTag jobData) {
        String factoryIdValue = jobData.getStringOr("factoryId", "");
        if (factoryIdValue.isEmpty()) {
            return;
        }

        SpiritJobFactory factory = OccultismSpiritJobs.REGISTRY.getValue(Identifier.parse(factoryIdValue));
        if (factory == null) {
            return;
        }

        SpiritJob job = factory.create(spirit);
        // A generated egg intentionally stores only factoryId. Recreating the job from
        // its factory preserves configured defaults such as TraderJob's operation count.
        // Full saved job state is still restored when additional fields are present.
        if (jobData.size() > 1) {
            job.readJobFromNBT(jobData, spirit.level().registryAccess());
        }
        spirit.setJob(job);
    }
}
