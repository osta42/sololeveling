package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * Enchanting past the game's maximum, up to level {@link #TOP} (owner, 2026-12-27; it had no limit since 2026-12-25;
 * docs/ENCHANTMENTS.md). On an anvil two equal levels make the next one. Those with one level stay at it, and so do the ones in
 * {@code solo_leveling:capped}, which break, stop making sense or do nothing more higher up. {@link #USEFUL} holds those whose
 * last useful level lies between their own maximum and the top.
 * The enchanting table counts every shelf, not just 15, and its strong offers roll past the maximum too.
 */
public final class Limitless {
   public static final TagKey<Enchantment> CAPPED = TagKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "capped"));
   /** Most levels that each item's earlier anvil work adds to the price. It doubles every time, and would end all combining at about ten. */
   public static final int PAST_WORK = 20;

   /** The highest level of any enchantment (owner, 2026-12-27: "level 10 enchants is more then good enough"). */
   public static final int TOP = 10;
   /** Enchantments whose further levels would do nothing: the last level that still counts (owner, 2026-12-27: "not have redundant levels"). */
   static final Map<ResourceLocation, Integer> USEFUL = Map.of(
      ResourceLocation.parse("minecraft:protection"), 5, // on four pieces it reaches PROTECTION_LIMIT
      ResourceLocation.parse("minecraft:feather_falling"), 7, // reaches the game's own 80% against falls by itself
      ResourceLocation.parse("minecraft:swift_sneak"), 5, // as fast as walking
      ResourceLocation.parse("minecraft:thorns"), 7, // answers every blow; 15% a level
      ResourceLocation.parse("minecraft:breach"), 7, // goes through all armour; 15% a level
      ResourceLocation.parse("enchantplus:sword/life_steal"), 7, // heals on every blow; 15% a level
      ResourceLocation.parse("enderzoology:repellent"), 7); // answers every blow; 15% a level
   /** Protection points that count for a hunter, 4% each: 70% (owner, 2026-12-27). The game's own limit is 20, 80%. */
   public static final float PROTECTION_LIMIT = 17.5F;

   private Limitless() {
   }

   /** What a hunter's enchantments may stop of a blow, in points of 4%. Falls keep the game's own limit. */
   public static float protection(float points, DamageSource source) {
      return source.is(DamageTypeTags.IS_FALL) ? points : Math.min(points, PROTECTION_LIMIT);
   }

   /** The highest level this enchantment can be brought to, its own maximum if that is more. */
   static int top(Holder<Enchantment> enchantment) {
      return enchantment.unwrapKey().map(key -> USEFUL.getOrDefault(key.location(), TOP)).orElse(TOP);
   }

   /** The highest level the anvil may make of this enchantment from these two items. */
   public static int cap(Enchantment enchantment, Player player, ItemStack left, ItemStack right) {
      int max = enchantment.getMaxLevel();
      Holder<Enchantment> holder = player.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).wrapAsHolder(enchantment);
      // a level already past the maximum is never taken away
      int has = Math.max(level(left, holder), level(right, holder));
      return cap(max, has, holder.is(CAPPED), top(holder));
   }

   static int cap(int max, int has, boolean capped, int top) {
      return Math.max(has, max <= 1 || capped ? max : Math.max(max, top));
   }

   private static int level(ItemStack stack, Holder<Enchantment> enchantment) {
      return EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment);
   }

   // ---- the enchanting table ----

   /** The dearest offer of a normal table. Above it the rules below take over; up to it the game rolls as always. */
   public static final int NORMAL_OFFER = 30;
   /** Past an enchantment's maximum, each further level asks for at least this much more of the offer. */
   public static final int LEAST_STEP = 10;

   /** The highest level an offer of this strength gives, 0 for none. {@code first} and {@code last} are the cheapest offers for level one and the highest. */
   static int tableLevel(int offer, int first, int last, int max, boolean capped, int top) {
      if (offer < last || max <= 1 || capped) {
         return offer >= last ? max : 0;
      }
      int step = Math.max(LEAST_STEP, (last - first) / (max - 1));
      return Math.min(Math.max(max, top), max + (offer - last) / step);
   }

   /** What an offer above {@link #NORMAL_OFFER} gives: the game's own way of rolling, but levels go on past the maximum and none drops out for being too cheap. */
   public static List<EnchantmentInstance> roll(RandomSource random, ItemStack stack, int offer, Stream<Holder<Enchantment>> pool) {
      List<EnchantmentInstance> rolled = new ArrayList<>();
      int value = stack.getEnchantmentValue();
      if (value <= 0) {
         return rolled;
      }
      int raised = offer + 1 + random.nextInt(value / 4 + 1) + random.nextInt(value / 4 + 1);
      float spread = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
      final int strength = Math.max(1, Math.round(raised + raised * spread));
      List<EnchantmentInstance> open = new ArrayList<>();
      pool.filter(stack::isPrimaryItemFor).forEach(holder -> {
         Enchantment enchantment = holder.value();
         int max = enchantment.getMaxLevel();
         int level = tableLevel(strength, enchantment.getMinCost(1), enchantment.getMinCost(max), max, holder.is(CAPPED), top(holder));
         for (int lower = max - 1; level == 0 && lower >= enchantment.getMinLevel(); lower--) {
            level = strength >= enchantment.getMinCost(lower) ? lower : 0;
         }
         if (level > 0) {
            open.add(new EnchantmentInstance(holder, level));
         }
      });
      if (open.isEmpty()) {
         return rolled;
      }
      int more = strength;
      WeightedRandom.getRandomItem(random, open).ifPresent(rolled::add);
      while (random.nextInt(50) <= more) {
         EnchantmentHelper.filterCompatibleEnchantments(open, rolled.getLast());
         if (open.isEmpty()) {
            break;
         }
         WeightedRandom.getRandomItem(random, open).ifPresent(rolled::add);
         more /= 2;
      }
      return rolled;
   }

   /** Levels an offer takes: 1, 2 or 3 as always, and one more for every 10 it asks for above 30. */
   public static int price(int option, int offer) {
      return option + Math.max(0, offer - NORMAL_OFFER) / 10;
   }
}
