package com.sololeveling;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** What stands still in gate s5: the sun and its table, the outer ring with its two quays, and the unseen path of every world (docs/gates/s5-orrery.md, sections 4 and 5). */
final class GateS5Place {
   /** The sun's middle and its half width. */
   static final int SUN = 27, ROUND = 8;
   /** The foot of the quays. */
   static final int QUAY = 8;

   private GateS5Place() {
   }

   private static BlockState verd(int x, int y, int z) {
      double h = GateS5Worlds.hash(x, y, z);
      return (h > 0.62 ? Blocks.WAXED_WEATHERED_CUT_COPPER : h > 0.12 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.DARK_PRISMARINE).defaultBlockState();
   }

   /** The foot of one of the four horns on the table. */
   static boolean horn(int x, int z) {
      int a = Math.abs(x), b = Math.abs(z);
      return a >= 8 && a <= 10 && b >= 8 && b <= 10 && a + b > 16 && a + b < 20;
   }

   /** The table's outer plates: what falls in the second phase. A spoke to each horn stays. */
   static boolean falls(int x, int z) {
      double d = Math.hypot(x, z);
      return d > 7.4 && d < 14.4 && Math.abs(Math.abs(x) - Math.abs(z)) > 2;
   }

   /** The table's top at this column, plates and hub. */
   static BlockState table(int x, int z) {
      double d = Math.hypot(x, z), a = Math.atan2(z, x) / Math.PI * 8.0;
      if (Math.abs(d - 13.6) < 0.55 || Math.abs(d - 6.9) < 0.5) {
         return Blocks.GOLD_BLOCK.defaultBlockState();
      }
      if (d < 2.3) {
         return Blocks.WAXED_OXIDIZED_CHISELED_COPPER.defaultBlockState();
      }
      if (d > 7.4 && Math.abs(a - Math.rint(a)) * d * 0.4 < 0.42) {
         return Blocks.DARK_PRISMARINE.defaultBlockState();
      }
      return Math.floorMod((int)Math.floor(d / 2.2), 2) == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState() : verd(x, 0, z);
   }

   static void build(FloorCanvas c, int arrangement) {
      still(c);
      path(c, arrangement);
      for (int x = -98; x <= 98; x += 7) {
         for (int z = -105; z <= 105; z += 7) {
            double d = Math.hypot(x, z);
            if (d < 106) {
               light(c, x, 6, z);
            }
         }
      }
      for (int k = 0; k < 40; k++) {
         double t = Math.PI * 2 * k / 40;
         light(c, (int)Math.round(Math.cos(t) * GateS5Orbit.WIDE), 14, (int)Math.round(Math.sin(t) * GateS5Orbit.LONG));
      }
   }

