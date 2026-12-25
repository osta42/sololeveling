package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sololeveling.Limitless;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The enchanting table's tooltip names the real price of a strong offer. */
@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {
   private EnchantmentScreenMixin(EnchantmentMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   @WrapOperation(method = "render", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"))
   private MutableComponent sololeveling$levels(String key, Object[] values, Operation<MutableComponent> original) {
      if (key.equals("container.enchant.level.many") && values.length == 1 && values[0] instanceof Integer option) {
         return original.call(key, new Object[]{Limitless.price(option, this.menu.costs[option - 1])});
      }
      return original.call(key, values);
   }

   @WrapOperation(method = "render", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
   private MutableComponent sololeveling$oneLevel(String key, Operation<MutableComponent> original) {
      int price = Limitless.price(1, this.menu.costs[0]);
      return key.equals("container.enchant.level.one") && price > 1 ? Component.translatable("container.enchant.level.many", price) : original.call(key);
   }
}
