package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Legendary Monsters' full bosses (the Possessed Paladin, the Cloud Golem, the Obliterator) are another class than its
 * mini-bosses (MiniBossCapMixin) with limits of their own: 21, 18 and 20 from one blow, and half of that for blows in
 * quick succession. No limit on a blow and no halving (owner, 2026-12-24: "remove the damage limit but keep a damage per
 * second limit"); a second of blows takes CitadelSpoils.A_SECOND.
 *
 * <p>They also keep their health in a way of their own: a blow was counted (addDamage, with the same limit once more) while it
 * was still coming in, before the hunter's gear, passives and CitadelSpoils' limit a second had their say, and what the game
 * took off at the end was thrown away by setHealth. So they lost 22 to 33 a second whatever hit them, though the damage event
 * said 1,290 (T23). While a blow is being dealt they now lose what the game takes off at its end, like any other creature.
 */
@Pseudo
@Mixin(targets = "net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedBoss", remap = false)
public abstract class BossCapMixin {
   @Shadow(remap = false)
   float totalDamageTaken;

   /** How many blows are being dealt right now: more than one if a blow sets off another. */
   @Unique
   private int sololeveling$blows;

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

   @WrapMethod(method = "hurt", remap = false)
   private boolean sololeveling$blow(DamageSource source, float amount, Operation<Boolean> original) {
      this.sololeveling$blows++;
      try {
         return original.call(source, amount);
      } finally {
         this.sololeveling$blows--;
      }
   }

   /** Not while the blow is still coming in: setHealth counts it at its end. */
   @Inject(method = "addDamage", at = @At("HEAD"), cancellable = true, remap = false)
   private void sololeveling$notYet(float amount, DamageSource source, CallbackInfo info) {
      if (this.sololeveling$blows > 0) {
         info.cancel();
      }
   }

   @Inject(method = "setHealth", at = @At("HEAD"), remap = false)
   private void sololeveling$count(float health, CallbackInfo info) {
      LivingEntity self = (LivingEntity)(Object)this;
      if (this.sololeveling$blows > 0 && !self.level().isClientSide()) {
         this.totalDamageTaken = Mth.clamp(self.getMaxHealth() - health, 0.0F, self.getMaxHealth());
      }
   }

   /** setHealth passes a value on only in a boss's first tick; during a blow it must too, or the players' games never see him die. */
   @ModifyExpressionValue(method = "setHealth", remap = false,
      at = @At(value = "FIELD", target = "Lnet/miauczel/legendary_monsters/entity/AnimatedMonster/OriginClasses/IAnimatedBoss;tickCount:I", remap = false))
   private int sololeveling$passOn(int ticks) {
      return this.sololeveling$blows > 0 ? 0 : ticks;
   }

   @ModifyExpressionValue(method = "setHealth", remap = false,
      at = @At(value = "INVOKE", target = "Lnet/miauczel/legendary_monsters/entity/AnimatedMonster/OriginClasses/IAnimatedBoss;getMaxHealth()F", remap = false))
   private float sololeveling$healthNow(float max) {
      return this.sololeveling$blows > 0 ? max - this.totalDamageTaken : max;
   }
}
