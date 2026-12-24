package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The cave of floor 13: one height for the ground at every place and one for the roof. Outside the ground that is walked
 * the rock goes up in cut steps four high, as a quarry does, until it meets the roof, which sags between the fingers of
 * the dragon's folded wings.
 */
public final class Floor13Ground {
   static final int R = 80;
   private static final int N = R * 2 + 1;
   static final double NONE = -100;
   /** How high the gallery and the arm road's end lie. */
   static final int GALLERY = 14;
   /** What the lights that wait give until then. */
   static final int DARK = 2;
   /** The road up the arm: x, z and the height of feet. */
   static final double[][] ROAD = {{-37.5, 48.5, 0}, {-43.8, 41.5, 1.6}, {-49.4, 34, 3.2}, {-51.4, 29, 3.8}, {-52.8, 21, 5.9}, {-54.6, 8, 9}, {-55.8, -3, 11.9}, {-55.2, -8.6, 13.2}, {-50.5, -10.6, 14}, {-43, -10.6, 14}};

   private final double[] floor = new double[N * N], top = new double[N * N];
   private static Floor13Ground made;

   static synchronized Floor13Ground get() {
      if (made == null) {
         made = new Floor13Ground();
      }
      return made;
   }

   private static int i(int x, int z) {
      return (x + R) * N + z + R;
   }

   /** The height of feet, or of the rock where none walk; NONE where it is solid to the roof. */
   double floor(int x, int z) {
      return Math.abs(x) > R || Math.abs(z) > R ? NONE : this.floor[i(x, z)];
   }

   /** The lowest block of the roof. */
   int roof(int x, int z) {
      return (int)this.top[i(x, z)];
   }

   // ---------------------------------------------------------------- where one walks

   private static final double[][] WEST = {{-34, -76}, {-56, -74.5}, {-70, -52}, {-77, -12}, {-75, 44}, {-68, 58}, {-50, 62}, {-36, 57}, {-32, 46}, {-34, 38}, {-34, 12}, {-29, 10}, {-29, -13}, {-34, -13}},
      EAST = {{30, -71}, {49, -73}, {56, -59}, {57.5, -47}, {62.5, -34}, {65.5, -20}, {62, -6}, {34, -8}}, YARD = {{-37, 51}, {37, 51}, {37, 61}, {31, 78.6}, {-31, 78.6}};

   private static boolean in(double[][] poly, double x, double z) {
      boolean in = false;
      for (int i = 0, j = poly.length - 1; i < poly.length; j = i++) {
         if (poly[i][1] > z != poly[j][1] > z && x < (poly[j][0] - poly[i][0]) * (z - poly[i][1]) / (poly[j][1] - poly[i][1]) + poly[i][0]) {
            in = !in;
         }
      }
      return in;
   }

   private static double soft(double x, double z, double size, int salt) {
      double u = x / size, v = z / size;
      int iu = (int)Math.floor(u), iv = (int)Math.floor(v);
      double fu = u - iu, fv = v - iv;
      fu = fu * fu * (3 - 2 * fu);
      fv = fv * fv * (3 - 2 * fv);
      return (Sculpt.hash(iu, salt, iv) * (1 - fu) + Sculpt.hash(iu + 1, salt, iv) * fu) * (1 - fv) + (Sculpt.hash(iu, salt, iv + 1) * (1 - fu) + Sculpt.hash(iu + 1, salt, iv + 1) * fu) * fv;
   }

   /** Where hunters can walk, in half blocks; NONE elsewhere. */
   static double walk(int x, int z) {
      int a = Math.abs(x);
      if (a <= 4 && z <= -10 && z >= -26) {
         return (z + 10) * .5;
      }
      if (x >= 18 && x <= 34 && z >= -37 && z <= -29) {
         return -8 + (x - 18) * .5;
      }
      if (x <= -18 && x >= -34 && z >= -49 && z <= -43) {
         return -8 + (-x - 18) * .5;
      }
      if (a <= 6 && z <= -41 && z >= -57) {
         return -8 + (-41 - z) * .5;
      }
      if (a >= 10 && a <= 18 && (z >= -23 && z <= -20 || x > 0 && z >= -49 && z <= -46)) {
         return -8 + (a - 10) * .5;
      }
      if (a <= 18 && z >= -49 && z <= -20) {
         return -8;
      }
      if (a <= 27 && z >= -55 && z <= -14) {
         return -4;
      }
      double wob = 2.2 * (soft(x, z, 7, 5) - .5);
      boolean zero = a <= 30 && z >= -13 && z <= 9 || a <= 36 && z >= -58 && z <= -12 || a <= 32 && z >= -76 && z <= -56 || a <= 10 && z >= 8 && z <= 52 || in(EAST, x + wob, z + wob) || in(WEST, x + wob, z - wob) || in(YARD, x, z);
      return zero ? 0 : NONE;
   }

