package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.sololeveling.Mage;
import com.sololeveling.MageNumbers;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Overchannel, on both sides: every spell comes at once, and a held one, which cannot, runs twice as fast for the same damage. */
@Pseudo
@Mixin(targets = "net.spell_engine.internals.SpellParameters", remap = false)
public abstract class SpellParametersMixin {
   @ModifyExpressionValue(method = "isInstantCast", at = @At(value = "INVOKE", target = "Lnet/spell_engine/api/effect/InstantCast;instantify", remap = false), remap = false)
   private static boolean sololeveling$instant(boolean instant, @Local(argsOnly = true) LivingEntity caster) {
      return instant || Mage.overchannelled(caster);
   }

   @ModifyExpressionValue(method = "getCastTimeDetails", at = @At(value = "INVOKE", target = "Lnet/spell_power/api/SpellPower;getHaste", remap = false), remap = false)
   private static float sololeveling$haste(float haste, @Local(argsOnly = true) LivingEntity caster) {
      return Mage.overchannelled(caster) ? haste * MageNumbers.OVERCHANNEL_HASTE : haste;
   }
}
