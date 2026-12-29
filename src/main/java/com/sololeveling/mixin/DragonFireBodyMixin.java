package com.sololeveling.mixin;

import com.sololeveling.Dragons;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cindervane's burning body names no attacker: here Dragons is told whose it is. */
@Pseudo
@Mixin(targets = "com.leon.saintsdragons.server.entity.ability.abilities.cindervane.CindervaneFireBodyAbility", remap = false)
public abstract class DragonFireBodyMixin {
   @Inject(method = "applyFireAura", at = @At("HEAD"), remap = false, require = 0)
   private void sololeveling$from(ServerLevel level, @Coerce LivingEntity dragon, CallbackInfo info) {
      Dragons.striking(dragon);
   }

   @Inject(method = "applyFireAura", at = @At("RETURN"), remap = false, require = 0)
   private void sololeveling$over(ServerLevel level, @Coerce LivingEntity dragon, CallbackInfo info) {
      Dragons.struck(dragon);
   }
}
