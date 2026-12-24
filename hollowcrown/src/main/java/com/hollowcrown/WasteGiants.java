package com.hollowcrown;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * The Greywaste: the petrified giants. Four trees gone to stone still stand (the great one, the wind-bent one, the
 * twisted pair, the snapped one) and a fifth lies hollow across the front. Everything is first drawn as tubes in
 * `cells`, then hollowed, then turned into blocks: bark in long stripes outside, rings of pale stone inside, so any
 * break shows them. All feet and roots ask the land for its height. North is -z; the road passes on the south.
 */
final class WasteGiants {
   /** Where each stands, from the middle of the site. */
   private static final int GREAT_X = 2, GREAT_Z = -12, BENT_X = 23, BENT_Z = -27, TWIST_X = 40, TWIST_Z = 6, SNAP_X = -27, SNAP_Z = -6;
   /** The way the greatest root reaches (towards the road), with the hollow under it. */
   private static final double GREAT_ROOT = Math.toRadians(62);
   private static final int EDGE = 51;

   private final WastePiece p;
   private final Map<Long, Cell> cells = new HashMap<>();
   private final Map<Long, BlockState> thin = new HashMap<>();
   private final Set<Long> holes = new HashSet<>();

   /** A block of a tube: how near its heart, how far from its axis and skin, where round it and along it. */
   private record Cell(double q, double d, double deep, double turn, double along, double rib, double r, Direction.Axis axis, boolean lying, Bark bark) {
   }

   private record Bark(Block dark, Block mid, Block light, int veins) {
   }

   /** How a tree's limbs grow: wander, the pitch they strive for and how strongly, the wind's direction and pull. */
   private record Habit(double wander, double goal, double pull, double wind, double blow, int forks) {
   }

   private static final Bark OLD = new Bark(Blocks.DEEPSLATE, Blocks.BASALT, Blocks.POLISHED_BASALT, 0);
   private static final Bark SLATE = new Bark(Blocks.SMOOTH_BASALT, Blocks.BASALT, Blocks.BASALT, 0);
   private static final Bark PALE = new Bark(Blocks.BASALT, Blocks.POLISHED_BASALT, Blocks.POLISHED_BASALT, 0);
   private static final Bark FALLEN = new Bark(Blocks.DEEPSLATE, Blocks.BASALT, Blocks.POLISHED_BASALT, 0);

   private WasteGiants(WastePiece p) {
      this.p = p;
   }

   static void build(WastePiece p) {
      WasteGiants g = new WasteGiants(p);
      g.great();
      g.bent();
      g.twisted();
      g.snapped();
      double[][] log = g.fallen();
      g.finish();
      g.dens(log);
   }

   // ---- the five trees ----

   /** The great one: 50 high, a broad crown like antlers, a pale scar down its front. */
   private void great() {
      int x = GREAT_X, z = GREAT_Z, y = this.foot(x, z, 6);
      List<double[]> t = new ArrayList<>();
      double[] r = {6.6, 5.4, 4.7, 4.4, 4.2, 4.0, 3.7, 3.2, 2.5, 1.7};
      double[] px = {0, 0, 0.3, 1.0, 1.9, 2.4, 2.2, 1.4, 0.8, 1.2}, pz = {0, 0, 0, -0.4, -0.6, 0, 0.8, 1.4, 1.4, 0.6};
      t.add(new double[] {x, y - 5, z, 7.5, 0.24});
      for (int i = 0; i < r.length; i++) {
         t.add(new double[] {x + px[i], y + i * 4.6, z + pz[i], r[i], 0.24 - 0.012 * i});
      }
      this.tube(t, OLD, 7, 0.035);
      Habit h = new Habit(0.15, 0.42, 0.14, 0, 0, 2);
      double[][] limbs = { // height, way, pitch, length, thickness
            {20, 185, 0.1, 21, 1.8}, {24, 350, 0.15, 25, 2.0}, {27, 80, 0.25, 16, 1.6}, {30, 220, 0.35, 19, 1.8}, {33, 160, 0.45, 25, 2.2},
            {34, 20, 0.45, 24, 2.1}, {37, 270, 0.5, 17, 1.6}, {40, 195, 0.9, 14, 1.5}, {41, 330, 0.9, 15, 1.5}, {41, 100, 1.0, 11, 1.3}};
      this.limbs(t, y, limbs, h, OLD, 11);
      double[][] roots = {{8, 17, 1.9, 1.6}, {120, 19, 2.1, 2.5}, {155, 16, 1.8, 1.2}, {200, 20, 2.1, 3.0}, {250, 17, 1.9, 1.4}, {300, 18, 2.0, 2.2}, {340, 16, 1.7, 3.0}};
      this.roots(x, z, 4.2, roots, OLD, 21);
      // the greatest root leaves the trunk high, arches over the hollow and dives
      double c = Math.cos(GREAT_ROOT), s = Math.sin(GREAT_ROOT);
      List<double[]> root = new ArrayList<>();
      double[][] arch = {{1, 13, 2.3}, {6, 12.9, 2.3}, {11, 11.6, 2.2}, {16, 9.4, 2.1}, {20, 6.6, 2.0}, {23.5, 3.2, 1.8}, {27, 0.2, 1.6}, {31, -0.8, 1.4}, {35, 0.2, 1.1}, {38.5, -1.6, 0.8}};
      for (double[] a : arch) {
         double wave = 1.6 * Math.sin(a[0] * 0.27), rx = x + c * a[0] - s * wave, rz = z + s * a[0] + c * wave;
         root.add(new double[] {rx, this.p.ground((int) Math.round(rx), (int) Math.round(rz)) + a[1], rz, a[2], 0.16});
      }
      this.tube(root, OLD, 4, 0.12);
   }

