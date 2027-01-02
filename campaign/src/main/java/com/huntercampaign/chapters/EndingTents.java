package com.huntercampaign.chapters;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The ten tents of the Waiting Town, as people who have waited there for years would have them. Hollow Crown builds them of whole
 * blocks of wool under a log; once the story leads past them that wool and that log are taken away and thin cloth is hung over a
 * pole, worn, patched and torn, pegged down with ropes, and what they live with lies about. Posts, beds and barrels stay as they are.
 * Done once, from afar, and only for a hunter of this story.
 */
final class EndingTents {
   /** As Hollow Crown has them: from the middle of the town, and along which way the ridge runs (0: z or x is asked of the log itself). */
   private static final int[][] TENTS = {{-4, -33}, {4, -41}, {-9, -44}, {-17, -34}, {34, 28}, {41, 35}, {30, 40}, {0, 36}, {-6, 44}, {45, -27}};
   private static final int[][] FIRES = {{2, -34}, {36, 34}, {-4, 38}};
   private static final List<Block> WOOL = List.of(Blocks.LIGHT_GRAY_WOOL, Blocks.WHITE_WOOL, Blocks.GRAY_WOOL, Blocks.BROWN_WOOL);
   private static final int QUIET = 2 | 16;

   private EndingTents() {
   }

   /** Once a second. */
   static void tick(ServerPlayer hunter) {
      int[] town = EndingSpots.field != null || !hunter.level().dimension().equals(Level.OVERWORLD) ? null : EndingBridge.crown() ? EndingBridge.place("waiting-town") : null;
      if (town == null || Math.hypot(hunter.getX() - town[0], hunter.getZ() - town[1]) > 320.0) {
         return;
      }
      ServerLevel level = hunter.serverLevel();
      for (int i = 0; i < TENTS.length; i++) {
         BlockPos at = new BlockPos(town[0] + TENTS[i][0], 0, town[1] + TENTS[i][1]);
         if (awake(level, at)) {
            BlockPos ridge = ridge(level, at);
            if (ridge != null) {
               tent(level, ridge, i);
               return; // one a second, nobody feels it
            }
         }
      }
      for (int i = 0; i < FIRES.length; i++) {
         fire(level, new BlockPos(town[0] + FIRES[i][0], 0, town[1] + FIRES[i][1]), i);
      }
   }

