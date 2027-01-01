package com.hollowcrown;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/** What a biome is good for, judged by its tags and by the words in its name (SeedFinder). */
final class SeedFinderBiomes {
   private static final String[] RIVER = {"river", "stream"}, SEA = {"ocean", "reef"}, BEACH = {"beach", "shore", "shores"};
   private static final String[] CAVE = {"cave", "caves", "undergrowth", "deeps", "delta", "prismachasm", "abyss", "inferno", "infernal", "scorching", "underground"};
   private static final String[] SNOW = {"snowy", "snow", "frozen", "ice", "icy", "winter", "wintry", "glacial", "siberian", "tundra"};
   private static final String[] WET = {"swamp", "marsh", "bog", "fen", "bayou", "mangrove", "muddy"};
   private static final String[] JUNGLE = {"jungle", "rainforest", "bamboo", "tropics", "tropical"};
   private static final String[] MUSHROOM = {"mushroom", "fungal", "mycotoxic", "bioshroom"};
   private static final String[] VOLCANIC = {"volcanic", "basalt", "caldera", "ashen", "yellowstone", "blackstone"};
   private static final String[] BADLANDS = {"badlands", "mesa", "bryce", "painted"};
   private static final String[] DESERT = {"desert", "sands", "sandstone", "dunes", "joshua", "saguaro", "outback", "arid", "oasis"};
   private static final String[] SAVANNA = {"savanna", "baobab"};
   private static final String[] ROCKY = {"mountain", "mountains", "peaks", "cliffs", "rocky", "stony", "spires", "windswept", "granite", "highlands", "slopes", "hills", "heights", "canyon", "shield",
         "yosemite"};
   private static final String[] GRASS = {"plains", "meadow", "fields", "prairie", "grassland", "steppe", "valley", "clearing", "lowlands", "shrubland", "brushland", "bushland", "orchard", "highlands",
         "plateau", "highland"};
   private static final String[] STEPPE = {"steppe", "prairie", "grassland", "barley"}, BUSH = {"shrubland", "brushland", "bushland"};
   private static final String[] FOREST = {"forest", "woodland", "woods", "grove", "taiga", "redwoods"};
   private static final String[] STRIKING = {"painted", "lavender", "blooming", "sakura", "cherry", "scarlet", "amethyst", "autumnal", "maple", "golden", "mauve", "magnolia", "wisteria", "flower", "poppy",
         "sunflower", "badlands", "mesa", "bryce", "white", "yellowstone", "moonlight", "orchid", "canyon", "willow", "pumpkin"};
   /** Old world styles and floating islands: no ground for a town. */
   private static final String[] ODD = {"alpha", "skylands", "mirage"};

   static final class Kind {
      final String id;
      boolean water, river, sea, beach, cave, snow, wet, jungle, mushroom, volcanic, badlands, desert, savanna, rocky, grass, forest, dense, odd;
      boolean green, open, hot, dry, striking;
      /** How well it suits each place, 0 to 1; 0 is never built on. */
      double town, pit, steppe, dyers, yard, camp;

      Kind(String id) {
         this.id = id;
      }

      boolean unclassed() {
         return !(this.water || this.beach || this.cave || this.snow || this.wet || this.jungle || this.mushroom || this.volcanic || this.badlands || this.desert || this.savanna || this.rocky
               || this.grass || this.forest);
      }
   }

   private static final Map<Holder<Biome>, Kind> KINDS = new ConcurrentHashMap<>();

   private SeedFinderBiomes() {
   }

   static Kind of(Holder<Biome> biome) {
      Kind kind = KINDS.get(biome);
      return kind != null ? kind : KINDS.computeIfAbsent(biome, SeedFinderBiomes::judge);
   }

   private static boolean tag(Holder<Biome> biome, String... names) {
      for (String name : names) {
         if (biome.is(TagKey.create(Registries.BIOME, ResourceLocation.parse(name)))) {
            return true;
         }
      }
      return false;
   }

