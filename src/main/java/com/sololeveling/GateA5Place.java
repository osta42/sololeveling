package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The ground of the Serpent Stair: a mountain with a stone serpent round it, whose back is the way up ({@link GateA5Path}). */
final class GateA5Place {
   /** The gate of the summit: how far from the axis, and half its width. */
   static final int DOOR = 23, WIDE = 4;
   private static final GateA5Place[] BOTH = {new GateA5Place(0), new GateA5Place(1)};
   final int arrangement, side;
   /** Which landing the rest house stands on, and which the shed skin lies on. */
   final int house, skin;
   /** The turn of the cave between two landings. */
   final double cave;

   private GateA5Place(int arrangement) {
      this.arrangement = arrangement;
      this.side = arrangement == 0 ? 1 : -1;
      this.house = arrangement == 0 ? 1 : 2;
      this.skin = 3 - this.house;
      this.cave = arrangement == 0 ? 45 : 135;
   }

   static GateA5Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   private static double n(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   private static Block pick(int x, int y, int z, Block... from) {
      return from[(int)(n(x, y, z) * from.length)];
   }

   // ---------------------------------------------------------------- where things are

   /** A place on a landing: {@code u} blocks up the stair from its middle, {@code out} blocks out from the serpent's spine. */
   int[] at(int landing, double u, double out) {
      double turn = GateA5Path.LANDING[landing], r = Math.round(GateA5Path.far(turn)) + out;
      return landing == 0 ? new int[] {(int)Math.round(this.side * u), (int)Math.round(r)} : landing == 1 ? new int[] {(int)Math.round(this.side * r), (int)Math.round(-u)} : new int[] {(int)Math.round(-this.side * u), (int)Math.round(-r)};
   }

   static int floor(int landing) {
      return (int)Math.round(GateA5Path.high(GateA5Path.LANDING[landing]));
   }

   /** The middle of the cave's floor. */
   double[] cave() {
      double r = 23;
      return new double[] {this.side * r * Math.sin(Math.toRadians(this.cave)), this.arrangement == 0 ? -28 : -20, r * Math.cos(Math.toRadians(this.cave))};
   }

   /** Where the small sleeper lies: against the cave's inner wall. */
   double[] sleeper() {
      double[] c = this.cave();
      double k = 17.4 / 23;
      return new double[] {c[0] * k, c[1], c[2] * k};
   }

   /** Good ground to be set back on. */
   boolean safe(double x, double y, double z) {
      double r = Math.hypot(x, z);
      if (y > -1.5) {
         return r < 20;
      }
      if (z > 76) {
         return Math.abs(x) < 11 && y > -41;
      }
      double turn = GateA5Path.turn(x, z, this.arrangement);
      for (double t = turn - 360; t < 280; t += 360) {
         if (t > GateA5Path.FOOT - 4 && Math.abs(r - GateA5Path.far(t)) < 4.2 && Math.abs(y - GateA5Path.high(t)) < 1.5) {
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- building

   void build(FloorCanvas c) {
      this.mountain(c);
      this.serpent(c);
      this.pines(c);
      this.forecourt(c);
      this.summit(c);
      this.lastStair(c);
      this.bellCourt(c);
      this.restHouse(c);
      this.slough(c);
      this.hollow(c);
   }

   /** How far out the mountain stands: 80, a rank's width, and a little more where the forecourt leans on it. */
   private static double rim(double x, double z) {
      return 80 + 8 * Math.clamp((z - 50) / 20, 0, 1) * Math.clamp((44 - Math.abs(x)) / 14, 0, 1);
   }

   private static Block crag(int x, int y, int z) {
      double band = GateA5Path.soft(x + y * 0.5, z - y * 0.3, 7, 9) + 0.16 * (((y % 7) + 7) % 7 < 2 ? 1 : 0);
      return band > 0.74 ? pick(x, y, z, Blocks.ANDESITE, Blocks.STONE) : band > 0.46 ? pick(x, y, z, Blocks.STONE, Blocks.TUFF, Blocks.ANDESITE) : band > 0.26 ? pick(x, y, z, Blocks.TUFF, Blocks.COBBLED_DEEPSLATE) : pick(x, y, z, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE);
   }

   private int top(int x, int z) {
      return Math.hypot(x, z) > rim(x, z) ? -99 : (int)Math.floor(GateA5Path.rock(x, z, this.arrangement));
   }

   private void mountain(FloorCanvas c) {
      for (int x = -88; x <= 88; x++) {
         for (int z = -88; z <= 88; z++) {
            int y = this.top(x, z);
            if (y == -99) {
               continue;
            }
            int low = y;
            for (int k = 0; k < 4; k++) {
               int t = this.top(x + (k == 0 ? 1 : k == 1 ? -1 : 0), z + (k == 2 ? 1 : k == 3 ? -1 : 0));
               low = Math.min(low, t == -99 ? y - 3 : t);
            }
            boolean steep = y - low > 2;
            for (int k = Math.max(low - 2, -58); k <= y; k++) {
               boolean ledge = k == y && (!steep || n(x, 3, z) > 0.7);
               double m = GateA5Path.soft(x, z, 5, 4);
               c.set(x, k, z, ledge && m > 0.40 ? m > 0.62 ? Blocks.MOSS_BLOCK : pick(x, k, z, Blocks.MOSS_BLOCK, Blocks.MOSSY_COBBLESTONE, Blocks.PODZOL) : crag(x, k, z));
            }
            if (!steep && y > -50 && Math.hypot(x, z) > 30 && n(x, 8, z) > 0.93) {
               c.set(x, y + 1, z, n(x, 9, z) > 0.5 ? Blocks.MOSS_CARPET : Blocks.FERN);
            }
         }
      }
   }

   /** The turns at which the serpent passes over this place, with how far off its spine that is. */
   private double[] pass(int x, int z) {
      double r = Math.hypot(x, z), a = GateA5Path.turn(x, z, this.arrangement);
      double best = Double.NaN;
      for (double t = a - 360; t <= GateA5Path.NECK; t += 360) {
         if (t >= GateA5Path.TAIL && Math.abs(r - GateA5Path.far(t)) <= GateA5Path.half(t) + 0.4) {
            best = t;
         }
      }
      return Double.isNaN(best) ? null : new double[] {best, r - GateA5Path.far(best)};
   }

   private void serpent(FloorCanvas c) {
      for (int x = -70; x <= 70; x++) {
         for (int z = -66; z <= 70; z++) {
            double[] p = this.pass(x, z);
            if (p == null) {
               continue;
            }
            double t = p[0], d = p[1], half = GateA5Path.half(t), y = GateA5Path.step(t), along = Math.toRadians(t) * 46;
            boolean stair = t > GateA5Path.FOOT && t < 277, open = d < 0 && GateA5Path.in(t) > 3 || d > 0 && GateA5Path.out(t) > 3, out = Math.abs(d) >= GateA5Path.WALK;
            int feet = (int)Math.floor(y), deep = Math.abs(d) > half - 2 ? 9 : 3;
            boolean foot = t < GateA5Path.FOOT + 5;
            int round = !stair && !foot && Math.abs(d) > half - 0.9 ? 2 : !stair && !foot && Math.abs(d) > half - 2 ? 1 : 0;
            for (int k = feet - deep; k < feet - round; k++) {
               c.set(x, k, z, scale(x, k, z, d, along, feet));
            }
            // what the mountain left standing in its way
            c.clear(x, feet - round, z, x, feet + 4, z);
            if (stair && !out) {
               Block path = pick(x, 5, z, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
               boolean edge = Math.abs(d) > GateA5Path.WALK - 1;
               c.set(x, feet - 1, z, edge ? Blocks.POLISHED_DEEPSLATE : path);
               if (y > feet) {
                  c.set(x, feet, z, edge ? Blocks.POLISHED_DEEPSLATE_SLAB : Blocks.POLISHED_ANDESITE_SLAB);
               }
            }
            double q = ((along % 7) + 7) % 7;
            if (stair && out && !foot) {
               boolean in = t > 262 && d < 0;
               if (open || in) {
                  c.set(x, feet - 1, z, Blocks.POLISHED_DEEPSLATE);
                  if (y > feet) {
                     c.set(x, feet, z, Blocks.POLISHED_DEEPSLATE_SLAB);
                  }
               } else if (Math.abs(d) < half - 0.35) {
                  // its back plates are the parapet
                  int up = q < 1 ? 4 : q < 2 ? 3 : q < 3 ? 2 : 1;
                  for (int k = 0; k < up; k++) {
                     c.set(x, feet + k, z, up > 1 ? k == up - 1 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.TUFF_BRICKS);
                  }
                  if (up == 1) {
                     c.set(x, feet + 1, z, q > 4.6 && q < 5.5 && Math.abs(d) < half - 0.9 && Math.floorMod((int)Math.floor(along / 7), 2) == 0 ? Blocks.LANTERN : Blocks.TUFF_BRICK_SLAB);
                  }
               }
            } else if (t >= 280 && Math.abs(d) < 0.9 && q < 4) {
               int up = q < 1 ? 4 : q < 2 ? 3 : q < 3 ? 2 : 1;
               for (int k = 0; k < up; k++) {
                  c.set(x, feet + k, z, k == up - 1 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER);
               }
            }
            if (t >= 277 && t < 280) {
               // here the stair ends and only its back goes on
               for (int k = 0; k < 4 - (int)(Math.abs(d) * 0.5); k++) {
                  c.set(x, feet + k, z, k == 0 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.WAXED_OXIDIZED_CUT_COPPER);
               }
            }
         }
      }
   }

   /** Its hide: scales laid like tiles, a pale belly, moss where water stands. */
   private static Block scale(int x, int k, int z, double d, double along, int feet) {
      int w = (int)Math.floor(along / 3 + (Math.floorMod(k, 2) == 0 ? 0.5 : 0));
      if (feet - k > 6) {
         return pick(x, k, z, Blocks.ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.TUFF_BRICKS);
      }
      return Math.floorMod(w + k, 3) == 0 ? Blocks.DEEPSLATE_TILES : n(w, k, 6) > 0.90 ? Blocks.MOSS_BLOCK : Math.floorMod(w + k, 3) == 1 ? Blocks.TUFF_BRICKS : Blocks.POLISHED_TUFF;
   }

   private void pines(FloorCanvas c) {
      for (int i = 0; i < 170; i++) {
         double a = 360 * n(i, 1, 31), r = 27 + 56 * n(i, 2, 31);
         int x = (int)Math.round(this.side * r * Math.sin(Math.toRadians(a))), z = (int)Math.round(r * Math.cos(Math.toRadians(a)));
         int y = this.top(x, z);
         double back = a > 180 ? a - 360 : a;
         if (y < -49 || Math.abs(x) < 16 && z > 50 || back > -78 && back < 24 && r > 60 && r < 74 || Math.abs(this.top(x + 1, z) - y) > 2 || Math.abs(this.top(x, z + 1) - y) > 2) {
            continue;
         }
         boolean on = false;
         for (double t = a - 360; t < GateA5Path.NECK; t += 360) {
            on |= t > GateA5Path.TAIL && r > GateA5Path.far(t) - 9 - GateA5Path.in(t) && r < GateA5Path.far(t) + 9 + GateA5Path.out(t);
         }
         if (!on) {
            pine(c, x, y + 1, z, 7 + (int)(6 * n(i, 3, 31)), i);
         }
      }
   }

   private static void pine(FloorCanvas c, int x, int y, int z, int h, int seed) {
      BlockState leaf = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      for (int k = -1; k < h; k++) {
         c.set(x, y + k, z, Blocks.SPRUCE_LOG);
         if (k >= 2) {
            double r = (h - k) * 0.36 * (Math.floorMod(k + seed, 3) == 0 ? 0.45 : 1) + 0.5;
            for (int dx = -4; dx <= 4; dx++) {
               for (int dz = -4; dz <= 4; dz++) {
                  if ((dx != 0 || dz != 0) && Math.hypot(dx, dz) <= r + 0.5 * n(x + dx, k, z + dz) && c.empty(x + dx, y + k, z + dz)) {
                     c.set(x + dx, y + k, z + dz, leaf);
                  }
               }
            }
         }
      }
      c.set(x, y + h, z, leaf);
   }

   /** Where hunters arrive: a paved court in the air before the mountain. */
   private void forecourt(FloorCanvas c) {
      for (int x = -14; x <= 14; x++) {
         for (int z = 72; z <= 112; z++) {
            double rim = Math.max(Math.abs(x) - 11, Math.max(0, z - 108));
            if (rim > 2.6 + n(x, 1, z) * 0.7) {
               continue;
            }
            int low = -44 - (int)(9 * GateA5Path.soft(x, z, 5, 14) * (1 - rim / 4));
            c.fill(x, low, z, x, -42, z, Blocks.TUFF);
            for (int y = low; y < -41; y++) {
               c.set(x, y, z, crag(x, y, z));
            }
            boolean way = Math.abs(x) <= 3, seam = Math.abs(x) == 4;
            double moss = GateA5Path.soft(x, z, 4, 15);
            c.set(x, -41, z, seam ? Blocks.POLISHED_DEEPSLATE : way ? pick(x, 1, z, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS) : moss > 0.58 ? Blocks.MOSS_BLOCK : pick(x, 2, z, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.COBBLESTONE, Blocks.POLISHED_ANDESITE));
            c.clear(x, -40, z, x, -34, z);
            if (rim > 1.2 && z > 78) {
               c.set(x, -40, z, n(x, 4, z) > 0.2 ? Blocks.TUFF_BRICKS : Blocks.MOSSY_COBBLESTONE);
               if (Math.floorMod(z, 4) == 0 && Math.abs(x) > 11) {
                  c.set(x, -39, z, Blocks.TUFF_BRICK_WALL);
               }
            } else if (moss > 0.7 && !way && n(x, 6, z) > 0.6) {
               c.set(x, -40, z, Blocks.MOSS_CARPET);
            }
         }
      }
      // the road along the serpent's flank, to its tail
      for (int x = -80; x <= 80; x++) {
         for (int z = 10; z <= 78; z++) {
            double r = Math.hypot(x, z), a = GateA5Path.turn(x, z, this.arrangement), back = a > 180 ? a - 360 : a;
            if (back > -76 && back < 14 && r > 65 && r < 70.5 && this.top(x, z) == -41) {
               c.set(x, -41, z, r < 66 || r > 69.5 ? pick(x, 3, z, Blocks.POLISHED_DEEPSLATE, Blocks.COBBLED_DEEPSLATE) : pick(x, 1, z, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS));
               c.clear(x, -40, z, x, -37, z);
            }
         }
      }
      for (double a = 6; a > -72; a -= 11) {
         for (double r : new double[] {64.3, 71.6}) {
            int x = (int)Math.round(this.side * r * Math.sin(Math.toRadians(a))), z = (int)Math.round(r * Math.cos(Math.toRadians(a)));
            if (Math.abs(x) > 6 && this.top(x, z) == -41 && (r > 70 || a > -52)) {
               c.set(x, -40, z, Blocks.CHISELED_TUFF_BRICKS);
               c.set(x, -39, z, Blocks.TUFF_BRICK_WALL);
               c.set(x, -38, z, Blocks.LANTERN);
            }
         }
      }
      for (double[] p : POSTS) {
         int x = (int)p[0], z = (int)p[1];
         c.fill(x - 1, -40, z - 1, x + 1, -40, z + 1, Blocks.POLISHED_DEEPSLATE);
         c.fill(x, -39, z, x, -36, z, Sculpt.WALL);
         c.set(x - (int)Math.signum(x) * 3, -34, z, Sculpt.UNSEEN);
      }
   }

   /** The bronze posts of the forecourt, and how high each is. */
   static final double[][] POSTS = {{-8, 96, 11}, {8, 96, 11}, {-9, 82, 13}, {9, 82, 13}};

   private void summit(FloorCanvas c) {
      for (int x = -25; x <= 25; x++) {
         for (int z = -25; z <= 25; z++) {
            double r = Math.hypot(x, z);
            if (r > 24.4) {
               continue;
            }
            c.clear(x, 0, z, x, 1, z);
            double a = Math.toDegrees(Math.atan2(this.side * x, z)), coil = ((r * 24 - a) % 360 + 360) % 360;
            Block b = r > 21.6 ? Blocks.DEEPSLATE_TILES : r > 4 && coil < 62 ? pick(x, 1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_WEATHERED_CUT_COPPER) : r > 4 && coil < 84 ? Blocks.POLISHED_DEEPSLATE : r <= 4 && r > 3 ? Blocks.CHISELED_TUFF_BRICKS
               : pick(x, 2, z, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS, Blocks.POLISHED_ANDESITE);
            c.set(x, -1, z, b);
            c.set(x, -2, z, Blocks.TUFF);
            boolean door = -this.side * x > 18 && Math.abs(z) <= WIDE;
            if (r > 22.6 && r <= 23.8 && !door) {
               int post = (int)Math.floor((a + 360) / 15.0);
               boolean tall = (a + 360) / 15.0 - post < 0.16;
               c.set(x, 0, z, Blocks.TUFF_BRICKS);
               c.set(x, 1, z, tall ? Blocks.CHISELED_TUFF_BRICKS : Blocks.TUFF_BRICK_SLAB);
               if (tall) {
                  c.set(x, 2, z, post % 2 == 0 ? Blocks.LANTERN : Blocks.TUFF_BRICK_SLAB);
               }
            }
         }
      }
      for (double[] f : fins()) {
         c.fill((int)Math.round(f[0]), 0, (int)Math.round(f[1]), (int)Math.round(f[0]), 3, (int)Math.round(f[1]), Sculpt.WALL);
      }
   }

   /** How far from the middle the six bronze plates of the summit stand. */
   static final double FINS = 13;

   static double[][] fins() {
      double[][] all = new double[6][];
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         all[i] = new double[] {FINS * Math.sin(a), FINS * Math.cos(a)};
      }
      return all;
   }

   /** From the end of the serpent's back up to the summit, between two posts. */
   private void lastStair(FloorCanvas c) {
      BlockState step = Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, this.side > 0 ? Direction.EAST : Direction.WEST);
      int foot = (int)GateA5Path.high(270);
      for (int k = 0; k < 9 + 1; k++) {
         int out = DOOR + 8 - k, y = foot + k;
         for (int z = -WIDE; z <= WIDE; z++) {
            int x = -this.side * out;
            for (int q = y - 5; q < y; q++) {
               c.set(x, q, z, Blocks.TUFF_BRICKS);
            }
            c.clear(x, y, z, x, y + 5, z);
            if (y < 0) {
               if (Math.abs(z) == WIDE) {
                  c.set(x, y, z, Blocks.POLISHED_DEEPSLATE);
                  c.set(x, y + 1, z, Blocks.TUFF_BRICK_WALL);
               } else {
                  c.set(x, y, z, step);
               }
            } else {
               c.set(x, -1, z, Blocks.POLISHED_DEEPSLATE);
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = 0; dz <= 2; dz++) {
               int x = -this.side * DOOR + dx, z = s * (WIDE + 1 + dz);
               for (int y = -6; y <= 7 - dz * 2; y++) {
                  c.set(x, y, z, y == 5 ? Blocks.WAXED_WEATHERED_CUT_COPPER : y < 1 ? Blocks.DEEPSLATE_TILES : pick(x, y, z, Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF));
               }
            }
         }
         c.set(-this.side * DOOR, 8, s * (WIDE + 1), Blocks.CHISELED_TUFF_BRICKS);
         c.set(-this.side * DOOR, 9, s * (WIDE + 1), Blocks.LANTERN);
      }
   }

   /** What bars the way to the summit while its ribs are closed. */
   List<BlockPos> door() {
      List<BlockPos> all = new ArrayList<>();
      for (int z = -WIDE; z <= WIDE; z++) {
         for (int y = 0; y < 7; y++) {
            all.add(new BlockPos(-this.side * DOOR, y, z));
         }
      }
      return all;
   }

   private void set(FloorCanvas c, int landing, double u, int up, double out, Block b) {
      int[] p = this.at(landing, u, out);
      c.set(p[0], floor(landing) + up, p[1], b);
   }

   private void set(FloorCanvas c, int landing, double u, int up, double out, BlockState b) {
      int[] p = this.at(landing, u, out);
      c.set(p[0], floor(landing) + up, p[1], b);
   }

   /** A landing's own ground beside the serpent: paved near it, moss and stone farther out. */
   private void pave(FloorCanvas c, int landing, int from, int to) {
      for (int u = -15; u <= 15; u++) {
         for (int out = from; out <= to; out++) {
            int[] p = this.at(landing, u, out);
            if (this.top(p[0], p[1]) != floor(landing) - 1) {
               continue;
            }
            double m = GateA5Path.soft(p[0], p[1], 4, 25);
            c.set(p[0], floor(landing) - 1, p[1], m > 0.62 ? Blocks.MOSS_BLOCK : pick(p[0], 7, p[1], Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.TUFF_BRICKS));
            c.clear(p[0], floor(landing), p[1], p[0], floor(landing) + 5, p[1]);
         }
      }
   }

   private void bellCourt(FloorCanvas c) {
      this.pave(c, 0, -18, -7);
      BlockState up = Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState();
      for (int u = -4; u <= 4; u++) {
         for (int o = -17; o <= -9; o++) {
            int w = Math.max(Math.abs(u), Math.abs(o + 13));
            boolean post = Math.abs(u) == 3 && Math.abs(o + 13) == 3;
            if (w <= 3) {
               this.set(c, 0, u, -1, o, w == 3 ? Blocks.POLISHED_DEEPSLATE : Blocks.SMOOTH_STONE);
            }
            if (post) {
               this.set(c, 0, u, 0, o, Blocks.DEEPSLATE_TILES);
               for (int k = 1; k < 6; k++) {
                  this.set(c, 0, u, k, o, up);
               }
            }
            this.set(c, 0, u, 6, o, w == 4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB : Blocks.MANGROVE_PLANKS);
            if (w <= 3) {
               this.set(c, 0, u, 7, o, w == 3 ? Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB : Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
            if (w <= 1) {
               this.set(c, 0, u, 8, o, w == 1 ? Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB : Blocks.WAXED_WEATHERED_CUT_COPPER);
            }
            if (w == 4 && Math.abs(u) == 4 && Math.abs(o + 13) == 4) {
               this.set(c, 0, u, 5, o, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
            }
         }
      }
      this.set(c, 0, 0, 0, -13, Blocks.BARRIER);
      this.set(c, 0, 0, 1, -13, Blocks.BARRIER);
      this.set(c, 0, 0, 2, -13, Blocks.BARRIER);
   }

   private void restHouse(FloorCanvas c) {
      int i = this.house;
      this.pave(c, i, 6, 18);
      for (int u = -7; u <= 7; u++) {
         for (int o = 11; o <= 17; o++) {
            boolean rim = Math.abs(u) == 6 || o == 12 || o == 16, in = Math.abs(u) <= 6 && o >= 12 && o <= 16, post = in && (Math.abs(u) == 6 || Math.abs(u) == 2) && (o == 12 || o == 16);
            if (in) {
               this.set(c, i, u, -1, o, rim ? Blocks.POLISHED_DEEPSLATE : Blocks.SPRUCE_PLANKS);
            }
            for (int k = 0; k < 4 && in; k++) {
               if (post) {
                  this.set(c, i, u, k, o, Blocks.STRIPPED_MANGROVE_LOG);
               } else if (o == 16) {
                  this.set(c, i, u, k, o, k == 0 ? Blocks.MANGROVE_PLANKS : k == 3 ? Blocks.MANGROVE_PLANKS : Blocks.WHITE_TERRACOTTA);
               } else if (Math.abs(u) == 6) {
                  this.set(c, i, u, k, o, k == 1 || k == 2 ? Blocks.MANGROVE_FENCE : Blocks.MANGROVE_PLANKS);
               }
            }
            this.set(c, i, u, 4, o, Math.abs(u) == 7 || o == 11 || o == 17 ? Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB : Blocks.MANGROVE_PLANKS);
            if (Math.abs(u) <= 6 && o >= 12 && o <= 16) {
               this.set(c, i, u, 5, o, Math.abs(u) == 6 || o == 12 || o == 16 ? Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB : Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
            if (Math.abs(u) <= 5 && o == 14) {
               this.set(c, i, u, 6, o, Math.abs(u) == 5 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB);
            }
         }
      }
      // mats, tea that is still warm, and what they carried up
      for (int u : new int[] {-4, 0, 4}) {
         this.set(c, i, u, 0, 15, Blocks.GREEN_CARPET);
         this.set(c, i, u + 1, 0, 15, Blocks.GREEN_CARPET);
         this.set(c, i, u, 3, 14, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      this.set(c, i, -5, 0, 14, Blocks.BARREL);
      this.set(c, i, -5, 1, 14, Blocks.DECORATED_POT);
      this.set(c, i, -5, 0, 13, Blocks.BARREL);
      this.set(c, i, 5, 0, 14, Blocks.CRAFTING_TABLE);
      for (int[] q : new int[][] {{-10, 9}, {-11, 12}, {10, 10}, {12, 13}, {9, 14}}) {
         this.set(c, i, q[0], 0, q[1], n(q[0], 1, 1) > 0.5 ? Blocks.BARREL : Blocks.HAY_BLOCK);
         if (n(q[0], 2, 1) > 0.4) {
            this.set(c, i, q[0], 1, q[1], Blocks.LANTERN);
         }
      }
   }

   /** Its last skin, cast off long ago and never swept away: ribs like a tunnel, milk-pale between them. */
   private void slough(FloorCanvas c) {
      int i = this.skin;
      this.pave(c, i, 6, 18);
      for (int u = -15; u <= 15; u++) {
         double mid = 11.5 + 1.6 * Math.sin(u * 0.28), wide = 5.6 - Math.max(0, Math.abs(u + 1) - 8) * 0.34;
         boolean rib = Math.floorMod(u, 4) == 0;
         for (double a = 0; a <= 180; a += 5) {
            double o = mid + Math.cos(Math.toRadians(a)) * wide;
            int up = (int)Math.round(Math.sin(Math.toRadians(a)) * wide * 1.05);
            int[] p = this.at(i, u, o);
            if (this.top(p[0], p[1]) != floor(i) - 1) {
               continue;
            }
            if (rib) {
               if (n(u, (int)a, 3) > 0.06) {
                  c.set(p[0], floor(i) + up, p[1], (int)(a / 15) % 2 == 0 ? Blocks.BONE_BLOCK : Blocks.CALCITE);
               }
            } else if (up >= 3 && GateA5Path.soft(u, a / 9, 3, 6) > 0.36) {
               c.set(p[0], floor(i) + up, p[1], FloorBlocks.PALE_ICE.get());
            }
         }
         if (Math.floorMod(u, 8) == 2) {
            int[] p = this.at(i, u, mid + 2);
            c.set(p[0], floor(i), p[1], Blocks.CHISELED_TUFF_BRICKS);
            c.set(p[0], floor(i) + 1, p[1], Blocks.SOUL_LANTERN);
         }
      }
   }

   /** The way through the mountain between two landings, and the cave half way. */
   private void hollow(FloorCanvas c) {
      int low = this.arrangement == 0 ? 0 : 1, y0 = floor(low), y1 = floor(low + 1);
      double t0 = GateA5Path.LANDING[low] + 9, t1 = GateA5Path.LANDING[low + 1] - 9;
      double r0 = GateA5Path.far(t0) - 6.5 - GateA5Path.in(GateA5Path.LANDING[low]) + 2.5, r1 = GateA5Path.far(t1) - 6.5 - GateA5Path.in(GateA5Path.LANDING[low + 1]) + 2.5;
      double[] a = {this.side * r0 * Math.sin(Math.toRadians(t0)), y0, r0 * Math.cos(Math.toRadians(t0))}, m = this.cave(), b = {this.side * r1 * Math.sin(Math.toRadians(t1)), y1, r1 * Math.cos(Math.toRadians(t1))};
      Set<Long> in = new HashSet<>();
      java.util.Map<Long, Double> ground = new java.util.HashMap<>();
      for (int leg = 0; leg < 2; leg++) {
         double[] p = leg == 0 ? a : m, q = leg == 0 ? m : b;
         double l = Math.hypot(q[0] - p[0], q[2] - p[2]);
         for (double s = 0; s <= l; s += 0.4) {
            // level at both ends, so that one walks out on a flat floor
            double k = Math.clamp(leg == 0 ? (s - 3) / (l - 10) : (s - 7) / (l - 10), 0, 1), y = Math.floor((p[1] + (q[1] - p[1]) * k) * 2 + 0.01) / 2;
            double x = p[0] + (q[0] - p[0]) * s / l, z = p[2] + (q[2] - p[2]) * s / l;
            for (int dx = -3; dx <= 3; dx++) {
               for (int dz = -3; dz <= 3; dz++) {
                  int bx = (int)Math.round(x) + dx, bz = (int)Math.round(z) + dz;
                  double d = Math.hypot(bx - x, bz - z);
                  if (d < 2.7) {
                     long at = BlockPos.asLong(bx, 0, bz);
                     ground.merge(at, y, Math::max);
                     int high = (int)(4.6 - d * 0.7);
                     for (int up = 0; up <= high; up++) {
                        in.add(BlockPos.asLong(bx, (int)Math.floor(y) + up, bz));
                     }
                  }
               }
            }
         }
      }
      int cx = (int)Math.round(m[0]), cy = (int)m[1], cz = (int)Math.round(m[2]);
      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            double d = Math.hypot(dx, dz) + 1.3 * (GateA5Path.soft(dx, dz, 3, 77) - 0.5);
            if (d < 7.4) {
               ground.put(BlockPos.asLong(cx + dx, 0, cz + dz), (double)cy);
               for (int up = 0; up <= 7 * Math.sqrt(1 - Math.pow(d / 7.6, 2)); up++) {
                  in.add(BlockPos.asLong(cx + dx, cy + up, cz + dz));
               }
            }
         }
      }
      for (long at : in) {
         int x = BlockPos.getX(at), y = BlockPos.getY(at), z = BlockPos.getZ(at);
         for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (y + dy < this.top(x + dx, z + dz) && c.empty(x + dx, y + dy, z + dz)) {
                     c.set(x + dx, y + dy, z + dz, crag(x + dx, y + dy, z + dz));
                  }
               }
            }
         }
      }
      in.forEach(at -> c.air(BlockPos.getX(at), BlockPos.getY(at), BlockPos.getZ(at)));
      ground.forEach((at, y) -> {
         int x = BlockPos.getX(at), z = BlockPos.getZ(at), feet = (int)Math.floor(y);
         if (Math.hypot(x, z) > GateA5Path.far(GateA5Path.turn(x, z, this.arrangement)) - 6.4) {
            return;
         }
         c.set(x, feet - 1, z, GateA5Path.soft(x, z, 3, 55) > 0.55 ? Blocks.MOSS_BLOCK : pick(x, 9, z, Blocks.TUFF_BRICKS, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE));
         c.clear(x, feet, z, x, feet + 2, z);
         if (y > feet) {
            c.set(x, feet, z, Blocks.TUFF_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
         }
      });
      // offerings of everyone who has been here
      for (int k = 0; k < 14; k++) {
         double w = k * 0.45 + 0.2, r = 5.7;
         int x = cx + (int)Math.round(Math.cos(w) * r), z = cz + (int)Math.round(Math.sin(w) * r);
         if (Math.hypot(x, z) > 27.5 || Math.hypot(x - this.sleeper()[0], z - this.sleeper()[2]) < 2.2 || !c.empty(x, cy, z)) {
            continue;
         }
         c.set(x, cy, z, k % 3 == 0 ? Blocks.CHISELED_TUFF_BRICKS : k % 3 == 1 ? Blocks.DECORATED_POT : Blocks.TUFF_BRICK_SLAB);
         if (k % 3 == 0) {
            c.set(x, cy + 1, z, Blocks.SOUL_LANTERN);
         }
      }
      double[] s = this.sleeper();
      c.set((int)Math.round(s[0]), cy + 4, (int)Math.round(s[2]), Sculpt.UNSEEN);
   }
}
