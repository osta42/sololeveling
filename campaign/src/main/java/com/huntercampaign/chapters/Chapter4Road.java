package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter4Kit.*;

import com.huntercampaign.Campaign;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The road from the cutting up to the yard. The yard may lie fifty blocks higher: the road then goes to and fro across the slope,
 * half a block a step, with a level place at each bend where there is something to stop for. It is remembered as it was first laid.
 */
final class Chapter4Road {
   private static final int FROM = Chapter4Yard.WAY + Chapter4Way.R + 1, TO = -Chapter4Shape.R - 1, SIDE = 84, W = TO - FROM + 1, D = 2 * SIDE + 1;

   private static int laid;

   private Chapter4Road() {
   }

   static int build(ServerLevel level, Chapter4Yard.Kept kept) {
      laid = 0;
      BlockPos zero = kept.zero;
      if (kept.road.length == 0) {
         plan(level, kept);
         kept.setDirty();
      }
      int n = kept.road.length / 3;
      Map<Long, double[]> cells = new TreeMap<>();
      for (int i = 0; i < n; i++) {
         for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
               double far = Math.hypot(a, b);
               if (far < 1.6) {
                  long key = key(kept.road[i * 3] + a, kept.road[i * 3 + 1] + b);
                  double[] had = cells.get(key);
                  if (had == null || far < had[0]) {
                     cells.put(key, new double[] {far, kept.road[i * 3 + 2]});
                  }
               }
            }
         }
      }
      cells.forEach((key, cell) -> {
         int u = (int)(key >> 32), v = (int)(long)key, twice = (int)cell[1], h = Math.floorDiv(twice, 2);
         double c = chance(u, 3, v, 211);
         ground(level, zero, u, h, v, c > 0.55 ? Blocks.PACKED_MUD : c > 0.25 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
         if (Math.floorMod(twice, 2) == 1) {
            lay(level, zero, u, h + 1, v, of(Blocks.MUD_BRICK_SLAB));
         }
      });
      Chapter4Cloth cloth = new Chapter4Cloth();
      for (int i = 0; i + 3 < kept.turns.length; i += 4) {
         int u = kept.turns[i], h = kept.turns[i + 1], v = kept.turns[i + 2], out = kept.turns[i + 3];
         for (int a = -5; a <= 5; a++) { // a level place on the outside of the bend
            for (int b = 1; b <= 9; b++) {
               if (!cells.containsKey(key(u + a, v + out * b)) && Math.hypot(a / 5.5, (b - 2) / 7.5) < 1.0) {
                  double c = chance(u + a, 4, v + out * b, 212);
                  ground(level, zero, u + a, h, v + out * b, c > 0.7 ? Blocks.GRAVEL : c > 0.3 ? Blocks.COARSE_DIRT : Blocks.PODZOL);
               }
            }
         }
         slope(level, zero, cells, u, h, v, out);
         if (i == 0) {
            pans(level, zero, cloth, u, h, v, out);
         } else {
            spring(level, zero, cloth, u, h, v, out);
         }
      }
      if (n > 60) {
         wayside(level, zero, kept, cells, cloth);
      }
      Chapter4Cloth.write(level, zero, cloth, "road", new AABB(zero).inflate(6.0, 70.0, 92.0).expandTowards(-130.0, 0.0, 0.0));
      spots(level, kept);
      return laid;
   }

   private static long key(int u, int v) {
      return (long)u << 32 | v & 0xFFFFFFFFL;
   }

   private static void lay(ServerLevel level, BlockPos zero, int u, int h, int v, BlockState state) {
      BlockPos p = zero.offset(u, h, v);
      if (level.getBlockState(p) != state) {
         laid++;
         level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
      }
   }

   private static void lay(ServerLevel level, BlockPos zero, int u, int h, int v, Block block) {
      lay(level, zero, u, h, v, block.defaultBlockState());
   }

   /** One column of made ground: stands on something, and there is air over it. */
   private static void ground(ServerLevel level, BlockPos zero, int u, int h, int v, Block top) {
      lay(level, zero, u, h, v, top);
      for (int down = 1; down < 24; down++) {
         BlockPos p = zero.offset(u, h - down, v);
         if (level.getBlockState(p).isFaceSturdy(level, p, Direction.UP) && down > 1) {
            break;
         }
         lay(level, zero, u, h - down, v, Chapter4Shape.rock(u, h - down, v));
      }
      for (int up = 1; up <= 6; up++) {
         lay(level, zero, u, h + up, v, AIR);
      }
      int over = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, zero.getX() + u, zero.getZ() + v) - zero.getY() - h;
      for (int up = 7; up <= over && over <= 18; up++) { // a cutting, not a hole
         lay(level, zero, u, h + up, v, AIR);
      }
      for (int up = 7; up < 26; up++) { // and no tree hangs over it in the air
         BlockState there = level.getBlockState(zero.offset(u, h + up, v));
         if (there.is(BlockTags.LOGS) || there.is(BlockTags.LEAVES)) {
            lay(level, zero, u, h + up, v, AIR);
         }
      }
   }

   // ---------------------------------------------------------------- where it goes

   /** Straight, with one bend or with two: whichever lies best on the land and is long enough to be climbed half a block a step. */
   private static void plan(ServerLevel level, Chapter4Yard.Kept kept) {
      BlockPos zero = kept.zero;
      int[] high = new int[W * D];
      for (int a = 0; a < W; a++) {
         for (int b = 0; b < D; b++) {
            high[a * D + b] = Chapter4Yard.dry(level, zero.getX() + FROM + a, zero.getZ() + b - SIDE) - zero.getY();
         }
      }
      int fromV = 2 + Chapter4Way.road(Chapter4Way.R), toV = Chapter4Shape.road(-Chapter4Shape.R);
      int h0 = high[fromV + SIDE], h1 = high[(W - 1) * D + toV + SIDE];
      int[][] best = {{FROM, fromV}, {TO, toV}};
      double least = cost(high, best, h0, h1);
      for (int u1 = FROM + 4; u1 <= TO - 4; u1 += 2) {
         for (int v1 = -72; v1 <= 72; v1 += 3) {
            int[][] one = {{FROM, fromV}, {u1 - 3, v1}, {u1 + 3, v1}, {TO, toV}};
            double c = cost(high, one, h0, h1);
            if (c < least) {
               least = c;
               best = one;
            }
            for (int u2 = u1 + 8; u2 <= TO - 4; u2 += 2) {
               for (int v2 = -72; v2 <= 72; v2 += 3) {
                  if (Math.abs(v2 - v1) < 15) {
                     continue;
                  }
                  int[][] two = {{FROM, fromV}, {u1 - 3, v1}, {u1 + 3, v1}, {u2 - 3, v2}, {u2 + 3, v2}, {TO, toV}};
                  c = cost(high, two, h0, h1);
                  if (c < least) {
                     least = c;
                     best = two;
                  }
               }
            }
         }
      }
      List<int[]> way = new ArrayList<>();
      double[] tall = heights(best, h0, h1);
      for (int i = 0; i + 1 < best.length; i++) {
         int steps = steps(best, i);
         for (int k = i == 0 ? 0 : 1; k <= steps; k++) {
            double t = k / (double)steps;
            way.add(new int[] {(int)Math.round(best[i][0] + t * (best[i + 1][0] - best[i][0])), (int)Math.round(best[i][1] + t * (best[i + 1][1] - best[i][1])), (int)Math.round(2.0 * (tall[i] + t * (tall[i + 1] - tall[i])))});
         }
      }
      kept.road = way.stream().flatMapToInt(java.util.Arrays::stream).toArray();
      kept.turns = new int[(best.length - 2) / 2 * 4];
      StringBuilder said = new StringBuilder();
      for (int i = 1; i + 1 < best.length; i += 2) {
         int at = (i - 1) / 2 * 4;
         kept.turns[at] = (best[i][0] + best[i + 1][0]) / 2;
         kept.turns[at + 1] = (int)Math.round(tall[i]);
         kept.turns[at + 2] = best[i][1];
         kept.turns[at + 3] = best[i][1] > (best[i - 1][1] + best[i + 2][1]) / 2.0 ? 1 : -1;
         said.append(" bend at ").append(kept.turns[at]).append(' ').append(kept.turns[at + 1]).append(' ').append(kept.turns[at + 2]);
      }
      Campaign.LOG.info("[yard] the road up: {} steps for {} blocks, cost {},{}", way.size(), h1 - h0, (int)least, said);
   }

   private static int steps(int[][] way, int i) {
      return Math.max(1, Math.max(Math.abs(way[i + 1][0] - way[i][0]), Math.abs(way[i + 1][1] - way[i][1])));
   }

   /** How high each corner lies: level at the bends, even in between. */
   private static double[] heights(int[][] way, double h0, double h1) {
      double all = 0.0, at = 0.0;
      for (int i = 0; i + 1 < way.length; i += 2) {
         all += steps(way, i);
      }
      double[] high = new double[way.length];
      for (int i = 0; i < way.length; i++) {
         high[i] = i == 0 ? h0 : i == way.length - 1 ? h1 : Math.round(h0 + (h1 - h0) * at / all);
         if (i % 2 == 0 && i + 1 < way.length) {
            at += steps(way, i);
         }
      }
      return high;
   }

   private static double cost(int[] high, int[][] way, double h0, double h1) {
      double[] tall = heights(way, h0, h1);
      double cost = 0.0;
      for (int i = 0; i + 1 < way.length; i++) {
         int steps = steps(way, i);
         double steep = Math.abs(tall[i + 1] - tall[i]) / steps;
         cost += steps * 0.8 + Math.max(0.0, steep - 0.5) * steps * 200.0;
         for (int k = 0; k <= steps; k += 2) {
            double t = k / (double)steps, u = way[i][0] + t * (way[i + 1][0] - way[i][0]), v = way[i][1] + t * (way[i + 1][1] - way[i][1]);
            double off = Math.abs(high[((int)Math.round(u) - FROM) * D + (int)Math.round(v) + SIDE] - tall[i] - t * (tall[i + 1] - tall[i]));
            cost += 2.0 * (off + 0.12 * off * off);
         }
      }
      return cost;
   }

   // ---------------------------------------------------------------- what stands by it

   /** Where the place at a bend is cut into the hill, its back leans instead of standing like a wall. */
   private static void slope(ServerLevel level, BlockPos zero, Map<Long, double[]> cells, int u, int h, int v, int out) {
      for (int a = -10; a <= 10; a++) {
         for (int b = 1; b <= 16; b++) {
            double e = Math.hypot(a / 5.5, (b - 2) / 7.5);
            int x = u + a, z = v + out * b;
            if (e < 1.0 || e > 1.9 || cells.keySet().stream().anyMatch(key -> Math.abs((int)(key >> 32) - x) < 3 && Math.abs((int)(long)key - z) < 3)) {
               continue;
            }
            int high = h + 2 + (int)((e - 1.0) * 17.0 + 1.5 * chance(x, 7, z, 214)), there = Chapter4Kit.ground(level, zero.getX() + x, zero.getZ() + z) - zero.getY();
            if (there > high) {
               for (int at = there + 14; at > high; at--) {
                  BlockState state = level.getBlockState(zero.offset(x, at, z));
                  if (at <= there + 1 || state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)) {
                     lay(level, zero, x, at, z, AIR);
                  }
               }
               double c = chance(x, 8, z, 215);
               lay(level, zero, x, high, z, c > 0.6 ? of(Blocks.PODZOL) : c > 0.35 ? of(Blocks.COARSE_DIRT) : Chapter4Shape.rock(x, high, z));
            }
         }
      }
   }

   /** The first bend: a dead pine, hung with the pans, lids and kettles of everybody who would not carry theirs any further. */
   private static void pans(ServerLevel level, BlockPos zero, Chapter4Cloth cloth, int u, int h, int v, int out) {
      int z = v + out * 5;
      for (int i = 1; i <= 8; i++) {
         lay(level, zero, u, h + i, z, along(i < 3 ? Blocks.SPRUCE_WOOD : Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
      }
      BlockState[] pan = {of(Blocks.CAULDRON), of(Blocks.WAXED_COPPER_BULB), of(Blocks.IRON_TRAPDOOR), of(Blocks.CAULDRON), of(Blocks.WAXED_EXPOSED_COPPER_TRAPDOOR), of(Blocks.LANTERN), of(Blocks.WAXED_COPPER_TRAPDOOR), of(Blocks.WAXED_WEATHERED_COPPER_GRATE)};
      Vec3 foot = new Vec3(u + 0.5, h, z + 0.5);
      for (int i = 0; i < 9; i++) { // bare boughs, and something on each
         double w = i * 2.4 + 0.4, high = 4.0 + i * 0.55, far = 3.3 - i * 0.16;
         Vec3 from = foot.add(0, high, 0), to = foot.add(Math.cos(w) * far, high + 0.9, Math.sin(w) * far);
         cloth.pole(from, to, 0.2 - i * 0.008, Blocks.SPRUCE_LOG);
         for (int k = 0; k < 3; k++) {
            double size = 0.5 + 0.34 * chance(u + i, k, z, 221);
            cloth.hung(Chapter4Cloth.on(from, to, 0, 0.96 - 0.3 * k), 0.5 + 1.1 * chance(u + i, k, z, 222), pan[(i * 3 + k * 5) % pan.length], size, w + k);
         }
      }
      lay(level, zero, u - 3, h + 1, z, stair(Blocks.SPRUCE_STAIRS, O)); // somebody set a seat there
      lay(level, zero, u - 3, h + 1, z + 1, stair(Blocks.SPRUCE_STAIRS, O));
      lay(level, zero, u + 2, h + 1, z + out, Blocks.CAULDRON);
      lay(level, zero, u + 3, h + 1, z + out, of(Blocks.BARREL).setValue(BarrelBlock.FACING, Direction.UP));
      lay(level, zero, u + 3, h + 2, z + out, Blocks.LANTERN);
      lay(level, zero, u + 2, h + 1, z - out, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
      lay(level, zero, u - 1, h + 1, z + out * 2, Blocks.IRON_TRAPDOOR);
   }

   /** The second bend: warm water out of the rock into a basin of copper, a cloth over a bench, and a kettle for whoever comes. */
   private static void spring(ServerLevel level, BlockPos zero, Chapter4Cloth cloth, int u, int h, int v, int out) {
      int z = v + out * 6;
      Direction in = out > 0 ? S : N;
      for (int a = -1; a <= 5; a++) { // the rock it comes from
         for (int b = 2; b <= 4; b++) {
            double tall = 4.4 - Math.abs(a - 2) * 1.1 - Math.abs(b - 3) * 0.8 + chance(u + a, 1, z + b, 231);
            for (int i = 1; i <= tall; i++) {
               lay(level, zero, u + a, h + i, z + out * b, Chapter4Shape.rock(u + a, h + i * 2, z + b));
            }
         }
      }
      for (int a = 0; a <= 4; a++) { // the basin
         for (int b = -1; b <= 1; b++) {
            boolean rim = a == 0 || a == 4 || b == -1;
            lay(level, zero, u + a, h, z + out * b, Blocks.WAXED_EXPOSED_CUT_COPPER);
            lay(level, zero, u + a, h + 1, z + out * b, rim ? a == 2 ? of(Blocks.WAXED_WEATHERED_CUT_COPPER) : of(Blocks.WAXED_EXPOSED_CUT_COPPER) : of(Blocks.WATER));
         }
      }
      lay(level, zero, u + 2, h + 2, z + out * 2, top(Blocks.WAXED_CUT_COPPER_SLAB));
      cloth.pole(new Vec3(u + 2.5, h + 2.62, z + 0.5 + out * 1.4), new Vec3(u + 2.5, h + 2.5, z + 0.5 + out * 0.4), 0.3, Blocks.WAXED_WEATHERED_COPPER); // the spout
      for (int i = 0; i < 2; i++) {
         cloth.pole(new Vec3(u + 2.44 + i * 0.12, h + 2.42, z + 0.5 + out * 0.42), new Vec3(u + 2.44 + i * 0.12, h + 1.85, z + 0.5 + out * 0.3), 0.1, Blocks.LIGHT_BLUE_STAINED_GLASS);
      }
      // the bench under its cloth
      for (int b = -1; b <= 0; b++) {
         lay(level, zero, u - 4, h + 1, z + b, stair(Blocks.SPRUCE_STAIRS, O));
      }
      lay(level, zero, u - 4, h + 1, z + 1, Blocks.BARREL);
      lay(level, zero, u - 4, h + 2, z + 1, Blocks.LANTERN);
      lay(level, zero, u - 2, h + 1, z + out * 2, Blocks.CAMPFIRE);
      cloth.hung(new Vec3(u - 1.5, h + 3.6, z + 0.5 + out * 2), 0.9, of(Blocks.CAULDRON), 0.5, 0.4);
      cloth.pole(new Vec3(u - 2.4, h + 1, z + 0.5 + out * 2), new Vec3(u - 1.4, h + 3.8, z + 0.5 + out * 2), 0.11, Blocks.STRIPPED_SPRUCE_LOG);
      cloth.pole(new Vec3(u - 0.6, h + 1, z + 0.5 + out * 2), new Vec3(u - 1.6, h + 3.8, z + 0.5 + out * 2), 0.11, Blocks.STRIPPED_SPRUCE_LOG);
      cloth.pole(new Vec3(u - 1.5, h + 1, z + 1.3 + out * 2), new Vec3(u - 1.5, h + 3.8, z + 0.4 + out * 2), 0.11, Blocks.STRIPPED_SPRUCE_LOG);
      Vec3 a = new Vec3(u - 4.3, h + 3.9, z - 1.8);
      cloth.cloth(new Vec3[] {a, a.add(0.9, -0.3, 0), a.add(1.8, -0.4, 0), a.add(2.7, -0.3, 0)}, new Vec3(0, 0, 4), 4, 0.15, Blocks.LIGHT_BLUE_WOOL, Blocks.WHITE_WOOL);
      for (double x : new double[] {0, 2.7}) {
         for (double y : new double[] {0, 4}) {
            Vec3 top = a.add(x, x == 0 ? 0.2 : -0.1, y);
            cloth.pole(new Vec3(top.x, h + 1, top.z), top, 0.14, Blocks.STRIPPED_SPRUCE_LOG);
         }
      }
      cloth.stay(a.add(2.7, -0.3, 4), new Vec3(a.x + 3.2, h + 1, a.z + 4.9));
      cloth.stay(a.add(2.7, -0.3, 0), new Vec3(a.x + 3.2, h + 1, a.z - 0.9));
      lay(level, zero, u + 5, h + 1, z + out, of(Blocks.SPRUCE_FENCE));
      lay(level, zero, u + 5, h + 2, z + out, Blocks.LANTERN);
      lay(level, zero, u + 5, h + 1, z - out, facing(Blocks.SPRUCE_TRAPDOOR, in));
   }

   /** Between the bends: a lamp every so often, and half way a cart that lost its wheel under its load. */
   private static void wayside(ServerLevel level, BlockPos zero, Chapter4Yard.Kept kept, Map<Long, double[]> cells, Chapter4Cloth cloth) {
      int n = kept.road.length / 3;
      for (int i = 9; i < n - 6; i += 13) {
         int[] p = beside(level, zero, kept, cells, i, 2);
         if (p != null && !near(kept, p, 7.0)) {
            lay(level, zero, p[0], p[1] + 1, p[2], Blocks.SPRUCE_FENCE);
            lay(level, zero, p[0], p[1] + 2, p[2], Blocks.SPRUCE_FENCE);
            lay(level, zero, p[0], p[1] + 3, p[2], Blocks.LANTERN);
         }
      }
      for (int i : new int[] {n / 2, n / 2 + 3, n / 2 - 3, n / 2 + 6}) {
         int[] p = beside(level, zero, kept, cells, i, 3);
         if (p == null || near(kept, p, 11.0)) {
            continue;
         }
         int out = p[3];
         com.huntercampaign.places.Spots.set(level, "yard.cart", Vec3.atBottomCenterOf(zero).add(p[0], p[1] + 1, p[2]), out > 0 ? -90.0F : 90.0F);
         for (int a = -3; a <= 3; a++) {
            for (int b = 0; b <= 3; b++) {
               int x = p[0] + out * b, z = p[2] + a;
               if (!cells.containsKey(key(x, z))) {
                  ground(level, zero, x, p[1], z, chance(x, 6, z, 213) > 0.5 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
               }
            }
         }
         Vec3 mid = new Vec3(p[0] + 0.5 + out * 1.5, p[1] + 1, p[2] + 0.5);
         for (int b = 0; b < 4; b++) { // the bed has gone down on one side
            double x = -0.9 + 0.6 * b;
            cloth.pole(mid.add(x * 0.9, 0.35 + 0.17 * b, -1.7), mid.add(x * 0.9, 0.5 + 0.17 * b, 1.7), 0.3, Blocks.SPRUCE_PLANKS);
         }
         for (int side : new int[] {-1, 1}) { // one wheel stands, the other lies there
            Vec3 hub = side > 0 ? mid.add(1.25, 0.85, 0.2) : mid.add(-1.9, 0.1, 0.9);
            for (int k = 0; k < 10; k++) {
               double w = Math.PI * 2.0 * k / 10.0, w2 = Math.PI * 2.0 * (k + 1) / 10.0;
               Vec3 x = new Vec3(0, 0, 0.78), y = side > 0 ? new Vec3(0.05, 0.78, 0) : new Vec3(0.78, 0.06, 0);
               Vec3 one = hub.add(x.scale(Math.cos(w))).add(y.scale(Math.sin(w))), two = hub.add(x.scale(Math.cos(w2))).add(y.scale(Math.sin(w2)));
               cloth.pole(one, two, 0.15, Blocks.STRIPPED_DARK_OAK_LOG);
               if (k % 2 == 0) {
                  cloth.pole(hub, one, 0.08, Blocks.STRIPPED_SPRUCE_LOG);
               }
            }
         }
         cloth.pole(mid.add(-0.5, 0.45, 1.6), mid.add(-0.9, 0.05, 3.3), 0.12, Blocks.STRIPPED_SPRUCE_LOG);
         cloth.pole(mid.add(0.6, 0.8, 1.6), mid.add(0.3, 0.1, 3.4), 0.12, Blocks.STRIPPED_SPRUCE_LOG);
         // what it carried: one furnace door, far too heavy
         cloth.hung(mid.add(0.15, 1.95, -0.5), 0.02, of(Blocks.WAXED_EXPOSED_CUT_COPPER), 0.95, 0.35);
         cloth.hung(mid.add(0.3, 1.75, 0.7), 0.02, of(Blocks.RAW_IRON_BLOCK), 0.7, 0.9);
         int lie = p[0] + (out > 0 ? 0 : -3);
         lay(level, zero, lie, p[1] + 1, p[2] - 3, of(Blocks.BARREL).setValue(BarrelBlock.FACING, Direction.EAST));
         lay(level, zero, lie + 1, p[1] + 1, p[2] - 3, Blocks.RAW_IRON_BLOCK);
         lay(level, zero, lie + 1, p[1] + 2, p[2] - 3, Blocks.LANTERN);
         break;
      }
   }

   /** A bit of ground so far to the side of step i, on the side that lies nearer to the road's height; u, h, v, which side. */
   private static int[] beside(ServerLevel level, BlockPos zero, Chapter4Yard.Kept kept, Map<Long, double[]> cells, int i, int far) {
      int u = kept.road[i * 3], h = Math.floorDiv(kept.road[i * 3 + 2], 2), v = kept.road[i * 3 + 1];
      int[] best = null;
      int least = 4;
      for (int out : new int[] {-1, 1}) {
         int x = u + out * far;
         if (cells.containsKey(key(x, v))) {
            x += out;
         }
         int there = Chapter4Kit.ground(level, zero.getX() + x, zero.getZ() + v) - zero.getY(), off = Math.abs(there - h);
         if (!cells.containsKey(key(x, v)) && off < least) {
            least = off;
            best = new int[] {x, far == 2 ? there : h, v, out};
         }
      }
      return best;
   }

   private static boolean near(Chapter4Yard.Kept kept, int[] p, double far) {
      for (int i = 0; i + 3 < kept.turns.length; i += 4) {
         if (Math.hypot(kept.turns[i] - p[0], kept.turns[i + 2] + kept.turns[i + 3] * 4 - p[2]) < far) {
            return true;
         }
      }
      return false;
   }

   private static void spots(ServerLevel level, Chapter4Yard.Kept kept) {
      for (int i = 0; i + 3 < kept.turns.length; i += 4) {
         com.huntercampaign.places.Spots.set(level, "yard.bend." + (i / 4 + 1), Vec3.atBottomCenterOf(kept.zero).add(kept.turns[i], kept.turns[i + 1] + 1, kept.turns[i + 2]), kept.turns[i + 3] > 0 ? 0.0F : 180.0F);
      }
   }

   // ---------------------------------------------------------------- who walks it

   /** From the cutting up to the stage before the gate, a point for every step. */
   static List<Vec3> up(ServerLevel level) {
      Chapter4Yard.Kept kept = Chapter4Yard.kept(level);
      List<Vec3> way = new ArrayList<>();
      Vec3 zero = Vec3.atBottomCenterOf(kept.zero);
      for (int i = 0; i + 2 < kept.road.length; i += 3) {
         way.add(zero.add(kept.road[i], 1.0 + kept.road[i + 2] / 2.0, kept.road[i + 1]));
      }
      if (way.isEmpty()) {
         return way;
      }
      for (int u = -Chapter4Shape.R; u <= -69; u++) {
         way.add(stand(level, zero.x + u, way.getLast().y, zero.z + Chapter4Shape.road(u)));
      }
      int top = Chapter4Works.lookV() + 4;
      for (int v = Chapter4Shape.road(-69) - 1; v >= top - 1; v--) {
         way.add(stand(level, zero.x - 68.5, way.getLast().y, zero.z + v));
      }
      com.huntercampaign.places.Spots.Spot look = com.huntercampaign.places.Spots.get(level, "yard.look");
      if (look != null) {
         way.add(look.at());
      }
      return way;
   }

   /** A little ahead of who stands here, on the road; at the gate if they are past it. */
   static com.huntercampaign.places.Spots.Spot ahead(ServerLevel level, Vec3 from) {
      List<Vec3> way = up(level);
      int near = 0;
      for (int i = 1; i < way.size(); i++) {
         near = way.get(i).distanceToSqr(from) < way.get(near).distanceToSqr(from) ? i : near;
      }
      if (way.isEmpty() || from.x > way.getLast().x) {
         return com.huntercampaign.places.Spots.get(level, "yard.gate");
      }
      return new com.huntercampaign.places.Spots.Spot(way.get(Math.min(near + 3, way.size() - 1)), 90.0F);
   }

   private static Vec3 stand(ServerLevel level, double x, double y, double z) {
      for (int up : new int[] {0, 1, -1, 2, -2, 3, -3}) {
         BlockPos p = BlockPos.containing(x, y + 0.01 + up, z);
         if (level.getBlockState(p).getCollisionShape(level, p).isEmpty() && !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) {
            return new Vec3(x, p.getY() - 1 + level.getBlockState(p.below()).getCollisionShape(level, p.below()).max(Direction.Axis.Y), z);
         }
      }
      return new Vec3(x, y, z);
   }

}