   private static Kind judge(Holder<Biome> biome) {
      Kind k = new Kind(biome.unwrapKey().map(key -> key.location().toString()).orElse("?"));
      String path = k.id.substring(k.id.indexOf(':') + 1);
      List<String> words = List.of(path.split("[_/]"));
      Predicate<String[]> named = list -> {
         for (String word : list) {
            if (words.contains(word)) {
               return true;
            }
         }
         return false;
      };
      k.river = named.test(RIVER) || tag(biome, "minecraft:is_river", "c:is_river");
      k.sea = named.test(SEA) || tag(biome, "minecraft:is_ocean", "minecraft:is_deep_ocean", "c:is_ocean");
      k.water = k.river || k.sea;
      k.beach = named.test(BEACH) || tag(biome, "minecraft:is_beach", "c:is_beach", "c:is_stony_shores");
      k.cave = path.equals("deep_dark") || named.test(CAVE) || tag(biome, "c:is_cave", "c:is_underground");
      k.snow = path.equals("grove") || named.test(SNOW) || tag(biome, "c:is_snowy", "c:is_icy") || biome.value().getBaseTemperature() < 0.15F;
      k.wet = named.test(WET) || tag(biome, "c:is_swamp");
      k.jungle = named.test(JUNGLE) || tag(biome, "minecraft:is_jungle", "c:is_jungle");
      k.mushroom = named.test(MUSHROOM) || tag(biome, "c:is_mushroom");
      k.volcanic = named.test(VOLCANIC);
      k.badlands = named.test(BADLANDS) || tag(biome, "minecraft:is_badlands", "c:is_badlands");
      k.desert = named.test(DESERT) || tag(biome, "c:is_desert");
      k.savanna = named.test(SAVANNA) || tag(biome, "minecraft:is_savanna", "c:is_savanna");
      k.rocky = named.test(ROCKY) || tag(biome, "minecraft:is_mountain", "c:is_mountain", "c:is_windswept");
      k.forest = named.test(FOREST) || tag(biome, "minecraft:is_forest", "minecraft:is_taiga", "c:is_forest", "c:is_taiga");
      k.grass = named.test(GRASS) || tag(biome, "c:is_plains");
      k.dense = path.equals("dark_forest") || path.contains("old_growth") || named.test(new String[]{"redwoods"}) || tag(biome, "c:is_dense_vegetation", "c:is_old_growth");
      k.odd = named.test(ODD);
      k.striking = named.test(STRIKING) || tag(biome, "c:is_flower_forest", "c:is_floral");

      boolean land = !k.water && !k.beach && !k.cave && !k.odd;
      boolean harsh = k.snow || k.wet || k.jungle || k.mushroom;
      k.hot = land && !k.snow && (k.volcanic || k.badlands || k.desert || k.savanna);
      k.green = land && !harsh && !k.hot && (k.grass || k.forest);
      k.open = land && !harsh && !k.volcanic && !k.forest && (k.grass || k.savanna || k.desert || k.badlands);
      boolean steppe = named.test(STEPPE), bush = named.test(BUSH);
      k.dry = land && !harsh && (k.hot || steppe || bush || tag(biome, "c:is_dry"));

      if (k.green) {
         k.town = k.dense ? 0.35 : k.forest ? path.contains("taiga") ? 0.45 : 0.75 : steppe || bush ? 0.6 : k.rocky ? 0.75 : 1.0;
      }
      if (land && !harsh) {
         k.pit = k.rocky ? 1.0 : k.desert || k.badlands || k.volcanic ? 0.7 : 0.6;
         k.dyers = k.striking ? 1.0 : k.rocky ? 0.7 : k.desert ? 0.35 : 0.55;
      }
      if (k.open) {
         k.steppe = steppe ? 1.0 : bush ? 0.8 : k.savanna ? 0.75 : path.contains("plains") ? 0.7 : k.grass ? 0.5 : 0.25;
      }
      if (land && !harsh) {
         k.yard = k.volcanic ? 1.0 : k.badlands ? 0.9 : k.desert ? 0.7 : k.savanna ? 0.55 : k.rocky && !k.forest ? 0.5 : 0.0;
      }
      if (land && !k.wet && !k.mushroom) {
         k.camp = k.jungle || k.snow ? 0.4 : k.dense ? 0.7 : 1.0;
      }
      return k;
   }

   /** What the rules make of every biome the overworld can have, for a reader to check. */
   static List<String> list(Collection<Holder<Biome>> all) {
      Map<String, Kind> sorted = new TreeMap<>();
      all.forEach(biome -> sorted.put(of(biome).id, of(biome)));
      List<String> out = new ArrayList<>();
      row(out, "GREEN (Threescore)", sorted, k -> k.town > 0);
      row(out, "OPEN (Emptyfold)", sorted, k -> k.steppe > 0);
      row(out, "HOT", sorted, k -> k.hot);
      row(out, "YARD (Casting Yard)", sorted, k -> k.yard > 0);
      row(out, "STRIKING (Madder)", sorted, k -> k.striking && k.dyers > 0);
      row(out, "WATER", sorted, k -> k.water);
      row(out, "SNOW", sorted, k -> k.snow);
      row(out, "WET, JUNGLE OR MUSHROOM", sorted, k -> k.wet || k.jungle || k.mushroom);
      row(out, "CAVE", sorted, k -> k.cave);
      row(out, "ODD (left out)", sorted, k -> k.odd);
      row(out, "UNCLASSED (no rule knows them)", sorted, Kind::unclassed);
      return out;
   }

   private static void row(List<String> out, String name, Map<String, Kind> all, Predicate<Kind> test) {
      List<String> ids = all.values().stream().filter(test).map(k -> k.id).toList();
      out.add(name + ", " + ids.size() + ": " + String.join(" ", ids));
   }
}
