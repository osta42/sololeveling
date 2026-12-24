package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The crater hold: a small round keep in the crater's bowl, split down one side. A causeway comes to its upper door, steps down the rim to its lower one. */
final class WasteHold {
   /** Height of one storey; the upper door is one up. */
   private static final int STOREY = 6;
   private static final double OUT = 9.4, IN = 7.3;

   private WasteHold() {
   }

   static void draw(WasteKit k) {
      int b = k.y0 + 1;
      WasteKit.Stuff wall = k.worn(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.TUFF_BRICKS);
      ring(k, wall);
      causeway(k, b, wall);
      steps(k, b, wall);
      keep(k, b, wall);
      stairs(k, b, wall);
      turret(k, b, wall);
      cellar(k, b, wall);
      k.guard(0, b - 6, 0);
      k.guard(0, b + 1, -3);
      k.guard(0, b + STOREY + 1, 4);
      k.guard(0, deck(k, b, 24), 24);
      k.guard(12, k.g(12, 4) + 1, 4);
      k.drifts(0.9);
   }

   /** The wall's height at an angle: whole in the north-west, down in ragged stages to the breach in the south-east. */
   private static double top(WasteKit k, double a) {
      double from = Math.abs(Math.IEEEremainder(a - Math.toRadians(-140), 2 * Math.PI)) / Math.PI; // 0 north-west, 1 south-east
      double stage = from < 0.34 ? 17 : from < 0.55 ? 14 : from < 0.72 ? 11 : from < 0.84 ? 8 : 3;
      return stage + 1.6 * k.noise(12 * Math.cos(a), 12 * Math.sin(a), 2.6, 51);
   }

