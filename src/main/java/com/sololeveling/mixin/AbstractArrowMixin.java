package com.sololeveling.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.sololeveling.Archery;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Power counts on a hunter's full draw again, and only once on any other shot: see Archery. */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
   @ModifyArg(method = "onHitEntity", index = 1,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
   private float sololeveling$enchantedOnce(float amount, @Local(ordinal = 0) double enchanted) {
      return Archery.blow((AbstractArrow)(Object)this, amount, enchanted);
   }
}
