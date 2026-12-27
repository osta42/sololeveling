package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Lord's chest (owner's quiz 2026-12-18: "a chest after the Lord that each hunter opens for their own roll"), fuller since
 * 2026-12-27 (docs/gates/LOOT.md: "there should be a decent amount depending on the gate"): Skill Runes, Reward Boxes, mana
 * vials, from rank C a chance of a Skill Scroll, stacks from the rank's table and from the one below it, and the gate's own
 * things ({@link GatePlan#own}). A red gate rolls one tier richer. Pack items count only when their mod is loaded; whatever is
 * missing is replaced by another entry, so a chest is as full in any game.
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

   /*
    * The rows of docs/gates/LOOT.md, by tier: E, D, C, B, A, S, and S red. A hunt, a hold and a red gate each add one stack
    * from the table.
    */
   static final int[] PICKS = {4, 5, 6, 7, 8, 9, 9};
   /** Stacks from the table one tier lower. */
   static final int[] LOWER = {0, 1, 2, 2, 3, 3, 3};
   static final int[] BOXES = {1, 1, 1, 2, 2, 2, 2};
   static final int[] VIALS = {1, 1, 2, 2, 2, 2, 2};
   /** Stacks of the gate's own things. */
   static final int[] OWN = {1, 1, 1, 2, 2, 2, 2};
   /** What the one hidden thing in a gate is drawn from: this many stacks, as the whole chest held until 2026-12-27. */
   private static final int[] FIND_PICKS = {2, 2, 3, 3, 4, 4, 5};
   /** The dearest things: at most once each and at most {@link #MOST_DEAR} kinds in one chest. */
   static final Set<String> DEAR = Set.of("minecraft:netherite_ingot", "minecraft:enchanted_golden_apple", "minecraft:nether_star", "minecraft:totem_of_undying",
      "cataclysm:enderite_ingot", "cataclysm:cursium_ingot", "cataclysm:witherite_ingot", "bosses_of_mass_destruction:obsidian_heart");
   static final int MOST_DEAR = 2;

   /** An item and how many of it make a stack. */
   record Entry(String id, int min, int max) {
   }

   static Entry e(String id, int min, int max) {
      return new Entry(id, min, max);
   }

   /** What a gate names as its own, see {@link GatePlan#own}. */
   static Entry[] things(Entry... things) {
      return things;
   }

   /** The tables by tier: E, D, C, B, A, S, and S red. Each has more of the game's own things than a chest takes, for a game without the pack. */
   static final List<List<Entry>> TIERS = List.of(
      List.of(e("minecraft:iron_ingot", 4, 8), e("minecraft:gold_ingot", 2, 5), e("minecraft:emerald", 2, 4), e("minecraft:lapis_lazuli", 6, 12),
         e("silentgear:crimson_iron_ingot", 1, 3), e("minecraft:experience_bottle", 2, 4), e("minecraft:copper_ingot", 8, 16), e("minecraft:redstone", 8, 16),
         e("minecraft:coal", 8, 16), e("minecraft:bread", 4, 8), e("minecraft:cooked_beef", 4, 8), e("minecraft:amethyst_shard", 4, 8),
         e("minecraft:leather", 3, 6), e("minecraft:arrow", 16, 32), e("silentgems:carnelian", 1, 2)),
      List.of(e("minecraft:diamond", 1, 2), e("minecraft:gold_ingot", 4, 8), e("minecraft:emerald", 4, 8), e("silentgear:crimson_iron_ingot", 2, 4),
         e("silentgear:azure_silver_ingot", 1, 3), e("cataclysm:black_steel_ingot", 1, 2), e("minecraft:experience_bottle", 4, 6), e("minecraft:iron_ingot", 8, 16),
         e("minecraft:lapis_lazuli", 12, 24), e("minecraft:quartz", 12, 24), e("minecraft:redstone", 16, 32), e("minecraft:golden_carrot", 4, 8),
         e("minecraft:cooked_porkchop", 8, 12), e("minecraft:amethyst_shard", 8, 16), e("minecraft:ender_pearl", 2, 4), e("silentgems:peridot", 1, 3)),
      List.of(e("minecraft:diamond", 2, 4), e("minecraft:golden_apple", 1, 2), e("minecraft:experience_bottle", 6, 10), e("silentgear:azure_silver_ingot", 2, 4),
         e("silentgear:blaze_gold_ingot", 1, 3), e("cataclysm:black_steel_ingot", 2, 4), e("runes:fire_stone", 8, 16), e("minecraft:iron_ingot", 16, 24),
         e("minecraft:gold_ingot", 8, 16), e("minecraft:emerald", 8, 12), e("minecraft:ender_pearl", 4, 8), e("minecraft:blaze_rod", 3, 6),
         e("minecraft:golden_carrot", 8, 16), e("minecraft:cooked_beef", 12, 20), e("minecraft:glowstone", 8, 16), e("minecraft:bookshelf", 4, 8),
         e("silentgems:topaz", 2, 4)),
      List.of(e("minecraft:diamond", 3, 6), e("minecraft:netherite_scrap", 1, 2), e("minecraft:golden_apple", 2, 3), e("silentgear:crimson_steel_ingot", 2, 3),
         e("silentgear:azure_electrum_ingot", 1, 3), e("cataclysm:ancient_metal_ingot", 1, 2), e("bosses_of_mass_destruction:crystal_fruit", 1, 1),
         e("minecraft:experience_bottle", 10, 16), e("minecraft:emerald", 12, 20), e("minecraft:gold_ingot", 16, 24), e("minecraft:iron_block", 2, 4),
         e("minecraft:lapis_block", 4, 8), e("minecraft:ender_pearl", 8, 12), e("minecraft:blaze_rod", 6, 10), e("minecraft:ghast_tear", 2, 4),
         e("minecraft:golden_carrot", 16, 24), e("minecraft:crying_obsidian", 6, 12), e("silentgems:ruby", 3, 5)),
      List.of(e("minecraft:netherite_scrap", 2, 4), e("minecraft:netherite_ingot", 1, 1), e("minecraft:totem_of_undying", 1, 1), e("silentgear:tyrian_steel_ingot", 1, 2),
         e("cataclysm:witherite_ingot", 1, 1), e("bosses_of_mass_destruction:ancient_anima", 1, 1), e("minecraft:diamond", 5, 8),
         e("minecraft:experience_bottle", 16, 24), e("minecraft:golden_apple", 3, 4), e("minecraft:emerald_block", 2, 3), e("minecraft:gold_block", 2, 4),
         e("minecraft:iron_block", 4, 8), e("minecraft:shulker_shell", 2, 4), e("minecraft:echo_shard", 1, 3), e("minecraft:ghast_tear", 4, 6),
         e("minecraft:breeze_rod", 6, 10), e("minecraft:golden_carrot", 24, 32), e("silentgear:crimson_steel_ingot", 3, 5),
         e("silentgear:azure_electrum_ingot", 2, 4), e("silentgems:sapphire", 4, 6)),
      List.of(e("minecraft:netherite_ingot", 1, 2), e("minecraft:enchanted_golden_apple", 1, 1), e("minecraft:totem_of_undying", 1, 1),
         e("silentgear:tyrian_steel_ingot", 2, 3), e("silentgear:nether_star_fragment", 1, 2), e("cataclysm:enderite_ingot", 1, 1), e("minecraft:echo_shard", 2, 4),
         e("minecraft:netherite_scrap", 3, 4), e("minecraft:diamond", 8, 12), e("minecraft:experience_bottle", 24, 32), e("minecraft:golden_apple", 4, 6),
         e("minecraft:emerald_block", 3, 5), e("minecraft:gold_block", 4, 6), e("minecraft:iron_block", 8, 12), e("minecraft:shulker_shell", 4, 6),
         e("minecraft:breeze_rod", 10, 16), e("minecraft:ghast_tear", 6, 8), e("minecraft:golden_carrot", 32, 48), e("minecraft:crying_obsidian", 16, 32),
         e("minecraft:ender_pearl", 12, 16), e("silentgear:crimson_steel_ingot", 4, 6), e("silentgems:black_diamond", 4, 6)),
      List.of(e("minecraft:netherite_ingot", 2, 3), e("minecraft:enchanted_golden_apple", 1, 2), e("minecraft:nether_star", 1, 1), e("silentgear:nether_star_fragment", 2, 4),
         e("cataclysm:enderite_ingot", 1, 2), e("cataclysm:cursium_ingot", 1, 1), e("bosses_of_mass_destruction:obsidian_heart", 1, 1),
         e("silentgear:tyrian_steel_ingot", 3, 4), e("minecraft:echo_shard", 4, 6), e("minecraft:netherite_scrap", 4, 6), e("minecraft:diamond", 12, 16),
         e("minecraft:experience_bottle", 32, 48), e("minecraft:golden_apple", 5, 8), e("minecraft:emerald_block", 4, 6), e("minecraft:gold_block", 6, 9),
         e("minecraft:iron_block", 12, 16), e("minecraft:shulker_shell", 6, 8), e("minecraft:breeze_rod", 16, 24), e("minecraft:ghast_tear", 8, 12),
         e("minecraft:golden_carrot", 48, 64), e("minecraft:end_crystal", 2, 4), e("silentgems:white_diamond", 4, 6)));

   private GateSpoils() {
   }

   static int runes(Rank rank, boolean red) {
      return Math.min(MOST_RUNES, RUNES[rank.ordinal()] + (red ? 1 : 0));
   }

   public static int tier(Rank rank, boolean red) {
      return Math.min(TIERS.size() - 1, rank.ordinal() + (red ? 1 : 0));
   }

   /** Stacks from the tier's own table: a harder way of clearing it and a red gate pay one more each. */
   static int picks(Rank rank, boolean red, GateRoll.Clear clear) {
      return PICKS[tier(rank, red)] + (red ? 1 : 0) + (clear == GateRoll.Clear.PURGE ? 0 : 1);
   }

   /** The mana vial that fits a tier. */
   static Item vial(int tier) {
      return (tier < Rank.C.ordinal() ? ModItems.MANA_VIAL_MINOR : tier < Rank.A.ordinal() ? ModItems.MANA_VIAL_GREATER : ModItems.MANA_VIAL_SUPREME).get();
   }

   /** One hunter's chest for a gate of this rank. {@code gate} is its place, or null for one of the four first environments. */
   public static SimpleContainer roll(Rank rank, GatePlan gate, GateRoll.Clear clear, boolean red, RandomSource random) {
      int tier = tier(rank, red);
      List<ItemStack> items = new ArrayList<>();
      items.add(new ItemStack(ModItems.SKILL_RUNE.get(), runes(rank, red)));
      items.add(new ItemStack(ModItems.REWARD_BOX.get(), BOXES[tier]));
      items.add(new ItemStack(vial(tier), VIALS[tier]));
      scroll(items, rank, red, random);
      // the gate's own first, so that no table gives the same thing again; what it cannot name comes from the table
      Set<String> taken = new HashSet<>();
      int own = gate == null ? 0 : pick(items, List.of(gate.own()), OWN[tier], taken, random);
      fill(items, tier, picks(rank, red, clear) + OWN[tier] - own, taken, random);
      fill(items, tier - 1, LOWER[tier], taken, random);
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

   /** What the one hidden thing in a gate gives: a single stack, drawn as from the smaller chest gates had before. */
   public static ItemStack find(Rank rank, boolean red, RandomSource random) {
      List<ItemStack> items = new ArrayList<>();
      items.add(new ItemStack(ModItems.SKILL_RUNE.get(), runes(rank, red)));
      items.add(new ItemStack(ModItems.REWARD_BOX.get()));
      scroll(items, rank, red, random);
      int tier = tier(rank, red);
      fill(items, tier, FIND_PICKS[tier], new HashSet<>(), random);
      return items.get(random.nextInt(items.size()));
   }

   private static void scroll(List<ItemStack> items, Rank rank, boolean red, RandomSource random) {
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
   }

   /** This many stacks from a tier's table; if it has too few that are in the game and not taken, the rest from the ones below. */
   private static void fill(List<ItemStack> items, int tier, int count, Set<String> taken, RandomSource random) {
      for (int t = tier; t >= 0 && count > 0; t--) {
         count -= pick(items, TIERS.get(t), count, taken, random);
      }
   }

   /** Up to this many stacks, each of another thing; says how many it found. */
   private static int pick(List<ItemStack> items, List<Entry> table, int count, Set<String> taken, RandomSource random) {
      List<Entry> order = new ArrayList<>(table);
      Collections.shuffle(order, new java.util.Random(random.nextLong()));
      int found = 0;
      for (Entry entry : order) {
         if (found >= count) {
            break;
         }
         Item item = item(entry.id());
         if (item == null || taken.contains(entry.id()) || DEAR.contains(entry.id()) && taken.stream().filter(DEAR::contains).count() >= MOST_DEAR) {
            continue;
         }
         taken.add(entry.id());
         items.add(new ItemStack(item, entry.min() + random.nextInt(entry.max() - entry.min() + 1)));
         found++;
      }
      return found;
   }

   /** The item with this id, or null if this game has none. */
   static Item item(String id) {
      ResourceLocation key = ResourceLocation.tryParse(id);
      if (key == null || !BuiltInRegistries.ITEM.containsKey(key)) {
         return null;
      }
      Item item = BuiltInRegistries.ITEM.get(key);
      return item == Items.AIR ? null : item;
   }
}
