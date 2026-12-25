package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.sololeveling.Limitless;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Offers above 30 roll past the maximum level: see {@link Limitless#roll}. Only the table: loot rolls as before. */
@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
   @WrapOperation(method = "getEnchantmentList", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"))
   private List<EnchantmentInstance> sololeveling$roll(RandomSource random, ItemStack stack, int offer, Stream<Holder<Enchantment>> pool,
      Operation<List<EnchantmentInstance>> original) {
      return offer > Limitless.NORMAL_OFFER ? Limitless.roll(random, stack, offer, pool) : original.call(random, stack, offer, pool);
   }
}
