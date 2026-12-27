package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * What stands of the Choir Steps ({@link ValeSiteChoirSteps}). The land here rises to the east, towards the road: so the twelve
 * rows lie on that side, in a bank of earth of their own, and look west and down on the stage. From the road one sees a green
 * bank with a row of pale columns on it and goes in by a passage under them. Six rows, a walk round, six more, a walk with columns.
 * Two old ways in lie between the ends of the rows and the wings, from the north and from the south.
 *
 * <p>Heights are counted from the ground at the middle. The land is not moved: footings go down to it, the bank lies on it.
 */
final class ChoirBuild {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   private static final Direction.Axis X = Direction.Axis.X, Y = Direction.Axis.Y;
   /** dx, blocks over the ground at the middle, dz. The reader stands north of it and looks along the seven stands. */
   static final int[] LECTERN = {-24, 2, -9};
   /** The rows are drawn round this point; the first begins 8 from it, the walk between them 20, the upper ones 23, the columns' walk 35. */
   static final int CX = -14;
   private static final double FIRST = 8, WALK = 20, UPPER = 23, COLUMNS = 35, EDGE = 38;
   /** How far round the upper rows go to either side, in degrees. */
   private static final double WIDE = 58;
   /** The floor before the stage, the stage, the walk between the rows, the columns' walk; below the stage; the tower's upper floors. */
   static final int PIT = -2, STAGE = 1, MID = 4, TOP = 10, LOW = -8, SECOND = 7, ROOF = 13;
   /** Where the four voices stand, the block under their feet, and the way they look: high in the north-west, on the columns' walk, on the walk between the rows, below. */
   static final int[][] VOICES = {{-27, ROOF, -19}, {9, TOP, -26}, {-6, MID, 20}, {-25, LOW, 19}};

   private final WasteKit k;
   private final int y0;
   private final WasteKit.Stuff body, pale, rough, paving, earth;

   ChoirBuild(WasteKit k) {
      this.k = k;
      this.y0 = k.y0;
      this.body = k.worn(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS);
      this.pale = k.worn(Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.CALCITE, Blocks.DIORITE, Blocks.MOSSY_STONE_BRICKS);
      this.rough = k.worn(Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE);
      this.paving = k.worn(Blocks.SMOOTH_STONE, Blocks.POLISHED_DIORITE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.MOSS_BLOCK);
      this.earth = WasteKit.of(Blocks.DIRT);
   }

   void all() {
      this.rows();
      this.ways();
      this.stage();
      this.backWall();
      this.tower();
      this.southWing();
      this.below();
      this.passage();
      this.columns();
      this.shell(VOICES[0], S);
      this.shell(VOICES[1], S);
      this.shell(VOICES[2], N);
      this.shell(VOICES[3], N);
      this.stands();
      this.chests();
      this.green();
      this.lights();
      this.guards();
   }

   /** Somebody still lights candles here: along the stage's edge, by the middle stair, and at each voice's stone. */
   private void lights() {
      for (int[] at : new int[][] {{-21, STAGE + 1, -11, 2}, {-21, STAGE + 1, -4, 3}, {-21, STAGE + 1, 4, 2}, {-21, STAGE + 1, 11, 3}, {7, MID + 1, -3, 3}, {7, MID + 1, 3, 2}}) {
         if (this.is(at[0], at[1] - 1, at[2]) != null && this.solid(at[0], at[1] - 1, at[2])) {
            this.set(at[0], at[1], at[2], candles(Blocks.CANDLE, at[3], true));
         }
      }
   }

   // ---- small helpers, heights from the middle's ground

   private void set(int x, int h, int z, BlockState s) {
      this.k.set(x, this.y0 + h, z, s);
   }

   private void set(int x, int h, int z, Block b) {
      this.k.set(x, this.y0 + h, z, b);
   }

   private void set(int x, int h, int z, WasteKit.Stuff s) {
      this.k.set(x, this.y0 + h, z, s);
   }

   private void air(int x, int z, int from, int to) {
      this.k.clear(x, z, this.y0 + from, this.y0 + to);
   }

   /** The land's height, from the middle's. */
   private int g(int x, int z) {
      return this.k.g(x, z) - this.y0;
   }

   private boolean solid(int x, int h, int z) {
      return this.k.solid(x, this.y0 + h, z);
   }

   private BlockState is(int x, int h, int z) {
      return this.k.p.get(x, this.y0 + h, z);
   }

   private static boolean in(double x, double z) {
      return Math.hypot(x, z) <= 39.6;
   }

   /** Something from under the land up to here, and air over it. */
   private void column(int x, int z, int top, WasteKit.Stuff inside, BlockState face) {
      this.k.foot(x, z, this.y0 + top - 1, inside);
      this.set(x, top, z, face);
      this.air(x, z, top + 1, Math.max(top, this.g(x, z)) + 3);
   }

   /** A pillar's stone: pale, a little greener towards its foot. */
   private BlockState shaft(int x, int h, int z) {
      double u = this.k.chance(x, h, z), low = this.k.noise(x + h, z, 3, 2);
      return (u < 0.62 ? Blocks.CALCITE : u < 0.84 ? Blocks.POLISHED_DIORITE : low > 0.2 ? Blocks.MOSSY_STONE_BRICKS : Blocks.DIORITE).defaultBlockState();
   }

   private static BlockState leaves(Block b) {
      return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
   }

   private static BlockState candles(Block b, int n, boolean lit) {
      return b.defaultBlockState().setValue(CandleBlock.CANDLES, n).setValue(CandleBlock.LIT, lit);
   }

