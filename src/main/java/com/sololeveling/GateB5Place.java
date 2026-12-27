package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The crater: a rim with cottages, a terrace, a crib of moon dust, and over it a piece of the moon on eight ropes. */
final class GateB5Place {
   /** The crater's middle; how far the crib, the terrace and the rim reach from it. */
   static final double MID = -14, CRIB = 24, LOWER = 41, EDGE = 64;
   /** What one stands on. */
   static final int RIM = 0, TERRACE = -6, FLOOR = -12;
   /** No ground here. */
   static final int NONE = -100;
   /** The moon's middle over the crater's, and its size. */
   static final double MOONY = 12, MOON = 11.5;
   /** Mooring posts: how many, how far out, the height of their heads. */
   static final int POSTS = 8;
   static final double POSTED = 33, HEAD = -0.6;
   private static final int WIDE = 66, X0 = -WIDE, Z0 = -80, Z1 = 52;

   record Area(double x, double z, double r, int level) {
   }

   /** A way up: from this far off the middle outwards, six blocks up, five wide. {@code to} is a compass point. */
   record Ramp(Direction to, int from, int low) {
      /** How far along and how far beside it a place is. */
      double along(double x, double z) {
         return x * this.to.getStepX() + (z - MID) * this.to.getStepZ() - this.from;
      }

      double beside(double x, double z) {
         return Math.abs(x * this.to.getStepZ() + (z - MID) * this.to.getStepX());
      }
   }

   final int arrangement;
   final Area first, second, ward;
   final Ramp[] ramps;
   /** Flat-topped, three high, in the crib. */
   final double[][] boulders;
   /** Turf that floats: x, height one stands at, z, how wide; the first seven are the way up to the moon's back. */
   final double[][] isles;
   /** The night-light on the moon's back. */
   final int[] jar;
   private final double[][] path;
   private final int[] tops;

