package com.sololeveling;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Enchantments taken out of circulation (owner, 2026-12-25: "no overlaps or stupid enchantments just cool ones"). The list is
 * the tag {@code solo_leveling:retired}. They still exist, so gear that has one keeps it; they only stop turning up:
 * the enchanting table, trades and random loot read the tags in {@link #CIRCULATION} (TagLoaderMixin), loot tables that name
 * one directly are caught in {@link #loot} (CommonHooksMixin), and smithing results in {@link #strip} (SmithingTransformRecipeMixin).
 */
public final class Retired {
   public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "retired");
   public static final TagKey<Enchantment> TAG = TagKey.create(Registries.ENCHANTMENT, ID);
   /** The game's own tags that decide where an enchantment turns up. Mods' loot tags are left alone: an empty one would give blank books. */
   public static final List<ResourceLocation> CIRCULATION = List.of(EnchantmentTags.IN_ENCHANTING_TABLE, EnchantmentTags.ON_RANDOM_LOOT,
      EnchantmentTags.TRADEABLE, EnchantmentTags.ON_TRADED_EQUIPMENT, EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT, EnchantmentTags.NON_TREASURE,
      EnchantmentTags.TREASURE).stream().map(TagKey::location).toList();

   private Retired() {
   }

   static void init(IEventBus modBus) {
      modBus.addListener(EventPriority.LOWEST, Retired::creativeTab);
   }

   public static boolean on(ItemStack stack) {
      return EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet().stream().anyMatch(enchantment -> enchantment.is(TAG));
   }

   /** Takes the retired enchantments off, in place. Whether there were any. */
   public static boolean strip(ItemStack stack) {
      if (stack.isEmpty() || !on(stack)) {
         return false;
      }
      EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.removeIf(enchantment -> enchantment.is(TAG)));
      return true;
   }

   /** Loot without retired enchantments. What is left with none at all gets one that is still in use. */
   public static void loot(ResourceLocation table, ObjectArrayList<ItemStack> loot, HolderLookup.Provider registries, RandomSource random) {
      // a broken block may hand back a player's own item: that keeps what it has
      if (table != null && table.getPath().startsWith("blocks/")) {
         return;
      }
      for (ItemStack stack : loot) {
         if (strip(stack) && EnchantmentHelper.getEnchantmentsForCrafting(stack).isEmpty()) {
            replacement(stack, registries, random).ifPresent(enchantment ->
               stack.enchant(enchantment, Mth.nextInt(random, enchantment.value().getMinLevel(), enchantment.value().getMaxLevel())));
         }
      }
   }

   private static Optional<Holder<Enchantment>> replacement(ItemStack stack, HolderLookup.Provider registries, RandomSource random) {
      return registries.lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.ON_RANDOM_LOOT).flatMap(pool -> Util.getRandomSafe(pool.stream()
         .filter(enchantment -> !enchantment.is(TAG) && !enchantment.is(EnchantmentTags.CURSE))
         .filter(enchantment -> stack.is(Items.ENCHANTED_BOOK) || stack.supportsEnchantment(enchantment)).toList(), random));
   }

   /** Their books leave the creative menu, and with it the item list of recipe viewers. */
   private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
      for (ItemStack stack : List.copyOf(event.getParentEntries())) {
         if (stack.is(Items.ENCHANTED_BOOK) && on(stack)) {
            event.remove(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
         }
      }
      for (ItemStack stack : List.copyOf(event.getSearchEntries())) {
         if (stack.is(Items.ENCHANTED_BOOK) && on(stack)) {
            event.remove(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
         }
      }
   }
}
