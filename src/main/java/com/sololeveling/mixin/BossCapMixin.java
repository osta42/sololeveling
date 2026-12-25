package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Legendary Monsters' full bosses (the Possessed Paladin, the Cloud Golem, the Obliterator) are another class than its
 * mini-bosses (MiniBossCapMixin) with limits of their own: 21, 18 and 20 from one blow, and half of that for blows in
 * quick succession. Found in T18: 1,200 blows for the Paladin. No limit on a blow and no halving (owner, 2026-12-24:
 * "remove the damage limit but keep a damage per second limit"); a second of blows takes CitadelSpoils.A_SECOND.
 */
@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedBoss", remap = false)
public class BossCapMixin {
   @ModifyExpressionValue(method = "hurt", remap = false,
      at = @At(value = "INVOKE", target = "Lnet/miauczel/legendary_monsters/entity/AnimatedMonster/OriginClasses/IAnimatedBoss;damageCap()D", remap = false))
   private double sololeveling$noLimitOnABlow(double cap) {
      return Float.MAX_VALUE;
   }

   @ModifyExpressionValue(method = "hurt", remap = false,
      at = @At(value = "INVOKE", target = "Lnet/miauczel/legendary_monsters/entity/AnimatedMonster/OriginClasses/IAnimatedBoss;reducedDamage()Z", remap = false))
   private boolean sololeveling$noHalving(boolean halved) {
      return false;
   }
}