   static double tailAway(double x, double z) {
      double best = 1e9;
      for (double l = 34; l < Floor13Bones.TAIL.length; l += 1.5) {
         double[] p = tailCells()[(int)(l / 1.5)];
         best = Math.min(best, Math.hypot(p[0] - x, p[2] - z));
      }
      return best;
   }

   private static double[][] tail;

   private static double[][] tailCells() {
      if (tail == null) {
         double[][] all = new double[(int)(Floor13Bones.TAIL.length / 1.5) + 2][];
         for (int i = 0; i < all.length; i++) {
            all[i] = Floor13Bones.TAIL.at(i * 1.5).p();
         }
         tail = all;
      }
      return tail;
   }

   // ---------------------------------------------------------------- the roof

   /** The roof before it sags: also where the fingers of the wings lie. */
   static double roofBase(double x, double z) {
      double y = 71 - 46 * Math.pow(Math.min(1, Math.abs(x) / 80), 2.4);
      y -= z > 0 ? 25 * Math.pow(z / 80, 1.7) : z < -35 ? 27 * Math.pow((-35 - z) / 45, 2) : 0;
      return Math.max(15, y);
   }

   private static double fingerZ(int k, double x) {
      double ex = new double[] {-2, -3, -1}[k], ez = new double[] {-58, -6, 38}[k], bz = -20 + (k - 1) * 5, t = Math.clamp((x + 73) / (ex + 73), 0, 1);
      return bz + (ez - bz) * t + Math.sin(t * Math.PI) * (k - 1) * 5;
   }

   private static double sag(double x, double z) {
      double w = -Math.abs(x), a = fingerZ(0, w), b = fingerZ(1, w), c = fingerZ(2, w);
      if (z < a || z > c) {
         double d = z < a ? a - z : z - c;
         return Math.min(6, d * .32) + 1.1 * Math.abs(Math.sin(d * .34));
      }
      double lo = z < b ? a : b, hi = z < b ? b : c, f = (z - lo) / Math.max(1, hi - lo);
      return Math.min(8, (hi - lo) * .24) * 4 * f * (1 - f) * (.82 + .18 * Math.cos(f * Math.PI * 8)) + 1.3 * Math.abs(Math.sin(f * Math.PI * 5)) * Math.min(1, (hi - lo) / 20);
   }

   // ---------------------------------------------------------------- the whole cave