   private static void light(FloorCanvas c, int x, int y, int z) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Sculpt.UNSEEN);
      }
   }

   private static void still(FloorCanvas c) {
      // the table
      for (int x = -14; x <= 14; x++) {
         for (int z = -14; z <= 14; z++) {
            double d = Math.hypot(x, z);
            if (d >= 14.4) {
               continue;
            }
            c.set(x, -1, z, table(x, z));
            if (d < 7.4) {
               c.set(x, -2, z, d > 5.5 ? Blocks.WAXED_WEATHERED_COPPER : Blocks.WAXED_OXIDIZED_COPPER);
               if (d < 5) {
                  c.set(x, -3, z, Blocks.DARK_PRISMARINE);
               }
            }
         }
      }
      // four horns that hold up the sun
      for (int k = 0; k < 4; k++) {
         double a = Math.PI * (k / 2.0 + 0.25);
         for (int i = 0; i <= 120; i++) {
            double t = i / 120.0, r = 12.7 + 1.5 * Math.sin(t * 2.6) - 6.4 * t * t, y = 21.0 * t, thick = 1.25 - 0.55 * t;
            double x = Math.cos(a) * r, z = Math.sin(a) * r;
            for (int bx = (int)Math.floor(x - thick + 0.5); bx <= Math.floor(x + thick + 0.5); bx++) {
               for (int bz = (int)Math.floor(z - thick + 0.5); bz <= Math.floor(z + thick + 0.5); bz++) {
                  int by = (int)Math.floor(y);
                  if (Math.hypot(bx - x, bz - z) < thick + 0.15 && (by > 2 || horn(bx, bz))) {
                     c.set(bx, by, bz, by % 6 == 5 ? Blocks.GOLD_BLOCK.defaultBlockState() : by % 6 == 0 && by > 0 ? Blocks.WAXED_OXIDIZED_CHISELED_COPPER.defaultBlockState() : verd(bx, by, bz));
                  }
               }
            }
         }
         for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
               if (horn(x, z)) {
                  for (int y = 0; y <= 2; y++) {
                     c.set(x, y, z, y == 0 ? Blocks.GOLD_BLOCK.defaultBlockState() : verd(x, y, z));
                  }
               }
            }
         }
      }
      // the sun
      for (int x = -ROUND; x <= ROUND; x++) {
         for (int y = -ROUND; y <= ROUND; y++) {
            for (int z = -ROUND; z <= ROUND; z++) {
               double d = Math.sqrt(x * x + y * y + z * z);
               if (d < 8.35 && d > 6.7) {
                  double n = GateS5Worlds.soft(x + y * 0.8 + 40, z - y * 0.8 + 40, 2.6, 71);
                  c.set(x, SUN + y, z, n > 0.7 ? Blocks.SHROOMLIGHT : n < 0.25 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.OCHRE_FROGLIGHT);
               }
            }
         }
      }
      // the outer ring: whole, but for a gap where time has been at it
      for (int x = -107; x <= 107; x++) {
         for (int z = -107; z <= 107; z++) {
            double d = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(z, x));
            if (d < 101.4 || d > 106.4 || a > -72 && a < -52 && GateS5Worlds.hash(x, 5, z) > 0.12) {
               continue;
            }
            boolean rim = d < 102.3 || d > 105.5;
            c.set(x, QUAY - 1, z, rim ? Blocks.GOLD_BLOCK.defaultBlockState() : verd(x, 9, z));
            if (!rim && Math.floorMod((int)Math.floor(a * 1.8), 4) != 0) {
               c.set(x, QUAY - 2, z, Blocks.WAXED_OXIDIZED_COPPER);
            }
         }
      }
      quay(c, 1);
      quay(c, -1);
      stairs(c);
   }

   /** A landing on the ring and a tongue out to where the comet passes. */
   private static void quay(FloorCanvas c, int s) {
      for (int x = -7; x <= 7; x++) {
         for (int z = 98; z <= 108; z++) {
            if (z < 101 && Math.abs(x) > 3 || z > 105 && Math.hypot(x, z - 104) > 7.4) {
               continue;
            }
            if (s < 0 && GateS5Worlds.hash(x, 6, z) > 0.86 && z != 100 && Math.abs(x) > 1) {
               continue;
            }
            boolean rim = z == 98 || z < 101 && Math.abs(x) == 3;
            c.set(x, QUAY - 1, s * z, rim ? Blocks.GOLD_BLOCK.defaultBlockState() : verd(x, 7, z));
            c.set(x, QUAY - 2, s * z, Blocks.WAXED_OXIDIZED_COPPER);
         }
      }
      // two lamps, a rail behind
      for (int x = -7; x <= 7; x += 14) {
         c.set(x, QUAY - 1, s * 103, Blocks.GOLD_BLOCK);
         c.set(x, QUAY - 1, s * 104, Blocks.GOLD_BLOCK);
         for (int y = 0; y < 3; y++) {
            c.set(x, QUAY + y, s * 104, y == 2 ? Blocks.OCHRE_FROGLIGHT : Blocks.WAXED_OXIDIZED_COPPER);
         }
      }
      for (int x = -6; x <= 6; x++) {
         int z = Math.abs(x) < 2 ? 108 : Math.abs(x) < 4 ? 108 : Math.abs(x) < 6 ? 107 : 106;
         c.put(x, QUAY - 1, s * z, Blocks.WAXED_WEATHERED_CUT_COPPER);
         c.set(x, QUAY, s * z, Blocks.PRISMARINE_WALL);
      }
   }

   /** Two stairs of half steps from the south quay down to where the first world lies. */
   private static void stairs(FloorCanvas c) {
      for (int x = -4; x <= 4; x++) {
         for (int z = 99; z <= 100; z++) {
            c.set(x, -1, z, z == 99 ? Blocks.GOLD_BLOCK.defaultBlockState() : verd(x, 1, z));
            c.set(x, -2, z, Blocks.WAXED_OXIDIZED_COPPER);
         }
      }
      BlockState low = Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB.defaultBlockState(), high = low.setValue(SlabBlock.TYPE, SlabType.DOUBLE);
      for (int s = -1; s <= 1; s += 2) {
         for (int k = 1; k <= 16; k++) {
            int x = s * (4 + k), y = (k - 1) / 2;
            for (int z = 99; z <= 100; z++) {
               // feet at k / 2
               c.set(x, y, z, k % 2 == 1 ? low : high);
               c.set(x, y - 1, z, Blocks.WAXED_OXIDIZED_COPPER);
               for (int up = 1; up <= 3; up++) {
                  c.air(x, y + up, z);
               }
            }
            c.set(x, y + (k % 2 == 1 ? 0 : 1), 101, Blocks.PRISMARINE_WALL);
         }
         for (int x = 21; x <= 24; x++) {
            for (int z = 98; z <= 101; z++) {
               if (Math.hypot(x, z) > 100.6) {
                  c.set(s * x, QUAY - 1, z, verd(x, 3, z));
                  for (int up = 0; up <= 3; up++) {
                     c.air(s * x, QUAY + up, z);
                  }
               }
            }
         }
      }
   }

   /** Every block some world's body can ever touch. */
   private static void path(FloorCanvas c, int arrangement) {
      java.util.Set<Long> all = new java.util.TreeSet<>();
      for (int way = 0; way < GateS5Orbit.WAYS; way++) {
         GateS5Worlds.World world = GateS5Worlds.of(GateS5Orbit.WORLD[arrangement][way]);
         int steps = way == GateS5Orbit.COMET ? 1700 : (int)(GateS5Orbit.RADIUS[way] * 18);
         boolean[] seen = new boolean[256 * 256 * 8];
         int[][] columns = new int[(2 * world.r + 1) * (2 * world.r + 1)][];
         int n = 0;
         for (int x = -world.r; x <= world.r; x++) {
            for (int z = -world.r; z <= world.r; z++) {
               int layers = 0;
               for (int y = -1; y <= GateS5Worlds.BODY; y++) {
                  layers |= world.body(x, y, z) > 0 ? 1 << y + 1 : 0;
               }
               if (layers != 0) {
                  columns[n++] = new int[]{x, z, layers};
               }
            }
         }
         for (int i = 0; i < steps; i++) {
            double a = 360.0 * i / steps, mx = GateS5Orbit.x(way, a), mz = GateS5Orbit.z(way, a);
            for (int k = 0; k < n; k++) {
               int x = (int)Math.floor(mx + columns[k][0]), z = (int)Math.floor(mz + columns[k][1]);
               for (int y = 0; y < 6; y++) {
                  if ((columns[k][2] >> y & 1) != 0) {
                     int at = (x + 128) * 256 * 8 + (z + 128) * 8 + y;
                     seen[at] = seen[at + 8] = seen[at + 2048] = seen[at + 2056] = true;
                  }
               }
            }
         }
         for (int at = 0; at < seen.length; at++) {
            if (seen[at]) {
               all.add(Sculpt.key(at / 2048 - 128, at % 8 - 1 + GateS5Orbit.y(way), at / 8 % 256 - 128));
            }
         }
      }
      BlockState ground = GateS5.path().setValue(GateS5Path.GROUND, true), above = GateS5.path();
      for (long k : all) {
         int x = (int)(k >> 40) - 512, y = (int)(k >> 20 & 0xFFFFF) - 512, z = (int)(k & 0xFFFFF) - 512;
         if (c.empty(x, y, z)) {
            c.set(x, y, z, y == -1 || y == GateS5Orbit.HIGH - 1 ? ground : above);
         }
      }
   }
}
