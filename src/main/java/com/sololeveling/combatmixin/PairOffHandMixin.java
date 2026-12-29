package com.sololeveling.combatmixin;

import com.sololeveling.DualGrip;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Better Combat says the off hand is empty beside a two-hander. This asks first (its mixin has priority 899), and shows the off hand of a pair. */
@Mixin(value = Player.class, priority = 500)
public abstract class PairOffHandMixin {
   @Shadow
   @Final
   Inventory inventory;

   @Inject(method = "getItemBySlot", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$pair(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
      if (slot == EquipmentSlot.OFFHAND) {
         ItemStack off = this.inventory.offhand.get(0);
         if (DualGrip.pair(this.inventory.getSelected(), off)) {
            cir.setReturnValue(off);
         }
      }
   }
}