   /** The wind-bent one: 44 high, leaning east with every limb swept the same way. */
   private void bent() {
      int x = BENT_X, z = BENT_Z, y = this.foot(x, z, 5);
      List<double[]> t = new ArrayList<>();
      double[] r = {4.8, 3.9, 3.5, 3.3, 3.0, 2.7, 2.3, 1.8, 1.2}, px = {0, -0.4, -0.5, 0.2, 1.6, 3.6, 6.4, 10.0, 14.5}, up = {0, 5, 10, 15, 21, 27, 33, 38, 42};
      t.add(new double[] {x, y - 5, z, 5.4, 0.22});
      for (int i = 0; i < r.length; i++) {
         t.add(new double[] {x + px[i], y + up[i], z + 0.9 * Math.sin(i * 0.9), r[i], 0.2});
      }
      this.tube(t, SLATE, 5, 0.06);
      Habit h = new Habit(0.13, 0.12, 0.2, 0, 0.3, 2);
      double[][] limbs = {{17, 60, 0.5, 15, 1.5}, {21, 300, 0.6, 17, 1.7}, {25, 95, 0.7, 15, 1.5}, {28, 330, 0.5, 15, 1.5}, {31, 200, 1.1, 14, 1.4}, {34, 40, 0.6, 12, 1.3},
            {37, 290, 0.8, 11, 1.2}, {40, 5, 0.35, 9, 1.1}};
      this.limbs(t, y, limbs, h, SLATE, 31);
      double[][] roots = {{180, 19, 2.0, 3.2}, {150, 15, 1.6, 1.6}, {215, 17, 1.7, 2.2}, {265, 13, 1.5, 1.2}, {85, 13, 1.5, 1.6}, {20, 11, 1.4, 1.0}, {320, 12, 1.4, 1.4}};
      this.roots(x, z, 3.0, roots, SLATE, 41);
   }

   /** The twisted pair: two trunks wound round each other with sky between, 38 high, limbs lifted like a candle stand. */
   private void twisted() {
      int x = TWIST_X, z = TWIST_Z, y = this.foot(x, z, 5);
      Habit h = new Habit(0.12, 1.25, 0.3, 0, 0, 2);
      for (int k = 0; k < 2; k++) {
         List<double[]> t = new ArrayList<>();
         Bark bark = k == 0 ? PALE : SLATE;
         for (int i = -2; i <= 17; i++) {
            double u = Math.max(0, i) / 17.0, a = Math.PI * k + 0.45 * i, off = 3.1 + 1.0 * Math.sin(u * Math.PI * 2.2) + (u > 0.75 ? (u - 0.75) * 11 : 0);
            t.add(new double[] {x + off * Math.cos(a), y + i * (k == 0 ? 2.1 : 1.9), z + off * Math.sin(a), 2.1 - 1.1 * u + 1.4 * Math.exp(-Math.max(0, i) / 1.6), 0.14});
         }
         this.tube(t, bark, 3, 0.1);
         double[][] limbs = k == 0 ? new double[][] {{16, 20, 0.3, 10, 1.1}, {22, 150, 0.4, 11, 1.2}, {27, 260, 0.5, 10, 1.1}, {31, 60, 0.6, 7, 0.9}}
               : new double[][] {{13, 230, 0.2, 10, 1.1}, {19, 310, 0.3, 11, 1.2}, {24, 90, 0.4, 10, 1.1}, {29, 190, 0.6, 8, 0.9}};
         this.limbs(t, y, limbs, h, bark, 51 + 10 * k);
      }
      this.roots(x, z, 2.6, new double[][] {{15, 11, 1.3, 1.6}, {75, 14, 1.6, 2.4}, {135, 13, 1.5, 1.4}, {190, 15, 1.6, 2.6}, {250, 12, 1.4, 1.2}, {310, 11, 1.4, 2.0}}, SLATE, 71);
   }

