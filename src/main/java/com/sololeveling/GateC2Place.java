package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The mine of the Salt Saints: one great hollow, streets and houses left standing in it, and a face in the end wall. One for each arrangement. */
final class GateC2Place {
   private static final int X0 = -53, X1 = 53, Y0 = -8, Y1 = 38, Z0 = -52, Z1 = 51;
   /** The Workshop's floor and middle. */
   static final int SHOP = -2;
   static final double SHOP_Z = -26.5, SHOP_X = 27, SHOP_DEEP = 15.8;
   /** The end wall: its first row of blocks, and the face in it. */
   static final int WALL = -43, FACE_LOW = -1, FACE_HIGH = 29;
   private static final double FACE_X = -2.5, FACE_Y = 14, FACE_WIDE = 12, FACE_TALL = 14.8;
   /** Where figures stand in the Workshop, and how far each is at first. */
   static final double[][] BLOCKS = {{-9, -17, 1}, {-18.5, -21, 0}, {-18.5, -30.5, 2}, {-10, -33.5, 1}, {9, -18, 0}, {18.5, -21, 1}, {18.5, -30.5, 0}, {10, -33.5, 2}};
   static final double[][] PILLARS = {{-24, -26, 2.0}, {24, -26, 2.0}, {-22, -39, 2.3}, {22, -39, 2.3}};

   /** An open place among the houses. */
   record Area(double x, double z, double rx, double rz, int y) {
      double far(double px, double pz) {
         return Math.hypot((px - this.x) / this.rx, (pz - this.z) / this.rz);
      }
   }

