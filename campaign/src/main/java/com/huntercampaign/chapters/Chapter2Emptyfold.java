package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter2Kit.chance;
import static com.huntercampaign.chapters.Chapter2Kit.far;
import static com.huntercampaign.chapters.Chapter2Kit.flap;
import static com.huntercampaign.chapters.Chapter2Kit.lid;
import static com.huntercampaign.chapters.Chapter2Kit.log;
import static com.huntercampaign.chapters.Chapter2Kit.mix;
import static com.huntercampaign.chapters.Chapter2Kit.noise;
import static com.huntercampaign.chapters.Chapter2Kit.ramp;
import static com.huntercampaign.chapters.Chapter2Kit.slab;
import static com.huntercampaign.chapters.Chapter2Kit.stair;
import static com.huntercampaign.chapters.Chapter2Kit.under;

import com.huntercampaign.chapters.Chapter2Kit.Stuff;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Emptyfold: ten white houses under straw around a green, the long barn behind them, one table for the whole village. With it the
 * last stretch of the road there: the plank, the man in the field, the milestone, the rise. Everything lies west to east.
 */
final class Chapter2Emptyfold {
   /** The middle of the green, in the land of seed 3220. */
   static final BlockPos MIDDLE = new BlockPos(-25085, 67, 1314);
   /** What the drawing reaches, from the middle. */
   static final int FROM_X = -80, TO_X = 110, FROM_Z = -360, TO_Z = 60;

   /** Whether the drawing comes near this place. */
   static boolean touches(double x, double z, double by) {
      return Math.abs(x) < 66 + by && Math.abs(z) < 52 + by || far(x, z, ROAD) < 6 + by || far(x, z, ON) < 6 + by || x > -26 - by && x < 6 + by && z > -244 - by && z < -212 + by;
   }
   private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;
   /** How far the village ground reaches, as half lengths. */
   private static final double WIDE = 47.0, DEEP = 37.0;
   private static final Stuff DAUB = mix(Blocks.MUSHROOM_STEM, Blocks.CALCITE, Blocks.CALCITE, Blocks.CALCITE, Blocks.MUSHROOM_STEM);
   private static final Stuff FOOT = mix(Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE);
   private static final Stuff PATH = (x, y, z) -> (noise(x, 1, z, 3.0) * 0.7 + chance(x, 1, z) * 0.3 > 0.68 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH).defaultBlockState();
   private static final Stuff HAY = (x, y, z) -> Blocks.HAY_BLOCK.defaultBlockState();
   private static final Stuff BRICK = mix(Blocks.BRICKS, Blocks.BRICKS, Blocks.GRANITE);
   /** The road from the plank to the village and out of it again, inwards. */
   private static final double[] ROAD = {-42, -345, -40, -330, -34, -296, -24, -262, -30, -228, -40, -196, -34, -164, -22, -142, -16, -128, -16, -58, -28, -50, -42, -42, -53, -28, -56, -10, -46, 2, -24, 2};
   /** Over the lake: all of the north of the village is water. */
   private static final double[] BRIDGE = {-16, -132, -16, -54};
   private static final int DECK = -1;
   private static final double[] ON = {24, 2, 52, 2, 74, -4, 96, 0};
   private final Chapter2Kit k;
   /** The trodden blocks of the roads. */
   private final it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet path = new it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet();

   private Chapter2Emptyfold(Chapter2Kit k) {
      this.k = k;
   }

   static void build(ServerLevel level, BlockPos middle) {
      Chapter2Ahead.chunks(middle).forEach(chunk -> level.getChunk(chunk.x, chunk.z));
      java.util.Deque<Runnable> work = work(level, middle);
      while (!work.isEmpty()) {
         work.poll().run();
      }
   }

   /** All of the building in small pieces, one after the other; the pieces that put it into the land are added once it is drawn. */
   static java.util.Deque<Runnable> work(ServerLevel level, BlockPos middle) {
      java.util.Deque<Runnable> work = new java.util.ArrayDeque<>();
      Chapter2Emptyfold[] e = new Chapter2Emptyfold[1];
      Slope[] slopes = new Slope[2];
      work.add(() -> e[0] = new Chapter2Emptyfold(new Chapter2Kit(level, "emptyfold", middle, (x, z, natural) -> shape(slopes, x, z, natural))));
      work.add(() -> slopes[0] = new Slope(e[0].k, ROAD));
      work.add(() -> slopes[1] = new Slope(e[0].k, ON));
      for (int x = -66; x <= 66; x += 6) {
         int from = x;
         work.add(() -> e[0].ground(from, Math.min(from + 5, 66)));
      }
      work.add(() -> e[0].road(ROAD));
      work.add(() -> e[0].road(ON));
      work.add(() -> e[0].bridge());
      work.add(() -> e[0].table());
      work.add(() -> e[0].houses());
      work.add(() -> e[0].barn());
      work.add(() -> e[0].well());
      work.add(() -> e[0].camp());
      work.add(() -> e[0].fields());
      work.add(() -> e[0].stops());
      work.add(() -> e[0].steps());
      work.add(() -> e[0].dress());
      work.add(() -> work.addAll(e[0].k.jobs()));
      work.add(() -> work.add(() -> e[0].people()));
      return work;
   }

   private static int shape(Slope[] slopes, int x, int z, int natural) {
      double r = Math.hypot(x / WIDE, z / DEEP);
      for (Slope slope : slopes) {
         if (slope != null) {
            natural = slope.at(x, z, natural);
         }
      }
      double by = far(x, z, BRIDGE);
      if (by < 9.0) { // the banks rise to the bridge
         natural = Math.max(natural, (int)Math.round(DECK - Math.max(0.0, by - 3.0) * 0.7));
      }
      return (int)Math.round(Math.max(natural, r < 1.2 ? -2 : -99) * ramp(1.0, 1.35, r));
   }

   /** How high a road lies along its way: the land's own rise and fall, drawn out so that it never climbs more than one block in three. */
   private static final class Slope {
      private final double[] line, high;

