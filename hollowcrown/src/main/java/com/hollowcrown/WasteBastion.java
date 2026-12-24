package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Greywaste: the fallen bastion (docs/overhaul/outer/ash-bastion.md). A five-pointed fort with its gate to the east,
 * towards the road. The siege came from the west: that side is breached and buried, the east still stands.
 * Heights h count from the yard's paving (p.y0); one stands on h = 0 at h 1. Everything follows from three fields:
 * `limit` (how high the walls were left), `rubble` and `drift` (what fell and what blew in).
 */
final class WasteBastion {
   private static final int R = 50;
   /** The pentagon's corners, the points of its bastions, and the walk on its walls. */
   private static final double CORNER = 38, TIP = 47, NECK = 8, SHOULDER = 5, FACE = CORNER * Math.cos(Math.PI / 5), THICK = 5;
   private static final int WALK = 12, GATE_TOP = 27;
   private static final double TOWER = 5.5;
   private static final int TOWER_X = 30, TOWER_Z = 8;

   /** Where the wall was beaten down: x, z, half width, height left, steepness of the broken ends. */
   private static final double[][] BREACHES = {{-24, 19, 4.5, 1.5, 1.5}, {-25, -18, 3, 4.5, 1.7}, {-21, 34, 2.5, 4, 1.0}, {-20, -36, 2, 6, 0.9}, {-46, 2, 4, 2, 0.7}};
   /** What fell: x, z, reach west, reach east, reach north and south, height. */
   private static final double[][] FANS = {{-26, 20, 13, 17, 9, 2.6}, {-27, -19, 13, 15, 8, 5.4}, {-23, 35, 11, 8, 8, 4}, {-22, -37, 10, 8, 7, 4.5}, {-14, 1, 11, 9, 10, 4.2}, {-41, 1, 7, 14, 10, 3.5}};
   /** Stone shot thrown by the besiegers: x, h, z. */
   private static final int[][] SHOT = {{-30, 3, 5}, {-19, 1, 12}, {-16, 1, -17}, {9, 0, -15}, {-9, 10, -13}, {-37, 1, 33}, {-3, 1, 21}};

   private final WastePiece p;
   private final double[][] poly = new double[25][];
   /** How high something built stands in each column, for the drifts. */
   private final int[][] built = new int[2 * R + 1][2 * R + 1];

   private WasteBastion(WastePiece p) {
      this.p = p;
      for (int k = 0; k < 5; k++) {
         double a = Math.PI / 5 + k * 2 * Math.PI / 5, c = Math.cos(a), s = Math.sin(a);
         double nu = CORNER - NECK * Math.cos(Math.toRadians(54)), nv = NECK * Math.sin(Math.toRadians(54));
         double su = nu + SHOULDER * Math.cos(Math.PI / 5), sv = nv + SHOULDER * Math.sin(Math.PI / 5);
         double[][] local = {{nu, -nv}, {su, -sv}, {TIP, 0}, {su, sv}, {nu, nv}};
         for (int i = 0; i < 5; i++) {
            this.poly[5 * k + i] = new double[] {local[i][0] * c - local[i][1] * s, local[i][0] * s + local[i][1] * c};
         }
      }
   }

   static void build(WastePiece p) {
      WasteBastion b = new WasteBastion(p);
      b.yard();
      b.walls();
      b.keep();
      b.gate();
      b.huts();
      b.fallen();
      b.siege();
      b.casemates();
      b.chests();
   }

   // ---- small tools ----

   private void put(int x, int h, int z, BlockState s) {
      if (Math.abs(x) <= R && Math.abs(z) <= R) {
         this.p.set(x, this.p.y0 + h, z, s);
      }
   }

   private void put(int x, int h, int z, Block b) {
      this.put(x, h, z, b.defaultBlockState());
   }

   private BlockState at(int x, int h, int z) {
      return this.p.get(x, this.p.y0 + h, z);
   }

   private boolean solid(int x, int h, int z) {
      BlockState s = this.at(x, h, z);
      return s != null && !s.isAir();
   }

   private void air(int x, int h, int z) {
      this.put(x, h, z, WastePiece.AIR);
   }

   private int ground(int x, int z) {
      return this.p.ground(x, z) - this.p.y0;
   }

   private double n(double x, double z, int salt) {
      return Terrain.noise((this.p.site.x() + x), (this.p.site.z() + z), 7300 + salt);
   }

   /** Smooth noise with bumps about `size` blocks wide. */
   private double n(double x, double z, double size, int salt) {
      return Terrain.noise((this.p.site.x() + x) / size, (this.p.site.z() + z) / size, 7300 + salt);
   }

   /** 0 to 1, steady for a block. */
   private double u(int x, int h, int z) {
      return (this.p.hash(x, h, z) & 0xFFFF) / 65536.0;
   }

   private static BlockState slab(Block b, boolean top) {
      return b.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   private static BlockState stair(Block b, Direction up, boolean flipped) {
      return b.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, flipped ? Half.TOP : Half.BOTTOM);
   }