   private static void keep(WasteKit k, int b, WasteKit.Stuff wall) {
      WasteKit.Stuff floor = k.worn(Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.ANDESITE), band = k.worn(Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS);
      for (int x = -12; x <= 12; x++) {
         for (int z = -12; z <= 12; z++) {
            double d = Math.hypot(x, z), a = Math.atan2(z, x);
            if (d > 12) {
               continue;
            }
            double top = top(k, a);
            // eight ribs run up the drum
            double rib = Math.abs(Math.IEEEremainder(a - Math.PI / 8, Math.PI / 4)) * d;
            boolean arrow = Math.abs(Math.IEEEremainder(a, Math.PI / 4)) * d < 0.5;
            if (d <= IN) {
               k.foot(x, z, b, floor);
               k.clear(x, z, b + 1, Math.max(b + 1, k.g(x, z) + 2));
               // the upper floor hangs on where the wall still holds it
               if (top > STOREY + 3 && d > 3.1 + 1.0 * k.noise(x, z, 3, 52) || z > 2 && Math.abs(x) <= 3) {
                  k.set(x, b + STOREY, z, k.noise(x, z, 4, 53) > 0.3 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
               }
               if (d > 4.9 + 0.7 * k.noise(x, z, 3, 54) && a > -0.95 && a < -0.45) {
                  k.set(x, b + 2 * STOREY, z, k.noise(x, z, 4, 55) > 0.3 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
               }
               continue;
            }
            double foot = d - OUT; // the wall spreads at its foot
            if (d <= OUT || foot <= 0.9 || rib < 1.1 && d < 11.4) {
               int up = d <= OUT ? (int) top : rib < 1.1 ? (int) Math.min(top - 1, d < 10.5 ? 11 : 8) : 2;
               k.foot(x, z, b, wall);
               for (int h = 1; h <= up; h++) {
                  boolean slit = arrow && (h >= 2 && h <= 4 || h >= 9 && h <= 10 || h >= 14 && h <= 15);
                  if (slit && d <= OUT && h > 1) {
                     continue;
                  }
                  k.set(x, b + h, z, (h == STOREY || h == 2 * STOREY) && d > OUT - 1 ? band.at(x, b + h, z) : wall.at(x, b + h, z));
               }
               if (d > OUT) {
                  Direction in = Math.abs(x) > Math.abs(z) ? x > 0 ? Direction.WEST : Direction.EAST : z > 0 ? Direction.NORTH : Direction.SOUTH;
                  k.set(x, b + up + 1, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, in));
               }
            }
            // what is left of the crown: a corbelled walk and merlons
            if (top >= 16 && d > OUT - 1 && d <= OUT + 1) {
               k.set(x, b + 17, z, d > OUT ? WasteKit.under(Blocks.STONE_BRICK_STAIRS, Math.abs(x) > Math.abs(z) ? x > 0 ? Direction.WEST : Direction.EAST : z > 0 ? Direction.NORTH : Direction.SOUTH) : wall.at(x, b + 17, z));
               k.set(x, b + 18, z, wall);
               if (d > OUT - 0.2 && Math.floorMod((int) Math.floor(a * 6.2), 2) == 0) {
                  k.set(x, b + 19, z, wall);
                  k.set(x, b + 20, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
               }
            }
         }
      }
      // the two doors
      for (int s = -1; s <= 1; s += 2) {
         int h0 = s > 0 ? b + STOREY : b;
         for (int z = 6; z <= 12; z++) {
            for (int x = -1; x <= 1; x++) {
               k.foot(x, s * z, s > 0 && z < 8 ? b : h0, wall);
               if (s > 0 && z < 8) {
                  k.set(x, h0, s * z, Blocks.DARK_OAK_PLANKS);
               }
               k.clear(x, s * z, h0 + 1, h0 + (x == 0 ? 4 : 3));
            }
         }
         for (int x = -2; x <= 2; x++) {
            for (int h = 1; h <= 5; h++) {
               if (Math.abs(x) == 2 || h == 5 || h == 4 && x != 0) {
                  k.set(x, h0 + h, s * 9, Math.abs(x) == 2 ? Blocks.POLISHED_TUFF.defaultBlockState() : h == 5 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : WasteKit.under(Blocks.TUFF_BRICK_STAIRS, x < 0 ? Direction.WEST : Direction.EAST));
               }
            }
         }
      }
      // the breach has spilled out over the bowl
      k.heap(9, 9, 9, (x, z) -> {
         double u = (x + z) / 1.414 - 11.5, v = (x - z) / 1.414;
         return 3.4 * (1 - Math.hypot(u / 6.2, v / 5.4)) + 0.7 * k.noise(x, z, 2.4, 56);
      }, k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.GRAVEL, Blocks.ANDESITE), false);
      for (int[] c : new int[][] {{12, 7, 2}, {8, 13, 2}, {14, 11, 1}, {15, 5, 1}}) {
         int g = k.g(c[0], c[1]);
         k.slabStone(c[0], g, c[1], 0.5, 1, 0.3, c[2] + 1.6, 1.4, 1.2, 0.9, c[0], (t, p, q, x, y, z) -> wall.at(x, y, z));
      }
   }

   /** Steps wind up inside the wall: from the ground to the upper floor on the west, and on to the wall walk in the north. */
   private static void stairs(WasteKit k, int b, WasteKit.Stuff wall) {
      flight(k, b, Math.toRadians(100), Math.toRadians(200), wall);
      flight(k, b + STOREY, Math.toRadians(205), Math.toRadians(305), wall);
   }

   private static void flight(WasteKit k, int from, double a0, double a1, WasteKit.Stuff wall) {
      for (int x = -8; x <= 8; x++) {
         for (int z = -8; z <= 8; z++) {
            double d = Math.hypot(x, z), a = Math.atan2(z, x);
            a += a < 0 ? 2 * Math.PI : 0;
            if (d <= 5.0 || d > IN || a < a0 || a > a1) {
               continue;
            }
            double h = Math.round(2 * STOREY * (a - a0) / (a1 - a0)) / 2.0;
            int whole = (int) h;
            for (int y = from + 1; y <= from + STOREY + 3 + whole; y++) {
               k.set(x, y, z, y <= from + whole ? wall.at(x, y, z) : WasteKit.AIR);
            }
            if (h > whole) {
               k.set(x, from + whole + 1, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
            }
         }
      }
   }

   /** A slim stair tower on the high side carries the outline over the crater's rim, its cap half gone. */
   private static void turret(WasteKit k, int b, WasteKit.Stuff wall) {
      int cx = -7, cz = -7;
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            double d = Math.hypot(x, z);
            if (d > 3.4 || Math.hypot(cx + x, cz + z) < IN && d > 2.3 && x + z > 2) {
               continue;
            }
            k.foot(cx + x, cz + z, b, wall);
            for (int h = 1; h <= 23; h++) {
               boolean window = (x == 0 || z == 0) && (h == 20 || h == 21);
               if (d > 2.2 && !window) {
                  k.set(cx + x, b + h, cz + z, h == 12 || h == 18 ? Blocks.POLISHED_TUFF.defaultBlockState() : wall.at(cx + x, b + h, cz + z));
               } else if (d <= 2.2) {
                  k.set(cx + x, b + h, cz + z, h <= 18 ? wall.at(cx + x, b + h, cz + z) : WasteKit.AIR);
               }
            }
         }
      }
      for (int h = 0; h <= 9; h++) {
         double r = 4.4 - 0.47 * h;
         for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
               double d = Math.hypot(x, z);
               if (d <= r && d > r - 1.3 && !(x + z > 1 && h > 2 + k.noise(x, z, 2, 57) * 2)) {
                  k.set(cx + x, b + 24 + h, cz + z, k.worn(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.COBBLED_DEEPSLATE));
               }
            }
         }
      }
      // the way in from the wall walk, and a lamp that someone, or something, still tends
      k.set(cx, b + 23, cz, WasteKit.log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
      k.set(cx + 1, b + 23, cz, WasteKit.log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
      k.set(cx - 1, b + 23, cz, WasteKit.log(Blocks.DARK_OAK_LOG, Direction.Axis.X));
      k.set(cx, b + 22, cz, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      for (int i = 1; i <= 3; i++) {
         k.clear(cx + i, cz + i, b + 19, b + 21);
         k.clear(cx + i, cz + i - 1, b + 19, b + 21);
         k.set(cx + i, b + 18, cz + i, wall);
         k.set(cx + i, b + 18, cz + i - 1, wall);
      }
   }

   /** Under a hole in the hall's floor: a low room on two pillars, with what the hold was built to keep. */
   private static void cellar(WasteKit k, int b, WasteKit.Stuff wall) {
      int f = b - 7;
      WasteKit.Stuff dark = k.worn(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE);
      for (int x = -6; x <= 6; x++) {
         for (int z = -5; z <= 5; z++) {
            boolean in = Math.abs(x) <= 5 && Math.abs(z) <= 4;
            for (int y = f; y <= b - 1; y++) {
               boolean vault = y == b - 2 && (Math.abs(x) >= 4 || Math.abs(z) >= 3);
               k.set(x, y, z, in && y > f && y < b - 1 && !vault ? WasteKit.AIR : dark.at(x, y, z));
            }
         }
      }
      for (int x = -2; x <= 2; x += 4) {
         k.box(x, f + 1, -2, x, b - 2, -2, WasteKit.of(Blocks.POLISHED_DEEPSLATE));
         k.box(x, f + 1, 2, x, b - 2, 2, WasteKit.of(Blocks.POLISHED_DEEPSLATE));
      }
      for (int x = 3; x <= 5; x++) {
         for (int z = -1; z <= 1; z++) {
            if (x < 5 || z == 0) {
               k.clear(x, z, b - 2, b);
            }
         }
      }
      k.box(6, f, 0, 6, b, 0, dark);
      for (int y = f + 1; y <= b; y++) {
         k.set(5, y, 0, WasteKit.ladder(Direction.WEST));
      }
      k.box(-5, f + 1, -1, -4, f + 1, 1, WasteKit.of(Blocks.POLISHED_DEEPSLATE));
      k.chest(-4, f + 2, 0, Direction.EAST, "vault");
      k.set(-5, f + 2, -1, Blocks.SOUL_LANTERN);
      k.set(3, f + 1, -1, Blocks.COBBLESTONE);
      k.set(3, f + 1, 1, WasteKit.slab(Blocks.COBBLESTONE_SLAB, false));
      k.chest(5, b + STOREY + 1, -2, Direction.WEST, "ruin");
   }

   // ---- the ways in ----

   /** The causeway's height, in half blocks: from the upper door out to the crater's rim. */
   private static double way(WasteKit k, int b, int z) {
      double t = Terrain.clamp((z - 11) / 21.0), end = k.g(0, 34);
      return Math.round(2 * (b + STOREY + (end - b - STOREY) * t)) / 2.0;
   }

   private static int deck(WasteKit k, int b, int z) {
      return (int) Math.ceil(way(k, b, z)) + 1;
   }

   private static void causeway(WasteKit k, int b, WasteKit.Stuff wall) {
      WasteKit.Stuff paving = k.worn(Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS);
      for (int z = 10; z <= 34; z++) {
         double y = way(k, b, z);
         int whole = (int) Math.floor(y);
         for (int x = -3; x <= 3; x++) {
            boolean edge = Math.abs(x) == 3;
            int g = k.g(x, z);
            // a bite out of the east side, two thirds of the way along
            if (x > -1 && z >= 18 && z <= 20 + (x > 1 ? 1 : 0) - (x == 0 ? 1 : 0)) {
               continue;
            }
            int span = Math.floorMod(z - 14, 7), off = Math.min(span, 7 - span); // piers at 14, 21, 28
            int under = off <= 1 ? g - 2 : whole - (off == 2 ? 3 : 2);
            for (int h = Math.min(under, whole); h <= whole; h++) {
               k.set(x, h, z, h == whole ? paving : wall);
            }
            if (whole >= g) {
               k.clear(x, z, whole + 1, whole + 3);
            } else {
               k.clear(x, z, whole + 1, g + 2);
            }
            if (y > whole && !edge) {
               k.set(x, whole + 1, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
            }
            if (edge && z < 33 && k.noise(x, z, 4, 58) > -0.25) {
               k.set(x, whole + 1, z, wall);
               if (off == 0) {
                  k.set(x, whole + 2, z, wall);
                  k.set(x, whole + 3, z, Blocks.STONE_BRICK_WALL);
               } else if (k.noise(x, z, 3, 59) > 0) {
                  k.set(x, whole + 2, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
               }
            }
         }
         if (Math.floorMod(z - 14, 7) == 0) {
            for (int s = -1; s <= 1; s += 2) {
               k.foot(4 * s, z, Math.max(k.g(4 * s, z), whole - 3), wall);
               k.set(4 * s, Math.max(k.g(4 * s, z), whole - 3) + 1, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, s > 0 ? Direction.WEST : Direction.EAST));
            }
         }
      }
   }

   private static void steps(WasteKit k, int b, WasteKit.Stuff wall) {
      for (int z = -34; z <= -11; z++) {
         int bend = (int) Math.round(2.2 * Math.sin((z + 11) * 0.22));
         for (int i = -2; i <= 2; i++) {
            int x = i + bend, y = k.g(x, z);
            if (Math.abs(i) == 2) {
               if (k.noise(x, z, 3, 60) > 0.05) {
                  k.foot(x, z, y + 1, wall);
               }
            } else if (k.noise(x, z, 3, 61) > -0.45) {
               k.set(x, y, z, k.worn(Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS));
               if (k.g(x, z - 1) > y) {
                  k.set(x, y + 1, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH));
               } else {
                  k.set(x, y + 1, z, WasteKit.AIR);
               }
            }
         }
      }
   }

   /** Stubs of an outer wall, a ring long since fallen. */
   private static void ring(WasteKit k, WasteKit.Stuff wall) {
      for (int x = -19; x <= 19; x++) {
         for (int z = -19; z <= 19; z++) {
            double d = Math.hypot(x, z), a = Math.atan2(z, x);
            if (Math.abs(d - 17) > 1 || Math.abs(x) < 5) {
               continue;
            }
            double h = 1.5 + 5.5 * k.noise(17 * Math.cos(a), 17 * Math.sin(a), 8, 62) + 0.8 * k.noise(x, z, 2, 63);
            if (h >= 1) {
               k.foot(x, z, k.g(x, z) + (int) Math.min(6, h), wall);
            }
         }
      }
   }
}
