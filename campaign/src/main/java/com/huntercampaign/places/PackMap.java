package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.Talk;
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
   /** From these places outwards, to all four sides, until land has to be made. */
   private static final List<String> EDGES = List.of("town.square", "c2.gate", "madder.square", "yard.gate", "c5.start");
   private static final int STAY = 300, FAR = 300;
   private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
   private static final Set<Long> MADE = new HashSet<>();
   private static final List<ChunkPos> NOW = new ArrayList<>();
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
         NOW.add(event.getChunk().getPos());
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
      if (!NOW.isEmpty() && hunter != null) {
         ChunkPos mid = hunter.chunkPosition();
         NOW.sort(java.util.Comparator.comparingInt(one -> one.getChessboardDistance(mid)));
         log("the new chunks are {} to {} chunks away from the hunter in {}: {}", NOW.getFirst().getChessboardDistance(mid), NOW.getLast().getChessboardDistance(mid), mid, NOW.subList(0, Math.min(NOW.size(), 45)));
      }
      NOW.clear();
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
      if (stop >= 0 && Spots.get(level, at) != null && hunter.position().distanceTo(Spots.get(level, at).at()) > 8.0) {
         log("FAIL the hunter did not stay at {} but is at {}", at, hunter.blockPosition().toShortString());
         faults++;
      }
      Map<String, Integer> who = new TreeMap<>();
      level.getEntitiesOfClass(Entity.class, hunter.getBoundingBox().inflate(100.0), one -> one != hunter && !(one instanceof Animal)).forEach(one -> who.merge(BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()).toString(), 1, Integer::sum));
      log("who is there besides animals: {}", who);
      if (stop < 0) { // the story must not fetch the hunter back to the cart, nor the fog throw them out
         hunter.setGameMode(GameType.CREATIVE);
         level.setDayTime(6000L);
         log("the story is set to its end: {}, now '{}'", Stage.jump(hunter, "c8_ring", "") && Steps.done(hunter, "c8_ring"), Steps.now(hunter));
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
      hunter.stopRiding();
      Talk.close(hunter);
      hunter.teleportTo(level, to.x, to.y, to.z, hunter.getYRot(), hunter.getXRot());
   }

   // ---------------------------------------------------------------- past the edge

   private static void next() {
      waited = 0;
      if (edge >= EDGES.size() * 4) {
         over = true;
         result = (faults == 0 ? "PASSED" : "FAILED") + " map: " + faults + " places with new land, without a spot or without the hunter";
         log(result);
         return;
      }
      out++;
      Vec3 from = Spots.get(level, EDGES.get(edge / 4)).at();
      int[] side = SIDES[edge % 4];
      at = step = "the edge beyond " + EDGES.get(edge / 4) + ", " + List.of("east", "west", "south", "north").get(edge % 4);
      double x = from.x + side[0] * out * 96.0, z = from.z + side[1] * out * 96.0, y = 200.0;
      hunter.getAbilities().flying = true;
      hunter.onUpdateAbilities();
      go(new Vec3(x, y, z));
      look = new Vec3(x + side[0] * 90.0, 70.0, z + side[1] * 90.0);
      longest = sum = counted = made = 0;
      NOW.clear();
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
      int wet = 0;
      String worst = "";
      int most = -1;
      for (int cx = mid.x - 12; cx <= mid.x + 12; cx++) {
         for (int cz = mid.z - 12; cz <= mid.z + 12; cz++) {
            LevelChunk old = level.getChunkSource().getChunkNow(cx, cz);
            if (old == null || MADE.contains(ChunkPos.asLong(cx, cz))) {
               continue;
            }
            for (int[] side : SIDES) {
               LevelChunk fresh = level.getChunkSource().getChunkNow(cx + side[0], cz + side[1]);
               if (fresh == null || !MADE.contains(ChunkPos.asLong(cx + side[0], cz + side[1]))) {
                  continue;
               }
               for (int i = 0; i < 16; i++) {
                  int x = side[0] == 0 ? i : side[0] > 0 ? 15 : 0, z = side[1] == 0 ? i : side[1] > 0 ? 15 : 0;
                  int step = Math.abs(top(old, x, z) - top(fresh, side[0] == 0 ? x : 15 - x, side[1] == 0 ? z : 15 - z));
                  if (!old.getFluidState(x, top(old, x, z), z).isEmpty() && step == 0) { // open water is level everywhere
                     wet++;
                     continue;
                  }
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
      log("seam at {}: {} columns on land, {} on water; {}; inside the made land: {}; the highest step {} at {}", at, there.size(), wet, steps(there), steps(inside), most, worst);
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