      Slope(Chapter2Kit k, double[] line) {
         this.line = line;
         double all = 0.0;
         for (int i = 0; i + 3 < line.length; i += 2) {
            all += Math.hypot(line[i + 2] - line[i], line[i + 3] - line[i + 1]);
         }
         int n = (int)all + 1;
         double[] raw = new double[n];
         int i = 0;
         double gone = 0.0;
         for (int s = 0; s < n; s++) {
            double by = Math.hypot(line[i + 2] - line[i], line[i + 3] - line[i + 1]);
            while (s - gone > by && i + 5 < line.length) {
               gone += by;
               i += 2;
               by = Math.hypot(line[i + 2] - line[i], line[i + 3] - line[i + 1]);
            }
            double t = Math.min(1.0, (s - gone) / by);
            int x = (int)Math.floor(line[i] + (line[i + 2] - line[i]) * t), z = (int)Math.floor(line[i + 1] + (line[i + 3] - line[i + 1]) * t);
            raw[s] = far(x, z, BRIDGE) < 5.0 ? DECK : k.wet(x, z) ? k.water(x, z) + 1 : k.raw(x, z);
         }
         double[] soft = new double[n];
         for (int s = 0; s < n; s++) {
            double sum = 0.0, many = 0.0;
            for (int a = Math.max(0, s - 9); a <= Math.min(n - 1, s + 9); a++) {
               double w = 10.0 - Math.abs(a - s);
               sum += raw[a] * w;
               many += w;
            }
            soft[s] = sum / many;
         }
         for (int s = 1; s < n; s++) {
            soft[s] = Math.max(soft[s], soft[s - 1] - 0.33);
         }
         for (int s = n - 2; s >= 0; s--) {
            soft[s] = Math.max(soft[s], soft[s + 1] - 0.33);
         }
         this.high = soft;
      }

      int at(int x, int z, int natural) {
         double best = 1e9, along = 0.0, gone = 0.0;
         for (int i = 0; i + 3 < this.line.length; i += 2) {
            double ax = this.line[i], az = this.line[i + 1], bx = this.line[i + 2] - ax, bz = this.line[i + 3] - az, by = Math.hypot(bx, bz);
            double t = Math.max(0.0, Math.min(1.0, ((x - ax) * bx + (z - az) * bz) / (by * by))), far = Math.hypot(x - ax - t * bx, z - az - t * bz);
            if (far < best) {
               best = far;
               along = gone + t * by;
            }
            gone += by;
         }
         if (best > 9.0) {
            return natural;
         }
         double road = this.high[(int)Math.min(this.high.length - 1, Math.round(along))];
         return (int)Math.round(road + (natural - road) * ramp(3.0, 9.0, best));
      }
   }

   /** Where the road climbs it goes by steps. */
   private void steps() {
      for (long key : this.path) {
         int x = BlockPos.getX(key), z = BlockPos.getZ(key), g = this.k.g(x, z);
         for (Direction down : Direction.Plane.HORIZONTAL) {
            int low = this.k.g(x + down.getStepX(), z + down.getStepZ()), high = this.k.g(x - down.getStepX(), z - down.getStepZ());
            if (low == g - 1 && high >= g && this.path.contains(Chapter2Kit.key(x + down.getStepX(), 0, z + down.getStepZ())) && this.k.free(x, g + 1, z)) {
               this.k.set(x, g, z, stair(Blocks.MUD_BRICK_STAIRS, down.getOpposite()));
               break;
            }
         }
      }
   }

   // ---------------------------------------------------------------- the ground

   private static double reach(double x, double z) {
      return Math.hypot(x / WIDE, z / DEEP);
   }

   /** The ring of trodden earth around the green. */
   private static double ring(double x, double z) {
      double r = Math.hypot(x / 26.5, (z - 2) / 11.5);
      return Math.abs(r - 1.0) * 14.0 + (noise(x, 0, z, 4) - 0.5) * 1.6;
   }

   private void ground(int from, int to) {
      for (int x = from; x <= to; x++) {
         for (int z = -52; z <= 52; z++) {
            double r = reach(x, z);
            if (r > 1.35 || r > 1.03 && this.k.wet(x, z)) {
               continue;
            }
            this.k.ground(x, z);
            if (r < 1.0) {
               double rag = (noise(x + 40, 3, z, 3) - 0.5) * 1.2;
               if (ring(x, z) < 1.5 || Math.abs(z - 2) < 1.9 + rag && Math.abs(x) > 24) {
                  this.k.set(x, this.k.g(x, z), z, PATH);
                  this.k.keep(x, z);
               }
            }
         }
      }
   }

   private void road(double[] line) {
      double x0 = 1e9, x1 = -1e9, z0 = 1e9, z1 = -1e9;
      for (int i = 0; i < line.length; i += 2) {
         x0 = Math.min(x0, line[i]);
         x1 = Math.max(x1, line[i]);
         z0 = Math.min(z0, line[i + 1]);
         z1 = Math.max(z1, line[i + 1]);
      }
      for (int x = (int)x0 - 4; x <= x1 + 4; x++) {
         for (int z = (int)z0 - 4; z <= z1 + 4; z++) {
            double far = far(x, z, line) + (noise(x, 9, z, 4) - 0.5) * 1.2;
            if (far > 3.2 || reach(x, z) < 1.0) {
               continue;
            }
            if (this.k.wet(x, z)) {
               if (far < 2.0 && far(x, z, BRIDGE) > 6.0) { // where a stream crosses: planks
                  int g = Math.max(this.k.g(x, z), this.bank(x, z));
                  this.k.set(x, g, z, slab(Blocks.SPRUCE_SLAB, true));
                  this.k.clear(x, z, g + 1);
                  this.k.keep(x, z);
               }
               continue;
            }
            this.k.ground(x, z);
            if (far < 1.7) {
               this.k.set(x, this.k.g(x, z), z, PATH);
               this.path.add(Chapter2Kit.key(x, 0, z));
            }
            this.k.keep(x, z);
         }
      }
   }

