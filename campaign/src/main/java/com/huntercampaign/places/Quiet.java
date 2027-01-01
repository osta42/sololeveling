package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/**
 * No monster of the night comes up by itself within 56 blocks of a place where the story of chapters 1 to 5 stands: the pack has
 * some hundred kinds, and they stood in Threescore's square beside the people (docs/campaign/PACK.md). The land between the places
 * keeps its monsters, and so does everything behind the wall of fog. What the story itself sends is not asked here.
 */
@EventBusSubscriber(modid = Campaign.MODID)
final class Quiet {
   private static final double NEAR = 56.0;
   private static final Set<String> WILD = Set.of("ash", "vale", "keep", "lift", "c6", "c7", "c8");

   private Quiet() {
   }

   @SubscribeEvent
   public static void onSpawn(MobSpawnEvent.PositionCheck event) {
      MobSpawnType type = event.getSpawnType();
      if (event.getEntity() instanceof Enemy && (type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION || type == MobSpawnType.PATROL || type == MobSpawnType.REINFORCEMENT)
         && event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && story(level, event.getX(), event.getZ())) {
         event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
      }
   }

   private static double[] places = {};
   private static long asked = -1L;

   static boolean story(ServerLevel level, double x, double z) {
      long now = level.getGameTime() / 100L; // asked for every monster that wants to come: the list is made anew every five seconds
      if (now != asked) {
         asked = now;
         places = Spots.under(level, "").entrySet().stream().filter(one -> !WILD.contains(one.getKey().split("\\.")[0])).flatMapToDouble(one -> java.util.stream.DoubleStream.of(one.getValue().at().x, one.getValue().at().z)).toArray();
      }
      for (int i = 0; i < places.length; i += 2) {
         double dx = places[i] - x, dz = places[i + 1] - z;
         if (dx * dx + dz * dz < NEAR * NEAR) {
            return true;
         }
      }
      return false;
   }
}
