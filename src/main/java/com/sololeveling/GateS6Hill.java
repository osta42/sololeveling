package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The hill of gate s6 (docs/gates/s6-thousand-swords.md, sections 2 to 4): how high it is, what it is made of, where the
 * 999 swords stand. One hill, open to the sky. North of the Round it goes on up to its top, south of it all the way down.
 */
final class GateS6Hill {
   /** How far the Round goes, and where its stair comes up. */
   static final double ROUND = 20.5;
   static final int SWORDS = 999, NEAR = 132;
   /** The empty place, in the Round. */
   static final double EMPTY_Z = -9;
   /** The highest feet stand on each place. */
   static final int FOOT = -27, YARD = -24, LOW = -18, HIGH = -11, SHOULDER = -4;
   private static final double END = 96;

   private GateS6Hill() {
   }

   static double h(int a, int b, int c) {
      return Sculpt.hash(a, b, c);
   }

   /** Smooth chance, about so many blocks from one hump to the next. */
   static double hump(double x, double z, double wide, int seed) {
      x /= wide;
      z /= wide;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (h(i, j, seed) * (1 - u) + h(i + 1, j, seed) * u) * (1 - w) + (h(i, j + 1, seed) * (1 - u) + h(i + 1, j + 1, seed) * u) * w;
   }

   // ---------------------------------------------------------------- the ways

   /** From the Yard to the Shoulder by the west; by the east it is the same with x turned round. {x, z, y of the feet}. */
   private static final double[][][] WAYS = {
      {{-16, 62, YARD}, {-24, 60, -22}, {-37, 51, LOW}, {-41, 50, LOW}},
      {{-58, 38, LOW}, {-66, 31, -15.5}, {-67, 21, -13}, {-62, 14, HIGH}},
      {{-46, 8, HIGH}, {-34, 14, -9}, {-28, 27, -6}, {-15, 36, SHOULDER}}};
   private static final double[][] UP = {{0, 82, FOOT}, {0, 79, FOOT}, {0, 73.5, YARD}, {0, 68, YARD}}, STAIR = {{0, 32, SHOULDER}, {0, 29, SHOULDER}, {0, 21, 0}, {0, 18, 0}};

   /** The way through, for the Lord's walk in a hunt: from the foot to the Round. {x, y, z}. */
   static double[][] through(int arrangement) {
      double s = arrangement == 0 ? 1 : -1;
      return new double[][] {{0, FOOT, 84}, {0, YARD, 66}, {s * -16, YARD, 62}, {s * -37, LOW, 51}, {s * -50, LOW, 46}, {s * -58, LOW, 38}, {s * -66, -15.5, 31}, {s * -67, -13, 21}, {s * -57, HIGH, 8},
         {s * -46, HIGH, 8}, {s * -34, -9, 14}, {s * -28, -6, 27}, {s * -13, SHOULDER, 36}, {0, SHOULDER, 32}, {0, 0, 18}, {0, 0, 0}};
   }

