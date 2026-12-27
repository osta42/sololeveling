package com.hollowcrown;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Headstone Quarry (docs/overhaul/WASTELAND.md, section 6): a pit 26 deep, open to the evening. One stair goes down its middle from the
 * western rim over four terraces of headstones, raw at the top and finished at the bottom, and all of them face the lowest floor, where one
 * great black stone stands before the hole in the rock it was cut from.
 */
final class WasteSiteHeadstoneQuarry extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y, Z = Direction.Axis.Z;
   /** How far each floor lies under the rim, from the rim itself to the lowest. */
   private static final int[] DEPTH = {0, 5, 10, 15, 20, 26};
   /** How wide a terrace is in the west, and in the north and south; half the width of the lowest floor; where the sheer face begins. */
   private static final int WIDE = 11, SIDE = 7, HALF = 11, FACE = 31;
   /** The king's stone: its front, and its half width and height above the plinth. */
   private static final int KING_X = 23, KING_HALF = 3, KING_HIGH = 13;

   WasteSiteHeadstoneQuarry() {
      super("headstone-quarry");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   // ---------------------------------------------------------------- the shape of the pit

   /** 0 the rim, 1 to 4 the terraces, 5 the lowest floor, 6 the crag over the sheer face. */
   private int floor(double dx, double dz) {
      int x = (int) Math.floor(dx + 0.5), z = (int) Math.floor(dz + 0.5);
      if (x >= FACE && Math.abs(z) <= HALF + 4 * SIDE) {
         return 6;
      }
      double a = Math.max(0, -x) / (double) WIDE, b = Math.max(0, Math.abs(z) - HALF) / (double) SIDE;
      double e = Math.max(Math.max(a, b), (a + b) / 1.5);
      // the saws left the edges in square bays; the stair's line and the gallery's mouth stay straight
      if (Math.abs(z) > 7 && x < 24 && !(z < -HALF && x > -10 && x < 14) && !(x < -10 && x > -26 && z > 0)) {
         e += 0.22 * Math.signum(Terrain.noise(Math.floor(x / 7.0) * 3.1 + 40, Math.floor(z / 7.0) * 3.7, 7311)) * (e > 0.6 ? 1 : 0);
      }
      return x >= FACE ? 0 : e <= 0 ? 5 : e > 4 ? 0 : 5 - (int) Math.ceil(e);
   }

   @Override
   double ground(double dx, double dz, double land) {
      double rim = Math.floor(this.middle()), far = Math.hypot(dx, dz);
      double s = Terrain.smooth(47, this.reach + 34, far);
      // the crag the face is cut from
      double rough = 1 - Terrain.smooth(37, 49, far);
      double crag = 9.5 * Terrain.smooth(22, 39, dx) * (1 - Terrain.smooth(12, 62, Math.abs(dz))) * (1 - Terrain.smooth(42, 86, dx)) * (1 + rough * (0.2 * Math.sin(dz * 0.31) + 0.12 * Math.sin(dz * 0.13 + dx * 0.4)));
      double out = rim * (1 - s) + land * s + crag;
      if (far > 49) {
         return out;
      }
      int f = this.floor(dx, dz);
      if (f == 0) {
         return out;
      }
      if (f == 6) {
         // two ledges in the face, then the crag
         return dx < 33.5 ? Math.min(out, rim - 6) : dx < 35.5 ? Math.min(out, rim + 3) : out;
      }
      return rim - DEPTH[f];
   }

   @Override
   List<Guards> companies() {
      WasteHostiles.Who foreman = WasteHostiles.who(WasteHostiles.LM + "dune_sentinel", EntityType.VINDICATOR);
      return List.of(new Guards(false, WasteHostiles.MINER, WasteHostiles.MINER, WasteHostiles.DECREPIT),
            new Guards(true, WasteHostiles.MINER, WasteHostiles.MINER, WasteHostiles.THRASHER),
            new Guards(false, foreman, WasteHostiles.MINER));
   }

   // ---------------------------------------------------------------- building

   private static BlockState lantern(boolean hanging, boolean soul) {
      return (soul ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState().setValue(LanternBlock.HANGING, hanging);
   }

   private static BlockState candles(int n) {
      return Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, n).setValue(CandleBlock.LIT, true);
   }

   @Override
   void build(WasteKit k) {
      int rim = k.g(-46, 0), low = rim - 26;
      this.rock(k, rim);
      this.stairs(k, rim);
      this.stones(k, rim);
      this.gallery(k, rim - 15);
      this.hut(k, rim - 15);
      this.shelter(k, rim - 5);
      this.sledges(k, rim);
      this.crane(k, -30, rim - 5, 34, -30, 17, 16, 6);
      this.crane(k, 9, rim - 10, -29, 9, -11, 17, 9);
      this.lowest(k, low);
      this.king(k, low);
      k.guard(0, -30, rim - 9, 9);
      k.guard(0, -29, rim - 9, -12);
      k.guard(0, 16, rim - 9, 29);
      k.guard(1, 2, rim - 14, -33);
      k.guard(1, -3, rim - 14, -38);
      k.guard(1, 8, rim - 14, -38);
      k.guard(2, -17, rim - 14, 4);
      k.guard(2, -17, rim - 14, -4);
      k.drifts(0.45);
   }

   /** The bed a height lies in: pale at the rim, black at the bottom. */
   private static BlockState bed(WasteKit k, int rim, int x, int y, int z) {
      double d = rim - y + 1.4 * k.noise(x, z, 19, 21);
      double c = k.chance(x, y, z);
      Block b;
      if (x >= FACE && d < 25) {
         // the face over the black bed is pale, so that what stands before it can be seen from the rim
         b = c < 0.62 ? Blocks.TUFF : c < 0.85 ? Blocks.ANDESITE : Blocks.STONE;
      } else if (d < -5) {
         b = c < 0.6 ? Blocks.TUFF : Blocks.ANDESITE;
      } else if (d < 4) {
         b = c < 0.75 ? Blocks.TUFF : c < 0.9 ? Blocks.POLISHED_TUFF : Blocks.ANDESITE;
      } else if (d < 6) {
         b = c < 0.5 ? Blocks.TUFF : Blocks.COBBLED_DEEPSLATE;
      } else if (d < 17) {
         b = c < 0.8 ? Blocks.DEEPSLATE : Blocks.POLISHED_DEEPSLATE;
      } else if (d < 19.5) {
         b = c < 0.5 ? Blocks.DEEPSLATE : Blocks.SMOOTH_BASALT;
      } else {
         b = c < 0.7 ? Blocks.BLACKSTONE : c < 0.88 ? Blocks.SMOOTH_BASALT : Blocks.POLISHED_BLACKSTONE;
      }
      return b.defaultBlockState();
   }

   /** The same bed where the saw went through. */
   private static BlockState sawn(int depth) {
      return (depth < 5 ? Blocks.POLISHED_TUFF : depth < 18 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
   }

   private static boolean near(double r, int x, int z) {
      return Math.hypot(x, z) <= r;
   }

   /** Floors and faces. */
   private void rock(WasteKit k, int rim) {
      for (int x = -50; x <= 50; x++) {
         for (int z = -50; z <= 50; z++) {
            if (!near(50.5, x, z)) {
               continue;
            }
            int g = k.g(x, z), f = this.floor(x, z), low = g;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               low = Math.min(low, k.g(x + d[0], z + d[1]));
            }
            if (f == 0 && g - low < 3) {
               continue; // the land's own
            }
            if (f == 6 && g - low < 2 && x > 38) {
               continue;
            }
            boolean cut = f < 6 && f > 0;
            for (int y = low + (g > low ? 1 : 0); y <= g; y++) {
               int d = rim - y, up = y - low;
               // a line of the saw at the foot of every lift, and the drills' marks above it
               boolean mark = g - low >= 3 && (up == 1 || (f == 6 ? Math.floorMod(d, 6) == 0 : up == 4));
               boolean drill = g - low >= 3 && Math.floorMod(x + z, 4) == 0 && k.noise(x, z, 13, 22) > -0.1 && d >= 6 && d < 18;
               k.set(x, y, z, mark ? f == 6 && d < 25 ? Blocks.POLISHED_TUFF.defaultBlockState() : sawn(d) : drill && f < 6 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : bed(k, rim, x, y, z));
            }
            if (cut) {
               int d = rim - g;
               double n = k.noise(x, z, 9, 23), c = k.chance(x, 3, z);
               // sawn fields, dust and chips between them
               BlockState s = Math.floorMod(x, 9) != 0 && Math.floorMod(z, 8) != 0 && n > -0.05 ? sawn(d) : bed(k, rim, x, g, z);
               if (n < -0.38 && c < 0.75) {
                  s = (c < 0.45 ? Blocks.GRAVEL : Blocks.COBBLED_DEEPSLATE).defaultBlockState();
               }
               k.set(x, g, z, s);
               boolean ash = f <= 3 && k.noise(x, z, 12, 24) > 0.28 && f < 3 + c;
               k.set(x, g + 1, z, ash ? WasteKit.layers(false, 1 + (int) (2.6 * c)) : WasteKit.AIR);
            }
         }
      }
   }

   /** One stair, five wide, from the western rim to the lowest floor. */
   private void stairs(WasteKit k, int rim) {
      for (int f = 1; f <= 5; f++) {
         int edge = -(5 - f) * WIDE - 1, low = rim - DEPTH[f], high = DEPTH[f] - DEPTH[f - 1];
         Block step = f < 3 ? Blocks.POLISHED_TUFF_STAIRS : f < 5 ? Blocks.POLISHED_DEEPSLATE_STAIRS : Blocks.POLISHED_BLACKSTONE_STAIRS;
         for (int i = 0; i < high; i++) {
            int x = edge - i, y = low + 1 + i;
            for (int z = -2; z <= 2; z++) {
               k.set(x, y, z, WasteKit.stair(step, W));
               k.set(x, y - 1, z, sawn(rim - y + 1));
               k.clear(x, z, y + 1, rim - DEPTH[f - 1] + 3);
               k.keep(x, z);
            }
            // cheeks of dressed stone
            for (int z = -3; z <= 3; z += 6) {
               k.box(x, low + 1, z, x, rim - DEPTH[f - 1], z, (a, b, c) -> sawn(rim - b));
            }
         }
         // posts at the head of each flight; every second one still has its lamp
         for (int z = -3; z <= 3; z += 6) {
            int x = edge - high, y = rim - DEPTH[f - 1];
            k.set(x, y, z, sawn(rim - y));
            k.set(x, y + 1, z, Blocks.POLISHED_DEEPSLATE_WALL);
            k.set(x, y + 2, z, Blocks.POLISHED_DEEPSLATE_WALL);
            k.set(x, y + 3, z, (f % 2 == 1) == (z < 0) || f == 5 ? lantern(false, f == 5) : WasteKit.AIR);
            k.keep(x, z);
         }
         // the walk between two flights
         int to = edge - high;
         for (int x = Math.max(-51, f == 1 ? -51 : -(6 - f) * WIDE); x < to + 1; x++) {
            for (int z = -2; z <= 2; z++) {
               if (!near(51, x, z)) {
                  continue;
               }
               int y = k.g(x, z);
               k.set(x, y, z, Math.abs(z) == 2 || k.chance(x, 5, z) < 0.12 ? bed(k, rim, x, y, z) : sawn(rim - y));
               k.set(x, y + 1, z, WasteKit.AIR);
               k.keep(x, z);
            }
         }
      }
   }

   // ---------------------------------------------------------------- headstones

   private static final int RAW = 0, SHAPED = 1, SMOOTH = 2, BLACK = 3;

   private boolean free(int x, int z, int f) {
      if (Math.abs(z) < 5 || this.floor(x, z) != f || !near(47, x, z)) {
         return false;
      }
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            if (this.floor(x + a, z + b) != f) {
               return false;
            }
         }
      }
      return switch (f) {
         case 1 -> !(x > -34 && x < -25 && z > 30) && !(x > 5 && x < 19 && z > 31); // the crane, the shelter
         case 2 -> !(x > 5 && x < 14 && z < -24);
         case 3 -> !(x < -11 && z > 4 && z < 19) && !(x > -3 && x < 8 && z < -17); // the hut, the gallery's mouth
         default -> true;
      };
   }

   /** Rows on every terrace, looking down to the floor. */
   private void stones(WasteKit k, int rim) {
      int kinds = 0;
      for (int f = 1; f <= 4; f++) {
         int y = rim - DEPTH[f] + 1;
         for (int x = -44; x <= 28; x++) {
            for (int z = -40; z <= 40; z++) {
               if (!this.free(x, z, f)) {
                  continue;
               }
               boolean west = x < -(4 - f) * WIDE - 1 && Math.abs(z) < HALF + (4 - f) * SIDE;
               int inner = west ? -x - (4 - f) * WIDE : Math.abs(z) - HALF - (4 - f) * SIDE;
               // rows of the west run north and south, the others east and west; a way is left along the edge
               boolean row = west ? inner == 3 || inner == 6 || inner == 9 : inner == 2 || inner == 5;
               int along = west ? z : x;
               if (!row || Math.floorMod(along + f + inner / 3, 3) != 0 || k.chance(x, 40 + f, z) < (f == 4 ? 0.04 : 0.16)) {
                  continue;
               }
               Direction face = west ? E : z < 0 ? S : N;
               this.stone(k, x, y, z, face, f - 1, k.chance(x, 50, z), k.chance(z, 51, x));
               kinds++;
            }
         }
      }
      if (kinds < 90) {
         throw new IllegalStateException("only " + kinds + " headstones");
      }
   }

   private void stone(WasteKit k, int x, int y, int z, Direction face, int work, double c, double d) {
      Block full = work == RAW ? Blocks.TUFF : work == SHAPED ? Blocks.COBBLED_DEEPSLATE : work == SMOOTH ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_BLACKSTONE;
      Block stair = work == RAW ? Blocks.TUFF_STAIRS : work == SHAPED ? Blocks.COBBLED_DEEPSLATE_STAIRS : work == SMOOTH ? Blocks.POLISHED_DEEPSLATE_STAIRS : Blocks.POLISHED_BLACKSTONE_STAIRS;
      Block slab = work == RAW ? Blocks.TUFF_SLAB : work == SHAPED ? Blocks.COBBLED_DEEPSLATE_SLAB : work == SMOOTH ? Blocks.POLISHED_DEEPSLATE_SLAB : Blocks.POLISHED_BLACKSTONE_SLAB;
      Block wall = work == RAW ? Blocks.TUFF_WALL : work == SHAPED ? Blocks.COBBLED_DEEPSLATE_WALL : work == SMOOTH ? Blocks.POLISHED_DEEPSLATE_WALL : Blocks.POLISHED_BLACKSTONE_WALL;
      Direction side = face.getClockWise();
      int sx = side.getStepX(), sz = side.getStepZ();
      if (work == RAW && c < 0.45) {
         // a block as it came out of the bed, sometimes split
         k.set(x, y, z, bed(k, y + 3, x, y, z));
         k.set(x + sx, y, z + sz, d < 0.5 ? full.defaultBlockState() : WasteKit.stair(stair, side.getOpposite()));
         if (d > 0.35) {
            k.set(x, y + 1, z, d > 0.7 ? full.defaultBlockState() : WasteKit.slab(slab, false));
         }
         return;
      }
      if (work == SHAPED && c < 0.3) {
         // half cut: the head is done, the rest is still in the block
         k.set(x, y, z, Blocks.DEEPSLATE);
         k.set(x + sx, y, z + sz, Blocks.DEEPSLATE);
         k.set(x, y + 1, z, WasteKit.stair(stair, side));
         k.set(x + sx, y + 1, z + sz, d < 0.5 ? Blocks.DEEPSLATE.defaultBlockState() : WasteKit.AIR);
         return;
      }
      if (c > 0.93 && work < BLACK) {
         // fallen on its face
         k.set(x, y, z, WasteKit.slab(slab, false));
         k.set(x + face.getStepX(), y, z + face.getStepZ(), WasteKit.slab(slab, false));
         return;
      }
      if (c < 0.42 || work == BLACK && c < 0.6) {
         // two wide with round shoulders
         k.set(x, y, z, full);
         k.set(x + sx, y, z + sz, full);
         k.set(x, y + 1, z, WasteKit.stair(stair, side));
         k.set(x + sx, y + 1, z + sz, WasteKit.stair(stair, side.getOpposite()));
      } else if (c < 0.62) {
         k.set(x, y, z, full);
         k.set(x, y + 1, z, full);
         k.set(x, y + 2, z, WasteKit.slab(slab, false));
      } else if (c < 0.8) {
         k.set(x, y, z, full);
         k.set(x, y + 1, z, wall);
      } else {
         k.set(x, y, z, WasteKit.stair(stair, face.getOpposite()));
         k.set(x, y + 1, z, WasteKit.AIR);
      }
      if (work >= SMOOTH && d < 0.07) {
         int cx = x + face.getStepX(), cz = z + face.getStepZ();
         k.set(cx, y, cz, candles(1 + (int) (d * 40)));
         k.keep(cx, cz);
      }
   }

   // ---------------------------------------------------------------- the lowest floor

   private void lowest(WasteKit k, int low) {
      // water has gathered where the pumps stopped
      for (int x = 3; x <= 13; x++) {
         for (int z = 3; z <= 11; z++) {
            double e = Math.pow((x - 8) / 5.2, 2) + Math.pow((z - 7) / 3.6, 2);
            boolean pool = e <= 1 && z <= 10;
            if (pool) {
               k.set(x, low - 2, z, Blocks.BLACKSTONE);
               k.set(x, low - 1, z, e < 0.55 ? Blocks.WATER : Blocks.SMOOTH_BASALT);
               k.set(x, low, z, Blocks.WATER);
               k.keep(x, z);
            } else {
               k.set(x, low - 1, z, Blocks.BLACKSTONE);
               k.set(x, low, z, k.chance(x, 9, z) < 0.5 ? Blocks.SMOOTH_BASALT : Blocks.BLACKSTONE);
            }
         }
      }
      // three stones still in their bed, trenches round them, the wedges left in
      for (int i = 0; i < 3; i++) {
         int x0 = 1 + i * 5;
         for (int x = x0; x <= x0 + 4; x++) {
            for (int z = -10; z <= -5; z++) {
               boolean trench = x == x0 || x == x0 + 4 || z == -5 || z == -10;
               k.keep(x, z);
               if (trench) {
                  k.set(x, low - 1, z, Blocks.BLACKSTONE);
                  k.set(x, low, z, z == -5 && x == x0 + 2 || x == x0 + 4 && i == 2 && z == -7 ? Blocks.IRON_BARS.defaultBlockState() : WasteKit.AIR);
                  k.set(x, low + 1, z, WasteKit.AIR);
               } else {
                  k.set(x, low, z, Blocks.POLISHED_BLACKSTONE);
                  k.set(x, low + 1, z, i == 0 || i == 1 && z < -7 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : i == 1 ? WasteKit.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, N) : WasteKit.AIR);
               }
            }
         }
         k.set(x0 + 2, low, -5, Blocks.BLACKSTONE);
      }
      // the way to the stone
      for (int x = 0; x <= 17; x++) {
         for (int z = -2; z <= 2; z++) {
            k.set(x, low, z, Math.abs(z) == 2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : k.chance(x, 6, z) < 0.12 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE);
            k.set(x, low + 1, z, WasteKit.AIR);
            k.keep(x, z);
         }
      }
   }

   /**
    * The king's stone. Its front is the plane x = 23, z from -3 to 3; the middle column stands on the plinth (its first block is low + 2) and is
    * smooth from there to the crown, with nothing on it. The cell before it, x = 22, stays free, and so does the bed of earth at its foot.
    */
   private void king(WasteKit k, int low) {
      // the court, a step up, and the hole in the face behind it
      for (int x = 18; x <= 30; x++) {
         for (int z = -9; z <= 9; z++) {
            k.keep(x, z);
            boolean edge = x == 18 || Math.abs(z) == 9;
            k.set(x, low, z, edge ? Blocks.POLISHED_BLACKSTONE_BRICKS : (x + z & 1) == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_DEEPSLATE);
            k.set(x, low + 1, z, WasteKit.AIR);
         }
      }
      for (int x = FACE; x <= FACE + 2; x++) {
         for (int z = -KING_HALF - 1; z <= KING_HALF + 1; z++) {
            for (int y = low + 1; y <= low + 16; y++) {
               boolean in = this.outline(z, y - low - 2, KING_HALF + 1);
               if (in && x < FACE + 2) {
                  k.set(x, y, z, WasteKit.AIR);
               } else if (in) {
                  k.set(x, y, z, Math.floorMod(y - low, 4) == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_BASALT);
               }
            }
            k.set(x, low, z, Blocks.POLISHED_BLACKSTONE);
         }
      }
      // plinth
      for (int x = KING_X - 1; x <= KING_X + 3; x++) {
         for (int z = -KING_HALF - 2; z <= KING_HALF + 2; z++) {
            boolean ends = Math.abs(z) == KING_HALF + 2, front = x == KING_X - 1, back = x == KING_X + 3;
            k.set(x, low + 1, z, front ? WasteKit.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, E) : back ? WasteKit.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, W)
                  : ends ? WasteKit.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, z < 0 ? S : N) : Blocks.POLISHED_DEEPSLATE.defaultBlockState());
         }
      }
      // the stone, two deep, a frame round its face, a crown cut into its head and gilded
      for (int z = -KING_HALF; z <= KING_HALF; z++) {
         for (int y = 0; y <= KING_HIGH; y++) {
            if (!this.outline(z, y, KING_HALF)) {
               continue;
            }
            int m = Math.abs(z), at = low + 2 + y;
            boolean rim = m == KING_HALF || y == 0 || !this.outline(z, y + 1, KING_HALF) || !this.outline(z + 1, y, KING_HALF) || !this.outline(z - 1, y, KING_HALF);
            boolean crown = y == 8 && m <= 2 || y == 9 && (m == 0 || m == 2) || y == 10 && m == 0;
            BlockState s = (crown ? Blocks.GILDED_BLACKSTONE : rim ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
            if (y == KING_HIGH || y == KING_HIGH - 1 && m == 2 || y == KING_HIGH - 2 && m == 3) {
               s = m == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState() : WasteKit.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, z < 0 ? S : N);
            }
            k.set(KING_X, at, z, s);
            k.set(KING_X + 1, at, z, crown ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : s);
         }
      }
      // a bed of earth at its foot, a kerb round it, the way left open to the middle
      for (int x = 19; x <= 21; x++) {
         for (int m = 1; m <= 4; m++) {
            for (int side = -1; side <= 1; side += 2) {
               boolean kerb = m == 4;
               k.set(x, low, m * side, kerb ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.ROOTED_DIRT);
               k.set(x, low - 1, m * side, Blocks.ROOTED_DIRT);
            }
         }
         k.set(x, low, 0, Blocks.POLISHED_BLACKSTONE);
      }
      // four lamps
      for (int z = -7; z <= 7; z += 14) {
         for (int x = 20; x <= 27; x += 7) {
            k.set(x, low + 1, z, Blocks.POLISHED_BLACKSTONE_WALL);
            k.set(x, low + 2, z, Blocks.POLISHED_BLACKSTONE_WALL);
            k.set(x, low + 3, z, lantern(false, x > 20));
         }
      }
      // two on brackets in the face, so that the stone stands black against it at night, and candles somebody keeps lit
      for (int side = -1; side <= 1; side += 2) {
         k.set(FACE - 1, low + 10, side * 6, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X));
         k.set(FACE - 1, low + 9, side * 6, lantern(true, false));
         k.set(FACE - 1, low + 5, side * 5, lantern(true, false));
         k.set(FACE - 1, low + 6, side * 5, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X));
         k.set(19, low + 1, side * 4, candles(side > 0 ? 2 : 4));
         k.set(21, low + 1, side * 4, candles(side > 0 ? 3 : 1));
      }
      for (int z = -4; z <= 4; z += 8) {
         k.set(KING_X, low + 2, z, candles(3 + (z > 0 ? 1 : 0)));
      }
      // the derrick that set it down, its rope let go
      this.crane(k, 24, low, -10, 24, 0, 21, 4);
   }

   /** Straight sides, a head in steps: whether a spot is within a stone `half` wide to each side. y counts from its foot. */
   private boolean outline(int z, int y, int half) {
      int m = Math.abs(z), top = KING_HIGH + half - KING_HALF;
      return y >= 0 && m <= half && y <= (m <= half - 2 ? top : m == half - 1 ? top - 1 : top - 2);
   }

   // ---------------------------------------------------------------- works

   /** A derrick: a mast with its foot in stone, a boom to (tx, tz), chains, and a stone on the hook `drop` under its tip (none if there is no room). */
   private void crane(WasteKit k, int x, int g, int z, int tx, int tz, int high, int drop) {
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            k.set(x + a, g + 1, z + b, a == 0 && b == 0 ? Blocks.SPRUCE_LOG : Blocks.COBBLED_DEEPSLATE);
            k.keep(x + a, z + b);
         }
      }
      k.beam(x, g + 1, z, x, g + high, z, Blocks.SPRUCE_LOG);
      int tip = g + high - 1, n = Math.max(Math.abs(tx - x), Math.abs(tz - z));
      // the boom rises from a third of the mast; every piece touches the last
      int px = x, py = g + (drop < 6 ? high * 3 / 4 : high / 3), pz = z;
      int ax = Math.abs(tx - x), ay = tip - py, az = Math.abs(tz - z), all = ax + ay + az, ix = 0, iy = 0, iz = 0;
      for (int i = 1; i <= all; i++) {
         double t = (double) i / all, ex = ax * t - ix, ey = ay * t - iy, ez = az * t - iz;
         Direction.Axis axis;
         if (ex >= ey && ex >= ez) {
            ix++;
            axis = X;
         } else if (ez >= ey) {
            iz++;
            axis = Z;
         } else {
            iy++;
            axis = Y;
         }
         k.set(px + (int) Math.signum(tx - x) * ix, py + iy, pz + (int) Math.signum(tz - z) * iz, WasteKit.log(Blocks.SPRUCE_LOG, axis));
      }
      // the stay from the mast's head to the boom's tip
      for (int i = 1; i < n; i++) {
         int cx = (int) Math.round(x + (tx - x) * (double) i / n), cz = (int) Math.round(z + (tz - z) * (double) i / n);
         if (!k.solid(cx, g + high, cz)) {
            k.set(cx, g + high, cz, WasteKit.log(Blocks.CHAIN, Math.abs(tx - x) >= Math.abs(tz - z) ? X : Z));
         }
      }
      k.set(tx, g + high, tz, Blocks.SPRUCE_FENCE);
      k.set(x, g + high + 1, z, Blocks.SPRUCE_FENCE);
      for (int i = 1; i <= drop; i++) {
         k.set(tx, tip - i, tz, Blocks.CHAIN);
      }
      if (drop >= 6) {
         // two by one, a headstone's worth
         for (int a = 0; a <= 1; a++) {
            k.set(tx + a, tip - drop - 1, tz, Blocks.POLISHED_DEEPSLATE);
            k.set(tx + a, tip - drop - 2, tz, Blocks.DEEPSLATE);
         }
      }
      // the winch at its foot
      Direction away = Math.abs(tx - x) >= Math.abs(tz - z) ? tx > x ? W : E : tz > z ? N : S;
      int wx = x + 2 * away.getStepX(), wz = z + 2 * away.getStepZ();
      if (near(this.reach - 2, wx, wz) && !k.solid(wx, g + 1, wz)) {
         k.set(wx, g + 1, wz, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, away.getAxis() == X ? Z : X));
         k.set(x + away.getStepX(), g + 2, z + away.getStepZ(), Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, away.getAxis()));
         k.keep(wx, wz);
      }
   }

   /** Into the northern wall of the third terrace: the bed the best stone came from, pillars of it left standing. */
   private void gallery(WasteKit k, int g) {
      for (int x = -8; x <= 13; x++) {
         for (int z = -44; z <= -25; z++) {
            boolean mouth = x >= 0 && x <= 4 && z >= -28, hall = x > -8 && x < 13 && z > -44 && z < -28;
            if (!mouth && !hall && !(x >= -8 && z <= -28)) {
               continue;
            }
            int high = mouth ? 3 : z < -33 ? 6 : 3;
            boolean pillar = hall && (Math.floorMod(x + 3, 8) < 2) && (z == -33 || z == -34 || z == -39 || z == -40);
            if (!mouth && !hall || pillar) {
               for (int y = g; y <= g + 7 && y < k.g(x, z); y++) {
                  if (k.p.get(x, y, z) == null) {
                     k.set(x, y, z, y == g + 1 || y == g + 4 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE);
                  }
               }
               continue;
            }
            k.set(x, g, z, k.chance(x, 4, z) < 0.6 ? Blocks.POLISHED_DEEPSLATE : k.chance(x, 7, z) < 0.5 ? Blocks.COBBLED_DEEPSLATE : Blocks.GRAVEL);
            k.clear(x, z, g + 1, g + high);
            if (z < -25) {
               k.set(x, g + high + 1, z, Math.floorMod(x, 4) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE);
            }
            k.keep(x, z);
         }
      }
      // the mouth is timbered
      for (int x = -1; x <= 5; x++) {
         k.set(x, g + 4, -25, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X));
      }
      for (int y = g + 1; y <= g + 3; y++) {
         k.set(-1, y, -25, Blocks.SPRUCE_LOG);
         k.set(5, y, -25, Blocks.SPRUCE_LOG);
      }
      k.set(2, g + 3, -26, lantern(true, false));
      for (int[] at : new int[][] {{-3, -36}, {9, -36}, {2, -42}}) {
         k.set(at[0], g + 6, at[1], Blocks.CHAIN);
         k.set(at[0], g + 5, at[1], Blocks.CHAIN);
         k.set(at[0], g + 4, at[1], lantern(true, at[1] == -42));
      }
      // stones begun along the walls, and the find at the end behind a finished one
      for (int x = -6; x <= 11; x += 3) {
         if (x > 0 && x < 5) {
            continue;
         }
         this.stone(k, x, g + 1, -42, S, x < 0 ? SHAPED : SMOOTH, k.chance(x, 60, 1) * 0.6, 0.9);
      }
      for (int x = 1; x <= 3; x++) {
         k.set(x, g + 1, -41, Blocks.POLISHED_DEEPSLATE);
         k.set(x, g + 2, -41, x == 2 ? Blocks.CHISELED_DEEPSLATE.defaultBlockState() : WasteKit.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, x < 2 ? E : W));
      }
      k.chest(2, g + 1, -43, E, "vault");
      k.set(-7, g + 1, -30, Blocks.STONECUTTER);
      k.set(-7, g + 1, -31, Blocks.BARREL);
      k.set(12, g + 1, -30, Blocks.COBBLED_DEEPSLATE);
      k.set(12, g + 1, -31, Blocks.COBBLED_DEEPSLATE);
      k.set(12, g + 2, -31, WasteKit.slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
   }

   /** The foreman's hut on the third terrace, against the western wall; its window looks down on the king's stone. */
   private void hut(WasteKit k, int g) {
      int x0 = -21, x1 = -15, z0 = 8, z1 = 15;
      WasteKit.Stuff wall = k.worn(Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.TUFF);
      for (int x = x0 - 1; x <= x1 + 2; x++) {
         for (int z = z0 - 1; z <= z1 + 1; z++) {
            k.keep(x, z);
            k.set(x, g, z, x >= x0 && x <= x1 && z >= z0 && z <= z1 ? Blocks.SPRUCE_PLANKS : Blocks.POLISHED_DEEPSLATE);
            k.clear(x, z, g + 1, g + 4);
         }
      }
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean ex = x == x0 || x == x1, ez = z == z0 || z == z1;
            for (int y = g + 1; y <= g + 3; y++) {
               if (ex && ez) {
                  k.set(x, y, z, Blocks.SPRUCE_LOG);
               } else if (ex || ez) {
                  k.set(x, y, z, y == g + 3 ? WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, ex ? Z : X) : wall.at(x, y, z));
               }
            }
         }
      }
      // a roof of one slope, from the rock down to the front, over a porch
      for (int z = z0 - 1; z <= z1 + 1; z++) {
         for (int x = x0; x <= x1 + 2; x++) {
            int down = x - x0, y = g + 7 - (down + 1) / 2;
            k.set(x, y, z, WasteKit.slab(k.chance(x, 8, z) < 0.2 ? Blocks.SPRUCE_SLAB : Blocks.DARK_OAK_SLAB, down % 2 == 1));
            if (z == z0 || z == z1) {
               for (int f = g + 4; f < y && x <= x1; f++) {
                  k.set(x, f, z, Blocks.SPRUCE_PLANKS);
               }
            }
            if ((x == x0 || x == x1) && z >= z0 && z <= z1) {
               for (int f = g + 4; f < y; f++) {
                  k.set(x, f, z, Blocks.SPRUCE_PLANKS);
               }
            }
         }
      }
      for (int z = z0 - 1; z <= z1 + 1; z += z1 - z0 + 2) {
         for (int y = g + 1; y < g + 3; y++) {
            k.set(x1 + 2, y, z, Blocks.SPRUCE_FENCE);
         }
      }
      // door and window to the east
      for (int y = g + 1; y <= g + 2; y++) {
         k.set(x1, y, 10, WasteKit.AIR);
      }
      for (int z = 12; z <= 13; z++) {
         k.set(x1, g + 2, z, Blocks.GLASS_PANE);
      }
      // inside: the desk of the bills by the window, his bed, his stove, samples on a shelf
      k.set(-17, g + 1, 13, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, N));
      k.set(-17, g + 4, 11, Blocks.CHAIN);
      k.set(-17, g + 3, 11, lantern(true, false));
      k.set(-20, g + 1, 9, Blocks.BROWN_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, W).setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
      k.set(-19, g + 1, 9, Blocks.BROWN_BED.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, W).setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
      k.set(-20, g + 1, 11, Blocks.BLAST_FURNACE.defaultBlockState().setValue(net.minecraft.world.level.block.BlastFurnaceBlock.FACING, E));
      for (int y = g + 2; y <= g + 8; y++) {
         k.set(-20, y, 11, Blocks.COBBLED_DEEPSLATE_WALL);
      }
      k.chest(-20, g + 1, 13, E, "ruin");
      k.set(-19, g + 1, 14, Blocks.POLISHED_TUFF);
      k.set(-18, g + 1, 14, Blocks.POLISHED_DEEPSLATE);
      k.set(-17, g + 1, 14, Blocks.POLISHED_BLACKSTONE);
      k.set(-19, g + 2, 14, candles(2));
      k.set(-17, g + 2, 14, Blocks.POLISHED_BLACKSTONE_BUTTON.defaultBlockState().setValue(net.minecraft.world.level.block.ButtonBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
      k.set(x1 + 1, g + 1, 14, Blocks.GRINDSTONE.defaultBlockState().setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
      
   }

   /** The cutters' open shed on the highest terrace in the south. */
   private void shelter(WasteKit k, int g) {
      for (int x = 7; x <= 17; x++) {
         for (int z = 33; z <= 38; z++) {
            if (this.floor(x, z) != 1) {
               continue;
            }
            k.keep(x, z);
            boolean post = (x == 7 || x == 12 || x == 17) && (z == 33 || z == 38);
            for (int y = g + 1; y <= g + 3; y++) {
               k.set(x, y, z, post ? Blocks.SPRUCE_LOG.defaultBlockState() : WasteKit.AIR);
            }
            boolean hole = x > 13 && x < 17 && z < 36;
            k.set(x, g + 4, z, hole ? WasteKit.AIR : z == 33 || z == 38 ? WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, X) : WasteKit.slab(k.chance(x, 8, z) < 0.25 ? Blocks.SPRUCE_SLAB : Blocks.DARK_OAK_SLAB, true));
         }
      }
      k.chest(16, g + 1, 37, N, "ruin");
      k.set(14, g + 1, 37, Blocks.STONECUTTER);
      k.set(10, g + 1, 36, Blocks.POLISHED_TUFF);
      k.set(9, g + 1, 36, Blocks.TUFF);
      k.set(10, g + 2, 36, WasteKit.slab(Blocks.POLISHED_TUFF_SLAB, false));
      k.set(8, g + 1, 37, Blocks.BARREL);
      k.set(12, g + 3, 35, lantern(true, false));
   }

   /** Sledges on their rollers, stopped where the last rope was dropped. */
   private void sledges(WasteKit k, int rim) {
      this.sledge(k, -48, rim, 7, X, Blocks.POLISHED_TUFF);
      this.sledge(k, -37, rim - 5, -8, Z, Blocks.TUFF);
      this.sledge(k, 14, rim - 20, 15, X, Blocks.POLISHED_BLACKSTONE);
   }

   private void sledge(WasteKit k, int x, int ignored, int z, Direction.Axis along, Block load) {
      for (int a = -1; a <= 2; a++) {
         for (int b = 0; b <= 1; b++) {
            int px = along == X ? x + a : x + b, pz = along == X ? z + b : z + a, g = k.g(px, pz);
            if (!near(this.reach - 1, px, pz)) {
               continue;
            }
            k.keep(px, pz);
            k.set(px, g + 1, pz, WasteKit.log(Blocks.STRIPPED_SPRUCE_LOG, a == -1 || a == 2 ? along == X ? Z : X : along));
            k.set(px, g + 2, pz, a == 0 || a == 1 ? load.defaultBlockState() : WasteKit.AIR);
         }
      }
   }
}
