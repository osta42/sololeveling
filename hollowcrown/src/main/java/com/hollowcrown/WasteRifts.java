package com.hollowcrown;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Greywaste's three rifts: the burnt, broken ground under each and the pieces of land it has lifted. The tear itself
 * is light, not blocks: client/RiftGlow draws it from TEARS, so ground and tear always fit. Looks only.
 */
public final class WasteRifts {
   /**
    * One strand of a tear. Each point is {along, up, out, half width}: along the tear's own plane, blocks above the
    * site's ground, out of the plane, and how far the tear gapes there.
    */
   public record Strand(double[]... points) {
   }

   /** A tear: its place, the direction its plane runs in (degrees from +x towards +z), its colours and its strands, the main one first. */
   public record Tear(String site, double plane, int rim, int glow, int deep, Strand... strands) {
      public double cos() {
         return Math.cos(Math.toRadians(this.plane));
      }

      public double sin() {
         return Math.sin(Math.toRadians(this.plane));
      }
   }

   public static final List<Tear> TEARS = List.of(
         // the slash: one tall leaning cut, violet
         new Tear("rift-west", 62, 0xD9C8F2, 0x8460C0, 0x140A22,
               new Strand(new double[][] {{-3.9, 0.6, 0.2, 0}, {-2.6, 4.2, 0.7, 0.75}, {-2.0, 7.4, 0.1, 1.25}, {0.4, 10.2, -0.4, 1.9}, {0.7, 13.4, 0.3, 1.35}, {2.7, 16.4, -0.3, 0.85}, {3.6, 20.4, 0.2, 0}}),
               new Strand(new double[][] {{3.0, 4.6, -1.0, 0}, {3.5, 6.6, -1.3, 0.42}, {3.2, 9.0, -0.9, 0}}),
               new Strand(new double[][] {{-2.9, 12.2, 1.0, 0}, {-3.3, 14.4, 1.3, 0.34}, {-2.5, 16.6, 1.1, 0}})),
         // the eye: wide open, steel blue
         new Tear("rift-east", 148, 0xCBDCF2, 0x5479B8, 0x07101F,
               new Strand(new double[][] {{0.7, 1.4, 0, 0}, {0.1, 4.0, 0.2, 1.7}, {-0.4, 7.8, 0, 3.5}, {-0.1, 11.2, -0.2, 2.1}, {0.9, 14.6, 0, 0}}),
               new Strand(new double[][] {{5.3, 5.4, 0.8, 0}, {5.9, 7.9, 1.0, 0.3}, {5.5, 10.6, 0.8, 0}}),
               new Strand(new double[][] {{-5.8, 4.8, -0.8, 0}, {-6.4, 7.6, -1.0, 0.36}, {-5.7, 10.2, -0.8, 0}})),
         // the sickle: a hook closing on two splinters, indigo
         new Tear("rift-south", 14, 0xCFCDF3, 0x625FBE, 0x0C0B22,
               new Strand(new double[][] {{4.6, 2.4, 0.3, 0}, {1.0, 1.9, 0.1, 0.8}, {-2.9, 4.2, -0.2, 1.4}, {-4.4, 8.4, 0, 1.75}, {-2.7, 12.8, 0.3, 1.3}, {1.2, 15.6, 0.2, 0.7}, {5.2, 15.9, 0, 0}}),
               new Strand(new double[][] {{0.6, 5.6, 0.5, 0}, {1.0, 8.4, 0.7, 0.62}, {1.9, 11.6, 0.5, 0}}),
               new Strand(new double[][] {{4.3, 7.0, -0.6, 0}, {4.7, 9.0, -0.8, 0.3}, {4.3, 11.0, -0.6, 0}})));

   private static final BlockState AIR = WastePiece.AIR;

   private WasteRifts() {
   }

   static void build(WastePiece p) {
      for (Tear t : TEARS) {
         if (t.site.equals(p.site.name())) {
            new Ground(p, t).build();
         }
      }
   }

