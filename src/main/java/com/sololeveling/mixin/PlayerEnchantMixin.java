package com.sololeveling.mixin;

import com.sololeveling.Limitless;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Strong offers of the enchanting table take more levels: see {@link Limitless#price}. */
@Mixin(Player.class)
public abstract class PlayerEnchantMixin {
   @ModifyVariable(method = "onEnchantmentPerformed", at = @At("HEAD"), argsOnly = true)
   private int sololeveling$price(int option) {
      return ((Player)(Object)this).containerMenu instanceof EnchantmentMenu table && option >= 1 && option <= table.costs.length
         ? Limitless.price(option, table.costs[option - 1]) : option;
   }
}
