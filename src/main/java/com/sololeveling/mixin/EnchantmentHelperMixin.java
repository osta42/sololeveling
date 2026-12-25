package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The enchanting table counts all the power of its shelves; the game stops at 15. See {@link com.sololeveling.Limitless}. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
   @ModifyExpressionValue(method = "getEnchantmentCost", at = @At(value = "CONSTANT", args = "intValue=15", ordinal = 0))
   private static int sololeveling$everyShelf(int limit) {
      return Integer.MAX_VALUE;
   }
}