   /** The long bridge over the lake, on posts that stand on its ground. "The bridge is sound." */
   private void bridge() {
      int cx = (int)BRIDGE[0], from = 999, to = -999;
      for (int z = (int)BRIDGE[1]; z <= BRIDGE[3]; z++) {
         for (int x = cx - 2; x <= cx + 2; x++) {
            if (this.k.wet(x, z)) {
               from = Math.min(from, z);
               to = Math.max(to, z);
            }
         }
      }
      for (int x = cx - 7; x <= cx + 7; x++) { // no tree before the end of it
         for (int z = to; z <= to + 8; z++) {
            if (!this.k.wet(x, z) && !this.k.kept(x, z)) {
               this.k.ground(x, z);
            }
         }
      }
      for (int z = from - 1; z <= to + 1; z++) {
         for (int x = cx - 3; x <= cx + 3; x++) {
            boolean side = Math.abs(x - cx) == 3, post = Math.floorMod(z - from, 6) == 0;
            this.k.clear(x, z, DECK + 1);
            this.k.keep(x, z);
            if (side) {
               this.k.set(x, DECK, z, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
               if (post) {
                  for (int y = Math.min(this.k.raw(x, z), DECK); y <= DECK + 1; y++) {
                     this.k.set(x, y, z, Blocks.SPRUCE_LOG);
                  }
                  this.k.set(x, DECK + 2, z, slab(Blocks.SPRUCE_SLAB, false));
               } else {
                  this.k.set(x, DECK + 1, z, Blocks.SPRUCE_FENCE);
               }
            } else {
               this.k.set(x, DECK, z, chance(x, 2, z) < 0.12 ? slab(Blocks.DARK_OAK_SLAB, true) : slab(Blocks.SPRUCE_SLAB, true));
               if (post) {
                  this.k.set(x, DECK - 1, z, log(Blocks.SPRUCE_LOG, Direction.Axis.X));
               }
            }
         }
      }
   }

   /** The height of the nearest dry ground. */
   private int bank(int x, int z) {
      for (int a = 1; a < 8; a++) {
         for (Direction way : Direction.Plane.HORIZONTAL) {
            if (!this.k.wet(x + way.getStepX() * a, z + way.getStepZ() * a)) {
               return this.k.g(x + way.getStepX() * a, z + way.getStepZ() * a);
            }
         }
      }
      return 0;
   }

   // ---------------------------------------------------------------- a thing drawn with its front to the south, then turned

   private final class Turned {
      final int cx, cz;
      final Rotation turn;
      final float yaw;

      Turned(int cx, int cz, Direction front) {
         this.cx = cx;
         this.cz = cz;
         this.turn = front == S ? Rotation.NONE : front == W ? Rotation.CLOCKWISE_90 : front == N ? Rotation.CLOCKWISE_180 : Rotation.COUNTERCLOCKWISE_90;
         this.yaw = front.toYRot();
      }

      int x(int u, int v) {
         return this.cx + switch (this.turn) {
            case NONE -> u;
            case CLOCKWISE_90 -> -v;
            case CLOCKWISE_180 -> -u;
            default -> v;
         };
      }

      int z(int u, int v) {
         return this.cz + switch (this.turn) {
            case NONE -> v;
            case CLOCKWISE_90 -> u;
            case CLOCKWISE_180 -> -v;
            default -> -u;
         };
      }

      @SuppressWarnings("deprecation")
      void set(int u, int y, int v, BlockState s) {
         k.set(this.x(u, v), y, this.z(u, v), s.rotate(this.turn));
      }

      void set(int u, int y, int v, Block b) {
         this.set(u, y, v, b.defaultBlockState());
      }

      void set(int u, int y, int v, Stuff s) {
         int x = this.x(u, v), z = this.z(u, v);
         k.set(x, y, z, s.at(x, y, z));
      }

      void spot(String name, int u, double y, int v, float yaw) {
         k.spot(name, this.x(u, v), y, this.z(u, v), this.yaw + yaw);
      }

      // ---- what houses are made of

      /** Straw: steps outside, bales inside, a bound ridge. a, d: half of the walls; top: where the eaves lie. */
      void roof(int a, int d, int top, int over) {
         for (int u = -a - over; u <= a + over; u++) {
            boolean edge = Math.abs(u) == a + over;
            for (int v = -d - 1; v <= d + 1; v++) {
               int up = d + 1 - Math.abs(v), y = top + up;
               if (v == 0) {
                  this.set(u, y, v, log(Blocks.HAY_BLOCK, Direction.Axis.X));
                  this.set(u, y + 1, v, edge || Math.floorMod(u, 3) == 0 ? slab(Blocks.SPRUCE_SLAB, false) : slab(Blocks.BAMBOO_MOSAIC_SLAB, false));
                  continue;
               }
               Direction in = v < 0 ? S : N;
               boolean worn = chance(this.x(u, v), y, this.z(u, v)) < 0.2;
               this.set(u, y, v, edge ? stair(Blocks.SPRUCE_STAIRS, in) : worn ? Blocks.HAY_BLOCK.defaultBlockState() : stair(Blocks.BAMBOO_MOSAIC_STAIRS, in));
               if (up > 0) {
                  this.set(u, y - 1, v, edge ? under(Blocks.SPRUCE_STAIRS, in.getOpposite()) : Blocks.HAY_BLOCK.defaultBlockState());
               }
            }
         }
      }

      /** Four walls of daub between posts on a stone foot, gables and all; the floor inside. */
      void walls(int a, int d, int top, int bay, Block floor) {
         for (int u = -a; u <= a; u++) {
            for (int v = -d; v <= d; v++) {
               boolean gable = Math.abs(u) == a, side = Math.abs(v) == d;
               if (!gable && !side) {
                  this.set(u, 0, v, floor);
                  for (int y = 1; y < top + d + 1 - Math.abs(v); y++) {
                     this.set(u, y, v, Blocks.AIR);
                  }
                  continue;
               }
               this.set(u, 0, v, FOOT);
               boolean post = gable && side || side && Math.floorMod(u, bay) == 0 || gable && v == 0 || gable && top > 4 && Math.floorMod(v, bay) == 0;
               int high = gable ? top + d - Math.abs(v) : top;
               for (int y = 1; y <= high; y++) {
                  if (y == top) {
                     this.set(u, y, v, log(Blocks.STRIPPED_DARK_OAK_LOG, gable && !side ? Direction.Axis.Z : Direction.Axis.X));
                  } else if (post) {
                     this.set(u, y, v, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
                  } else if (y == 1) {
                     this.set(u, y, v, FOOT);
                  } else {
                     this.set(u, y, v, DAUB);
                  }
               }
            }
         }
      }

      void door(int u, int v, boolean open) {
         BlockState door = Blocks.WARPED_DOOR.defaultBlockState().setValue(DoorBlock.FACING, N).setValue(DoorBlock.OPEN, open).setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
         this.set(u, 0, v, Blocks.SPRUCE_PLANKS);
         this.set(u, 1, v, door);
         this.set(u, 2, v, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
      }

      /** A pane in a side wall with its blue shutters thrown open. */
      void window(int u, int v, boolean front) {
         Direction out = front ? S : N;
         int o = front ? 1 : -1;
         this.set(u, 2, v, Blocks.GLASS_PANE);
         for (int s = -1; s <= 1; s += 2) {
            this.set(u + s, 2, v + o, flap(Blocks.WARPED_TRAPDOOR, out));
         }
         this.set(u, 1, v + o, lid(Blocks.SPRUCE_TRAPDOOR, out, true));
         this.set(u, 2, v + o, chance(this.x(u, v), 5, this.z(u, v)) < 0.5 ? Blocks.POTTED_DEAD_BUSH : Blocks.POTTED_CORNFLOWER);
      }

      void bed(int u, int v, Direction head, Block bed) {
         this.set(u, 1, v, bed.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, BedPart.FOOT));
         this.set(u + head.getStepX(), 1, v + head.getStepZ(), bed.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, BedPart.HEAD));
      }

      /** A hearth against the left gable and its stack through the roof. */
      void hearth(int a, int d, int top, boolean burns) {
         int u = -a + 1, high = top + d + 3;
         for (int y = 1; y <= high; y++) {
            for (int v = -1; v <= 1; v++) {
               if (y > 3 && v != 0) {
                  continue;
               }
               this.set(u, y, v, BRICK);
            }
         }
         this.set(u, 0, 0, Blocks.BRICKS);
         this.set(u, 1, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, burns).setValue(CampfireBlock.FACING, E));
         this.set(u, 2, 0, burns ? Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 2) : Blocks.CAULDRON.defaultBlockState());
         this.set(u + 1, 0, 0, Blocks.BRICKS);
         this.set(u + 1, 3, 0, lid(Blocks.SPRUCE_TRAPDOOR, E, true));
         this.set(u + 1, 3, 1, lid(Blocks.SPRUCE_TRAPDOOR, E, true));
         this.set(u + 1, 3, -1, lid(Blocks.SPRUCE_TRAPDOOR, E, true));
         if (burns) { // the fire on the bale is what one sees from afar
            this.set(u, high - 1, 0, Blocks.HAY_BLOCK);
            this.set(u, high, 0, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
         } else {
            this.set(u, high, 0, Blocks.BRICK_WALL);
         }
      }
   }