   /** Smooth line through a strand's points: {along, up, out, half width} at t from 0 to 1. */
   public static double[] at(Strand s, double t) {
      double[][] q = s.points;
      double f = Math.min(q.length - 1.0001, Math.max(0, t) * (q.length - 1));
      int i = (int) f;
      double u = f - i;
      double[] a = q[Math.max(0, i - 1)], b = q[i], c = q[i + 1], d = q[Math.min(q.length - 1, i + 2)], out = new double[4];
      for (int k = 0; k < 4; k++) {
         out[k] = 0.5 * (2 * b[k] + (c[k] - a[k]) * u + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * u * u + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * u * u * u);
      }
      out[3] = Math.max(0, out[3]);
      return out;
   }

   /** Smooth random numbers, about -1 to 1, for the tear's ragged edge. */
   public static double rough(double x, double z, int salt) {
      return Terrain.noise(x, z, salt);
   }

   /** The ground of one rift while it is built. */
   private static final class Ground {
      private final WastePiece p;
      private final Tear tear;
      private final int kind, reach;
      private final double cos, sin;
      /** The highest solid block of each column as it now is, by dx, dz. */
      private final int[][] top;
      /** Columns that are torn open or lifted. */
      private final boolean[][] rough;

      Ground(WastePiece p, Tear tear) {
         this.p = p;
         this.tear = tear;
         this.kind = TEARS.indexOf(tear);
         this.reach = p.site.reach();
         this.cos = tear.cos();
         this.sin = tear.sin();
         this.top = new int[2 * this.reach + 1][2 * this.reach + 1];
         this.rough = new boolean[2 * this.reach + 1][2 * this.reach + 1];
      }

      double noise(double dx, double dz, double size, int salt) {
         return Terrain.noise((this.p.site.x() + dx) / size, (this.p.site.z() + dz) / size, salt);
      }

      double roll(int n) {
         return (Terrain.hash(this.kind, n, 7311) & 0xFFFF) / 65536.0;
      }

      void build() {
         this.scorch();
         this.plates();
         this.islands();
         this.light();
         this.chest();
      }

      /** How deep the ground is torn at a column: the bowl under the tear and the cracks that run out from it. */
      private double torn(double dx, double dz) {
         double d = Math.hypot(dx, dz), along = dx * this.cos + dz * this.sin, side = -dx * this.sin + dz * this.cos;
         double deep = this.kind == 1 ? 3.4 * (1 - Terrain.smooth(3, 11, d)) : 1.8 * (1 - Terrain.smooth(2, 9, d));
         if (this.kind == 0) {
            // the slash has split the land in line with itself
            double open = 2.3 * (1 - Math.pow(Math.min(1, Math.abs(along) / 18), 2)), off = Math.abs(side + 1.7 * this.noise(along, 0, 6, 7301));
            deep = Math.max(deep, off < open ? 5.2 * (1 - Math.abs(along) / 19) * Math.min(1, 1.5 * (open - off) + 0.35) : 0);
         }
         int cracks = this.kind == 1 ? 9 : this.kind == 0 ? 6 : 7;
         for (int i = 0; i < cracks; i++) {
            double a = Math.PI * 2 * (i + 0.55 * this.roll(20 + i)) / cracks, len = 12 + 8 * this.roll(40 + i);
            double far = dx * Math.cos(a) + dz * Math.sin(a), off = -dx * Math.sin(a) + dz * Math.cos(a);
            if (far > 2 && far < len) {
               double bend = 1.9 * Terrain.noise(far / 4.0, i * 9.3, 7302 + this.kind) * Math.min(1, far / 5), left = 1 - far / len;
               if (Math.abs(off - bend) < 0.45 + 0.95 * left) {
                  deep = Math.max(deep, 1 + 3.4 * left);
               }
            }
         }
         return deep;
      }

