package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Shows the price of 40 levels and more, where the game would say "Too Expensive!". */
@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {
   private AnvilScreenMixin(AnvilMenu menu, Inventory inventory, Component title, ResourceLocation picture) {
      super(menu, inventory, title, picture);
   }

   @ModifyExpressionValue(method = "renderLabels", at = @At(value = "CONSTANT", args = "intValue=40"))
   private int sololeveling$showPrice(int limit) {
      return this.menu.getSlot(AnvilMenu.RESULT_SLOT).hasItem() ? Integer.MAX_VALUE : limit;
   }
}
