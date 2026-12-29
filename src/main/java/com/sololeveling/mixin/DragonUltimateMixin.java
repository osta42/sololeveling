package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.sololeveling.Dragons;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The ridden ultimate leaves Ignivorus at a set 50 health: the same share of its health once it has grown. */
@Pseudo
@Mixin(targets = "com.leon.saintsdragons.server.entity.ability.abilities.ignivorus.IgnivorusUltimateAbility", remap = false)
public abstract class DragonUltimateMixin {
   @Unique
   private double sololeveling$grown = 1.0;

   @Inject(method = "applyPenaltyHealth", at = @At("HEAD"), remap = false, require = 0)
   private void sololeveling$who(@Coerce LivingEntity dragon, CallbackInfo info) {
      this.sololeveling$grown = Dragons.grown(dragon);
   }

   @ModifyReturnValue(method = "resolvePenaltyHealth", at = @At("RETURN"), remap = false, require = 0)
   private float sololeveling$share(float health) {
      return (float)(health * this.sololeveling$grown);
   }
}
