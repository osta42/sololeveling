package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sololeveling.Limitless;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Anvils combine past the game's maximum level, up to ours, and are never "Too Expensive": see {@link Limitless}. */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
   private AnvilMenuMixin(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access) {
      super(type, id, inventory, access);
   }

   @WrapOperation(method = "createResult", require = 2,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;getMaxLevel()I"))
   private int sololeveling$ourLimit(Enchantment enchantment, Operation<Integer> original) {
      return Math.max(original.call(enchantment), Limitless.cap(enchantment, this.player, this.inputSlots.getItem(0), this.inputSlots.getItem(1)));
   }

   /** The last 40 of the method is the "Too Expensive" one. A stack stays barred: one book would enchant all of it. */
   @ModifyExpressionValue(method = "createResult", at = @At(value = "CONSTANT", args = "intValue=40", ordinal = 2))
   private int sololeveling$neverTooExpensive(int limit) {
      return this.inputSlots.getItem(0).getCount() > 1 ? limit : Integer.MAX_VALUE;
   }

   @ModifyExpressionValue(method = "createResult", at = {
      @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 0),
      @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;", ordinal = 1)})
   private Object sololeveling$pastWork(Object cost) {
      return cost instanceof Integer levels ? (Object)Math.min(levels, Limitless.PAST_WORK) : cost;
   }
}
