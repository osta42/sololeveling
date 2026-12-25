package com.sololeveling;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Enchanting without a limit (owner, 2026-12-25; docs/ENCHANTMENTS.md). On an anvil two equal levels make the next one, past the
 * enchantment's maximum. Those with one level stay at it, and so do the ones in {@code solo_leveling:capped}, which
 * break or stop making sense higher up. The game itself stores no level above 255.
 */
public final class Limitless {
   public static final TagKey<Enchantment> CAPPED = TagKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "capped"));
   /** Most levels that each item's earlier anvil work adds to the price. It doubles every time, and would end all combining at about ten. */
   public static final int PAST_WORK = 20;

   private Limitless() {
   }

   /** The highest level the anvil may make of this enchantment from these two items. */
   public static int cap(Enchantment enchantment, Player player, ItemStack left, ItemStack right) {
      int max = enchantment.getMaxLevel();
      Holder<Enchantment> holder = player.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).wrapAsHolder(enchantment);
      // a level already past the maximum is never taken away
      int has = Math.max(level(left, holder), level(right, holder));
      return cap(max, has, holder.is(CAPPED));
   }

   static int cap(int max, int has, boolean capped) {
      return max <= 1 || capped ? Math.max(max, has) : Math.max(max, Enchantment.MAX_LEVEL);
   }

   private static int level(ItemStack stack, Holder<Enchantment> enchantment) {
      return EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment);
   }
}
