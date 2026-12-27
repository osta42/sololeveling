package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sololeveling.Spells;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A summoned caster that strikes with its fists (the Frost Elemental) does not go through Spell Engine's blow: here it is its Mage's spell. */
@Mixin(Mob.class)
public abstract class SummonBlowMixin {
   @WrapOperation(method = "doHurtTarget",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
   private boolean sololeveling$summoned(Entity target, DamageSource source, float amount, Operation<Boolean> hurt) {
      return Spells.fist((Mob)(Object)this, target, source, amount, hurt);
   }
}
