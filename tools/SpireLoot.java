import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Writes the Spire boss chests' loot tables (data/solo_leveling/loot_table/spire/):
 * <ul>
 * <li>{@code boss_<floor>.json}: a hunter's first clear of floor 10, 20, 30 or 40. Reward Boxes, a blank Skill Scroll
 * (the chest writes a boss skill into it that the hunter does not know yet), vanilla treasure, picks from the pack's
 * mods, and the boss's Silent Gear Expansion material. The floor's Skill Runes are added by the chest code.</li>
 * <li>{@code boss_<floor>_replay.json}: a replay pays a quarter ({@code Floors.REPLAY}): each pool of the first-clear
 * table, without the scroll, at a 25% chance.</li>
 * <li>{@code pack/<mod>_t<tier>.json}: what one mod gives at one tier, loaded only when that mod is installed
 * ({@code neoforge:conditions}). A pick that lands on a missing mod's table gives nothing, so the chest never breaks.</li>
 * <li>{@code sgexpansion/boss_<floor>.json}: THE SPOT FOR EACH BOSS'S SILENT GEAR EXPANSION MATERIAL. Empty until the
 * items exist in the sgexpansion repo; fill {@link #SGE} below and run this again.</li>
 * </ul>
 * Item ids were read from the jars in the Hunter Pack (2026-12-18). Run from the repository's root: java tools/SpireLoot.java
 */
public final class SpireLoot {
   static final int[] FLOORS = {10, 20, 30, 40};

   /** An item with a count range and a weight. */
   record Item(String id, int min, int max, int weight) {
   }

   static Item i(String id, int min, int max, int weight) {
      return new Item(id, min, max, weight);
   }

   static Item i(String id, int weight) {
      return new Item(id, 1, 1, weight);
   }

   /** One mod's offer at each tier (index 0 = floor 10). An empty tier means the mod has nothing there. */
   record Mod(String id, List<List<Item>> tiers, int[] weights) {
   }

   /**
    * The boss's Silent Gear Expansion material, one per floor (index 0 = floor 10), as "sgexpansion:item_id" with a count;
    * null while the item does not exist yet. The lead adds these at the merge.
    */
   static final Item[] SGE = {i("sgexpansion:voidwarden_plate", 2, 3, 1), i("sgexpansion:maledict_soulsteel", 2, 3, 1),
         i("sgexpansion:hellforge_shell", 2, 3, 1), i("sgexpansion:ascendant_ember", 2, 4, 1)};

   static List<Item> each(String prefix, String suffix, String[] names, int min, int max, int weight) {
      List<Item> list = new ArrayList<>();
      for (String name : names) {
         list.add(i(prefix + name + suffix, min, max, weight));
      }
      return list;
   }

   static final String[] GEMS = {"ruby", "topaz", "citrine", "jade", "sapphire", "tanzanite"};
   static final String[] UNIQUES = {"attack", "dex", "archer", "tank", "arcane", "fire", "frost", "healing", "lightning", "soul", "spell", "crit"};
   static final String[] STONES = {"arcane", "fire", "frost", "healing", "lightning", "soul"};

   static List<Item> jewelry(int tier) {
      List<Item> list = new ArrayList<>();
      switch (tier) {
         case 0 -> list.addAll(each("jewelry:", "", GEMS, 1, 3, 1));
         case 1 -> {
            list.addAll(each("jewelry:", "_ring", GEMS, 1, 1, 1));
            list.addAll(each("jewelry:", "_necklace", GEMS, 1, 1, 1));
         }
         case 2 -> {
            list.addAll(each("jewelry:netherite_", "_ring", GEMS, 1, 1, 1));
            list.addAll(each("jewelry:netherite_", "_necklace", GEMS, 1, 1, 1));
         }
         default -> {
            list.addAll(each("jewelry:unique_", "_ring", UNIQUES, 1, 1, 1));
            list.addAll(each("jewelry:unique_", "_necklace", UNIQUES, 1, 1, 1));
         }
      }
      return list;
   }

   static List<Item> relics(int tier) {
      String[] lesser = {"lesser_evasion", "lesser_melee_crit_chance", "lesser_melee_crit_damage", "lesser_proc_arcane_fire", "lesser_proc_crit_damage",
         "lesser_proc_frost_healing", "lesser_proc_spell_crit", "lesser_roll", "lesser_use_damage", "lesser_use_dex", "lesser_use_health", "lesser_use_ranged",
         "lesser_use_spell_haste", "lesser_use_spell_power"};
      String[] medium = {"medium_proc_arcane_power", "medium_proc_attack_damage", "medium_proc_attack_speed", "medium_proc_defense", "medium_proc_evasion",
         "medium_proc_fire_power", "medium_proc_frost_power", "medium_proc_healing_power", "medium_proc_ranged_damage", "medium_proc_spell_haste",
         "medium_proc_spell_power"};
      String[] greater = {"greater_healing_taken", "greater_perk_defense_block", "greater_perk_evasion_attack", "greater_perk_heal_cleanse",
         "greater_perk_heal_danger", "greater_perk_melee_stun", "greater_perk_ranged_levitate", "greater_perk_roll_damage", "greater_perk_shield_reset",
         "greater_perk_spell_stun", "greater_proc_defense_danger", "greater_proc_physical_trance", "greater_proc_spell_trance"};
      String[] superior = {"superior_use_area_attack_damage", "superior_use_area_defense_health", "superior_use_zone_healing_taken", "superior_use_zone_spell_power"};
      return switch (tier) {
         case 0 -> each("relics_rpgs:", "", lesser, 1, 1, 1);
         case 1 -> each("relics_rpgs:", "", medium, 1, 1, 1);
         case 2 -> each("relics_rpgs:", "", greater, 1, 1, 1);
         default -> {
            List<Item> list = new ArrayList<>(each("relics_rpgs:", "", superior, 1, 1, 3));
            list.addAll(each("relics_rpgs:", "", greater, 1, 1, 1));
            yield list;
         }
      };
   }

   static List<Item> arsenal(int tier) {
      String[] kinds = {"claymore", "dagger", "double_axe", "glaive", "hammer", "heavy_crossbow", "longbow", "mace", "shield", "sickle", "spear", "staff_damage", "staff_heal"};
      List<Item> list = new ArrayList<>();
      if (tier == 2) {
         list.addAll(each("arsenal:unique_", "_1", kinds, 1, 1, 1));
      } else if (tier == 3) {
         list.addAll(each("arsenal:unique_", "_2", kinds, 1, 1, 1));
         list.addAll(each("arsenal:unique_", "_sw", kinds, 1, 1, 1));
         list.add(i("arsenal:unique_longsword_sw", 1));
      }
      return list;
   }

   static final List<Mod> MODS = List.of(
      new Mod("silentgear", List.of(
         List.of(i("silentgear:crimson_iron_ingot", 3, 6, 3), i("silentgear:azure_silver_ingot", 2, 4, 3), i("silentgear:blaze_gold_ingot", 2, 3, 2)),
         List.of(i("silentgear:crimson_steel_ingot", 2, 4, 3), i("silentgear:azure_electrum_ingot", 2, 3, 3), i("silentgear:blaze_gold_ingot", 3, 5, 2)),
         List.of(i("silentgear:crimson_steel_ingot", 3, 5, 2), i("silentgear:azure_electrum_ingot", 3, 5, 2), i("silentgear:tyrian_steel_ingot", 1, 2, 2),
            i("silentgear:nether_star_fragment", 1, 2, 1)),
         List.of(i("silentgear:tyrian_steel_ingot", 2, 4, 3), i("silentgear:nether_star_fragment", 2, 4, 2), i("silentgear:crimson_steel_ingot", 4, 6, 1),
            i("silentgear:azure_electrum_ingot", 4, 6, 1))), new int[] {3, 3, 2, 2}),
      new Mod("jewelry", List.of(jewelry(0), jewelry(1), jewelry(2), jewelry(3)), new int[] {3, 3, 3, 3}),
      new Mod("relics_rpgs", List.of(relics(0), relics(1), relics(2), relics(3)), new int[] {2, 3, 3, 3}),
      new Mod("cataclysm", List.of(
         List.of(i("cataclysm:black_steel_ingot", 2, 4, 3), i("cataclysm:ancient_metal_ingot", 1, 2, 2), i("cataclysm:amethyst_crab_shell", 1, 1, 1)),
         List.of(i("cataclysm:witherite_ingot", 1, 1, 2), i("cataclysm:lacrima", 1, 2, 2), i("cataclysm:ancient_metal_ingot", 2, 3, 2),
            i("cataclysm:black_steel_ingot", 4, 6, 1), i("cataclysm:sturdy_boots", 1), i("cataclysm:belt_of_beginner", 1)),
         List.of(i("cataclysm:witherite_ingot", 1, 2, 3), i("cataclysm:enderite_ingot", 1, 1, 2), i("cataclysm:essence_of_the_storm", 1, 1, 2),
            i("cataclysm:vitality_ankh", 1), i("cataclysm:ring_of_grudged", 1), i("cataclysm:berserker_soul_amulet", 1)),
         List.of(i("cataclysm:enderite_ingot", 1, 2, 3), i("cataclysm:witherite_ingot", 2, 3, 2), i("cataclysm:essence_of_the_storm", 1, 2, 2),
            i("cataclysm:cursium_ingot", 1, 1, 1), i("cataclysm:vitality_ankh", 1), i("cataclysm:ring_of_grudged", 1),
            i("cataclysm:berserker_soul_amulet", 1), i("cataclysm:unbreakable_skull", 1))), new int[] {2, 3, 3, 3}),
      new Mod("runes", List.of(each("runes:", "_stone", STONES, 8, 16, 1), each("runes:", "_stone", STONES, 16, 32, 1), List.of(), List.of()),
         new int[] {2, 1, 0, 0}),
      new Mod("bosses_of_mass_destruction", List.of(
         List.of(),
         List.of(i("bosses_of_mass_destruction:crystal_fruit", 1, 1, 2), i("bosses_of_mass_destruction:ancient_anima", 1, 1, 1),
            i("bosses_of_mass_destruction:brimstone_nectar", 1, 1, 1)),
         List.of(i("bosses_of_mass_destruction:ancient_anima", 1, 2, 2), i("bosses_of_mass_destruction:obsidian_heart", 1), i("bosses_of_mass_destruction:void_thorn", 1),
            i("bosses_of_mass_destruction:blazing_eye", 1), i("bosses_of_mass_destruction:soul_star", 1), i("bosses_of_mass_destruction:crystal_fruit", 1, 2, 1)),
         List.of(i("bosses_of_mass_destruction:obsidian_heart", 2), i("bosses_of_mass_destruction:void_thorn", 2), i("bosses_of_mass_destruction:blazing_eye", 2),
            i("bosses_of_mass_destruction:soul_star", 2), i("bosses_of_mass_destruction:ancient_anima", 2, 3, 1),
            i("bosses_of_mass_destruction:charged_ender_pearl", 1))), new int[] {0, 1, 2, 3}),
      new Mod("arsenal", List.of(List.of(), List.of(), arsenal(2), arsenal(3)), new int[] {0, 0, 2, 3}));

   /** Vanilla treasure, picked {@link #VANILLA_ROLLS} times. */
   static final List<List<Item>> VANILLA = List.of(
      List.of(i("minecraft:diamond", 2, 4, 3), i("minecraft:emerald", 6, 10, 2), i("minecraft:golden_apple", 2, 3, 2), i("minecraft:experience_bottle", 8, 16, 3)),
      List.of(i("minecraft:diamond", 3, 6, 3), i("minecraft:netherite_scrap", 1, 2, 2), i("minecraft:golden_apple", 3, 4, 2), i("minecraft:experience_bottle", 16, 24, 3)),
      List.of(i("minecraft:netherite_scrap", 2, 4, 3), i("minecraft:diamond", 5, 8, 2), i("minecraft:netherite_ingot", 1, 1, 1),
         i("minecraft:enchanted_golden_apple", 1, 1, 1), i("minecraft:experience_bottle", 24, 32, 2)),
      List.of(i("minecraft:netherite_ingot", 1, 2, 3), i("minecraft:enchanted_golden_apple", 1, 1, 2), i("minecraft:totem_of_undying", 1, 1, 2),
         i("minecraft:diamond", 8, 12, 2), i("minecraft:nether_star", 1, 1, 1)));
   static final int[] VANILLA_ROLLS = {2, 2, 2, 3};
   /** Picks from the pack's mods. */
   static final int[] PACK_ROLLS = {2, 3, 3, 4};
   /** Reward Boxes: at least one, always. */
   static final int[][] BOXES = {{1, 2}, {2, 2}, {2, 3}, {3, 4}};
   /** Chance of a blank Skill Scroll, which the chest writes for the hunter. */
   static final double[] SCROLL = {0.25, 0.35, 0.5, 0.75};
   static final double REPLAY = 0.25;

   // ---------------------------------------------------------------- writing

   static String count(int min, int max) {
      if (min == 1 && max == 1) {
         return "";
      }
      String value = min == max ? Integer.toString(min) : "{ \"type\": \"minecraft:uniform\", \"min\": " + min + ", \"max\": " + max + " }";
      return ", \"functions\": [ { \"function\": \"minecraft:set_count\", \"count\": " + value + " } ]";
   }

   static String item(Item item) {
      return "{ \"type\": \"minecraft:item\", \"name\": \"" + item.id + "\", \"weight\": " + item.weight + count(item.min, item.max) + " }";
   }

   static String table(String id, int weight) {
      return "{ \"type\": \"minecraft:loot_table\", \"value\": \"solo_leveling:" + id + "\", \"weight\": " + weight + " }";
   }

   static String pool(String rolls, double chance, List<String> entries) {
      StringBuilder b = new StringBuilder("    {\n      \"rolls\": " + rolls + ",\n");
      if (chance < 1.0) {
         b.append("      \"conditions\": [ { \"condition\": \"minecraft:random_chance\", \"chance\": ").append(chance).append(" } ],\n");
      }
      b.append("      \"entries\": [\n        ").append(String.join(",\n        ", entries)).append("\n      ]\n    }");
      return b.toString();
   }

   static String rolls(int min, int max) {
      return min == max ? Integer.toString(min) : "{ \"type\": \"minecraft:uniform\", \"min\": " + min + ", \"max\": " + max + " }";
   }

   static String chest(List<String> pools, String comment) {
      return "{\n  \"_comment\": \"" + comment + "\",\n  \"type\": \"minecraft:chest\",\n  \"pools\": [\n" + String.join(",\n", pools) + "\n  ]\n}\n";
   }

   static String boss(int t, boolean replay) {
      int floor = FLOORS[t];
      double c = replay ? REPLAY : 1.0;
      List<String> pools = new ArrayList<>();
      pools.add(pool("1", c, List.of(item(i("solo_leveling:reward_box", BOXES[t][0], BOXES[t][1], 1)))));
      if (!replay) {
         pools.add(pool("1", SCROLL[t], List.of(item(i("solo_leveling:skill_scroll", 1)))));
      }
      pools.add(pool(Integer.toString(VANILLA_ROLLS[t]), c, VANILLA.get(t).stream().map(SpireLoot::item).toList()));
      List<String> picks = new ArrayList<>();
      for (Mod mod : MODS) {
         if (mod.weights[t] > 0 && !mod.tiers.get(t).isEmpty()) {
            picks.add(table("spire/pack/" + mod.id + "_t" + (t + 1), mod.weights[t]));
         }
      }
      pools.add(pool(Integer.toString(PACK_ROLLS[t]), c, picks));
      // the boss's Silent Gear Expansion material (empty until those items exist)
      pools.add(pool("1", c, List.of(table("spire/sgexpansion/boss_" + floor, 1))));
      String what = replay ? "Floor " + floor + " boss chest on a replay: each pool of boss_" + floor + " at a 25% chance, no scroll."
         : "Floor " + floor + " boss chest, a hunter's first clear. Runes are added by Floors.chest; a blank Skill Scroll is written there.";
      return chest(pools, what + " Generated by tools/SpireLoot.java: edit that and run it again.");
   }

   static String gated(String modid, List<String> pools, String comment) {
      return "{\n  \"_comment\": \"" + comment + "\",\n  \"neoforge:conditions\": [ { \"type\": \"neoforge:mod_loaded\", \"modid\": \"" + modid + "\" } ],\n"
         + "  \"type\": \"minecraft:chest\",\n  \"pools\": [" + (pools.isEmpty() ? "" : "\n" + String.join(",\n", pools) + "\n  ") + "]\n}\n";
   }

   public static void main(String[] args) throws IOException {
      Path root = Path.of(args.length > 0 ? args[0] : ".").resolve("src/main/resources/data/solo_leveling/loot_table/spire");
      Files.createDirectories(root.resolve("pack"));
      Files.createDirectories(root.resolve("sgexpansion"));
      int files = 0;
      for (int t = 0; t < FLOORS.length; t++) {
         Files.writeString(root.resolve("boss_" + FLOORS[t] + ".json"), boss(t, false), StandardCharsets.UTF_8);
         Files.writeString(root.resolve("boss_" + FLOORS[t] + "_replay.json"), boss(t, true), StandardCharsets.UTF_8);
         files += 2;
         for (Mod mod : MODS) {
            List<Item> items = mod.tiers.get(t);
            if (mod.weights[t] > 0 && !items.isEmpty()) {
               String pool = pool("1", 1.0, items.stream().map(SpireLoot::item).toList());
               Files.writeString(root.resolve("pack/" + mod.id + "_t" + (t + 1) + ".json"),
                  gated(mod.id, List.of(pool), "What " + mod.id + " gives at Spire boss tier " + (t + 1) + " (floor " + FLOORS[t] + "). Loaded only with that mod."),
                  StandardCharsets.UTF_8);
               files++;
            }
         }
         Item sge = SGE[t];
         List<String> pools = sge == null ? List.of() : List.of(pool("1", 1.0, List.of(item(sge))));
         Files.writeString(root.resolve("sgexpansion/boss_" + FLOORS[t] + ".json"), gated("sgexpansion", pools,
            "SILENT GEAR EXPANSION MATERIAL FOR THE FLOOR " + FLOORS[t] + " BOSS GOES HERE (tools/SpireLoot.java, SGE[" + t + "]). Empty until the item exists."),
            StandardCharsets.UTF_8);
         files++;
      }
      System.out.println("wrote " + files + " loot tables under " + root.toString().toLowerCase(Locale.ROOT));
   }
}
