package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

/** The Casting Yard as a place (docs/campaign/CHAPTER-4.md): builds it into the land, keeps what has become of it, and says where everything is. */
public final class Chapter4Yard {
   /** Seed 3220; the height is found when it is built. */
   static final BlockPos LAND = new BlockPos(-13310, 0, 850);
   static final int WAY = -150;

   private Chapter4Yard() {
   }

   static void init() {
      Places.ALL.put("yard", level -> build(level, LAND, false));
   }

   /** Builds it. flat: lays a field of its own first (for tests; the height of middle is then the floor). Gives the count of blocks changed. */
   static int build(ServerLevel level, BlockPos middle, boolean flat) {
      long start = System.nanoTime();
      Kept kept = kept(level);
      if (kept.land.length == 0 || kept.zero.getX() != middle.getX() || kept.zero.getZ() != middle.getZ()) {
         int floor = middle.getY();
         if (flat) {
            field(level, middle);
         } else {
            floor = floor(level, middle);
         }
         kept.zero = middle.atY(floor);
         kept.land = heights(level, kept.zero, Chapter4Shape.R, false);
         kept.wayHigh = dry(level, kept.zero.getX() + WAY, kept.zero.getZ() + 2) - kept.zero.getY();
         kept.way = heights(level, kept.zero.offset(WAY, kept.wayHigh, 2), Chapter4Way.R, true);
         kept.road = new int[0];
         kept.stage = Chapter4Works.VEILED;
         kept.glow = kept.runs = 0;
         kept.setDirty();
      }
      Chapter4Works works = works(kept);
      works.all();
      works.fell(level);
      int changed = works.write(level);
      Chapter4Way way = new Chapter4Way(kept.zero.offset(WAY, kept.wayHigh, 2), kept.way);
      way.all();
      way.fell(level);
      changed += way.write(level);
      trail(level, kept);
      spots(level, works, way);
      Campaign.LOG.info("[yard] built at {}: {} blocks changed, {} ms {}", kept.zero.toShortString(), changed, (System.nanoTime() - start) / 1000000, changed < 21 ? works.last + " " + way.last : "");
      return changed;
   }

   private static Chapter4Works works(Kept kept) {
      return new Chapter4Works(kept.zero, kept.land, kept.stage, kept.glow, kept.runs);
   }

   /** The floor lies where most of the ground lies, and where the road from the west can still come down to it. */
   private static int floor(ServerLevel level, BlockPos middle) {
      java.util.List<Integer> all = new java.util.ArrayList<>();
      for (int u = -48; u <= 48; u += 6) {
         for (int v = -44; v <= 44; v += 6) {
            all.add(Chapter4Kit.ground(level, middle.getX() + u, middle.getZ() + v));
         }
      }
      java.util.Collections.sort(all);
      int west = Chapter4Kit.ground(level, middle.getX() - Chapter4Shape.R, middle.getZ() + Chapter4Shape.road(-Chapter4Shape.R));
      return Math.clamp(all.get(all.size() * 2 / 5), west - 20, west + 14);
   }

   /** The ground, or the face of the water over it: a road does not go through a pool. */
   private static int dry(ServerLevel level, int x, int z) {
      int y = Chapter4Kit.ground(level, x, z);
      while (!level.getFluidState(new BlockPos(x, y + 1, z)).isEmpty()) {
         y++;
      }
      return y;
   }

   private static int[] heights(ServerLevel level, BlockPos zero, int r, boolean wet) {
      int w = 2 * r + 1;
      int[] land = new int[w * w];
      for (int u = -r; u <= r; u++) {
         for (int v = -r; v <= r; v++) {
            land[(u + r) * w + v + r] = (wet ? dry(level, zero.getX() + u, zero.getZ() + v) : Chapter4Kit.ground(level, zero.getX() + u, zero.getZ() + v)) - zero.getY();
         }
      }
      return land;
   }

