package com.sololeveling.mixin;

import com.sololeveling.client.DragonHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** A ridden dragon's health bar and gauges measure from the screen's lower edge: they are told a higher one, over the System's bars. */
@Pseudo
@Mixin(targets = {"com.leon.saintsdragons.client.ui.DragonRideHealthBar", "com.leon.saintsdragons.client.ui.RaevyxBeamMeterIndicator",
   "com.leon.saintsdragons.client.ui.VolitansBreathMeterIndicator", "com.leon.saintsdragons.client.ui.IgnivorusFireBreathMeterIndicator",
   "com.leon.saintsdragons.client.ui.FireballChargeIndicator"}, remap = false)
public abstract class DragonHudMixin {
   @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1, remap = false, require = 0)
   private int solo_leveling$foot(int height) {
      return DragonHud.foot(height);
   }
}
