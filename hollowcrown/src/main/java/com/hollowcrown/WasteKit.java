package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * What the ruins of WasteMediumB and the places of Places are drawn with: stone in weathered patches, footings, beams, tapered solids, heaps,
 * and the ash the west wind has laid against whatever stands. x east, z south of the site's middle, y in the world.
 */
class WasteKit {
   static final BlockState AIR = WastePiece.AIR;

   /** A material that may differ from block to block. */
   interface Stuff {
      BlockState at(int x, int y, int z);
   }

   final WastePiece p;
   final int y0, reach;
   private final boolean round;
   final List<int[]> guards = new ArrayList<>();
   private final Set<Long> joined = new HashSet<>(), kept = new HashSet<>();

   WasteKit(WastePiece p) {
      this.p = p;
      this.y0 = p.y0;
      this.reach = p.site.reach();
      this.round = Places.of(p.site.name()) != null;
   }

   // ---- blocks ----

   final boolean fits(int x, int z) {
      return Math.abs(x) <= this.reach && Math.abs(z) <= this.reach;
   }

   final int g(int x, int z) {
      return this.p.ground(x, z);
   }

   final void set(int x, int y, int z, BlockState s) {
      this.p.set(x, y, z, s);
      if (s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock) {
         this.joined.add(BlockPos.asLong(x, y, z));
      }
   }

   final void set(int x, int y, int z, Block b) {
      this.set(x, y, z, b.defaultBlockState());
   }

   final void set(int x, int y, int z, Stuff s) {
      this.set(x, y, z, s.at(x, y, z));
   }

   /** Air, from one height to another. */
   final void clear(int x, int z, int from, int to) {
      for (int y = from; y <= to; y++) {
         this.set(x, y, z, AIR);
      }
   }

   final boolean solid(int x, int y, int z) {
      BlockState s = this.p.get(x, y, z);
      return s == null ? y <= this.g(x, z) : !s.isAir();
   }

   /** From two blocks under the land up to `top`: nothing hangs over a dip. */
   final void foot(int x, int z, int top, Stuff s) {
      for (int y = Math.min(this.g(x, z) - 2, top); y <= top; y++) {
         this.set(x, y, z, s);
      }
   }

