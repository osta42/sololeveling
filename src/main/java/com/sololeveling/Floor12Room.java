package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Floor 12 in blocks (docs/floors/12-frozen-reservoir.md, sections 2 and 4): the lake's black sheet one block thick over
 * empty air, the lit ward under it, the quay, the vault, and the sluice with what poured out of it.
 */
final class Floor12Room {
   /** Feet on the ward's floor. */
   static final int WARD = -16;
   /** The lights of one bay of the ward: x, y, z from its middle, and how bright. The fight turns them up and down. */
   static final int[][] LAMPLIGHT = {{1, -10, 0, 15}, {-9, -14, -3, 12}, {9, -14, 3, 12}, {-5, -13, 3, 13}, {5, -13, -3, 13}};
   /** Where lamps stand on the lake's bed outside the ward. */
   static final int[][] POSTS = {{-44, 34}, {44, 38}, {-54, 0}, {54, 2}, {-46, -36}, {46, -39}, {-20, 50}, {22, 50}};

   private Floor12Room() {
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, Math.clamp(level, 0, 15));
   }

   /** The middle of a bay of the ward, 0 in the north. */
   static int bay(int i) {
      return -36 + 12 * i;
   }

   private static boolean hall(int x, int z) {
      return Floor12Ice.round(x, z) <= 1;
   }

   private static boolean open(int x, int z) {
      return hall(x, z) || Math.abs(x) <= 17 && z >= -76 && z <= -58 || Math.abs(x) <= 12 && z >= 56 && z <= 77;
   }

   /** The underside of the roof. */
   static int roof(int x, int z) {
      if (hall(x, z)) {
         double r = Floor12Ice.round(x, z), h = 26 + 24 * Math.sqrt(1 - r * r);
         return (int)Math.floor(Math.max(h, z < -20 && Math.abs(x) <= 18 ? throat(x) : 0));
      }
      return z < 0 ? (int)Math.floor(throat(x)) : (int)Math.floor(8 + 4 * Math.sqrt(1 - x * x / 169.0));
   }

   /** The barrel over the sluice, running into the vault. */
   private static double throat(int x) {
      return 33 + 13 * Math.sqrt(Math.max(0, 1 - x * x / (18.2 * 18.2)));
   }

   static void build(FloorCanvas c) {
      ground(c);
      walls(c);
      vault(c);
      piers(c);
      landing(c);
      sluice(c);
      ward(c);
      stair(c);
      barge(c);
      for (double[] h : Floor12Ice.HEAPS) {
         for (int k = -1; k <= 1; k++) {
            int x = (int)Math.round(h[0] + h[2] * k), z = (int)Math.round(h[1] + h[3] * k);
            c.set(x, 0, z, Sculpt.WALL);
            if (k == 0) {
               c.set(x, 1, z, Sculpt.WALL);
            }
         }
      }
      lights(c);
   }

   // ---------------------------------------------------------------- what is walked on, and what is under it

   private static void ground(FloorCanvas c) {
      for (int z = -79; z <= 79; z++) {
         for (int x = -78; x <= 78; x++) {
            byte k = Floor12Ice.kind(x, z);
            boolean lake = Floor12Ice.lake(x, z);
            double p = Sculpt.hash(x, 7, z);
            if (lake) {
               c.set(x, -17, z, p < 0.4 ? Blocks.BLACKSTONE : p < 0.62 ? Blocks.BLACK_CONCRETE : p < 0.8 ? Blocks.GRAY_CONCRETE : Blocks.COBBLED_DEEPSLATE);
               Block top = k == Floor12Ice.BLACK ? FloorBlocks.BLACK_ICE.get() : k == Floor12Ice.CUT ? cut(x, z) : p < 0.11 ? Blocks.CALCITE : Blocks.SNOW_BLOCK;
               c.set(x, -1, z, top);
            } else {
               boolean edge = false;
               for (int i = 0; i < 9 && !edge; i++) {
                  edge = Floor12Ice.lake(x + i % 3 - 1, z + i / 3 - 1);
               }
               if (edge) {
                  for (int y = -17; y <= -1; y++) {
                     c.set(x, y, z, y == -2 || y == -9 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Sculpt.hash(x, y, z) < 0.3 ? Blocks.COBBLED_DEEPSLATE : Blocks.BLACKSTONE);
                  }
               }
               if (open(x, z)) {
                  if (k == Floor12Ice.STEP) {
                     c.set(x, 0, z, (int)(Math.toDegrees(Math.atan2(z + 2, x)) + 360) % 4 == 0 ? Blocks.WAXED_CUT_COPPER_SLAB : Blocks.POLISHED_BLACKSTONE_SLAB);
                  } else {
                     double a = Math.atan2((z + 2) / 66.0, x / 74.0) * 70;
                     boolean joint = Math.floorMod((int)Math.floor(a), 6) == 0;
                     c.set(x, 0, z, joint ? Blocks.POLISHED_TUFF : p < 0.05 ? Blocks.CALCITE : Blocks.POLISHED_DEEPSLATE);
                  }
               }
            }
         }
      }
      // the hoist's foot
      c.set(69, 1, -25, Blocks.POLISHED_BLACKSTONE);
   }

   private static Block cut(int x, int z) {
      int i = x - 30, j = z + 35;
      boolean line = i == 0 || i == 4 || i == 9 || i == 13 || i == 18 || i == 22 || j % 4 == 0;
      return line ? Blocks.SNOW_BLOCK : FloorBlocks.PALE_ICE.get();
   }

   // ---------------------------------------------------------------- the hall

   private static void walls(FloorCanvas c) {
      for (int z = -79; z <= 79; z++) {
         for (int x = -78; x <= 78; x++) {
            if (open(x, z)) {
               continue;
            }
            int high = -1;
            for (int i = 0; i < 9; i++) {
               int nx = x + i % 3 - 1, nz = z + i / 3 - 1;
               if (open(nx, nz)) {
                  high = Math.max(high, roof(nx, nz));
               }
            }
            if (high < 0) {
               continue;
            }
            double a = Math.atan2((z + 2) / 66.0, x / 74.0) / (Math.PI * 2) * 16, side = Math.abs(a - Math.floor(a) - 0.5) * 27.5;
            // between two piers a blind arch: s is how far from its middle
            double s = 13.75 - side;
            for (int y = 0; y <= high; y++) {
               double p = Sculpt.hash(x, y, z), arch = y < 13 ? s : Math.hypot(s, y - 13);
               if (y <= 3 && p < 0.42 - y * 0.09) {
                  c.set(x, y, z, Blocks.PACKED_ICE);
               } else if (z > 64 && Math.abs(x) <= 13) {
                  c.set(x, y, z, y == 5 ? Sculpt.OLDBRASS : Sculpt.DEEP);
               } else if (y == 1 || y == 22 || y == 23) {
                  c.set(x, y, z, Sculpt.BLACK);
               } else if (y < 22 && Math.abs(arch - 8.6) < 0.75) {
                  c.set(x, y, z, Blocks.CALCITE);
               } else if (y < 22 && arch < 8) {
                  c.set(x, y, z, y % 6 == 0 ? Sculpt.BLACK : Sculpt.DEEP);
               } else if (y % 7 == 3) {
                  c.set(x, y, z, p < 0.8 ? Blocks.CALCITE : Blocks.DIORITE);
               } else {
                  c.set(x, y, z, Sculpt.TUFF);
               }
            }
         }
      }
   }

   private static void vault(FloorCanvas c) {
      for (int z = -76; z <= 77; z++) {
         for (int x = -74; x <= 74; x++) {
            if (!open(x, z)) {
               continue;
            }
            int hi = roof(x, z), lo = hi;
            for (int i = 0; i < 4; i++) {
               int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
               if (open(nx, nz)) {
                  lo = Math.min(lo, roof(nx, nz) + 1);
               }
            }
            double r = Floor12Ice.round(x, z), a = Math.atan2((z + 2) / 66.0, x / 74.0) / (Math.PI * 2) * 16;
            double off = Math.abs(a - Math.floor(a) - 0.5) * r * 27.5;
            boolean inside = hall(x, z), barrel = inside && z < -20 && Math.abs(x) <= 18 && throat(x) > 26 + 24 * Math.sqrt(1 - r * r);
            boolean rib = inside && !barrel && (off < 1.2 && r > 0.1 || Math.abs(r - 0.1) < 0.022 || Math.abs(r - 0.55) < 0.011 || Math.abs(r - 0.8) < 0.01);
            boolean corner = inside && !barrel && !rib && off < 2.4 && r > 0.14;
            boolean lip = barrel && Math.floorMod(z, 9) < 2 || !inside && z > 0 && Math.floorMod(z, 6) < 1;
            for (int y = lo; y <= hi; y++) {
               c.set(x, y, z, rib || lip ? Sculpt.TUFF : z > 0 && !inside ? Sculpt.BLACK : Sculpt.DTILE);
            }
            if (rib && r > 0.12 || lip && barrel) {
               c.set(x, lo - 1, z, Sculpt.TUFF);
            } else if (corner && Sculpt.hash(x, 9, z) < 0.45) {
               c.set(x, lo - 1, z, Sculpt.hash(x, 3, z) < 0.5 ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK);
            }
            // a ledge along the foot of the vault
            if (inside && !barrel && r > 0.972 && !(z > 40 && Math.abs(x) < 15)) {
               c.set(x, 23, z, Blocks.POLISHED_BLACKSTONE);
               if (Sculpt.hash(x, 5, z) < 0.4) {
                  c.set(x, 24, z, Blocks.SNOW_BLOCK);
               }
            }
         }
      }
      // the boss the ribs meet in
      for (int x = -6; x <= 6; x++) {
         for (int z = -8; z <= 4; z++) {
            double d = Math.hypot(x, z + 2);
            if (d < 5.6) {
               c.set(x, 48, z, d < 2 ? Blocks.BLUE_ICE : d > 4.4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE);
            }
         }
      }
   }

   private static void piers(FloorCanvas c) {
      for (int k = 0; k < 16; k++) {
         double[] p = Floor12Ice.pier(k);
         if (p == null) {
            continue;
         }
         int px = (int)Math.round(p[0]), pz = (int)Math.round(p[1]);
         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               int x = px + i, z = pz + j;
               if (!hall(x, z)) {
                  continue;
               }
               boolean corner = i != 0 && j != 0;
               for (int y = 1; y < roof(x, z); y++) {
                  if (y < 3 || y == 21 || y == 22) {
                     c.set(x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS);
                  } else if (y < 8 && Sculpt.hash(x, y, z) < 0.28 - y * 0.03) {
                     c.set(x, y, z, Blocks.PACKED_ICE);
                  } else {
                     c.set(x, y, z, corner && y % 9 != 0 ? Blocks.SMOOTH_BASALT : Blocks.POLISHED_BASALT);
                  }
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Landing

   private static void landing(FloorCanvas c) {
      for (int z = 58; z <= 77; z++) {
         for (int x = -3; x <= 3; x++) {
            byte k = Floor12Ice.kind(x, z);
            if (k == Floor12Ice.LAND || k == Floor12Ice.QUAY) {
               // stiff and white at its end
               boolean white = Sculpt.hash(x, 2, z) < (66 - z) / 6.0;
               c.set(x, 0, z, Math.abs(x) == 3 ? Blocks.WAXED_CUT_COPPER : white ? Blocks.WHITE_WOOL : Blocks.RED_WOOL);
            }
         }
      }
      // the arch it opens by, 15 wide
      for (int z = 63; z <= 65; z++) {
         for (int x = -13; x <= 13; x++) {
            if (!open(x, z)) {
               continue;
            }
            double ax = Math.abs(x), top = ax >= 8 ? 0 : 7 + 4 * Math.sqrt(1 - ax * ax / 64);
            for (int y = 1; y < roof(x, z) && y < 14; y++) {
               if (y > top) {
                  boolean trim = ax < 9.4 && y < top + 1.6 || ax == 8;
                  c.set(x, y, z, z == 64 && trim ? Sculpt.OLDBRASS : trim ? Sculpt.PALE : Sculpt.BLACK);
               }
            }
         }
      }
      // sledges and rope: drawn, and not to be walked through
      for (int z = 71; z <= 74; z++) {
         c.set(-10, 1, z, Sculpt.WALL);
         c.set(-9, 1, z, Sculpt.WALL);
      }
      for (int z = 67; z <= 69; z++) {
         c.set(10, 1, z, Sculpt.WALL);
         c.set(9, 1, z, Sculpt.WALL);
      }
      c.set(9, 1, 75, Sculpt.WALL);
      c.set(10, 1, 75, Sculpt.WALL);
      for (int z = 67; z <= 76; z += 4) {
         c.set(-11, 5, z, light(12));
         c.set(11, 5, z, light(12));
      }
   }

   // ---------------------------------------------------------------- the Sluice

   /** The three lamps shut in behind the fall: x and height. */
   static final int[][] BEHIND = {{-8, 9}, {7, 15}, {-3, 23}};

   private static void sluice(FloorCanvas c) {
      for (int y = 0; y <= 30; y++) {
         for (int x = -19; x <= 19; x++) {
            if (Math.abs(x) > Floor12Ice.half(y)) {
               continue;
            }
            int front = (int)Math.floor(Floor12Ice.front(x, y)), back = y == 30 ? -76 : (int)Math.floor(Math.min(Floor12Ice.front(x, y + 1), front)) - 1;
            double fold = Floor12Ice.fold(x, y), lamp = 1e9;
            for (int[] b : BEHIND) {
               lamp = Math.min(lamp, Math.hypot(x - b[0], (y - b[1]) * 0.8));
            }
            for (int z = back; z <= front; z++) {
               if (!open(x, z)) {
                  continue;
               }
               double p = Sculpt.hash(x, y, z);
               if (y < 1 || y < 3 && p < 0.5) {
                  c.set(x, y, z, Blocks.SNOW_BLOCK);
               } else if (lamp < 3.6 + p) {
                  c.set(x, y, z, FloorBlocks.CLEAR_ICE.get());
               } else {
                  c.set(x, y, z, fold < -0.35 ? Blocks.BLUE_ICE : fold > 0.35 || p < 0.7 ? Blocks.PACKED_ICE : Blocks.BLUE_ICE);
               }
            }
         }
      }
      for (int[] b : BEHIND) {
         int z = (int)Math.floor(Floor12Ice.front(b[0], b[1])) - 5;
         for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
               if (i == 0 || j == 0) {
                  c.set(b[0] + i, b[1] + j, z, Blocks.SEA_LANTERN);
               }
            }
         }
      }
      // the gate, stuck half open, in its frame
      BlockState bar = Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState();
      for (int x = -17; x <= 17; x++) {
         boolean post = Math.abs(x) == 17;
         for (int y = 1; y < roof(x, -66); y++) {
            for (int z = -67; z <= -65; z++) {
               if (post) {
                  c.set(x, y, z, y % 8 == 0 ? Sculpt.OLDBRASS : Sculpt.BLACK);
               } else if (y > 31 && z == -67) {
                  c.set(x, y, z, bar);
               } else if (y > 31 && z == -66 && (Math.floorMod(x, 5) == 0 || y % 5 == 2)) {
                  c.set(x, y, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- under the ice

   private static void ward(FloorCanvas c) {
      for (int z = -42; z <= 42; z++) {
         for (int x = -16; x <= 16; x++) {
            int ax = Math.abs(x);
            if (ax == 16 || Math.abs(z) == 42) {
               // broken off at three to five high
               int k = ax == 16 ? z : x, high = 3 + (int)(2.99 * Sculpt.hash(Math.floorDiv(k, 3), ax == 16 ? x : z, 12));
               boolean door = ax < 3;
               c.set(x, WARD - 1, z, Sculpt.PALE);
               for (int y = 0; y < high && !door; y++) {
                  c.set(x, WARD + y, z, ax == 16 && Math.floorMod(z + 42, 12) == 0 ? Sculpt.PALE : Sculpt.TUFF);
               }
            } else {
               boolean tile = (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0;
               c.set(x, WARD - 1, z, ax <= 2 ? Blocks.RED_WOOL : ax == 3 ? Blocks.WAXED_CUT_COPPER : tile ? Blocks.CALCITE : Blocks.POLISHED_TUFF);
            }
         }
      }
      for (int i = 0; i < 7; i++) {
         for (int[] l : LAMPLIGHT) {
            c.set(l[0], l[1], bay(i) + l[2], light(l[3]));
         }
      }
      for (int[] p : POSTS) {
         c.set(p[0], WARD, p[1], Blocks.POLISHED_BLACKSTONE);
         c.set(p[0] + 1, WARD + 6, p[1], light(15));
         c.set(p[0], WARD + 3, p[1] + 1, light(12));
      }
   }

   private static void stair(FloorCanvas c) {
      int cx = Floor12Ice.STAIR_X, cz = Floor12Ice.STAIR_Z;
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            for (int y = WARD; y <= 7; y++) {
               if (m < 4) {
                  if (y == -1) {
                     c.set(cx + x, y, cz + z, Sculpt.DEEP);
                  } else {
                     c.air(cx + x, y, cz + z);
                  }
                  continue;
               }
               int step = Math.floorMod(y, 6);
               boolean window = n <= 1 && (step == 2 || step == 3) && !(y > 0 && x == 4), corner = n == 4;
               if (window) {
                  c.set(cx + x, y, cz + z, Sculpt.WINDOW);
               } else {
                  c.set(cx + x, y, cz + z, corner ? Sculpt.BLACK : y == 7 || y == 0 || step == 5 ? Sculpt.OLDBRASS : Sculpt.DEEP);
               }
            }
            // a roof of tiles under snow, stepped
            int up = 8 + (4 - m);
            c.set(cx + x, up, cz + z, Sculpt.DTILE);
            if (m < 4 && Sculpt.hash(x, 8, z) < 0.55) {
               c.set(cx + x, up, cz + z, Blocks.SNOW_BLOCK);
            }
         }
      }
      // light before the windows, down into the dark
      for (int y = WARD + 3; y <= 3; y += 6) {
         for (int s = -1; s <= 1; s += 2) {
            c.set(cx, y, cz + s * 5, light(y < 0 ? 11 : 13));
            if (y < 0 || s < 0) {
               c.set(cx + s * 5, y, cz, light(y < 0 ? 11 : 13));
            }
         }
      }
      c.set(cx + 5, 4, cz + 2, light(13));
   }

   private static void barge(FloorCanvas c) {
      for (int x = 26; x <= 50; x++) {
         for (int z = 11; z <= 31; z++) {
            byte k = Floor12Ice.kind(x, z);
            double u = Floor12Ice.along(x, z), v = Floor12Ice.across(x, z);
            if (k == Floor12Ice.DECK) {
               c.set(x, 0, z, Math.floorMod((int)Math.round(u), 5) == 0 ? Sculpt.SPRUCE : Sculpt.OAK);
            } else if (k == Floor12Ice.STEP && u > -11 && u < 6 && Math.abs(v) < 5) {
               c.set(x, 0, z, Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
            } else if (k == Floor12Ice.SOLID && u >= -9.6 && u <= 9.8 && Math.abs(v) < 3.6) {
               c.set(x, 0, z, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
               c.set(x, 1, z, Sculpt.WALL);
            }
         }
      }
      c.set(38, 5, 20, light(12));
      c.set(31, 4, 20, light(11));
   }

   // ---------------------------------------------------------------- light

   private static void lights(FloorCanvas c) {
      // along the white, bright enough to fight on
      for (double[][] ridge : Floor12Ice.RIDGES) {
         for (int i = 1; i < ridge.length; i++) {
            double[] a = ridge[i - 1], b = ridge[i];
            double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
            for (double t = 0; t < l; t += 6.5) {
               unseen(c, (int)Math.round(a[0] + (b[0] - a[0]) * t / l), 5, (int)Math.round(a[1] + (b[1] - a[1]) * t / l), 12);
            }
         }
      }
      for (double[] p : Floor12Ice.POLES) {
         unseen(c, (int)Math.round(p[0]), 4, (int)Math.round(p[1]), 14);
      }
      for (int x = -60; x <= 60; x += 10) {
         for (int z = -60; z <= 50; z += 10) {
            if (Floor12Ice.kind(x, z) == Floor12Ice.BLACK || Floor12Ice.kind(x, z) == Floor12Ice.CUT) {
               unseen(c, x, 5, z, 9);
            }
         }
      }
      // the piers' lanterns
      for (int k = 0; k < 16; k++) {
         double[] p = Floor12Ice.pier(k);
         if (p != null) {
            unseen(c, (int)Math.round(p[0] - Math.cos(p[2]) * 3), 5, (int)Math.round(p[1] - Math.sin(p[2]) * 3), 14);
            unseen(c, (int)Math.round(p[0] * 0.95), 20, (int)Math.round((p[1] + 2) * 0.95 - 2), 9);
         }
      }
      for (int k = 0; k < 16; k++) {
         double a = Math.PI * 2 * k / 16;
         unseen(c, (int)Math.round(Math.cos(a) * 70), 5, (int)Math.round(Math.sin(a) * 61 - 2), 11);
         unseen(c, (int)Math.round(Math.cos(a) * 55), 34, (int)Math.round(Math.sin(a) * 48 - 2), 10);
         unseen(c, (int)Math.round(Math.cos(a) * 30), 42, (int)Math.round(Math.sin(a) * 27 - 2), 10);
      }
      unseen(c, 0, 44, -2, 11);
      // before the fall, as if it shone by itself
      for (int y = 4; y <= 28; y += 8) {
         for (int x = -12; x <= 12; x += 8) {
            unseen(c, x, y, (int)Math.round(Floor12Ice.front(x, y)) + 2, 15);
         }
      }
      for (int x = -12; x <= 12; x += 8) {
         unseen(c, x, 37, -62, 12);
      }
   }

   private static void unseen(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, light(level));
      }
   }
}