   private static void field(ServerLevel level, BlockPos middle) {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int u = -190; u <= 92; u++) {
         for (int v = -92; v <= 92; v++) {
            if (u < -92 && Math.abs(v) > 42) {
               continue;
            }
            for (int h = -4; h <= 0; h++) {
               level.setBlock(p.set(middle.getX() + u, middle.getY() + h, middle.getZ() + v), (h == 0 ? Blocks.COARSE_DIRT : Blocks.STONE).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
         }
      }
   }

   /** The road between the cutting and the rim. The yard may lie fifty blocks higher: the road then winds up the slope, half a block a step, and is remembered as it was first laid. */
   private static void trail(ServerLevel level, Kept kept) {
      BlockPos zero = kept.zero;
      if (kept.road.length == 0) {
         kept.road = wind(level, zero);
         kept.setDirty();
      }
      int n = kept.road.length / 3;
      java.util.Map<Long, double[]> cells = new java.util.TreeMap<>();
      for (int i = 0; i < n; i++) {
         for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
               double far = Math.hypot(a, b);
               if (far < 1.6) {
                  long key = (long)(kept.road[i * 3] + a) << 32 | kept.road[i * 3 + 1] + b & 0xFFFFFFFFL;
                  double[] had = cells.get(key);
                  if (had == null || far < had[0]) {
                     cells.put(key, new double[] {far, kept.road[i * 3 + 2]});
                  }
               }
            }
         }
      }
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      cells.forEach((key, cell) -> {
         int u = (int)(key >> 32), v = (int)(long)key, twice = (int)cell[1], h = Math.floorDiv(twice, 2);
         double c = Chapter4Kit.chance(u, 3, v, 211);
         lay(level, p.set(zero.getX() + u, zero.getY() + h, zero.getZ() + v), (c > 0.55 ? Blocks.PACKED_MUD : c > 0.25 ? Blocks.GRAVEL : Blocks.COARSE_DIRT).defaultBlockState());
         for (int down = 1; down < 24; down++) { // stands on something
            p.setY(zero.getY() + h - down);
            if (level.getBlockState(p).isFaceSturdy(level, p, net.minecraft.core.Direction.UP) && down > 1) {
               break;
            }
            lay(level, p, Chapter4Shape.rock(u, h - down, v));
         }
         boolean half = Math.floorMod(twice, 2) == 1;
         for (int up = 1; up <= 5; up++) {
            p.setY(zero.getY() + h + up);
            lay(level, p, up == 1 && half ? Blocks.MUD_BRICK_SLAB.defaultBlockState() : Blocks.AIR.defaultBlockState());
         }
         int over = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, zero.getX() + u, zero.getZ() + v) - zero.getY() - h;
         for (int up = 6; up <= over && over <= 15; up++) { // a cutting, not a hole
            lay(level, p.setY(zero.getY() + h + up), Blocks.AIR.defaultBlockState());
         }
         for (int up = 6; up < 26; up++) { // and no tree hangs over it in the air
            p.setY(zero.getY() + h + up);
            BlockState there = level.getBlockState(p);
            if (there.is(net.minecraft.tags.BlockTags.LOGS) || there.is(net.minecraft.tags.BlockTags.LEAVES)) {
               lay(level, p, Blocks.AIR.defaultBlockState());
            }
         }
      });
   }

   private static void lay(ServerLevel level, BlockPos p, BlockState state) {
      if (level.getBlockState(p) != state) {
         level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
      }
   }

   /** The cheapest way up, steepness counted dearly: u, v and twice the height of every step. */
   private static int[] wind(ServerLevel level, BlockPos zero) {
      int u0 = WAY + Chapter4Way.R + 1, u1 = -Chapter4Shape.R - 1, side = 84, w = u1 - u0 + 1, d = 2 * side + 1;
      int fromV = 2 + Chapter4Way.road(Chapter4Way.R), toV = Chapter4Shape.road(-Chapter4Shape.R);
      int[] high = new int[w * d], back = new int[w * d];
      for (int a = 0; a < w; a++) {
         for (int b = 0; b < d; b++) {
            high[a * d + b] = dry(level, zero.getX() + u0 + a, zero.getZ() + b - side) - zero.getY();
         }
      }
      double[] cost = new double[w * d];
      java.util.Arrays.fill(cost, 1.0E9);
      int first = fromV + side, last = (w - 1) * d + toV + side;
      java.util.PriorityQueue<double[]> open = new java.util.PriorityQueue<>(java.util.Comparator.comparingDouble(o -> o[0]));
      cost[first] = 0.0;
      back[first] = -1;
      open.add(new double[] {0.0, first});
      while (!open.isEmpty()) {
         double[] o = open.poll();
         int at = (int)o[1], a = at / d, b = at % d;
         if (at == last) {
            break;
         }
         if (o[0] > cost[at]) {
            continue;
         }
         for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
               int a1 = a + x, b1 = b + y;
               if (x == 0 && y == 0 || a1 < 0 || b1 < 0 || a1 >= w || b1 >= d) {
                  continue;
               }
               double far = Math.hypot(x, y), steep = Math.abs(high[a1 * d + b1] - high[at]) / far, more = o[0] + far * (1.0 + 14.0 * Math.max(0.0, steep - 0.35));
               if (more < cost[a1 * d + b1]) {
                  cost[a1 * d + b1] = more;
                  back[a1 * d + b1] = at;
                  open.add(new double[] {more, a1 * d + b1});
               }
            }
         }
      }
      java.util.List<int[]> way = new java.util.ArrayList<>();
      for (int at = last; at >= 0; at = back[at]) {
         int[] here = {u0 + at / d, at % d - side, high[at]};
         if (!way.isEmpty()) { // the strides of two are filled in
            int[] next = way.getFirst();
            if (Math.max(Math.abs(next[0] - here[0]), Math.abs(next[1] - here[1])) > 1) {
               way.addFirst(new int[] {Math.floorDiv(next[0] + here[0], 2), Math.floorDiv(next[1] + here[1], 2), Math.floorDiv(next[2] + here[2], 2)});
            }
         }
         way.addFirst(here);
      }
      int n = way.size();
      double rise = Math.abs(way.getLast()[2] - way.getFirst()[2]), most = Math.max(0.5, rise / (n - 1) * 1.1);
      double[] there = new double[n], again = new double[n];
      there[0] = way.getFirst()[2];
      again[n - 1] = way.getLast()[2];
      for (int i = 1; i < n; i++) {
         there[i] = Math.clamp(way.get(i)[2], there[i - 1] - most, there[i - 1] + most);
         again[n - 1 - i] = Math.clamp(way.get(n - 1 - i)[2], again[n - i] - most, again[n - i] + most);
      }
      int[] road = new int[n * 3];
      for (int i = 0; i < n; i++) {
         double t = i / (double)(n - 1);
         road[i * 3] = way.get(i)[0];
         road[i * 3 + 1] = way.get(i)[1];
         road[i * 3 + 2] = (int)Math.round(2.0 * (there[i] * (1.0 - t) + again[i] * t));
      }
      Campaign.LOG.info("[yard] the road up: {} steps for {} blocks", n, (int)rise);
      return road;
   }

   // ---------------------------------------------------------------- what becomes of it

   static BlockPos zero(ServerLevel level) {
      return kept(level).zero;
   }

   static boolean built(ServerLevel level) {
      return kept(level).land.length > 0;
   }

   static int stage(ServerLevel level) {
      return kept(level).stage;
   }

   /** Another state of what hangs in the cradle and of the runs: only the middle of the yard is written again. */
   static void stage(ServerLevel level, int stage, int glow, int runs) {
      Kept kept = kept(level);
      if (kept.land.length == 0 || kept.stage == stage && kept.glow == glow && kept.runs == runs) {
         return;
      }
      kept.stage = stage;
      kept.glow = glow;
      kept.runs = runs;
      kept.setDirty();
      Chapter4Works works = works(kept);
      works.all();
      works.write(level, -4, -1, -30, 30, 32, 30);
   }

   private static Kept kept(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(Kept.FACTORY, "hunter_campaign_yard");
   }

   // ---------------------------------------------------------------- where everything is

   private static void spot(ServerLevel level, Chapter4Kit kit, String name, double u, int h, double v, float yaw) {
      Spots.set(level, "yard." + name, new Vec3(kit.zero.getX() + u + 0.5, kit.zero.getY() + h + 1, kit.zero.getZ() + v + 0.5), yaw);
   }

   private static void on(ServerLevel level, Chapter4Shape s, String name, int u, int v, float yaw) {
      spot(level, s, name, u, s.high(u, v), v, yaw);
   }

   private static void way(ServerLevel level, Chapter4Way s, String name, int u, int v, float yaw) {
      spot(level, s, name, u, s.high(u, v), v, yaw);
   }

   /** Where the four hundred stand, those of them that are seen: u, v, yaw, what they do (see {@link Chapter4Crew}). */
   static final int[][] HANDS = {
      {-40, -10, -120, 0}, {-27, -18, 60, 1}, {-44, -24, -60, 0}, {-33, -7, 180, 2}, {-9, -25, -60, 3}, {5, -24, 90, 4}, {13, -30, -90, 3}, {30, -28, 90, 4}, {13, 27, -90, 3}, {30, 25, 90, 2}, {-10, 29, -90, 3}, {6, 24, 90, 4},
      {38, 20, 180, 5}, {32, 26, -90, 5}, {42, 3, -90, 1}, {-40, 25, 0, 6}, {-37, 16, 90, 7}, {-20, 27, 180, 8}, {-45, 12, -90, 8}, {-26, 28, 0, 7}, {33, -3, 90, 2}, {20, 18, 200, 9}, {9, -17, 0, 9}, {-46, -12, -90, 9}};

   /** Who walks to and fro with something: from u, v to u, v. */
   static final int[][] HAULS = {{-34, -14, 4, -24}, {-33, -8, 2, 24}, {34, 20, 17, 26}, {-36, 23, -24, 10}, {29, -24, 32, 2}, {-46, 2, -32, -14}};

   private static boolean free(ServerLevel level, String spot) {
      Vec3 p = Spots.get(level, spot).at();
      net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(p.x - 0.3, p.y + 0.02, p.z - 0.3, p.x + 0.3, p.y + 1.8, p.z + 0.3);
      return level.noCollision(box) && !level.noCollision(box.move(0.0, -0.4, 0.0));
   }

   private static void spots(ServerLevel level, Chapter4Works s, Chapter4Way w) {
      way(level, w, "way.start", -30, Chapter4Way.road(-30), -90);
      way(level, w, "way.carter", -15, Chapter4Way.road(-15) - 1, 90);
      way(level, w, "way.knot", -3, Chapter4Way.road(-3) + 1, 135);
      way(level, w, "way.cut", 9, Chapter4Way.road(9), -90);
      way(level, w, "way.wake", -10, Chapter4Way.road(-10), -90);
      way(level, w, "way.end", 31, Chapter4Way.road(31), -90);
      way(level, w, "way.greer", 29, Chapter4Way.road(29), 90);
      int[][] from = {{13, 8}, {6, -9}, {12, -9}, {17, 9}, {20, -8}, {4, 9}};
      for (int i = 0; i < from.length; i++) {
         way(level, w, "way.clinker." + (i + 1), from[i][0], from[i][1], from[i][1] > 0 ? 180 : 0);
      }
      on(level, s, "rim", -59, 8, -85);
      on(level, s, "gate", -62, Chapter4Shape.road(-62), -90);
      on(level, s, "foot", -43, 2, -90);
      on(level, s, "sorter", -30, -13, 0);
      on(level, s, "sorting", -30, -9, 180);
      on(level, s, "book", -42, 5, 0);
      on(level, s, "book.greer", -40, 4, 45);
      for (int i = 0; i < 4; i++) {
         int[] f = Chapter4Shape.FIRES[i];
         on(level, s, "fire." + (i + 1), f[0] - 4, -f[2] * 20, f[2] > 0 ? 180 : 0);
         on(level, s, "tap." + (i + 1), f[0] - 2, -f[2] * 24, f[2] > 0 ? 180 : 0);
         on(level, s, "bellows." + (i + 1), f[0] - 13, f[1] + f[2] * 2, -90);
         on(level, s, "boy." + (i + 1), f[0] - 12, f[1] + f[2] * 5, f[2] > 0 ? 180 : 0);
      }
      on(level, s, "floor", Chapter4Shape.FU, Chapter4Shape.FV, -90);
      on(level, s, "floor.you", Chapter4Shape.FU - 5, 0, -90);
      on(level, s, "floor.greer", Chapter4Shape.FU + 5, 0, 90);
      on(level, s, "wake", Chapter4Shape.FU - 11, 3, -105);
      on(level, s, "edge", Chapter4Shape.FU - 15, -2, -90);
      spot(level, s, "pin", -1, 1, 0, 90);
      on(level, s, "pin.tess", -4, 0, 90);
      on(level, s, "under", -4, 4, -70);
      spot(level, s, "lip", 1, 1, -3, 90);
      on(level, s, "crane", 27, 18, 180);
      on(level, s, "rigger", 31, 17, 120);
      spot(level, s, "crane.top", 27, Chapter4Works.BEAM + 1, 14, 90);
      spot(level, s, "crane.rope", 14, Chapter4Works.BEAM + 1, 14, 180);
      for (int i = 0; i < 12; i++) {
         spot(level, s, "table." + (i + 1), -37 + i / 2 * 2 + (i / 2 > 2 ? 1 : 0), 0, i % 2 == 0 ? 18 : 22, i % 2 == 0 ? 0 : 180);
      }
      on(level, s, "table", -33, 15, 0);
      on(level, s, "pot", -42, 26, 180);
      on(level, s, "house.foot", -12, -35, 90);
      spot(level, s, "house.door", -30, 7, -34, 180);
      spot(level, s, "house.bench", -26, 7, -33, 0);
      spot(level, s, "house.in", -31, 7, -39, 0);
      on(level, s, "tips", 36, -19, -45);
      on(level, s, "tips.tess", 27, -15, -60);
      on(level, s, "tips.rest", 33, -13, 45);
      int[][] tips = {{42, -28}, {45, -20}, {40, -13}, {34, -30}, {47, -27}, {44, -12}, {38, -33}};
      for (int i = 0; i < tips.length; i++) {
         on(level, s, "tips.clinker." + (i + 1), tips[i][0], tips[i][1], 90);
      }
      on(level, s, "cold", 38, 14, -90);
      spot(level, s, "cold.in", 54, 0, 14, -90);
      int[][] sleeps = {{53, 7, -1}, {53, 13, -1}, {53, 19, -1}, {59, 7, -1}, {59, 13, -1}, {59, 19, -1}};
      for (int i = 0; i < sleeps.length; i++) {
         spot(level, s, "cold.sleeper." + (i + 1), sleeps[i][0] + 0.5, sleeps[i][2], sleeps[i][1], 90);
      }
      spot(level, s, "cold.arch", 57, 0, 5, 180);
      spot(level, s, "cold.wake", 57, 0, 7, 180);
      spot(level, s, "cold.beast", 70, Chapter4Works.DEEP, -12, 90);
      spot(level, s, "cold.middle", 63, Chapter4Works.DEEP, -12, 180);
      spot(level, s, "cold.greer", 61, Chapter4Works.DEEP, -9, -90);
      spot(level, s, "cold.tin", 69, Chapter4Works.DEEP, -2, -90);
      for (int i = 0; i < HANDS.length; i++) {
         on(level, s, "hand." + (i + 1), HANDS[i][0], HANDS[i][1], HANDS[i][2]);
      }
      for (int i = 0; i < HAULS.length; i++) {
         on(level, s, "haul." + (i + 1) + ".a", HAULS[i][0], HAULS[i][1], 90);
         on(level, s, "haul." + (i + 1) + ".b", HAULS[i][2], HAULS[i][3], -90);
      }
      for (int i = 0; i < 24; i++) { // round the casting floor, for who watches
         double a = Math.toRadians(62 + 236.0 * i / 23);
         int u = Chapter4Shape.FU + (int)Math.round(Math.cos(a) * (17.4 + i % 2)), v = (int)Math.round(Math.sin(a) * (17.4 + i % 2));
         float yaw = (float)Math.toDegrees(Math.atan2(-v, Chapter4Shape.FU - u)) - 90.0F;
         on(level, s, "round." + (i + 1), u, v, yaw);
         for (int n = 1; n < 30 && !free(level, "yard.round." + (i + 1)); n++) { // something stands there: a step further out or to the side
            double b = a + (n % 5 - 2) * 0.05, far = 17.0 + n / 5;
            on(level, s, "round." + (i + 1), Chapter4Shape.FU + (int)Math.round(Math.cos(b) * far), (int)Math.round(Math.sin(b) * far), yaw);
         }
      }
      int[][] over = {{-3, -19}, {28, -14}, {30, 12}, {-4, 19}, {20, -20}, {18, 20}};
      for (int i = 0; i < over.length; i++) {
         on(level, s, "run.clinker." + (i + 1), over[i][0], over[i][1], 0);
      }
   }

   /** The land as it was before the first build, and what has happened to the yard since. */
   private static final class Kept extends SavedData {
      static final Factory<Kept> FACTORY = new Factory<>(Kept::new, Kept::load);
      BlockPos zero = BlockPos.ZERO;
      int[] land = {}, way = {}, road = {};
      int stage, glow, runs, wayHigh;

      static Kept load(CompoundTag tag, HolderLookup.Provider lookup) {
         Kept kept = new Kept();
         kept.zero = BlockPos.of(tag.getLong("zero"));
         kept.land = tag.getIntArray("land");
         kept.way = tag.getIntArray("way");
         kept.road = tag.getIntArray("road");
         kept.wayHigh = tag.getInt("wayHigh");
         kept.stage = tag.getInt("stage");
         kept.glow = tag.getInt("glow");
         kept.runs = tag.getInt("runs");
         return kept;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
         tag.putLong("zero", this.zero.asLong());
         tag.putIntArray("land", this.land);
         tag.putIntArray("way", this.way);
         tag.putIntArray("road", this.road);
         tag.putInt("wayHigh", this.wayHigh);
         tag.putInt("stage", this.stage);
         tag.putInt("glow", this.glow);
         tag.putInt("runs", this.runs);
         return tag;
      }
   }
}