   static boolean awake(ServerLevel level, BlockPos at) {
      for (int[] by : new int[][] {{-8, -8}, {8, -8}, {-8, 8}, {8, 8}}) {
         BlockPos p = at.offset(by[0], 0, by[1]);
         if (!level.isPositionEntityTicking(p) || !level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(p))) {
            return false;
         }
      }
      return true;
   }

   /** The log along the top, which lies there until the tent has been made anew. */
   private static BlockPos ridge(ServerLevel level, BlockPos at) {
      int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
      for (int y = top + 1; y > top - 8; y--) {
         BlockState on = level.getBlockState(at.atY(y));
         if (on.is(Blocks.STRIPPED_SPRUCE_LOG) && on.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
            return at.atY(y);
         }
      }
      return null;
   }

   // ---------------------------------------------------------------- a tent

   /** Its own directions: u to one side, v along the ridge, the open end at +3; heights from the floor one stands on. */
   static final class Frame {
      final Vec3 zero, side, along;
      /** How much wider, higher and longer than a tent of the ash road. */
      double su = 1.0, sy = 1.0, sv = 1.0;
      final ServerLevel level;
      final BlockPos foot;

      Frame(ServerLevel level, BlockPos foot, Direction along, Direction side) {
         this.level = level;
         this.foot = foot;
         this.zero = new Vec3(0.5, 0.0, 0.5);
         this.along = Vec3.atLowerCornerOf(along.getNormal());
         this.side = Vec3.atLowerCornerOf(side.getNormal());
      }

      Vec3 at(double u, double y, double v) {
         return this.zero.add(this.side.scale(u * this.su)).add(this.along.scale(v * this.sv)).add(0.0, y * this.sy, 0.0);
      }

      /** Out of doors the ash lies higher here and lower there: so far above the ground of that very place. */
      Vec3 out(double u, double y, double v) {
         Vec3 flat = this.at(u, 0.0, v);
         return flat.add(0.0, ground(this.level, this.foot, flat) + y * this.sy, 0.0);
      }

      Frame sized(double su, double sy, double sv) {
         this.su = su;
         this.sy = sy;
         this.sv = sv;
         return this;
      }

      Vec3 way(double u, double y, double v) {
         return this.side.scale(u * this.su).add(this.along.scale(v * this.sv)).add(0.0, y * this.sy, 0.0);
      }
   }

   /** How high one stands there, from the floor of `foot` and at most a block and a half off it. */
   private static double ground(ServerLevel level, BlockPos foot, Vec3 flat) {
      BlockPos column = BlockPos.containing(foot.getX() + flat.x, foot.getY(), foot.getZ() + flat.z);
      for (int y = 1; y >= -2; y--) {
         BlockPos p = column.above(y);
         double top = level.getBlockState(p).getShape(level, p).max(Direction.Axis.Y);
         if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() && top > 0.0 && top <= 1.0) {
            return Math.min(1.0, y + top);
         }
      }
      return 0.0;
   }

   private static BlockPos on(BlockPos foot, Direction side, Direction along, int u, int y, int v) {
      return foot.relative(side, u).relative(along, v).above(y);
   }

   private static void tent(ServerLevel level, BlockPos ridge, int number) {
      BlockPos foot = ridge.below(3); // the block one stands in
      Direction.Axis axis = level.getBlockState(ridge).getValue(RotatedPillarBlock.AXIS);
      Direction along = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH, side = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
      // the barrel stands in the back on one side: that says which way the tent was turned
      for (int i = 0; i < 4; i++) {
         Direction a = i % 2 == 0 ? along : along.getOpposite(), s = i < 2 ? side : side.getOpposite();
         if (level.getBlockState(on(foot, s, a, -1, 0, -2)).is(Blocks.BARREL)) {
            along = a;
            side = s;
            break;
         }
      }
      boolean down = !level.getBlockState(on(foot, side, along, 0, 3, 3)).is(Blocks.STRIPPED_SPRUCE_LOG);
      for (int v = -3; v <= 3; v++) {
         for (int u = -3; u <= 3; u++) {
            BlockPos p = on(foot, side, along, u, 3 - Math.abs(u), v);
            BlockState on = level.getBlockState(p);
            if (u == 0 && p.equals(p.atY(ridge.getY())) && level.getBlockState(p.below()).is(Blocks.LANTERN)) {
               level.setBlock(p.below(), Blocks.AIR.defaultBlockState(), QUIET);
               BlockPos barrel = on(foot, side, along, -1, 1, -2);
               if (level.getBlockState(barrel).isAir() && level.getBlockState(barrel.below()).is(Blocks.BARREL)) {
                  level.setBlock(barrel, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false), QUIET);
               }
            }
            if (u == 0 ? on.is(Blocks.STRIPPED_SPRUCE_LOG) : WOOL.contains(on.getBlock())) {
               level.setBlock(p, Blocks.AIR.defaultBlockState(), QUIET);
            }
         }
      }
      Chapter4Cloth cloth = new Chapter4Cloth();
      Frame f = new Frame(level, foot, along, side);
      if (down) {
         fallen(cloth, f, number);
      } else {
         standing(cloth, f, number);
      }
      things(cloth, f, number, down ? 4.5 : 4.0, !down);
      Chapter4Cloth.write(level, foot, cloth, "ash" + number, new AABB(foot).inflate(9.0, 7.0, 9.0));
   }

   /** Two colours of the same cloth, and what it was patched with. */
   private static Block[] dye(int number) {
      return switch (number < 10 ? number % 5 : number) {
         // the hunters' camps (EndingCamps): cared for, not given up
         case 10 -> new Block[] {Blocks.SMOOTH_SANDSTONE, Blocks.WHITE_WOOL, Blocks.GREEN_TERRACOTTA, Blocks.WHITE_WOOL, Blocks.SMOOTH_SANDSTONE};
         case 11 -> new Block[] {Blocks.WHITE_WOOL, Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.RED_TERRACOTTA, Blocks.SMOOTH_SANDSTONE};
         case 12 -> new Block[] {Blocks.BROWN_WOOL, Blocks.SMOOTH_SANDSTONE, Blocks.BROWN_WOOL, Blocks.BROWN_TERRACOTTA, Blocks.SMOOTH_SANDSTONE};
         case 13 -> new Block[] {Blocks.LIGHT_GRAY_WOOL, Blocks.SMOOTH_SANDSTONE, Blocks.LIGHT_GRAY_WOOL, Blocks.CYAN_TERRACOTTA, Blocks.LIGHT_GRAY_WOOL};
         case 0 -> new Block[] {Blocks.LIGHT_GRAY_WOOL, Blocks.WHITE_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.LIGHT_GRAY_TERRACOTTA};
         case 1 -> new Block[] {Blocks.BROWN_WOOL, Blocks.BROWN_TERRACOTTA, Blocks.BROWN_WOOL, Blocks.BROWN_WOOL, Blocks.BROWN_TERRACOTTA};
         case 2 -> new Block[] {Blocks.SMOOTH_SANDSTONE, Blocks.LIGHT_GRAY_WOOL, Blocks.SMOOTH_SANDSTONE, Blocks.WHITE_WOOL, Blocks.LIGHT_GRAY_WOOL};
         case 3 -> new Block[] {Blocks.GRAY_WOOL, Blocks.LIGHT_GRAY_WOOL, Blocks.GRAY_WOOL, Blocks.GRAY_WOOL, Blocks.CYAN_TERRACOTTA};
         default -> new Block[] {Blocks.LIGHT_GRAY_WOOL, Blocks.LIGHT_GRAY_TERRACOTTA, Blocks.LIGHT_GRAY_WOOL, Blocks.BROWN_TERRACOTTA, Blocks.LIGHT_GRAY_TERRACOTTA};
      };
   }

   private static final Block[] PATCH = {Blocks.RED_TERRACOTTA, Blocks.BLUE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA, Blocks.GREEN_TERRACOTTA, Blocks.ORANGE_TERRACOTTA};

   static final double TOP = 3.42, LOW = 1.0, WIDE = 2.95, BACK = -3.25, FRONT = 3.3;

   /** How high the cloth hangs so far from the ridge: steep by the pole, flatter towards the ropes. */
   private static double slope(double u) {
      double t = Math.min(1.0, Math.abs(u) / WIDE);
      return TOP - (TOP - LOW) * t - 0.22 * Math.sin(Math.PI * t);
   }

   static void standing(Chapter4Cloth c, Frame f, int n) {
      Block[] of = dye(n);
      int stripes = 9;
      double one = (FRONT - BACK) / stripes;
      c.pole(f.at(0.0, TOP - 0.02, BACK - 0.35), f.at(0.0, TOP + 0.04, FRONT + 0.55), 0.14, Blocks.STRIPPED_SPRUCE_LOG);
      for (int s = -1; s <= 1; s += 2) {
         // the side towards the wind has lost a strip
         int gone = s == (n % 2 == 0 ? 1 : -1) ? 3 + n % 4 : -1;
         for (int k = 0; k < stripes; k++) {
            double v = BACK + one * k, low = 0.16 * Math.sin(Math.PI * (k + 0.5) / stripes);
            double[] us = {0.0, 1.0, 2.0, WIDE};
            for (int i = 0; i < 3; i++) {
               Vec3 a = f.at(s * us[i], slope(us[i]) + 0.06 - low, v), b = f.at(s * us[i + 1], slope(us[i + 1]) + 0.06 - low, v);
               if (k == gone && i > 0) {
                  if (i == 1) { // what is left of it hangs in
                     c.sheet(a, f.way(0.0, 0.0, one * 0.55), f.way(-s * 0.06, -0.85, 0.05), of[k % of.length]);
                  }
                  continue;
               }
               c.sheet(a, f.way(0.0, 0.0, one), b.subtract(a), of[k % of.length]);
            }
            // the hem, of uneven length; here and there it is rolled up
            if (k != gone && (k * 7 + n) % 5 != 0) {
               c.sheet(f.at(s * WIDE, LOW + 0.06 - low, v), f.way(0.0, 0.0, one), f.way(s * 0.1, -0.45 - 0.14 * ((k * 3 + n) % 4), 0.0), of[(k + 1) % of.length]);
            }
         }
         // patches, sewn on a little askew
         for (int i = 0; i < 2; i++) {
            double u = 0.75 + i * 1.05, v = -1.9 + ((n * 13 + i * 29 + (s > 0 ? 7 : 0)) % 10) * 0.36;
            if (gone >= 0 && Math.abs(v - (BACK + one * gone)) < 1.3) {
               v -= 1.9;
            }
            Vec3 a = f.at(s * u, slope(u) - 0.02, v), b = f.at(s * (u + 0.62), slope(u + 0.62) - 0.02, v + 0.09);
            c.sheet(a.add(0.0, 0.05, 0.0), f.way(0.0, 0.0, 0.62), b.subtract(a), PATCH[(n + i * 2 + (s > 0 ? 1 : 0)) % PATCH.length]);
         }
         // ropes and pegs
         for (double v : new double[] {BACK + 0.15, 0.2, FRONT - 0.15}) {
            c.stay(f.at(s * (WIDE - 0.05), LOW + 0.06, v), f.out(s * (WIDE + 1.25), 0.02, v + (v < 0 ? -0.35 : 0.25)));
         }
      }
      c.stay(f.at(0.0, TOP, FRONT + 0.5), f.out(0.25, 0.02, FRONT + 2.5));
      c.stay(f.at(0.0, TOP, BACK - 0.3), f.out(-0.2, 0.02, BACK - 2.0));
      // the back: strips, longer towards the middle
      for (int i = 0; i < 10; i++) {
         double u = -WIDE + 0.08 + i * (2.0 * WIDE - 0.16) / 10.0, mid = u + 0.28, high = slope(mid);
         c.sheet(f.at(u, high, BACK + 0.06), f.way((2.0 * WIDE - 0.16) / 10.0, 0.0, 0.0), f.way(0.0, -high + 0.06 + 0.1 * (i * 3 % 3), -0.04), of[(i + 2) % of.length]);
      }
      // the front: one flap let down, the other thrown back over the slope
      int shut = n % 2 == 0 ? -1 : 1;
      for (int i = 0; i < 4; i++) {
         double u = shut * (WIDE - 0.1 - i * 0.56), mid = u - shut * 0.28, high = slope(mid);
         c.sheet(f.at(u, high, FRONT - 0.04), f.way(-shut * 0.56, 0.0, 0.0), f.way(0.0, -high + 0.08 + 0.07 * (i % 3), 0.1 + 0.05 * i), of[(i + 1) % of.length]);
      }
      for (int i = 0; i < 2; i++) {
         double u = -shut * (WIDE - 0.1 - i * 0.5), high = slope(u + shut * 0.25);
         c.sheet(f.at(u, high, FRONT - 0.04), f.way(shut * 0.5, 0.0, 0.0), f.way(-shut * 0.25, -high * (i == 0 ? 0.9 : 0.62), 0.22), of[(i + 3) % of.length]);
      }
   }

   /** The pole has broken: the cloth runs from the post in the back down to the ground, and has lain so for years. */
   private static void fallen(Chapter4Cloth c, Frame f, int n) {
      Block[] of = dye(n);
      double peak = -2.9;
      c.pole(f.at(0.0, TOP, peak - 0.3), f.at(0.12, 1.35, 1.1), 0.14, Blocks.STRIPPED_SPRUCE_LOG);
      c.pole(f.at(0.5, 0.1, 1.5), f.at(-0.6, 0.12, 3.5), 0.14, Blocks.STRIPPED_SPRUCE_LOG);
      for (int s = -1; s <= 1; s += 2) {
         for (int k = 0; k < 8; k++) {
            double t = k / 8.0, v = peak + 0.75 * k, next = v + 0.77;
            double high = TOP - 2.05 * t * (1.0 + 0.45 * t), wide = WIDE - 0.25 * Math.sin(k * 1.7);
            if (k == 5 && s > 0) {
               continue; // torn right across
            }
            double mid = high * 0.52 - 0.08 * (k % 3);
            Vec3 a = f.at(s * 0.02, Math.max(0.12, high), v), b = f.at(s * wide * 0.52, Math.max(0.1, mid), v), d = f.at(s * wide, 0.06, v);
            Vec3 along = f.way(0.0, Math.max(0.12, TOP - 2.05 * (k + 1) / 8.0 * (1.0 + 0.45 * (k + 1) / 8.0)) - Math.max(0.12, high), next - v);
            c.sheet(a, along, b.subtract(a), of[k % of.length]);
            c.sheet(b, along.multiply(1.0, 0.5, 1.0), d.subtract(b), of[k % of.length]);
         }
         c.stay(f.at(s * 2.6, 0.45, peak + 0.2), f.out(s * 4.0, 0.02, peak - 0.3));
      }
      c.sheet(f.at(0.55, 1.6, -0.7), f.way(0.0, -0.18, 0.66), f.way(0.6, -0.42, 0.0), PATCH[n % PATCH.length]);
      c.rope(f.at(0.0, TOP, peak - 0.25), f.out(-0.9, 0.05, peak - 2.1), 0.5); // slack
   }

   // ---------------------------------------------------------------- what they live with

   private static BlockState lying(Block log, boolean x) {
      return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, x ? Direction.Axis.X : Direction.Axis.Z);
   }

   static void things(Chapter4Cloth c, Frame f, int n, double front, boolean inside) {
      double turn = f.side.x != 0.0 ? 0.0 : Math.PI / 2.0;
      // before the door: where one sits, what one cooks in
      int s = n % 2 == 0 ? 1 : -1;
      c.thing(f.out(s * 1.7, 0.0, front), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), 0.48, 0.42, 0.48, turn + 0.4);
      c.thing(f.out(s * 1.72, 0.42, front), Blocks.BROWN_WOOL.defaultBlockState(), 0.42, 0.06, 0.42, turn + 0.7);
      switch (n % 5) {
         case 0 -> { // washing that has been dry for a long time
            Vec3 a = f.at(s * 2.6, 2.05, 3.1), b = f.at(s * 2.9, 2.15, 6.6);
            c.pole(f.out(s * 2.9, -0.1, 6.6), f.at(s * 2.95, 2.3, 6.6), 0.11, Blocks.STRIPPED_OAK_LOG);
            c.pole(f.out(s * 2.6, -0.1, 3.1), f.at(s * 2.6, 2.2, 3.1), 0.11, Blocks.STRIPPED_OAK_LOG);
            c.washing(a, b, Blocks.WHITE_WOOL, Blocks.BLUE_TERRACOTTA, Blocks.LIGHT_GRAY_WOOL, Blocks.RED_TERRACOTTA);
         }
         case 1 -> { // firewood, split and piled, never lit
            for (int i = 0; i < 9; i++) {
               c.thing(f.out(s * (2.35 + i % 3 * 0.19 + (i / 3) * 0.06), i / 3 * 0.17, front - 0.2), lying(Blocks.SPRUCE_LOG, false), 0.17, 0.17, 0.72, turn + 0.02 * (i % 4));
            }
            c.thing(f.out(s * 0.75, 0.0, front + 0.7), Blocks.CAULDRON.defaultBlockState(), 0.5, 0.45, 0.5, turn + 0.3);
         }
         case 2 -> { // a pair of bags, packed
            c.thing(f.out(s * 0.95, 0.0, front + 0.2), Blocks.BROWN_TERRACOTTA.defaultBlockState(), 0.55, 0.5, 0.34, turn + 0.25);
            c.thing(f.out(s * 0.95, 0.5, front + 0.2), Blocks.RED_TERRACOTTA.defaultBlockState(), 0.57, 0.12, 0.3, turn + 0.25);
            c.thing(f.out(s * 0.35, 0.0, front + 0.45), Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState(), 0.42, 0.36, 0.3, turn - 0.2);
         }
         case 3 -> { // a table of a board on two stumps, laid for two
            double up = Math.max(f.out(s * 2.6, 0.0, front + 0.9).y, f.out(s * 2.6, 0.0, front + 2.0).y);
            c.thing(f.at(s * 2.6, up + 0.0, front + 0.9), Blocks.SPRUCE_LOG.defaultBlockState(), 0.34, 0.5, 0.34, turn);
            c.thing(f.at(s * 2.6, up + 0.0, front + 2.0), Blocks.SPRUCE_LOG.defaultBlockState(), 0.34, 0.5, 0.34, turn);
            c.thing(f.at(s * 2.6, up + 0.5, front + 1.45), Blocks.SPRUCE_PLANKS.defaultBlockState(), 0.6, 0.08, 1.7, turn);
            c.thing(f.at(s * 2.5, up + 0.58, front + 1.1), Blocks.FLOWER_POT.defaultBlockState(), 0.42, 0.42, 0.42, turn);
            c.thing(f.at(s * 2.7, up + 0.58, front + 1.85), Blocks.FLOWER_POT.defaultBlockState(), 0.42, 0.42, 0.42, turn + 0.5);
         }
         default -> { // a broom by the door: it has been swept
            c.pole(f.out(-s * 1.05, 0.3, front - 0.35), f.out(-s * 0.8, 1.55, front - 0.55), 0.06, Blocks.STRIPPED_OAK_LOG);
            c.thing(f.out(-s * 1.07, 0.0, front - 0.33), Blocks.HAY_BLOCK.defaultBlockState(), 0.28, 0.34, 0.14, turn);
            c.thing(f.out(s * 0.9, 0.0, front + 0.5), Blocks.DECORATED_POT.defaultBlockState(), 0.6, 0.6, 0.6, turn + 0.6);
         }
      }
      if (inside) { // a rug, a roll of blankets, a candle on the barrel's neighbour
         c.thing(f.at(-0.35, 0.0, 0.9), Blocks.LIGHT_GRAY_WOOL.defaultBlockState(), 1.3, 0.04, 1.9, turn + 0.05);
         c.thing(f.at(-1.75, 0.0, 0.2), Blocks.BROWN_WOOL.defaultBlockState(), 0.34, 0.32, 1.0, turn + 0.1);
         c.thing(f.at(-1.75, 0.07, 0.2), PATCH[n % PATCH.length].defaultBlockState(), 0.37, 0.3, 0.1, turn + 0.1);
         c.thing(f.at(-1.9, 0.0, -1.1), Blocks.SPRUCE_PLANKS.defaultBlockState(), 0.5, 0.4, 0.5, turn - 0.15);
         c.thing(f.at(-1.9, 0.4, -1.1), Blocks.CANDLE.defaultBlockState(), 0.9, 0.9, 0.9, turn);
      }
   }

   static Vec3 lies(ServerLevel level, BlockPos at, Vec3 flat) {
      return flat.add(0.0, ground(level, at, flat), 0.0);
   }

   /** Three poles over a cold hearth, and the kettle still on its chain. */
   private static void fire(ServerLevel level, BlockPos column, int n) {
      if (!awake(level, column)) {
         return;
      }
      int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, column.getX(), column.getZ());
      BlockPos at = null;
      for (int y = top + 1; y > top - 4 && at == null; y--) {
         at = level.getBlockState(column.atY(y)).is(net.minecraft.tags.BlockTags.CAMPFIRES) ? column.atY(y) : null;
      }
      AABB in = at == null ? null : new AABB(at).inflate(3.0);
      if (at == null || !level.getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, in, e -> e.getTags().contains("c4.cloth.hearth" + n)).isEmpty()) {
         return;
      }
      Chapter4Cloth c = new Chapter4Cloth();
      Vec3 mid = new Vec3(0.5, 0.0, 0.5), peak = mid.add(0.0, 2.05, 0.0);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2.0 * i / 3.0 + n;
         Vec3 foot = lies(level, at, mid.add(Math.cos(a) * 1.05, 0.0, Math.sin(a) * 1.05)).add(0.0, -0.05, 0.0);
         c.pole(foot, peak.add(peak.subtract(foot).normalize().scale(0.3)), 0.1, Blocks.STRIPPED_OAK_LOG);
      }
      c.hung(peak, 0.75, Blocks.CAULDRON.defaultBlockState(), 0.55, 0.4 + n);
      c.thing(lies(level, at, mid.add(1.6, 0.0, 0.4)), lying(Blocks.SPRUCE_LOG, false), 0.42, 0.4, 1.6, 0.1);
      c.thing(lies(level, at, mid.add(-0.6, 0.0, 1.7)), lying(Blocks.SPRUCE_LOG, true), 1.5, 0.4, 0.42, 0.15);
      c.thing(lies(level, at, mid.add(-0.6, 0.0, 1.7)).add(-0.3, 0.4, 0.0), Blocks.FLOWER_POT.defaultBlockState(), 0.42, 0.42, 0.42, 0.0);
      Chapter4Cloth.write(level, at, c, "hearth" + n, in);
   }

   // ---------------------------------------------------------------- the smithy on wheels, in the pass

   private static final String SMITHY = "smithy";
   /** From vale.mouth as it looks: ahead, and to its right. */
   static double ahead = 1.0, right = 9.0;

   /** Marrit has brought her forge: a wagon bed on four wheels, a fire in a box, an anvil, and a cloth over all of it. */
   static void smithy(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      var mouth = com.huntercampaign.places.Spots.get(level, "vale.mouth");
      if (EndingSpots.field != null || mouth == null || hunter.position().distanceTo(mouth.at()) > 160.0 || !awake(level, BlockPos.containing(mouth.at()))) {
         return;
      }
      AABB in = new AABB(BlockPos.containing(mouth.at())).inflate(26.0, 10.0, 26.0);
      if (!level.getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, in, e -> e.getTags().contains("c4.cloth." + SMITHY)).isEmpty()) {
         return;
      }
      var at = EndingSpots.by(level, mouth, ahead, right, 0.0F);
      BlockPos foot = BlockPos.containing(at.at());
      Chapter4Cloth c = new Chapter4Cloth();
      Vec3 o = new Vec3(0.5, 0.0, 0.5);
      // the bed, its long side towards the fire
      c.thing(o.add(0.0, 0.72, 0.0), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3.4, 0.14, 1.7, 0.0);
      c.thing(o.add(0.0, 0.58, 0.55), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), 3.6, 0.15, 0.15, 0.0);
      c.thing(o.add(0.0, 0.58, -0.55), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), 3.6, 0.15, 0.15, 0.0);
      for (int s = -1; s <= 1; s += 2) {
         c.thing(o.add(s * 1.66, 0.86, 0.0), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 0.08, 0.4, 1.7, 0.0);
         c.pole(o.add(s * 1.15, 0.52, -1.0), o.add(s * 1.15, 0.52, 1.0), 0.12, Blocks.STRIPPED_DARK_OAK_LOG);
         for (int z = -1; z <= 1; z += 2) {
            wheel(c, o.add(s * 1.15, 0.52, z * 0.98));
            c.pole(o.add(s * 1.6, 0.8, z * 0.78), o.add(s * 1.6, z > 0 ? 2.75 : 3.05, z * 0.78), 0.11, Blocks.STRIPPED_SPRUCE_LOG);
         }
      }
      c.thing(o.add(0.0, 0.86, -0.82), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3.4, 0.4, 0.07, 0.0);
      // the cloth, higher in the back
      c.cloth(new Vec3[] {o.add(-1.85, 3.12, -0.95), o.add(-1.85, 3.0, 0.0), o.add(-1.85, 2.72, 1.05), o.add(-1.85, 2.4, 1.2)}, new Vec3(3.7, 0.0, 0.0), 7, 0.13, Blocks.RED_WOOL, Blocks.WHITE_WOOL);
      // the fire in its box, and its pipe
      c.thing(o.add(-1.0, 0.86, -0.2), Blocks.BRICKS.defaultBlockState(), 0.9, 0.62, 0.9, 0.0);
      c.thing(o.add(-1.0, 1.44, -0.2), Blocks.MAGMA_BLOCK.defaultBlockState(), 0.68, 0.07, 0.68, 0.0);
      c.thing(o.add(-1.0, 1.48, -0.55), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 0.9, 0.75, 0.16, 0.0);
      c.thing(o.add(-1.0, 2.2, -0.62), Blocks.POLISHED_BASALT.defaultBlockState(), 0.24, 1.6, 0.24, 0.0);
      c.thing(o.add(-0.38, 0.86, -0.35), Blocks.COAL_BLOCK.defaultBlockState(), 0.34, 0.24, 0.45, 0.3);
      // the anvil on its block, a bench, and tools along the beam
      c.thing(o.add(0.35, 0.86, 0.05), Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 0.52, 0.34, 0.52, 0.0);
      c.thing(o.add(0.35, 1.2, 0.05), Blocks.ANVIL.defaultBlockState(), 0.78, 0.7, 0.78, 0.0);
      c.thing(o.add(1.2, 0.86, -0.3), Blocks.BARREL.defaultBlockState(), 0.62, 0.68, 0.62, 0.1);
      c.thing(o.add(1.2, 1.54, -0.3), Blocks.LANTERN.defaultBlockState(), 0.9, 0.9, 0.9, 0.2);
      c.pole(o.add(-1.6, 2.55, 0.8), o.add(1.6, 2.55, 0.8), 0.07, Blocks.STRIPPED_SPRUCE_LOG);
      for (int i = 0; i < 4; i++) {
         Vec3 h = o.add(-0.5 + i * 0.52, 2.55, 0.8);
         c.pole(h.subtract(0.0, 0.62 + 0.08 * (i % 2), 0.0), h, 0.045, Blocks.STRIPPED_OAK_LOG);
         c.thing(h.subtract(0.0, 0.74 + 0.08 * (i % 2), 0.0), Blocks.IRON_BLOCK.defaultBlockState(), i % 2 == 0 ? 0.24 : 0.13, 0.12, 0.1, 0.0);
      }
      // the shaft lies on the ground, and steps go up
      c.pole(o.add(1.7, 0.62, 0.35), o.add(3.3, 0.08, 0.35), 0.1, Blocks.STRIPPED_SPRUCE_LOG);
      c.pole(o.add(1.7, 0.62, -0.35), o.add(3.3, 0.08, -0.35), 0.1, Blocks.STRIPPED_SPRUCE_LOG);
      c.thing(o.add(0.9, 0.0, 1.25), Blocks.SPRUCE_PLANKS.defaultBlockState(), 0.8, 0.36, 0.42, 0.0);
      c.thing(o.add(-0.7, 0.0, 1.5), Blocks.CAULDRON.defaultBlockState(), 0.6, 0.55, 0.6, 0.2);
      Chapter4Cloth.write(level, foot, c, SMITHY, in);
      BlockPos light = foot.above(2);
      if (level.getBlockState(light).isAir()) {
         level.setBlock(light, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 12), 2);
      }
   }


   private static void wheel(Chapter4Cloth c, Vec3 hub) {
      int n = 12;
      double r = 0.48;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2.0 * i / n, b = Math.PI * 2.0 * (i + 1) / n;
         c.pole(hub.add(Math.cos(a) * r, Math.sin(a) * r, 0.0), hub.add(Math.cos(b) * r, Math.sin(b) * r, 0.0), 0.1, Blocks.DARK_OAK_PLANKS);
      }
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * i / 4.0;
         c.pole(hub.add(-Math.cos(a) * r, -Math.sin(a) * r, 0.0), hub.add(Math.cos(a) * r, Math.sin(a) * r, 0.0), 0.06, Blocks.STRIPPED_SPRUCE_LOG);
      }
      c.pole(hub.add(0.0, 0.0, -0.1), hub.add(0.0, 0.0, 0.1), 0.18, Blocks.IRON_BLOCK);
   }

   // ---------------------------------------------------------------- the court of the Caravanserai

   private static final String COURT = "court";
   private static boolean full;

   /** Guests who got no room there either: a sail over four poles, and under it their beds, rolled up every morning. */
   static void court(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      var inn = com.huntercampaign.places.Spots.get(level, "ash.inn");
      if (full || EndingSpots.field != null || inn == null || hunter.position().distanceTo(inn.at()) > 200.0 || !awake(level, BlockPos.containing(inn.at()))) {
         return;
      }
      AABB in = new AABB(BlockPos.containing(inn.at())).inflate(30.0, 8.0, 30.0);
      if (!level.getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, in, e -> e.getTags().contains("c4.cloth." + COURT)).isEmpty()) {
         return;
      }
      BlockPos foot = room(level, BlockPos.containing(inn.at()), 16, 3, 2);
      if (foot == null) {
         full = true; // not looked for again before the game is started anew
         return;
      }
      Chapter4Cloth c = new Chapter4Cloth();
      Vec3 o = new Vec3(0.5, 0.0, 0.5);
      for (int s = -1; s <= 1; s += 2) {
         c.pole(lies(level, foot, o.add(s * 2.7, 0.0, -1.7)).add(0.0, -0.1, 0.0), o.add(s * 2.6, 3.1, -1.6), 0.13, Blocks.STRIPPED_SPRUCE_LOG);
         c.pole(lies(level, foot, o.add(s * 2.7, 0.0, 1.8)).add(0.0, -0.1, 0.0), o.add(s * 2.6, 2.5, 1.7), 0.13, Blocks.STRIPPED_SPRUCE_LOG);
         c.stay(o.add(s * 2.6, 3.05, -1.6), lies(level, foot, o.add(s * 3.5, 0.0, -2.9)));
         c.stay(o.add(s * 2.6, 2.45, 1.7), lies(level, foot, o.add(s * 3.5, 0.0, 2.9)));
         c.rope(o.add(s * 2.6, 3.05, -1.6), o.add(s * 2.6, 2.48, 1.7), 0.12);
      }
      c.cloth(new Vec3[] {o.add(-2.6, 3.06, -1.65), o.add(-2.6, 2.72, -0.5), o.add(-2.6, 2.46, 0.6), o.add(-2.6, 2.45, 1.75), o.add(-2.6, 2.05, 1.85)}, new Vec3(5.2, 0.0, 0.0), 9, 0.3,
         Blocks.BROWN_WOOL, Blocks.SMOOTH_SANDSTONE, Blocks.LIGHT_GRAY_WOOL, Blocks.SMOOTH_SANDSTONE);
      for (int i = 0; i < 4; i++) { // four places, three rolled up, one made
         double x = -1.95 + i * 1.25;
         Vec3 bed = lies(level, foot, o.add(x, 0.0, -0.6));
         if (i == 2) {
            c.thing(bed.add(0.0, 0.0, 0.3), Blocks.LIGHT_GRAY_WOOL.defaultBlockState(), 0.85, 0.09, 1.9, 0.04);
            c.thing(bed.add(0.0, 0.09, 0.55), Blocks.RED_TERRACOTTA.defaultBlockState(), 0.87, 0.06, 1.2, 0.07);
            c.thing(bed.add(0.0, 0.09, -0.42), Blocks.WHITE_WOOL.defaultBlockState(), 0.6, 0.14, 0.32, -0.05);
         } else {
            c.thing(bed, (i == 0 ? Blocks.GRAY_WOOL : i == 1 ? Blocks.BROWN_WOOL : Blocks.LIGHT_GRAY_WOOL).defaultBlockState(), 0.95, 0.34, 0.36, 0.1 * i);
            c.thing(bed.add(-0.2, -0.01, 0.0), PATCH[i].defaultBlockState(), 0.09, 0.37, 0.39, 0.1 * i);
            c.thing(bed.add(0.2, -0.01, 0.0), PATCH[i].defaultBlockState(), 0.09, 0.37, 0.39, 0.1 * i);
         }
      }
      c.thing(lies(level, foot, o.add(-2.0, 0.0, 1.0)), Blocks.BROWN_TERRACOTTA.defaultBlockState(), 0.55, 0.5, 0.34, 0.5);
      c.thing(lies(level, foot, o.add(1.9, 0.0, 1.1)), Blocks.DECORATED_POT.defaultBlockState(), 0.6, 0.6, 0.6, 0.3);
      c.thing(lies(level, foot, o.add(1.2, 0.0, 1.35)), Blocks.FLOWER_POT.defaultBlockState(), 0.45, 0.45, 0.45, 0.0);
      c.hung(o.add(0.0, 2.35, 0.2), 0.3, Blocks.LANTERN.defaultBlockState(), 0.9, 0.3);
      Chapter4Cloth.write(level, foot, c, COURT, in);
      BlockPos light = foot.above(2);
      if (level.getBlockState(light).isAir()) {
         level.setBlock(light, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 11), 2);
      }
   }

   /** The nearest open and nearly level ground of this size, but not where one walks or sits. */
   private static BlockPos room(ServerLevel level, BlockPos about, int far, int wide, int deep) {
      for (int r = 5; r <= far; r++) {
         for (int a = -r; a <= r; a++) {
            for (int b = -r; b <= r; b++) {
               if (Math.max(Math.abs(a), Math.abs(b)) != r) {
                  continue;
               }
               BlockPos at = about.offset(a, 0, b);
               if (open(level, at, wide + 1, deep + 1)) {
                  return at;
               }
            }
         }
      }
      return null;
   }

   private static boolean open(ServerLevel level, BlockPos at, int wide, int deep) {
      var fire = com.huntercampaign.places.Spots.get(level, "ash.fire");
      if (fire != null && fire.at().distanceTo(Vec3.atBottomCenterOf(at)) < 7.0) {
         return false;
      }
      for (int x = -wide; x <= wide; x++) {
         for (int z = -deep; z <= deep; z++) {
            for (int y = 1; y <= 4; y++) {
               if (!level.getBlockState(at.offset(x, y, z)).isAir()) {
                  return false;
               }
            }
            BlockPos p = at.offset(x, 0, z);
            var on = level.getBlockState(p);
            if (!on.getFluidState().isEmpty() || on.hasBlockEntity() || on.getCollisionShape(level, p).isEmpty() && level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) {
               return false;
            }
         }
      }
      return true;
   }
}
