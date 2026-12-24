package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The mining works: a headframe over an open shaft, its winding house, a tip trestle to the spoil, a loading bank, a shed and a cutting with ore in its walls. */
final class WasteMine {
   private static final Block POST = Blocks.DARK_OAK_LOG, TIE = Blocks.STRIPPED_SPRUCE_LOG;
   private static final BlockState CHAIN = Blocks.CHAIN.defaultBlockState();
   /** The gallery's floor, below the ground at the shaft. */
   private static final int DOWN = 17;

   private WasteMine() {
   }

   static void draw(WasteKit k) {
      cutting(k);
      spoil(k);
      shaft(k);
      headframe(k);
      winding(k);
      trestle(k);
      bank(k);
      shed(k);
      yard(k);
      k.guard(2, k.g(2, 6) + 1, 6);
      k.guard(-20, floorOf(k, -20, -15) + 1, -15);
      k.guard(13, k.g(13, -10) + 1, -10);
      k.guard(20, k.g(20, 6) + 1, 6);
      k.guard(-8, k.y0 - DOWN + 1, -2);
      k.drifts(0.9);
   }

   // ---- the cutting ----

   private static double depth(WasteKit k, int x, int z) {
      double middle = -16 + 1.6 * Math.sin(x * 0.22), half = 3.4 + 0.8 * k.noise(x, 3, 6, 31), side = Math.abs(z - middle) - half;
      double deep = 6.4 * Terrain.smooth(-3, -17, x) * (1 - Terrain.smooth(-24.5, -26.5, x));
      return Math.max(0, deep - Math.max(0, side) * 2.6);
   }

   private static int floorOf(WasteKit k, int x, int z) {
      return k.g(x, z) - (int) Math.round(depth(k, x, z));
   }

   private static void cutting(WasteKit k) {
      for (int x = -26; x <= 0; x++) {
         for (int z = -25; z <= -6; z++) {
            int g = k.g(x, z), y = floorOf(k, x, z);
            boolean near = false;
            for (int a = -2; a <= 2 && !near; a++) {
               for (int b = -2; b <= 2 && !near; b++) {
                  near = depth(k, x + a, z + b) > 0.5;
               }
            }
            if (!near) {
               continue;
            }
            for (int h = g - 10; h <= y; h++) {
               k.set(x, h, z, bed(k, x, h, z, g));
            }
            if (y < g) {
               k.clear(x, z, y + 1, g + 2);
               boolean flat = Math.abs(floorOf(k, x, z - 1) - y) + Math.abs(floorOf(k, x, z + 1) - y) == 0;
               if (flat) {
                  k.set(x, y, z, k.noise(x, z, 3, 32) > 0 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
               }
               int lane = (int) Math.round(-16 + 1.6 * Math.sin(x * 0.22));
               if (z == lane && x > -23 && k.chance(x, 1, 0) < 0.8 && floorOf(k, x + 1, lane) == y && floorOf(k, x - 1, lane) == y
                     && lane == (int) Math.round(-16 + 1.6 * Math.sin((x + 1) * 0.22)) && lane == (int) Math.round(-16 + 1.6 * Math.sin((x - 1) * 0.22))) {
                  k.set(x, y + 1, z, Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE, net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST));
               }
            }
         }
      }
      // two timber sets hold the deep end's sides, a third has given way
      for (int x : new int[] {-22, -17}) {
         int m = (int) Math.round(-16 + 1.6 * Math.sin(x * 0.22)), y = floorOf(k, x, m);
         k.beam(x, y + 1, m - 3, x, k.g(x, m) + 1, m - 4, POST);
         k.beam(x, y + 1, m + 3, x, k.g(x, m) + 1, m + 4, POST);
         k.beam(x, k.g(x, m) + 1, m - 6, x, k.g(x, m) + 1, m + 6, TIE);
      }
      int m = -16 + (int) Math.round(1.6 * Math.sin(-11 * 0.22)), y = floorOf(k, -11, m);
      k.beam(-11, y + 1, m - 3, -10, y + 4, m + 3, TIE);
      tub(k, -20, floorOf(k, -20, -17) + 1, -14, false);
      k.set(-15, floorOf(k, -15, -14) + 1, -14, Blocks.RAW_IRON_BLOCK);
      k.set(-14, floorOf(k, -14, -14) + 1, -14, Blocks.COBBLED_DEEPSLATE);
   }