   private static BlockState chain(Direction.Axis axis) {
      return Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, axis);
   }

   private static BlockState hanging() {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   private void vine(int x, int top, int z, Direction on, int most) {
      for (int h = top; h > top - most && !this.solid(x, h, z) && this.solid(x + on.getStepX(), h, z + on.getStepZ()); h--) {
         this.set(x, h, z, Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(on), true));
      }
   }

   // ---- the rows

   private static double off(double x, double z) {
      return Math.hypot(x - CX, z);
   }

   /** Degrees from due east, south above 0. */
   private static double round(double x, double z) {
      return Math.toDegrees(Math.atan2(z, x - CX));
   }

   /** The top of the row (or walk) so far from the point they are drawn round. */
   private static int row(double r) {
      return r < WALK ? PIT + 1 + (int)((r - FIRST) / 2) : r < UPPER ? MID : r < COLUMNS ? MID + 1 + (int)((r - UPPER) / 2) : TOP;
   }

   /** Whether the front of a row runs here, where one sits. */
   private static boolean front(double r) {
      double in = r < WALK ? (r - FIRST) % 2 : r < UPPER ? 1.5 : r < COLUMNS ? (r - UPPER) % 2 : 1.5;
      return in < 1;
   }

   private static Direction outward(double x, double z) {
      return Math.abs(x - CX) >= Math.abs(z) ? E : z > 0 ? S : N;
   }

   /** The stairs between the rows: how many blocks beside the middle of one. */
   private static double aisle(double x, double z, double r) {
      double best = 99;
      for (double a : r < WALK ? new double[] {-45, 0, 45} : new double[] {-52, -27, 27, 52}) {
         best = Math.min(best, Math.abs(r * Math.sin(Math.toRadians(round(x, z) - a))));
      }
      return best;
   }

   /** Where the upper rows in the south-east have slid: 0 to 1. */
   private double slid(double x, double z) {
      double a = round(x, z), r = off(x, z);
      return r < UPPER ? 0 : Terrain.clamp(1.5 - Math.abs(a - 39) / 7.5 + 0.35 * this.k.noise(x, z, 4, 3)) * Terrain.smooth(24, 28, r);
   }

   /** The bank's height round the rows, where they do not reach themselves. */
   private double bank(int x, int z) {
      int g = this.g(x, z);
      double u = x - CX, r = off(x, z), a = round(x, z), best = g;
      double aa = Math.max(-WIDE, Math.min(WIDE, a)), ra = Math.max(UPPER, Math.min(EDGE, r)), rb = Math.min(UPPER, r);
      double[][] from = {{CX + ra * Math.cos(Math.toRadians(aa)), ra * Math.sin(Math.toRadians(aa)), row(ra)}, {CX + rb * Math.cos(Math.toRadians(a)), rb * Math.sin(Math.toRadians(a)), MID}};
      for (int i = 0; i < 2; i++) {
         double[] p = from[i];
         double d = Math.hypot(x - p[0], z - p[1]), room = Math.max(6.4, Math.min(15, 39.8 - Math.hypot(p[0], p[1])));
         if (d < room && u >= 0) {
            double t = d / room;
            best = Math.max(best, p[2] - (p[2] - g) * (0.55 * t + 0.45 * Terrain.smooth(0, 1, t)) + (d > 1.5 && t < 0.9 ? 0.5 * this.k.noise(x, z, 4.5, 4) : 0));
         }
      }
      return best;
   }

   private void rows() {
      for (int x = CX; x <= 40; x++) {
         for (int z = -40; z <= 40; z++) {
            if (!in(x, z)) {
               continue;
            }
            double r = off(x, z), a = Math.abs(round(x, z));
            if (r < FIRST) {
               continue;
            }
            if (r < UPPER || r < EDGE && a <= WIDE) {
               this.seat(x, z, r);
            } else {
               int top = (int)Math.round(this.bank(x, z)), g = this.g(x, z);
               if (top > g) {
                  int drop = 0;
                  for (Direction d : Direction.Plane.HORIZONTAL) {
                     drop = Math.max(drop, top - (int)Math.round(this.bank(x + d.getStepX(), z + d.getStepZ())));
                  }
                  this.column(x, z, top, this.earth, (drop > 0 && this.k.chance(x, 33, z) < 0.8 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).defaultBlockState());
                  for (int h = top - 1; h > top - drop; h--) {
                     this.set(x, h, z, Blocks.MOSS_BLOCK);
                  }
               }
            }
         }
      }
      // walls where the upper rows end, stepping down with them, and along the two old ways in
      for (int side = -1; side <= 1; side += 2) {
         for (double r = UPPER; r < EDGE; r += 0.4) {
            double a = Math.toRadians(side * (WIDE + 0.9));
            int x = (int)Math.round(CX + r * Math.cos(a)), z = (int)Math.round(r * Math.sin(a));
            int top = row(r) + 1;
            this.k.foot(x, z, this.y0 + top, this.pale);
            this.air(x, z, top + 1, top + 3);
         }
         for (int d = 8; d < 33; d++) {
            int z = side * d, x = CX - 1;
            int top = d < UPPER ? row(Math.max(FIRST, d)) + 1 : (int)Math.round(this.bank(CX, z)) + 1;
            if (d >= UPPER && top <= this.g(x, z) + 1) {
               break;
            }
            this.k.foot(x, z, this.y0 + top, d % 5 == 3 ? WasteKit.of(Blocks.CALCITE) : this.body);
            this.air(x, z, top + 1, Math.max(top, this.g(x, z)) + 3);
            if (this.k.chance(x, 3, z) < 0.6) {
               this.set(x, top + 1, z, this.k.chance(x, 4, z) < 0.4 ? Blocks.MOSS_CARPET.defaultBlockState() : WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
            }
         }
      }
   }

   private void seat(int x, int z, double r) {
      int top = row(r);
      double slid = this.slid(x, z), wild = this.k.noise(x, z, 6, 5), u = this.k.chance(x, 6, z), stair = aisle(x, z, r);
      // one long stone after another along the curve, so that the rows read as rows from above too
      double stone5 = Math.toRadians(round(x, z)) * r / 5 + 0.37 * top;
      double laid = u < 0.12 ? this.k.chance(x, 7, z) : this.k.chance((int)Math.floor(stone5), 6, 100 + top);
      Direction out = outward(x, z);
      if (slid > 0.15) {
         // earth and broken seats, lying as they came to rest
         int down = (int)Math.round(slid * (1.3 + 0.8 * this.k.noise(x, z, 3, 7)));
         boolean stone = this.k.noise(x, z, 2.2, 8) > 0.25;
         this.column(x, z, top - down, this.earth, stone ? this.rough.at(x, top, z) : (u < 0.3 ? Blocks.COARSE_DIRT : u < 0.5 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).defaultBlockState());
         if (stone && u > 0.72) {
            this.set(x, top - down + 1, z, u > 0.86 ? WasteKit.stair(Blocks.DIORITE_STAIRS, out) : WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
         }
         return;
      }
      if (r >= COLUMNS || r >= WALK && r < UPPER) {
         // the two walks: paved, the grass coming in from the sides
         this.column(x, z, top, this.earth, wild + 0.25 * (u - 0.5) > 0.3 ? (wild > 0.42 ? Blocks.GRASS_BLOCK : Blocks.MOSS_BLOCK).defaultBlockState() : this.paving.at(x, this.y0 + top, z));
         return;
      }
      if (stair < 1.25) {
         if (front(r)) {
            this.column(x, z, top - 1, this.earth, Blocks.STONE_BRICKS.defaultBlockState());
            this.set(x, top, z, WasteKit.slab(u < 0.25 ? Blocks.MOSSY_STONE_BRICK_SLAB : Blocks.SMOOTH_STONE_SLAB, false));
         } else {
            this.column(x, z, top, this.earth, this.paving.at(x, this.y0 + top, z));
         }
         return;
      }
      if (!front(r)) {
         this.column(x, z, top, this.earth, (u < 0.12 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).defaultBlockState());
         return;
      }
      // a seat: a pale edge standing a little over the row below it
      double worn = wild + 0.4 * (laid - 0.5);
      if (worn > 0.62) {
         this.column(x, z, top, this.earth, Blocks.MOSS_BLOCK.defaultBlockState());
      } else {
         Block edge = worn > 0.34 ? Blocks.MOSSY_STONE_BRICK_STAIRS : worn > 0.2 ? Blocks.ANDESITE_STAIRS : laid < 0.1 ? Blocks.SMOOTH_QUARTZ_STAIRS : laid < 0.7 ? Blocks.POLISHED_DIORITE_STAIRS : Blocks.DIORITE_STAIRS;
         this.column(x, z, top, this.earth, WasteKit.under(edge, out));
      }
   }

   // ---- the floor before the stage and the ways to it

   /** The old ways in: how high the ground of the lane lies so far from the middle line; half a step where `half` is asked. */
   private int lane(int x, int z) {
      return Math.min(this.g(x, z), PIT + (int)Math.ceil(Math.max(0, Math.abs(z) - 13) / 3.0));
   }

   private void ways() {
      for (int x = -20; x <= CX + 8; x++) {
         for (int z = -39; z <= 39; z++) {
            double r = off(x, z);
            if (!in(x, z) || x >= CX && r >= FIRST || x == CX - 1 && Math.abs(z) >= 8) {
               continue;
            }
            double u = this.k.chance(x, 9, z), wild = this.k.noise(x, z, 5, 10);
            if (Math.abs(z) <= 13) {
               // rings in the paving, and one long line of pale stone from the stage to the first row
               boolean ring = Math.abs(r - 6.9) < 0.55 || Math.abs(r - 3.2) < 0.5;
               BlockState face = ring ? (u < 0.8 ? Blocks.CALCITE : Blocks.MOSS_BLOCK).defaultBlockState() : wild > 0.35 ? (u < 0.5 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).defaultBlockState()
                     : u < 0.6 ? Blocks.STONE_BRICKS.defaultBlockState() : this.paving.at(x, this.y0 + PIT, z);
               this.column(x, z, PIT, this.earth, face);
               continue;
            }
            int top = this.lane(x, z), before = this.lane(x, z - Integer.signum(z));
            boolean old = Math.abs(z) > 27;
            if (old && (x == -20 || x == -16 || wild > 0.05)) {
               continue; // out here the grass has it back
            }
            BlockState face = wild > 0.25 ? (u < 0.5 ? Blocks.GRASS_BLOCK : Blocks.MOSS_BLOCK).defaultBlockState() : this.paving.at(x, this.y0 + top, z);
            if (top > before) {
               this.column(x, z, top - 1, this.earth, Blocks.STONE_BRICKS.defaultBlockState());
               this.set(x, top, z, WasteKit.slab(u < 0.4 ? Blocks.MOSSY_STONE_BRICK_SLAB : Blocks.SMOOTH_STONE_SLAB, false));
            } else {
               this.column(x, z, top, this.earth, face);
            }
         }
      }
      // two posts at the outer end of each
      for (int side = -1; side <= 1; side += 2) {
         for (int x = -21; x <= -15; x += 6) {
            int z = side * 31, g = this.g(x, z), high = x == -21 == side < 0 ? 4 : 2;
            this.k.foot(x, z, this.y0 + g + 1, WasteKit.of(Blocks.CALCITE));
            for (int h = 2; h <= high; h++) {
               this.set(x, g + h, z, this.shaft(x, g + h, z));
            }
            this.set(x, g + high + 1, z, high == 4 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : Blocks.MOSS_CARPET.defaultBlockState());
         }
      }
      // where he stands to beat time: a low round stone
      this.set(-10, PIT, 0, Blocks.CHISELED_QUARTZ_BLOCK);
      for (Direction d : Direction.Plane.HORIZONTAL) {
         this.set(-10 + d.getStepX(), PIT, d.getStepZ(), Blocks.POLISHED_DIORITE);
      }
   }

   // ---- the stage

   private void stage() {
      for (int x = -32; x <= -21; x++) {
         for (int z = -13; z <= 13; z++) {
            double u = this.k.chance(x, 12, z), wild = this.k.noise(x, z, 4, 13);
            this.k.foot(x, z, this.y0 + STAGE - 1, this.rough);
            this.air(x, z, STAGE + 1, STAGE + 4);
            boolean border = x >= -22 || Math.abs(z) >= 13;
            // long flags laid across, not a chequer
            double flag = this.k.chance(Math.floorDiv(x, 2), 11, Math.floorDiv(z + (Math.floorDiv(x, 2) & 1), 3));
            Block b = border ? u < 0.18 ? Blocks.MOSSY_STONE_BRICKS : u < 0.55 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE : wild > 0.4 ? u < 0.6 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK
                  : flag < 0.4 ? Blocks.POLISHED_ANDESITE : flag < 0.7 ? Blocks.SMOOTH_STONE : flag < 0.85 ? Blocks.STONE_BRICKS : Blocks.POLISHED_DIORITE;
            this.set(x, STAGE, z, b);
         }
      }
      // its front: panels between pilasters, and a lip
      for (int z = -13; z <= 13; z++) {
         boolean post = Math.floorMod(z, 4) == 0;
         for (int h = PIT - 1; h < STAGE; h++) {
            this.set(-21, h, z, post ? this.shaft(-21, h, z) : h == PIT + 1 ? this.pale.at(-21, this.y0 + h, z) : h == PIT + 2 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
         }
         if (Math.abs(z) < 10 && this.k.noise(0, z, 3, 14) < 0.5) {
            this.set(-20, STAGE, z, WasteKit.under(post ? Blocks.SMOOTH_QUARTZ_STAIRS : Blocks.POLISHED_DIORITE_STAIRS, W));
         }
      }
      // up to it at both ends
      for (int side = -1; side <= 1; side += 2) {
         for (int z = 10; z <= 12; z++) {
            for (int i = 0; i < 3; i++) {
               int x = -18 - i, h = PIT + 1 + i;
               for (int y = PIT; y < h; y++) {
                  this.set(x, y, side * z, Blocks.STONE_BRICKS);
               }
               this.set(x, h, side * z, WasteKit.stair(this.k.chance(x, h, side * z) < 0.25 ? Blocks.MOSSY_STONE_BRICK_STAIRS : Blocks.POLISHED_DIORITE_STAIRS, W));
               this.air(x, side * z, h + 1, h + 4);
            }
         }
         for (int i = 0; i < 3; i++) {
            this.set(-18 - i, PIT + 1 + i, side * 13, this.pale); // the cheek of the steps
         }
      }
   }

   /** How high the wall behind the stage still is here. */
   private int wall(int z) {
      double a = z < -3 ? 9 : z < 3 ? 8 - 1.2 * (z + 3) : 3.2 + 0.28 * (z - 3);
      return STAGE + (int)Math.round(a + 0.8 * this.k.noise(0, z, 3, 15));
   }

   private void backWall() {
      for (int z = -13; z <= 13; z++) {
         int top = this.wall(z);
         boolean way = Math.abs(z) <= 2, door = Math.abs(Math.abs(z) - 8) <= 1;
         int lintel = way ? STAGE + (Math.abs(z) == 2 ? 6 : 7) : door ? STAGE + (Math.abs(z) == 8 ? 5 : 4) : 0;
         for (int x = -33; x <= -32; x++) {
            this.k.foot(x, z, this.y0 + STAGE, x == -33 ? this.body : this.pale);
            for (int h = STAGE + 1; h <= Math.max(top, STAGE + 4); h++) {
               this.set(x, h, z, h > top || h < lintel ? WasteKit.of(Blocks.AIR) : h == STAGE + 8 ? WasteKit.of(Blocks.CHISELED_STONE_BRICKS) : x == -33 ? this.body : this.pale);
            }
            if (top > lintel && this.k.chance(x, 16, z) < 0.4) {
               this.set(x, top + 1, z, this.k.chance(x, 17, z) < 0.5 ? WasteKit.slab(Blocks.STONE_BRICK_SLAB, false) : Blocks.MOSS_CARPET.defaultBlockState());
            }
         }
         if (way || door) {
            // a step up from the meadow
            int g = this.g(-34, z);
            this.k.foot(-34, z, this.y0 + Math.min(g, STAGE - 1), this.earth);
            this.air(-34, z, STAGE + 1, STAGE + 4);
            if (g < STAGE) {
               this.k.foot(-34, z, this.y0 + STAGE - 1, this.rough);
               this.set(-34, STAGE, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, E));
               if (g < STAGE - 1 && in(-35, z)) {
                  this.set(-35, STAGE - 1, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, E));
               }
            }
         }
      }
      // half of the great arch's curve still hangs, and the doors have theirs
      this.set(-32, STAGE + 6, -2, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, N));
      this.set(-33, STAGE + 6, -2, WasteKit.under(Blocks.STONE_BRICK_STAIRS, N));
      // half columns before it, with what is left of a cornice
      for (int z : new int[] {-12, -5, -3, 3, 5, 12}) {
         int top = Math.min(this.wall(z), STAGE + 7);
         this.set(-31, STAGE + 1, z, Blocks.CHISELED_QUARTZ_BLOCK);
         for (int h = STAGE + 2; h < top; h++) {
            this.set(-31, h, z, this.shaft(-31, h, z));
         }
         if (top == STAGE + 7) {
            this.set(-31, top, z, Blocks.CHISELED_QUARTZ_BLOCK);
         }
      }
      for (int z = -13; z <= -3; z++) {
         if (this.wall(z) >= STAGE + 8 && this.k.chance(-31, 18, z) < 0.86) {
            this.set(-31, STAGE + 8, z, WasteKit.under(Blocks.SMOOTH_QUARTZ_STAIRS, W));
         }
      }
      // what fell from the southern half lies behind it and a little of it on the stage
      for (int[] b : new int[][] {{-30, 2}, {-31, 1}, {-29, 11}, {-35, 4}, {-36, 5}, {-35, 6}, {-37, 3}, {-36, 11}, {-35, 12}}) {
         int h = b[0] > -33 ? STAGE : this.g(b[0], b[1]);
         this.set(b[0], h + 1, b[1], this.k.chance(b[0], 19, b[1]) < 0.5 ? WasteKit.stair(Blocks.DIORITE_STAIRS, this.k.chance(b[0], 20, b[1]) < 0.5 ? N : E) : Blocks.CALCITE.defaultBlockState());
      }
   }

   /** Seven places for singers. Six stones are worn hollow by those who stood there; nobody has ever stood on the seventh. */
   private void stands() {
      int[][] at = {{-25, -6}, {-26, -4}, {-27, -2}, {-27, 0}, {-27, 2}, {-26, 4}, {-25, 6}};
      Block[] wood = {Blocks.SPRUCE_TRAPDOOR, Blocks.DARK_OAK_TRAPDOOR, Blocks.SPRUCE_TRAPDOOR, Blocks.BIRCH_TRAPDOOR, Blocks.DARK_OAK_TRAPDOOR, null, Blocks.SPRUCE_TRAPDOOR};
      for (int i = 0; i < 7; i++) {
         int x = at[i][0], z = at[i][1];
         boolean fresh = i == 3;
         this.set(x, STAGE - 1, z, Blocks.STONE_BRICKS);
         this.set(x, STAGE, z, fresh ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : WasteKit.slab(i % 2 == 0 ? Blocks.SMOOTH_STONE_SLAB : Blocks.ANDESITE_SLAB, false));
         this.set(x + 1, STAGE, z, fresh ? Blocks.SMOOTH_QUARTZ : Blocks.POLISHED_ANDESITE);
         this.set(x + 1, STAGE + 1, z, fresh ? Blocks.BIRCH_FENCE : wood[i] == Blocks.DARK_OAK_TRAPDOOR ? Blocks.DARK_OAK_FENCE : Blocks.SPRUCE_FENCE);
         if (wood[i] != null) {
            this.set(x + 1, STAGE + 2, z, wood[i].defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, E));
         }
         // candles burnt down to the last, and four that were never lit
         this.set(x - 1, STAGE, z, fresh ? Blocks.SMOOTH_QUARTZ : Blocks.MOSSY_STONE_BRICKS);
         this.set(x - 1, STAGE + 1, z, fresh ? candles(Blocks.WHITE_CANDLE, 4, false) : i % 2 == 0 ? candles(Blocks.CANDLE, 1, false) : Blocks.MOSS_CARPET.defaultBlockState());
      }
      // the sixth desk has come down beside its foot
      this.set(-24, STAGE + 1, 5, Blocks.SPRUCE_TRAPDOOR);
      this.set(LECTERN[0], LECTERN[1], LECTERN[2], Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, N));
      this.set(-23, STAGE + 1, -9, candles(Blocks.CANDLE, 3, true));
   }

   // ---- the wings

   /** Four walls of a wing on their footing, up to `top` at each spot; pale quoins at the corners. */
   private void walls(int x0, int z0, int x1, int z1, java.util.function.IntBinaryOperator top, int clear) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            this.k.foot(x, z, this.y0 + STAGE, this.rough);
            this.air(x, z, STAGE + 1, clear);
            if (x > x0 && x < x1 && z > z0 && z < z1) {
               continue;
            }
            boolean corner = (x == x0 || x == x1) && (z == z0 || z == z1);
            for (int h = STAGE + 1; h <= top.applyAsInt(x, z); h++) {
               this.set(x, h, z, corner ? WasteKit.of(h % 2 == 0 ? Blocks.CALCITE : Blocks.POLISHED_DIORITE) : this.body);
            }
         }
      }
   }

   /** An opening in a wall that runs along x (or z): so many blocks to either side of the middle, so many high, round at the top. */
   private void opening(int x, int z, boolean alongX, int half, int sill, int high) {
      for (int i = -half; i <= half; i++) {
         for (int h = sill; h < sill + high; h++) {
            this.set(alongX ? x + i : x, h, alongX ? z : z + i, WasteKit.AIR);
         }
      }
      if (half > 0) {
         Direction a = alongX ? W : N, b = a.getOpposite();
         this.set(alongX ? x - half : x, sill + high - 1, alongX ? z : z - half, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, a));
         this.set(alongX ? x + half : x, sill + high - 1, alongX ? z : z + half, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, b));
         this.set(x, sill + high, z, Blocks.CALCITE);
      }
   }

   /** The northern wing: a tower of three floors, open at the top. */
   private void tower() {
      int x0 = -32, x1 = -21, z0 = -23, z1 = -14;
      this.walls(x0, z0, x1, z1, (x, z) -> ROOF, ROOF + 6);
      for (int x = x0 + 1; x < x1; x++) {
         for (int z = z0 + 1; z < z1; z++) {
            double wild = this.k.noise(x, z, 4, 22);
            this.set(x, STAGE, z, this.paving);
            this.set(x, SECOND, z, (x + z) % 5 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, X) : (wild > 0.2 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS).defaultBlockState());
            this.set(x, ROOF, z, wild > 0.35 ? WasteKit.of(Blocks.MOSS_BLOCK) : this.paving);
         }
      }
      // bands of pale stone outside, at each floor
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (x == x0 || x == x1 || z == z0 || z == z1) {
               this.set(x, SECOND, z, Blocks.CALCITE);
               this.set(x, ROOF, z, Blocks.CALCITE);
            }
         }
      }
      // tall windows, two and two; doors to the meadow and to the stage
      for (int f : new int[] {STAGE + 2, SECOND + 2}) {
         this.opening(-26, z1, true, 1, f == STAGE + 2 ? STAGE + 1 : f, f == STAGE + 2 ? 4 : 3);
         this.opening(-26, z0, true, 1, f == STAGE + 2 ? STAGE + 1 : f, f == STAGE + 2 ? 4 : 3);
         this.opening(-30, z0, true, 0, f, 3);
         this.opening(-23, z0, true, 0, f, 3);
         this.opening(x1, -17, false, 0, f + (f < SECOND ? 1 : 0), 2);
         this.opening(x1, -20, false, 0, f + (f < SECOND ? 1 : 0), 2);
         this.opening(x0, -17, false, 0, f, 3);
         this.opening(x0, -20, false, 0, f, 3);
      }
      // the way up: along the eastern wall, then along the southern one
      for (int i = 0; i < 6; i++) {
         for (int w = 0; w < 2; w++) {
            this.step(-23 + w, STAGE + 1 + i, -15 - i, N, SECOND + 4);
            this.step(-30 + i, SECOND + 1 + i, -16 + w, E, ROOF + 3);
         }
      }
      // the top: a low wall with gaps, four pillars, a cornice on two sides
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1, corner = (x == x0 || x == x1) && (z == z0 || z == z1);
            if (!edge) {
               continue;
            }
            this.set(x, ROOF + 1, z, corner ? Blocks.POLISHED_DIORITE.defaultBlockState() : this.k.noise(x, z, 3, 24) > 0.42 ? WasteKit.slab(Blocks.STONE_BRICK_SLAB, false) : Blocks.STONE_BRICK_WALL.defaultBlockState());
         }
      }
      // pillars with round heads between them on the two sides that still carry something, one broken short beyond
      int[] north = {-32, -28, -24}, west = {-23, -19, -15};
      for (int h = ROOF + 1; h <= ROOF + 6; h++) {
         for (int i = 0; i < 3; i++) {
            this.set(north[i], h, z0, h == ROOF + 1 || h == ROOF + 6 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : this.shaft(north[i], h, z0));
            this.set(x0, h, west[i], h == ROOF + 1 || h == ROOF + 6 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : this.shaft(x0, h, west[i]));
         }
         if (h <= ROOF + 3) {
            this.set(x1, h, z0, h == ROOF + 1 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : this.shaft(x1, h, z0));
         }
      }
      for (int i = 0; i < 2; i++) {
         for (int j = 1; j <= 3; j++) {
            this.set(north[i] + j, ROOF + 6, z0, Blocks.CALCITE);
            this.set(x0, ROOF + 6, west[i] + j, Blocks.CALCITE);
         }
         this.set(north[i] + 1, ROOF + 5, z0, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, W));
         this.set(north[i] + 3, ROOF + 5, z0, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, E));
         this.set(x0, ROOF + 5, west[i] + 1, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, N));
         this.set(x0, ROOF + 5, west[i] + 3, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, S));
      }
      this.set(-23, ROOF + 6, z0, WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, true));
      // the north-western corner of a slate roof, broken off along a slant
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            int d = Math.min(Math.min(x - x0, x1 - x), Math.min(z - z0, z1 - z));
            if ((x - x0) / 9.5 + (z - z0) / 9.5 + 0.22 * this.k.noise(x, z, 2.5, 34) > 0.98) {
               continue;
            }
            Direction up = d == x - x0 ? E : d == z - z0 ? S : d == x1 - x ? W : N;
            if (d > 0) {
               this.set(x, ROOF + 6 + d, z, Blocks.DARK_OAK_PLANKS);
            }
            this.set(x, ROOF + 7 + d, z, this.k.chance(x, 35, z) < 0.16 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : WasteKit.stair(this.k.chance(x, 36, z) < 0.2 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS, up));
         }
      }
      // inside: benches below, a table under the window above
      this.set(-27, STAGE + 1, -15, WasteKit.stair(Blocks.DARK_OAK_STAIRS, S));
      this.set(-28, STAGE + 1, -15, WasteKit.stair(Blocks.DARK_OAK_STAIRS, S));
      this.set(-25, SECOND + 1, -22, Blocks.CARTOGRAPHY_TABLE);
      this.set(-26, SECOND + 1, -22, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
      this.set(-27, SECOND + 1, -22, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
      this.set(-26, SECOND + 2, -22, candles(Blocks.CANDLE, 2, false));
      this.set(-25, SECOND - 1, -19, hanging());
      this.set(-26, ROOF - 1, -19, hanging());
   }

   /** One step of a stair with air over it. */
   private void step(int x, int h, int z, Direction up, int to) {
      for (int y = h + 1; y <= Math.min(to, h + 4); y++) {
         this.set(x, y, z, WasteKit.AIR);
      }
      this.set(x, h, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, up));
      if (!this.solid(x, h - 1, z)) {
         this.set(x, h - 1, z, WasteKit.under(Blocks.STONE_BRICK_STAIRS, up));
      }
   }

   /** The southern wing has lost its roof and most of its walls; a birch stands in it. */
   private void southWing() {
      int x0 = -32, x1 = -21, z0 = 14, z1 = 23;
      this.walls(x0, z0, x1, z1, (x, z) -> {
         double away = Math.hypot(x - x0, z - z1) / 14.5;
         return STAGE + Math.max(1, (int)Math.round(8.4 * (1 - away) + 1.3 * this.k.noise(x * 1.2, z * 1.2, 3, 26) + 0.6));
      }, STAGE + 9);
      for (int x = x0 + 1; x < x1; x++) {
         for (int z = z0 + 1; z < z1; z++) {
            double wild = this.k.noise(x, z, 4, 27);
            this.set(x, STAGE, z, wild > 0.05 ? WasteKit.of(wild > 0.3 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK) : this.paving);
         }
      }
      for (int h = STAGE + 1; h <= STAGE + 4; h++) {
         for (int i = 0; i < 3; i++) {
            this.set(-26 + i, h, z0, WasteKit.AIR); // to the stage
            if (i < 2) {
               this.set(x1, h, 21 + i, WasteKit.AIR); // to the southern way in
            }
         }
      }
      for (int z = 21; z <= 22; z++) {
         this.set(x1, STAGE, z, Blocks.SMOOTH_STONE);
      }
      if (this.solid(-30, STAGE + 5, z1)) {
         this.opening(-29, z1, true, 1, STAGE + 2, 3);
      }
      this.opening(x0, 19, false, 1, STAGE + 2, 3);
   }

   // ---- below the stage

   private void below() {
      int f = LOW + 1;
      WasteKit.Stuff lining = this.k.worn(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.COBBLESTONE);
      // the long room under the stage, and a smaller one under the southern wing
      this.room(-31, -12, -22, 12, -3, lining);
      this.room(-28, 15, -22, 22, -4, lining);
      for (int x = -26; x <= -24; x++) {
         for (int z = 13; z <= 14; z++) {
            for (int h = f; h <= f + 2; h++) {
               this.set(x, h, z, h == f + 2 && x != -25 ? WasteKit.under(Blocks.STONE_BRICK_STAIRS, x < -25 ? W : E) : WasteKit.AIR);
            }
            this.set(x, LOW, z, Blocks.SMOOTH_STONE);
         }
      }
      // the two stairs down, from the wings
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 9; i++) {
            int z = side * (21 - i), h = STAGE - i;
            for (int x = -31; x <= -30; x++) {
               for (int y = h - 1; y >= Math.max(LOW, h - 2); y--) {
                  this.set(x, y, z, lining);
               }
               int to = Math.abs(z) > 14 ? STAGE + 1 : h + 4;
               for (int y = h + 1; y <= to; y++) {
                  this.set(x, y, z, WasteKit.AIR);
               }
               this.set(x, h, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, side < 0 ? N : S));
            }
            for (int x = -32; x <= -29; x += 3) { // the cheeks
               for (int y = h - 1; y <= Math.min(STAGE - 1, h + 4); y++) {
                  if (Math.abs(z) > 12) {
                     this.set(x, y, z, lining);
                  }
               }
            }
         }
         // a rail round the hole
         for (int d = 16; d <= 21; d++) {
            this.set(-29, STAGE + 1, side * d, side < 0 ? Blocks.DARK_OAK_FENCE : d < 19 ? Blocks.DARK_OAK_FENCE : Blocks.AIR);
         }
         this.set(-29, STAGE + 1, side * 15, Blocks.DARK_OAK_FENCE);
      }
      // ribs across the long room
      for (int z = -10; z <= 10; z += 5) {
         for (int side = -1; side <= 1; side += 2) {
            int x = side < 0 ? -31 : -22;
            if (z != -10 && z != 10 || side > 0) {
               for (int h = f; h <= -4; h++) {
                  this.set(x, h, z, h == f ? Blocks.CHISELED_STONE_BRICKS : Blocks.CALCITE);
               }
               this.set(x - side, -4, z, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, side < 0 ? W : E));
            }
            this.set(x, -3, z, Blocks.CALCITE);
            this.set(x - side, -3, z, Blocks.CALCITE);
            this.set(x - 2 * side, -3, z, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, side < 0 ? W : E));
         }
      }
      // where they dressed: seven pegs on the eastern wall. Six robes hang there in rags, the seventh lies folded as it came
      int[] pegs = {-9, -7, -6, -4, -2, 1, 3};
      for (int i = 0; i < 7; i++) {
         if (i < 6) {
            this.set(-22, f + 2, pegs[i], (i % 3 == 0 ? Blocks.GRAY_WALL_BANNER : i % 3 == 1 ? Blocks.LIGHT_GRAY_WALL_BANNER : Blocks.BROWN_WALL_BANNER).defaultBlockState().setValue(WallBannerBlock.FACING, W));
         } else {
            this.set(-22, f, pegs[i], Blocks.SMOOTH_QUARTZ);
            this.set(-22, f + 1, pegs[i], Blocks.WHITE_CARPET);
         }
      }
      for (int z : new int[] {-8, -3, 2, 7, 8}) {
         this.set(-22, f, z, WasteKit.stair(Blocks.DARK_OAK_STAIRS, E));
      }
      // the music, on shelves, and a table where it was copied out
      for (int z : new int[] {-7, -6, -4, -3}) {
         for (int h = f; h <= f + 2; h++) {
            this.set(-31, h, z, h == f + 1 && z == -6 ? Blocks.COBWEB.defaultBlockState() : this.k.chance(-31, h, z) < 0.3 ? Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, E) : Blocks.BOOKSHELF.defaultBlockState());
         }
      }
      for (int z = -1; z <= 1; z++) {
         this.set(-27, f, z, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
      }
      this.set(-27, f + 1, 1, candles(Blocks.CANDLE, 3, true));
      this.set(-27, f + 1, -1, Blocks.FLOWER_POT);
      this.set(-28, f, 0, WasteKit.stair(Blocks.SPRUCE_STAIRS, W));
      for (int[] b : new int[][] {{-31, 7}, {-31, 8}, {-22, 22}, {-23, 22}}) {
         this.set(b[0], f, b[1], Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
      }
      this.set(-31, f + 1, 8, Blocks.DECORATED_POT);
      this.set(-26, -3, -7, hanging());
      this.set(-26, -3, 7, hanging());
      this.set(-27, -4, 21, hanging());
      for (int[] p : new int[][] {{-31, 4}, {-22, 0}, {-22, -12}, {-22, 11}, {-31, 11}}) {
         if (!this.solid(p[0], f + 2, p[1])) {
            this.set(p[0], f + 2, p[1], Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 8));
         }
      }
   }

   /** A room's floor, its lining and its air: x and z of the inside, `high` its uppermost air. */
   private void room(int x0, int z0, int x1, int z1, int high, WasteKit.Stuff lining) {
      for (int x = x0 - 1; x <= x1 + 1; x++) {
         for (int z = z0 - 1; z <= z1 + 1; z++) {
            boolean ring = x < x0 || x > x1 || z < z0 || z > z1;
            for (int h = LOW; h <= high + 1; h++) {
               this.set(x, h, z, ring || h > high ? lining : h == LOW ? this.k.noise(x, z, 4, 28) > 0.3 ? WasteKit.of(Blocks.PACKED_MUD) : this.paving : WasteKit.of(Blocks.AIR));
            }
         }
      }
   }

   // ---- the passage from the road, and the columns over it

   private static final int MOUTH = 28;

   private void passage() {
      int inner = CX + (int)UPPER;
      for (int x = inner; x <= MOUTH; x++) {
         int roof = x < 15 ? 0 : MID + 4;
         for (int z = -2; z <= 2; z++) {
            boolean side = Math.abs(z) == 2;
            this.k.foot(x, z, this.y0 + MID, side ? this.body : this.paving);
            if (side) {
               for (int h = MID + 1; h <= Math.max(roof, row(off(x, z))); h++) {
                  this.set(x, h, z, x % 5 == 0 ? WasteKit.of(Blocks.CALCITE) : this.body);
               }
               if (roof == 0) {
                  int h = row(off(x, z)) + 1;
                  this.set(x, h, z, Blocks.SMOOTH_STONE_SLAB);
               }
               continue;
            }
            for (int h = MID + 1; h <= (roof > 0 ? roof - 1 : TOP + 2); h++) {
               this.set(x, h, z, WasteKit.AIR);
            }
            if (roof > 0) {
               if (z != 0) {
                  this.set(x, roof - 1, z, WasteKit.under(x % 5 == 0 ? Blocks.POLISHED_DIORITE_STAIRS : Blocks.STONE_BRICK_STAIRS, z < 0 ? N : S));
               }
               if (x < 17 || x >= CX + (int)EDGE) {
                  this.set(x, roof, z, x < 17 ? WasteKit.of(Blocks.CALCITE) : this.body);
               } else if (this.is(x, roof, z) != null && this.is(x, roof, z).is(Blocks.DIRT)) {
                  this.set(x, roof, z, x % 5 == 0 ? WasteKit.of(Blocks.POLISHED_DIORITE) : this.body); // no bare earth overhead
               }
            }
         }
      }
      this.set(20, MID + 3, 0, hanging());
      // its mouth in the bank: a pale front, walls that hold the earth back
      for (int z = -4; z <= 4; z++) {
         int top = MID + (Math.abs(z) <= 1 ? 6 : Math.abs(z) == 2 ? 5 : 4);
         for (int h = Math.min(this.g(MOUTH + 1, z), MID); h <= top; h++) {
            boolean hole = Math.abs(z) <= 1 && h > MID && h < MID + 4;
            if (!hole) {
               this.set(MOUTH + 1, h, z, Math.abs(z) == 2 ? WasteKit.of(h % 2 == 0 ? Blocks.CALCITE : Blocks.POLISHED_DIORITE) : h == MID + 4 ? WasteKit.of(z == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.CALCITE) : this.pale);
            } else {
               this.set(MOUTH + 1, h, z, WasteKit.AIR);
            }
         }
         this.set(MOUTH + 1, top + 1, z, WasteKit.slab(Math.abs(z) % 2 == 0 ? Blocks.SMOOTH_QUARTZ_SLAB : Blocks.STONE_BRICK_SLAB, false));
         this.k.foot(MOUTH + 1, z, this.y0 + MID, this.body);
      }
      for (int x = MOUTH + 2; x <= 39; x++) {
         for (int z = -4; z <= 4; z++) {
            if (!in(x, z)) {
               continue;
            }
            int g = this.g(x, z), bank = (int)Math.round(this.bank(x, z));
            double u = this.k.chance(x, 29, z);
            if (Math.abs(z) == 3) {
               if (bank > g) {
                  this.k.foot(x, z, this.y0 + bank + 1, this.body);
                  this.air(x, z, bank + 2, bank + 4);
                  this.set(x, bank + 2, z, u < 0.5 ? WasteKit.slab(Blocks.STONE_BRICK_SLAB, false) : u < 0.75 ? Blocks.MOSS_CARPET.defaultBlockState() : WasteKit.AIR);
               }
            } else if (Math.abs(z) < 3) {
               int top = x == MOUTH + 2 ? Math.max(g, MID - 1) : g;
               this.column(x, z, top, this.earth, u < 0.22 + (x - 30) * 0.05 ? (u < 0.1 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK).defaultBlockState() : this.paving.at(x, this.y0 + top, z));
               this.air(x, z, top + 1, MID + 6);
               if (x == MOUTH + 2 && top < MID) {
                  this.set(x, MID, z, WasteKit.slab(Blocks.SMOOTH_STONE_SLAB, false));
               }
            }
         }
      }
   }

   private void columns() {
      double r = 36.4;
      int[] full = {-54, -45, -36, -27, -18, -9, 9, 18, 27, 54};
      java.util.Set<Integer> whole = new java.util.HashSet<>();
      for (int a = -54; a <= 54; a += 9) {
         if (a == 0) {
            continue;
         }
         int x = (int)Math.round(CX + r * Math.cos(Math.toRadians(a))), z = (int)Math.round(r * Math.sin(Math.toRadians(a)));
         if (this.slid(x, z) > 0.3) {
            continue;
         }
         boolean stands = java.util.Arrays.stream(full).anyMatch(q -> q == 0) || a <= -27 && a != -36 || a == -9 || a == 9 || a == 18;
         int high = stands ? 5 : 1 + (int)(3 * this.k.chance(x, 30, z));
         this.k.foot(x, z, this.y0 + TOP, this.rough);
         this.set(x, TOP + 1, z, Blocks.CHISELED_QUARTZ_BLOCK);
         for (int h = 2; h <= high; h++) {
            this.set(x, TOP + h, z, this.shaft(x, TOP + h, z));
         }
         if (stands) {
            whole.add(a);
            this.set(x, TOP + 6, z, Blocks.CHISELED_QUARTZ_BLOCK);
         } else if (high > 1) {
            this.set(x, TOP + high + 1, z, Blocks.MOSS_CARPET);
         }
      }
      // the beam they carried, wherever two neighbours still stand; its ends hang over a little where one is gone
      for (double a = -55; a <= 55; a += 0.7) {
         int west = (int)Math.floor(a / 9) * 9;
         boolean both = whole.contains(west) && whole.contains(west + 9), stub = whole.contains(west) && a - west < 2.5 || whole.contains(west + 9) && west + 9 - a < 2.5;
         if (!both && !stub) {
            continue;
         }
         int x = (int)Math.round(CX + r * Math.cos(Math.toRadians(a))), z = (int)Math.round(r * Math.sin(Math.toRadians(a)));
         if (this.is(x, TOP + 6, z) == null || !this.is(x, TOP + 6, z).is(Blocks.CHISELED_QUARTZ_BLOCK)) {
            this.set(x, TOP + 6, z, this.k.chance(x, 31, z) < 0.2 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CALCITE);
         }
         if (both && this.k.noise(x, z, 3, 32) < 0.4) {
            this.set(x, TOP + 7, z, WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
         }
      }
      // over the passage an arch of its own, higher than the rest
      for (int side = -1; side <= 1; side += 2) {
         for (int x = 22; x <= 23; x++) {
            for (int h = 0; h <= 7; h++) {
               this.set(x, TOP + h, side * 3, h == 0 || h == 1 || h == 7 ? Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState() : this.shaft(x, TOP + h, side * 3));
            }
            this.set(x, TOP + 7, side * 2, WasteKit.under(Blocks.SMOOTH_QUARTZ_STAIRS, side < 0 ? N : S));
            this.set(x, TOP + 8, side * 2, Blocks.CALCITE);
            this.set(x, TOP + 8, side, WasteKit.under(Blocks.SMOOTH_QUARTZ_STAIRS, side < 0 ? N : S));
            this.set(x, TOP + 8, side * 3, Blocks.CALCITE);
            this.set(x, TOP + 9, side, Blocks.CALCITE);
            this.set(x, TOP + 9, side * 2, WasteKit.stair(Blocks.POLISHED_DIORITE_STAIRS, side < 0 ? S : N));
            this.set(x, TOP + 9, side * 3, WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
         }
      }
      for (int x = 22; x <= 23; x++) {
         this.set(x, TOP + 9, 0, Blocks.CHISELED_QUARTZ_BLOCK);
         this.set(x, TOP + 10, 0, WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
      }
      this.set(22, TOP + 8, 0, chain(Y));
      this.set(22, TOP + 7, 0, hanging());
      // drums of the columns that fell with the bank
      for (int[] d : new int[][] {{12, 21, 0}, {13, 21, 0}, {14, 21, 0}, {7, 25, 1}, {7, 26, 1}, {17, 25, 1}}) {
         int h = TOP + 2;
         while (!this.solid(d[0], h, d[1])) {
            h--;
         }
         this.set(d[0], h + 1, d[1], WasteKit.log(Blocks.QUARTZ_PILLAR, d[2] == 0 ? X : Direction.Axis.Z));
      }
   }

   /** Where a voice stands: a round stone, and a small shell of pale stone behind it that throws the sound forward. */
   private void shell(int[] at, Direction to) {
      int x = at[0], h = at[1], z = at[2];
      Direction side = to.getClockWise(), back = to.getOpposite();
      this.set(x, h, z, Blocks.CHISELED_QUARTZ_BLOCK);
      for (int i = -1; i <= 1; i++) {
         int bx = x + back.getStepX() + i * side.getStepX(), bz = z + back.getStepZ() + i * side.getStepZ(), sx = x + i * side.getStepX(), sz = z + i * side.getStepZ();
         this.k.foot(bx, bz, this.y0 + Math.min(h, this.g(bx, bz)), this.rough);
         for (int up = 1; up <= 3; up++) {
            this.set(bx, h + up, bz, i == 0 ? up == 2 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_QUARTZ : Blocks.CALCITE);
            if (i != 0) {
               this.set(sx, h + up, sz, up == 1 ? Blocks.CALCITE.defaultBlockState() : up == 2 ? Blocks.DIORITE_WALL.defaultBlockState() : WasteKit.under(Blocks.SMOOTH_QUARTZ_STAIRS, i < 0 ? side.getOpposite() : side));
            } else {
               this.set(x, h + up, z, WasteKit.AIR);
            }
         }
         if (h > LOW) {
            this.set(bx, h + 4, bz, i == 0 ? Blocks.CALCITE.defaultBlockState() : WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
            this.set(sx, h + 4, sz, WasteKit.slab(Blocks.SMOOTH_QUARTZ_SLAB, i == 0));
         }
         // room to come up to it
         for (int d = 1; d <= 2; d++) {
            int fx = sx + d * to.getStepX(), fz = sz + d * to.getStepZ();
            if (h > LOW && h < ROOF) {
               this.k.foot(fx, fz, this.y0 + h, this.paving);
               this.air(fx, fz, h + 1, h + 3);
            }
         }
      }
      if (h > LOW) {
         this.set(x + side.getStepX() + to.getStepX(), h + 1, z + side.getStepZ() + to.getStepZ(), candles(Blocks.CANDLE, 3, true));
      }
   }

   private void chests() {
      this.k.chest(-31, this.y0 + LOW + 1, 1, E, "vault");
      this.k.chest(-31, this.y0 + SECOND + 1, -21, E, "ruin");
      this.k.chest(-22, this.y0 + STAGE + 1, 16, W, "ruin");
      // under the end of the southern upper rows, and beside the passage's inner end
      this.k.chest(-28, this.y0 + LOW + 1, 22, N, "cache");
      this.cupboard();
   }

   /** A small vaulted cupboard in the passage's northern wall. */
   private void cupboard() {
      for (int x = 18; x <= 20; x++) {
         for (int z = -5; z <= -2; z++) {
            boolean wall = z == -5;
            for (int h = MID; h <= MID + 3; h++) {
               this.set(x, h, z, wall || h == MID ? this.body : WasteKit.of(Blocks.AIR));
            }
            this.set(x, MID + 4, z, this.body);
         }
      }
      for (int z = -5; z <= -3; z++) {
         for (int h = MID; h <= MID + 4; h++) {
            this.set(17, h, z, this.body);
            this.set(21, h, z, this.body);
         }
      }
      this.set(18, MID + 3, -2, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, W));
      this.set(20, MID + 3, -2, WasteKit.under(Blocks.POLISHED_DIORITE_STAIRS, E));
      this.set(18, MID + 1, -4, Blocks.DECORATED_POT);
      this.k.chest(19, this.y0 + MID + 1, -4, S, "cache");
   }

   // ---- what has grown since

   /** The highest thing one can stand on here, below `from`. */
   private int floor(int x, int z, int from) {
      int h = from;
      while (h > LOW && !this.solid(x, h, z)) {
         h--;
      }
      return h;
   }

   private void green() {
      this.oak(12, 26);
      this.birch(-26, 20, STAGE, 9);
      this.birch(2, -36, this.g(2, -36), 8);
      this.birch(-36, -10, this.g(-36, -10), 7);
      for (int[] b : new int[][] {{33, -10}, {31, 12}, {35, 7}, {24, -22}, {20, -28}, {26, 20}, {-9, -29}, {-6, 31}, {-3, -33}, {3, 35}, {-36, 9}, {-37, -4}, {-28, -26}, {-24, 27}, {-29, 26}, {34, -5}, {-12, 34}, {27, -17}}) {
         this.bush(b[0], b[1]);
      }
      // ivy: on the tower, the wall behind the stage, the end walls, the mouth of the passage
      for (int i = 0; i < 90; i++) {
         int x = -33 + (int)(13 * this.k.chance(i, 40, 1)), z = -24 + (int)(48 * this.k.chance(i, 41, 2)), top = 2 + (int)(13 * this.k.chance(i, 42, 3));
         for (Direction d : Direction.Plane.HORIZONTAL) {
            if (z < 13 && z > -14 && top > 9 || !in(x, z) || top < this.g(x, z) + 1) {
               continue;
            }
            boolean outside = x < -33 || x > -21 || Math.abs(z) > 23 || x == -31;
            if (outside && !this.solid(x, top, z)) {
               this.vine(x, top, z, d, 2 + (int)(5 * this.k.chance(i, 43, 4)));
            }
         }
      }
      for (int x = -33; x <= -20; x++) {
         if (this.k.noise(x, 0, 2.5, 44) > 0.05) {
            this.vine(x, ROOF - 1, -24, S, 3 + (int)(8 * this.k.chance(x, 45, 0)));
         }
      }
      for (int z = -23; z <= -14; z++) {
         if (this.k.noise(0, z, 2.5, 46) > 0.1) {
            this.vine(-20, ROOF - 1, z, W, 3 + (int)(6 * this.k.chance(0, 47, z)));
         }
      }
      for (int z = -4; z <= 4; z++) {
         if (Math.abs(z) > 1) {
            this.vine(MOUTH + 2, MID + 4, z, W, 2 + (int)(3 * this.k.chance(1, 48, z)));
         }
      }
      for (int x = -40; x <= 40; x++) {
         for (int z = -40; z <= 40; z++) {
            if (!in(x, z)) {
               continue;
            }
            int h = this.floor(x, z, TOP + 2);
            BlockState on = this.is(x, h, z), here = this.is(x, h + 1, z);
            if (on == null || here == null || !here.isAir()) {
               continue;
            }
            double u = this.k.chance(x, 50, z), lush = this.k.noise(x, z, 6, 51), r = off(x, z);
            boolean bank = x >= CX && r > UPPER && !(r < EDGE && Math.abs(round(x, z)) <= WIDE), lane = x < CX && x > -21;
            if (on.is(Blocks.GRASS_BLOCK) || on.is(Blocks.MOSS_BLOCK)) {
               if (u < (lane ? 0.2 : 0.46 + 0.2 * lush)) {
                  BlockState over = this.is(x, h + 2, z);
                  if (bank && u < 0.07 && over != null && over.isAir()) {
                     Block tall = lush > 0.1 ? Blocks.LARGE_FERN : Blocks.TALL_GRASS;
                     this.set(x, h + 1, z, tall);
                     this.set(x, h + 2, z, tall.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
                  } else {
                     this.set(x, h + 1, z, u < 0.3 ? Blocks.SHORT_GRASS : u < 0.36 ? Blocks.FERN : lush > 0.15 ? u < 0.44 ? Blocks.OXEYE_DAISY : Blocks.LILY_OF_THE_VALLEY : lush < -0.1 ? Blocks.AZURE_BLUET : Blocks.CORNFLOWER);
                  }
               }
            } else if (u < 0.05 && on.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO) && !on.is(Blocks.CHISELED_QUARTZ_BLOCK)) {
               this.set(x, h + 1, z, Blocks.MOSS_CARPET);
            }
         }
      }
   }

   private void bush(int x, int z) {
      int c = this.floor(x, z, TOP + 2);
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            int h = this.floor(x + dx, z + dz, TOP + 2);
            if (Math.abs(dx) + Math.abs(dz) < 2 && Math.abs(h - c) < 2 && in(x + dx, z + dz)) {
               this.set(x + dx, h + 1, z + dz, leaves(this.k.chance(x + dx, 5, z + dz) < 0.3 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
            }
         }
      }
      if (this.solid(x, c + 1, z)) {
         this.set(x, c + 2, z, leaves(Blocks.AZALEA_LEAVES));
      }
   }

   private void birch(int x, int z, int g, int high) {
      for (int h = 0; h <= high; h++) {
         this.set(x, g + h, z, h == 0 ? Blocks.ROOTED_DIRT.defaultBlockState() : WasteKit.log(Blocks.BIRCH_LOG, Y));
      }
      this.crown(x, g + high, z, 2.9, Blocks.BIRCH_LEAVES);
   }

   /** The old oak that came down with the bank and went on growing, leaning over the rows. */
   private void oak(int x, int z) {
      int g = this.floor(x, z, TOP + 2);
      this.k.beam(x, this.y0 + g - 1, z, x, this.y0 + g + 3, z, Blocks.OAK_LOG);
      this.k.beam(x + 1, this.y0 + g - 1, z, x + 1, this.y0 + g + 1, z, Blocks.OAK_LOG);
      this.k.beam(x, this.y0 + g - 1, z + 1, x, this.y0 + g, z + 1, Blocks.OAK_LOG);
      this.k.beam(x, this.y0 + g + 3, z, x - 3, this.y0 + g + 7, z - 3, Blocks.OAK_LOG);
      this.k.beam(x, this.y0 + g + 3, z, x + 3, this.y0 + g + 7, z - 1, Blocks.OAK_LOG);
      this.k.beam(x - 1, this.y0 + g + 5, z - 1, x - 4, this.y0 + g + 7, z + 2, Blocks.OAK_LOG);
      this.crown(x - 4, g + 8, z - 4, 3.5, Blocks.OAK_LEAVES);
      this.crown(x + 3, g + 8, z - 2, 3.5, Blocks.OAK_LEAVES);
      this.crown(x - 4, g + 8, z + 2, 3.1, Blocks.OAK_LEAVES);
      this.crown(x, g + 10, z - 2, 3.2, Blocks.OAK_LEAVES);
   }

   private void crown(int x, int h, int z, double size, Block leaf) {
      int n = (int)Math.ceil(size);
      for (int dx = -n; dx <= n; dx++) {
         for (int dz = -n; dz <= n; dz++) {
            for (int dy = -n; dy <= n; dy++) {
               if (Math.sqrt(dx * dx + dz * dz + 1.7 * dy * dy) < size - 0.9 * this.k.chance(x + dx, h + dy, z + dz) && in(x + dx, z + dz) && !this.solid(x + dx, h + dy, z + dz)) {
                  this.set(x + dx, h + dy, z + dz, leaves(leaf));
               }
            }
         }
      }
   }

   // ---- who is there

   private void guards() {
      this.guard(0, 21, TOP + 1, -9);
      this.guard(0, 22, TOP + 1, 9);
      this.guard(0, 11, MID + 1, 5);
      this.guard(0, 16, TOP + 1, -20);
      this.guard(1, -12, MID + 1, 21);
      this.guard(1, -24, STAGE + 1, 20);
      this.guard(1, -28, STAGE + 1, 17);
      this.guard(2, -24, LOW + 1, 9);
      this.guard(2, -29, LOW + 1, 6);
      this.guard(2, -26, LOW + 1, 17);
   }

   private void guard(int company, int x, int h, int z) {
      this.k.guard(company, x, this.y0 + h, z);
   }
}