   // ---------------------------------------------------------------- the houses

   private static final Block[] BEDS = {Blocks.BLUE_BED, Blocks.WHITE_BED, Blocks.LIGHT_BLUE_BED, Blocks.YELLOW_BED, Blocks.BROWN_BED};

   private void houses() {
      this.house(1, -25, -22, S, 5);
      this.house(2, -35, -9, E, 5);
      this.house(3, -35, 12, E, 4);
      this.house(4, -22, 24, N, 5); // Wat's
      this.house(5, -8, 25, N, 4);
      this.house(6, 7, 25, N, 5);
      this.house(10, 22, 24, N, 4);
      this.house(7, 35, 13, W, 4); // the shut door
      this.house(8, 35, -9, W, 5);
      this.house(9, 25, -22, S, 5);
   }

   private void house(int n, int cx, int cz, Direction front, int a) {
      Turned t = new Turned(cx, cz, front);
      int d = 4, top = 4, door = n % 2 == 0 ? 1 : -1;
      t.walls(a, d, top, a == 5 ? 5 : 4, n % 3 == 0 ? Blocks.PACKED_MUD : Blocks.SPRUCE_PLANKS);
      t.roof(a, d, top, 1);
      boolean burns = n == 4, shut = n == 7;
      t.hearth(a, d, top, burns);
      t.door(door, d, !shut);
      t.window(a - 2, d, true);
      t.window(-a + 2, d, true);
      t.window(2, -d, false);
      // a step, and the way to the ring
      t.set(door, 0, d + 1, Blocks.STONE_BRICKS);
      for (int v = d + 2; v < 20; v++) {
         int x = t.x(door, v), z = t.z(door, v);
         if (this.k.kept(x, z)) {
            break;
         }
         this.k.set(x, 0, z, PATH);
         this.k.keep(x, z);
         if (chance(x, 1, z) < 0.6) {
            this.k.set(t.x(door + 1, v), 0, t.z(door + 1, v), PATH);
         }
      }
      for (int u = -a - 1; u <= a + 1; u++) {
         for (int v = -d - 1; v <= d + 1; v++) {
            this.k.keep(t.x(u, v), t.z(u, v));
         }
      }
      this.rooms(t, n, a, d, shut);
      // behind it: wood, a bench, beans on sticks
      t.set(a - 1, 1, -d - 1, log(Blocks.OAK_LOG, Direction.Axis.Z));
      t.set(a - 2, 1, -d - 1, log(Blocks.OAK_LOG, Direction.Axis.Z));
      t.set(a - 1, 2, -d - 1, log(Blocks.OAK_LOG, Direction.Axis.Z));
      if (n % 2 == 1) {
         t.set(-a, 1, d + 1, Blocks.BARREL);
      } else {
         t.set(a, 1, d + 1, stair(Blocks.SPRUCE_STAIRS, N));
      }
      if (n == 4) {
         t.spot("c2.smoke", 1, 1, 0, 180);
         t.spot("c2.smoke.door", door, 1, d + 2, 180);
      }
      if (shut) {
         t.spot("c2.shut", door, 1, d + 2, 180);
         t.spot("c2.shut.in", 0, 1, 0, 180);
      }
   }

