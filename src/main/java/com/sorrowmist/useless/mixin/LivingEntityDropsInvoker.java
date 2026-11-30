package com.sorrowmist.useless.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** {@code dropAllDeathLoot} 是 protected：强制击杀要按原版语义结算掉落，只能经注入器调用。 */
@Mixin(LivingEntity.class)
public interface LivingEntityDropsInvoker {
    @Invoker("dropAllDeathLoot")
    void uselessMod$dropAllDeathLoot(ServerLevel level, DamageSource source);
}