      private void scorch() {
         for (int dx = -this.reach; dx <= this.reach; dx++) {
            for (int dz = -this.reach; dz <= this.reach; dz++) {
               int g = this.p.ground(dx, dz);
               this.top[dx + this.reach][dz + this.reach] = g;
               double d = Math.hypot(dx, dz) + 3.2 * this.noise(dx, dz, 7, 7303) + 1.2 * this.noise(dx, dz, 2.5, 7304);
               double burnt = 1 - Terrain.smooth(9, 20, d);
               if (burnt <= 0 || Math.hypot(dx, dz) > this.reach - 0.5) {
                  continue;
               }
               int deep = (int) Math.round(this.torn(dx, dz) * Math.min(1, burnt * 2.2)), high = g - deep;
               double u = (this.p.hash(dx, 0, dz) & 0xFFFF) / 65536.0;
               if (deep == 0 && u > burnt * 1.5) {
                  continue;
               }
               this.top[dx + this.reach][dz + this.reach] = high;
               this.rough[dx + this.reach][dz + this.reach] = deep >= 2;
               for (int y = high + 1; y <= g + 1; y++) {
                  this.p.set(dx, y, dz, AIR);
               }
               double heat = burnt + 0.25 * this.noise(dx, dz, 3.5, 7305);
               for (int y = high; y >= high - 6; y--) {
                  this.p.set(dx, y, dz, y == high ? this.crust(dx, dz, heat, deep, u) : this.rock(dx, y, dz));
               }
               if (deep == 0 && burnt < 0.8 && u < 0.5) {
                  this.p.set(dx, high + 1, dz, Fill.state(Mat.of(Mat.CINDER_LAYERS, 1 + (int) (u * 5))));
               }
            }
         }
      }

      private BlockState crust(int dx, int dz, double heat, int deep, double u) {
         if (deep >= 3) {
            return b(u < 0.16 ? Blocks.CRYING_OBSIDIAN : u < 0.5 ? Blocks.OBSIDIAN : Blocks.BLACKSTONE);
         }
         double patch = this.noise(dx, dz, 4.5, 7306) + 0.5 * (u - 0.5);
         if (heat > 0.75) {
            return b(patch > 0.25 ? Blocks.OBSIDIAN : patch > -0.05 ? Blocks.BLACKSTONE : patch > -0.35 ? Blocks.SMOOTH_BASALT : Blocks.BLACK_CONCRETE_POWDER);
         }
         if (heat > 0.4) {
            return b(patch > 0.2 ? Blocks.SMOOTH_BASALT : patch > -0.1 ? Blocks.BLACKSTONE : patch > -0.35 ? Blocks.BLACK_CONCRETE_POWDER : Blocks.COBBLED_DEEPSLATE);
         }
         return b(patch > 0.1 ? Blocks.GRAY_CONCRETE_POWDER : patch > -0.25 ? Blocks.COBBLED_DEEPSLATE : Blocks.GRAVEL);
      }

      private BlockState rock(int dx, int y, int dz) {
         double band = Math.sin((y + 1.5 * this.noise(dx, dz, 8, 7307)) * 1.7);
         return band > 0.45 ? b(Blocks.TUFF) : band > -0.3 ? b(Blocks.DEEPSLATE) : b(Blocks.BLACKSTONE);
      }

      /** The old crust, broken into plates that lean up towards the tear. */
      private void plates() {
         int count = this.kind == 1 ? 7 : 6;
         for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * (i + 0.3 * this.roll(60 + i)) / count;
            if (this.kind == 0 && Math.abs(Math.cos(a - Math.toRadians(this.tear.plane))) > 0.9) {
               continue; // the split runs out here
            }
            double from = (this.kind == 1 ? 11 : 8.5) + 2.5 * this.roll(80 + i), len = 6 + 3 * this.roll(100 + i), wide = 2.6 + 1.8 * this.roll(120 + i);
            double lift = (this.kind == 2 ? 3.5 : 2.6) + 3.2 * this.roll(140 + i), skew = 0.5 * (this.roll(160 + i) - 0.5);
            for (int dx = -this.reach; dx <= this.reach; dx++) {
               for (int dz = -this.reach; dz <= this.reach; dz++) {
                  double far = dx * Math.cos(a) + dz * Math.sin(a) - from, off = -dx * Math.sin(a) + dz * Math.cos(a) - far * skew;
                  double ragged = 0.55 * this.noise(dx, dz, 1.9, 7308);
                  if (far < ragged || far > len || Math.abs(off) > wide + ragged - 0.12 * far || Math.hypot(dx, dz) > this.reach - 1) {
                     continue;
                  }
                  int g = this.p.ground(dx, dz), base = Math.min(g, this.top(dx, dz));
                  double rise = lift * (1 - far / len) + 0.5 * off / wide;
                  int high = g + (int) Math.floor(rise), thin = (int) ((rise - Math.floor(rise)) * 8);
                  if (high <= g) {
                     continue;
                  }
                  for (int y = base; y <= high; y++) {
                     int under = high - y;
                     this.p.set(dx, y, dz, under == 0 ? this.old(dx, dz) : under == 1 ? b(Blocks.TUFF) : under == 2 ? b(Blocks.ANDESITE) : this.rock(dx, y, dz));
                  }
                  this.top[dx + this.reach][dz + this.reach] = high;
                  this.rough[dx + this.reach][dz + this.reach] = true;
                  this.p.set(dx, high + 1, dz, thin > 0 ? Fill.state(Mat.of(Mat.ASH_LAYERS, thin)) : AIR);
               }
            }
         }
      }

