package com.sololeveling.mixin;

import com.sololeveling.Spells;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No mana, no cast. Asked last, once Spell Engine itself has nothing against it, so a spell that is not ready says so first. */
@Pseudo
@Mixin(targets = "net.spell_engine.internals.casting.SpellCasting", remap = false)
public abstract class SpellCastingMixin {
   @Inject(method = "attempt(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/resources/ResourceLocation;Z)Lnet/spell_engine/internals/casting/SpellCast$Attempt;",
      at = @At(value = "INVOKE", target = "Lnet/spell_engine/internals/casting/SpellCast$Attempt;success()Lnet/spell_engine/internals/casting/SpellCast$Attempt;", remap = false),
      cancellable = true, remap = false)
   private static void sololeveling$mana(Player player, ItemStack stack, ResourceLocation spell, boolean ammo, CallbackInfoReturnable<Object> info) {
      if (Spells.refused(player, spell)) {
         info.setReturnValue(Spells.noCast());
      } else if (player.level().isClientSide) {
         Spells.lastTried = spell.getPath();
      }
   }
}