   /** Beds of rock that dip to the west, with ore in lumps along two of them. */
   private static BlockState bed(WasteKit k, int x, int y, int z, int g) {
      double t = y - g + 0.16 * x + 1.1 * k.noise(x, z, 9, 33);
      double lump = k.noise(x + 2.3 * y, z - 1.7 * y, 2.7, 34);
      boolean ore = lump > 0.22 && k.chance(x, y, z) < 0.62;
      int band = Math.floorMod((int) Math.floor(t), 9);
      if (y >= g - 1) {
         return (y == g ? Blocks.GRAVEL : Blocks.COARSE_DIRT).defaultBlockState();
      }
      return (switch (band) {
         case 0 -> Blocks.COARSE_DIRT;
         case 1, 2 -> ore ? Blocks.COAL_ORE : Blocks.STONE;
         case 3 -> Blocks.LIGHT_GRAY_TERRACOTTA;
         case 4, 5 -> ore ? k.chance(z, y, x) < 0.12 ? Blocks.GOLD_ORE : Blocks.IRON_ORE : Blocks.ANDESITE;
         case 6 -> ore ? Blocks.COPPER_ORE : Blocks.TUFF;
         default -> ore && k.chance(z, x, y) < 0.10 ? Blocks.DEEPSLATE_DIAMOND_ORE : ore ? Blocks.DEEPSLATE_IRON_ORE : Blocks.DEEPSLATE;
      }).defaultBlockState();
   }

   // ---- the spoil ----

   private static void spoil(WasteKit k) {
      WasteKit.Stuff tip = (x, y, z) -> {
         double band = y * 0.9 + 0.5 * z + 2.2 * k.noise(x, z, 6, 35);
         return (switch (Math.floorMod((int) Math.floor(band), 6)) {
            case 0 -> Blocks.GRAVEL;
            case 1, 2 -> Blocks.GRAY_CONCRETE_POWDER;
            case 3 -> Blocks.TUFF;
            case 4 -> Blocks.COARSE_DIRT;
            default -> Blocks.BLACK_CONCRETE_POWDER;
         }).defaultBlockState();
      };
      // tipped from the trestle: a long back that ends steep in the south, runnels down its sides
      k.heap(-4, 16, 11, (x, z) -> {
         double u = (x + 4) / 9.4, v = (z - 16.5) / (z > 16.5 ? 8.8 : 7.0), a = Math.atan2(v, u), d = Math.hypot(u, v) * (1 + 0.09 * Math.sin(a * 7) + 0.05 * Math.sin(a * 13 + 1));
         return Math.min(8.2, 10.5 * (1 - d)) + 0.5 * k.noise(x, z, 3, 36);
      }, tip, true);
      k.heap(-18, 4, 9, (x, z) -> {
         double u = (x + 18) / 7.6, v = (z - 4) / 8.4, a = Math.atan2(v, u), d = Math.hypot(u, v) * (1 + 0.10 * Math.sin(a * 5 + 2));
         return Math.min(4.6, 6.6 * (1 - d)) + 0.4 * k.noise(x, z, 3, 37);
      }, tip, true);
   }

   // ---- the shaft and what stands over it ----

