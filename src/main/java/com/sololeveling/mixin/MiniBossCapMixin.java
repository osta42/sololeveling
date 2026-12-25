package com.sololeveling.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Legendary Monsters' mini-bosses (the Withered Abomination among them; its full bosses: BossCapMixin) take no more than a set
 * amount from one blow, and its settings allow no more than 1,000. The owner wants no limit on a blow (2026-12-24); what a
 * second of blows may take is CitadelSpoils.A_SECOND.
 */
@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedMiniBoss", remap = false)
public class MiniBossCapMixin {
   @Inject(method = "damageCap()D", at = @At("HEAD"), cancellable = true, remap = false)
   private void sololeveling$noLimitOnABlow(CallbackInfoReturnable<Double> info) {
      info.setReturnValue((double)Float.MAX_VALUE);
   }
}
