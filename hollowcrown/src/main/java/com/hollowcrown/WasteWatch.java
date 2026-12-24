package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The two watchtowers. West: a dark square keep of stone on the pale flats, open at its south-west corner, its stair whole
 * to the top. East: a timber lookout on an eight-sided stone drum in the dunes; its south-east half has come down.
 */
final class WasteWatch {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;

   private WasteWatch() {
   }

   // ---- west: stone ----

   private static final Block[] DARK = {Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_BRICKS};
   private static final Block[] ROUGH = {Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE, Blocks.TUFF, Blocks.COBBLED_DEEPSLATE};
   private static final Block[] TRIM = {Blocks.POLISHED_TUFF, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS};

   /** How high the broken wall still stands: highest at the north-east corner, lowest at the south-west. */
   private static double top(WasteMediumA b, int x, int z) {
      double u = (x + 6) / 12.0, v = (z + 6) / 12.0;
      double t = 22.4 * (1 - u) * (1 - v) + 28.5 * u * (1 - v) + 16.5 * (1 - u) * v + 23.5 * u * v;
      return t + 1.7 * b.patch(x, 0, z, 2.7, 11);
   }

   static void stone(WasteMediumA b) {
      for (int x = -7; x <= 7; x++) {
         for (int z = -7; z <= 7; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), n = Math.min(Math.abs(x), Math.abs(z));
            double top = top(b, x, z);
            if (m == 7) {
               b.foot(x, n > 5 ? 0 : 1, z, ROUGH);
               continue;
            }
            b.foot(x, 0, z, ROUGH);
            for (int h = 1; h <= top; h++) {
               boolean corner = m == 6 && n >= 4;
               boolean wall = m == 6 && h <= 3 || m >= 4 && m <= 5 || corner && h <= 20 || m == 6 && h >= 21 && h <= 22;
               if (h > 22) {
                  // above the walk: a parapet with teeth, and the north-east corner's turret
                  boolean turret = x >= 3 && z <= -3 && m >= 5;
                  wall = turret || m == 6 && (h == 23 || h == 24 && Math.floorMod(x + z, 4) < 2);
               }
               if (wall) {
                  b.put(x, h, z, h == 12 && m >= 5 || h == 21 && m == 6 ? b.mix(x, h, z, TRIM) : h <= 3 && m == 6 ? b.mix(x, h, z, ROUGH) : b.mix(x, h, z, DARK));
               }
            }
         }
      }
      // the foot's sloped stones, a band at half height, the row of stones that carries the parapet
      for (Direction d : new Direction[] {N, E, S, W}) {
         Direction in = d.getOpposite(), side = d.getClockWise();
         for (int i = -7; i <= 7; i++) {
            int x = d.getStepX() * 6 + side.getStepX() * i, z = d.getStepZ() * 6 + side.getStepZ() * i;
            double top = top(b, Math.max(-6, Math.min(6, x)), Math.max(-6, Math.min(6, z)));
            if (Math.abs(i) <= 3) {
               b.put(x, 4, z, WasteMediumA.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, in, false));
               if (top > 13) {
                  b.put(x, 12, z, WasteMediumA.stair(Blocks.POLISHED_TUFF_STAIRS, in, true));
               }
               if (top > 21 && Math.floorMod(i, 2) == 1) {
                  b.put(x, 20, z, WasteMediumA.stair(Blocks.DEEPSLATE_BRICK_STAIRS, in, true));
                  b.put(x, 19, z, WasteMediumA.stair(Blocks.DEEPSLATE_TILE_STAIRS, in, true));
               }
            }
            int ox = d.getStepX() * 7 + side.getStepX() * i, oz = d.getStepZ() * 7 + side.getStepZ() * i;
            if (Math.abs(i) <= 6) {
               b.put(ox, 1, oz, WasteMediumA.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, in, false));
            }
         }
      }
      // inside: seven blocks square, open to the sky
      b.air(-3, 1, -3, 3, 30, 3);
      for (int x = -3; x <= 3; x++) {
         for (int z = -3; z <= 3; z++) {
            b.put(x, 0, z, b.mix(x, 0, z, Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.GRAVEL, Blocks.TUFF));
         }
      }
      // the stair: seven flights round the walls, from the south-east corner to the north-east at the top
      Direction[] along = {W, N, E, S};
      int h = 0, x = 2, z = 2;
      for (int flight = 0; flight < 7; flight++) {
         Direction go = along[flight % 4], out = go.getCounterClockWise(); // the wall is on the left hand
         for (int s = 1; s <= 3; s++) {
            h++;
            for (int w = 0; w < 2; w++) {
               // x, z: the corner's inner stone; the flight runs between two corners, two blocks wide
               int cx = x + go.getStepX() * s + out.getStepX() * w, cz = z + go.getStepZ() * s + out.getStepZ() * w;
               b.put(cx, h, cz, WasteMediumA.stair(Blocks.DEEPSLATE_BRICK_STAIRS, go, false));
               b.put(cx, h - 1, cz, h == 1 ? b.mix(cx, 0, cz, DARK) : WasteMediumA.stair(Blocks.DEEPSLATE_BRICK_STAIRS, go.getOpposite(), true));
            }
         }
         x += go.getStepX() * 4;
         z += go.getStepZ() * 4;
         // the landing in the corner, on a hanging course
         for (int dx = 0; dx < 2; dx++) {
            for (int dz = 0; dz < 2; dz++) {
               int lx = x > 0 ? 2 + dx : -2 - dx, lz = z > 0 ? 2 + dz : -2 - dz;
               b.put(lx, h, lz, b.mix(lx, h, lz, Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS));
               if (dx + dz > 0) {
                  b.put(lx, h - 1, lz, b.mix(lx, h - 1, lz, DARK));
               }
            }
         }
      }
      // what is left of the top floor, on two beams
      for (int tz = -1; tz <= 3; tz++) {
         for (int tx = 0; tx <= 3; tx++) {
            if (tx + 0.8 * tz * (tz > 0 ? -1 : 0) + b.patch(tx, 21, tz, 2, 5) > 0.7) {
               b.put(tx, 21, tz, tx == 3 ? b.mix(tx, 21, tz, Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
         }
      }
      b.box(1, 20, -1, 3, 20, -1, WasteMediumA.log(Blocks.DARK_OAK_LOG, X));
      b.box(2, 20, 1, 3, 20, 1, WasteMediumA.log(Blocks.DARK_OAK_LOG, X));
      b.put(3, 21, 0, Blocks.TUFF_BRICKS);
      b.put(3, 21, 1, Blocks.TUFF_BRICKS);
      b.put(3, 21, -1, Blocks.TUFF_BRICKS);
      b.put(2, 21, 0, Blocks.DARK_OAK_PLANKS);
      b.put(2, 21, -1, Blocks.DARK_OAK_PLANKS);
      b.put(2, 21, 1, Blocks.DARK_OAK_PLANKS);
      b.chest(3, 22, 1, W, "ruin");
      // a floor that fell long ago: its beams still cross the well, high enough over the second flight to pass under
      b.box(-1, 9, 0, 1, 9, 0, WasteMediumA.log(Blocks.DARK_OAK_LOG, X));
      b.put(-2, 9, 0, WasteMediumA.log(Blocks.DARK_OAK_LOG, X));
      b.put(-3, 9, 0, WasteMediumA.log(Blocks.DARK_OAK_LOG, X));
      // slits: deep, framed in pale stone
      for (Direction d : new Direction[] {N, E, S, W}) {
         for (int base : new int[] {6, 15}) {
            if (d == S && base == 6 || d == W && base == 15 && top(b, -5, 0) < 19) {
               continue;
            }
            slit(b, d, base);
         }
      }
      // the south wall is breached over the first flight
      for (int bx = -3; bx <= 3; bx++) {
         for (int bh = 5; bh <= 12; bh++) {
            if (Math.hypot(bx * 1.05, (bh - 8.4) * 0.8) < 2.5 + 0.8 * b.patch(bx, bh, 5, 2, 3)) {
               b.air(bx, bh, 4, bx, bh, 6);
            }
         }
      }
      door(b);
      yard(b);
      // the south-west corner lies where it fell
      rubble(b, -8, 8, 4.6, 3.4, Blocks.DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.TUFF);
      rubble(b, 3, 10, 3, 1.7, Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.TUFF);
      block(b, -11, 11, 3, 2, 2);
      block(b, -4, 13, 2, 2, 1);
      b.drift(-7.5, 1, 8, 3.5, 11, 3.6);
      b.drift(-11, 9, 4.5, 4, 6, 2.2);
      b.drift(4, 9, 7, 6, 4, 1.3);
      b.drift(9, -11, 6, 4, 4, 1.2);
   }

   private static void slit(WasteMediumA b, Direction d, int base) {
      Direction side = d.getClockWise();
      int sx = d.getStepX(), sz = d.getStepZ();
      b.air(sx * 4, base, sz * 4, sx * 5, base + 2, sz * 5);
      for (int i = -1; i <= 1; i += 2) {
         for (int h = base - 1; h <= base + 3; h++) {
            b.put(sx * 5 + side.getStepX() * i, h, sz * 5 + side.getStepZ() * i, Blocks.TUFF_BRICKS);
         }
      }
      b.put(sx * 5, base - 1, sz * 5, Blocks.POLISHED_TUFF);
      b.put(sx * 5, base + 3, sz * 5, Blocks.CHISELED_TUFF);
      b.put(sx * 6, base - 1, sz * 6, WasteMediumA.stair(Blocks.POLISHED_TUFF_STAIRS, d.getOpposite(), true));
      b.put(sx * 6, base + 4, sz * 6, WasteMediumA.slab(Blocks.POLISHED_TUFF_SLAB, false));
   }

   private static void door(WasteMediumA b) {
      for (int x = -3; x <= 3; x++) {
         for (int h = 1; h <= 6; h++) {
            int a = Math.abs(x);
            boolean open = a <= 1 && h <= 3 || a == 0 && h == 4;
            if (open) {
               b.air(x, h, -7, x, h, -4);
            } else if (a <= 2 && h <= 5) {
               for (int z = -6; z <= -4; z++) {
                  b.put(x, h, z, z == -6 ? b.mix(x, h, z, TRIM) : b.mix(x, h, z, DARK));
               }
            }
         }
      }
      for (int z = -6; z <= -4; z++) {
         b.put(-1, 4, z, WasteMediumA.stair(Blocks.TUFF_BRICK_STAIRS, W, true));
         b.put(1, 4, z, WasteMediumA.stair(Blocks.TUFF_BRICK_STAIRS, E, true));
      }
      b.put(0, 5, -7, Blocks.CHISELED_TUFF);
      for (int x = -2; x <= 2; x++) {
         b.put(x, 6, -6, WasteMediumA.stair(Blocks.POLISHED_TUFF_STAIRS, S, false));
         if (Math.abs(x) == 2) {
            b.put(x, 1, -7, Blocks.POLISHED_TUFF);
            b.put(x, 2, -7, Blocks.TUFF_BRICK_WALL);
         } else {
            b.foot(x, 0, -7, ROUGH);
            for (int s = 0; s < 3; s++) {
               // steps down to whatever the land does outside
               int z = -8 - s, top = -s;
               if (top >= b.ground(x, z)) {
                  b.foot(x, top - 1, z, ROUGH);
                  b.put(x, top, z, WasteMediumA.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, S, false));
               } else {
                  b.air(x, b.ground(x, z) + 1, z, x, 3, z);
               }
            }
         }
      }
   }

   /** A walled yard on the sheltered side, fallen to knee height in places; a lean-to's posts, a cold hearth. */
   private static void yard(WasteMediumA b) {
      for (int i = 6; i <= 15; i++) {
         wall(b, i, 4, i, 6, Z);
         wall(b, i, -13, i, 2, Z);
      }
      for (int z = -13; z <= 4; z++) {
         if (z < -8 || z > -5) {
            wall(b, 14, z, z + 21, 7, X);
         }
      }
      // gate posts in the east wall
      for (int z : new int[] {-9, -4}) {
         for (int dx = 0; dx < 2; dx++) {
            b.foot(14 + dx, z == -9 ? 4 : 3, z, DARK);
         }
         b.put(14, z == -9 ? 5 : 4, z, WasteMediumA.slab(Blocks.POLISHED_TUFF_SLAB, false));
         b.put(15, z == -9 ? 5 : 4, z, WasteMediumA.slab(Blocks.POLISHED_TUFF_SLAB, false));
      }
      // the lean-to against the south wall
      for (int x : new int[] {8, 11}) {
         int g = b.ground(x, 0);
         for (int h = g; h <= (x == 8 ? 3 : 2); h++) {
            b.put(x, h, 0, WasteMediumA.log(Blocks.DARK_OAK_LOG, Y));
         }
      }
      b.box(7, 4, 0, 9, 4, 0, WasteMediumA.log(Blocks.DARK_OAK_LOG, X));
      for (int x = 7; x <= 9; x++) {
         b.put(x, 4, 1, WasteMediumA.slab(Blocks.DARK_OAK_SLAB, true));
         b.put(x, 4, 2, x == 9 ? WastePiece.AIR : WasteMediumA.slab(Blocks.DARK_OAK_SLAB, true));
         b.put(x, 5, 3, x == 8 ? WastePiece.AIR : WasteMediumA.slab(Blocks.DARK_OAK_SLAB, false));
      }
      int g = b.ground(8, 2);
      b.put(7, g + 1, 2, Blocks.BARREL);
      b.put(8, g + 1, 2, Blocks.COBWEB);
      g = b.ground(11, -6);
      b.put(11, g + 1, -6, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
      b.put(12, b.ground(12, -5) + 1, -5, WasteMediumA.log(Blocks.STRIPPED_DARK_OAK_LOG, X));
      b.put(10, b.ground(10, -8) + 1, -8, WasteMediumA.log(Blocks.STRIPPED_DARK_OAK_LOG, Z));
   }

   private static void wall(WasteMediumA b, int x, int z, int along, int salt, Direction.Axis thick) {
      double t = 2.3 + 2.4 * b.patch(along, 0, salt * 9, 4, salt);
      int top = b.ground(x, z) + (int) Math.max(0, Math.round(t));
      for (int i = 0; i < 2; i++) {
         int wx = x + (thick == X ? i : 0), wz = z + (thick == Z ? i : 0);
         if (b.at(wx, 1, wz) == null) {
            b.foot(wx, top - (i == 1 && t % 1 > 0.5 ? 1 : 0), wz, Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.TUFF, Blocks.CRACKED_DEEPSLATE_BRICKS);
         }
      }
   }

   /** A heap of fallen stone, big blocks in the middle, thinning outwards. */
   static void rubble(WasteMediumA b, int cx, int cz, double radius, double high, Block... of) {
      int r = (int) Math.ceil(radius);
      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            double d = Math.hypot(x - cx, z - cz) / radius + 0.25 * b.patch(x, 0, z, 2, 21), t = high * (1 - d);
            int g = b.ground(x, z);
            for (int h = g + 1; h <= g + Math.round(t); h++) {
               b.soft(x, h, z, b.mix(x, h, z, of));
            }
         }
      }
   }

   /** One great piece of the parapet, whole, sunk in the ash. */
   private static void block(WasteMediumA b, int x, int z, int wide, int deep, int high) {
      int g = b.ground(x, z);
      for (int dx = 0; dx < wide; dx++) {
         for (int dz = 0; dz < deep; dz++) {
            for (int h = 0; h <= high; h++) {
               b.put(x + dx, g + h + (dx > 1 ? 1 : 0), z + dz, h == high ? b.mix(x + dx, h, z + dz, TRIM) : b.mix(x + dx, h, z + dz, DARK));
            }
         }
      }
   }

   // ---- east: timber ----

   private static final Block[] COBBLE = {Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS};

   static void timber(WasteMediumA b) {
      int floor = 7;
      // the drum: eight sides, a spread foot, a course of dressed stone at its top
      for (int x = -7; x <= 7; x++) {
         for (int z = -7; z <= 7; z++) {
            int m = Math.max(Math.abs(x), Math.abs(z)), sum = Math.abs(x) + Math.abs(z);
            int ring = Math.max(m, (int) Math.ceil(sum / 1.67)); // 5 and less: the drum; 6: its foot
            if (ring > 7) {
               continue;
            }
            if (ring == 7 || ring == 6) {
               b.foot(x, ring == 6 ? 2 : 0, z, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.GRAVEL, Blocks.TUFF);
            } else if (ring >= 4) {
               b.foot(x, floor - 1, z, COBBLE);
               b.put(x, floor, z, b.mix(x, floor, z, Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS));
            } else {
               b.foot(x, 0, z, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.COARSE_DIRT);
               b.air(x, 1, z, x, floor - 1, z);
               b.put(x, floor, z, Blocks.SPRUCE_PLANKS);
            }
         }
      }
      for (int x = -3; x <= 3; x += 2) {
         for (int z = -3; z <= 3; z++) {
            if (b.at(x, floor - 1, z) != null && b.at(x, floor - 1, z).isAir()) {
               b.put(x, floor - 1, z, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
            }
         }
      }
      // the floor has gone in at the south-east
      b.air(1, floor - 1, 1, 3, floor, 3);
      b.put(1, floor - 1, 1, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
      // door to the north, a window each side
      b.air(-1, 1, -7, 1, 3, -4);
      for (int x = -2; x <= 2; x += 4) {
         for (int h = 0; h <= 4; h++) {
            b.put(x, h, -5, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Y));
         }
      }
      b.box(-2, 4, -5, 2, 4, -5, WasteMediumA.log(Blocks.SPRUCE_LOG, X));
      for (int x = -1; x <= 1; x++) {
         for (int z = -7; z <= -5; z++) {
            b.foot(x, 0, z, Blocks.COBBLESTONE, Blocks.GRAVEL);
            b.air(x, 1, z, x, 3, z);
         }
      }
      b.air(-5, 3, 0, -4, 4, 0);
      b.air(4, 3, 0, 5, 4, 0);
      b.put(-5, 3, 0, Blocks.SPRUCE_FENCE);
      b.put(-5, 4, 0, Blocks.SPRUCE_FENCE);
      for (int s = -1; s <= 1; s += 2) {
         b.put(5 * s, 5, 0, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
         b.put(5 * s, 5, -1, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
         b.put(5 * s, 5, 1, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
      }
      b.put(-2, 1, 2, Blocks.GRINDSTONE.defaultBlockState().setValue(net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.FACE,
            net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
      b.put(-3, 1, 1, Blocks.BARREL);
      b.put(-1, 5, 3, Blocks.COBWEB);
      b.put(2, 1, 2, Blocks.SPRUCE_PLANKS);
      b.put(3, 1, 1, WasteMediumA.slab(Blocks.SPRUCE_SLAB, false));
      // a way up inside to the drum's top
      for (int h = 1; h <= floor; h++) {
         b.put(-2, h, -2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, S));
         b.put(-2, h, -3, b.mix(-2, h, -3, COBBLE));
      }

      // four legs: the north-west one whole, the south-east one snapped off short
      leg(b, -4, -4, floor + 1, 24);
      leg(b, 4, -4, floor + 1, 20);
      leg(b, -4, 4, floor + 1, 18);
      leg(b, 4, 4, floor + 1, 10);
      b.put(4, 11, 4, Blocks.SPRUCE_FENCE);
      // girts and braces between them
      girt(b, floor + 1, 9);
      for (int i = -3; i <= 3; i++) {
         b.put(i, 17, -4, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, X));
         b.put(-4, 17, i, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
      }
      brace(b, true, -4, 9, 16);
      brace(b, false, -4, 9, 16);
      // the platform's north-west half, its joists running out over the edge
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double keep = x + z + 2.2 * b.patch(x, 18, z, 2.2, 31);
            if (keep < 0.5 && b.at(x, 18, z) == null) {
               b.put(x, 18, z, b.unit(x, 18, z, 4) < 0.12 ? WasteMediumA.slab(Blocks.SPRUCE_SLAB, true) : Blocks.SPRUCE_PLANKS.defaultBlockState());
            } else if (Math.floorMod(z, 3) == 0 && keep < 4 && b.at(x, 18, z) == null) {
               b.put(x, 18, z, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, X));
            }
         }
      }
      for (int i = -6; i <= 6; i++) {
         if (i < 5) {
            b.put(i, 17, -6, WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, S, true));
            b.put(i, 19, -6, Blocks.SPRUCE_FENCE);
         }
         if (i < 4) {
            b.put(-6, 17, i, WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, E, true));
            b.put(-6, 19, i, Blocks.SPRUCE_FENCE);
         }
      }
      // the lookout's two standing walls and the corner of its roof
      for (int i = -4; i <= 4; i++) {
         int north = i < 1 ? 23 : i < 3 ? 21 : 20, west = i < -1 ? 23 : i < 1 ? 21 : i < 3 ? 20 : 18;
         for (int h = 19; h <= 23; h++) {
            boolean open = h == 21 && Math.floorMod(i, 3) == 2;
            if (h <= north && b.at(i, h, -4) == null) {
               b.put(i, h, -4, open ? WastePiece.AIR : h == 23 ? WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, X) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
            if (h <= west && b.at(-4, h, i) == null) {
               b.put(-4, h, i, open ? WastePiece.AIR : h == 23 ? WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
         }
      }
      // a steep gable, its ridge from west to east: the north slope still lies, the south one is a few bare rafters
      for (int s = 0; s <= 5; s++) {
         int torn = 4 - s + (int) Math.round(1.6 * b.patch(s, 0, 0, 2, 32));
         for (int i = -5; i <= torn; i++) {
            b.put(i, 23 + s, -5 + s, WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, S, false));
            if (s > 0) {
               b.put(i, 22 + s, -5 + s, WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, N, true));
            }
         }
         for (int i : new int[] {-4, -1}) {
            if (s > 0 && (i == -4 || s > 2)) {
               b.put(i, 23 + s, 5 - s, WasteMediumA.stair(Blocks.SPRUCE_STAIRS, N, false));
               b.put(i, 22 + s, 5 - s, WasteMediumA.stair(Blocks.SPRUCE_STAIRS, S, true));
            }
         }
         for (int z = -4 + s; z <= 4 - s; z++) {
            // the west gable's boards, the wall's own line of decay carried up
            if (s > 0 && z < 2 - s / 2 && b.at(-4, 22 + s, z) == null) {
               b.put(-4, 22 + s, z, Blocks.DARK_OAK_PLANKS);
            }
         }
      }
      for (int i = -6; i <= 1; i++) {
         b.put(i, 28, 0, WasteMediumA.log(Blocks.SPRUCE_LOG, X));
      }
      // the old ladder up the whole leg: its foot has rotted away
      for (int h = 13; h <= 18; h++) {
         b.put(-3, h, -4, h == 17 ? WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, X) : Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, E));
      }
      fallen(b);
      b.drift(-7, 0, 8, 4, 9, 3.2);
      b.drift(8, 9, 6, 6, 5, 2.2);
      b.drift(-2, 9, 8, 5, 4, 1.4);
   }

   private static void leg(WasteMediumA b, int x, int z, int from, int to) {
      for (int h = from; h <= to; h++) {
         b.put(x, h, z, WasteMediumA.log(Blocks.SPRUCE_LOG, Y));
      }
   }

   private static void girt(WasteMediumA b, int h, int half) {
      for (int i = -3; i <= 3; i++) {
         b.put(i, h, -4, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, X));
         b.put(-4, h, i, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
         if (i != 1 && i != 2) {
            b.put(i, h, 4, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, X));
         }
         if (i < 0) {
            b.put(4, h, i, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
         }
      }
   }

   /** Two crossing timbers between a pair of legs, each a row of stairs over stairs so the slope reads as one beam. */
   private static void brace(WasteMediumA b, boolean alongX, int at, int from, int to) {
      for (int i = 0; i < 7; i++) {
         int h = from + i, a = -3 + i;
         for (int s = -1; s <= 1; s += 2) {
            Direction up = alongX ? s > 0 ? E : W : s > 0 ? S : N;
            int x = alongX ? a * s : at, z = alongX ? at : a * s;
            b.put(x, h, z, WasteMediumA.stair(Blocks.SPRUCE_STAIRS, up, false));
            if (h + 1 <= to) {
               b.soft(x, h + 1, z, WasteMediumA.stair(Blocks.SPRUCE_STAIRS, up.getOpposite(), true));
            }
         }
      }
   }

   /** The other half of the lookout, on its side south-east of the drum: its floor stands upright, its roof points east. */
   private static void fallen(WasteMediumA b) {
      int g = b.ground(10, 9);
      for (int x = 7; x <= 11; x++) {
         int sink = (x - 7) / 2;
         for (int z = 5; z <= 11; z++) {
            for (int h = 0; h <= 5; h++) {
               int y = g + h - sink;
               boolean shell = x == 7 || z == 5 || z == 11 || h == 5 || h == 0;
               boolean post = (z == 5 || z == 11) && (h == 0 || h == 5);
               if (post) {
                  b.put(x, y, z, WasteMediumA.log(Blocks.SPRUCE_LOG, X));
               } else if (shell) {
                  b.put(x, y, z, x == 7 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
               } else {
                  b.air(x, y, z, x, y, z);
               }
            }
         }
      }
      // in through what was the floor; daylight through a hole on top
      b.air(6, g + 1, 7, 7, g + 3, 8);
      b.air(9, g + 4, 8, 9, g + 5, 9);
      // the roof, on its side
      for (int s = 0; s <= 3; s++) {
         int x = 12 + s;
         for (int h = -2 + s; h <= 4 - s; h++) {
            for (int z = 4 + s; z <= 12 - s; z++) {
               boolean edge = h == -2 + s || h == 4 - s || z == 4 + s || z == 12 - s;
               if (!edge) {
                  b.put(x, g + h, z, Blocks.DARK_OAK_PLANKS);
                  continue;
               }
               BlockState state = h == 4 - s ? WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, W, false) : h == -2 + s ? WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, W, true)
                     : WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, z == 4 + s ? S : N, false);
               b.put(x, g + h, z, state);
            }
         }
      }
      b.put(16, g + 1, 8, WasteMediumA.log(Blocks.SPRUCE_LOG, X));
      b.chest(11, g - 1, 8, W, "cache");
      b.put(10, g - 1, 10, Blocks.COBWEB);
      // the broken legs and beams between the drum and the wreck
      b.box(3, b.ground(4, 8) + 1, 8, 6, b.ground(4, 8) + 1, 8, WasteMediumA.log(Blocks.SPRUCE_LOG, X));
      b.box(9, b.ground(9, 2) + 1, 0, 9, b.ground(9, 2) + 1, 4, WasteMediumA.log(Blocks.SPRUCE_LOG, Z));
      b.box(1, b.ground(2, 12) + 1, 12, 5, b.ground(2, 12) + 1, 12, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, X));
      b.put(12, b.ground(12, 1) + 1, 1, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
      b.put(12, b.ground(12, 2) + 1, 2, WasteMediumA.log(Blocks.STRIPPED_SPRUCE_LOG, Z));
      for (int[] s : new int[][] {{6, 3, 0}, {8, 3, 1}, {0, 9, 0}, {6, 12, 0}, {13, 2, 1}, {7, -1, 0}}) {
         b.soft(s[0], b.ground(s[0], s[1]) + 1, s[1], s[2] == 0 ? WasteMediumA.slab(Blocks.SPRUCE_SLAB, false) : WasteMediumA.stair(Blocks.DARK_OAK_STAIRS, N, false));
      }
      rubble(b, 5, 6, 2.6, 2, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.STONE_BRICKS);
   }
}
