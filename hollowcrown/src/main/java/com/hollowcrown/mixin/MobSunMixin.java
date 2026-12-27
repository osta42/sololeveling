package com.hollowcrown.mixin;

import com.hollowcrown.WasteDaylight;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The undead who guard the Greywaste and the valley do not burn by day: the game's own rule, which most mods' undead follow too. */
@Mixin(Mob.class)
abstract class MobSunMixin {
   @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$noSun(CallbackInfoReturnable<Boolean> info) {
      if (WasteDaylight.proof((Mob) (Object) this) || com.hollowcrown.Vale.proof((Mob) (Object) this)) {
         info.setReturnValue(false);
      }
   }
}
