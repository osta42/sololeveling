package com.sololeveling;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * An enderman farm works in the End as it does in the plain game (owner, 2026-12-24: "make sure no other modded mobs are
 * spawning there", "like smaller mobs", "just need to ensure if an enderman farm is built nothing is affected").
 *
 * <p>Creatures of other mods no longer spawn in the open there, whatever their size; only Saint's Dragons still do (T18:
 * Behenders and mutant endermen had passed as "large"). In the
 * game's own End biomes endermen are the only small ones, as they always were (Stellarity adds zombies to the barrens).
 * What a structure spawns, a spawner makes or a command summons is left alone. Stellarity's limit on endermen standing
 * close together is lifted in data/solo_leveling/neoforge/biome_modifier.
 *
 * <p>Nulljaws, the End's wild dragons, count as monsters and never leave on their own: left alone they would fill the room
 * for monsters and an enderman farm would stand still (T18: a third of all spawns in the barrens). No more than {@link
 * #DRAGONS} wild ones for each player there; while so many are about, endermen have the whole of the spawning.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class EndSpawns {
   /** Wild dragons in the End for each player there, at most: a tamer still finds them, a farm does not notice them. */
   static final int DRAGONS = 4;
   private static final String DRAGON = "saintsdragons";
   private static long counted = Long.MIN_VALUE;
   private static int wild;

   private EndSpawns() {
   }

   /** Whether this creature may spawn in the open in the End; {@code plain} is one of the game's own biomes. */
   static boolean allowed(EntityType<?> type, boolean plain) {
      return allowed(BuiltInRegistries.ENTITY_TYPE.getKey(type), type == EntityType.ENDERMAN, plain);
   }

   static boolean allowed(ResourceLocation id, boolean enderman, boolean plain) {
      return enderman || id.getNamespace().equals(DRAGON)
         || !plain && id.getNamespace().equals("minecraft");
   }

   private static boolean dragon(EntityType<?> type) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(DRAGON);
   }

   static boolean room(int wild, int players) {
      return wild < DRAGONS * Math.max(1, players);
   }

   /** Whether another wild dragon may come. Counted anew every second; those that came since are added in onSpawn. */
   private static boolean room(ServerLevel level) {
      long now = level.getGameTime();
      if (now < counted || now >= counted + 20) {
         counted = now;
         wild = 0;
         for (Entity entity : level.getAllEntities()) {
            if (dragon(entity.getType()) && !(entity instanceof TamableAnimal pet && pet.isTame()) && entity.isAlive()) {
               wild++;
            }
         }
      }
      return room(wild, level.players().size());
   }

   /** A group may be larger than the room left for it. */
   @SubscribeEvent
   public static void onSpawn(FinalizeSpawnEvent event) {
      if (event.getSpawnType() != MobSpawnType.NATURAL || event.getLevel().getLevel().dimension() != Level.END || !dragon(event.getEntity().getType())) {
         return;
      }
      if (room(event.getLevel().getLevel())) {
         wild++;
      } else {
         event.setSpawnCancelled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.END || event.getSpawnerDataList().isEmpty()) {
         return;
      }
      var biome = level.getBiome(event.getPos());
      if (!event.getSpawnerDataList().equals(biome.value().getMobSettings().getMobs(event.getMobCategory()).unwrap())) {
         // a structure's own creatures
         return;
      }
      boolean plain = biome.unwrapKey().map(key -> key.location().getNamespace().equals("minecraft")).orElse(false);
      for (MobSpawnSettings.SpawnerData data : List.copyOf(event.getSpawnerDataList())) {
         if (!allowed(data.type, plain) || dragon(data.type) && !room(level)) {
            event.removeSpawnerData(data);
         }
      }
   }

   /** A fall takes the same share of an enderman's health at any level, so the usual drop still leaves one blow's worth. */
   static float fall(float amount, int level) {
      return level <= 1 ? amount : (float)(amount * Mobs.healthFactor(level, false));
   }

   @SubscribeEvent
   public static void onFall(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim.getType() == EntityType.ENDERMAN && victim.level().dimension() == Level.END && event.getSource().is(DamageTypeTags.IS_FALL)) {
         event.setAmount(fall(event.getAmount(), Mobs.level(victim)));
      }
   }
}