   /** Distance to a way and its height there: {distance, height}. */
   private static double[] along(double[][] way, double sign, double x, double z) {
      double best = 1e9, y = 0;
      for (int i = 0; i + 1 < way.length; i++) {
         double ax = way[i][0] * sign, az = way[i][1], bx = way[i + 1][0] * sign, bz = way[i + 1][1], dx = bx - ax, dz = bz - az;
         double t = Math.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz), 0.0, 1.0), d = Math.hypot(x - ax - dx * t, z - az - dz * t);
         if (d < best) {
            best = d;
            y = way[i][2] + (way[i + 1][2] - way[i][2]) * t;
         }
      }
      return new double[] {best, y};
   }

   // ---------------------------------------------------------------- its height

   /** What lies at a place: 0 the wild hill, then the Round, the Foot, the Yard, west low, east low, west high, east high, the Shoulder; 9 a way, 10 the stair. */
   static int place(double x, double z) {
      if (Math.hypot(x, z) <= ROUND) {
         return 1;
      }
      for (int p = 2; p <= 8; p++) {
         if (out(p, x, z) <= 0) {
            return p;
         }
      }
      if (along(STAIR, 1, x, z)[0] <= 3.6) {
         return 10;
      }
      return along(UP, 1, x, z)[0] <= 3 || way(x, z)[0] <= 3 ? 9 : 0;
   }

   private static double[] way(double x, double z) {
      double[] best = {1e9, 0};
      for (double[][] way : WAYS) {
         for (int s = -1; s <= 1; s += 2) {
            double[] one = along(way, s, x, z);
            if (one[0] < best[0]) {
               best = one;
            }
         }
      }
      return best;
   }

   /** How far outside a flat place this is; 0 or less within it. */
   private static double out(int p, double x, double z) {
      return switch (p) {
         case 1 -> Math.hypot(x, z) - ROUND;
         case 2 -> Math.hypot(x, z - 86) - 7.5;
         case 3 -> box(x, z - 62, 19, 11);
         case 4 -> Math.hypot(x + 50, z - 46) - 14.5;
         case 5 -> Math.hypot(x - 50, z - 46) - 14.5;
         case 6 -> box(x + 57, z - 5, 15, 11);
         case 7 -> Math.hypot(x - 57, z - 5) - 15.5;
         default -> box(x, z - 36, 17, 7);
      };
   }

   private static double box(double x, double z, double a, double b) {
      double dx = Math.abs(x) - a, dz = Math.abs(z) - b;
      return dx <= 0 && dz <= 0 ? Math.max(dx, dz) : Math.hypot(Math.max(0, dx), Math.max(0, dz));
   }

   private static double level(int p) {
      return switch (p) {
         case 1 -> 0;
         case 2 -> FOOT;
         case 3 -> YARD;
         case 4, 5 -> LOW;
         case 6, 7 -> HIGH;
         default -> SHOULDER;
      };
   }

   /** The hill as it was before anybody walked on it. */
   private static double wild(double x, double z) {
      double r = Math.max(1, Math.hypot(x, z)), t = Math.clamp((-z + .12 * x) / r * 1.5 + .1, -1.0, 1.0), y;
      if (t > 0) {
         double up = 3 * Math.min(1, (r - ROUND) / 2) + 22 * (1 - Math.exp(-Math.max(0, r - 22) / 23)) - Math.max(0, r - 62) * .7;
         y = t * up + 2.6 * (hump(x, z, 9, 4) - .4) * Math.clamp((r - 23) / 6, 0.0, 1.0);
      } else {
         y = t * (r - ROUND) * .44 + 2.2 * (hump(x, z, 9, 4) - .5) * Math.clamp((r - 26) / 6, 0.0, 1.0);
      }
      if (south(x, z) > 30 && r < 30) {
         y = Math.max(y, Math.min(3, (r - ROUND) * 1.6) - Math.max(0, r - 25) * .8);
      }
      return y - Math.max(0, r - 84) * 1.7;
   }

   /** Degrees from due south, as seen from the middle of the Round. */
   static double south(double x, double z) {
      return Math.abs(Math.toDegrees(Math.atan2(x, z)));
   }

   /** Where feet stand, or NaN beyond the edge. Whole blocks, and halves on the ways. */
   static double height(int x, int z) {
      double r = Math.hypot(x, z);
      if (r > END) {
         return Double.NaN;
      }
      if (r <= ROUND) {
         return 0;
      }
      for (int p = 2; p <= 8; p++) {
         if (out(p, x, z) <= 0) {
            return level(p);
         }
      }
      double[] stair = along(STAIR, 1, x, z), up = along(UP, 1, x, z), way = way(x, z);
      if (stair[0] <= 3.6) {
         return half(stair[1]);
      }
      if (up[0] <= 3) {
         return half(joined(up[1], x, z));
      }
      if (way[0] <= 3) {
         return half(joined(way[1], x, z));
      }
      double y = wild(x, z);
      y = near(y, way[1], way[0] - 3);
      y = near(y, up[1], up[0] - 3);
      for (int p = 2; p <= 8; p++) {
         y = near(y, level(p), out(p, x, z) * (.6 + .9 * hump(x, z, 6, 27)));
      }
      y = near(y, stair[1], stair[0] - 3.6);
      return Math.floor(y + .5);
   }

   /** A way meets the flat places at half a block a step, so nobody has to jump. */
   private static double joined(double y, double x, double z) {
      for (int p = 2; p <= 8; p++) {
         double most = Math.max(0, out(p, x, z)) * .5;
         if (most < 4) {
            y = Math.clamp(y, level(p) - most, level(p) + most);
         }
      }
      return y;
   }

   private static double half(double y) {
      return Math.round(y * 2) / 2.0;
   }

   /** No steeper than a man can climb beside what is walked. */
   private static double near(double y, double flat, double off) {
      double most = Math.max(0, off) * 1.25;
      return most > 14 ? y : Math.clamp(y, flat - most, flat + most);
   }

   // ---------------------------------------------------------------- the 999

   private static double[][] swords;

   /** Every sword: {x, foot, z, turn, kind 0 to 6, knot 0 to 5, lean x, lean z, size}. The first {@link #NEAR} stand round the Round. */
   static synchronized double[][] swords() {
      if (swords == null) {
         double[][] all = new double[SWORDS][];
         int put = 0;
         for (int i = 0; put < SWORDS; i++) {
            double x, z;
            if (put < NEAR) {
               double a = Math.toRadians(38 + 284 * h(i, 1, 61)), r = 21.6 + 7.5 * Math.pow(h(i, 2, 61), 1.3);
               x = Math.sin(a) * r;
               z = Math.cos(a) * r;
            } else if (i % 9 > 6) {
               // and on the faces towards the way in
               x = (h(i, 1, 64) - .5) * 84;
               z = 22 + 62 * h(i, 2, 64);
            } else if (i % 9 < 5) {
               // most of them up the hill, where they are seen against the sky
               double a = Math.toRadians(95 + 170 * h(i, 1, 62)), r = 29 + 40 * Math.pow(h(i, 2, 62), .8);
               x = Math.sin(a) * r;
               z = Math.cos(a) * r;
            } else {
               double a = Math.PI * 2 * h(i, 1, 63), r = 24 + 62 * Math.sqrt(h(i, 2, 63));
               x = Math.sin(a) * r;
               z = Math.cos(a) * r;
            }
            if (!free(x, z, 1.4) || crowded(all, put, x, z, put < NEAR ? .95 : 1.5)) {
               continue;
            }
            double lean = put < NEAR ? .5 : .62;
            all[put++] = new double[] {x, foot(x, z), z, (h(i, 3, 61) - .5) * 70, Math.floor(h(i, 4, 61) * 7), Math.floor(h(i, 5, 61) * 6), (h(i, 6, 61) - .5) * lean, (h(i, 7, 61) - .5) * lean, 1.15 + .7 * h(i, 8, 61)};
         }
         swords = all;
      }
      return swords;
   }

   private static boolean crowded(double[][] all, int put, double x, double z, double near) {
      for (int k = 0; k < put; k++) {
         if (Math.abs(all[k][0] - x) < near && Math.abs(all[k][2] - z) < near) {
            return true;
         }
      }
      return false;
   }

   static double foot(double x, double z) {
      return height((int)Math.floor(x + .5), (int)Math.floor(z + .5));
   }

   /** Nothing is walked or built within this distance. */
   static boolean free(double x, double z, double room) {
      if (Math.hypot(x, z) < ROUND + .9 || Math.hypot(x, z) > 87) {
         return false;
      }
      for (int p = 2; p <= 8; p++) {
         if (out(p, x, z) < room) {
            return false;
         }
      }
      return along(STAIR, 1, x, z)[0] > 3.6 + room && along(UP, 1, x, z)[0] > 3 + room && way(x, z)[0] > 3 + room && Math.hypot(x - hidden(0)[0], z - hidden(0)[2]) > 2.6 && Math.hypot(x - hidden(1)[0], z - hidden(1)[2]) > 2.6;
   }

   /** Where the first of all of them stands, off every way: {x, y, z, turn}. */
   static double[] hidden(int arrangement) {
      // above the place the way does not lead through
      return arrangement == 0 ? new double[] {79, height(79, -9), -9, 90} : new double[] {-79, height(-79, -9), -9, -90};
   }

   // ---------------------------------------------------------------- its blocks

   static void build(FloorCanvas c, int arrangement) {
      for (int x = -96; x <= 96; x++) {
         for (int z = -96; z <= 96; z++) {
            double y = height(x, z);
            if (Double.isNaN(y)) {
               continue;
            }
            column(c, x, z, y);
         }
      }
      foot(c);
      yard(c);
      mere(c);
      grove(c);
      school(c);
      rocks(c);
      shoulder(c);
      round(c);
      straw(c);
   }

   private static void column(FloorCanvas c, int x, int z, double y) {
      int top = (int)Math.floor(y), low = top - 2;
      for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         double n = height(x + d[0], z + d[1]);
         low = Math.min(low, Double.isNaN(n) ? top - 9 : (int)Math.floor(n) - 1);
      }
      low = Math.max(low, -56);
      int place = place(x, z);
      if (y > top) {
         c.set(x, top, z, place == 10 ? pick(x, z, Blocks.ANDESITE_SLAB, .55, Blocks.POLISHED_ANDESITE_SLAB, .8, Blocks.STONE_BRICK_SLAB) : Blocks.MUD_BRICK_SLAB);
      }
      for (int k = low; k < top; k++) {
         int deep = top - 1 - k;
         c.set(x, k, z, deep == 0 ? skin(place, x, z) : deep == 1 ? pick(x + k * 7, z, Blocks.COARSE_DIRT, .5, Blocks.PACKED_MUD, .8, Blocks.ROOTED_DIRT)
            : h(x, k, z) < .5 ? Blocks.PACKED_MUD : h(z, k, x) < .5 ? Blocks.DRIPSTONE_BLOCK : Blocks.COARSE_DIRT);
      }
      double r = Math.hypot(x, z);
      if (r > 90.5 && r <= 91.7) {
         // nobody walks off the edge
         c.fill(x, top, z, x, top + 13, z, Sculpt.WALL);
      }
   }

   private static Block pick(int x, int z, Block a, double p, Block b, double q, Block other) {
      double n = h(x, 7, z);
      return n < p ? a : n < q ? b : other;
   }

   private static Block skin(int place, int x, int z) {
      double n = hump(x, z, 6, 3), q = h(x, 1, z);
      switch (place) {
         case 1:
            double r = Math.hypot(x, z);
            if (r > 18.9) {
               return q < .5 ? Blocks.ANDESITE : q < .8 ? Blocks.TUFF : Blocks.POLISHED_ANDESITE;
            }
            // two rings trodden bare by all who circled each other here
            if (Math.abs(r - 6.2) < .8 || Math.abs(r - 12.6) < .9) {
               return q < .6 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT;
            }
            return hump(x, z, 4, 8) + .1 * q > .78 ? Blocks.DRIPSTONE_BLOCK : hump(x, z, 5, 9) + .2 * q < .5 ? FloorBlocks.STILL_SAND.get() : Blocks.SMOOTH_SANDSTONE;
         case 2, 3:
            return n > .62 ? q < .5 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT : q < .5 ? Blocks.PACKED_MUD : q < .72 ? Blocks.DRIPSTONE_BLOCK : Blocks.WHITE_TERRACOTTA;
         case 8, 10:
            return q < .4 ? Blocks.ANDESITE : q < .62 ? Blocks.POLISHED_ANDESITE : q < .84 ? Blocks.STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS;
         case 9:
            return q < .5 ? Blocks.MUD_BRICKS : q < .85 ? Blocks.PACKED_MUD : Blocks.SMOOTH_SANDSTONE;
         default:
            // drifts of pale straw dust, going over into bare earth without a hard edge
            double bare = .62 * hump(x, z, 13, 5) + .38 * n + .16 * (q - .5);
            return bare < .47 ? FloorBlocks.STILL_SAND.get() : bare < .56 ? Blocks.SMOOTH_SANDSTONE : bare < .63 ? Blocks.DRIPSTONE_BLOCK : bare < .72 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT;
      }
   }

   /** Swords as tall as towers, that no man carried: {x, z, length in blocks, kind, turn, lean x, lean z}. */
   static double[][] giants() {
      return new double[][] {{-27, 41, 15, 2, 20, .1, -.12}, {26, 38, 12, 0, -35, -.06, .16}, {-31, -34, 21, 2, 30, .1, .14}, {24, -47, 26, 0, -20, .06, -.13}, {1, -62, 17, 5, 5, -.12, .05}, {-58, -22, 13, 0, 60, .16, .1}, {55, -26, 15, 2, -50, -.13, .06},
         {-24, 74, 9, 5, 40, .14, .1}, {30, 68, 11, 0, -10, -.1, -.15}, {-80, 6, 14, 5, 80, -.1, .1}, {80, 24, 12, 2, 15, .12, .08}};
   }

   /** Dry stalks in drifts, tallest in the hollows of the ground. */
   private static void straw(FloorCanvas c) {
      for (int x = -88; x <= 88; x++) {
         for (int z = -88; z <= 88; z++) {
            double thick = hump(x, z, 11, 17);
            int place = place(x, z);
            boolean low = place == 4 || place == 5;
            if (Math.hypot(x, z) > 88 || place != 0 && !low || h(x, 5, z) > (low ? thick - .45 : thick * 1.25 - .42)) {
               continue;
            }
            int y = (int)height(x, z);
            if (!c.empty(x, y, z) || c.empty(x, y - 1, z)) {
               continue;
            }
            if (h(x, 6, z) < .07) {
               c.set(x, y, z, Blocks.DEAD_BUSH);
            } else {
               c.set(x, y, z, Blocks.WHEAT.defaultBlockState().setValue(net.minecraft.world.level.block.CropBlock.AGE, h(x, 8, z) < .3 ? 6 : 7));
            }
         }
      }
   }

   private static BlockState lying(Block log, Direction.Axis axis) {
      return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static void slab(FloorCanvas c, int x, int y, int z, Block slab, boolean top) {
      c.set(x, y, z, slab.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM));
   }

   /** The way in: a broken round wall, open to the north. */
   private static void foot(FloorCanvas c) {
      for (int k = 0; k < 40; k++) {
         double a = Math.PI * 2 * k / 40;
         int x = (int)Math.round(Math.sin(a) * 7), z = 86 + (int)Math.round(Math.cos(a) * 7), tall = 1 + (int)(h(k, 2, 5) * 3);
         if (z < 81 && Math.abs(x) < 5) {
            continue;
         }
         for (int y = 0; y < tall; y++) {
            c.set(x, FOOT + y, z, y == tall - 1 && h(k, y, 6) < .5 ? Blocks.TUFF_BRICK_WALL : h(k, y, 7) < .6 ? Blocks.TUFF_BRICKS : Blocks.TUFF);
         }
      }
   }

   /** Area 1: where those who came to learn still do. Posts cut through, a gallery along the bank. */
   private static void yard(FloorCanvas c) {
      int y = YARD;
      for (int x = -19; x <= 19; x++) {
         for (int z : new int[] {51, 73}) {
            if (z == 73 && Math.abs(x) < 5 || h(x, z, 3) < .22) {
               continue;
            }
            if (z == 73) {
               c.set(x, y, z, Blocks.MUD_BRICK_WALL);
            }
         }
      }
      // smooth squares to stand on, three rows of three, each worn by one pair of feet
      for (int i = -1; i <= 1; i++) {
         for (int k = 0; k < 3; k++) {
            int cx = i * 6, cz = 58 + k * 4;
            c.fill(cx - 1, y - 1, cz - 1, cx + 1, y - 1, cz + 1, Blocks.SMOOTH_STONE);
            c.set(cx, y - 1, cz, Blocks.POLISHED_ANDESITE);
         }
      }
      // practice posts, all cut, each a little lower than the one before
      int[][] posts = {{-15, 68, 4}, {-15, 57, 3}, {-11, 70, 3}, {15, 68, 4}, {15, 57, 2}, {11, 70, 3}};
      for (int i = 0; i < posts.length; i++) {
         int x = posts[i][0], z = posts[i][1], tall = posts[i][2];
         c.fill(x, y, z, x, y + tall - 2, z, Blocks.STRIPPED_SPRUCE_LOG);
         if (i % 2 == 0) {
            c.set(x, y + tall - 1, z, Blocks.HAY_BLOCK);
            c.set(x - 1, y + tall - 2, z, Blocks.DARK_OAK_FENCE);
            c.set(x + 1, y + tall - 2, z, Blocks.DARK_OAK_FENCE);
         } else {
            // what was cut off lies where it fell
            slab(c, x, y + tall - 1, z, Blocks.SPRUCE_SLAB, false);
            c.set(x + 1, y, z + 1, lying(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
            c.set(x + 2, y, z + 1, Blocks.HAY_BLOCK);
         }
      }
      // the gallery: posts, a rail, a roof with holes in it
      for (int x = -16; x <= 16; x++) {
         boolean post = Math.floorMod(x, 8) == 0;
         if (post) {
            c.fill(x, y, 54, x, y + 4, 54, Blocks.DARK_OAK_LOG);
            c.fill(x, y, 51, x, y + 5, 51, Blocks.DARK_OAK_LOG);
            c.set(x, y + 5, 52, lying(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
            c.set(x, y + 5, 53, lying(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
         }
         c.set(x, y + 5, 54, lying(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
         for (int z = 51; z <= 55; z++) {
            if (hump(x, z, 3.4, 12) < .7) {
               slab(c, x, z <= 52 ? y + 6 : z <= 54 ? y + 6 : y + 5, z, h(x, z, 14) < .7 ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, z == 55);
            }
         }
         for (int z = 51; z <= 54; z++) {
            c.set(x, y - 1, z, h(x, z, 15) < .8 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
         }
      }
   }

   /** Area 2 by the west: still water, black and clear, a finger deep, with a broken bridge that nobody needs. */
   private static void mere(FloorCanvas c) {
      int y = LOW - 1;
      for (int x = -64; x <= -36; x++) {
         for (int z = 32; z <= 60; z++) {
            double r = Math.hypot(x + 50, z - 46), edge = 11.2 + 2.4 * (hump(x, z, 5, 21) - .5);
            if (r < edge) {
               c.set(x, y, z, FloorBlocks.BLACK_ICE.get());
               c.set(x, y - 1, z, h(x, 3, z) < .5 ? Blocks.DEEPSLATE : Blocks.BLACK_CONCRETE);
            } else if (r < edge + 1.3) {
               c.set(x, y, z, h(x, 4, z) < .5 ? Blocks.TUFF : h(x, 4, z) < .75 ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE);
            }
         }
      }
      // the bridge: planks lying flush, some gone, the posts of its rail
      for (int k = -11; k <= 11; k++) {
         int x = -50 + k, z = 46 - (int)Math.round(k * .35);
         for (int w = -1; w <= 1; w++) {
            if (h(k, w, 23) > .24) {
               c.set(x, y, z + w, h(k, w, 24) < .6 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD);
            }
         }
         if (Math.floorMod(k, 5) == 1) {
            c.set(x, y + 1, z - 2, Blocks.SPRUCE_FENCE);
            if (h(k, 1, 25) < .6) {
               c.set(x, y + 2, z - 2, Blocks.SPRUCE_FENCE);
            }
         }
      }
      tree(c, -60, LOW, 52, 11, 41);
      tree(c, -41, LOW, 57, 8, 42);
   }

   /** Area 2 by the east: five white trees with no leaves. What hangs in them is carved. */
   private static void grove(FloorCanvas c) {
      for (double[] t : trees()) {
         tree(c, (int)t[0], LOW, (int)t[1], (int)t[2], (int)t[3]);
      }
      for (int i = 0; i < 26; i++) {
         double a = h(i, 1, 33) * Math.PI * 2, r = 4 + 9 * h(i, 2, 33);
         int x = 50 + (int)Math.round(Math.cos(a) * r), z = 46 + (int)Math.round(Math.sin(a) * r);
         c.set(x, LOW - 1, z, i % 3 == 0 ? Blocks.BONE_BLOCK : Blocks.ROOTED_DIRT);
      }
   }

   /** {x, z, height, seed} of the grove's trees. */
   static double[][] trees() {
      return new double[][] {{42, 52, 13, 51}, {58, 53, 11, 52}, {50, 36, 12, 53}, {60, 41, 14, 54}, {40, 41, 10, 55}};
   }

   /** The ends of a tree's branches, where things hang: {x, y, z}, counted from its foot. */
   static double[][] twigs(int tall, int seed) {
      double[][] ends = new double[7][];
      for (int i = 0; i < ends.length; i++) {
         double a = i * 2.4 + h(seed, i, 1), l = 3 + 3.4 * h(seed, i, 2), from = tall * (.42 + .08 * i);
         ends[i] = new double[] {Math.cos(a) * l, from + 1.4 + 2 * h(seed, i, 3), Math.sin(a) * l, from};
      }
      return ends;
   }

   static double bend(int seed) {
      return (h(seed, 1, 9) - .5) * 3;
   }

   /** Trunk and the roots of its branches; the rest of them is carved (GateS6Shapes). */
   private static void tree(FloorCanvas c, int x, int y, int z, int tall, int seed) {
      double bend = bend(seed);
      for (int k = -1; k < tall; k++) {
         int bx = x + (int)Math.round(bend * k * k / tall / tall);
         c.set(bx, y + k, z, Blocks.BIRCH_WOOD);
         if (k < 2) {
            c.set(bx + 1, y + k, z, Blocks.BIRCH_WOOD);
            if (k < 1) {
               c.set(bx, y + k, z + 1, Blocks.BIRCH_WOOD);
               c.set(bx - 1, y + k, z, Blocks.BIRCH_WOOD);
            }
         }
      }
      for (double[] e : twigs(tall, seed)) {
         int bx = x + (int)Math.round(bend * e[3] * e[3] / tall / tall);
         for (int k = 0; k <= 3; k++) {
            double t = k / 8.0;
            int px = (int)Math.round(bx + (x + e[0] - bx) * t), py = y + (int)Math.round(e[3] + (e[1] - e[3]) * t), pz = z + (int)Math.round(e[2] * t);
            if (c.empty(px, py, pz)) {
               c.set(px, py, pz, Blocks.BIRCH_WOOD);
            }
         }
      }
   }

   /** How far the upper half of the school has slid along the cut. */
   private static final int SLID_X = -2, SLID_Y = -1;

   /** Area 3 by the west: the old school, cut through from corner to corner with one stroke. What was above it has slid, and stands so. */
   private static void school(FloorCanvas c) {
      int y = HIGH;
      java.util.Map<Long, BlockState> above = new java.util.TreeMap<>();
      for (int x = -71; x <= -43; x++) {
         for (int z = -5; z <= 15; z++) {
            boolean ex = x == -71 || x == -43, ez = z == -5 || z == 15, floor = Math.abs(x + 57) <= 13 && Math.abs(z - 5) <= 9;
            if (floor) {
               c.set(x, y - 1, z, (Math.floorDiv(x, 4) + Math.floorDiv(z, 4) & 1) == 0 ? Blocks.SPRUCE_PLANKS : h(x, 2, z) < .8 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.DARK_OAK_PLANKS);
            }
            if (!floor || Math.abs(x + 57) < 13 && Math.abs(z - 5) < 9) {
               continue;
            }
            boolean corner = Math.abs(x + 57) == 13 && Math.abs(z - 5) == 9, post = corner || Math.floorMod(x + 57, 13) == 0 || Math.floorMod(x + 57, 7) == 6 && Math.abs(z - 5) == 9 || Math.floorMod(z - 5, 6) == 0 && Math.abs(x + 57) == 13;
            // the ways in and out: south-west, east, and a gap to the north
            boolean open = z == 14 && x < -56 && x > -67 || x == -44 && z > 3 && z < 13 || z == -4 && Math.abs(x + 57) < 4;
            for (int k = 0; k < 9; k++) {
               BlockState what = post ? Blocks.DARK_OAK_LOG.defaultBlockState() : k == 8 ? lying(Blocks.STRIPPED_DARK_OAK_LOG, Math.abs(z - 5) == 9 ? Direction.Axis.X : Direction.Axis.Z)
                  : k == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : k < 5 && h(x, k, z) < .93 ? (k == 4 ? Blocks.DARK_OAK_PLANKS : Blocks.WHITE_TERRACOTTA).defaultBlockState() : null;
               if (what == null || open && k < 8) {
                  continue;
               }
               // the cut runs down from the north-east to the south-west
               double cut = 5.2 + (x + 57) * .16 - (z - 5) * .12;
               if (k <= cut) {
                  c.set(x, y + k, z, what);
               } else {
                  above.put(net.minecraft.core.BlockPos.asLong(x + SLID_X, y + k + SLID_Y, z), what);
               }
            }
         }
      }
      // the roof's beams, all above the cut
      for (int x : new int[] {-64, -57, -50}) {
         for (int z = -4; z <= 14; z++) {
            if (!(x == -57 && z > 2 && z < 9)) {
               above.put(net.minecraft.core.BlockPos.asLong(x + SLID_X, y + 9 + SLID_Y, z), lying(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
            }
         }
      }
      above.forEach((at, what) -> {
         int x = net.minecraft.core.BlockPos.getX(at), k = net.minecraft.core.BlockPos.getY(at), z = net.minecraft.core.BlockPos.getZ(at);
         if (c.empty(x, k, z)) {
            c.set(x, k, z, what);
         }
      });
   }

   /** The split rocks: {x, z, radius, turn of the cut, how wide it gapes}. */
   private static final double[][] ROCKS = {{49, -4, 4.6, 70, 3}, {64, -5, 4.2, -30, 3}, {66, 12, 4.4, 20, 3}, {50, 16, 3.4, -50, 2.4}, {73, 2, 3, 80, 2}};

   /** Area 3 by the east: rocks as big as houses, each cut in two, the faces smooth as glass. */
   private static void rocks(FloorCanvas c) {
      for (int i = 0; i < ROCKS.length; i++) {
         double[] r = ROCKS[i];
         double a = Math.toRadians(r[3]), nx = Math.cos(a), nz = Math.sin(a);
         int reach = (int)r[2] + 5;
         for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
               for (int k = -1; k <= reach; k++) {
                  double side = x * nx + z * nz, off = Math.abs(side) - r[4] / 2;
                  if (off < 0) {
                     continue;
                  }
                  double sx = x - Math.signum(side) * nx * r[4] / 2, sz = z - Math.signum(side) * nz * r[4] / 2;
                  double d = Math.sqrt(sx * sx + sz * sz + Math.pow((k - .6) / 1.12, 2)) + 1.1 * (hump(x + i * 40, z + k * 3, 3, 71) - .5);
                  if (d > r[2]) {
                     continue;
                  }
                  int px = (int)r[0] + x, pz = (int)r[1] + z;
                  if (k >= 0 && way(px, pz)[0] < 4) {
                     continue;
                  }
                  c.set(px, HIGH + k, pz, off < 1 ? (k % 3 == 0 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_ANDESITE) : h(px, k, pz) < .5 ? Blocks.ANDESITE : h(px, k, pz) < .8 ? Blocks.STONE : Blocks.TUFF);
               }
            }
         }
      }
   }

   /** Area 4: paved, a row of low stone lamps on both sides, and the stair behind it. */
   private static void shoulder(FloorCanvas c) {
      int y = SHOULDER;
      for (int s = -1; s <= 1; s += 2) {
         for (int k = 0; k < 3; k++) {
            int x = s * (6 + k * 5), z = 31;
            c.set(x, y, z, Blocks.CHISELED_TUFF_BRICKS);
            c.set(x, y + 1, z, Blocks.TUFF_BRICK_WALL);
            slab(c, x, y + 2, z, Blocks.TUFF_BRICK_SLAB, false);
         }
      }
      for (int x = -17; x <= 17; x++) {
         if (h(x, 43, 4) > .2) {
            c.set(x, y, 43, h(x, 43, 5) < .7 ? Blocks.STONE_BRICK_WALL : Blocks.ANDESITE_WALL);
         }
         // the drop to the Yard: an old wall holds the ground
         for (int k = -14; k < 0; k++) {
            if (c.empty(x, y + k, 44)) {
               c.set(x, y + k, 44, h(x, k, 44) < .5 ? Blocks.TUFF_BRICKS : h(x, k, 44) < .8 ? Blocks.STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS);
            }
         }
         c.fill(x, y + 1, 43, x, y + 5, 43, Sculpt.WALL);
      }
   }

   /** The Round's low wall, and the empty place in it. */
   private static void round(FloorCanvas c) {
      for (int x = -23; x <= 23; x++) {
         for (int z = -23; z <= 23; z++) {
            double r = Math.hypot(x, z), s = south(x, z);
            if (r > ROUND - 1 && r <= ROUND && s < 48 && Math.abs(x) > 4) {
               c.set(x, 0, z, h(x, 9, z) < .6 ? Blocks.STONE_BRICK_WALL : Blocks.ANDESITE_WALL);
               c.fill(x, 1, z, x, 6, z, Sculpt.WALL);
            } else if (r > ROUND && r < 22.6 && s >= 40) {
               int y = (int)height(x, z);
               c.fill(x, y, z, x, y + 7, z, Sculpt.WALL);
            }
         }
      }
      int z = (int)EMPTY_Z;
      for (int i = -2; i <= 2; i++) {
         for (int k = -2; k <= 2; k++) {
            if (Math.abs(i) + Math.abs(k) < 4) {
               slab(c, i, 0, z + k, Math.abs(i) + Math.abs(k) < 2 ? Blocks.SMOOTH_QUARTZ_SLAB : Blocks.POLISHED_ANDESITE_SLAB, false);
            }
         }
      }
   }
}