   /** The snapped one: broken 24 up with a splintered crown of heartwood, its top still hanging on and resting on the ground. */
   private void snapped() {
      int x = SNAP_X, z = SNAP_Z, y = this.foot(x, z, 5);
      List<double[]> t = new ArrayList<>();
      double[] r = {5.4, 4.5, 4.2, 4.1, 4.0, 4.0, 3.9, 3.8, 3.7};
      t.add(new double[] {x, y - 5, z, 6, 0.2});
      for (int i = 0; i < r.length; i++) {
         t.add(new double[] {x + 0.5 * Math.sin(i * 0.8), y + 4.6 * i, z + 0.4 * i * 0.5, r[i], 0.17});
      }
      this.tube(t, PALE, 6, 0.05);
      double fall = Math.toRadians(150); // the way its top went
      this.cells.entrySet().removeIf(e -> {
         BlockPos b = BlockPos.of(e.getKey());
         Cell c = e.getValue();
         if (c.bark != PALE || Math.hypot(b.getX() - x, b.getZ() - z) > 7) {
            return false;
         }
         double a = Math.atan2(b.getZ() - z, b.getX() - x), back = -Math.cos(a - fall) * Math.min(1, c.d / 3);
         double tooth = 3.4 * Math.abs(Math.sin(a * 3.5 + 0.6)) * Math.min(1, c.d / 2.5) + (this.p.hash(b.getX(), 3, b.getZ()) % 100) / 45.0;
         return b.getY() > y + 23 + 9 * back + tooth - (c.d < 2 ? 1.5 : 0);
      });
      // the hanging top, from the hinge to the ground
      double c = Math.cos(fall), s = Math.sin(fall);
      List<double[]> top = new ArrayList<>();
      double far = 26;
      int gx = (int) Math.round(x + c * far), gz = (int) Math.round(z + s * far), ground = this.p.ground(gx, gz);
      for (int i = 0; i <= 8; i++) {
         double u = i / 8.0, bow = 4 * Math.sin(Math.min(1, u * 1.25) * Math.PI);
         top.add(new double[] {x + c * (3 + (far - 3) * u), y + 21.5 + (ground - 0.5 - y - 21.5) * u + bow, z + s * (3 + (far - 3) * u), 3.2 - 1.8 * u, 0.15});
      }
      this.tube(top, PALE, 5, 0.05);
      Habit h = new Habit(0.18, 0.1, 0.1, 0, 0, 2);
      for (double[] l : new double[][] {{0.45, 200, 0.5, 9, 1.2}, {0.6, 40, 0.5, 11, 1.2}, {0.75, 165, 0.2, 9, 1.1}, {0.88, 80, 0.4, 8, 1.0}}) {
         double[] at = along(top, l[0]);
         this.limb(at[0], at[1], at[2], Math.toRadians(l[1]), l[2], l[3], l[4], 1, h, PALE, new Random((long) (l[1] * 77)));
      }
      this.limb(x, y + 15, z, Math.toRadians(255), 0.3, 12, 1.5, 1, new Habit(0.15, 0.5, 0.15, 0, 0, 2), PALE, new Random(83));
      this.limb(x, y + 18, z, Math.toRadians(330), 0.4, 9, 1.3, 1, new Habit(0.15, 0.7, 0.15, 0, 0, 2), PALE, new Random(84));
      this.roots(x, z, 3.4, new double[][] {{0, 14, 1.8, 2.4}, {55, 15, 1.7, 1.4}, {105, 12, 1.6, 1.8}, {165, 13, 1.7, 2.4}, {225, 14, 1.8, 1.4}, {290, 16, 1.9, 2.8}}, PALE, 91);
   }

   /** The fallen one: 50 long, 9 across, hollow from its torn-up root plate to the break. Returns the line of its floor. */
   private double[][] fallen() {
      int n = 25;
      double[][] line = new double[n + 1][];
      List<double[]> t = new ArrayList<>(), bore = new ArrayList<>();
      for (int i = 0; i <= n; i++) {
         double u = i / (double) n, x = -24 + 50 * u, z = 30 + 5 * Math.sin(u * 2.6), sum = 0, w = 0;
         for (int k = -10; k <= 10; k++) {
            for (int m = -2; m <= 2; m++) {
               double q = 11 - Math.abs(k);
               sum += q * this.p.ground((int) Math.round(x + k), (int) Math.round(z + m));
               w += q;
            }
         }
         double r = 4.9 - 0.6 * u, in = r - 1.6, floor = sum / w;
         line[i] = new double[] {x, floor, z, in};
         double y = floor + 0.62 * in + 0.5;
         t.add(new double[] {x, y, z, r, 0.09});
         bore.add(new double[] {x, y, z, in, 0.05});
      }
      this.tube(t, FALLEN, 8, 0.03);
      // the break at the east end, long teeth of grain
      double[] end = t.get(n);
      this.cells.entrySet().removeIf(e -> {
         Cell c = e.getValue();
         BlockPos b = BlockPos.of(e.getKey());
         return c.bark == FALLEN && b.getX() > 18 && b.getX() > end[0] - 6 + 6 * Math.abs(Math.sin(c.turn * 2.5 + 1)) - (b.getY() > end[1] ? 3 : 0);
      });
      // torn roots stand round the west mouth like a wheel
      double[] plate = t.get(0);
      Random rnd = new Random(101);
      for (int i = 0; i < 11; i++) {
         double a = i * Math.PI * 2 / 11 + 0.25 * (rnd.nextDouble() - 0.5), len = (Math.sin(a) > 0 ? 11 : 7) + 4 * rnd.nextDouble();
         List<double[]> root = new ArrayList<>();
         for (int k = 0; k <= 6; k++) {
            double u = k / 6.0, out = 2.6 + len * u, back = 5 - 7 * u + 3.5 * u * u + 1.2 * Math.sin(u * 5 + i), b = a + 0.35 * u * ((i & 1) == 0 ? 1 : -1);
            root.add(new double[] {plate[0] + back, plate[1] + out * Math.sin(b), plate[2] + out * Math.cos(b), 2.2 * Math.pow(1 - u, 0.8) + 0.45, 0.1});
         }
         this.tube(root, FALLEN, 3, 0.1);
         double[] tip = root.get(6), was = root.get(5);
         this.twig(tip[0], tip[1], tip[2], tip[0] - was[0] - 0.6, tip[1] - was[1], tip[2] - was[2], 4, rnd);
      }
      // stumps of limbs, and pieces of the crown beyond the break
      Habit h = new Habit(0.16, 0.5, 0.12, 0, 0, 2);
      this.limb(-6, t.get(9)[1] + 2, t.get(9)[2], Math.toRadians(285), 0.9, 10, 1.6, 1, h, FALLEN, new Random(111));
      this.limb(9, t.get(16)[1] + 2, t.get(16)[2], Math.toRadians(60), 0.8, 11, 1.5, 1, h, FALLEN, new Random(112));
      for (double[] b : new double[][] {{34, 33, 25, 13, 1.5}, {33, 43, -20, 12, 1.3}, {40, 27, 50, 9, 1.1}}) {
         this.limb(b[0], this.p.ground((int) b[0], (int) b[1]) + 0.6, b[1], Math.toRadians(b[2]), 0.08, b[3], b[4], 1, new Habit(0.2, 0.12, 0.2, 0, 0, 2), FALLEN, new Random((long) b[0]));
      }
      double[] f = bore.get(0), l = bore.get(n);
      bore.add(0, new double[] {f[0] - 6, f[1], f[2], f[3], 0.05});
      bore.add(new double[] {l[0] + 5, l[1], l[2], l[3], 0.05});
      this.bore(bore, 0.62);
      // three places where the roof has fallen in
      for (int[] at : new int[][] {{5, 17}, {13, 21}, {20, 15}}) {
         double[] c = t.get(at[0]);
         double r = at[1] / 10.0;
         this.bore(List.of(new double[] {c[0], c[1], c[2] - 0.5, r, 0.3}, new double[] {c[0] + 0.5, c[1] + 4, c[2] - 1, r, 0.3}, new double[] {c[0] + 1, c[1] + 6, c[2] - 1, r + 0.6, 0.3}), 9);
      }
      return line;
   }