      private BlockState old(int dx, int dz) {
         double n = this.noise(dx, dz, 4, 7309) + 0.2 * this.noise(dx, dz, 1.5, 7310);
         return b(n > -0.35 ? Blocks.LIGHT_GRAY_CONCRETE_POWDER : n > -0.6 ? Blocks.GRAVEL : Blocks.TUFF);
      }

      /** Pieces of land hanging in the air, winding up round the tear: flat above, broken off below. */
      private void islands() {
         int count = this.kind == 1 ? 9 : this.kind == 0 ? 8 : 7;
         double turn = this.kind == 1 ? 1.15 : 0.85;
         for (int i = 0; i < count; i++) {
            double f = (i + 0.5) / count, a = Math.PI * 2 * turn * f + 0.6 * this.roll(200 + i) + this.kind * 1.9;
            double size = this.kind == 2 && i == 2 ? 5.2 : 1.9 + 2.6 * (1 - f) * (0.45 + 0.75 * this.roll(220 + i));
            double out = Math.min(this.reach - size - 1.5, 9.5 + 4.5 * this.roll(240 + i) + size * 0.5), up = Math.max(4 + f * (this.kind == 1 ? 9.5 : 12) + 1.5 * this.roll(260 + i), 6.5 + 1.35 * size); // its underside clear of the plates
            this.island(out * Math.cos(a), up, out * Math.sin(a), size, 0.22 * (this.roll(280 + i) - 0.5), 0.22 * (this.roll(300 + i) - 0.5), i);
         }
         // crumbs: single stones, nearest the tear
         Block[] crumbs = {Blocks.COBBLED_DEEPSLATE_SLAB, Blocks.BLACKSTONE_SLAB, Blocks.TUFF, Blocks.COBBLED_DEEPSLATE, Blocks.BLACKSTONE, Blocks.TUFF_SLAB};
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * this.roll(400 + i), out = 4.5 + 8 * this.roll(420 + i);
            int dx = (int) Math.round(out * Math.cos(a)), dz = (int) Math.round(out * Math.sin(a)), up = 4 + (int) (13 * this.roll(440 + i));
            if (this.clear(dx, up, dz, 1.6) && this.p.get(dx, this.p.y0 + up, dz) == null) {
               this.p.set(dx, this.p.y0 + up, dz, crumbs[i % crumbs.length]);
            }
         }
      }

      private void island(double cx, double up, double cz, double size, double tiltX, double tiltZ, int n) {
         int r = (int) Math.ceil(size + 1);
         for (int ix = -r; ix <= r; ix++) {
            for (int iz = -r; iz <= r; iz++) {
               int dx = (int) Math.round(cx) + ix, dz = (int) Math.round(cz) + iz;
               double q = Math.hypot(ix, iz) / size + 0.28 * this.noise(dx, dz, 2.4, 7320 + n);
               if (q > 1 || Math.max(Math.abs(dx), Math.abs(dz)) > this.reach || !this.clear(dx, up, dz, 1.8)) {
                  continue;
               }
               int high = this.p.y0 + (int) Math.round(up + tiltX * ix + tiltZ * iz);
               int thick = Math.max(1, 1 + (int) Math.round(size * 1.35 * Math.pow(Math.min(1, 1 - q), 0.75) + 0.6 * this.noise(dx, dz, 1.6, 7340 + n)));
               for (int k = 0; k < thick; k++) {
                  if (this.top(dx, dz) < high - k - 1) {
                     this.p.set(dx, high - k, dz, k == 0 ? (thick > 2 ? this.old(dx, dz) : b(Blocks.TUFF)) : k == 1 ? b(Blocks.TUFF) : this.rock(dx, high - k, dz));
                  }
               }
               int h = this.p.hash(dx, 11 + n, dz) % 100;
               if (thick > 2 && h < 45) {
                  this.p.set(dx, high + 1, dz, Fill.state(Mat.of(Mat.ASH_LAYERS, 1 + h % 3)));
               } else if (thick > 2 && h > 94) {
                  this.p.set(dx, high, dz, Blocks.COARSE_DIRT);
                  this.p.set(dx, high + 1, dz, Blocks.DEAD_BUSH);
               }
            }
         }
      }

      /** True where nothing of the tear comes within `more` blocks. */
      private boolean clear(double dx, double up, double dz, double more) {
         double along = dx * this.cos + dz * this.sin, out = -dx * this.sin + dz * this.cos;
         for (Strand s : this.tear.strands) {
            for (int i = 0; i <= 24; i++) {
               double[] q = at(s, i / 24.0);
               if (Math.abs(out - q[2]) < more + 0.6 && Math.hypot(along - q[0], up - q[1]) < q[3] + more) {
                  return false;
               }
            }
         }
         return true;
      }

      private int top(int dx, int dz) {
         return this.top[dx + this.reach][dz + this.reach];
      }

      /** What the tear throws on the ground and stones at night; the tear is its source. */
      private void light() {
         for (double t : new double[] {0.12, 0.4, 0.65, 0.88}) {
            double[] q = at(this.tear.strands[0], t);
            int dx = (int) Math.round(q[0] * this.cos - q[2] * this.sin), dz = (int) Math.round(q[0] * this.sin + q[2] * this.cos), y = this.p.y0 + (int) Math.round(q[1]);
            if (this.p.get(dx, y, dz) == null || this.p.get(dx, y, dz).isAir()) {
               this.p.set(dx, y, dz, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 10));
            }
         }
      }

      /** On whole ground at the lip, its back to the tear: the first good spot round from the tear's broad side. */
      private void chest() {
         for (int step = 0; step < 72; step++) {
            double a = Math.toRadians(this.tear.plane + 90 + 5 * (step % 2 == 0 ? step / 2 : -(step + 1) / 2));
            for (int out = 8; out <= 15; out++) {
               int dx = (int) Math.round(out * Math.cos(a)), dz = (int) Math.round(out * Math.sin(a)), y = this.top(dx, dz);
               Direction face = Direction.getNearest(Math.cos(a), 0, Math.sin(a));
               boolean good = this.top(dx + face.getStepX(), dz + face.getStepZ()) == y;
               for (int ix = -1; ix <= 1 && good; ix++) {
                  for (int iz = -1; iz <= 1 && good; iz++) {
                     good = !this.rough[dx + ix + this.reach][dz + iz + this.reach] && Math.abs(this.top(dx + ix, dz + iz) - y) <= 1;
                     for (int k = 2; k <= 4 && good; k++) {
                        good = this.p.get(dx + ix, y + k, dz + iz) == null || this.p.get(dx + ix, y + k, dz + iz).isAir();
                     }
                  }
               }
               if (good) {
                  this.p.set(dx, y, dz, Blocks.BLACKSTONE);
                  this.p.chest(dx, y + 1, dz, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, face), "rift");
                  this.p.set(dx + face.getStepX(), y + 1, dz + face.getStepZ(), AIR);
                  return;
               }
            }
         }
         throw new IllegalStateException(this.p.site.name() + ": no ground for its chest");
      }

      private static BlockState b(Block block) {
         return block.defaultBlockState();
      }
   }
}