   private void rooms(Turned t, int n, int a, int d, boolean shut) {
      // the table, laid for those who live here
      for (int u = -1; u <= 0; u++) {
         t.set(u, 1, -1, slab(Blocks.SPRUCE_SLAB, true));
      }
      t.set(-1, 2, -1, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
      t.set(0, 2, -1, n == 4 ? Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true) : Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2));
      t.set(-1, 1, -2, stair(Blocks.SPRUCE_STAIRS, N));
      t.set(0, 1, -2, stair(Blocks.SPRUCE_STAIRS, N));
      t.set(n == 4 ? 0 : 1, 1, n == 4 ? 0 : -1, stair(Blocks.SPRUCE_STAIRS, n == 4 ? S : E));
      Block bed = BEDS[n % BEDS.length];
      t.bed(a - 1, -d + 2, N, bed);
      if (!shut) {
         t.bed(a - 2, -d + 2, N, bed);
      }
      t.set(a - 1, 1, 0, Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, W));
      t.set(-a + 1, 1, d - 1, Blocks.BARREL);
      t.set(-a + 1, 1, -d + 1, Blocks.DECORATED_POT);
      switch (n) {
         case 1 -> t.set(a - 1, 1, d - 1, Blocks.LOOM);
         case 2 -> t.set(a - 1, 1, d - 1, Blocks.SMOKER);
         case 3 -> t.set(a - 1, 1, d - 1, Blocks.FLETCHING_TABLE);
         case 5 -> t.set(a - 1, 1, d - 1, Blocks.COMPOSTER);
         case 6 -> {
            t.set(a - 1, 1, d - 1, Blocks.BOOKSHELF);
            t.set(a - 1, 2, d - 1, Blocks.BOOKSHELF);
         }
         case 8 -> t.set(a - 1, 1, d - 1, Blocks.CARTOGRAPHY_TABLE);
         case 9 -> t.set(a - 1, 1, d - 1, Blocks.NOTE_BLOCK);
         default -> t.set(a - 1, 1, d - 1, Blocks.CRAFTING_TABLE);
      }
      for (int u = 0; u <= 2; u++) {
         t.set(u, 1, 1, n % 2 == 0 ? Blocks.LIGHT_BLUE_CARPET : Blocks.YELLOW_CARPET);
      }
      if (shut) { // somebody was ill here for a long time
         t.set(a - 2, 1, -d + 1, slab(Blocks.SPRUCE_SLAB, true));
         t.set(a - 2, 2, -d + 1, Blocks.POTTED_DANDELION);
         t.set(a - 2, 1, -d + 2, stair(Blocks.SPRUCE_STAIRS, W));
         t.set(2, 1, -d + 1, Blocks.HAY_BLOCK);
      }
   }

   // ---------------------------------------------------------------- the barn

   private void barn() {
      Turned t = new Turned(0, -24, S);
      int a = 14, d = 8, top = 7;
      t.walls(a, d, top, 4, Blocks.PACKED_MUD);
      t.roof(a, d, top, 1);
      for (int y = 1; y <= 5; y++) {
         for (int u = -1; u <= 1; u++) {
            t.set(u, y, d, Blocks.AIR);
         }
         for (int s = -1; s <= 1; s += 2) {
            t.set(2 * s, y, d, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
            if (y < 5) { // the two leaves, slid aside
               t.set(3 * s, y, d + 1, flap(Blocks.WARPED_TRAPDOOR, S));
               t.set(4 * s, y, d + 1, flap(Blocks.WARPED_TRAPDOOR, S));
            }
         }
      }
      for (int u = -4; u <= 4; u++) {
         t.set(u, 5, d, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      }
      for (int u = -1; u <= 1; u++) {
         t.set(u, 0, d, Blocks.PACKED_MUD);
         for (int v = d + 1; v < 14; v++) {
            this.k.set(t.x(u, v), 0, t.z(u, v), PATH);
            this.k.keep(t.x(u, v), t.z(u, v));
         }
      }
      // slits high in the walls, and a round one in each gable
      for (int u : new int[]{-11, -9, -6, 6, 9, 11}) {
         for (int v = -d; v <= d; v += 2 * d) {
            t.set(u, 4, v, Blocks.SPRUCE_FENCE);
            t.set(u, 5, v, Blocks.SPRUCE_FENCE);
         }
      }
      for (int u = -a; u <= a; u += 2 * a) {
         for (int y = 10; y <= 11; y++) {
            t.set(u, y, -1, Blocks.GLASS_PANE);
            t.set(u, y, 1, Blocks.GLASS_PANE);
         }
      }
      // posts and beams
      for (int u = -8; u <= 8; u += 8) {
         for (int v = -4; v <= 4; v += 8) {
            if (u == 0 && v > 0) {
               continue;
            }
            for (int y = 1; y <= 11; y++) {
               t.set(u, y, v, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
            }
         }
         for (int v = -7; v <= 7; v++) {
            if (u < 0) {
               break; // the loft is there
            }
            t.set(u, 8, v, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
         }
         t.set(u, u < 0 ? 5 : 7, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      // the loft at the west end, where somebody has made himself a home
      for (int u = -a + 1; u <= -6; u++) {
         for (int v = -d + 1; v <= d - 1; v++) {
            t.set(u, 6, v, Blocks.SPRUCE_PLANKS);
            if (u == -6 && v != 3) {
               t.set(u, 7, v, Blocks.SPRUCE_FENCE);
            }
            double heap = noise(u, 2, v, 3) * 2.4 - 0.4 + (Math.abs(v) - 4) * 0.5;
            for (int y = 0; y < heap && Math.abs(v) > 2 && u < -8; y++) {
               t.set(u, 7 + y, v, HAY);
            }
         }
      }
      for (int y = 1; y <= 6; y++) {
         t.set(-6, y, 3, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Y));
         t.set(-5, y, 3, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, E));
      }
      t.set(-12, 7, 0, Blocks.BLUE_CARPET);
      t.set(-12, 7, 1, Blocks.BLUE_CARPET);
      t.set(-11, 7, -2, slab(Blocks.SPRUCE_SLAB, true));
      t.set(-11, 8, -2, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
      t.set(-12, 7, -2, Blocks.DECORATED_POT);
      // hay below, and the harvest cart
      for (int u = 5; u <= a - 1; u++) {
         for (int v = -d + 1; v <= d - 1; v++) {
            double heap = (u - 6) * 0.55 + noise(u, 7, v, 3) * 2.2 - 1.0 + (v < -2 ? 1 : 0);
            for (int y = 1; y <= heap && y < 7; y++) {
               if (this.k.free(t.x(u, v), y, t.z(u, v))) {
                  t.set(u, y, v, log(Blocks.HAY_BLOCK, chance(u, y, v) < 0.5 ? Direction.Axis.X : Direction.Axis.Z));
               }
            }
         }
      }
      t.set(-12, 1, -6, Blocks.BARREL);
      t.set(-11, 1, -6, Blocks.BARREL);
      t.set(-12, 2, -6, Blocks.BARREL);
      t.set(-10, 1, 6, Blocks.COMPOSTER);
      for (int u = -a - 1; u <= a + 1; u++) {
         for (int v = -d - 1; v <= d + 1; v++) {
            this.k.keep(t.x(u, v), t.z(u, v));
         }
      }
      t.spot("c2.barn", 0, 1, d + 2, 180);
      t.spot("c2.barn.in", 0, 1, 3, 180);
      t.spot("c2.barn.tess", 2, 1, 2, 90);
      t.spot("c2.ladder", -4, 1, 3, 90);
      t.spot("c2.loft", -8, 7, 2, 90);
      t.spot("c2.wat", -10, 7, 0, -90);
      for (int[] l : new int[][]{{-10, 10, 2}, {-7, 10, -2}}) { // daylight through the boards
         t.set(l[0], l[1], l[2], Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 10));
      }
      t.spot("c2.wat.down", -3, 1, 1, -45);
      t.spot("c2.wake", 1, 1, 0, 0);
   }

   // ---------------------------------------------------------------- the table

   private void table() {
      for (int x = -21; x <= 21; x++) {
         for (int z = 1; z <= 3; z++) {
            this.k.set(x, 1, z, Blocks.WHITE_WOOL);
         }
         int way = Math.floorMod(x, 6);
         this.k.set(x, 2, 2, way == 0 ? Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3) : way == 2 ? Blocks.FLOWER_POT.defaultBlockState()
            : way == 3 ? Blocks.LIGHT_BLUE_CARPET.defaultBlockState() : way == 4 && chance(x, 2, 2) < 0.5 ? Blocks.CAKE.defaultBlockState() : Blocks.LIGHT_BLUE_CARPET.defaultBlockState());
         if (Math.floorMod(x, 2) == 1) {
            continue;
         }
         int n = (x + 20) / 2 + 1;
         if (n < 1 || n > 21) {
            continue;
         }
         this.k.set(x, 2, 1, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
         this.k.set(x, 2, 3, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
         this.k.set(x, 1, -1, stair(chance(x, 0, 1) < 0.3 ? Blocks.OAK_STAIRS : Blocks.SPRUCE_STAIRS, N));
         this.k.set(x, 1, 5, stair(chance(x, 0, 5) < 0.3 ? Blocks.OAK_STAIRS : Blocks.SPRUCE_STAIRS, S));
         this.k.spot("c2.seat." + n, x, 1, -1, 0);
         this.k.spot("c2.seat." + (n + 21), x, 1, 5, 180);
      }
      for (int x = -22; x <= 22; x++) {
         for (int z = -1; z <= 5; z++) {
            this.k.keep(x, z);
         }
      }
      this.k.spot("c2.table", 0, 1, 8, 180);
      this.k.spot("c2.table.end", 23, 1, 7, 135);
      this.k.spot("c2.lodger", 0, 1, -6, 0);
      this.k.spot("c2.green", 0, 1, 9, 180);
      this.k.spot("c2.gate", -46, 1, 2, -90);
      this.k.spot("c2.east", 46, 1, 2, 90);
   }

   private void well() {
      int cx = -15, cz = 11;
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            boolean middle = x == 0 && z == 0;
            this.k.set(cx + x, 0, cz + z, middle ? Blocks.WATER.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
            if (!middle) {
               this.k.set(cx + x, 1, cz + z, x != 0 && z != 0 ? Blocks.COBBLESTONE : Blocks.COBBLESTONE_WALL);
            }
            this.k.keep(cx + x, cz + z);
         }
      }
      this.k.set(cx, -1, cz, Blocks.WATER);
      this.k.set(cx, -2, cz, Blocks.COBBLESTONE);
      for (int x = -1; x <= 1; x += 2) {
         for (int y = 2; y <= 3; y++) {
            this.k.set(cx + x, y, cz, Blocks.DARK_OAK_FENCE);
         }
         this.k.set(cx + x, 4, cz, stair(Blocks.BAMBOO_MOSAIC_STAIRS, x < 0 ? E : W));
      }
      this.k.set(cx, 4, cz, Blocks.HAY_BLOCK);
      this.k.set(cx, 3, cz, Blocks.CHAIN);
      this.k.set(cx, 5, cz, slab(Blocks.BAMBOO_MOSAIC_SLAB, false));
      this.k.set(cx + 2, 1, cz, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
      for (int x = -4; x <= 4; x++) { // swept
         for (int z = 2; z <= 3; z++) {
            this.k.set(cx + x, 0, cz - z, Math.floorMod(x, 2) == 0 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT);
         }
      }
      this.k.spot("c2.well", cx + 1, 1, cz - 3, 30);
   }

   // ---------------------------------------------------------------- the grey tents

   /** An old oak: boughs that rise, a loose crown, and lamps under it. */
   private void tree(int x, int z, int high, boolean lamps) {
      int g = this.k.g(x, z), top = g + high;
      BlockState leaf = Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
      for (int dx = -5; dx <= 5; dx++) {
         for (int dz = -5; dz <= 5; dz++) {
            for (int dy = -2; dy <= 4; dy++) {
               double r = Math.sqrt((dx * dx + dz * dz) / 21.0 + dy * dy / (dy < 0 ? 5.0 : 13.0)) + (noise(x + dx, dy, z + dz, 2.6) - 0.5) * 0.9;
               if (r < 0.9 && chance(x + dx, dy, z + dz) > 0.14) {
                  this.k.soft(x + dx, top + dy, z + dz, leaf);
               }
            }
         }
      }
      for (int y = 1; y <= high + 1; y++) {
         this.k.set(x, g + y, z, Blocks.OAK_WOOD);
      }
      for (Direction way : new Direction[]{E, N, W, S}) {
         if (chance(x, way.ordinal(), z) < 0.5) {
            this.k.set(x + way.getStepX(), g + 1, z + way.getStepZ(), Blocks.OAK_WOOD);
         }
         int from = top - 2 - (int)(chance(x, way.ordinal(), z) * 2);
         for (int n = 1; n <= 3; n++) {
            this.k.set(x + way.getStepX() * n, from + n / 2, z + way.getStepZ() * n, log(Blocks.OAK_WOOD, way.getAxis()));
         }
         if (lamps && way != N) {
            this.k.set(x + way.getStepX() * 3, from, z + way.getStepZ() * 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         }
      }
   }

   private void camp() {
      int cx = -52, cz = 16;
      // the fire's ground is laid level with its middle
      int g = this.k.g(cx, cz);
      if (g != 0) { // outside the level ground of the village: the whole camp stands on the height of the village edge
         g = 0;
      }
      for (int x = cx - 13; x <= cx + 13; x++) {
         for (int z = cz - 13; z <= cz + 13; z++) {
            double r = Math.hypot((x - cx) / 12.5, (z - cz) / 12.5);
            if (r > 1.0) {
               continue;
            }
            for (int y = Math.min(this.k.raw(x, z), 0) - 1; y < 0; y++) {
               this.k.set(x, y, z, Blocks.DIRT);
            }
            this.k.set(x, 0, z, r < 0.42 + (noise(x, 1, z, 3) - 0.5) * 0.3 ? PATH.at(x, 0, z) : Blocks.GRASS_BLOCK.defaultBlockState());
            this.k.clear(x, z, 1);
         }
      }
      this.k.set(cx, 1, cz, Blocks.CAMPFIRE);
      for (int[] s : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
         this.k.set(cx + s[0], 0, cz + s[1], Blocks.COBBLESTONE);
      }
      this.k.set(cx - 1, 1, cz - 1, Blocks.SPRUCE_FENCE);
      this.k.set(cx + 1, 1, cz - 1, Blocks.SPRUCE_FENCE);
      for (int[] s : new int[][]{{-3, 0}, {3, 0}}) {
         this.k.set(cx + s[0], 1, cz + s[1], log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z));
         this.k.set(cx + s[0], 1, cz + s[1] + 1, log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Z));
      }
      this.k.set(cx, 1, cz + 3, log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
      this.k.set(cx + 1, 1, cz + 3, log(Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
      Chapter2Tents.draw(this.k, cx, cz);
      this.tree(cx - 8, cz - 6, 8, true);
      this.tree(cx + 8, cz - 7, 7, true);
      this.k.set(cx - 5, 1, cz - 1, Blocks.BARREL);
      this.k.set(cx + 5, 1, cz - 1, Blocks.CRAFTING_TABLE);
      this.k.spot("emptyfold.home.1", cx - 2, 1, cz - 4, 0); // where whoever lives here goes at night
      this.k.spot("emptyfold.home.2", cx + 2, 1, cz - 4, 0);
      this.k.spot("emptyfold.square", cx, 1, cz - 5, 0);
      this.k.spot("c2.camp", cx, 1, cz - 4, 0);
      this.k.spot("c2.camp.1", cx + 2, 1, cz - 2, 45); // Greer
      this.k.spot("c2.camp.2", cx - 2, 1, cz + 1, -90); // the ploughman
      this.k.spot("c2.camp.3", cx + 2, 1, cz + 1, 90); // the lace girl
      this.k.spot("c2.camp.4", cx, 1, cz + 2, 180); // Tess
      this.k.spot("c2.camp.5", cx - 1, 1, cz - 3, 0); // the hunter
      for (int x = cx - 13; x <= cx + 13; x++) {
         for (int z = cz - 13; z <= cz + 13; z++) {
            if (Math.hypot(x - cx, z - cz) < 5) {
               this.k.keep(x, z);
            }
         }
      }
   }

   // ---------------------------------------------------------------- fields, and the stops of the road

   private void field(int x0, int z0, int x1, int z1) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            if (this.k.kept(x, z) || this.k.wet(x, z)) {
               continue;
            }
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
            this.k.ground(x, z);
            int g = this.k.g(x, z);
            if (edge) {
               if (chance(x, 4, z) > 0.18) {
                  this.k.set(x, g + 1, z, Blocks.OAK_FENCE);
               }
            } else {
               this.k.set(x, g, z, Math.floorMod(z, 2) == 0 ? Blocks.COARSE_DIRT : chance(x, 6, z) < 0.3 ? Blocks.ROOTED_DIRT : Blocks.PACKED_MUD);
            }
            this.k.keep(x, z);
         }
      }
   }

   private void straw(int n, int x, int z, float yaw) {
      if (!this.k.wet(x, z)) { // nobody stands in the lake
         this.k.spot("c2.straw." + n, x, this.k.g(x, z) + 1, z, yaw);
      }
   }

   private void fields() {
      this.field(8, -62, 28, -51);
      this.field(43, -28, 55, -8);
      this.field(42, 22, 54, 30);
      this.straw(1, 14, -57, 160);
      this.straw(2, 23, -55, 200);
      this.straw(3, 48, -22, 190);
      this.straw(4, 52, -12, -120);
      this.straw(5, 48, 26, -60);
   }

   private void stops() {
      // the plank on two barrels, across the road that comes down from the north
      int x = -35, z = -303, g = this.k.g(x, z);
      this.k.set(x - 2, g + 1, z, Blocks.BARREL);
      this.k.set(x + 2, g + 1, z, Blocks.BARREL);
      for (int b = -2; b <= 2; b++) {
         this.k.set(x + b, g + 2, z, slab(Blocks.SPRUCE_SLAB, false));
      }
      this.k.spot("c2.bar", x, this.k.g(x, z - 4) + 1, z - 4, 0);
      this.k.spot("c2.bar.man", x, this.k.g(x, z + 2) + 1, z + 2, 180);
      this.k.ground(x + 5, z + 5);
      this.k.ground(x + 4, z + 5);
      this.k.spot("c2.bar.horse", x + 4, this.k.g(x + 4, z + 5) + 1, z + 5, 150);
      this.k.spot("c2.bar.from", -40, this.k.g(-40, -336) + 1, -336, 0);
      // one field, one man
      for (int a = -28; a <= -23; a++) { // nothing in the way of the eye
         for (int b = -240; b <= -216; b++) {
            if (!this.k.wet(a, b)) {
               this.k.ground(a, b);
               if (chance(a, 7, b) < 0.2) {
                  this.k.set(a, this.k.g(a, b) + 1, b, Blocks.SHORT_GRASS);
               }
            }
         }
      }
      this.field(-22, -240, 2, -216);
      this.straw(0, -19, -228, 90);
      int sx = -35, sz = -228, sg = this.k.g(sx, sz);
      this.k.ground(sx, sz);
      this.k.sign(sx, sg + 1, sz, Blocks.SPRUCE_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, 12), "", "EMPTYFOLD", "< - -", "");
      this.k.spot("c2.field", -30, this.k.g(-30, -228) + 1, -228, 90);
      // the milestone with the niche
      int mx = -42, mz = -172, mg = this.k.g(mx, mz);
      for (int a = -2; a <= 2; a++) {
         for (int b = -1; b <= 3; b++) {
            this.k.ground(mx + a, mz + b);
            this.k.keep(mx + a, mz + b);
         }
      }
      this.k.set(mx, mg + 1, mz, Blocks.STONE_BRICKS);
      this.k.set(mx, mg + 2, mz, Blocks.CHISELED_STONE_BRICKS);
      this.k.set(mx, mg + 3, mz, slab(Blocks.STONE_BRICK_SLAB, false));
      this.k.set(mx + 1, mg + 1, mz, stair(Blocks.STONE_BRICK_STAIRS, W));
      this.k.set(mx - 1, mg + 1, mz, stair(Blocks.MOSSY_STONE_BRICK_STAIRS, E));
      this.tree(mx - 6, mz - 6, 7, false);
      this.k.spot("c2.stone", mx, this.k.g(mx, mz + 2) + 1, mz + 2, 180);
      // the head of the bridge: the village lies there over the water
      this.k.spot("c2.hill", -16, this.k.g(-16, -131) + 1, -131, 0);
   }

   /** The straw men of the fields: made anew each time. */
   private void people() {
      Chapter2Straw.clear(this.k.level, "field");
      Chapter2Straw.clear(this.k.level, "road");
      men(this.k.level);
   }

   /** The straw men of the fields, wherever one is missing and the land is awake: made in sleeping land they would be lost. */
   static void men(ServerLevel level) {
      Long middle = Chapter2Ground.of(level).middles.get("emptyfold");
      if (middle != null) {
         Chapter2Tents.stand(level, BlockPos.of(middle), -52, 16);
      }
      List<Chapter2Straw> there = new java.util.ArrayList<>(Chapter2Straw.of(level, "field"));
      there.addAll(Chapter2Straw.of(level, "road"));
      for (int n = 0; n <= 5; n++) {
         com.huntercampaign.places.Spots.Spot at = com.huntercampaign.places.Spots.get(level, "c2.straw." + n);
         if (at != null && level.isPositionEntityTicking(BlockPos.containing(at.at())) && there.stream().noneMatch(one -> one.distanceToSqr(at.at()) < 9.0)) {
            Chapter2Straw.make(level, at, 5, n % 2 == 0 ? Chapter2Straw.FIELD : Chapter2Straw.FIELD_OTHER, n == 0 ? "road" : "field");
         }
      }
   }

   // ---------------------------------------------------------------- what makes it lived in

   private void dress() {
      for (int x = -46; x <= 46; x++) {
         for (int z = -36; z <= 36; z++) {
            if (reach(x, z) > 0.98 || this.k.kept(x, z) || !this.k.free(x, 1, z) || Math.hypot(x / 25.0, (z - 2) / 10.5) < 1.0) {
               continue;
            }
            double c = chance(x, 8, z), n = noise(x, 8, z, 6);
            if (c < 0.10 + n * 0.3) {
               this.k.set(x, 1, z, c < 0.02 ? Blocks.CORNFLOWER : c < 0.04 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS);
            }
         }
      }
      // bales left standing where they were put down, two years ago, and quite fresh
      for (int[] b : new int[][]{{-19, -14}, {-18, -14}, {18, -14}, {28, 17}, {-27, 16}, {16, 15}}) {
         this.k.set(b[0], 1, b[1], log(Blocks.HAY_BLOCK, chance(b[0], 1, b[1]) < 0.5 ? Direction.Axis.X : Direction.Axis.Z));
      }
      this.k.set(-18, 2, -14, Blocks.HAY_BLOCK);
      // a cart
      for (int x = 19; x <= 21; x++) {
         this.k.set(x, 1, -12, x == 20 ? Blocks.SPRUCE_FENCE.defaultBlockState() : slab(Blocks.SPRUCE_SLAB, true));
         this.k.set(x, 2, -12, Blocks.HAY_BLOCK);
      }
      this.k.set(22, 1, -12, lid(Blocks.SPRUCE_TRAPDOOR, E, true));
      // lamps along the ring, unlit but for the one by Wat's door: nobody fills them
      for (int[] l : new int[][]{{-28, -3}, {28, -3}, {-28, 7}, {28, 7}}) {
         this.k.set(l[0], 1, l[1], Blocks.DARK_OAK_FENCE);
         this.k.set(l[0], 2, l[1], Blocks.DARK_OAK_FENCE);
         this.k.set(l[0], 3, l[1], Blocks.WHITE_CANDLE);
      }
      this.k.set(41, 1, 5, Blocks.HAY_BLOCK);
      this.k.spot("c2.dog", 42, 1, 4, -90);
      // what was thrown for him: in the long grass behind the sixth house
      this.k.spot("c2.ball", 11, 1, 32, 0);
   }
}