   // ---- growing ----

   /** The lowest ground within r, so a trunk's foot never hangs in the air. */
   private int foot(int x, int z, int r) {
      int y = Integer.MAX_VALUE;
      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (dx * dx + dz * dz <= r * r) {
               y = Math.min(y, this.p.ground(x + dx, z + dz));
            }
         }
      }
      return y;
   }

   private static double[] along(List<double[]> t, double u) {
      double at = u * (t.size() - 1);
      int i = Math.min(t.size() - 2, (int) at);
      double f = at - i;
      double[] a = t.get(i), b = t.get(i + 1), o = new double[a.length];
      for (int k = 0; k < o.length; k++) {
         o[k] = a[k] + (b[k] - a[k]) * f;
      }
      return o;
   }

   private void limbs(List<double[]> trunk, int y, double[][] limbs, Habit h, Bark bark, int seed) {
      for (int i = 0; i < limbs.length; i++) {
         double[] l = limbs[i], at = trunk.get(trunk.size() - 1);
         for (int k = 1; k < trunk.size(); k++) {
            double[] a = trunk.get(k - 1), b = trunk.get(k);
            if (y + l[0] < b[1]) {
               at = along(List.of(a, b), (y + l[0] - a[1]) / (b[1] - a[1]));
               break;
            }
         }
         this.limb(at[0], at[1], at[2], Math.toRadians(l[1]), l[2], l[3], l[4], 0, h, bark, new Random(seed * 1000L + i));
      }
      double[] a = trunk.get(trunk.size() - 2), b = trunk.get(trunk.size() - 1);
      this.limb(b[0], b[1], b[2], Math.atan2(b[2] - a[2], b[0] - a[0]), Math.atan2(b[1] - a[1], Math.hypot(b[0] - a[0], b[2] - a[2])), 9, b[3], 1, h, bark, new Random(seed));
   }

   private void limb(double x, double y, double z, double az, double pitch, double len, double r, int order, Habit h, Bark bark, Random rnd) {
      int n = Math.max(3, (int) Math.round(len / 2.2));
      double step = len / n;
      List<double[]> t = new ArrayList<>();
      double[][] dirs = new double[n + 1][];
      for (int i = 0; i <= n; i++) {
         double u = i / (double) n;
         t.add(new double[] {x, y, z, r * (1 - 0.66 * u), 0.1});
         dirs[i] = new double[] {az, pitch};
         x += step * Math.cos(az) * Math.cos(pitch);
         y += step * Math.sin(pitch);
         z += step * Math.sin(az) * Math.cos(pitch);
         az += h.wander * 1.3 * rnd.nextGaussian() + h.blow * Math.sin(h.wind - az);
         pitch += (h.goal - pitch) * h.pull + h.wander * rnd.nextGaussian();
         pitch = Math.max(-0.5, Math.min(1.45, pitch));
      }
      this.tube(t, bark, 3, 0.15);
      int side = rnd.nextBoolean() ? 1 : -1, forks = order == 0 ? h.forks : 1;
      for (int f = 0; f < forks; f++) {
         double u = 0.36 + 0.5 * f / forks + 0.1 * rnd.nextDouble();
         int i = (int) (u * n);
         double[] at = t.get(i);
         double turn = side * (0.6 + 0.5 * rnd.nextDouble()), l = len * (0.62 - 0.25 * u) * (0.85 + 0.3 * rnd.nextDouble());
         side = -side;
         this.branch(at, dirs[i][0] + turn, dirs[i][1] + 0.35 * rnd.nextGaussian() + 0.15, l, at[3] * 0.66, order + 1, h, bark, rnd);
      }
      double[] end = t.get(n);
      this.branch(end, dirs[n][0] + 0.35, dirs[n][1] + 0.2, len * 0.36, end[3] * 0.95, order + 1, h, bark, rnd);
      this.branch(end, dirs[n][0] - 0.45, dirs[n][1] - 0.1, len * 0.3, end[3] * 0.85, order + 1, h, bark, rnd);
   }

   private void branch(double[] at, double az, double pitch, double len, double r, int order, Habit h, Bark bark, Random rnd) {
      if (r > 0.62 && order < 4 && len > 3) {
         this.limb(at[0], at[1], at[2], az, pitch, len, r, order, h, bark, rnd);
      } else {
         double c = Math.cos(pitch);
         this.twig(at[0], at[1], at[2], Math.cos(az) * c, Math.sin(pitch), Math.sin(az) * c, Math.max(3, Math.min(8, len)), rnd);
      }
   }

   /** The thin end of a limb, face to face all the way: walls, then a straight bit of chain. */
   private void twig(double x, double y, double z, double dx, double dy, double dz, double len, Random rnd) {
      double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
      dx /= l;
      dy /= l;
      dz /= l;
      int bx = (int) Math.round(x), by = (int) Math.round(y), bz = (int) Math.round(z), n = (int) Math.round(len * (Math.abs(dx) + Math.abs(dy) + Math.abs(dz)));
      double px = x - bx, py = y - by, pz = z - bz;
      Direction.Axis tail = null;
      int last = 1 + rnd.nextInt(3);
      for (int i = 0; i < n; i++) {
         if (Math.abs(bx) > EDGE || Math.abs(bz) > EDGE) {
            return;
         }
         // the step that stays nearest the line
         double ax = px + dx, ay = py + dy, az = pz + dz;
         Direction.Axis axis = tail != null ? tail : Math.abs(ax) >= Math.abs(ay) && Math.abs(ax) >= Math.abs(az) ? Direction.Axis.X : Math.abs(ay) >= Math.abs(az) ? Direction.Axis.Y : Direction.Axis.Z;
         long key = BlockPos.asLong(bx, by, bz);
         if (!this.cells.containsKey(key) && by > this.p.ground(bx, bz)) {
            BlockState s = tail == null ? Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState()
                  : Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, axis);
            this.thin.putIfAbsent(key, s);
         }
         if (n - i <= last) {
            tail = axis;
         }
         double share = 1 / (Math.abs(dx) + Math.abs(dy) + Math.abs(dz));
         px += dx * share;
         py += dy * share;
         pz += dz * share;
         if (axis == Direction.Axis.X) {
            int k = ax > 0 ? 1 : -1;
            bx += k;
            px -= k;
         } else if (axis == Direction.Axis.Y) {
            int k = ay > 0 ? 1 : -1;
            by += k;
            py -= k;
         } else {
            int k = az > 0 ? 1 : -1;
            bz += k;
            pz -= k;
         }
      }
   }

   /** Roots: way (degrees, 90 is south), length, thickness, how high they arch off the ground before they grip it again. */
   private void roots(int x, int z, double from, double[][] roots, Bark bark, int seed) {
      for (int i = 0; i < roots.length; i++) {
         double[] r = roots[i];
         Random rnd = new Random(seed * 100L + i);
         double a = Math.toRadians(r[0]), bend = (rnd.nextDouble() - 0.5) * 0.09, px = x + from * 0.5 * Math.cos(a), pz = z + from * 0.5 * Math.sin(a);
         List<double[]> t = new ArrayList<>();
         int n = (int) Math.round(r[1] / 1.6);
         for (int k = 0; k <= n; k++) {
            double u = k / (double) n, thick = r[2] * (1 - 0.68 * u) + 0.1;
            // from the flare down, one arch, a second lower one, then under
            double h = 5.5 * Math.exp(-u * 9) + r[3] * Math.pow(Math.max(0, Math.sin(Math.PI * Math.min(1, u / 0.58))), 0.8) + (u > 0.58 ? 0.8 * Math.sin((u - 0.58) / 0.42 * Math.PI) : 0) - 0.35 * thick - (u > 0.93 ? 1.5 : 0);
            t.add(new double[] {px, this.p.ground((int) Math.round(px), (int) Math.round(pz)) + h, pz, thick, 0.12});
            a += bend + 0.14 * rnd.nextGaussian();
            px += 1.6 * Math.cos(a);
            pz += 1.6 * Math.sin(a);
            if (k == (int) (n * 0.55) && r[2] > 1.4) { // a side root
               double b = a + (rnd.nextBoolean() ? 0.7 : -0.7), sx = px, sz = pz;
               List<double[]> side = new ArrayList<>();
               for (int m = 0; m <= 4; m++) {
                  side.add(new double[] {sx, this.p.ground((int) Math.round(sx), (int) Math.round(sz)) + 0.7 - 0.5 * m, sz, thick * (0.8 - 0.13 * m), 0.1});
                  sx += 1.7 * Math.cos(b);
                  sz += 1.7 * Math.sin(b);
               }
               this.tube(side, bark, 3, 0.1);
            }
         }
         this.tube(t, bark, 3, 0.1);
      }
   }

   // ---- drawing ----

   /** Called for every block of a smooth round tube through the points {x, y, z, radius, depth of its ribs}. */
   private interface Brush {
      void at(int x, int y, int z, double d, double skin, double turn, double along, double rib, double[] dir, double[] point);
   }

   private static void sweep(List<double[]> t, int ribs, double twist, Brush brush) {
      double[] u = null;
      double s = 0;
      for (int i = 0; i + 1 < t.size(); i++) {
         double[] a = t.get(Math.max(0, i - 1)), b = t.get(i), c = t.get(i + 1), e = t.get(Math.min(t.size() - 1, i + 2));
         double len = Math.sqrt((c[0] - b[0]) * (c[0] - b[0]) + (c[1] - b[1]) * (c[1] - b[1]) + (c[2] - b[2]) * (c[2] - b[2]));
         int n = Math.max(2, (int) Math.ceil(len / 0.4));
         for (int k = 0; k <= n; k++) {
            double f = k / (double) n;
            double[] o = new double[5], v = new double[3];
            for (int m = 0; m < 3; m++) {
               double p1 = (c[m] - a[m]) / 2, p2 = (e[m] - b[m]) / 2, d = b[m] - c[m];
               o[m] = b[m] + f * (p1 + f * (-3 * d - 2 * p1 - p2 + f * (2 * d + p1 + p2)));
               v[m] = p1 + f * (2 * (-3 * d - 2 * p1 - p2) + 3 * f * (2 * d + p1 + p2));
            }
            o[3] = b[3] + (c[3] - b[3]) * f;
            o[4] = b[4] + (c[4] - b[4]) * f;
            double vl = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
            if (vl < 1e-9) {
               continue;
            }
            for (int m = 0; m < 3; m++) {
               v[m] /= vl;
            }
            if (u == null) {
               u = Math.abs(v[1]) > 0.7 ? new double[] {1, 0, 0} : new double[] {0, 1, 0};
            }
            // carry the side along, so the grain does not jump
            double dot = u[0] * v[0] + u[1] * v[1] + u[2] * v[2];
            double[] w = {u[0] - dot * v[0], u[1] - dot * v[1], u[2] - dot * v[2]};
            double wl = Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]);
            u = new double[] {w[0] / wl, w[1] / wl, w[2] / wl};
            double[] q = {v[1] * u[2] - v[2] * u[1], v[2] * u[0] - v[0] * u[2], v[0] * u[1] - v[1] * u[0]};
            double at = s + len * f, max = o[3] * (1 + o[4]) + 1;
            for (int x = (int) Math.floor(o[0] - max); x <= o[0] + max; x++) {
               for (int y = (int) Math.floor(o[1] - max); y <= o[1] + max; y++) {
                  for (int z = (int) Math.floor(o[2] - max); z <= o[2] + max; z++) {
                     double ex = x - o[0], ey = y - o[1], ez = z - o[2], fwd = ex * v[0] + ey * v[1] + ez * v[2];
                     if (Math.abs(fwd) > 0.75 || Math.abs(x) > EDGE || Math.abs(z) > EDGE) {
                        continue;
                     }
                     double aa = ex * u[0] + ey * u[1] + ez * u[2], bb = ex * q[0] + ey * q[1] + ez * q[2], d = Math.hypot(aa, bb);
                     double turn = Math.atan2(bb, aa) + twist * at, rib = Math.cos(ribs * turn), skin = o[3] * (1 + o[4] * rib) + 0.2;
                     if (d <= skin) {
                        brush.at(x, y, z, d, skin, turn, at, rib, v, o);
                     }
                  }
               }
            }
         }
         s += len;
      }
   }

   private void tube(List<double[]> t, Bark bark, int ribs, double twist) {
      sweep(t, ribs, twist, (x, y, z, d, skin, turn, along, rib, v, o) -> {
         long key = BlockPos.asLong(x, y, z);
         Cell old = this.cells.get(key);
         double q = d / skin;
         if (old == null || skin - d > old.deep || old.bark == bark && Math.abs(skin - d - old.deep) < 1e-6 && q < old.q) {
            double ax = Math.abs(v[0]), ay = Math.abs(v[1]) * 1.15, az = Math.abs(v[2]);
            Direction.Axis axis = ay >= ax && ay >= az ? Direction.Axis.Y : ax >= az ? Direction.Axis.X : Direction.Axis.Z;
            this.cells.put(key, new Cell(q, d, skin - d, turn, along, rib, o[3], axis, Math.abs(v[1]) < 0.55, bark));
         }
      });
   }

   /** Hollows a tube out, down to `floor` of its radius below its axis. */
   private void bore(List<double[]> t, double floor) {
      sweep(t, 5, 0.1, (x, y, z, d, skin, turn, along, rib, v, o) -> {
         if (y > o[1] - floor * o[3]) {
            this.holes.add(BlockPos.asLong(x, y, z));
         }
      });
   }

   // ---- blocks ----

   private void finish() {
      this.cells.keySet().removeIf(this::onRoad);
      this.thin.keySet().removeIf(this::onRoad);
      this.holes.forEach(this.cells::remove);
      this.holes.forEach(this.thin::remove);
      this.hold();
      for (long k : this.holes) {
         BlockPos b = BlockPos.of(k);
         this.p.set(b.getX(), b.getY(), b.getZ(), WastePiece.AIR);
      }
      this.cells.forEach((k, c) -> {
         BlockPos b = BlockPos.of(k);
         this.p.set(b.getX(), b.getY(), b.getZ(), this.stone(c, b));
      });
      this.thin.forEach((k, s) -> {
         BlockPos b = BlockPos.of(k);
         if (!this.cells.containsKey(k)) {
            this.p.set(b.getX(), b.getY(), b.getZ(), s.getBlock() instanceof ChainBlock ? s : this.joined(b, s));
         }
      });
      // ash that settled on whatever lies flat
      this.cells.forEach((k, c) -> {
         BlockPos b = BlockPos.of(k), up = b.above();
         if (c.lying && c.r > 1.3 && !this.cells.containsKey(up.asLong()) && !this.thin.containsKey(up.asLong()) && up.getY() > this.p.ground(up.getX(), up.getZ())) {
            int deep = (int) Math.round(2.4 + 3.4 * Terrain.noise((this.p.site.x() + b.getX()) / 5.0, (this.p.site.z() + b.getZ()) / 5.0, 1301));
            if (deep > 0) {
               this.p.set(up.getX(), up.getY(), up.getZ(), ash(deep));
            }
         }
      });
   }

   private static final int[][] NEAR = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

   /** Everything that hangs on this, itself added to `held`. */
   private void take(long from, Set<Long> held) {
      ArrayDeque<Long> todo = new ArrayDeque<>();
      if (held.add(from)) {
         todo.add(from);
      }
      while (!todo.isEmpty()) {
         BlockPos b = BlockPos.of(todo.poll());
         for (int[] d : NEAR) {
            long n = BlockPos.asLong(b.getX() + d[0], b.getY() + d[1], b.getZ() + d[2]);
            if ((this.cells.containsKey(n) || this.thin.containsKey(n)) && held.add(n)) {
               todo.add(n);
            }
         }
      }
   }

   /**
    * Every twig and splinter hangs on its tree by a face: one that only touches it across an edge or a corner gets the
    * stones between, one that touches nothing is left out.
    */
   private void hold() {
      Set<Long> held = new HashSet<>(), all = new TreeSet<>(this.cells.keySet());
      all.addAll(this.thin.keySet());
      for (long k : all) {
         if (BlockPos.getY(k) <= this.p.ground(BlockPos.getX(k), BlockPos.getZ(k)) + 1) {
            this.take(k, held);
         }
      }
      for (boolean more = true; more;) {
         more = false;
         for (long k : all) {
            if (held.contains(k)) {
               continue;
            }
            BlockPos b = BlockPos.of(k);
            for (int i = 0; i < 27; i++) {
               int dx = i % 3 - 1, dy = i / 3 % 3 - 1, dz = i / 9 - 1;
               long to = b.offset(dx, dy, dz).asLong(), one = b.offset(0, dy, 0).asLong(), two = b.offset(dx, dy, 0).asLong();
               if (!held.contains(to) || this.holes.contains(one) || this.holes.contains(two)) {
                  continue;
               }
               for (long gap : new long[] {one, two}) {
                  if (!this.cells.containsKey(gap)) {
                     this.thin.putIfAbsent(gap, Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState());
                  }
               }
               this.take(to == one ? k : one, held);
               this.take(two, held);
               this.take(k, held);
               more = true;
               break;
            }
         }
      }
      this.cells.keySet().retainAll(held);
      this.thin.keySet().retainAll(held);
   }

   /** Low over a road: the road stays open, whatever lies beside it. */
   private boolean onRoad(long key) {
      BlockPos b = BlockPos.of(key);
      return b.getY() < this.p.ground(b.getX(), b.getZ()) + 6 && Terrain.trail(this.p.site.x() + b.getX(), this.p.site.z() + b.getZ()) < 5;
   }

   private static BlockState ash(int eighths) {
      return Fill.state(eighths >= 8 ? Mat.ASH : Mat.of(Mat.ASH_LAYERS, eighths));
   }

   /** Bark in stripes that run with the grain, dark in the furrows and light on the ribs; within it, rings. */
   private BlockState stone(Cell c, BlockPos b) {
      Block block;
      boolean scar = c.bark == OLD && c.r > 3 && Math.abs(Math.IEEEremainder(c.turn - 1.35, Math.PI * 2)) < 0.32 * Math.sin(Math.max(0, Math.min(1, (c.along - 16) / 24)) * Math.PI);
      // the snapped one has lost its bark on the windward side, in long tongues
      boolean bare = c.bark == PALE && c.r > 2.6 && c.deep < 1.6 && Math.cos(c.turn) < -0.25 + 0.45 * Terrain.noise(c.turn * 2.2, c.along / 11, 1304);
      if (c.bark == FALLEN && c.r > 2.8 && c.deep > 0.95 || bare) {
         // seen from within, or stripped: pale heartwood in long streaks
         int k = (int) Math.floor(c.turn / (Math.PI * 2) * 22), h = Terrain.hash(k, (int) Math.floor((c.along + Terrain.hash(k, 5, 1305) % 19) / 11), 1306) % 100;
         block = h < 32 ? Blocks.BONE_BLOCK : h < 58 ? Blocks.DRIPSTONE_BLOCK : h < 72 ? Blocks.LIGHT_GRAY_TERRACOTTA : Blocks.POLISHED_BASALT;
      } else if (c.deep > 1.5 || scar && c.deep > 0.2) {
         int ring = (int) Math.floor(c.d * 1.15 + 0.35 * Math.sin(c.turn * 3));
         block = switch (Math.floorMod(ring, 5)) {
            case 0, 3 -> Blocks.BONE_BLOCK;
            case 1 -> Blocks.DRIPSTONE_BLOCK;
            case 2 -> Blocks.CALCITE;
            default -> Blocks.TUFF;
         };
         if (scar && c.deep <= 1.5) {
            block = Blocks.BONE_BLOCK;
         }
      } else {
         int n = Math.max(4, (int) Math.round(Math.PI * 2 * c.r)), k = Math.floorMod((int) Math.floor(c.turn / (Math.PI * 2) * n), n);
         int h = Terrain.hash(k, (int) Math.floor((c.along + Terrain.hash(k, n, 1302) % 17) / 8), 1303) % 100;
         block = h < c.bark.veins && c.r > 1.5 ? Blocks.BONE_BLOCK : c.rib < -0.5 ? (h < 80 ? c.bark.dark : c.bark.mid) : c.rib > 0.35 ? (h < 70 ? c.bark.light : c.bark.mid) : h < 84 ? c.bark.mid : c.bark.light;
      }
      BlockState s = block.defaultBlockState();
      return s.hasProperty(RotatedPillarBlock.AXIS) ? s.setValue(RotatedPillarBlock.AXIS, c.axis) : s;
   }

   /** A wall joined to the walls and stone beside it. */
   private BlockState joined(BlockPos b, BlockState wall) {
      boolean above = this.thin.containsKey(b.above().asLong()) || this.cells.containsKey(b.above().asLong());
      boolean[] on = new boolean[4];
      for (Direction d : Direction.Plane.HORIZONTAL) {
         long n = b.relative(d).asLong();
         BlockState t = this.thin.get(n);
         on[d.get2DDataValue()] = this.cells.containsKey(n) || t != null && t.getBlock() == wall.getBlock();
      }
      boolean straight = on[0] == on[2] && on[1] == on[3] && on[0] != on[1];
      return wall.setValue(WallBlock.UP, above || !straight).setValue(WallBlock.SOUTH_WALL, on[0] ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.WEST_WALL, on[1] ? WallSide.LOW : WallSide.NONE)
            .setValue(WallBlock.NORTH_WALL, on[2] ? WallSide.LOW : WallSide.NONE).setValue(WallBlock.EAST_WALL, on[3] ? WallSide.LOW : WallSide.NONE);
   }

   // ---- what lies in and round them ----

   private void dens(double[][] log) {
      this.drift(GREAT_X - 10, GREAT_Z + 1, 8, 9, 2.6);
      this.drift(BENT_X - 8, BENT_Z, 7, 7, 2.2);
      this.drift(SNAP_X - 7, SNAP_Z - 4, 6, 7, 2.0);
      this.drift(TWIST_X - 6, TWIST_Z, 5, 6, 1.6);
      this.hollow();
      this.logFloor(log);
   }

   /** Ash blown up against the windward side, smooth in eighths like the land round it. */
   private void drift(int mx, int mz, double rx, double rz, double high) {
      for (int x = Math.max(-EDGE, (int) (mx - rx)); x <= mx + rx; x++) {
         for (int z = Math.max(-EDGE, (int) (mz - rz)); z <= mz + rz; z++) {
            double e = 1 - Math.hypot((x - mx) / rx, (z - mz) / rz);
            if (e <= 0 || Math.abs(x) > EDGE || Math.abs(z) > EDGE) {
               continue;
            }
            double top = Terrain.exact(this.p.site.x() + x, this.p.site.z() + z) + high * Terrain.smooth(0, 1, e) + 0.5;
            int full = (int) Math.floor(top), thin = Math.min(7, (int) ((top - full) * 8));
            for (int y = this.p.ground(x, z) + 1; y <= full + 1; y++) {
               if (this.p.get(x, y, z) == null || this.p.get(x, y, z).is(ash(1).getBlock())) {
                  if (y <= full || thin > 0) {
                     this.p.set(x, y, z, ash(y <= full ? 8 : thin));
                  }
               }
            }
         }
      }
   }

   /** The bowl under the greatest root, dug in under the trunk, with the find at its back. */
   private void hollow() {
      double c = Math.cos(GREAT_ROOT), s = Math.sin(GREAT_ROOT);
      double mx = GREAT_X + 8.5 * c, mz = GREAT_Z + 8.5 * s;
      int g = this.p.ground((int) Math.round(mx), (int) Math.round(mz));
      for (int x = -EDGE; x <= EDGE; x++) {
         for (int z = -EDGE; z <= EDGE; z++) {
            double a = (x - mx) * c + (z - mz) * s, b = -(x - mx) * s + (z - mz) * c, e = a * a / (6.2 * 6.2) + b * b / (5.6 * 5.6);
            if (e >= 1) {
               continue;
            }
            int land = this.p.ground(x, z), floor = (int) Math.round(land + (g - 2.6 - land) * Math.min(1, 1.25 * (1 - e)));
            int roof = g + (int) Math.round(4.6 * Math.sqrt(1 - e));
            for (int y = floor + 1; y <= Math.max(roof, land + 1); y++) {
               this.p.set(x, y, z, WastePiece.AIR);
            }
            double soil = Terrain.noise((this.p.site.x() + x) / 4.0, (this.p.site.z() + z) / 4.0, 1307);
            this.p.set(x, floor, z, soil > 0.25 ? Blocks.TUFF : soil > -0.3 ? Blocks.GRAVEL : Blocks.COBBLED_DEEPSLATE);
         }
      }
      // rootlets that hang into it
      for (int i = 0; i < 16; i++) {
         double a = 2.6 * i % 11 - 4, b = 5.1 * i % 7 - 3.5;
         int hx = (int) Math.round(mx + a * c - b * s), hz = (int) Math.round(mz + a * s + b * c), y = g + 2;
         while (y < g + 14 && (this.p.get(hx, y, hz) == null || this.p.get(hx, y, hz).isAir())) {
            y++;
         }
         if (y >= g + 5 && y < g + 14 && this.cells.containsKey(BlockPos.asLong(hx, y, hz))) {
            int n = Math.min(y - g - 3, 1 + this.p.hash(hx, 9, hz) % 4);
            for (int k = 1; k <= n; k++) {
               this.p.set(hx, y - k, hz, n > 1 && k == n ? Blocks.CHAIN.defaultBlockState() : Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState());
            }
         }
      }
      int x = (int) Math.round(mx - 3.6 * c), z = (int) Math.round(mz - 3.6 * s);
      this.p.chest(x, this.floor(x, z, g), z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), "ruin");
   }

   /** The first free block over the floor at or under y + 1; a dusting of ash gives way. */
   private int floor(int x, int z, int y) {
      int at = y + 1;
      while (at > y - 12 && this.p.get(x, at - 1, z) != null && (this.p.get(x, at - 1, z).isAir() || this.p.get(x, at - 1, z).getBlock() instanceof SnowLayerBlock)) {
         at--;
      }
      return at;
   }

   private void logFloor(double[][] log) {
      double[] m = log[12];
      int x = (int) Math.round(m[0]), z = (int) Math.round(m[2] - 1.6);
      this.p.chest(x, this.floor(x, z, (int) Math.round(m[1]) + 1), z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), "cache");
   }
}
