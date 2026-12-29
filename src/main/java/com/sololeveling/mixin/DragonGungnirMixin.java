package com.sololeveling.mixin;

import com.sololeveling.Dragons;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Atroxiia's stab is plain magic to the game: here Dragons is told whose it is. */
@Pseudo
@Mixin(targets = "com.leon.saintsdragons.server.entity.ability.abilities.atroxiia.AtroxiiaGungnirStabAbility", remap = false)
public abstract class DragonGungnirMixin {
   @Inject(method = "damageTargets", at = @At("HEAD"), remap = false, require = 0)
   private void sololeveling$from(@Coerce LivingEntity dragon, CallbackInfo info) {
      Dragons.striking(dragon);
   }

   @Inject(method = "damageTargets", at = @At("RETURN"), remap = false, require = 0)
   private void sololeveling$over(@Coerce LivingEntity dragon, CallbackInfo info) {
      Dragons.struck(dragon);
   }
}
