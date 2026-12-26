package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sololeveling.Spells;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Spells cost mana, not rune stones: one that asks for a rune is taken as asking for nothing. An archer's arrows still count. */
@Pseudo
@Mixin(targets = "net.spell_engine.internals.cost.Ammo", remap = false)
public abstract class SpellAmmoMixin {
   @WrapOperation(method = "ammoForSpell", at = @At(value = "INVOKE", target = "Ljava/lang/String;isEmpty()Z", ordinal = 0, remap = false), remap = false)
   private static boolean sololeveling$noRunes(String item, Operation<Boolean> empty) {
      return empty.call(item) || Spells.rune(item);
   }
}
