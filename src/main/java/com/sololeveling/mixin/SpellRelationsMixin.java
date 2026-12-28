package com.sololeveling.mixin;

import com.sololeveling.FriendlyFire;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.spell_engine.internals.target.SpellTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Spell Engine lets a spell aimed straight at a player harm them, and its fire names nobody ({@link FriendlyFire} cannot see it).
 * Here a harmful spell passes over members of the caster's party; healing and other help still reach them.
 */
@Pseudo
@Mixin(targets = "net.spell_engine.internals.target.EntityRelations", remap = false)
public abstract class SpellRelationsMixin {
   @Inject(method = "actionAllowed", at = @At("HEAD"), cancellable = true, remap = false)
   private static void sololeveling$party(SpellTarget.FocusMode focus, SpellTarget.Intent intent, LivingEntity caster, Entity target,
      CallbackInfoReturnable<Boolean> info) {
      if (intent == SpellTarget.Intent.HARMFUL && FriendlyFire.friendly(caster, target)) {
         info.setReturnValue(false);
      }
   }
}