   final void box(int x0, int y0, int z0, int x1, int y1, int z1, Stuff s) {
      for (int x = x0; x <= x1; x++) {
         for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
               this.set(x, y, z, s);
            }
         }
      }
   }

   /** 0 to 1, steady for a block. */
   final double chance(int x, int y, int z) {
      return (this.p.hash(x, y, z) & 0xFFFF) / 65536.0;
   }

   /** Broad noise over the site, about -1 to 1. */
   final double noise(double x, double z, double size, int salt) {
      return Terrain.noise((this.p.site.x() + x) / size, (this.p.site.z() + z) / size, 7100 + salt);
   }

   /** The first stone where the wall is sound, the later ones in worn patches a few blocks wide. */
   final Stuff worn(Block... stones) {
      return (x, y, z) -> {
         double n = 0.5 + 0.62 * this.noise(x + 0.63 * y, z - 0.77 * y, 4.7, 1) + 0.22 * (this.chance(x, y, z) - 0.5);
         int i = (int) (Terrain.clamp((n - 0.36) / 0.64) * stones.length);
         return stones[Math.min(stones.length - 1, i)].defaultBlockState();
      };
   }

   static Stuff of(Block b) {
      BlockState s = b.defaultBlockState();
      return (x, y, z) -> s;
   }

   static BlockState log(Block b, Direction.Axis axis) {
      return b.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** A step rising towards `up`. */
   static BlockState stair(Block b, Direction up) {
      return b.defaultBlockState().setValue(StairBlock.FACING, up);
   }

   static BlockState under(Block b, Direction fixed) {
      return stair(b, fixed).setValue(StairBlock.HALF, Half.TOP);
   }

   static BlockState slab(Block b, boolean top) {
      return b.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState ladder(Direction facing) {
      return Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing);
   }

   /** A chest whose lid stays free of ash, and the way to it. */
   final void chest(int x, int y, int z, Direction facing, String table) {
      this.p.chest(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), table);
      this.set(x, y + 1, z, AIR);
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            this.keep(x + dx, z + dz);
         }
      }
   }

   /** No drift on this column. */
   final void keep(int x, int z) {
      this.kept.add(BlockPos.asLong(x, 0, z));
   }

   /** A standing place for one of this place's guards (ash-hostiles): y is about the block its feet are in, and is put right. Call it once all else is built. */
   final void guard(int x, int y, int z) {
      this.guard(0, x, y, z);
   }

   /** The same for a place with more than one company: `company` counts from 0, as in WasteSite.companies. */
   final void guard(int company, int x, int y, int z) {
      while (this.solid(x, y, z)) {
         y++;
      }
      while (!this.solid(x, y - 1, z)) {
         y--;
      }
      this.guards.add(new int[] {this.p.site.x() + x, y, this.p.site.z() + z, company});
      this.keep(x, z);
   }

   // ---- solids ----

   /** A timber or bar from one point to another, its grain along the longest way. */
   final void beam(double x0, double y0, double z0, double x1, double y1, double z1, Block wood) {
      double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, most = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
      Direction.Axis axis = Math.abs(dy) >= most - 1e-6 ? Direction.Axis.Y : Math.abs(dx) >= most - 1e-6 ? Direction.Axis.X : Direction.Axis.Z;
      BlockState s = wood.defaultBlockState();
      s = s.hasProperty(RotatedPillarBlock.AXIS) ? s.setValue(RotatedPillarBlock.AXIS, axis) : s;
      int n = Math.max(1, (int) Math.round(most));
      for (int i = 0; i <= n; i++) {
         this.set((int) Math.round(x0 + dx * i / n), (int) Math.round(y0 + dy * i / n), (int) Math.round(z0 + dz * i / n), s);
      }
   }

   /** How a tapered solid is made: along 0 (foot) to 1 (head), a and b across it as shares of its half width (-1 to 1); null leaves the spot. */
   interface Grain {
      BlockState at(double along, double a, double b, int x, int y, int z);
   }

   /** A four-sided solid that leans: from a foot along a direction, `wide` by `deep` half widths, shrinking to `taper` of that, turned by `turn`. */
   final void slabStone(double fx, double fy, double fz, double dx, double dy, double dz, double length, double wide, double deep, double taper, double turn, Grain grain) {
      double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
      dx /= l;
      dy /= l;
      dz /= l;
      // two directions across: one level, turned about the axis
      double hx = Math.cos(turn), hz = Math.sin(turn), d = hx * dx + hz * dz;
      double ax = hx - d * dx, ay = -d * dy, az = hz - d * dz, al = Math.sqrt(ax * ax + ay * ay + az * az);
      ax /= al;
      ay /= al;
      az /= al;
      double bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax;
      double pad = Math.max(wide, deep) * 1.5 + 1;
      for (int x = (int) Math.floor(Math.min(fx, fx + dx * length) - pad); x <= Math.max(fx, fx + dx * length) + pad; x++) {
         for (int y = (int) Math.floor(Math.min(fy, fy + dy * length) - pad); y <= Math.max(fy, fy + dy * length) + pad; y++) {
            for (int z = (int) Math.floor(Math.min(fz, fz + dz * length) - pad); z <= Math.max(fz, fz + dz * length) + pad; z++) {
               double vx = x - fx, vy = y - fy, vz = z - fz, t = (vx * dx + vy * dy + vz * dz) / length;
               if (t < 0 || t > 1) {
                  continue;
               }
               double k = 1 + (taper - 1) * t, a = (vx * ax + vy * ay + vz * az) / (wide * k), b = (vx * bx + vy * by + vz * bz) / (deep * k);
               if (Math.abs(a) <= 1 && Math.abs(b) <= 1) {
                  BlockState s = grain.at(t, a, b, x, y, z);
                  if (s != null) {
                     this.set(x, y, z, s);
                  }
               }
            }
         }
      }
   }

   /** A point of a curve and how thick it is there: x, y, z, radius for t from 0 to 1. */
   interface Curve {
      double[] at(double t);
   }

   /** A round, curved solid: ribs, horns. */
   final void tube(Curve c, double from, double to, Stuff s) {
      for (double t = from; t <= to; t += 0.012) {
         double[] q = c.at(t);
         int r = (int) Math.ceil(q[3]);
         for (int x = (int) Math.floor(q[0] - r); x <= q[0] + r + 1; x++) {
            for (int y = (int) Math.floor(q[1] - r); y <= q[1] + r + 1; y++) {
               for (int z = (int) Math.floor(q[2] - r); z <= q[2] + r + 1; z++) {
                  if ((x - q[0]) * (x - q[0]) + (y - q[1]) * (y - q[1]) + (z - q[2]) * (z - q[2]) <= q[3] * q[3] && this.fits(x, z)) {
                     this.set(x, y, z, s);
                  }
               }
            }
         }
      }
   }

   // ---- loose things ----

   static BlockState layers(boolean cinder, int eighths) {
      return Fill.state(Mat.of(cinder ? Mat.CINDER_LAYERS : Mat.ASH_LAYERS, eighths));
   }

   /** How high (in blocks and parts) the land's own loose ash comes above its top block. */
   final double loose(int x, int z) {
      return WasteGround.layers(this.p.site.x() + x, this.p.site.z() + z) / 8.0;
   }

   /** A heap of tipped stuff: a height above the land at every column, smooth in eighths. */
   final void heap(int cx, int cz, int r, java.util.function.DoubleBinaryOperator high, Stuff s, boolean cinder) {
      for (int x = cx - r; x <= cx + r; x++) {
         for (int z = cz - r; z <= cz + r; z++) {
            double h = high.applyAsDouble(x, z);
            if (h < 0.13 || !this.fits(x, z)) {
               continue;
            }
            h += this.loose(x, z);
            int top = this.g(x, z) + (int) h, thin = (int) ((h - (int) h) * 8);
            for (int y = this.g(x, z); y <= top; y++) {
               this.set(x, y, z, s);
            }
            this.set(x, top + 1, z, thin > 0 ? layers(cinder, thin) : AIR);
         }
      }
   }

   /** The highest floor a column has near the ground, or MIN_VALUE where something stands on it. */
   private int bed(int x, int z) {
      int y = this.g(x, z);
      while (!this.solid(x, y, z) && y > this.y0 - 14) {
         y--;
      }
      for (int up = 0; up < 3 && this.solid(x, y + 1, z); up++) {
         y++;
      }
      return this.solid(x, y + 1, z) || !this.p_full(x, y, z) ? Integer.MIN_VALUE : y;
   }

   private boolean p_full(int x, int y, int z) {
      BlockState s = this.p.get(x, y, z);
      return s == null || s.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }

   /** Ash against the west side of all that stands, sloping away over about six blocks and thinning out round its ends. Call it last. */
   final void drifts(double strength) {
      int r = this.reach, n = 2 * r + 1;
      int[][] bed = new int[n][n];
      double[][] ash = new double[n][n];
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            bed[x + r][z + r] = this.kept.contains(BlockPos.asLong(x, 0, z)) ? Integer.MIN_VALUE : this.bed(x, z);
         }
      }
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            int b = bed[x + r][z + r];
            if (b == Integer.MIN_VALUE) {
               continue;
            }
            double most = 0;
            for (int d = 1; d <= 7 && x + d <= r; d++) {
               int run = 0;
               while (run < 6 && this.solid(x + d, b + 1 + run, z)) {
                  run++;
               }
               if (run >= 2) {
                  most = Math.max(most, run * 0.6 * Math.pow(1 - (d - 1) / 7.0, 1.5));
                  break;
               }
            }
            boolean roofed = false;
            for (int y = b + 3; y < b + 12 && !roofed; y++) {
               roofed = this.solid(x, y, z);
            }
            ash[x + r][z + r] = most * strength * (roofed ? 0.35 : 1) * (0.85 + 0.6 * this.noise(x, z, 8, 9));
         }
      }
      for (int pass = 0; pass < 3; pass++) {
         double[][] soft = new double[n][n];
         for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
               double sum = 0, w = 0;
               for (int a = Math.max(0, i - 1); a <= Math.min(n - 1, i + 1); a++) {
                  for (int b = Math.max(0, j - 1); b <= Math.min(n - 1, j + 1); b++) {
                     if (bed[a][b] != Integer.MIN_VALUE && Math.abs(bed[a][b] - bed[i][j]) < 3) {
                        sum += ash[a][b];
                        w++;
                     }
                  }
               }
               soft[i][j] = w == 0 ? 0 : sum / w;
            }
         }
         ash = soft;
      }
      BlockState full = Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState();
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            int b = bed[x + r][z + r];
            // the old places build in a square, those with files of their own in a circle
            double h = ash[x + r][z + r] * (1 - Terrain.smooth(r - 4, r, this.round ? Math.hypot(x, z) : Math.max(Math.abs(x), Math.abs(z))));
            if (b == Integer.MIN_VALUE || h < 0.1) {
               continue;
            }
            if (b == this.g(x, z) && this.p.get(x, b + 1, z) == null) {
               h += this.loose(x, z);
            }
            int y = b + 1;
            for (; h >= 1 && !this.solid(x, y, z); h--, y++) {
               this.set(x, y, z, full);
            }
            int thin = (int) (h * 8);
            if (thin > 0 && h < 1 && !this.solid(x, y, z)) {
               this.set(x, y, z, layers(false, thin));
            }
         }
      }
   }

   /** Fences, bars and walls take hold of their neighbours. Call it at the very end. */
   final void join() {
      for (long at : this.joined) {
         int x = BlockPos.getX(at) , y = BlockPos.getY(at), z = BlockPos.getZ(at);
         BlockState s = this.p.get(x, y, z);
         if (s == null) {
            continue;
         }
         if (s.getBlock() instanceof CrossCollisionBlock) {
            s = s.setValue(CrossCollisionBlock.NORTH, this.holds(s, x, y, z - 1)).setValue(CrossCollisionBlock.SOUTH, this.holds(s, x, y, z + 1))
                  .setValue(CrossCollisionBlock.WEST, this.holds(s, x - 1, y, z)).setValue(CrossCollisionBlock.EAST, this.holds(s, x + 1, y, z));
         } else if (s.getBlock() instanceof WallBlock) {
            boolean over = this.solid(x, y + 1, z), n = this.holds(s, x, y, z - 1), so = this.holds(s, x, y, z + 1), w = this.holds(s, x - 1, y, z), e = this.holds(s, x + 1, y, z);
            WallSide up = over ? WallSide.TALL : WallSide.LOW;
            s = s.setValue(WallBlock.NORTH_WALL, n ? up : WallSide.NONE).setValue(WallBlock.SOUTH_WALL, so ? up : WallSide.NONE).setValue(WallBlock.WEST_WALL, w ? up : WallSide.NONE)
                  .setValue(WallBlock.EAST_WALL, e ? up : WallSide.NONE).setValue(WallBlock.UP, over || !(n && so && !w && !e || w && e && !n && !so));
         } else {
            continue;
         }
         this.p.set(x, y, z, s);
      }
   }

   private boolean holds(BlockState me, int x, int y, int z) {
      BlockState s = this.p.get(x, y, z);
      if (s == null) {
         return y <= this.g(x, z);
      }
      return s.getBlock().getClass() == me.getBlock().getClass() || s.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
   }
}