   private GateB5Place(int arrangement) {
      this.arrangement = arrangement;
      boolean one = arrangement == 1;
      this.first = one ? new Area(27, 4, 7, TERRACE) : new Area(-37, 20, 7.5, RIM);
      this.second = one ? new Area(-28, 2, 7, TERRACE) : new Area(-23, -37, 7, TERRACE);
      this.ward = one ? new Area(-43, -39, 7, RIM) : new Area(49, -23, 7, RIM);
      this.ramps = one ? new Ramp[] {new Ramp(Direction.SOUTH, 41, TERRACE), new Ramp(Direction.WEST, 24, FLOOR)} : new Ramp[] {new Ramp(Direction.WEST, 41, TERRACE), new Ramp(Direction.NORTH, 24, FLOOR)};
      double turn = one ? 0.5 : 0.1;
      this.boulders = new double[4][];
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (turn + 0.25 + 0.5 * i);
         this.boulders[i] = new double[] {Math.round(Math.sin(a) * 15.5), Math.round(MID + Math.cos(a) * 15.5), 2.6};
      }
      double[][] over = {{-27, 4, 6, 4.2}, {31, 8, -4, 3.6}, {-31, 10, -28, 4.6}, {17, 3, 15, 2.8}, {-13, 6, 20, 2.6}, {38, 13, -36, 4.4}, {-44, 7, -8, 3.2}};
      this.isles = new double[7 + over.length][];
      for (int i = 0; i < 7; i++) {
         double a = Math.PI * (1 + (one ? 0.075 : -0.075) * i), r = 45 - 5.2 * i;
         this.isles[i] = new double[] {Math.round(Math.sin(a) * r), 3 * (i + 1), Math.round(MID + Math.cos(a) * r), 2.3};
      }
      System.arraycopy(over, 0, this.isles, 7, over.length);
      int jy = 30;
      while (jy > 0 && !moon(0, jy - 1, (int)MID - 1)) {
         jy--;
      }
      this.jar = new int[] {0, jy, (int)MID - 1};
      this.path = one ? new double[][] {{0, 50}, {0, 34}, {0, 25}, {-10, 18}, {-24, 8}, {-33, -8}, {-33, -14}} : new double[][] {{0, 50}, {-8, 42}, {-24, 33}, {-37, 20}, {-49, 0}, {-50, -14}, {-38, -14}, {-34, -24}, {-23, -37}, {-6, -47}, {0, -47}};
      this.tops = new int[(2 * WIDE + 1) * (Z1 - Z0 + 1)];
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            this.tops[(x - X0) * (Z1 - Z0 + 1) + z - Z0] = this.height(x, z);
         }
      }
   }

   static GateB5Place of(int arrangement) {
      return BOTH[arrangement & 1];
   }

   /** In a hold: where they come from, on the same step as what they come for. */
   double[][] wavesFrom() {
      return this.arrangement == 1 ? new double[][] {{29, -20}, {8, 18}} : new double[][] {{-49, -2}, {-14, 40}};
   }

   // ---------------------------------------------------------------- where things are

   static double noise(double x, double z, double size, int seed) {
      return GateB3Place.noise(x, z, size, seed + 140);
   }

   static double hash(int a, int b, int c) {
      return GateB3Place.hash(a, b, c + 140);
   }

   static double far(double x, double z) {
      return Math.hypot(x, z - MID);
   }

   /** The top block's height, {@link #NONE} where there is none. */
   int top(int x, int z) {
      return x < X0 || x > WIDE || z < Z0 || z > Z1 ? NONE : this.tops[(x - X0) * (Z1 - Z0 + 1) + z - Z0];
   }

   /** The height a hunter stands at here. */
   int stand(double x, double z) {
      return this.top((int)Math.round(x), (int)Math.round(z)) + 1;
   }

   boolean safe(double x, double y, double z) {
      return far(x, z) < EDGE - 4 && y > this.stand(x, z) - 0.6;
   }

   private int height(int x, int z) {
      double d = far(x, z);
      if (d > EDGE || z > 50) {
         return NONE;
      }
      for (Ramp r : this.ramps) {
         double t = r.along(x, z);
         if (r.beside(x, z) <= 2.5 && t >= -1 && t <= 7) {
            return r.low - 1 + (int)Math.clamp(Math.round(t), 0, 6);
         }
      }
      double loose = 1;
      for (Ramp r : this.ramps) {
         double t = r.along(x, z);
         loose = Math.min(loose, Math.max(Math.abs(t - 3) - 5, r.beside(x, z) - 4) / 5);
      }
      double wave = 3 * (noise(x, z, 9, 1) - 0.5) * Math.clamp(loose, 0, 1);
      if (d <= CRIB) {
         return FLOOR - 1;
      }
      if (d + wave <= LOWER) {
         return TERRACE - 1;
      }
      // hills behind, but not where hunters arrive
      double hill = (d - 57) * (0.35 + 0.7 * noise(x, z, 8, 2)) * Math.clamp((Math.abs(x) - 9) / 6 + (z < 20 ? 1 : 0), 0, 1);
      return RIM - 1 + (int)Math.max(0, hill);
   }

   private double way(double x, double z) {
      double best = 99;
      for (int i = 0; i + 1 < this.path.length; i++) {
         best = Math.min(best, line(x, z, this.path[i], this.path[i + 1]));
      }
      return best;
   }

   private static double line(double x, double z, double[] a, double[] b) {
      double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
      return Math.hypot(x - a[0] - t * dx, z - a[1] - t * dz);
   }

   private static boolean in(Area a, double x, double z, double more) {
      return Math.hypot(x - a.x, z - a.z) < a.r + more;
   }

   private boolean busy(double x, double z, double more) {
      return Math.hypot(x, z - 48) < 7 + more || in(this.first, x, z, more) || in(this.second, x, z, more) || in(this.ward, x, z, more) || this.way(x, z) < 2.4 + more;
   }

   // ---------------------------------------------------------------- the moon

   private static final double[][] CRATERS = {{0.30, 0.55, 0.78, 0.34, 1.5}, {0.86, 0.10, 0.50, 0.27, 1.3}, {-0.35, 0.90, 0.26, 0.30, 1.4}, {0.55, 0.80, -0.22, 0.24, 1.2}, {0.70, -0.30, 0.65, 0.22, 1.1}, {-0.10, 0.36, 0.93, 0.17, 1.0}, {0.93, 0.36, -0.05, 0.18, 1.0}, {0.05, 0.75, -0.66, 0.32, 1.5}};
   /** Out of the whole moon: this way it is broken off. */
   private static final double[] BREAK = {0.60, 0.72, -0.35};
   /** Made last: a place asks where the moon is. */
   private static final GateB5Place[] BOTH = {new GateB5Place(0), new GateB5Place(1)};

   /** Whether this block, as places here are counted, is moon. */
   static boolean moon(int x, int y, int z) {
      return depth(x, y, z) >= 0;
   }

   /** How deep under the moon's old skin; -1 outside. */
   private static double depth(int x, int y, int z) {
      double dx = x, dy = y + 0.5 - MOONY, dz = z - MID, l = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (l > MOON || l < 0.01) {
         return l < 0.01 ? MOON : -1;
      }
      double r = MOON - 0.5 * noise(dx + dy * 0.7, dz - dy * 0.6, 4, 3);
      for (double[] c : CRATERS) {
         double n = Math.sqrt(c[0] * c[0] + c[1] * c[1] + c[2] * c[2]), off = Math.acos(Math.clamp((dx * c[0] + dy * c[1] + dz * c[2]) / l / n, -1.0, 1.0));
         if (off < c[3]) {
            r -= c[4] * (1 - Math.pow(off / c[3], 3));
         }
      }
      double jag = 5.5 * (noise(dx * 1.1 + dz * 0.4, dy * 1.1 - dz * 0.5, 4, 4) - 0.5) + 2.2 * (hash((int)Math.floor(dx / 2 + 20), (int)Math.floor(dz / 2 + 20), 5) - 0.5);
      return l > r || dx * BREAK[0] + dy * BREAK[1] + dz * BREAK[2] < -4.6 + jag ? -1 : r - l;
   }

   /** What it is made of here: 0 pale skin, 1 dust, 2 grey seas, 3 and 4 what is under it, 5 what shines. */
   static int kind(int x, int y, int z) {
      double in = depth(x, y, z), n = noise(x + y * 0.8, z - y * 0.7, 5, 6), h = hash(x * 31 + y, z, 7);
      if (in < 1.5) {
         return n > 0.64 ? 2 : h > 0.72 ? 1 : 0;
      }
      if (in < 4) {
         return h > 0.6 ? 3 : 4;
      }
      return n > 0.42 || h > 0.82 ? 5 : 3;
   }

   static Block of(int kind, int x, int y, int z) {
      return switch (kind) {
         case 0 -> Blocks.CALCITE;
         case 1 -> Blocks.SNOW_BLOCK;
         case 2 -> Blocks.LIGHT_GRAY_CONCRETE;
         case 3 -> Blocks.POLISHED_DIORITE;
         case 4 -> Blocks.LIGHT_GRAY_TERRACOTTA;
         default -> Blocks.PEARLESCENT_FROGLIGHT;
      };
   }

   /** Every block of the moon. */
   static List<BlockPos> moon() {
      List<BlockPos> all = new ArrayList<>();
      int r = (int)Math.ceil(MOON);
      for (int x = -r; x <= r; x++) {
         for (int y = (int)MOONY - r; y <= MOONY + r; y++) {
            for (int z = (int)MID - r; z <= MID + r; z++) {
               if (moon(x, y, z)) {
                  all.add(new BlockPos(x, y, z));
               }
            }
         }
      }
      return all;
   }

   /** A mooring post's angle from the south, its place, and where on the moon its rope is tied. */
   static double angle(int i) {
      return Math.PI * 2 * (i + 0.5) / POSTS;
   }

   static double[] tied(int i) {
      double a = angle(i), dx = Math.sin(a), dz = Math.cos(a);
      for (double low = 0.35; low > -0.9; low -= 0.15) {
         for (double r = MOON + 1; r > 5; r -= 0.25) {
            double q = Math.cos(low), x = dx * q * r, y = MOONY - Math.sin(low) * r, z = MID + dz * q * r;
            if (moon((int)Math.round(x), (int)Math.floor(y), (int)Math.round(z))) {
               return new double[] {x, y, z};
            }
         }
      }
      return new double[] {dx * 6, MOONY, MID + dz * 6};
   }

   // ---------------------------------------------------------------- blocks

   static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState stair(Block block, Direction to) {
      return block.defaultBlockState().setValue(StairBlock.FACING, to);
   }

   static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState hung() {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   void build(FloorCanvas c) {
      this.ground(c);
      this.steps(c);
      this.posts(c);
      for (double[] b : this.boulders) {
         boulder(c, b);
      }
      if (this.arrangement == 0) {
         // west of the entry the way comes through
         this.cottage(c, 53, 0, 2, Direction.WEST, true);
      } else {
         this.cottage(c, -22, 0, 34, Direction.EAST, true);
      }
      this.cottage(c, 23, 0, 35, Direction.WEST, true);
      if (this.arrangement == 0) {
         this.cottage(c, 40, 0, 16, Direction.WEST, false);
      } else {
         this.cottage(c, -48, 0, 6, Direction.EAST, false);
      }
      this.adrift(c, 25, 5, -40);
      this.beds(c);
      for (int i = 0; i < this.isles.length; i++) {
         this.isle(c, this.isles[i], i);
      }
      for (BlockPos at : moon()) {
         c.set(at.getX(), at.getY(), at.getZ(), of(kind(at.getX(), at.getY(), at.getZ()), at.getX(), at.getY(), at.getZ()));
      }
      this.pines(c);
      this.green(c);
      this.rim(c);
   }

   private void ground(FloorCanvas c) {
      int[][] round = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int top = this.top(x, z);
            if (top == NONE) {
               continue;
            }
            int low = top - 1;
            for (int[] r : round) {
               int next = this.top(x + r[0], z + r[1]);
               low = Math.min(low, next == NONE ? top - 5 : next);
            }
            double d = far(x, z);
            for (int y = low; y < top; y++) {
               c.set(x, y, z, d <= CRIB + 2 && y >= FLOOR ? this.slat(x, y, z) : y >= top - 2 ? hash(x, z + y, 8) > 0.7 ? Blocks.ROOTED_DIRT : Blocks.DIRT : this.rock(x, y, z));
            }
            c.set(x, top, z, d <= CRIB ? this.dust(x, z, d) : d <= CRIB + 1.3 && top == TERRACE - 1 ? Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState() : this.turf(x, z, d));
         }
      }
   }

   private Block rock(int x, int y, int z) {
      double n = noise(x + y * 0.6, z - y * 0.8, 5, 9), h = hash(x + y * 17, z, 10);
      return n > 0.62 ? h > 0.5 ? Blocks.TUFF : Blocks.COBBLED_DEEPSLATE : n < 0.32 ? Blocks.ANDESITE : h > 0.8 ? Blocks.COBBLESTONE : Blocks.STONE;
   }

   /** The crib's side: pale slats, dark between them, a rail at the foot and on top. */
   private Block slat(int x, int y, int z) {
      if (y == TERRACE - 2 || y == FLOOR) {
         return Blocks.STRIPPED_SPRUCE_WOOD;
      }
      double a = Math.toDegrees(Math.atan2(x, z - MID));
      return Math.floorMod((int)Math.floor(a / 2.45), 3) == 0 ? Blocks.STRIPPED_BIRCH_WOOD : Blocks.DARK_OAK_PLANKS;
   }

   /** Moon dust, with the marks of small things that fell. */
   private BlockState dust(int x, int z, double d) {
      double h = hash(x, z, 11), n = noise(x, z, 6, 12);
      for (int i = 0; i < 9; i++) {
         double a = i * 2.4 + this.arrangement, r = 5 + 16 * hash(i, 1, 13), w = 1.4 + 1.8 * hash(i, 2, 13), q = Math.hypot(x - Math.sin(a) * r, z - MID - Math.cos(a) * r);
         if (q < w) {
            return (q > w - 0.9 ? Blocks.SNOW_BLOCK : Blocks.LIGHT_GRAY_CONCRETE).defaultBlockState();
         }
      }
      if (d < 2.6 || Math.abs(d - 11) < 0.55 && h > 0.45) {
         return Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState();
      }
      return (n > 0.6 ? h > 0.4 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE : h > 0.85 ? Blocks.SNOW_BLOCK : Blocks.CALCITE).defaultBlockState();
   }

   private BlockState turf(int x, int z, double d) {
      double w = this.way(x, z), h = hash(x, z, 14), n = noise(x, z, 6, 15);
      if (w < 1.2 + 0.7 * h) {
         return (h > 0.75 ? Blocks.CALCITE : h > 0.5 ? Blocks.TUFF : h > 0.3 ? Blocks.POLISHED_ANDESITE : Blocks.ANDESITE).defaultBlockState();
      }
      // dust has blown up over the terrace's edge
      if (d < CRIB + 2 + 6 * n * h) {
         return Blocks.CALCITE.defaultBlockState();
      }
      if (in(this.ward, x, z, -1) && h > 0.3) {
         return (h > 0.65 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_WOOD).defaultBlockState();
      }
      return (d > 57 && n > 0.45 ? Blocks.PODZOL : n < 0.14 ? Blocks.ROOTED_DIRT : Blocks.GRASS_BLOCK).defaultBlockState();
   }

   private void steps(FloorCanvas c) {
      for (Ramp r : this.ramps) {
         for (int t = 1; t <= 6; t++) {
            for (int b = -2; b <= 2; b++) {
               int x = r.to.getStepX() * (r.from + t) + Math.abs(r.to.getStepZ()) * b, z = (int)MID + r.to.getStepZ() * (r.from + t) + Math.abs(r.to.getStepX()) * b, y = r.low - 1 + t;
               c.set(x, y, z, stair(hash(x, z, 16) > 0.6 ? Blocks.COBBLESTONE_STAIRS : Blocks.STONE_BRICK_STAIRS, r.to));
               c.set(x, y - 1, z, Blocks.STONE_BRICKS);
            }
         }
      }
   }

   /** Two logs thick, shod with iron; the ropes themselves are carved. */
   private void posts(FloorCanvas c) {
      for (int i = 0; i < POSTS; i++) {
         double a = angle(i);
         int x = (int)Math.round(Math.sin(a) * POSTED), z = (int)Math.round(MID + Math.cos(a) * POSTED), y = this.top(x, z) + 1;
         for (int dx = 0; dx < 2; dx++) {
            for (int dz = 0; dz < 2; dz++) {
               c.set(x + dx, y - 1, z + dz, Blocks.POLISHED_DEEPSLATE);
               for (int k = 0; k < 6; k++) {
                  c.set(x + dx, y + k, z + dz, k == 0 || k == 4 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.STRIPPED_SPRUCE_WOOD);
               }
               c.set(x + dx, y + 6, z + dz, slab(Blocks.POLISHED_BLACKSTONE_SLAB, false));
            }
         }
         c.set(x - 1, y, z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
         c.set(x + 2, y, z + 1, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
      }
   }

   private static void boulder(FloorCanvas c, double[] b) {
      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            for (int y = 0; y < 3; y++) {
               int x = (int)b[0] + dx, z = (int)b[1] + dz;
               if (Math.hypot(dx, dz) < b[2] + (y == 1 ? 0.7 : 0) + 0.6 * (hash(x, z, 17) - 0.5)) {
                  double h = hash(x + y * 9, z, 18);
                  c.set(x, FLOOR + y, z, h > 0.9 ? Blocks.PEARLESCENT_FROGLIGHT : h > 0.6 ? Blocks.SNOW_BLOCK : h > 0.3 ? Blocks.CALCITE : Blocks.POLISHED_DIORITE);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what people built

   /** 7 by 9 with its eaves, its door towards {@code to}. */
   private void cottage(FloorCanvas c, int x, int y, int z, Direction to, boolean lit) {
      Direction side = to.getClockWise();
      for (int a = -3; a <= 3; a++) {
         for (int b = -4; b <= 4; b++) {
            int px = x + to.getStepX() * a + side.getStepX() * b, pz = z + to.getStepZ() * a + side.getStepZ() * b;
            boolean wall = Math.abs(a) == 3 || Math.abs(b) == 4, post = Math.abs(a) == 3 && (Math.abs(b) == 4 || Math.abs(b) == 1);
            c.set(px, y - 1, pz, wall ? Blocks.COBBLESTONE : Blocks.SPRUCE_PLANKS);
            for (int h = 0; h < 4; h++) {
               if (!wall) {
                  c.air(px, y + h, pz);
               } else if (a == 3 && b == 0 && h < 2) {
                  c.air(px, y + h, pz);
               } else if (post) {
                  c.set(px, y + h, pz, Blocks.SPRUCE_LOG);
               } else if ((h == 1 || h == 2) && (Math.abs(a) == 3 && Math.abs(b) >= 2 && Math.abs(b) <= 3 || Math.abs(b) == 4 && Math.abs(a) <= 1)) {
                  c.set(px, y + h, pz, h == 1 && lit ? Blocks.OCHRE_FROGLIGHT : Blocks.WHITE_STAINED_GLASS);
               } else {
                  c.set(px, y + h, pz, h == 0 ? Blocks.COBBLESTONE : h == 3 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.WHITE_TERRACOTTA);
               }
            }
         }
      }
      // a steep roof, its ridge along the long side
      for (int b = -5; b <= 5; b++) {
         for (int a = -4; a <= 4; a++) {
            int px = x + to.getStepX() * a + side.getStepX() * b, pz = z + to.getStepZ() * a + side.getStepZ() * b, h = y + 7 - Math.abs(a);
            if (a == 0) {
               c.set(px, h + 0, pz, Blocks.DEEPSLATE_TILES);
               c.set(px, h + 1, pz, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
            } else {
               c.set(px, h, pz, stair(hash(px, pz, 19) > 0.85 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS, a > 0 ? to.getOpposite() : to));
            }
            if (Math.abs(b) == 4 && Math.abs(a) < 3) {
               for (int k = y + 4; k < h; k++) {
                  c.set(px, k, pz, k == h - 1 && a == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.WHITE_TERRACOTTA);
               }
            }
         }
      }
      int fx = x + to.getStepX() * 4 + side.getStepX() * 2, fz = z + to.getStepZ() * 4 + side.getStepZ() * 2;
      c.set(fx, y + 2, fz, lit ? hung() : Blocks.CHAIN.defaultBlockState());
      for (int k = 0; k < 3; k++) {
         c.set(x - to.getStepX() * 2 + side.getStepX() * 3, y + 6 + k, z - to.getStepZ() * 2 + side.getStepZ() * 3, k == 2 ? Blocks.COBBLESTONE_WALL : Blocks.COBBLESTONE);
      }
   }

   /** One has let go of the ground, garden and all. */
   private void adrift(FloorCanvas c, int x, int y, int z) {
      this.isle(c, new double[] {x, y, z, 7}, 90);
      this.cottage(c, x, y, z, Direction.SOUTH, true);
      for (int b = -4; b <= 4; b += 1) {
         if (b != 0) {
            c.set(x + b, y, z + 5, Blocks.SPRUCE_FENCE);
         }
      }
   }

   /** The ward: little beds in two rows, all made. */
   private void beds(FloorCanvas c) {
      int x = (int)this.ward.x, z = (int)this.ward.z;
      for (int i = -1; i <= 1; i++) {
         for (int d = -1; d <= 1; d += 2) {
            int px = x + i * 4, pz = z + d * 6;
            c.set(px, 0, pz, Blocks.WHITE_WOOL);
            c.set(px, 0, pz - d, Blocks.LIGHT_BLUE_WOOL);
            c.set(px, 0, pz + d, Blocks.STRIPPED_SPRUCE_WOOD);
            c.set(px, 1, pz + d, Blocks.SPRUCE_FENCE);
            c.set(px + 1, 0, pz + d, Blocks.SPRUCE_FENCE);
            c.set(px + 1, 1, pz + d, Blocks.LANTERN);
         }
      }
   }

   // ---------------------------------------------------------------- what floats and what grows

   private void isle(FloorCanvas c, double[] p, int seed) {
      int cx = (int)p[0], top = (int)p[1] - 1, cz = (int)p[2], w = (int)Math.ceil(p[3]) + 1;
      for (int dx = -w; dx <= w; dx++) {
         for (int dz = -w; dz <= w; dz++) {
            double d = Math.hypot(dx, dz), r = p[3] * (0.86 + 0.3 * hash(dx + seed * 7, dz, 20));
            if (d > r) {
               continue;
            }
            int deep = 1 + (int)((1 - d / (p[3] + 0.4)) * (p[3] * 0.95 + 1.4 * hash(dx, dz + seed * 5, 21)));
            for (int k = 0; k <= deep; k++) {
               int x = cx + dx, y = top - k, z = cz + dz;
               if (moon(x, y, z) || far(x, z) <= CRIB && y < FLOOR + 9) {
                  continue;
               }
               c.set(x, y, z, k == 0 ? Blocks.GRASS_BLOCK : k == 1 ? Blocks.DIRT : k == deep && hash(x, z, 22) > 0.5 ? Blocks.ROOTED_DIRT : this.rock(x, y, z));
               if (k == deep && k > 0 && hash(x, z, 23) > 0.62 && c.empty(x, y - 1, z)) {
                  c.set(x, y - 1, z, Blocks.HANGING_ROOTS);
               }
            }
         }
      }
      if (seed >= 7 && seed < 90 && p[3] > 3.4) {
         this.pine(c, cx + 1, top + 1, cz - 1, 6 + seed % 4);
      }
   }

   private void pines(FloorCanvas c) {
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            double d = far(x, z);
            if (d > 56 && d < EDGE - 1.5 && hash(x, z, 24) > 0.968 && !this.busy(x, z, 2) && c.empty(x, this.top(x, z) + 1, z) && c.empty(x + 1, this.top(x, z) + 3, z) && c.empty(x - 1, this.top(x, z) + 3, z)) {
               this.pine(c, x, this.top(x, z) + 1, z, 9 + (int)(7 * hash(x, z, 25)));
            }
         }
      }
   }

   private void pine(FloorCanvas c, int x, int y, int z, int high) {
      for (int i = 0; i < high; i++) {
         c.set(x, y + i, z, Blocks.SPRUCE_LOG);
      }
      BlockState leaf = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      for (int i = 3; i <= high + 1; i++) {
         double r = i > high ? 0.5 : (i % 2 == 0 ? 2.8 : 1.8) * (1.15 - i / (high + 4.0));
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               if (Math.hypot(dx, dz) <= r + 0.3 && Math.abs(x + dx) < WIDE && c.empty(x + dx, y + i, z + dz)) {
                  c.set(x + dx, y + i, z + dz, leaf);
               }
            }
         }
      }
   }

   private void green(FloorCanvas c) {
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int top = this.top(x, z), y = top + 1;
            double d = far(x, z);
            if (top == NONE || d <= CRIB + 1.5 || !c.empty(x, y, z) || this.way(x, z) < 2 || Math.hypot(x, z - 48) < 3 || in(this.ward, x, z, 0)) {
               continue;
            }
            boolean ramp = false;
            for (Ramp r : this.ramps) {
               ramp |= r.beside(x, z) < 3.5 && r.along(x, z) > -2 && r.along(x, z) < 8;
            }
            if (ramp) {
               continue;
            }
            double h = hash(x, z, 26), n = noise(x, z, 7, 27);
            if (d < CRIB + 7 && h < 0.3) {
               c.set(x, y, z, Blocks.SNOW);
            } else if (h < (this.busy(x, z, 0) ? 0.08 : 0.12 + 0.32 * n)) {
               double k = hash(x, z, 28);
               c.set(x, y, z, k > 0.93 ? Blocks.LILY_OF_THE_VALLEY : k > 0.86 ? Blocks.WHITE_TULIP : k > 0.6 ? Blocks.FERN : Blocks.SHORT_GRASS);
            }
         }
      }
      // a low fence where the rim ends, with gaps
      for (int k = 0; k < 720; k++) {
         double a = Math.PI * k / 360;
         int x = (int)Math.round(Math.sin(a) * 43.5), z = (int)Math.round(MID + Math.cos(a) * 43.5), y = this.top(x, z) + 1;
         if (y == RIM && noise(x, z, 5, 29) > 0.42 && this.way(x, z) > 3 && !in(this.first, x, z, 0) && !in(this.ward, x, z, 0) && this.ramps[0].beside(x, z) > 4 && (c.empty(x, y, z) || !this.solid(c, x, y, z))) {
            c.set(x, y, z, Blocks.SPRUCE_FENCE);
         }
      }
   }

   private boolean solid(FloorCanvas c, int x, int y, int z) {
      BlockState s = c.exact(x, y, z);
      return s != null && s.isSolid();
   }

   /** Nobody jumps out over the hills. */
   private void rim(FloorCanvas c) {
      for (int x = X0; x <= WIDE; x++) {
         for (int z = Z0; z <= Z1; z++) {
            int high = NONE;
            if (this.top(x, z) == NONE) {
               for (int dx = -1; dx <= 1; dx++) {
                  for (int dz = -1; dz <= 1; dz++) {
                     high = Math.max(high, this.top(x + dx, z + dz));
                  }
               }
            }
            for (int y = high; high != NONE && y < high + 16; y++) {
               if (c.empty(x, y, z)) {
                  c.set(x, y, z, Blocks.BARRIER);
               }
            }
         }
      }
   }

   /** Free air for a body this wide on this step. */
   static boolean clear(GateStage stage, double x, int level, double z, int wide, int high) {
      GateB5Place p = of(stage.arrangement);
      for (int dx = -wide; dx <= wide; dx++) {
         for (int dz = -wide; dz <= wide; dz++) {
            int ax = (int)Math.round(x) + dx, az = (int)Math.round(z) + dz;
            if (p.top(ax, az) != level - 1) {
               return false;
            }
            for (int y = 0; y < high; y++) {
               BlockPos at = stage.middle.offset(ax, level + y, az);
               if (!stage.level.getBlockState(at).getCollisionShape(stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      return true;
   }
}
