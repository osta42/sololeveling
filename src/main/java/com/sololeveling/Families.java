package com.sololeveling;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * Monster families: every hostile mob of the pack sorted into one of eight families, read from
 * {@code data/solo_leveling/families.json} (a datapack can replace the file). Camps, gates and Spire floors ask for a
 * family's pool to fill themselves with monsters that belong together. Bosses are listed apart and never come out of a
 * pool; a mob on the "unsorted" list, or on no list at all, has no family and is left out.
 */
public final class Families {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   public enum Family {
      UNDEAD(0xFFB9C4A0), BEASTS(0xFFD89A5B), CONSTRUCTS(0xFF9FB4C8), DRAKES(0xFFE0584A), FROST(0xFF8FDFFF), FLAME(0xFFFF8A3C), FOREST(0xFF6CCB6A),
      VOID(0xFFB070FF);

      public final int color;

      Family(int color) {
         this.color = color;
      }

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String key() {
         return "family.solo_leveling." + this.id();
      }

      /** The family a saved number stands for (1 to 8), or null. */
      public static Family at(int number) {
         return number >= 1 && number <= values().length ? values()[number - 1] : null;
      }
   }

   public static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "families.json");

   private static Map<ResourceLocation, Family> of = Map.of();
   private static Set<ResourceLocation> bosses = Set.of();
   private static Set<ResourceLocation> unsorted = Set.of();
   private static Map<Family, List<EntityType<?>>> pools = new EnumMap<>(Family.class);
   /** Ids the file names twice (in two families, or in a family and on the unsorted list). Empty in a sound file. */
   private static List<String> doubles = List.of();

   private Families() {
   }

   /** The mob's family, or null if it has none. */
   public static Family of(EntityType<?> type) {
      return of.get(BuiltInRegistries.ENTITY_TYPE.getKey(type));
   }

   public static Family of(Entity entity) {
      return of(entity.getType());
   }

   /** Every boss the file lists, installed or not. */
   public static Set<ResourceLocation> bossIds() {
      return bosses;
   }

   public static boolean boss(EntityType<?> type) {
      return bosses.contains(BuiltInRegistries.ENTITY_TYPE.getKey(type));
   }

   /** The family's mobs that exist in this game and are not bosses. Empty when none of its mods are installed. */
   public static List<EntityType<?>> pool(Family family) {
      return pools.getOrDefault(family, List.of());
   }

   /** One mob of the family at random, or null when its pool is empty. */
   public static EntityType<?> pick(Family family, RandomSource random) {
      List<EntityType<?>> pool = pool(family);
      return pool.isEmpty() ? null : pool.get(random.nextInt(pool.size()));
   }

   /** How many mobs the file sorts into families, installed or not. */
   public static int listed() {
      return of.size();
   }

   public static int bossesListed() {
      return bosses.size();
   }

   public static List<String> doubles() {
      return doubles;
   }

   /** Every id the file names: for checking it against the game. */
   public static Set<ResourceLocation> ids() {
      Set<ResourceLocation> all = new HashSet<>(of.keySet());
      all.addAll(bosses);
      all.addAll(unsorted);
      return all;
   }

   private static void ids(JsonObject from, String name, java.util.function.Consumer<ResourceLocation> to) {
      JsonArray list = GsonHelper.getAsJsonArray(from, name, new JsonArray());
      for (JsonElement element : list) {
         ResourceLocation id = ResourceLocation.tryParse(element.getAsString());
         if (id != null) {
            to.accept(id);
         }
      }
   }

   /** Replaces everything with what the file says. */
   static void load(JsonObject file) {
      Map<ResourceLocation, Family> nextOf = new HashMap<>();
      Set<ResourceLocation> nextBosses = new HashSet<>();
      Set<ResourceLocation> nextUnsorted = new HashSet<>();
      List<String> nextDoubles = new ArrayList<>();
      Map<Family, List<EntityType<?>>> nextPools = new EnumMap<>(Family.class);
      ids(file, "bosses", nextBosses::add);
      JsonObject families = GsonHelper.getAsJsonObject(file, "families", new JsonObject());
      for (Family family : Family.values()) {
         List<EntityType<?>> pool = new ArrayList<>();
         ids(families, family.id(), id -> {
            if (nextOf.putIfAbsent(id, family) != null) {
               nextDoubles.add(id.toString());
               return;
            }
            if (!nextBosses.contains(id) && BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
               pool.add(BuiltInRegistries.ENTITY_TYPE.get(id));
            }
         });
         nextPools.put(family, List.copyOf(pool));
      }
      ids(file, "unsorted", id -> {
         if (nextOf.containsKey(id) || !nextUnsorted.add(id)) {
            nextDoubles.add(id.toString());
         }
      });
      of = nextOf;
      bosses = nextBosses;
      unsorted = nextUnsorted;
      pools = nextPools;
      doubles = List.copyOf(nextDoubles);
   }

   static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimplePreparableReloadListener<JsonObject>() {
         @Override
         protected JsonObject prepare(ResourceManager manager, ProfilerFiller profiler) {
            try (Reader reader = manager.openAsReader(FILE)) {
               return GsonHelper.parse(reader);
            } catch (Exception e) {
               LOG.error("Could not read {}: no mob has a family", FILE, e);
               return new JsonObject();
            }
         }

         @Override
         protected void apply(JsonObject file, ResourceManager manager, ProfilerFiller profiler) {
            load(file);
            LOG.info("Monster families: {} mobs sorted, {} bosses listed", listed(), bossesListed());
         }
      });
   }
}