   private Floor13Ground() {
      int[] from = new int[N * N];
      double[] far = new double[N * N];
      java.util.Arrays.fill(from, -1);
      java.util.Arrays.fill(far, 1e9);
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double h = walk(x, z);
            if (h == NONE && z > -62 && tailAway(x, z) < (z < -2 ? 9.5 : 5.4)) {
               // the bench the tail lies on
               h = 4;
            }
            this.floor[i(x, z)] = h;
            if (h != NONE) {
               from[i(x, z)] = i(x, z);
               far[i(x, z)] = 0;
            }
         }
      }
      // from every place the nearest that is walked, handed on from neighbour to neighbour
      for (int pass = 0; pass < 4; pass++) {
         for (int m = 0; m < N * N; m++) {
            int n = pass % 2 == 0 ? m : N * N - 1 - m, x = n / N, z = n % N;
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  int ox = x + dx, oz = z + dz;
                  if (ox < 0 || oz < 0 || ox >= N || oz >= N || from[ox * N + oz] < 0) {
                     continue;
                  }
                  int f = from[ox * N + oz];
                  double d = Math.hypot(f / N - x, f % N - z);
                  if (d < far[n]) {
                     far[n] = d;
                     from[n] = f;
                  }
               }
            }
         }
      }
      double[] ground = this.floor.clone();
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            int n = i(x, z), f = from[n], fz = f % N - R, fx = f / N - R;
            double base = Math.max(0, ground[f]), d = far[n];
            double roof = Math.round(roofBase(x, z) - sag(x, z));
            boolean low = ground[f] == 4;
            if (low && fz > -2) {
               // the tail's own way through the rock
               roof = Math.min(roof, 17 + Math.round(2.5 * soft(x, z, 6, 9) + Math.max(0, 3 - .3 * (fz + 2))));
            }
            if (d > 0) {
               double q = d + 2.4 * (soft(x, z, 6, 3) - .5) + .8 * (Sculpt.hash(Math.floorDiv(x, 3), 4, Math.floorDiv(z, 3)) - .5);
               int step = Math.max(1, (int)Math.ceil(q / 2.8));
               double h = step <= 4 ? base + step * 4 : base + 16 + 4 * Math.ceil((q - 11.2) * 2.2 + 2.6 * Sculpt.hash(Math.floorDiv(x + z, 4), 6, Math.floorDiv(z - x, 4)));
               this.floor[n] = h >= roof - 3 || Math.abs(x) >= R || Math.abs(z) >= R ? NONE : h;
            }
            this.top[n] = roof;
         }
      }
   }

   // ---------------------------------------------------------------- as blocks

   static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   /** The rock of a cut face at this place. */
   private static Block rock(int x, int y, int z) {
      double p = Sculpt.hash(x, y, z), band = y + 3 * soft(x, z, 13, 11);
      int layer = Math.floorMod((int)Math.floor(band), 17);
      if (layer == 5 || layer == 6 && p < .6) {
         return p < .85 ? Blocks.DRIPSTONE_BLOCK : Blocks.TUFF;
      }
      double q = soft(x + y * .3, z - y * .3, 9, 12) + (p - .5) * .16;
      if (y > 15 && q < .62 || q > .66) {
         return p < .1 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE;
      }
      return Math.floorMod(y, 4) == 3 && y < 17 ? Blocks.POLISHED_TUFF : Blocks.TUFF;
   }

   private static Block ground(int x, int z, double h) {
      double p = Sculpt.hash(x, 1, z), dust = soft(x, z, 5, 14) + .5 * soft(x, z, 2.2, 15);
      if (z >= 51 && Math.abs(x) < 38 && h == 0) {
         return Math.abs(x) <= 2 && z <= 72 && z >= 49 ? p < .22 - (z - 60) * .012 ? Blocks.PINK_TERRACOTTA : Blocks.RED_WOOL : Math.floorMod(x, 5) == 0 || Math.floorMod(z, 5) == 0 ? Blocks.POLISHED_TUFF : dust > 1.1 ? Blocks.CALCITE : Blocks.POLISHED_DEEPSLATE;
      }
      if (Math.abs(x) <= 4 && z <= -8 && z >= -28) {
         // the breastbone, worn flat by sleds
         return Math.abs(x) == 2 ? Blocks.SMOOTH_SANDSTONE : p < .25 ? Blocks.BONE_BLOCK : p < .6 ? Blocks.CALCITE : Blocks.SMOOTH_SANDSTONE;
      }
      if (dust > 1.0) {
         return p < .6 ? Blocks.CALCITE : Blocks.SMOOTH_SANDSTONE;
      }
      if (dust > .86) {
         return p < (dust - .86) * 5 ? Blocks.CALCITE : p < .8 ? Blocks.ANDESITE : Blocks.TUFF;
      }
      double q = soft(x, z, 6, 16);
      return q > .6 ? p < .3 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD : q > .4 ? p < .25 ? Blocks.DRIPSTONE_BLOCK : p < .5 ? Blocks.PACKED_MUD : Blocks.TUFF : p < .2 ? Blocks.COBBLED_DEEPSLATE : Blocks.TUFF;
   }

   void build(FloorCanvas c) {
      for (int x = -R; x < R; x++) {
         for (int z = -R; z < R; z++) {
            double h = this.floor(x, z);
            double low = 1e9;
            int high = -1000;
            for (int k = 0; k < 4; k++) {
               int nx = x + (k == 0 ? 1 : k == 1 ? -1 : 0), nz = z + (k == 2 ? 1 : k == 3 ? -1 : 0);
               double n = Math.abs(nx) > R || Math.abs(nz) > R ? NONE : this.floor(nx, nz);
               if (n != NONE) {
                  low = Math.min(low, n);
                  high = Math.max(high, this.roof(nx, nz));
               }
            }
            if (h == NONE) {
               if (low < 1e8) {
                  for (int y = (int)Math.floor(low) - 1; y <= high; y++) {
                     c.set(x, y, z, rock(x, y, z));
                  }
               }
               continue;
            }
            this.floor(c, x, z, h, low);
            int roof = this.roof(x, z);
            for (int y = roof; y <= Math.max(roof, high - 1); y++) {
               double fold = sag(x, z);
               double p = Sculpt.hash(x, y, z);
               c.set(x, y, z, fold > 6.6 && p < .75 ? Blocks.DRIPSTONE_BLOCK : fold < 1.6 ? Blocks.TUFF : p < .86 ? Blocks.DEEPSLATE : Blocks.COBBLED_DEEPSLATE);
            }
            if (sag(x, z) > 4.6 && Sculpt.hash(x, 77, z) < .07 && roof - h > 14) {
               int n = 1 + (int)(Sculpt.hash(x, 78, z) * 4);
               for (int j = 0; j < n; j++) {
                  DripstoneThickness thick = j == n - 1 ? DripstoneThickness.TIP : j == n - 2 ? DripstoneThickness.FRUSTUM : j == 0 ? DripstoneThickness.BASE : DripstoneThickness.MIDDLE;
                  c.set(x, roof - 1 - j, z, Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN).setValue(PointedDripstoneBlock.THICKNESS, thick));
               }
            }
         }
      }
      this.road(c);
      this.gallery(c);
      this.track(c);
   }

   private void floor(FloorCanvas c, int x, int z, double h, double low) {
      int t = (int)Math.floor(h) - 1;
      boolean half = h != Math.floor(h), walked = walk(x, z) != NONE;
      Block g = walked ? ground(x, z, h) : rock(x, t, z);
      if (!walked && Sculpt.hash(x, 31, z) < .3) {
         g = Sculpt.hash(x, 32, z) < .5 ? Blocks.DRIPSTONE_BLOCK : Blocks.PACKED_MUD;
      }
      boolean slope = h > -8 && h < 0 && h != -4 || half;
      if (slope && Math.abs(x) > 4 || slope && z < -40) {
         // ramps of planks between copper edges, so they are seen for what they are
         boolean edge = z == -37 || z == -29 || z == -49 || z == -43 || Math.abs(x) == 6;
         g = edge ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.SPRUCE_PLANKS;
         if (half) {
            c.set(x, t + 1, z, slab(edge ? Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB : Blocks.SPRUCE_SLAB));
         }
      } else if (half) {
         c.set(x, t + 1, z, slab(Math.abs(x) == 2 ? Blocks.SMOOTH_SANDSTONE_SLAB : Sculpt.hash(x, 6, z) < .5 ? Blocks.SMOOTH_SANDSTONE_SLAB : Blocks.SMOOTH_QUARTZ_SLAB));
      }
      c.set(x, t, z, g);
      for (int y = (int)Math.floor(Math.min(low, h)) - 1; y < t; y++) {
         c.set(x, y, z, y == t - 1 && Sculpt.hash(x, y, z) < .3 ? Blocks.POLISHED_TUFF : rock(x, y, z));
      }
   }

   /** How high feet are on the arm's road here, or NONE. */
   static double road(double x, double z) {
      double best = 1e9, y = NONE;
      for (int k = 0; k + 1 < ROAD.length; k++) {
         double[] a = ROAD[k], b = ROAD[k + 1];
         double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / (dx * dx + dz * dz), 0, 1);
         double d = Math.hypot(a[0] + dx * t - x, a[1] + dz * t - z);
         if (d < best) {
            best = d;
            y = a[2] + (b[2] - a[2]) * t;
         }
      }
      return best <= 2.25 ? Math.round(y * 2) / 2.0 : NONE;
   }

   private void road(FloorCanvas c) {
      for (int x = -60; x <= -36; x++) {
         for (int z = -14; z <= 52; z++) {
            double h = road(x, z);
            if (h == NONE || h < .5) {
               continue;
            }
            int t = (int)Math.floor(h) - 1;
            boolean edge = false;
            for (int k = 0; k < 4; k++) {
               edge |= road(x + (k == 0 ? 1 : k == 1 ? -1 : 0), z + (k == 2 ? 1 : k == 3 ? -1 : 0)) == NONE;
            }
            Block plank = Sculpt.hash(x, 41, Math.floorDiv(z, 2)) < .25 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS;
            if (h != Math.floor(h)) {
               c.set(x, t + 1, z, slab(edge ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB));
               if (t >= 0) {
                  c.set(x, t, z, h > 4 ? slabTop(Blocks.DARK_OAK_SLAB) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
            } else {
               c.set(x, t, z, edge ? Blocks.DARK_OAK_PLANKS : plank);
            }
            // low down there is nothing to crawl under
            for (int y = 0; y < t && h <= 4; y++) {
               c.set(x, y, z, edge ? Blocks.DARK_OAK_PLANKS : Blocks.PACKED_MUD);
            }
         }
      }
   }

   private static BlockState slabTop(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   private void gallery(FloorCanvas c) {
      int y = GALLERY - 1;
      for (int z = -56; z <= -8; z++) {
         for (int x = -44; x <= -39; x++) {
            boolean rail = x == -44 || x == -39;
            c.set(x, y, z, rail ? Blocks.DARK_OAK_PLANKS : Sculpt.hash(Math.floorDiv(x, 2), 43, z) < .2 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS);
            if (rail && !(x == -44 && z >= -13) || z == -8) {
               c.set(x, y + 1, z, Blocks.DARK_OAK_FENCE);
            }
            if (rail && Math.floorMod(z, 8) == 0) {
               for (int q = 0; q < y; q++) {
                  if (this.floor(x, z) == 0 && c.empty(x, q, z)) {
                     c.set(x, q, z, Blocks.DARK_OAK_LOG);
                  }
               }
               c.set(x, y - 1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
         }
      }
      // the way down at its north end
      BlockState stair = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
      for (int k = 0; k <= 13; k++) {
         int z = -57 - k;
         for (int x = -44; x <= -39; x++) {
            boolean rail = x == -44 || x == -39;
            c.set(x, y - k, z, rail ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : stair);
            if (rail) {
               c.set(x, y - k + 1, z, Blocks.DARK_OAK_FENCE);
            }
            if (y - k - 1 >= 0) {
               c.set(x, y - k - 1, z, rail ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            }
            if (rail && k == 6) {
               for (int q = 0; q < y - k; q++) {
                  c.set(x, q, z, Blocks.DARK_OAK_LOG);
               }
            }
            // too low to stand under: closed
            if (y - k <= 3) {
               for (int q = 0; q < y - k; q++) {
                  c.set(x, q, z, Blocks.SPRUCE_PLANKS);
               }
            }
         }
      }
   }

   private void track(FloorCanvas c) {
      for (int z = -9; z <= 47; z++) {
         c.set(0, 0, z, Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE, RailShape.NORTH_SOUTH));
         c.set(0, -1, z, Math.floorMod(z, 2) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.TUFF);
      }
   }

   // ---------------------------------------------------------------- light

   /** A light that comes on with the rest: where, how strong, and when, in ticks after the moment has begun. */
   public record Lamp(int x, int y, int z, int level, int when) {
   }

   /** When the light has come this far north. */
   static int when(double z) {
      return (int)Math.round(88 + Math.clamp((-9 - z) / 45, -.85, 1.12) * 48);
   }

   /** Lays the unseen light over all ground that is walked, and tells which of it waits for the moment. */
   List<Lamp> lights(FloorCanvas c) {
      List<Lamp> row = new ArrayList<>();
      for (int x = -77; x <= 77; x += 7) {
         for (int z = -77; z <= 77; z += 7) {
            for (int k = 0; k < 9; k++) {
               int px = x + (k % 3 == 1 ? 2 : k % 3 == 2 ? -2 : 0), pz = z + (k / 3 == 1 ? 2 : k / 3 == 2 ? -2 : 0);
               double h = Math.abs(px) >= R || Math.abs(pz) >= R ? NONE : walk(px, pz);
               if (h == NONE) {
                  continue;
               }
               int y = (int)Math.ceil(h) + 4;
               if (!c.empty(px, y, pz)) {
                  continue;
               }
               this.put(c, row, px, y, pz, pz > 50 ? 10 : 9);
               break;
            }
         }
      }
      return row;
   }

   void put(FloorCanvas c, List<Lamp> row, int x, int y, int z, int level) {
      if (!c.empty(x, y, z)) {
         return;
      }
      boolean waits = z < 9 && x > -46;
      c.set(x, y, z, light(waits ? DARK : level));
      if (waits) {
         row.add(new Lamp(x, y, z, level, when(z)));
      }
   }
}