   /** A way, 6 wide, falling by half steps between two shares of its length. */
   record Way(double x0, double z0, double y0, double x1, double z1, double y1, double from, double to, double half) {
      /** How far along, 0 to 1, and how far off. */
      double[] at(double x, double z) {
         double dx = this.x1 - this.x0, dz = this.z1 - this.z0, t = Math.clamp(((x - this.x0) * dx + (z - this.z0) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
         return new double[] {t, Math.hypot(x - this.x0 - dx * t, z - this.z0 - dz * t)};
      }

      double height(double t) {
         return this.y0 + Math.round((this.y1 - this.y0) * 2 * Math.clamp((t - this.from) / (this.to - this.from), 0.0, 1.0)) / 2.0;
      }
   }

   private static final GateC2Place[] BOTH = {new GateC2Place(0), new GateC2Place(1)};
   /** 1 when the first area lies in the west, -1 in the east. */
   final int side;
   final Area first, second, washing, table;
   private final Way[] ways;

   private GateC2Place(int arrangement) {
      this.side = arrangement == 0 ? 1 : -1;
      int s = this.side;
      this.first = new Area(-26 * s, 14, 15, 14, 2);
      this.second = new Area(26 * s, 6, 15, 14, 0);
      this.washing = arrangement == 0 ? this.first : this.second;
      this.table = arrangement == 0 ? this.second : this.first;
      this.ways = new Way[] {new Way(0, 42, 10, -30 * s, 36, 5, 0.22, 0.95, 3), new Way(-30 * s, 36, 5, -31 * s, 25, 2, 0.12, 0.80, 3), new Way(-14 * s, 13, 2, 14 * s, 8, 0, 0.15, 0.85, 3),
         new Way(18 * s, -4, 0, 14 * s, -14, -2, 0.18, 0.66, 3), new Way(0, 11, 1, 0, 15, 1, 0, 1, 1.1)};
   }

   static GateC2Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   // ---------------------------------------------------------------- where the ground is

   static double shop(double x, double z) {
      return Math.pow(Math.abs(x / SHOP_X), 4) + Math.pow(Math.abs((z - SHOP_Z) / SHOP_DEEP), 4);
   }

   static boolean room(double x, double z) {
      return x > -4.5 && x < 4.5 && z > 14.5 && z < 22.5;
   }

   /** The height of the floor here, in halves, or NaN where there is none to stand on. */
   double ground(double x, double z) {
      if (Math.hypot(x, z - 42) <= 6.4) {
         return 10;
      }
      for (Area a : new Area[] {this.first, this.second}) {
         if (a.far(x, z) <= 1) {
            return a.y;
         }
      }
      if (shop(x, z) <= 1) {
         return SHOP;
      }
      if (room(x, z)) {
         return 1;
      }
      double best = 99, high = Double.NaN;
      for (Way w : this.ways) {
         double[] at = w.at(x, z);
         if (at[1] <= w.half + 0.1 && at[1] < best) {
            best = at[1];
            high = w.height(at[0]);
         }
      }
      return high;
   }

   private static double n(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Soft noise, 0 to 1. */
   private static double soft(double x, double z, double s, int seed) {
      x = x / s + 100;
      z = z / s + 100;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (n(i, seed, j) * (1 - u) + n(i + 1, seed, j) * u) * (1 - w) + (n(i, seed, j + 1) * (1 - u) + n(i + 1, seed, j + 1) * u) * w;
   }

   private static Block pick(int x, int y, int z, Block... from) {
      return from[(int)(n(x, y, z) * from.length)];
   }

   /** Inside the great hollow at this height. */
   private static boolean hollow(int x, int y, int z) {
      if (z <= WALL || z > 48.5) {
         return false;
      }
      double wide = z > 0 ? 45 : z < -14 ? 29.5 : 29.5 + 15.5 * (z + 14) / 14;
      // it leans in above, and is rough
      wide += 2.6 * soft(z * 1.3, y * 1.1, 6, x < 0 ? 31 : 37) - 1.3 - Math.pow(Math.max(0, y - 12) / 11.0, 2);
      double south = 48.5 - Math.pow(Math.max(0, Math.abs(x) - 30) / 5.0, 2) - 1.5 * soft(x, y, 5, 41);
      return Math.abs(x) < wide && z < south;
   }

   private static int roof(int x, int z) {
      double h = 20 + Math.min(12.5, (44 - z) * 0.2) - Math.pow(Math.max(0, Math.abs(x) - 14) / 11.0, 2) + 3 * soft(x, z, 7, 51) - 1.5;
      return (int)Math.max(h, z < WALL + 9 && Math.abs(x) < 17 ? 31 : 0);
   }

   /** How high the salt was left standing between the streets. */
   private int mass(int x, int z) {
      double h = 6.4 + 3.2 * Math.round(soft(x, z, 8, 61) * 3) / 3;
      if (Math.abs(x) < 9 && z > 24) {
         return z > 34 ? 8 : 7;
      }
      if (Math.abs(x) < 13 && z < 14) {
         return 6;
      }
      for (int i = 0; i < 2; i++) {
         double[] at = this.ways[i].at(x, z);
         if (at[1] < 7) {
            h = Math.max(h, this.ways[i].height(at[0]) + 3 + soft(x, z, 3, 65));
         }
      }
      return (int)Math.min(h, 13);
   }

   private boolean solid(int x, int y, int z) {
      if (!hollow(x, y, z) || y >= roof(x, z)) {
         return true;
      }
      double floor = this.ground(x, z);
      if (Double.isNaN(floor)) {
         return y < this.mass(x, z);
      }
      if (y < Math.floor(floor)) {
         return true;
      }
      if (room(x, z) || Math.abs(x) < 1.6 && z > 12.5 && z < 15) {
         return y >= 5 && y < Math.max(7, this.mass(x, z));
      }
      if (floor == SHOP) {
         for (double[] p : PILLARS) {
            double r = p[2] + 2.8 * Math.pow(Math.max(0, y - 9) / 20.0, 2) + (y < 2 ? (2 - y) * 0.25 : 0) + 0.8 * soft(z * 2 + x * 2, y, 4, 71);
            if (Math.hypot(x - p[0], z - p[1]) < r) {
               return true;
            }
         }
      }
      // teeth of salt under the roof
      int i = Math.floorDiv(x, 5), j = Math.floorDiv(z, 5);
      if (n(i, 81, j) > 0.64) {
         double px = i * 5 + 1 + 3 * n(i, 82, j), pz = j * 5 + 1 + 3 * n(i, 83, j), l = 2 + 7 * n(i, 84, j) * n(i, 85, j), down = roof((int)px, (int)pz) - y;
         if (down < l && z > WALL + 9 && z < 33 && Math.hypot(x - px, z - pz) < 0.55 + 1.3 * (1 - down / l)) {
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- salt

   /** Bands of salt, bent a little. */
   static Block band(int x, int y, int z) {
      double t = y * 0.62 + 6 * soft(x, z, 15, 21) + 1.4 * soft(x + z, y * 2.5, 5, 22), f = t - Math.floor(t / 7) * 7;
      return f < 1.1 ? Blocks.PINK_TERRACOTTA : f < 2.9 ? Blocks.STRIPPED_CHERRY_WOOD : f < 4.6 ? Blocks.WHITE_TERRACOTTA
         : f < 5.4 ? Blocks.CALCITE : pick(x, y, z, Blocks.STRIPPED_CHERRY_WOOD, Blocks.WHITE_TERRACOTTA, Blocks.STRIPPED_CHERRY_WOOD);
   }

   /** The roof is quieter than the walls: long streaks of white in the rose. */
   private static Block above(int x, int y, int z) {
      double s = soft(x * 0.6 + z, z * 0.35 - x, 5, 24);
      return s > 0.72 ? Blocks.CALCITE : s > 0.5 ? Blocks.WHITE_TERRACOTTA : s > 0.16 ? Blocks.STRIPPED_CHERRY_WOOD : Blocks.PINK_TERRACOTTA;
   }

   /** Where light comes through the salt. */
   private static boolean vein(int x, int y, int z) {
      return soft(x + z, y * 1.9, 4.2, 91) > 0.74 && soft(x - z, y, 9, 92) > 0.42;
   }

   private static Block paving(int x, int z) {
      double s = 0.72 * soft(x, z, 9, 11) + 0.28 * soft(x, z, 2.6, 12);
      return s < 0.30 ? Blocks.SMOOTH_QUARTZ : s < 0.56 ? Blocks.WHITE_TERRACOTTA : s < 0.76 ? Blocks.CHERRY_PLANKS : Blocks.POLISHED_GRANITE;
   }

   // ---------------------------------------------------------------- the face

   private static double hill(double x, double y, double a, double b) {
      return Math.exp(-(x * x / a / a + y * y / b / b));
   }

   private static double across(int x) {
      return (x + 0.5 - FACE_X) / FACE_WIDE;
   }

   private static double up(int y) {
      return (y + 0.5 - FACE_Y) / FACE_TALL;
   }

   /** Where he stopped. */
   private static boolean rough(double x, double y) {
      return x > 0.52 + 0.26 * y + 0.09 * Math.sin(y * 9);
   }

   /** How far the face stands out of the wall, in blocks; 0 where it does not. */
   static int face(int bx, int by) {
      if (by < FACE_LOW || by > FACE_HIGH) {
         return 0;
      }
      double x = across(bx), y = up(by), r = x * x + y * y;
      if (r > 1.75) {
         return 0;
      }
      if (rough(x, y)) {
         return r < 1.6 ? (int)Math.round(1.6 + 2.6 * n(Math.floorDiv(bx, 3), 9, Math.floorDiv(by, 4)) + 1.0 * n(bx, 4, Math.floorDiv(by, 2))) : 0;
      }
      double d = 0;
      if (r > 0.9) {
         d = 3.2 * Math.max(0, 1 - Math.pow((Math.sqrt(r) - 1.10) / 0.24, 2)) + 0.5 * Math.sin(Math.atan2(x, y) * 14);
      }
      if (r < 1) {
         double ax = Math.abs(x), e = 1 + 4.2 * Math.sqrt(1 - r);
         e += 0.9 * hill(ax - 0.42, y - 0.30, 0.3, 0.06) - 1.9 * hill(ax - 0.42, y - 0.13, 0.2, 0.1) + 1.5 * hill(ax - 0.42, y - 0.08, 0.2, 0.055) - 1.0 * hill(ax - 0.42, y + 0.02, 0.22, 0.03);
         if (y < 0.28 && y > -0.27) {
            e += (0.9 + 1.7 * (0.28 - y) / 0.55) * Math.exp(-Math.pow(x / (0.09 + 0.08 * (0.28 - y)), 2));
         }
         e += 1.0 * hill(x, y + 0.44, 0.25, 0.045) + 1.0 * hill(x, y + 0.55, 0.22, 0.05) - 1.2 * hill(x, y + 0.495, 0.3, 0.022) + 1.0 * hill(x, y + 0.8, 0.22, 0.12) + 0.5 * hill(ax - 0.55, y + 0.2, 0.2, 0.16);
         d = Math.max(d, e);
      }
      return Math.max(0, (int)Math.round(d));
   }

   private static Block skin(int bx, int by, int k) {
      double x = across(bx), y = up(by), ax = Math.abs(x), r = Math.hypot(x, y);
      if (rough(x, y)) {
         return pick(bx, by, k, Blocks.PINK_TERRACOTTA, Blocks.STRIPPED_CHERRY_WOOD, Blocks.GRANITE, Blocks.PINK_TERRACOTTA);
      }
      if (r > 0.97) {
         return Math.sin(Math.atan2(x, y) * 14) > 0.3 ? Blocks.STRIPPED_CHERRY_WOOD : Blocks.CHERRY_PLANKS;
      }
      double lash = y - 0.5 * Math.pow(ax - 0.42, 2);
      if (Math.abs(ax - 0.42) < 0.25 && lash < 0.035 && lash > -0.045) {
         return Blocks.RED_TERRACOTTA;
      }
      if (Math.abs(ax - 0.42) < 0.27 && Math.abs(y - 0.33 + 0.5 * Math.pow(ax - 0.40, 2)) < 0.035) {
         return Blocks.STRIPPED_CHERRY_WOOD;
      }
      if (ax < 0.30 - 0.8 * Math.abs(y + 0.5) && Math.abs(y + 0.5) < 0.1) {
         return Math.abs(y + 0.5) < 0.022 ? Blocks.RED_TERRACOTTA : Blocks.PINK_TERRACOTTA;
      }
      if (Math.abs(ax - 0.1) < 0.05 && Math.abs(y + 0.26) < 0.035) {
         return Blocks.PINK_TERRACOTTA;
      }
      return n(bx, by, k) > 0.9 ? Blocks.WHITE_TERRACOTTA : n(bx, by, k) > 0.72 ? Blocks.CALCITE : Blocks.SMOOTH_QUARTZ;
   }

   /** One row of the face, washed away: what is there from now on. */
   static void smooth(net.minecraft.server.level.ServerLevel level, BlockPos middle, int y) {
      for (int x = -20; x <= 16; x++) {
         int out = face(x, y);
         if (out == 0) {
            continue;
         }
         for (int k = out; k >= 0; k--) {
            level.setBlock(middle.offset(x, y, WALL + k), k > 1 ? Blocks.AIR.defaultBlockState() : pick(x, y, 7, Blocks.CALCITE, Blocks.SMOOTH_QUARTZ, Blocks.CALCITE, Blocks.WHITE_TERRACOTTA).defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- building

   void build(FloorCanvas c) {
      int wide = X1 - X0 + 3, high = Y1 - Y0 + 3, deep = Z1 - Z0 + 3;
      boolean[][][] rock = new boolean[wide][high][deep];
      for (int x = 0; x < wide; x++) {
         for (int z = 0; z < deep; z++) {
            for (int y = 0; y < high; y++) {
               rock[x][y][z] = x == 0 || z == 0 || y == 0 || x == wide - 1 || z == deep - 1 || y == high - 1 || this.solid(x + X0 - 1, y + Y0 - 1, z + Z0 - 1);
            }
         }
      }
      List<int[]> veins = new ArrayList<>();
      for (int x = 1; x < wide - 1; x++) {
         for (int z = 1; z < deep - 1; z++) {
            for (int y = 1; y < high - 1; y++) {
               if (!rock[x][y][z] || rock[x - 1][y][z] && rock[x + 1][y][z] && rock[x][y - 1][z] && rock[x][y + 1][z] && rock[x][y][z - 1] && rock[x][y][z + 1]) {
                  continue;
               }
               int bx = x + X0 - 1, by = y + Y0 - 1, bz = z + Z0 - 1;
               double floor = this.ground(bx, bz);
               if (!Double.isNaN(floor) && by == (int)Math.floor(floor) - 1) {
                  this.step(c, bx, bz, floor);
               } else if (vein(bx, by, bz) && !(room(bx, bz) && by < 7)) {
                  c.set(bx, by, bz, Blocks.PINK_STAINED_GLASS);
                  veins.add(new int[] {x, y, z});
               } else {
                  c.set(bx, by, bz, !rock[x][y - 1][z] && by > 12 ? above(bx, by, bz) : band(bx, by, bz));
               }
            }
         }
      }
      for (int[] v : veins) {
         for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
            int x = v[0] + d[0], y = v[1] + d[1], z = v[2] + d[2], bx = x + X0 - 1, by = y + Y0 - 1, bz = z + Z0 - 1;
            if (rock[x][y][z] && c.empty(bx, by, bz) && x > 0 && z > 0 && y > 0 && x < wide - 1 && z < deep - 1 && y < high - 1) {
               c.set(bx, by, bz, Blocks.PEARLESCENT_FROGLIGHT);
            }
         }
      }
      this.wall(c);
      this.shop(c);
      this.gallery(c);
      this.his(c);
      this.houses(c);
      this.washing(c, this.washing);
      this.table(c, this.table);
   }

   private void step(FloorCanvas c, int x, int z, double h) {
      int y = (int)Math.floor(h);
      if (room(x, z)) {
         c.set(x, y - 1, z, (z & 1) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
         return;
      }
      c.set(x, y - 1, z, paving(x, z));
      if (h > y) {
         c.set(x, y, z, soft(x, z, 5, 13) > 0.5 ? Blocks.CHERRY_SLAB : Blocks.POLISHED_GRANITE_SLAB);
      }
   }

   private void wall(FloorCanvas c) {
      for (int x = -22; x <= 18; x++) {
         for (int y = FACE_LOW; y <= FACE_HIGH; y++) {
            int out = face(x, y);
            for (int k = Math.max(1, out - 3); k <= out; k++) {
               c.set(x, y, WALL + k, skin(x, y, k));
            }
         }
      }
   }

   /** Two gutters, a worn round where he works, and tools against the walls. */
   private void shop(FloorCanvas c) {
      // light from below on her
      for (int x = -12; x <= 7; x++) {
         if (x % 4 != 0) {
            c.set(x, SHOP - 1, -35, Blocks.WHITE_STAINED_GLASS);
            c.set(x, SHOP - 2, -35, Blocks.OCHRE_FROGLIGHT);
         }
      }
      for (int z = -40; z <= -12; z++) {
         for (int s = -1; s <= 1; s += 2) {
            c.set(s * 13, SHOP - 1, z, z % 7 == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.PINK_STAINED_GLASS);
            c.set(s * 13, SHOP - 2, z, Blocks.PEARLESCENT_FROGLIGHT);
         }
      }
      for (double[] b : BLOCKS) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               c.set((int)Math.floor(b[0]) + dx, SHOP - 1, (int)Math.floor(b[1]) + dz, dx == 0 && dz == 0 ? Blocks.RED_TERRACOTTA : Blocks.PINK_TERRACOTTA);
            }
         }
      }
      // scaffolds before the half that was never done
      for (int x = 12; x <= 17; x++) {
         for (int y = 3; y <= 17; y += 5) {
            c.set(x, y, -39, Blocks.SPRUCE_PLANKS);
            c.set(x, y, -40, Blocks.SPRUCE_PLANKS);
         }
      }
      for (int x : new int[] {12, 17}) {
         for (int y = SHOP; y <= 20; y++) {
            if (c.empty(x, y, -39)) {
               c.set(x, y, -39, Blocks.SPRUCE_FENCE);
            }
         }
      }
      c.set(14, 4, -39, Blocks.LANTERN);
      c.set(16, 14, -39, Blocks.LANTERN);
      int[][] heaps = {{-23, -17}, {23, -33}, {-12, -13}, {24, -18}, {-22, -33}};
      for (int[] h : heaps) {
         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               double t = 2.6 - Math.hypot(dx, dz) + n(h[0] + dx, 3, h[1] + dz) - 0.6;
               for (int y = 0; y < t && y < 2; y++) {
                  if (shop(h[0] + dx, h[1] + dz) < 1 && c.empty(h[0] + dx, SHOP + y, h[1] + dz)) {
                     c.set(h[0] + dx, SHOP + y, h[1] + dz, pick(dx, y, dz, Blocks.PINK_TERRACOTTA, Blocks.CALCITE, Blocks.STRIPPED_CHERRY_WOOD));
                  }
               }
            }
         }
      }
      for (int[] b : new int[][] {{-25, -22}, {-25, -21}, {25, -29}}) {
         if (c.empty(b[0], SHOP, b[1])) {
            c.set(b[0], SHOP, b[1], Blocks.BARREL);
         }
      }
   }

   private void gallery(FloorCanvas c) {
      for (int x = -8; x <= 8; x++) {
         for (int z = 34; z <= 50; z++) {
            double d = Math.hypot(x, z - 42);
            if (d <= 6.4) {
               c.set(x, 9, z, (x & 1) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
            } else if (d < 7.7 && z < 41 && Double.isNaN(this.ground(x, z))) {
               c.set(x, 9, z, Blocks.SPRUCE_LOG);
               c.set(x, 10, z, Blocks.CHERRY_FENCE);
               c.set(x, 11, z, Blocks.CHERRY_FENCE);
            }
         }
      }
      // props of the old mine
      for (int[] p : new int[][] {{-5, 38}, {5, 38}}) {
         for (int y = 10; y < 17; y++) {
            c.set(p[0], y, p[1], Blocks.STRIPPED_SPRUCE_LOG);
         }
      }
      for (int x = -6; x <= 6; x++) {
         c.set(x, 17, 38, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
      }
      c.set(4, 16, 38, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      c.set(5, 10, 45, Blocks.BARREL);
      c.set(4, 10, 46, Blocks.BARREL);
   }

   /** The only room of wood. */
   private void his(FloorCanvas c) {
      for (int y = 1; y <= 4; y++) {
         for (int z = 15; z <= 22; z++) {
            for (int x = -5; x <= 5; x += 10) {
               c.set(x, y, z, z % 3 == 0 ? Blocks.STRIPPED_SPRUCE_LOG : y == 1 ? Blocks.SPRUCE_PLANKS : Blocks.WHITE_TERRACOTTA);
            }
         }
         for (int x = -5; x <= 5; x++) {
            c.set(x, y, 23, x % 3 == 0 ? Blocks.STRIPPED_SPRUCE_LOG : y == 1 ? Blocks.SPRUCE_PLANKS : Blocks.WHITE_TERRACOTTA);
            if (Math.abs(x) > 1) {
               c.set(x, y, 14, Math.abs(x) == 2 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.WHITE_TERRACOTTA);
            }
         }
      }
      for (int x = -5; x <= 5; x++) {
         for (int z = 14; z <= 23; z++) {
            c.set(x, 5, z, (z & 1) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
         }
      }
      // the door frame seen from the way
      for (int y = 1; y <= 4; y++) {
         c.set(-2, y, 13, Blocks.STRIPPED_SPRUCE_LOG);
         c.set(2, y, 13, Blocks.STRIPPED_SPRUCE_LOG);
      }
      for (int x = -2; x <= 2; x++) {
         c.set(x, 5, 13, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
      }
      c.set(0, 4, 18, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      c.set(-4, 1, 21, Blocks.BROWN_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT));
      c.set(-4, 1, 22, Blocks.BROWN_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.HEAD));
      for (int x = 1; x <= 3; x++) {
         c.set(x, 1, 21, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
      }
      c.set(2, 1, 19, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
      c.set(4, 1, 15, Blocks.BARREL);
      c.set(4, 2, 15, Blocks.FLOWER_POT);
      c.set(4, 1, 16, Blocks.BOOKSHELF);
      c.set(-4, 1, 15, Blocks.STONECUTTER);
   }

   // ---------------------------------------------------------------- houses, cut out of the salt they stand in

   private void houses(FloorCanvas c) {
      for (Area a : new Area[] {this.first, this.second}) {
         int k = a == this.first ? 0 : 5;
         double[] turns = {12, 66, 118, 172, 232, 290, 335};
         for (int i = 0; i < turns.length; i++) {
            double q = Math.toRadians(turns[i] + 7 * k);
            Direction out = Direction.fromYRot(Math.toDegrees(Math.atan2(-Math.sin(q), Math.cos(q))));
            int x = (int)Math.round(a.x + Math.sin(q) * (a.rx - 0.6)), z = (int)Math.round(a.z + Math.cos(q) * (a.rz - 0.6));
            this.house(c, x, a.y, z, out, 3 + (i + k) % 2, 4 + (i * 3 + k) % 3, i + k);
         }
      }
      // roofs over the roofs, for those who look down from the Gallery
      int[][] tops = {{-13, 28, 0}, {13, 28, 1}, {-37, -4, 2}, {37, -9, 3}, {-20, -5, 0}, {38, 26, 1}, {-38, 31, 2}, {20, 27, 3}, {24, 30, 2}};
      for (int i = 0; i < tops.length; i++) {
         int x = tops[i][0], z = tops[i][1], y = this.mass(x, z);
         if (this.free(x, z, 3) && hollow(x, y + 5, z)) {
            this.house(c, x, y, z, Direction.from2DDataValue(tops[i][2] == 1 ? 0 : 2), 2, 3, i + 20);
         }
      }
   }

   private boolean free(int x, int z, int r) {
      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (!Double.isNaN(this.ground(x + dx, z + dz))) {
               return false;
            }
         }
      }
      return true;
   }

   /** A front {@code half} to each side of its door, its back to {@code out}; nothing where a way comes through. */
   private void house(FloorCanvas c, int x, int y, int z, Direction out, int half, int high, int seed) {
      Direction side = out.getClockWise();
      for (int a = -half - 1; a <= half + 1; a++) {
         for (Way w : this.ways) {
            double px = x + side.getStepX() * a, pz = z + side.getStepZ() * a;
            if (w.at(px, pz)[1] < w.half + 1.4 || w.at(px + out.getStepX() * 3, pz + out.getStepZ() * 3)[1] < w.half + 1) {
               return;
            }
         }
      }
      Block wall = seed % 3 == 0 ? Blocks.SMOOTH_QUARTZ : seed % 3 == 1 ? Blocks.WHITE_TERRACOTTA : Blocks.CHERRY_PLANKS, beam = seed % 2 == 0 ? Blocks.STRIPPED_CHERRY_LOG : Blocks.POLISHED_GRANITE;
      Block tile = seed % 2 == 0 ? Blocks.GRANITE_STAIRS : Blocks.CHERRY_STAIRS, ridge = seed % 2 == 0 ? Blocks.GRANITE : Blocks.CHERRY_PLANKS;
      for (int a = -half; a <= half; a++) {
         for (int d = 0; d <= 3; d++) {
            int px = x + side.getStepX() * a + out.getStepX() * d, pz = z + side.getStepZ() * a + out.getStepZ() * d;
            boolean edge = d == 0 || Math.abs(a) == half;
            for (int h = 0; h <= high + half - Math.abs(a); h++) {
               if (edge) {
                  boolean corner = Math.abs(a) == half && (d == 0 || d == 3) || h == high && d == 0;
                  c.set(px, y + h, pz, corner && h <= high ? beam : wall);
               } else {
                  c.set(px, y + h, pz, h == 2 ? Blocks.PEARLESCENT_FROGLIGHT : wall);
               }
            }
         }
      }
      // windows, with light behind them, and a door with a step
      for (int a : new int[] {-half + 1, half - 1}) {
         if (Math.abs(a) < 2 && half > 2 || half == 2 && a < 0) {
            continue;
         }
         int px = x + side.getStepX() * a, pz = z + side.getStepZ() * a;
         c.set(px, y + 2, pz, seed % 4 == 1 ? Blocks.WHITE_STAINED_GLASS : Blocks.PINK_STAINED_GLASS);
         c.set(px + out.getStepX(), y + 2, pz + out.getStepZ(), Blocks.PEARLESCENT_FROGLIGHT);
         if (high > 4) {
            c.set(px, y + 3, pz, Blocks.PINK_STAINED_GLASS);
            c.set(px + out.getStepX(), y + 3, pz + out.getStepZ(), Blocks.PEARLESCENT_FROGLIGHT);
         }
         c.set(px - out.getStepX(), y + 1, pz - out.getStepZ(), Blocks.CHERRY_TRAPDOOR.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, Half.TOP).setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, out));
      }
      int door = half == 2 ? -1 : 0, dx = x + side.getStepX() * door, dz = z + side.getStepZ() * door;
      c.set(dx, y, dz, Blocks.STRIPPED_CHERRY_LOG);
      c.set(dx, y + 1, dz, Blocks.STRIPPED_CHERRY_LOG);
      c.set(dx, y + 2, dz, Blocks.CHISELED_QUARTZ_BLOCK);
      // the roof: a gable to the street
      for (int a = -half - 1; a <= half + 1; a++) {
         int h = y + high + 1 + half - Math.abs(a);
         for (int d = -1; d <= 3; d++) {
            int px = x + side.getStepX() * a + out.getStepX() * d, pz = z + side.getStepZ() * a + out.getStepZ() * d;
            c.set(px, h, pz, a == 0 ? ridge.defaultBlockState() : tile.defaultBlockState().setValue(StairBlock.FACING, a < 0 ? side : side.getOpposite()));
         }
      }
      if (seed % 2 == 1) {
         int px = x + side.getStepX() + out.getStepX() * 2, pz = z + side.getStepZ() + out.getStepZ() * 2;
         for (int h = 0; h < 3; h++) {
            c.set(px, y + high + half + h, pz, Blocks.PINK_TERRACOTTA);
         }
      }
   }

   // ---------------------------------------------------------------- what stands in the streets

   /** Where the people of the street stand: shape, x, z off the middle of the area (x is turned over with the arrangement), yaw. */
   record Person(String shape, double x, double z, float yaw) {
   }

   static final Person[] WASHING = {new Person("wash", -9.5, -3, 250), new Person("wash", 7, -8.5, 40), new Person("lines", 1.5, 9, 185), new Person("mender", -6, 8, 200), new Person("hoop", 9, 4, 120)};
   static final Person[] TABLE = {new Person("table", 0, -7.5, 0), new Person("dice", 9, 4.5, 130), new Person("cradle", -9.5, 4, 230), new Person("mender", -4, 9.5, 190), new Person("hoop", 4.5, 9, 160)};

   /** The people of one of the areas, where they really stand. */
   List<Person> people(Area a) {
      List<Person> all = new ArrayList<>();
      int s = a.x < 0 ? 1 : -1;
      for (Person p : a == this.washing ? WASHING : TABLE) {
         all.add(new Person(p.shape, a.x + p.x * s, a.z + p.z, p.yaw * s));
      }
      return all;
   }

   private void body(FloorCanvas c, double x, int y, double z) {
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      for (int h = 0; h < 2; h++) {
         if (c.empty(bx, y + h, bz)) {
            c.set(bx, y + h, bz, Blocks.BARRIER);
         }
      }
   }

   private void washing(FloorCanvas c, Area a) {
      for (Person p : this.people(a)) {
         this.body(c, p.x, a.y, p.z);
      }
      // the well, dry
      int s = a.x < 0 ? 1 : -1, wx = (int)a.x + 8 * s, wz = (int)a.z - 2;
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            c.set(wx + dx, a.y, wz + dz, dx == 0 && dz == 0 ? Blocks.PINK_CONCRETE_POWDER : Blocks.CHISELED_QUARTZ_BLOCK);
            c.set(wx + dx, a.y + 4, wz + dz, dx == 0 ? Blocks.CHERRY_PLANKS.defaultBlockState() : Blocks.CHERRY_STAIRS.defaultBlockState().setValue(StairBlock.FACING, dx < 0 ? Direction.EAST : Direction.WEST));
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         for (int h = 1; h < 4; h++) {
            c.set(wx, a.y + h, wz + d, Blocks.CHERRY_FENCE);
         }
      }
      c.set(wx, a.y + 3, wz, Blocks.CHAIN);
   }

   private void table(FloorCanvas c, Area a) {
      for (Person p : this.people(a)) {
         if (!p.shape.equals("table")) {
            this.body(c, p.x, a.y, p.z);
         }
      }
      // the table itself: benches to both sides, a cloth on it
      int x = (int)a.x, z = (int)Math.round(a.z - 7.5);
      for (int dx = -4; dx <= 4; dx++) {
         c.set(x + dx, a.y, z, Math.abs(dx) == 4 || dx == 0 ? Blocks.QUARTZ_PILLAR.defaultBlockState() : Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
         c.set(x + dx, a.y + 1, z, dx % 2 == 0 ? Blocks.WHITE_CARPET : Blocks.PINK_CARPET);
         c.set(x + dx, a.y, z - 2, Blocks.CHERRY_SLAB);
         c.set(x + dx, a.y, z + 2, Blocks.CHERRY_SLAB);
      }
      // garlands from house to house
      for (int dx = -9; dx <= 9; dx += 9) {
         for (int h = 0; h < 5; h++) {
            if (c.empty(x + dx, a.y + h, z - 3) && Math.abs(dx) == 9) {
               c.set(x + dx, a.y + h, z - 3, Blocks.CHERRY_FENCE);
            }
         }
      }
      for (int dx = -9; dx <= 9; dx++) {
         int h = a.y + 5 - (Math.abs(dx) < 3 ? 1 : 0);
         if (c.empty(x + dx, h, z - 3)) {
            c.set(x + dx, h, z - 3, dx % 3 == 0 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.PINK_WOOL);
         }
      }
   }

   // ---------------------------------------------------------------- the way that is closed

   /** What is barred until both areas are quiet: the mouth of the way to the Workshop. */
   List<BlockPos> gap() {
      List<BlockPos> all = new ArrayList<>();
      Way w = this.ways[3];
      for (int x = -30; x <= 30; x++) {
         for (int z = -12; z <= -5; z++) {
            double[] at = w.at(x, z);
            if (at[0] > 0.44 && at[0] < 0.62 && at[1] < 4.4 && !Double.isNaN(this.ground(x, z))) {
               for (int y = -2; y < 7; y++) {
                  all.add(new BlockPos(x, y, z));
               }
            }
         }
      }
      return all;
   }

   /** The middle of that mouth: x, z, and which way it leads. */
   double[] mouth() {
      Way w = this.ways[3];
      double l = Math.hypot(w.x1 - w.x0, w.z1 - w.z0);
      return new double[] {w.x0 + (w.x1 - w.x0) * 0.53, w.z0 + (w.z1 - w.z0) * 0.53, (w.x1 - w.x0) / l, (w.z1 - w.z0) / l};
   }
}
