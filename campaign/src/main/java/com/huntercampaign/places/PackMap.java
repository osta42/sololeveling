package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import com.huntercampaign.scenes.Stage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The finished map (docs/campaign/MAP.md) in the whole pack, "[pack map]" in the log: a real player comes from far off to each place.
 * Measured: the longest tick, the land newly made, who stands there; then, past the edge of the made land, whether the two kinds of land meet.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class PackMap {
   private static final boolean ON = System.getProperty("huntercampaign.pack", "").equals("map");
   private static final List<String> STOPS = List.of("town.square", "pit.gate", "c2.gate", "madder.square", "yard.gate", "c5.start", "c5.gate", "ash.edge", "ash.inn", "ash.street", "ash.shoal", "ash.foot", "vale.mouth", "keep.front", "keep.hall", "road.hill");
   /** From these places outwards, west or north, until land has to be made. */
   private static final List<String> EDGES = List.of("town.square", "c2.gate", "madder.square", "yard.gate", "c5.start");
   private static final int STAY = 300, FAR = 400;
   private static final Set<Long> MADE = new HashSet<>();
   private static ServerPlayer hunter;
   private static ServerLevel level;
   private static int stop = -1, edge = -1, out, waited, counted, made, faults;
   private static long began, longest, sum;
   private static String at = "";
   /** For the client: where to look, what picture to take, whether it is over. */
   public static volatile Vec3 look;
   public static volatile String picture = "", step = "", result = "";
   public static volatile boolean over;

   private PackMap() {
   }

   private static void log(String what, Object... with) {
      Campaign.LOG.info("[pack map] " + what, with);
   }

   @SubscribeEvent
   public static void onChunk(ChunkEvent.Load event) {
      if (ON && event.isNewChunk() && event.getLevel() instanceof ServerLevel where && where.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
         made++;
         MADE.add(event.getChunk().getPos().toLong());
      }
   }

   public static void begin(ServerPlayer player) {
      hunter = player;
      level = player.serverLevel();
      at = step = "the cart, as a new hunter wakes";
      log("the hunter is at {}, {} chunks newly made while the world was opened", player.blockPosition().toShortString(), made);
   }

   @SubscribeEvent
   public static void before(ServerTickEvent.Pre event) {
      began = System.nanoTime();
      if (!ON || hunter == null || over) {
         return;
      }
      waited++;
      if (edge < 0) {
         arrive();
      } else {
         outwards();
      }
   }

   @SubscribeEvent
   public static void after(ServerTickEvent.Post event) {
      if (ON && hunter != null) {
         long took = System.nanoTime() - began;
         longest = Math.max(longest, took);
         sum += took;
         counted++;
      }
   }

   private static void told() {
      log("arrival at {}: longest tick {} ms, middle {} ms over {} ticks, {} chunks newly made", at, longest / 1000000L, String.format(java.util.Locale.ROOT, "%.1f", sum / 1e6 / Math.max(1, counted)), counted, made);
      longest = sum = counted = made = 0;
   }

   private static void arrive() {
      if (waited == STAY - 60) {
         picture = "map-" + at;
      }
      if (waited < STAY) {
         return;
      }
      waited = 0;
      faults += made > 0 ? 1 : 0;
      told();
      Map<String, Integer> who = new TreeMap<>();
      level.getEntitiesOfClass(Entity.class, hunter.getBoundingBox().inflate(100.0), one -> one != hunter && !(one instanceof Animal)).forEach(one -> who.merge(BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()).toString(), 1, Integer::sum));
      log("who is there besides animals: {}", who);
      if (stop < 0) { // the story must not fetch the hunter back to the cart, nor the fog throw them out
         hunter.setGameMode(GameType.CREATIVE);
         log("the story is set to its end: {}", Stage.jump(hunter, "end", ""));
      }
      if (++stop >= STOPS.size()) {
         edge = 0;
         out = 0;
         next();
         return;
      }
      Spots.Spot to = Spots.get(level, STOPS.get(stop));
      at = step = STOPS.get(stop);
      if (to == null) {
         log("FAIL no spot {}", at);
         faults++;
         return;
      }
      longest = sum = counted = made = 0;
      go(to.at());
      look = to.at().add(-Math.sin(Math.toRadians(to.yaw())) * 20.0, 2.0, Math.cos(Math.toRadians(to.yaw())) * 20.0);
   }

   private static void go(Vec3 to) {
      hunter.teleportTo(level, to.x, to.y, to.z, hunter.getYRot(), hunter.getXRot());
   }

   // ---------------------------------------------------------------- past the edge

   private static void next() {
      waited = 0;
      if (edge >= EDGES.size()) {
         over = true;
         result = (faults == 0 ? "PASSED" : "FAILED") + " map: " + faults + " places with new land or without a spot";
         log(result);
         return;
      }
      out++;
      Vec3 from = Spots.get(level, EDGES.get(edge)).at();
      at = step = "the edge beyond " + EDGES.get(edge);
      double x = from.x - out * 96.0, y = 200.0;
      hunter.getAbilities().flying = true;
      hunter.onUpdateAbilities();
      go(new Vec3(x, y, from.z));
      look = new Vec3(x - 90.0, 70.0, from.z);
      longest = sum = counted = made = 0;
   }

   private static void outwards() {
      if (waited == 60 && made == 0 && out < 14) { // all of this was there already
         next();
         return;
      }
      if (waited == FAR - 60) {
         picture = "map-" + at;
      }
      if (waited < FAR) {
         return;
      }
      told();
      seam();
      edge++;
      out = 0;
      next();
   }

   /** How high the steps in the ground are where made land meets new land, and a few blocks inside the made land for comparison. */
   private static void seam() {
      List<Integer> there = new ArrayList<>(), inside = new ArrayList<>();
      ChunkPos mid = hunter.chunkPosition();
      int[][] sides = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      String worst = "";
      int most = -1;
      for (int cx = mid.x - 12; cx <= mid.x + 12; cx++) {
         for (int cz = mid.z - 12; cz <= mid.z + 12; cz++) {
            LevelChunk old = level.getChunkSource().getChunkNow(cx, cz);
            if (old == null || MADE.contains(ChunkPos.asLong(cx, cz))) {
               continue;
            }
            for (int[] side : sides) {
               LevelChunk fresh = level.getChunkSource().getChunkNow(cx + side[0], cz + side[1]);
               if (fresh == null || !MADE.contains(ChunkPos.asLong(cx + side[0], cz + side[1]))) {
                  continue;
               }
               for (int i = 0; i < 16; i++) {
                  int x = side[0] == 0 ? i : side[0] > 0 ? 15 : 0, z = side[1] == 0 ? i : side[1] > 0 ? 15 : 0;
                  int step = Math.abs(top(old, x, z) - top(fresh, side[0] == 0 ? x : 15 - x, side[1] == 0 ? z : 15 - z));
                  there.add(step);
                  if (step > most) {
                     most = step;
                     worst = (cx * 16 + x) + ", " + (cz * 16 + z);
                  }
                  inside.add(Math.abs(top(old, side[0] == 0 ? i : 7, side[1] == 0 ? i : 7) - top(old, side[0] == 0 ? i : 8, side[1] == 0 ? i : 8)));
               }
            }
         }
      }
      log("seam at {}: {} columns; {}; inside the made land: {}; the highest step {} at {}", at, there.size(), steps(there), steps(inside), most, worst);
   }

   private static int top(LevelChunk chunk, int x, int z) {
      return chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
   }

   private static String steps(List<Integer> all) {
      if (all.isEmpty()) {
         return "nothing to compare";
      }
      double middle = all.stream().mapToInt(Integer::intValue).average().orElse(0.0);
      long high = all.stream().filter(one -> one > 4).count();
      return String.format(java.util.Locale.ROOT, "steps of %.2f blocks on average, %.1f%% higher than 4", middle, 100.0 * high / all.size());
   }
}
