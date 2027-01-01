package com.huntercampaign.places;

import static com.huntercampaign.places.TollPitKit.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The drain under the east wall. Rain gathers in the hollow east of the pit; this leads it away below: steps down from a broken
 * grate, a settling hall with still water, steps on under the sorting shed (and a stair up into it, behind the stacks), and a
 * last stretch under water that comes out in the black pool.
 */
final class TollPitDrain {
   private static final BlockState BRICK = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), CRACKED = Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(), MOSS = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
   private final TollPitShape s;
   private final List<int[]> hollow = new ArrayList<>(), floors = new ArrayList<>();
   private final boolean[] inside = new boolean[W * W * H];
   /** Where the grate is: u of the first step; the way in lies east of it. */
   int mouth, high, side;

   TollPitDrain(TollPitShape s) {
      this.s = s;
   }

   /** Part of the plan, before the digging: where the steps come up under the open land, a cutting there, and steps out of it. */
   void plan() {
      int u = 55;
      while (u < 70 && 18 + u - 54 + 5 <= Math.min(this.s.top(u, 12), this.s.top(u, 13))) {
         u++;
      }
      this.mouth = u;
      this.high = 18 + u - 54;
      int south = this.rise(u + 2, 15, Direction.SOUTH), north = this.rise(u + 2, 10, Direction.NORTH), east = this.rise(u + 4, 12, Direction.EAST);
      this.s.level(u, 11, Math.min(R, u + 3), 14, this.high);
      if (south <= north && south <= east) {
         this.s.stairs(u + 2, 14 + south, Direction.NORTH, 2, Direction.EAST, this.high + south, this.high);
      } else if (north <= east) {
         this.s.stairs(u + 2, 11 - north, Direction.SOUTH, 2, Direction.EAST, this.high + north, this.high);
      } else {
         this.s.stairs(u + 3 + east, 12, Direction.WEST, 2, Direction.SOUTH, this.high + east, this.high);
      }
   }

   /** How many steps it takes this way until one stands on the land. */
   private int rise(int u, int v, Direction way) {
      int a = way.getAxis() == Direction.Axis.X ? 0 : 1, n = 0;
      while (n < 40 && (Math.abs(u + way.getStepX() * n) > R || Math.abs(v + way.getStepZ() * n) > R
         || Math.max(this.s.land(u + way.getStepX() * n, v + way.getStepZ() * n), this.s.land(u + way.getStepX() * n + a, v + way.getStepZ() * n + 1 - a)) > this.high + n)) {
         n++;
      }
      return n;
   }

   private static int index(int u, int h, int v) {
      return ((u + R) * W + v + R) * H + h - DOWN;
   }

   /** Hollow over a floor whose top block is h. */
   private void hole(int u, int h, int v, int up) {
      this.floors.add(new int[] {u, h, v});
      for (int y = h + 1; y <= h + up; y++) {
         this.hollow.add(new int[] {u, y, v});
         this.inside[index(u, y, v)] = true;
      }
   }

   private BlockState lining(int u, int h, int v) {
      double c = chance(u, h, v, 101);
      return c < 0.2 ? MOSS : c < 0.35 ? CRACKED : c < 0.45 ? COBBLE : BRICK;
   }

   void build() {
      List<int[]> steps = new ArrayList<>();
      // down from the grate
      for (int u = this.mouth - 1; u >= 54; u--) {
         int h = 18 + u - 54;
         for (int v = 12; v <= 13; v++) {
            this.hole(u, h, v, 4);
            steps.add(new int[] {u, h + 1, v, 1});
         }
      }
      for (int v = 12; v <= 13; v++) {
         this.hole(53, 18, v, 3);
      }
      for (int u = 51; u <= 52; u++) {
         for (int v = 6; v <= 13; v++) {
            this.hole(u, 18, v, 3);
         }
      }
      // the settling hall
      for (int u = 45; u <= 52; u++) {
         for (int v = -6; v <= 5; v++) {
            boolean walk = u >= 51 || v <= -5 || u == 45;
            this.hole(u, walk ? 18 : 15, v, walk ? 5 : 8);
         }
      }
      // on to the west, under the benches
      for (int v = -13; v <= -7; v++) {
         this.hole(45, 18, v, 3);
         this.hole(46, 18, v, 3);
      }
      for (int u = 44; u >= 35; u--) {
         for (int v = -13; v <= -12; v++) {
            this.hole(u, 17 - (44 - u), v, 4);
            steps.add(new int[] {u, 18 - (44 - u), v, 1});
         }
      }
      for (int u = 32; u <= 34; u++) {
         for (int v = -13; v <= -12; v++) {
            this.hole(u, 8, v, 3);
         }
      }
      // up into the sorting shed
      for (int i = 0; i < 6; i++) {
         for (int u = 33; u <= 34; u++) {
            this.hole(u, 8 + i, -11 + i, i < 2 ? 4 : 14 - 8 - i + 2);
            steps.add(new int[] {u, 9 + i, -11 + i, 0});
         }
      }
      // a side drain from the bench by the shed: the rain of the bench ran in here, and the freed run out by it
      for (int u = 50; u > 30 && (u > 46 || Math.max(this.s.top(u, 12), this.s.top(u, 13)) > 14); u--) {
         int h = 14 + Math.max(0, u - 47);
         for (int v = 12; v <= 13; v++) {
            this.hole(u, h, v, u > 46 ? 4 : 3);
            if (u > 46) {
               steps.add(new int[] {u, h + 1, v, 1});
            }
         }
         this.side = u;
      }
      // and down to the water
      for (int u = 31; u >= 21; u--) {
         for (int v = -13; v <= -12; v++) {
            int h = Math.max(-3, 7 - (31 - u));
            this.hole(u, h, v, u > 24 ? 3 : u > 22 ? 5 : 2);
            if (h > -3) {
               steps.add(new int[] {u, h + 1, v, 1});
            }
         }
      }
      for (int u = 20; u >= 14; u--) {
         for (int v = -13; v <= -12; v++) {
            if (!this.s.wet[u + R][v + R]) {
               this.hole(u, -3, v, 2);
            }
         }
      }

      // walls first, where there is rock or nothing drawn; never into the open pit
      for (int[] c : this.hollow) {
         for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
               for (int y = -1; y <= 1; y++) {
                  int u = c[0] + a, h = c[1] + y, v = c[2] + b;
                  if (holds(u, h, v) && !this.inside[index(u, h, v)]) {
                     BlockState there = this.s.get(u, h, v);
                     if (there == null ? h <= this.s.land(u, v) : !there.isAir() && !there.is(Blocks.WATER) && h < this.s.top(u, v)) {
                        this.s.set(u, h, v, this.lining(u, h, v));
                     }
                  }
               }
            }
         }
      }
      for (int[] c : this.hollow) {
         this.s.set(c[0], c[1], c[2], c[1] <= 0 || c[0] > 45 && c[0] < 51 && c[2] > -5 && c[2] < 6 && c[1] <= 18 && c[1] > 15 ? WATER : AIR);
      }
      for (int[] f : this.floors) {
         this.s.set(f[0], f[1], f[2], this.lining(f[0], f[1], f[2]));
      }
      for (int[] t : steps) {
         boolean water = t[1] <= 0;
         this.s.set(t[0], t[1], t[2], stair(chance(t[0], t[1], t[2], 102) < 0.5 ? COBBLE_STAIR : Blocks.DEEPSLATE_BRICK_STAIRS.defaultBlockState(), t[3] == 1 ? E : S).setValue(BlockStateProperties.WATERLOGGED, water));
      }

      // the grate: an arch of brick, three bars left of it
      int m = this.mouth, h = this.high;
      for (int v = 11; v <= 14; v++) {
         for (int y = h; y <= h + 4; y++) {
            boolean way = v > 11 && v < 14 && y > h && y < h + 4;
            if (!way) {
               this.s.set(m, y, v, y == h + 4 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : this.lining(m, y, v));
            }
         }
      }
      this.s.set(m, h + 3, 12, BARS);
      this.s.set(m, h + 3, 13, BARS);
      for (int v = 10; v <= 15; v++) {
         this.s.set(m, h + 5, v, v == 10 || v == 15 ? COBBLE_SLAB : stair(COBBLE_STAIR, O));
      }
      this.s.set(m + 1, h + 1, 11, COBBLE_WALL);
      this.s.set(m + 1, h + 2, 11, LAMP);
      // the hall: two pillars in the water, a lamp somebody keeps, drops from the roof
      for (int v = -2; v <= 2; v += 4) {
         this.s.box(48, 15, v, 48, 23, v, BRICK);
      }
      this.s.set(51, 23, 0, CHAIN);
      this.s.set(51, 22, 0, hanging());
      this.s.set(46, 23, -6, hanging());
      this.s.set(33, 11, -13, hanging());
      for (int[] d : new int[][] {{47, 4}, {49, -3}, {50, 1}, {46, -1}}) {
         this.s.set(d[0], 23, d[1], Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(BlockStateProperties.VERTICAL_DIRECTION, net.minecraft.core.Direction.DOWN));
      }
      // the drainman's corner: who kept the water going, before there was a toll
      this.s.set(45, 19, 5, Blocks.BARREL);
      this.s.set(45, 20, 5, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 2));
      this.s.set(45, 19, 4, facing(Blocks.CHEST, E));
   }
}