   private static BlockState log(Block b, Direction.Axis axis) {
      return b.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** The masonry: dark footings, a band of tuff, weathered brick above, in broad patches and not in speckles. */
   private BlockState stone(int x, int h, int z) {
      double w = this.n(x + z * 0.8, h * 1.7 + (x - z) * 0.35, 6, 1), fine = this.u(x, h, z), foot = 4.4 + 1.8 * this.n(x + z, x - z, 7, 2);
      if (h <= foot) {
         return (w > 0.25 ? Blocks.COBBLED_DEEPSLATE : fine < 0.16 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
      }
      if (h <= foot + 3) {
         return (w > 0.3 ? Blocks.TUFF : Blocks.TUFF_BRICKS).defaultBlockState();
      }
      // soot where the fire licked up, on the side of the siege
      if (x < -6 && this.n(x + z * 0.7, h * 0.6, 5, 3) > 0.42) {
         return (fine < 0.5 ? Blocks.DEEPSLATE_BRICKS : Blocks.CRACKED_DEEPSLATE_BRICKS).defaultBlockState();
      }
      return (w > 0.5 ? Blocks.ANDESITE : w < -0.12 ? Blocks.TUFF_BRICKS : fine < 0.13 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
   }

   private BlockState rubbleStone(int x, int h, int z) {
      double w = this.n(x, z + h * 2, 3.5, 4);
      return (w > 0.35 ? Blocks.COBBLED_DEEPSLATE : w > 0.05 ? Blocks.COBBLESTONE : w > -0.25 ? Blocks.CRACKED_STONE_BRICKS : w > -0.45 ? Blocks.GRAVEL : Blocks.TUFF).defaultBlockState();
   }

   private static BlockState ash() {
      return Fill.state(Mat.ASH);
   }

   private static BlockState layers(int eighths) {
      return eighths >= 8 ? ash() : Fill.state(Mat.of(Mat.ASH_LAYERS, eighths));
   }

   // ---- the plan ----

   private int edge;
   private double along;

   /** Depth inside the star's outer face, negative outside; leaves the nearest side in `edge` and the way along it in `along`. */
   private double depth(double x, double z) {
      double best = 1e9;
      boolean in = false;
      for (int i = 0; i < this.poly.length; i++) {
         double[] a = this.poly[i], b = this.poly[(i + 1) % this.poly.length];
         double ex = b[0] - a[0], ez = b[1] - a[1], len = Math.hypot(ex, ez), t = ((x - a[0]) * ex + (z - a[1]) * ez) / len, c = Math.max(0, Math.min(len, t));
         double d = Math.hypot(x - a[0] - ex / len * c, z - a[1] - ez / len * c);
         if (d < best) {
            best = d;
            this.edge = i;
            this.along = t - len / 2;
         }
         if (a[1] > z != b[1] > z && x < a[0] + (z - a[1]) / ez * ex) {
            in = !in;
         }
      }
      return in ? best : -best;
   }

   /** Which bastion a point lies towards. */
   private static int corner(double x, double z) {
      return Math.floorMod((int) Math.floor(Math.atan2(z, x) / (2 * Math.PI / 5)), 5);
   }

   /** How far out towards bastion k's point. */
   private static double out(int k, double x, double z) {
      double a = Math.PI / 5 + k * 2 * Math.PI / 5;
      return x * Math.cos(a) + z * Math.sin(a);
   }

   private static double side(int k, double x, double z) {
      double a = Math.PI / 5 + k * 2 * Math.PI / 5;
      return -x * Math.sin(a) + z * Math.cos(a);
   }

   /** How high the siege left the outer walls here. */
   private double limit(int x, int z) {
      double jag = 1.5 * this.n(Math.floorDiv(x, 2) * 2, Math.floorDiv(z, 2) * 2, 3.3, 5), to = -x * 0.97 + z * 0.1;
      double lim = 18 - 7 * Terrain.smooth(22, 44, to) + (to > 5 ? 2 * jag : 0);
      for (double[] b : BREACHES) {
         lim = Math.min(lim, b[3] + b[4] * Math.max(0, Math.hypot(x - b[0], z - b[1]) - b[2]) + jag);
      }
      return lim;
   }

   private double rubble(int x, int z) {
      double most = 0;
      for (double[] f : FANS) {
         double dx = x - f[0], dz = z - f[1], d = Math.hypot(dx / (dx < 0 ? f[2] : f[3]), dz / f[4]);
         if (d < 1) {
            most = Math.max(most, f[5] * Math.pow(1 - d, 0.9) * (1 + 0.22 * this.n(x, z, 4, 6)));
         }
      }
      return most;
   }

   // ---- yard ----

   private boolean paved(int x, int z) {
      double bend = 4 * Terrain.smooth(26, 6, x);
      return x > 4 && Math.abs(z - bend) < 2.6 + 0.8 * this.n(x, z, 4, 8) && this.n(x, z, 5, 9) > -0.5;
   }

   private void yard() {
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double d = this.depth(x, z);
            if (d > 1) {
               for (int h = this.ground(x, z) + 1; h < 0; h++) {
                  this.put(x, h, z, Blocks.TUFF);
               }
               double w = this.n(x, z, 8, 10), v = this.n(x, z, 3, 11);
               BlockState top = this.paved(x, z) ? this.flag(x, z) : w > 0.35 ? (v > 0 ? Blocks.COBBLESTONE : Blocks.GRAVEL).defaultBlockState()
                     : w < -0.4 ? (v > 0.1 ? Blocks.COARSE_DIRT : Blocks.GRAVEL).defaultBlockState() : ash();
               this.put(x, 0, z, top);
               for (int h = 1; h <= Math.max(10, this.ground(x, z) + 2); h++) {
                  this.air(x, h, z);
               }
            } else if (x > 31 && this.paved(x, z) && this.ground(x, z) > -4) {
               // the old way out to the road
               int g = this.ground(x, z);
               this.put(x, g, z, this.flag(x, z));
               this.air(x, g + 1, z);
            }
         }
      }
   }

   private BlockState flag(int x, int z) {
      double w = this.n(x, z, 3, 12);
      return (w > 0.4 ? Blocks.GRAVEL : w > 0.1 ? Blocks.COBBLESTONE : w > -0.3 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_TUFF).defaultBlockState();
   }

   // ---- the star ----

   private void walls() {
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double d = this.depth(x, z);
            int e = this.edge;
            double s = this.along;
            boolean curtain = e % 5 == 4;
            int k = corner(x, z);
            boolean body = d < THICK || out(k, x, z) > 31.5;
            if (d < -4 || !body) {
               continue;
            }
            double lim = this.limit(x, z);
            int low = Math.min(0, this.ground(x, z)) - 4;
            boolean buttress = curtain && (Math.abs(Math.abs(s) - 8.4) < 1.2 || Math.abs(Math.abs(s) - 2.8) < 1.2) && e / 5 != 4;
            int top = Integer.MIN_VALUE;
            for (int h = low; h <= Math.min(WALK, (int) Math.floor(lim)); h++) {
               double face = -1.7 * Math.max(0, 1 - Math.max(0, h) / 6.0);
               if (buttress && h <= 9) {
                  face = Math.min(face, -1.6 - 1.0 * (1 - h / 9.0));
               }
               if (h >= WALK - 1) {
                  face = -1;
               }
               if (d < face) {
                  continue;
               }
               if (h == WALK - 1 && d < 0) {
                  this.put(x, h, z, slab(Blocks.TUFF_BRICK_SLAB, true));
               } else if (h == WALK && d >= 0.6) {
                  this.put(x, h, z, this.n(x, z, 4, 13) > 0.3 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
               } else if (h == 7 && d < 0.8 && !buttress) {
                  this.put(x, h, z, Blocks.POLISHED_TUFF);
               } else if (d > 3 && out(k, x, z) > 33 && lim < WALK) {
                  // the earth a bastion is filled with, laid bare
                  this.put(x, h, z, this.n(x, z + 2 * h, 4, 14) > 0.45 ? Blocks.COARSE_DIRT : this.n(x, z + 2 * h, 4, 14) > 0 ? Blocks.TUFF : Blocks.GRAVEL);
               } else {
                  this.put(x, h, z, this.stone(x, h, z));
               }
               top = h;
            }
            if (top == Integer.MIN_VALUE) {
               continue;
            }
            // buttresses end in a slope
            if (buttress && d < -0.9 && top == 9) {
               this.put(x, 10, z, slab(Blocks.STONE_BRICK_SLAB, false));
            }
            if (lim < WALK && lim - Math.floor(lim) >= 0.5 && top == (int) Math.floor(lim)) {
               this.put(x, top + 1, z, slab(this.u(x, top, z) < 0.5 ? Blocks.STONE_BRICK_SLAB : Blocks.COBBLESTONE_SLAB, false));
            }
            this.built[x + R][z + R] = top;
            if (lim >= WALK + 1 && d >= -1 && d < 0.6) {
               double beat = Math.floorMod((int) Math.round(s + 40), 4);
               boolean gone = this.n(x, z, 6, 15) > 0.62 - 0.5 * Terrain.smooth(-10, 25, -x);
               this.put(x, WALK + 1, z, this.stone(x, WALK, z));
               if (beat < 2.5 && !gone) {
                  this.put(x, WALK + 2, z, this.stone(x, WALK + 1, z));
                  this.put(x, WALK + 3, z, slab(Blocks.STONE_BRICK_SLAB, false));
               }
            } else if (lim >= WALK && d >= 0.6) {
               int thin = (int) Math.round(3.4 * this.n(x, z, 5, 16));
               if (thin > 0) {
                  this.put(x, WALK + 1, z, layers(thin));
               }
            }
         }
      }
      this.niches();
      this.stairs(0, 1);
      this.stairs(3, -1);
      // a postern in the north wall
      this.tunnel(3, -13.2, 1.1, 3, -4, 6);
   }

