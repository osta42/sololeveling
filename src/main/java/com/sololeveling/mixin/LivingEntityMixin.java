package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.sololeveling.Limitless;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Protection enchantments stop at most 70% of a blow for a hunter: see {@link Limitless#protection}. Creatures keep the game's 80%. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   @WrapOperation(method = "getDamageAfterMagicAbsorb", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterMagicAbsorb(FF)F"))
   private float sololeveling$protection(float damage, float points, Operation<Float> original, @Local(argsOnly = true) DamageSource source) {
      return original.call(damage, (Object)this instanceof Player ? Limitless.protection(points, source) : points);
   }
}
