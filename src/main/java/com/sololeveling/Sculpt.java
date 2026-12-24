package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shapes made of cuboids and blocks: the descent's bosses, their halls and the lift's machinery. The code is the concept
 * tool's own (tools/BossConcept.java), so the game shows what the owner approved. A shape is a set of bones, each with
 * its boxes in blocks; the client paints and turns them (client.SculptArt). Blocks go through {@link #set}.
 */
public class Sculpt {
   public static final int CLOTH = 0, BRICK = 1, METAL = 2, CRYSTAL = 3, PLANK = 4, GLOW = 5, TILE = 6, STAINED = 7, ROCK = 8, PANE = 9;

   /** A material: how it is painted, its colours, and how much it shines by itself. */
   public static final class Mat {
      public final int style;
      public final int[] cols;
      public final double glow;

      Mat(int style, double glow, int[] cols) {
         this.style = style;
         this.glow = glow;
         this.cols = cols;
      }
   }

   static Mat mat(int style, double glow, double spec, int... hex) {
      return new Mat(style, glow, hex);
   }

   static final Mat DEEP = mat(BRICK, 0, .1, 0x3b3b44, 0x34343d, 0x42424c, 0x2e2e36), DTILE = mat(TILE, 0, .25, 0x33333b, 0x2c2c33, 0x3a3a43),
      BLACK = mat(TILE, 0, .25, 0x26232c, 0x2c2833, 0x211f27), TUFF = mat(BRICK, 0, .05, 0x5c5d57, 0x53544f, 0x656660), PALE = mat(TILE, 0, .35, 0x676965, 0x5d605d, 0x70726e),
      OAK = mat(PLANK, 0, .1, 0x4a3018, 0x3f2814, 0x54371d), SPRUCE = mat(PLANK, 0, .1, 0x6b4d2c, 0x5f4427, 0x765632), ROCKM = mat(ROCK, 0, .05, 0x34333c, 0x2b2a33, 0x3d3c46),
      BRASS = mat(METAL, 0, .8, 0xa87a34, 0x98702f, 0xba8b40), OLDBRASS = mat(METAL, 0, .5, 0x6e5228, 0x5f4722, 0x7b5d2f), GOLD = mat(METAL, 0, .9, 0xd9a93c, 0xc79830, 0xe8bd55),
      STEEL = mat(METAL, 0, 1, 0xaab0b8, 0x9ba1aa, 0xbcc2c9), IRON = mat(METAL, 0, .5, 0x4c4f57, 0x43464d, 0x585b64),
      COAT = mat(CLOTH, 0, .03, 0x24262d, 0x1f2127, 0x2b2d35), LEATHER = mat(CLOTH, 0, .15, 0x4b2f1f, 0x40281a, 0x573826), HOOD = mat(CLOTH, 0, .05, 0x2f2724, 0x28211f, 0x38302c),
      APRON = mat(STAINED, 0, .05, 0xb9ad96, 0xaa9e88, 0xc6bba5), BANDAGE = mat(STAINED, 0, .03, 0xb3a78f, 0x9d927c, 0xc2b79f), SKIN = mat(CLOTH, 0, .1, 0x9a948f, 0x8d8783, 0xa69f9a),
      ROYAL = mat(CLOTH, 0, .06, 0x4a1420, 0x40111b, 0x571a27), LINEN = mat(CLOTH, 0, .03, 0x9c9a9c, 0x8e8c90, 0xaaa8aa), HAIR = mat(CLOTH, 0, .2, 0xc9c6cf, 0xb8b5c0, 0xd8d5dd),
      BONE = mat(CLOTH, 0, .15, 0xb8ab93, 0xa79b84, 0xc7bba4), TUBE = mat(METAL, .12, .6, 0x5a3a78, 0x4c3066, 0x68458a), RED = mat(CLOTH, 0, .02, 0x611823, 0x54141e, 0x6e1d2a),
      AMBER = mat(GLOW, 5, 0, 0xffb24a), LAMP = mat(GLOW, 7, 0, 0xffe6b8), CANDLE = mat(GLOW, 4, 0, 0xffa040), VIAL = mat(GLOW, 2.2, 0, 0xa050ff), GREEN = mat(GLOW, 1.4, 0, 0x40e0a0),
      AMETHYST = mat(CRYSTAL, .09, .9, 0x8a55d8, 0x7444c0, 0xa676ea, 0x5e35a4), PALECRY = mat(CRYSTAL, .2, 1, 0xc9a2ff, 0xb98cf6, 0xdcc2ff), CORE = mat(GLOW, 6, 0, 0xd9a8ff),
      GLASS = mat(PANE, .55, 0, 0x5a35a8, 0x6b3fc0, 0x44298c, 0x7a4fc8), GLASSB = mat(PANE, .55, 0, 0x2c5cb0, 0x2f7f9c, 0x3148a8), EYE = mat(GLOW, 8, 0, 0xe0b0ff);
   static final Mat FLUID = mat(GLOW, .55, 0, 0x3fd08c), FLUIDP = mat(GLOW, .6, 0, 0x8a48e0), OCULUS = mat(GLOW, 2.6, 0, 0xb8ccff), MOON = mat(CRYSTAL, 1.5, 0, 0xb48cff, 0xa57af5, 0xc6a4ff),
      STONE = mat(ROCK, 0, .1, 0x6a6a70, 0x5f5f66, 0x75757b), DARKFIG = mat(CLOTH, 0, 0, 0x0c1a14, 0x0a1511), WINDOW = mat(GLOW, 3, 0, 0xffa64a);
   /** Only for blocks: a rail, a lamp on a rail, a lit block that cannot be seen, and nothing. */
   static final Mat RAIL = mat(PLANK, 0, 0, 0x6b4d2c), RAILLAMP = mat(GLOW, 4, 0, 0xffa040), UNSEEN = mat(GLOW, 1, 0, 0xffffff), WALL = mat(PANE, 0, 0, 0);

   /** One cuboid: its middle, its three axes as rows, its half sizes, all in blocks. */
   public static final class Box {
      public final double[] r = new double[9];
      public double cx, cy, cz, hx, hy, hz;
      public Mat m;
      public int id;
   }

   /** A part that moves as one, about its pivot; parent is an index, -1 for none. */
   public static final class Bone {
      public final String name;
      public final int parent;
      public final double x, y, z;
      public final List<Box> boxes = new ArrayList<>();

      Bone(String name, int parent, double x, double y, double z) {
         this.name = name;
         this.parent = parent;
         this.x = x;
         this.y = y;
         this.z = z;
      }
   }

   public final List<Bone> bones = new ArrayList<>();
   final Map<Long, Mat> blocks = new HashMap<>();
   private Bone now;
   private int made;
   double ox, oy, oz, turn, unit = 1 / 16.0;
   Mat force;
   /** Blocks only: boxes are not kept (the server builds halls without their furniture). */
   boolean blocksOnly;

   public Sculpt() {
      this.bones.add(this.now = new Bone("root", -1, 0, 0, 0));
   }

   public int index(String name) {
      for (int i = 0; i < this.bones.size(); i++) {
         if (this.bones.get(i).name.equals(name)) {
            return i;
         }
      }
      return -1;
   }

   /** What follows belongs to this bone, made at its pivot (in the model's own units) if it is new. */
   void bone(String name, String parent, double[] pivot) {
      int i = index(name);
      if (i < 0) {
         double[] p = pivot == null ? new double[3] : w(pivot);
         this.bones.add(new Bone(name, Math.max(0, index(parent)), p[0], p[1], p[2]));
         i = this.bones.size() - 1;
      }
      this.now = this.bones.get(i);
   }

   void raw(double[] c, double[] ax, double[] ay, double[] az, double hx, double hy, double hz, Mat m) {
      if (this.blocksOnly) {
         return;
      }
      Box b = new Box();
      b.cx = c[0]; b.cy = c[1]; b.cz = c[2];
      b.hx = Math.abs(hx); b.hy = Math.abs(hy); b.hz = Math.abs(hz);
      for (int i = 0; i < 3; i++) {
         b.r[i] = ax[i]; b.r[3 + i] = ay[i]; b.r[6 + i] = az[i];
      }
      b.m = this.force != null && m.glow < 1 ? this.force : m;
      b.id = this.made++;
      this.now.boxes.add(b);
   }

   void light(double x, double y, double z, int hex, double power, double size) {
   }

   /** A light with no body: a block that shines, where nothing else stands. */
   void instance(int hex, double power, double x, double y, double z) {
      int bx = (int)Math.floor(x), by = (int)Math.floor(y), bz = (int)Math.floor(z);
      if (power < 3000 && !this.blocks.containsKey(key(bx, by, bz))) {
         set(bx, by, bz, UNSEEN);
      }
   }

   static double[] v(double x, double y, double z) {
      return new double[] {x, y, z};
   }

   static double[] sub(double[] a, double[] b) {
      return v(a[0] - b[0], a[1] - b[1], a[2] - b[2]);
   }

   static double[] mix(double[] a, double[] b, double t) {
      return v(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t);
   }

   static double dot(double[] a, double[] b) {
      return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
   }

   static double[] cross(double[] a, double[] b) {
      return v(a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]);
   }

   static double[] norm(double[] a) {
      double l = Math.sqrt(dot(a, a));
      return l < 1e-9 ? v(0, 1, 0) : v(a[0] / l, a[1] / l, a[2] / l);
   }

   void at(double x, double y, double z, double turnDeg, double scale) {
      ox = x; oy = y; oz = z; turn = Math.toRadians(turnDeg); unit = scale / 16;
   }

   double[] w(double[] p) {
      double c = Math.cos(turn), s = Math.sin(turn);
      return new double[] {ox + (p[0] * c + p[2] * s) * unit, oy + p[1] * unit, oz + (-p[0] * s + p[2] * c) * unit};
   }

   double[] dir(double x, double y, double z) {
      double c = Math.cos(turn), s = Math.sin(turn);
      return norm(v(x * c + z * s, y, -x * s + z * c));
   }

   void box(double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      raw(w(v((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2)), dir(1, 0, 0), dir(0, 1, 0), dir(0, 0, 1), (x1 - x0) / 2 * unit, (y1 - y0) / 2 * unit, (z1 - z0) / 2 * unit, m);
   }

   void bar(double[] a, double[] b, double[] side, double wd, double t, Mat m) {
      double[] d = norm(sub(b, a)), n = norm(cross(side, d)), s = norm(cross(d, n)), c = mix(a, b, .5), l = sub(b, a);
      raw(w(c), dir(s[0], s[1], s[2]), dir(d[0], d[1], d[2]), dir(n[0], n[1], n[2]), wd / 2 * unit, Math.sqrt(dot(l, l)) / 2 * unit, t / 2 * unit, m);
   }

   void limb(double[] a, double[] b, double wd, Mat m) {
      double[] d = norm(sub(b, a));
      bar(a, b, Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), wd, wd, m);
   }

   void disc(double[] c, double[] n, double r, double t, int turns, Mat m) {
      n = norm(n);
      double[] u = norm(cross(Math.abs(n[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), n)), q = cross(n, u);
      for (int i = 0; i < turns; i++) {
         double a = Math.PI * i / turns, half = r * Math.tan(Math.PI / (2 * turns));
         double[] d = v(u[0] * Math.cos(a) + q[0] * Math.sin(a), u[1] * Math.cos(a) + q[1] * Math.sin(a), u[2] * Math.cos(a) + q[2] * Math.sin(a));
         bar(v(c[0] - d[0] * r, c[1] - d[1] * r, c[2] - d[2] * r), v(c[0] + d[0] * r, c[1] + d[1] * r, c[2] + d[2] * r), cross(n, d), half * 2, t * (1 + i * .015), m);
      }
   }

   void ring(double[] c, double[] n, double r, double thick, double deep, int parts, Mat m, double gap) {
      n = norm(n);
      double[] u = norm(cross(Math.abs(n[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), n)), q = cross(n, u);
      for (int i = 0; i < parts; i++) {
         if (gap > 0 && hash(i, parts, 7) < gap) continue;
         double a = Math.PI * 2 * i / parts, b = Math.PI * 2 * (i + 1) / parts;
         double[] p = new double[3], s = new double[3];
         for (int k = 0; k < 3; k++) {
            p[k] = c[k] + r * (u[k] * Math.cos(a) + q[k] * Math.sin(a));
            s[k] = c[k] + r * (u[k] * Math.cos(b) + q[k] * Math.sin(b));
         }
         bar(p, s, n, deep, thick, m);
      }
   }

   void shard(double[] a, double[] b, double wd, Mat m) {
      double[] d = norm(sub(b, a)), s = norm(cross(Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), d)), n = cross(d, s);
      double[] k = v(s[0] + n[0], s[1] + n[1], s[2] + n[2]);
      bar(a, mix(a, b, .62), s, wd, wd, m);
      bar(a, mix(a, b, .7), k, wd * .86, wd * .86, m);
      bar(mix(a, b, .5), mix(a, b, .84), s, wd * .62, wd * .62, m);
      bar(mix(a, b, .7), b, k, wd * .3, wd * .3, m);
   }

   void tube(double[] a, double[] b, double sag, double wd, Mat m) {
      double[] last = a;
      for (int i = 1; i <= 9; i++) {
         double t = i / 9.0;
         double[] p = mix(a, b, t);
         p[1] -= sag * 4 * t * (1 - t);
         limb(last, p, wd, m);
         last = p;
      }
   }

   static long key(int x, int y, int z) {
      return (x + 512L) << 40 | (y + 512L) << 20 | (z + 512L);
   }

   void set(int x, int y, int z, Mat m) {
      if (m == null) blocks.remove(key(x, y, z)); else blocks.put(key(x, y, z), m);
   }

   void part(double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      raw(v((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2), v(1, 0, 0), v(0, 1, 0), v(0, 0, 1), (x1 - x0) / 2, (y1 - y0) / 2, (z1 - z0) / 2, m);
   }

   static double hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFFFF) / (double) 0x1000000;
   }

   static double blob(int x, int y, int seed) {
      double q = 0, f = 1, a = .65;
      for (int i = 0; i < 2; i++) {
         double u = x / 5.0 * f, v = y / 8.0 * f;
         int iu = (int) Math.floor(u), iv = (int) Math.floor(v);
         double fu = u - iu, fv = v - iv;
         fu = fu * fu * (3 - 2 * fu); fv = fv * fv * (3 - 2 * fv);
         q += a * ((hash(iu, iv, seed) * (1 - fu) + hash(iu + 1, iv, seed) * fu) * (1 - fv) + (hash(iu, iv + 1, seed) * (1 - fu) + hash(iu + 1, iv + 1, seed) * fu) * fv);
         f = 2.3; a = .35;
      }
      return q;
   }

   void blocksAt(double x, double y, double z, double turnDeg) {
      at(x, y, z, turnDeg, 16);
   }

}
