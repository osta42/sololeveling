package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.sololeveling.Spells;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A spell goes off. Reached once for a spell that is cast and once a tick for a held one, only when nothing refused it; not at
 * the end of a held one. Before: a cast begins or goes on. After: it is paid for, unless it had nothing to aim at.
 */
@Pseudo
@Mixin(targets = "net.spell_engine.internals.SpellExecution", remap = false)
public abstract class SpellExecutionMixin {
   private static final String DELIVER = "Lnet/spell_engine/internals/delivery/SpellDelivery;resolveAndDeliver";

   @Inject(method = "performSpell", at = @At(value = "INVOKE", target = DELIVER, remap = false), remap = false)
   private static void sololeveling$cast(CallbackInfo info, @Local(argsOnly = true) Player player, @Local(argsOnly = true) Holder<?> spell) {
      if (player instanceof ServerPlayer hunter) {
         Spells.cast(hunter, spell);
      }
   }

   @ModifyExpressionValue(method = "performSpell", at = @At(value = "INVOKE", target = DELIVER, remap = false), remap = false)
   private static boolean sololeveling$pay(boolean done, @Local(argsOnly = true) Player player, @Local(argsOnly = true) Holder<?> spell) {
      if (player instanceof ServerPlayer hunter) {
         Spells.pay(hunter, spell, done);
      }
      return done;
   }
}
