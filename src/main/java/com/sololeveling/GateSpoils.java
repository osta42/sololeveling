package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Lord's chest (owner's quiz 2026-12-18: "a chest after the Lord that each hunter opens for their own roll"):
 * Skill Runes, a Reward Box, from rank C a chance of a Skill Scroll, and picks from a table by rank of vanilla
 * treasure and pack materials. A red gate rolls one tier richer and adds a rune. Pack items count only when their
 * mod is loaded, so the tables are safe in any game.
 */
public final class GateSpoils {
   /**
    * Skill Runes in the chest, by rank E to S; a red gate one more, never past {@link #MOST_RUNES}. Lowered with the scrolls on
    * the owner's word (2026-12-26: "loot corresponding to the rank, and don't outclass the citadel in loot power"): rank S gave 4
    * runes and a scroll in 60 of 100, a boss of the Citadel 2 and 50.
    */
   static final int[] RUNES = {1, 1, 1, 1, 2, 2};
   static final int MOST_RUNES = 2;
   /** Chance of a Skill Scroll, by rank. */
   static final float[] SCROLL = {0.0F, 0.0F, 0.1F, 0.15F, 0.25F, 0.35F};
   /** What a red gate adds to that chance. */
   static final float RED_SCROLL = 0.1F;
   /** Picks from the table, by tier. */
   static final int[] PICKS = {2, 2, 3, 3, 4, 4, 5};

   private record Entry(String id, int min, int max) {
   }

   private static Entry e(String id, int min, int max) {
      return new Entry(id, min, max);
   }

   /** The tables by tier: E, D, C, B, A, S, and S red. */
   private static final List<List<Entry>> TIERS = List.of(
      List.of(e("minecraft:iron_ingot", 4, 8), e("minecraft:gold_ingot", 2, 5), e("minecraft:emerald", 2, 4), e("minecraft:lapis_lazuli", 6, 12),
         e("silentgear:crimson_iron_ingot", 1, 3), e("minecraft:experience_bottle", 2, 4)),
      List.of(e("minecraft:diamond", 1, 2), e("minecraft:gold_ingot", 4, 8), e("minecraft:emerald", 4, 8), e("silentgear:crimson_iron_ingot", 2, 4),
         e("silentgear:azure_silver_ingot", 1, 3), e("cataclysm:black_steel_ingot", 1, 2), e("minecraft:experience_bottle", 4, 6)),
      List.of(e("minecraft:diamond", 2, 4), e("minecraft:golden_apple", 1, 2), e("minecraft:experience_bottle", 6, 10), e("silentgear:azure_silver_ingot", 2, 4),
         e("silentgear:blaze_gold_ingot", 1, 3), e("cataclysm:black_steel_ingot", 2, 4), e("runes:fire_stone", 8, 16)),
      List.of(e("minecraft:diamond", 3, 6), e("minecraft:netherite_scrap", 1, 2), e("minecraft:golden_apple", 2, 3), e("silentgear:crimson_steel_ingot", 2, 3),
         e("silentgear:azure_electrum_ingot", 1, 3), e("cataclysm:ancient_metal_ingot", 1, 2), e("bosses_of_mass_destruction:crystal_fruit", 1, 1)),
      List.of(e("minecraft:netherite_scrap", 2, 4), e("minecraft:netherite_ingot", 1, 1), e("minecraft:totem_of_undying", 1, 1), e("silentgear:tyrian_steel_ingot", 1, 2),
         e("cataclysm:witherite_ingot", 1, 1), e("bosses_of_mass_destruction:ancient_anima", 1, 1), e("minecraft:diamond", 5, 8)),
      List.of(e("minecraft:netherite_ingot", 1, 2), e("minecraft:enchanted_golden_apple", 1, 1), e("minecraft:totem_of_undying", 1, 1),
         e("silentgear:tyrian_steel_ingot", 2, 3), e("silentgear:nether_star_fragment", 1, 2), e("cataclysm:enderite_ingot", 1, 1), e("minecraft:echo_shard", 2, 4)),
      List.of(e("minecraft:netherite_ingot", 2, 3), e("minecraft:enchanted_golden_apple", 1, 2), e("minecraft:nether_star", 1, 1), e("silentgear:nether_star_fragment", 2, 4),
         e("cataclysm:enderite_ingot", 1, 2), e("cataclysm:cursium_ingot", 1, 1), e("bosses_of_mass_destruction:obsidian_heart", 1, 1)));

   private GateSpoils() {
   }

   static int runes(Rank rank, boolean red) {
      return Math.min(MOST_RUNES, RUNES[rank.ordinal()] + (red ? 1 : 0));
   }

   public static int tier(Rank rank, boolean red) {
      return Math.min(TIERS.size() - 1, rank.ordinal() + (red ? 1 : 0));
   }

   /** One hunter's chest for a gate of this rank. */
   public static SimpleContainer roll(Rank rank, boolean red, RandomSource random) {
      List<ItemStack> items = new ArrayList<>();
      items.add(new ItemStack(ModItems.SKILL_RUNE.get(), runes(rank, red)));
      items.add(new ItemStack(ModItems.REWARD_BOX.get()));
      if (random.nextFloat() < SCROLL[rank.ordinal()] + (red ? RED_SCROLL : 0.0F)) {
         List<Skills.Skill> boss = new ArrayList<>();
         for (Skills.Skill skill : Skills.Skill.values()) {
            if (skill.source == Skills.Source.BOSS) {
               boss.add(skill);
            }
         }
         if (!boss.isEmpty()) {
            items.add(ModItems.SkillScroll.of(boss.get(random.nextInt(boss.size()))));
         }
      }
      int tier = tier(rank, red);
      List<Entry> table = new ArrayList<>();
      for (Entry entry : TIERS.get(tier)) {
         if (item(entry.id()) != null) {
            table.add(entry);
         }
      }
      Collections.shuffle(table, new java.util.Random(random.nextLong()));
      for (int i = 0; i < Math.min(PICKS[tier], table.size()); i++) {
         Entry entry = table.get(i);
         items.add(new ItemStack(item(entry.id()), entry.min() + random.nextInt(entry.max() - entry.min() + 1)));
      }
      SimpleContainer chest = new SimpleContainer(27);
      List<Integer> slots = new ArrayList<>();
      for (int i = 0; i < 27; i++) {
         slots.add(i);
      }
      Collections.shuffle(slots, new java.util.Random(random.nextLong()));
      for (int i = 0; i < items.size() && i < 27; i++) {
         chest.setItem(slots.get(i), items.get(i));
      }
      return chest;
   }

   private static Item item(String id) {
      ResourceLocation key = ResourceLocation.tryParse(id);
      if (key == null || !BuiltInRegistries.ITEM.containsKey(key)) {
         return null;
      }
      Item item = BuiltInRegistries.ITEM.get(key);
      return item == Items.AIR ? null : item;
   }
}
