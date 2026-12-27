package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.sololeveling.Spells;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.spell_engine.internals.SpellExecution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Spell Engine's one blow for every spell: a damage source says only the school, so here Spells is told which spell it is. */
@Pseudo
@Mixin(targets = "net.spell_engine.internals.impact.SpellImpacts", remap = false)
public abstract class SpellImpactsMixin {
   @WrapOperation(method = "performImpact", remap = false,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", remap = false))
   private static boolean sololeveling$strike(Entity target, DamageSource source, float amount, Operation<Boolean> hurt,
      @Local(argsOnly = true) LivingEntity caster, @Local(argsOnly = true) Holder<?> spell, @Local(argsOnly = true) SpellExecution.ImpactContext context) {
      return Spells.strike(target, source, amount, hurt, caster, spell, context.effectiveCasterId() != 0);
   }

   /** And its one heal. */
   @WrapOperation(method = "performImpact", remap = false,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;heal(F)V", remap = false))
   private static void sololeveling$heal(LivingEntity target, float amount, Operation<Void> heal, @Local(argsOnly = true) LivingEntity caster,
      @Local(argsOnly = true) Holder<?> spell) {
      Spells.heal(target, amount, heal, caster, spell);
   }
}