   private static void shaft(WasteKit k) {
      int h = k.y0;
      WasteKit.Stuff wall = k.worn(Blocks.COBBLED_DEEPSLATE, Blocks.TUFF, Blocks.COBBLESTONE), collar = k.worn(Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.CRACKED_STONE_BRICKS);
      for (int x = -3; x <= 3; x++) {
         for (int z = -5; z <= 1; z++) {
            int d = Math.max(Math.abs(x), Math.abs(z + 2));
            if (d == 3) {
               k.foot(x, z, h, collar);
               k.set(x, h + 1, z, WasteKit.AIR);
            } else if (d == 2) {
               for (int y = h - DOWN; y < h; y++) {
                  boolean set = Math.floorMod(h - y, 4) == 1;
                  k.set(x, y, z, set ? WasteKit.log(POST, Math.abs(x) == 2 ? Direction.Axis.Z : Direction.Axis.X) : wall.at(x, y, z));
               }
               k.set(x, h, z, collar);
               // a rail of old fence round three sides; the way to the ladder is open
               k.set(x, h + 1, z, x == 2 || k.chance(x, 1, z) < 0.18 ? WasteKit.AIR : Blocks.DARK_OAK_FENCE.defaultBlockState());
            } else {
               k.clear(x, z, h - DOWN + 1, h + 2);
               k.set(x, h - DOWN, z, Blocks.GRAVEL);
            }
         }
      }
      for (int y = h - DOWN + 1; y <= h; y++) {
         k.set(1, y, -2, WasteKit.ladder(Direction.WEST));
      }
      // the gallery runs west under the spoil, propped every third block, to where the roof came down
      int f = h - DOWN;
      for (int x = -15; x <= -2; x++) {
         for (int z = -5; z <= 1; z++) {
            int side = Math.abs(z + 2);
            for (int y = f - 1; y <= f + 5; y++) {
               boolean room = side <= 1 && y > f && y <= f + 3 && x > -15;
               boolean wide = x <= -7 && x >= -11 && side <= 2 && y > f && y <= f + 3;
               k.set(x, y, z, room || wide ? WasteKit.AIR : bed(k, x, y, z, k.g(x, z)));
            }
            if (side <= 1) {
               k.set(x, f, z, k.chance(x, 2, z) < 0.5 ? Blocks.GRAVEL : Blocks.TUFF);
            }
         }
         if (x < -4 && Math.floorMod(x, 3) == 0) {
            int out = x <= -7 && x >= -11 ? 2 : 1;
            for (int s = -1; s <= 1; s += 2) {
               k.box(x, f + 1, -2 + s * out, x, f + 2, -2 + s * out, (a, b, c) -> Blocks.DARK_OAK_FENCE.defaultBlockState());
            }
            k.beam(x, f + 3, -2 - out, x, f + 3, -2 + out, TIE);
         }
      }
      for (int x = -14; x <= -12; x++) {
         for (int z = -3; z <= -1; z++) {
            int up = x == -14 ? 3 : x == -13 ? z == -1 ? 1 : 2 : z == -3 ? 1 : 0;
            for (int y = 1; y <= up; y++) {
               k.set(x, f + y, z, k.chance(x, y, z) < 0.5 ? Blocks.COBBLED_DEEPSLATE : Blocks.GRAVEL);
            }
         }
      }
      k.set(-9, f + 3, -2, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      k.chest(-10, f + 1, 0, Direction.NORTH, "ruin");
   }

   private static void headframe(WasteKit k) {
      int h = k.y0, top = h + 17;
      for (int sx = -1; sx <= 1; sx += 2) {
         for (int sz = -1; sz <= 1; sz += 2) {
            int x = 5 * sx, z = -2 + 5 * sz, g = k.g(x, z);
            k.box(x - (sx > 0 ? 0 : 1), g - 1, z - (sz > 0 ? 0 : 1), x + (sx > 0 ? 1 : 0), Math.max(g, h) + 1, z + (sz > 0 ? 1 : 0), k.worn(Blocks.STONE_BRICKS, Blocks.COBBLESTONE));
            k.beam(x, h + 2, z, 2 * sx, top, -2 + 2 * sz, POST);
         }
      }
      for (int lift : new int[] {6, 12}) {
         int r = (int) Math.round(5 - 3.0 * (lift - 2) / 15);
         for (int s = -1; s <= 1; s += 2) {
            k.beam(-r, h + lift, -2 + s * r, r, h + lift, -2 + s * r, TIE);
            k.beam(s * r, h + lift, -2 - r, s * r, h + lift, -2 + r, TIE);
         }
      }
      // cross braces on the north and south faces; the south one lost an arm
      k.beam(-4, h + 3, -7, 3, h + 11, -5, Blocks.STRIPPED_DARK_OAK_LOG);
      k.beam(4, h + 3, -7, -3, h + 11, -5, Blocks.STRIPPED_DARK_OAK_LOG);
      k.beam(-4, h + 3, 3, 3, h + 11, 1, Blocks.STRIPPED_DARK_OAK_LOG);
      k.beam(-3, h + 7, -6, 3, h + 11, -5, TIE);
      // the head: a deck, the wheel in its cheeks, a scrap of roof
      for (int x = -4; x <= 6; x++) {
         for (int z = -5; z <= 1; z++) {
            boolean hole = x >= -2 && x <= 0 && z == -2;
            if (!hole && (x <= 3 || Math.abs(z + 2) == 2) && !(x == -4 && z > -2)) {
               k.set(x, top + 1, z, Math.abs(z + 2) == 2 ? WasteKit.log(POST, Direction.Axis.X) : WasteKit.slab(Blocks.SPRUCE_SLAB, true));
            }
         }
      }
      int wx = 2, wy = top + 5;
      for (int x = wx - 4; x <= wx + 4; x++) {
         for (int y = wy - 4; y <= wy + 4; y++) {
            double d = Math.hypot(x - wx, y - wy);
            if (d > 2.6 && d < 3.7) {
               k.set(x, y, -2, Blocks.POLISHED_BLACKSTONE);
            } else if (d < 0.6) {
               k.set(x, y, -2, WasteKit.log(Blocks.POLISHED_BASALT, Direction.Axis.Z));
            } else if (d <= 2.6 && (x == wx || y == wy)) {
               k.set(x, y, -2, Blocks.IRON_BARS);
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         k.beam(wx - 3, top + 2, -2 + 2 * s, wx, wy + 1, -2 + s, POST);
         k.beam(wx + 3, top + 2, -2 + 2 * s, wx, wy + 1, -2 + s, POST);
         k.set(wx, wy, -2 + s, WasteKit.log(Blocks.POLISHED_BASALT, Direction.Axis.Z));
         // the raking legs that took the rope's pull
         int ex = 14, g = k.g(ex, -2 + 4 * s);
         k.box(ex, g - 1, -2 + 4 * s, ex + 1, g + 1, -2 + 4 * s, k.worn(Blocks.STONE_BRICKS, Blocks.COBBLESTONE));
         k.beam(4, top + 1, -2 + 2 * s, ex, g + 2, -2 + 4 * s, POST);
      }
      k.beam(9, h + 10, -5, 9, h + 10, 1, TIE);
      // the rope still hangs into the shaft with its cage; on the far side of the wheel it has parted
      for (int y = h - 4; y <= wy; y++) {
         k.set(-1, y, -2, CHAIN);
      }
      for (int y = wy - 6; y <= wy; y++) {
         k.set(wx + 4, y, -2, CHAIN);
      }
      k.set(-1, h - 5, -2, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
      k.set(-1, h - 8, -2, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
      for (int z = -3; z <= -1; z += 2) {
         k.set(-1, h - 5, z, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
         k.set(-1, h - 8, z, WasteKit.slab(Blocks.SPRUCE_SLAB, true));
         k.set(-1, h - 6, z, Blocks.IRON_BARS);
         k.set(-1, h - 7, z, Blocks.IRON_BARS);
      }
   }

   /** Stone walls down to their sills on the wind's side, half a roof, and the great drum the rope was wound on. */
   private static void winding(WasteKit k) {
      WasteKit.Stuff wall = k.worn(Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE);
      int f = Math.max(k.g(20, -2), k.y0);
      for (int x = 16; x <= 25; x++) {
         for (int z = -8; z <= 4; z++) {
            boolean ns = z == -8 || z == 4, we = x == 16 || x == 25, inside = !ns && !we;
            k.foot(x, z, f, inside ? k.worn(Blocks.COBBLESTONE, Blocks.TUFF, Blocks.GRAVEL) : wall);
            k.clear(x, z, f + 1, Math.max(f + 1, k.g(x, z) + 2));
            if (inside) {
               continue;
            }
            double gable = 9 - 0.75 * Math.abs(z + 2);
            double top = x == 25 ? Math.min(9, 4 + Math.max(0, gable - 4)) : ns ? 1.5 + 0.42 * (x - 16) + k.noise(x, z, 3, 38) : Math.abs(z + 2) <= 3 ? 0 : 2 + k.noise(x, z, 2, 39);
            for (int h = 1; h <= Math.min(top, x == 25 ? 20 : 5); h++) {
               boolean window = x == 25 && (Math.abs(z + 2) == 3 && (h == 3 || h == 4) || z == -2 && h >= 5 && h <= 6) || ns && x == 21 && h == 3;
               if (!window) {
                  k.set(x, f + h, z, wall);
               }
            }
         }
      }
      // rafters from the gable, boards on some
      for (int x = 20; x <= 25; x++) {
         for (int s = -1; s <= 1; s += 2) {
            for (int d = 0; d <= 7; d++) {
               int y = f + 9 - (int) Math.round(d * 0.75), z = -2 + s * d;
               boolean rafter = x == 20 || x == 23, board = x >= 23 && k.noise(x, z, 4, 40) > -0.35 || x == 22 && s < 0 && d > 3;
               if (rafter || board) {
                  k.set(x, y + (rafter ? 0 : 0), z, rafter ? WasteKit.log(TIE, Direction.Axis.Z) : WasteKit.stair(Blocks.SPRUCE_STAIRS, s > 0 ? Direction.NORTH : Direction.SOUTH));
               }
            }
         }
      }
      // the drum: cheeks, core, a last few turns of chain
      double cx = 20, cy = f + 3.5;
      for (int x = 17; x <= 23; x++) {
         for (int y = f + 1; y <= f + 7; y++) {
            double d = Math.hypot(x - cx, y - cy);
            for (int z = -5; z <= 1; z++) {
               boolean cheek = z == -5 || z == 1;
               if (cheek && d < 3.1) {
                  k.set(x, y, z, d > 2.2 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : d < 0.8 ? WasteKit.log(Blocks.POLISHED_BASALT, Direction.Axis.Z) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               } else if (!cheek && d < 1.7) {
                  k.set(x, y, z, z == -3 || z == -2 ? Blocks.GRAY_CONCRETE.defaultBlockState() : WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
               }
            }
         }
      }
      for (int z : new int[] {-6, 2}) {
         k.box(19, f + 1, z, 21, f + 2, z, wall);
         k.set(20, f + 3, z, WasteKit.log(Blocks.POLISHED_BASALT, Direction.Axis.Z));
      }
      k.set(24, f + 1, 3, Blocks.BARREL);
      k.set(24, f + 1, -7, Blocks.BARREL);
      k.set(24, f + 2, -7, WasteKit.slab(Blocks.SPRUCE_SLAB, false));
   }

   // ---- the trestle to the tip ----

   private static void trestle(WasteKit k) {
      int d = k.y0 + 7;
      for (int z = 3; z <= 15; z++) {
         boolean gone = z == 11 || z == 12;
         for (int x = -4; x <= -2; x++) {
            if (!gone || x == -4) {
               k.set(x, d, z, x == -3 ? WasteKit.slab(Blocks.SPRUCE_SLAB, true) : WasteKit.log(TIE, Direction.Axis.Z));
            }
         }
         if (!gone) {
            k.set(-3, d, z, Blocks.SPRUCE_PLANKS);
            k.set(-3, d + 1, z, Blocks.RAIL);
         }
      }
      for (int z : new int[] {4, 9}) {
         for (int s = -1; s <= 1; s += 2) {
            int x = -3 + 2 * s, g = k.g(x + s, z);
            k.beam(x + s, g, z, x, d - 1, z, POST);
         }
         k.beam(-5, d - 1, z, -1, d - 1, z, POST);
         k.beam(-5, k.y0 + 2, z, -1, d - 2, z, Blocks.STRIPPED_DARK_OAK_LOG);
      }
      // up: a ladder on the first bent
      int g = k.g(0, 4);
      k.box(-1, g, 5, -1, d, 5, (x, y, z) -> WasteKit.log(POST, Direction.Axis.Y));
      for (int y = k.g(0, 5) + 1; y <= d; y++) {
         k.set(0, y, 5, WasteKit.ladder(Direction.EAST));
      }
      tub(k, -3, d + 1, 14, true);
      k.set(-3, d + 1, 14, Blocks.CAULDRON);
   }

   /** An iron tub for ore, standing on its rail or lying where it was tipped. */
   private static void tub(WasteKit k, int x, int y, int z, boolean empty) {
      k.set(x, y, z, Blocks.CAULDRON);
      if (!empty) {
         k.set(x, y + 1, z, Blocks.RAW_IRON_BLOCK);
         k.set(x, y, z, Blocks.IRON_BLOCK);
         k.set(x, y, z, Blocks.CAULDRON);
         k.set(x, y + 1, z, WasteKit.AIR);
      }
   }

   // ---- the loading bank ----

   /** A bank of earth between stone walls that carts were backed up, its high end over the lane where wagons stood to be filled. */
   private static void bank(WasteKit k) {
      WasteKit.Stuff wall = k.worn(Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.CRACKED_STONE_BRICKS);
      for (int x = 13; x <= 25; x++) {
         double t = (x - 13) / 12.0, y = k.y0 + 4 + 0.5 - (k.y0 + 4 - k.g(25, 15)) * Terrain.clamp((t - 0.25) / 0.75);
         int whole = (int) Math.floor(y);
         boolean half = y - whole >= 0.5;
         for (int z = 12; z <= 18; z++) {
            boolean side = z == 12 || z == 18 || x == 13;
            int top = side ? whole : whole;
            if (top < k.g(x, z)) {
               continue;
            }
            k.foot(x, z, top, side ? wall : k.worn(Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.PACKED_MUD));
            if (side) {
               if (x == 13 || k.noise(x, z, 3, 41) > -0.2) {
                  k.set(x, top + 1, z, x == 13 && z > 13 && z < 17 ? WasteKit.log(POST, Direction.Axis.Z) : WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
               }
            } else {
               k.set(x, top + 1, z, half ? WasteKit.slab(Blocks.COBBLESTONE_SLAB, false) : WasteKit.AIR);
            }
         }
         if ((x == 16 || x == 20) && whole > k.g(x, 11)) {
            for (int s = 0; s < 2; s++) {
               k.foot(x, s == 0 ? 11 : 19, whole - 1, wall);
               k.set(x, whole, s == 0 ? 11 : 19, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, s == 0 ? Direction.SOUTH : Direction.NORTH));
            }
         }
      }
      // chute down to the wagon that never left
      int y = k.y0 + 4;
      for (int i = 0; i < 2; i++) {
         for (int z = 14; z <= 16; z++) {
            k.set(12 - i, y - i, z, z == 15 ? WasteKit.stair(Blocks.SPRUCE_STAIRS, Direction.EAST) : Blocks.SPRUCE_FENCE.defaultBlockState());
         }
      }
      int g = k.g(9, 15);
      for (int x = 8; x <= 10; x++) {
         for (int z = 12; z <= 17; z++) {
            boolean rim = x != 9 || z == 12 || z == 17;
            k.set(x, g + 2, z, Blocks.SPRUCE_PLANKS);
            k.set(x, g + 3, z, rim ? x == 10 && z == 15 ? WasteKit.AIR : Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true)
                  .setValue(TrapDoorBlock.FACING, z == 12 ? Direction.SOUTH : z == 17 ? Direction.NORTH : x == 8 ? Direction.EAST : Direction.WEST)
                  : k.chance(x, 7, z) < 0.5 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.IRON_ORE.defaultBlockState());
         }
      }
      for (int z : new int[] {13, 16}) {
         for (int x : new int[] {7, 11}) {
            if (x == 7 && z == 13) {
               continue; // this wheel lies flat beside the wagon
            }
            k.set(x, g + 1, z, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
            k.set(x, g + 2, z, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, x == 7 ? Direction.WEST : Direction.EAST));
         }
         k.beam(8, g + 1, z, 10, g + 1, z, TIE);
      }
      k.set(6, k.g(6, 13) + 1, 13, Blocks.DARK_OAK_TRAPDOOR);
      k.beam(9, g + 1, 9, 9, g + 1, 11, TIE);
   }

   // ---- the shed and the yard ----

   private static void shed(WasteKit k) {
      int f = k.g(11, -18);
      for (int x = 7; x <= 15; x++) {
         for (int z = -23; z <= -15; z++) {
            boolean ns = z == -22 || z == -16, we = x == 7 || x == 15;
            if (z < -22 || z > -16) {
               continue;
            }
            k.foot(x, z, f, ns || we ? k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS) : k.worn(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.COARSE_DIRT));
            k.clear(x, z, f + 1, Math.max(f + 1, k.g(x, z) + 2));
            if (!ns && !we) {
               continue;
            }
            boolean post = ns && (x == 7 || x == 11 || x == 15), door = z == -16 && (x == 9 || x == 10), window = ns && x == 13 || we && Math.abs(z + 19) <= 0;
            for (int h = 1; h <= 4 + (we ? (3 - Math.abs(z + 19)) * 2 / 3 : 0); h++) {
               if (post) {
                  k.set(x, f + h, z, WasteKit.log(POST, Direction.Axis.Y));
               } else if (door && h < 4 || window && h == 2 || x == 7 && h > 2 && k.chance(x, h, z) < 0.55) {
                  continue;
               } else {
                  k.set(x, f + h, z, h == 1 ? k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS).at(x, f + h, z) : Blocks.SPRUCE_PLANKS.defaultBlockState());
               }
            }
         }
      }
      // a steep roof, fallen in at its west end
      for (int x = 6; x <= 16; x++) {
         for (int d = 0; d <= 4; d++) {
            int y = f + 8 - d;
            boolean hole = x < 10 && k.noise(x, d * 3, 4, 42) + 0.12 * (10 - x) > 0.1;
            for (int s = -1; s <= 1; s += 2) {
               int z = -19 + s * d;
               if (hole ? x == 7 : true) {
                  k.set(x, y, z, hole ? WasteKit.log(TIE, Direction.Axis.Z) : d == 0 ? WasteKit.slab(Blocks.DARK_OAK_SLAB, false) : WasteKit.stair(Blocks.DARK_OAK_STAIRS, s > 0 ? Direction.NORTH : Direction.SOUTH));
                  if (d == 0 && !hole) {
                     k.set(x, y - 1, z, WasteKit.log(TIE, Direction.Axis.X));
                  }
               }
            }
         }
      }
      k.chest(13, f + 1, -21, Direction.SOUTH, "cache");
      k.set(14, f + 1, -21, Blocks.BARREL);
      k.set(14, f + 1, -17, Blocks.DAMAGED_ANVIL);
      k.set(12, f + 1, -17, Blocks.STONECUTTER);
   }

   private static void yard(WasteKit k) {
      // stacked pit props, worked stone, a dead lamp
      int g = k.g(3, -13);
      for (int i = 0; i < 3; i++) {
         for (int n = 0; n < 3 - i; n++) {
            k.beam(0, g + 1 + i, -12 - n * 1 - i, 5 - i, g + 1 + i, -12 - n - i, Blocks.SPRUCE_LOG);
         }
      }
      for (int[] c : new int[][] {{7, 7}, {8, 8}, {7, 8}, {-9, -8}, {-10, -8}}) {
         k.set(c[0], k.g(c[0], c[1]) + 1, c[1], k.chance(c[0], 1, c[1]) < 0.5 ? Blocks.COBBLED_DEEPSLATE : Blocks.RAW_IRON_BLOCK);
      }
      int l = k.g(8, 2);
      k.box(8, l + 1, 2, 8, l + 4, 2, (x, y, z) -> Blocks.DARK_OAK_FENCE.defaultBlockState());
      k.set(7, l + 4, 2, Blocks.DARK_OAK_FENCE);
      k.set(7, l + 3, 2, CHAIN);
      // trodden ground between the works
      for (int x = -12; x <= 15; x++) {
         for (int z = -14; z <= 12; z++) {
            int y = k.g(x, z);
            if (k.p.get(x, y, z) == null && k.noise(x, z, 5, 43) > -0.1 + 0.05 * Math.max(0, Math.hypot(x - 2, z) - 7)) {
               k.set(x, y, z, k.noise(x, z, 3, 44) > 0.1 ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
            }
         }
      }
   }
}