   /** Inner faces: arched niches three deep, each with a slit to shoot through. */
   private void niches() {
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double d = this.depth(x, z), s = this.along;
            if (this.edge % 5 != 4 || this.edge / 5 == 4 || d < -2.6 || d > THICK || this.limit(x, z) < 8 || out(corner(x, z), x, z) > 34) {
               continue;
            }
            for (double c : new double[] {-11.2, -5.6, 0, 5.6, 11.2}) {
               double w = Math.abs(s - c);
               if (d >= 2 && w < 1.7) {
                  for (int h = 1; h <= (w < 0.8 ? 4 : 3); h++) {
                     this.air(x, h, z);
                  }
               } else if (d < 2 && w < 0.62) {
                  for (int h = 2; h <= 4; h++) {
                     this.air(x, h, z);
                  }
               }
            }
         }
      }
   }

   /** A straight stair up the inner face of the wall after bastion k, climbing east. */
   private void stairs(int k, int sign) {
      for (int x = -2; x <= 10; x++) {
         for (int z = -R; z <= R; z++) {
            double d = this.depth(x, z);
            if (z * sign < 0 || this.edge != k * 5 + 4 || d < THICK - 0.7 || d >= THICK + 2.4) {
               continue;
            }
            int step = x + 2;
            for (int h = 0; h < step; h++) {
               this.put(x, h, z, this.stone(x, h, z));
            }
            this.put(x, step, z, step == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : stair(Blocks.STONE_BRICK_STAIRS, Direction.EAST, false));
            for (int h = step + 1; h <= Math.max(step + 3, WALK + 2); h++) {
               this.air(x, h, z);
            }
            this.built[x + R][z + R] = step;
         }
      }
   }

   /** A way straight through the wall after bastion k. */
   private void tunnel(int k, double at, double half, int high, double from, double to) {
      for (int x = -R; x <= R; x++) {
         for (int z = -R; z <= R; z++) {
            double d = this.depth(x, z);
            if (this.edge == k * 5 + 4 && Math.abs(this.along - at) < half && d >= from && d <= to) {
               this.put(x, 0, z, Blocks.COBBLESTONE);
               for (int h = 1; h <= high; h++) {
                  this.air(x, h, z);
               }
            }
         }
      }
   }

   /** Rooms inside the two eastern bastions, entered from the yard. */
   private void casemates() {
      for (int k : new int[] {0, 4}) {
         for (int x = 0; x <= R; x++) {
            for (int z = -R; z <= R; z++) {
               double o = out(k, x, z), s = Math.abs(side(k, x, z));
               boolean room = o > 33 && o < 42 && s < Math.min(4.6, 46.5 - o - 1.6), way = o > 26 && o <= 34 && s < 1.25;
               if (!room && !way) {
                  continue;
               }
               this.put(x, 0, z, this.n(x, z, 3, 20) > 0.2 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
               for (int h = 1; h <= (room ? s < 2.4 ? 6 : 5 : 3); h++) {
                  this.air(x, h, z);
               }
            }
         }
         // ribs under the vault, a rack and what is left of the stores
         double a = Math.PI / 5 + k * 2 * Math.PI / 5;
         for (double[] q : new double[][] {{35, 3.6}, {35, -3.6}, {39, 3.6}, {39, -3.6}}) {
            int x = (int) Math.round(q[0] * Math.cos(a) - q[1] * Math.sin(a)), z = (int) Math.round(q[0] * Math.sin(a) + q[1] * Math.cos(a));
            for (int h = 1; h <= 4; h++) {
               this.put(x, h, z, Blocks.POLISHED_DEEPSLATE);
            }
            this.put(x, 5, z, Blocks.CHISELED_DEEPSLATE);
         }
      }
      this.put(28, 1, 27, Blocks.BARREL);
      this.put(33, 1, -20, Blocks.BARREL);
      this.put(33, 2, -20, Blocks.COBWEB);
      this.put(28, 1, -25, Blocks.BARREL);
   }

   // ---- the keep ----

   private static final int KX0 = -14, KX1 = 4, KZ0 = -12, KZ1 = 8;

   private double keepLimit(int x, int z) {
      double jag = 1.8 * this.n(Math.floorDiv(x, 2) * 2, Math.floorDiv(z, 2) * 2, 3.1, 30);
      return 2.5 + 1.95 * Math.max(0, Math.hypot(x + 15, (z - 1) * 0.6) - 4.8) + jag;
   }

   private void keep() {
      for (int x = KX0 - 1; x <= KX1 + 1; x++) {
         for (int z = KZ0 - 1; z <= KZ1 + 1; z++) {
            int in = Math.min(Math.min(x - KX0, KX1 - x), Math.min(z - KZ0, KZ1 - z));
            boolean turret = Math.min(x - KX0, KX1 - x) <= 3 && Math.min(z - KZ0, KZ1 - z) <= 3;
            if (in < 0 && !turret) {
               // a sloped foot
               if (this.keepLimit(x, z) > 4) {
                  this.put(x, 1, z, this.stone(x, 1, z));
                  this.put(x, 2, z, slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
               }
               continue;
            }
            double lim = this.keepLimit(x, z);
            int full = turret ? 27 : 24, top = (int) Math.min(full, Math.floor(lim));
            boolean wall = turret || in < 3;
            for (int h = -4; h <= top && wall; h++) {
               if (!turret && in == 2 && h > 14) {
                  continue;
               }
               boolean band = (h == 7 || h == 14 || h == 21) && (turret ? in < 0 : in == 0);
               boolean quoin = turret && Math.min(x - KX0, KX1 - x) < 0 && Math.min(z - KZ0, KZ1 - z) < 0;
               this.put(x, h, z, band ? Blocks.POLISHED_TUFF.defaultBlockState() : quoin || h > full - 2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : this.stone(x, h, z));
            }
            if (wall) {
               this.built[x + R][z + R] = top;
               if (top < full && lim - Math.floor(lim) >= 0.5) {
                  this.put(x, top + 1, z, slab(Blocks.STONE_BRICK_SLAB, false));
               } else if (top == full && (turret ? in <= 0 : in == 0) && Math.floorMod(x + z, 3) != 0) {
                  this.put(x, top + 1, z, this.stone(x, top, z));
                  if (turret) {
                     this.put(x, top + 2, z, slab(Blocks.STONE_BRICK_SLAB, false));
                  }
               }
               continue;
            }
            // the rooms: paving below, charred boards above, torn off towards the breach
            this.put(x, 0, z, this.n(x, z, 3, 31) > 0.25 ? Blocks.CRACKED_DEEPSLATE_TILES : this.n(x, z, 3, 31) < -0.4 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
            for (int h = 1; h <= 26; h++) {
               this.air(x, h, z);
            }
            for (int f = 7; f <= 21; f += 7) {
               boolean beam = Math.floorMod(z, 4) == 1;
               if (lim > f + 2.5) {
                  this.put(x, f, z, lim < f + 3.8 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : this.n(x, z + f, 3, 32) > 0.3 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
               if (beam && lim > f - 2 - 3 * this.u(0, f, z)) {
                  this.put(x, f - 1, z, log(lim < f + 5 ? Blocks.BASALT : Blocks.DARK_OAK_LOG, Direction.Axis.X));
               }
            }
         }
      }
      this.keepOpenings();
      this.cellar();
      for (int f = -7; f <= 14; f += 7) {
         this.flight(f);
      }
   }

   /** A flight of seven steps by the east wall, climbing north from floor f to the next. */
   private void flight(int f) {
      for (int x = 0; x <= 1; x++) {
         for (int i = 1; i <= 7; i++) {
            int z = -1 - i;
            if (i >= 3 && i < 7) {
               this.air(x, f + 7, z);
               this.air(x, f + 6, z);
            }
         }
         for (int i = 1; i <= 7; i++) {
            int z = -1 - i;
            this.put(x, f + i, z, stair(f < 0 ? Blocks.DEEPSLATE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false));
            if (i > 1) {
               this.put(x, f + i - 1, z, stair(f < 0 ? Blocks.DEEPSLATE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, true));
            }
            for (int h = f + i + 1; h <= f + i + 3 && i < 7; h++) {
               this.air(x, h, z);
            }
         }
      }
   }

   private void keepOpenings() {
      // the door, to the south of the east face, out of line with the gate
      for (int x = KX1 - 2; x <= KX1 + 1; x++) {
         for (int z = 1; z <= 3; z++) {
            this.put(x, 0, z, Blocks.POLISHED_ANDESITE);
            for (int h = 1; h <= (z == 2 ? 5 : 4); h++) {
               this.air(x, h, z);
            }
         }
      }
      for (int h = 1; h <= 4; h++) {
         this.put(KX1 + 1, h, 0, Blocks.POLISHED_DEEPSLATE);
         this.put(KX1 + 1, h, 4, Blocks.POLISHED_DEEPSLATE);
      }
      this.put(KX1 + 1, 5, 0, Blocks.CHISELED_DEEPSLATE);
      this.put(KX1 + 1, 5, 4, Blocks.CHISELED_DEEPSLATE);
      this.put(KX1 + 1, 5, 1, stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.NORTH, true));
      this.put(KX1 + 1, 5, 3, stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.SOUTH, true));
      for (int z = 0; z <= 4; z++) {
         this.put(KX1 + 1, 6, z, Blocks.POLISHED_DEEPSLATE);
      }
      // slits low down, tall windows above, the great ones on the second floor
      for (int z : new int[] {-6, -5, -2, -1, 2, 3}) {
         for (int x = KX1 - 2; x <= KX1; x++) {
            for (int h = 16; h <= 19; h++) {
               this.window(x, h, z);
            }
         }
      }
      for (int f = 0; f <= 21; f += 7) {
         for (int z : new int[] {-6, -2, 2}) {
            for (int x = KX1 - 2; x <= KX1; x++) {
               for (int h = f + 3; h <= f + (f == 0 ? 4 : 5) && !(f == 0 && z == 2) && f < 21; h++) {
                  this.window(x, h, z);
               }
            }
         }
         for (int x : new int[] {-8, -5, -2}) {
            for (int q = 0; q <= 2; q++) {
               for (int h = f + 3; h <= f + (f == 0 ? 4 : 5) && f < 21; h++) {
                  this.window(x, h, KZ0 + q);
                  this.window(x, h, KZ1 - q);
               }
            }
         }
      }
   }

   private void window(int x, int h, int z) {
      if (this.solid(x, h, z)) {
         this.air(x, h, z);
      }
   }

   /** Below the hall: a pillared cellar, open to the sky where the floor fell in, and the strongroom to the west. */
   private void cellar() {
      for (int x = -13; x <= 3; x++) {
         for (int z = -11; z <= 7; z++) {
            boolean room = x >= -11 && x <= 1 && z >= -9 && z <= 5;
            for (int h = -8; h <= -1; h++) {
               if (room && h > -7) {
                  this.air(x, h, z);
               } else {
                  this.put(x, h, z, h == -7 && room ? this.n(x, z, 3, 33) > 0.2 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES : this.n(x + z, h * 2, 4, 34) > 0.3 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
               }
            }
            if (!room) {
               continue;
            }
            // arches between the pillars carry the hall
            boolean px = x == -8 || x == -3, pz = z == -5 || z == 1;
            if (px && pz) {
               for (int h = -6; h <= -1; h++) {
                  this.put(x, h, z, h == -6 || h == -2 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE);
               }
            } else if (px || pz) {
               this.put(x, -1, z, Blocks.DEEPSLATE_BRICKS);
            }
         }
      }
      // the hole, and the heap under it
      for (int x = -11; x <= -4; x++) {
         for (int z = -9; z <= 5; z++) {
            double d = Math.hypot(x + 7.5, z + 2) + 0.9 * this.n(x, z, 2.5, 35);
            if (d < 2.7) {
               this.air(x, 0, z);
               this.air(x, -1, z);
            }
            double heap = 3.4 - 0.75 * d;
            for (int h = 0; h < Math.floor(heap); h++) {
               this.put(x, -6 + h, z, this.rubbleStone(x, h, z));
            }
            if (heap > 0 && heap - Math.floor(heap) >= 0.5) {
               this.put(x, -6 + (int) Math.floor(heap), z, slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
            }
         }
      }
      for (int x = -19; x <= -12; x++) {
         for (int z = -5; z <= 1; z++) {
            boolean room = x >= -18 && x <= -14 && z >= -4 && z <= 0, way = x > -14 && Math.abs(z + 2) <= 1;
            for (int h = -8; h <= -1; h++) {
               if (h > -7 && h < (way ? -3 : -1) && (room || way)) {
                  this.air(x, h, z);
               } else if (x < -13) {
                  this.put(x, h, z, h == -7 && room ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
               }
            }
         }
      }
      for (int h = -6; h <= -4; h++) {
         this.put(-13, h, -3, Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, h == -4));
         this.put(-13, h, -1, Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.SOUTH, true).setValue(IronBarsBlock.NORTH, h == -4));
      }
      this.put(-16, -2, -2, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   // ---- the gate ----

   private void gate() {
      // the block between the towers
      for (int x = 24; x <= 35; x++) {
         for (int z = -5; z <= 5; z++) {
            int low = Math.min(0, this.ground(x, z)) - 4;
            boolean jetty = x > 33;
            for (int h = jetty ? 17 : low; h <= 23; h++) {
               this.put(x, h, z, h == 17 && jetty ? Blocks.POLISHED_TUFF.defaultBlockState() : this.gateStone(x, h, z));
            }
            if (jetty) {
               this.put(x, 16, z, stair(Blocks.STONE_BRICK_STAIRS, Direction.WEST, true));
            }
            if (x == 24 || x == 35) {
               this.put(x, 24, z, this.stone(x, 24, z));
               if (Math.floorMod(z, 3) != 1) {
                  this.put(x, 25, z, this.stone(x, 25, z));
                  this.put(x, 26, z, slab(Blocks.STONE_BRICK_SLAB, false));
               }
            }
            this.built[x + R][z + R] = 23;
         }
      }
      this.tower(TOWER_Z);
      this.tower(-TOWER_Z);
      // the way through, a pointed arch
      for (int x = 23; x <= 37; x++) {
         for (int z = -2; z <= 2; z++) {
            this.put(x, 0, z, this.flag(x, z));
            int high = x > 33 ? 15 : x == 33 || x == 24 ? 9 - Math.abs(z) + (z == 0 ? 0 : 1) - (Math.abs(z) == 2 ? 1 : 0) : 8;
            for (int h = 1; h <= high; h++) {
               this.air(x, h, z);
            }
         }
      }
      for (int z = -2; z <= 2; z++) {
         for (int h = 6; h <= 9; h++) {
            this.put(31, h, z, Blocks.IRON_BARS.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true));
         }
         // a dark frame round the arch and three tall lights over it
         if (z % 2 == 0) {
            for (int h = 12; h <= 14; h++) {
               this.put(33, h, z, Blocks.POLISHED_BLACKSTONE);
            }
         }
         this.put(33, 11, z, Blocks.POLISHED_TUFF);
      }
      // both leaves of the door, thrown back
      for (int x = 25; x <= 27; x++) {
         for (int h = 1; h <= 6; h++) {
            this.put(x, h, 3, h == 2 || h == 5 ? Blocks.POLISHED_BLACKSTONE : Blocks.DARK_OAK_PLANKS);
            this.put(x, h, -3, h == 2 || h == 5 ? Blocks.POLISHED_BLACKSTONE : Blocks.DARK_OAK_PLANKS);
         }
      }
      // the chamber over the way, with the winch
      for (int x = 26; x <= 31; x++) {
         for (int z = -4; z <= 4; z++) {
            this.put(x, 16, z, this.n(x, z, 3, 41) > 0.2 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
            for (int h = 17; h <= 21; h++) {
               this.air(x, h, z);
            }
            this.put(x, 22, z, Math.floorMod(x, 2) == 0 ? log(Blocks.DARK_OAK_LOG, Direction.Axis.Z) : Blocks.STONE_BRICKS.defaultBlockState());
         }
      }
      for (int z = -2; z <= 2; z++) {
         this.put(30, 18, z, log(z % 2 == 0 ? Blocks.BASALT : Blocks.CHAIN, Direction.Axis.Z));
      }
      this.put(30, 17, -2, Blocks.DARK_OAK_FENCE);
      this.put(30, 17, 2, Blocks.DARK_OAK_FENCE);
      for (int z : new int[] {-2, 0, 2}) {
         for (int h = 18; h <= 20; h++) {
            for (int x = 32; x <= 35; x++) {
               this.air(x, h, z);
            }
            if (z != 0) {
               this.air(24, h, z);
               this.air(25, h, z);
            }
         }
      }
      this.towerRooms();
   }

   /** The gate's stone: dark well up its height and dark again at the crown, so its outline holds against ash and sky. */
   private BlockState gateStone(int x, int h, int z) {
      if (h > 23 || h < 11 + 2.5 * this.n(x + z, x - z, 5, 42)) {
         return (this.u(x, h, z) < 0.14 ? Blocks.CRACKED_DEEPSLATE_BRICKS : this.n(x + z, h, 4, 43) > 0.45 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
      }
      return this.stone(x, h, z);
   }

   /** One gate tower: battered foot, two bands, a corbelled crown with tall fins. */
   private void tower(int cz) {
      for (int x = TOWER_X - 8; x <= TOWER_X + 8; x++) {
         for (int z = cz - 8; z <= cz + 8; z++) {
            double r = Math.hypot(x - TOWER_X, z - cz), turn = Math.atan2(z - cz, x - TOWER_X);
            for (int h = Math.min(0, this.ground(x, z)) - 4; h <= GATE_TOP + 7; h++) {
               double rim = TOWER + (h < 6 ? 1.4 * (1 - Math.max(0, h) / 6.0) : 0) + (h == 13 || h == 22 ? 0.6 : 0) + (h >= GATE_TOP - 1 ? 1.1 : h == GATE_TOP - 2 ? 0.6 : 0);
               if (r > rim + 0.05) {
                  continue;
               }
               if (h > GATE_TOP) {
                  if (r < rim - 1.25) {
                     continue;
                  }
                  // eight fins, tall and narrow, with a low wall between them
                  double off = Math.abs(Math.IEEEremainder(turn - Math.PI / 8, Math.PI / 4)) * rim;
                  int high = off < 0.75 ? 6 : off < 1.3 ? 3 : 1;
                  if (h - GATE_TOP <= high) {
                     this.put(x, h, z, this.gateStone(x, h, z));
                  }
                  continue;
               }
               boolean band = (h == 13 || h == 22 || h == GATE_TOP - 1) && r > rim - 1.2;
               this.put(x, h, z, band ? (h == 22 ? Blocks.POLISHED_TUFF : Blocks.POLISHED_DEEPSLATE).defaultBlockState() : this.gateStone(x, h, z));
            }
            if (r <= TOWER) {
               this.built[x + R][z + R] = GATE_TOP;
            }
         }
      }
   }

   private void towerRooms() {
      double inner = 3.7;
      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            double r = Math.hypot(dx, dz);
            if (r > inner) {
               continue;
            }
            int x = TOWER_X + dx;
            // south: a winding stair, eight up to a turn, from the way through (h 0) past the chamber (h 16) to the crown
            int z = TOWER_Z + dz;
            if (r < 0.9) {
               for (int h = 1; h <= GATE_TOP; h++) {
                  this.put(x, h, z, Blocks.POLISHED_DEEPSLATE);
               }
            } else {
               // turn 0 faces north (the way through), going round by the east
               double turn = Math.atan2(dx, -dz) / (2 * Math.PI);
               turn = turn < -0.0625 ? turn + 1 : turn;
               for (int h = 1; h <= GATE_TOP; h++) {
                  this.air(x, h, z);
               }
               for (int lap = 0; lap < 4; lap++) {
                  double up = Math.max(0, 8 * turn) + 8 * lap;
                  int half = (int) Math.round(2 * up), h = half / 2;
                  if (h > GATE_TOP || lap == 3 && turn > 0.55) {
                     continue;
                  }
                  if (half % 2 == 1 && h < GATE_TOP) {
                     this.put(x, h + 1, z, slab(Blocks.STONE_BRICK_SLAB, false));
                     this.put(x, h, z, slab(Blocks.DEEPSLATE_BRICK_SLAB, true));
                  } else if (h > 0) {
                     this.put(x, h, z, Blocks.STONE_BRICKS);
                  }
               }
               if (Math.atan2(dx, -dz) < -0.4 || Math.abs(dz) > 0 && dz > 0 && dx <= 0) {
                  this.put(x, GATE_TOP, z, Blocks.STONE_BRICKS);
               }
            }
            // north: rooms, a ladder between them
            z = -TOWER_Z + dz;
            for (int h = 1; h <= GATE_TOP - 1; h++) {
               if (h == 12 || h == 16 || h == 23) {
                  this.put(x, h, z, Math.floorMod(x, 3) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
               } else {
                  this.air(x, h, z);
               }
            }
         }
      }
      // doors: into both towers from below, into both from the chamber, out to the walls
      for (int h = 1; h <= 3; h++) {
         for (int z = 3; z <= 5; z++) {
            this.air(TOWER_X, h, z);
            this.air(TOWER_X, h, -z);
         }
      }
      for (int h = 17; h <= 19; h++) {
         for (int z = 4; z <= 5; z++) {
            this.air(TOWER_X, h, z);
            this.air(TOWER_X, h, -z);
         }
      }
      for (int h = 13; h <= 15; h++) {
         for (int z = 11; z <= 15; z++) {
            this.air(TOWER_X, h, z);
            if (h < 15) {
               this.air(TOWER_X, h, -z);
            }
         }
      }
      // from the low room (h 12) to the chest room (h 16), on the west side
      for (int h = 13; h <= 16; h++) {
         this.put(TOWER_X - 3, h, -TOWER_Z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
      }
      // slits all the way up
      for (int cz : new int[] {-TOWER_Z, TOWER_Z}) {
         for (int f : new int[] {3, 8, 18, 24}) {
            for (int q = 4; q <= 7; q++) {
               for (int h = f; h <= f + 2; h++) {
                  this.window(TOWER_X + q, h, cz);
                  if (f == 18) {
                     this.window(TOWER_X - q, h, cz);
                  }
               }
            }
         }
      }
      // the lookout on the north tower, with the only roof left in the fort
      int lx = TOWER_X - 2, lz = -TOWER_Z - 1;
      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            double r = Math.hypot(dx, dz);
            for (int h = GATE_TOP + 1; h <= GATE_TOP + 16; h++) {
               int up = h - GATE_TOP;
               double rim = up <= 8 ? 2.5 : up == 9 ? 3.3 : 3.2 - (up - 9) * 0.5;
               if (r <= rim) {
                  boolean light = up >= 5 && up <= 7 && (dx == 0 || dz == 0) && r > 1;
                  this.put(lx + dx, h, lz + dz, up > 8 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : light || r < 1.5 && up > 1 ? WastePiece.AIR : this.stone(lx + dx, h, lz + dz));
               }
            }
         }
      }
      this.put(lx, GATE_TOP + 16, lz, Blocks.DEEPSLATE_TILE_WALL);
      this.put(lx, GATE_TOP + 17, lz, Blocks.LIGHTNING_ROD);
   }

   // ---- what stood in the yard ----

   private void huts() {
      // barracks to the south, stables to the north: footings, stubs and a few charred frames
      this.hut(-7, 12, 6, 18, 60);
      this.hut(-3, -21, 9, -16, 61);
      // the well, choked with ash
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            double r = Math.hypot(dx, dz);
            if (r < 2.5) {
               this.put(17 + dx, r < 1.5 ? 0 : 1, 12 + dz, r < 1.5 ? ash() : (dx + dz) % 2 == 0 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            }
         }
      }
      for (int h = 2; h <= 4; h++) {
         this.put(15, h, 12, Blocks.DARK_OAK_FENCE);
      }
      this.put(15, 5, 12, log(Blocks.BASALT, Direction.Axis.X));
      this.put(16, 5, 12, log(Blocks.BASALT, Direction.Axis.X));
   }

   private void hut(int x0, int z0, int x1, int z1, int salt) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            boolean ex = x == x0 || x == x1, ez = z == z0 || z == z1;
            if (!ex && !ez) {
               this.put(x, 0, z, this.n(x, z, 3, salt) > 0 ? Blocks.COBBLESTONE : Blocks.COARSE_DIRT);
               continue;
            }
            double high = 2.2 + 2.4 * this.n(x, z, 5, salt) + 0.09 * (x - x0);
            if (Math.abs(x - (x0 + x1) / 2) <= 1 && ez) {
               high = 0;
            }
            for (int h = 1; h <= high; h++) {
               this.put(x, h, z, h == 1 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : this.rubbleStone(x, h, z).is(Blocks.GRAVEL) ? Blocks.COBBLESTONE.defaultBlockState() : this.rubbleStone(x, h, z));
            }
            this.built[x + R][z + R] = (int) high;
         }
      }
      for (int x = x0 + 4; x <= x1; x += 4) {
         for (int z : new int[] {z0 + 1, z1 - 1}) {
            int high = 3 + (int) (3 * this.u(x, salt, z));
            for (int h = 1; h <= high; h++) {
               this.put(x, h, z, Blocks.BASALT);
            }
         }
      }
      for (int z = z0; z <= z1; z++) {
         this.put(x1 - 1, 5, z, log(Blocks.DARK_OAK_LOG, Direction.Axis.Z));
      }
      for (int h = 1; h <= 4; h++) {
         this.put(x1 - 1, h, z0, Blocks.DARK_OAK_LOG);
         this.put(x1 - 1, h, z1, Blocks.DARK_OAK_LOG);
      }
   }

   // ---- what fell, and what blew in ----

   private void fallen() {
      for (int x = -R + 1; x < R; x++) {
         for (int z = -R + 1; z < R; z++) {
            double d = this.depth(x, z);
            int base = d > 1 ? 0 : this.ground(x, z), top = base;
            while (this.solid(x, top + 1, z) || top < base + 3 && this.solid(x, top + 2, z)) {
               top++;
            }
            boolean hall = x >= -11 && x <= 1 && z >= -9 && z <= 5;
            if (hall && Math.hypot(x + 7.5, z + 2) < 4.2) {
               continue;
            }
            double edge = Terrain.smooth(R - 1, R - 8, Math.max(Math.abs(x), Math.abs(z)));
            double heap = this.rubble(x, z) * edge, blown = this.drift(x, z, hall) * edge;
            if (top > base + Math.max(heap, blown)) {
               continue;
            }
            if (d <= 1) {
               if (Math.max(heap, blown) < 0.06) {
                  continue;
               }
               // drifts end in the land's own loose ash, without a line
               blown += WasteGround.layers(this.p.site.x() + x, this.p.site.z() + z) / 8.0;
            }
            boolean ashy = blown > heap;
            double high = Math.max(heap, blown);
            if (high < 0.13) {
               continue;
            }
            int whole = (int) Math.floor(high);
            for (int h = top + 1; h <= base + whole; h++) {
               boolean skin = h > base + heap - 0.5;
               this.put(x, h, z, ashy && skin ? ash() : this.rubbleStone(x, h, z));
            }
            int over = base + whole + 1;
            if (over <= top || this.solid(x, over, z)) {
               continue;
            }
            double part = high - whole;
            if (ashy || this.n(x, z, 5, 50) > 0.25) {
               int thin = (int) (part * 8);
               if (thin > 0) {
                  this.put(x, over, z, layers(thin));
               } else if (d <= 1) {
                  this.air(x, over, z);
               }
            } else if (part >= 0.5) {
               this.put(x, over, z, slab(this.n(x, z, 3, 51) > 0 ? Blocks.COBBLESTONE_SLAB : Blocks.STONE_BRICK_SLAB, false));
            } else if (d <= 1) {
               this.air(x, over, z);
            }
         }
      }
      for (int[] s : SHOT) {
         this.shot(s[0], s[1], s[2]);
      }
   }

   /** Ash lies against whatever stops the west wind, deepest close by. */
   private double drift(int x, int z, boolean hall) {
      // not in the hall, the gate towers' rooms, the postern or at the foot of the southern stair
      if (hall || Math.hypot(x - TOWER_X, Math.abs(z) - TOWER_Z) < 4.2 || Math.abs(x + 3) < 3 && (z < -19 || z > 19 && this.depth(x, z) > 4)) {
         return 0;
      }
      double inside = this.depth(x, z) > 2 ? 0.38 : 1;
      double most = this.depth(x, z) > 1 ? 0.3 + 0.45 * this.n(x, z, 9, 52) : 0;
      for (int s = 1; s <= 15 && x + s <= R; s++) {
         int wall = this.built[x + s + R][z + R];
         if (wall >= 3) {
            most = Math.max(most, Math.min(wall - 1, 6.2 * inside) * Math.pow(1 - s / 16.0, 1.7) * (1 + 0.35 * this.n(x, z, 7, 53)));
            break;
         }
      }
      // the way from the gate to the keep stays open
      return Math.max(0, most) * (x > 4 ? Terrain.smooth(2.5, 9, Math.abs(z - 1.5)) : 1);
   }

   /** A ball of dark stone, three across, sunk where it struck. */
   private void shot(int cx, int ch, int cz) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dy = -2; dy <= 2; dy++) {
            for (int dz = -2; dz <= 2; dz++) {
               if (dx * dx + dy * dy + dz * dz <= 3) {
                  this.put(cx + dx, ch + dy, cz + dz, dx * dx + dy * dy + dz * dz == 3 ? Blocks.BLACKSTONE : Blocks.POLISHED_BLACKSTONE);
               }
            }
         }
      }
   }

   /** What the besiegers left on the west side: a burnt siege tower, a ram, shields of timber. */
   private void siege() {
      int cx = -38, cz = -27;
      for (int h = 0; h <= 12; h++) {
         int lean = h / 5;
         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               int x = cx + dx + lean, z = cz + dz, y = this.ground(x, z) + h;
               boolean post = Math.abs(dx) == 2 && Math.abs(dz) == 2, rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
               if (post && h <= 12 - 3 * (dx < 0 ? 1 : 0) - (dz < 0 ? 2 : 0)) {
                  this.put(x, y, z, Blocks.BASALT);
               } else if (h % 4 == 0 && h > 0 && h < 10 && rim) {
                  this.put(x, y, z, log(Blocks.DARK_OAK_LOG, Math.abs(dz) == 2 ? Direction.Axis.X : Direction.Axis.Z));
               } else if (h % 4 == 0 && h > 0 && h < 10 && dz > -1) {
                  this.put(x, y, z, Blocks.DARK_OAK_PLANKS);
               } else if (dx == -2 && h > 0 && h < 8 && dz < 2 - h / 4) {
                  this.put(x, y, z, Blocks.SPRUCE_PLANKS);
               }
            }
         }
      }
      // the ram lies where its crew left it, pointing at the breach
      for (int i = 0; i < 9; i++) {
         int x = -44 + i, z = 28 - i / 3, y = this.ground(x, z) + 1 + (int) Math.floor(Math.max(this.rubble(x, z), this.drift(x, z, false)));
         this.put(x, y, z, i == 8 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : log(Blocks.BASALT, Direction.Axis.X));
         this.put(x, y - 1, z, this.rubbleStone(x, 0, z));
      }
      for (int[] m : new int[][] {{-45, 18}, {-44, -14}, {-40, 38}, {-47, -33}}) {
         for (int dz = -1; dz <= 2; dz++) {
            int y = this.ground(m[0], m[1] + dz);
            for (int h = 0; h <= 3 - (dz == 2 ? 2 : dz == -1 ? 1 : 0); h++) {
               this.put(m[0], y + h, m[1] + dz, dz % 2 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
            }
         }
      }
   }

   private void chests() {
      this.p.chest(TOWER_X, this.p.y0 + 17, -TOWER_Z - 3, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), "ruin");
      double a = Math.PI / 5;
      this.p.chest((int) Math.round(40 * Math.cos(a)), this.p.y0 + 1, (int) Math.round(40 * Math.sin(a)), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), "ruin");
      this.p.chest(-18, this.p.y0 - 6, -2, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST), "vault");
   }
}
