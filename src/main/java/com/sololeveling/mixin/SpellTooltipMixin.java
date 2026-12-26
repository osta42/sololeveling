package com.sololeveling.mixin;

import com.sololeveling.Spells;
import java.util.ArrayList;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A spell's details name its mana where they named its rune stones. */
@Pseudo
@Mixin(targets = "net.spell_engine.client.gui.SpellTooltip", remap = false)
public abstract class SpellTooltipMixin {
   @Inject(method = "addSpellDetails", at = @At("TAIL"), remap = false)
   private static void sololeveling$mana(Holder<?> spell, Player player, ItemStack stack, int indent, ArrayList<Component> lines, CallbackInfo info) {
      int cost = player == null ? 0 : spell.unwrapKey().map(key -> Spells.mana(player, key.location())).orElse(0);
      if (cost > 0) {
         lines.add(Component.literal(" ".repeat(Math.max(0, indent))).append(Component.translatable("spell.solo_leveling.mana", cost).withColor(0x8CB8FF)));
      }
   }
}
