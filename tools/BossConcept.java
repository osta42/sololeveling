import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * Concept art for the descent's two bosses and their arenas (owner 2026-12-23: "Surgeon + Patient"). A small ray tracer:
 * models are cuboids in sixteenths of a block, as they would be in the game, and arenas are blocks. Not part of the mod.
 * Run: java tools/BossConcept.java <out folder> <scale, 1 is full size> <samples> [scene ...]
 */
public class BossConcept {
   // ---------------------------------------------------------------- materials
   static final int CLOTH = 0, BRICK = 1, METAL = 2, CRYSTAL = 3, PLANK = 4, GLOW = 5, TILE = 6, STAINED = 7, ROCK = 8, PANE = 9;

   record Mat(int style, double[][] cols, double glow, double spec, boolean noShadow) {
   }

   static double lin(int c) {
      return Math.pow(c / 255.0, 2.2);
   }

   static double[] rgb(int h) {
      return new double[] {lin(h >> 16 & 255), lin(h >> 8 & 255), lin(h & 255)};
   }

   static Mat mat(int style, double glow, double spec, int... hex) {
      double[][] c = new double[hex.length][];
      for (int i = 0; i < hex.length; i++) c[i] = rgb(hex[i]);
      return new Mat(style, c, glow, spec, glow >= 1 || style == CRYSTAL);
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

   // ---------------------------------------------------------------- scene
   static final class Box {
      double[] r = new double[9]; // rows: the box's axes in the world
      double cx, cy, cz, hx, hy, hz;
      double[] lo = new double[3], hi = new double[3];
      Mat m;
      int id;
   }

   static final class Light {
      double x, y, z, size, power, cos = -2;
      double[] c, dir;
      boolean beam;
   }

   final List<Box> boxes = new ArrayList<>();
   final List<Light> lights = new ArrayList<>();
   final Map<Long, Mat> blocks = new HashMap<>();
   double[] ambient = {.02, .02, .03}, fog = {.01, .01, .02}, sky = {0, 0, 0};
   double fogDepth = 70, exposure = 1, gloss = .12;
   boolean stars;
   /** An open sky: its colour in a direction, or null for the plain one. */
   java.util.function.UnaryOperator<double[]> heaven;
   double[] eye, look;
   double fov = 50;

   // the model's place: scale, turn about y, position
   double ox, oy, oz, turn, unit = 1 / 16.0;

   void at(double x, double y, double z, double turnDeg, double scale) {
      ox = x; oy = y; oz = z; turn = Math.toRadians(turnDeg); unit = scale / 16;
   }

   double[] w(double[] p) {
      double c = Math.cos(turn), s = Math.sin(turn);
      return new double[] {ox + (p[0] * c + p[2] * s) * unit, oy + p[1] * unit, oz + (-p[0] * s + p[2] * c) * unit};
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

   /** Everything drawn while this is set is made of it (statues); lights and eyes keep their glow. */
   Mat force;
   /** What to leave out, for a cutaway. */
   java.util.function.Predicate<double[]> cut;

   void raw(double[] c, double[] ax, double[] ay, double[] az, double hx, double hy, double hz, Mat m) {
      if (cut != null && cut.test(c)) return;
      if (force != null && m.glow < 1) m = force;
      Box b = new Box();
      b.cx = c[0]; b.cy = c[1]; b.cz = c[2];
      b.hx = Math.abs(hx); b.hy = Math.abs(hy); b.hz = Math.abs(hz);
      for (int i = 0; i < 3; i++) {
         b.r[i] = ax[i]; b.r[3 + i] = ay[i]; b.r[6 + i] = az[i];
         double e = Math.abs(ax[i]) * b.hx + Math.abs(ay[i]) * b.hy + Math.abs(az[i]) * b.hz;
         b.lo[i] = c[i] - e; b.hi[i] = c[i] + e;
      }
      b.m = m; b.id = boxes.size();
      boxes.add(b);
   }

   double[] dir(double x, double y, double z) {
      double c = Math.cos(turn), s = Math.sin(turn);
      return norm(v(x * c + z * s, y, -x * s + z * c));
   }

   /** A cuboid from corner to corner, in model pixels. */
   void box(double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      raw(w(v((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2)), dir(1, 0, 0), dir(0, 1, 0), dir(0, 0, 1), (x1 - x0) / 2 * unit, (y1 - y0) / 2 * unit, (z1 - z0) / 2 * unit, m);
   }

   /** A bar from a to b: w wide along the side direction, t thick. */
   void bar(double[] a, double[] b, double[] side, double wd, double t, Mat m) {
      double[] d = norm(sub(b, a)), n = norm(cross(side, d)), s = norm(cross(d, n)), c = mix(a, b, .5), l = sub(b, a);
      raw(w(c), dir(s[0], s[1], s[2]), dir(d[0], d[1], d[2]), dir(n[0], n[1], n[2]), wd / 2 * unit, Math.sqrt(dot(l, l)) / 2 * unit, t / 2 * unit, m);
   }

   void limb(double[] a, double[] b, double wd, Mat m) {
      double[] d = norm(sub(b, a));
      bar(a, b, Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), wd, wd, m);
   }

   /** A flat many-sided disc facing n. */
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

   /** A crystal: a six-sided-looking spike in steps. */
   void shard(double[] a, double[] b, double wd, Mat m) {
      double[] d = norm(sub(b, a)), s = norm(cross(Math.abs(d[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), d)), n = cross(d, s);
      double[] k = v(s[0] + n[0], s[1] + n[1], s[2] + n[2]);
      bar(a, mix(a, b, .62), s, wd, wd, m);
      bar(a, mix(a, b, .7), k, wd * .86, wd * .86, m);
      bar(mix(a, b, .5), mix(a, b, .84), s, wd * .62, wd * .62, m);
      bar(mix(a, b, .7), b, k, wd * .3, wd * .3, m);
   }

   /** A tube that sags between two places. */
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

   void light(double x, double y, double z, int hex, double power, double size) {
      Light l = new Light();
      l.x = x; l.y = y; l.z = z; l.c = rgb(hex); l.power = power; l.size = size;
      lights.add(l);
   }

   void spot(double x, double y, double z, double tx, double ty, double tz, double deg, int hex, double power, double size, boolean beam) {
      light(x, y, z, hex, power, size);
      Light l = lights.get(lights.size() - 1);
      l.dir = norm(v(tx - x, ty - y, tz - z)); l.cos = Math.cos(Math.toRadians(deg)); l.beam = beam;
   }

   static long key(int x, int y, int z) {
      return (x + 512L) << 40 | (y + 512L) << 20 | (z + 512L);
   }

   void set(int x, int y, int z, Mat m) {
      if (m == null) blocks.remove(key(x, y, z)); else blocks.put(key(x, y, z), m);
   }

   /** Part of a block, in block units. */
   void part(double x0, double y0, double z0, double x1, double y1, double z1, Mat m) {
      raw(v((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2), v(1, 0, 0), v(0, 1, 0), v(0, 0, 1), (x1 - x0) / 2, (y1 - y0) / 2, (z1 - z0) / 2, m);
   }

   void placeBlocks() {
      for (Map.Entry<Long, Mat> e : blocks.entrySet()) {
         int x = (int) (e.getKey() >> 40) - 512, y = (int) (e.getKey() >> 20 & 0xFFFFF) - 512, z = (int) (e.getKey() & 0xFFFFF) - 512;
         if (blocks.containsKey(key(x + 1, y, z)) && blocks.containsKey(key(x - 1, y, z)) && blocks.containsKey(key(x, y + 1, z)) && blocks.containsKey(key(x, y - 1, z))
            && blocks.containsKey(key(x, y, z + 1)) && blocks.containsKey(key(x, y, z - 1))) continue;
         part(x, y, z, x + 1, y + 1, z + 1, e.getValue());
      }
   }

   static double hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFFFF) / (double) 0x1000000;
   }

   // ---------------------------------------------------------------- tree
   Box[] order;
   double[] nLo, nHi;
   int[] nA, nB;
   int nodes;

   void build() {
      order = boxes.toArray(new Box[0]);
      int n = Math.max(2, order.length * 2);
      nLo = new double[n * 3]; nHi = new double[n * 3]; nA = new int[n]; nB = new int[n];
      nodes = 1;
      split(0, 0, order.length);
   }

   void split(int node, int from, int to) {
      double[] lo = {1e9, 1e9, 1e9}, hi = {-1e9, -1e9, -1e9};
      for (int i = from; i < to; i++) for (int k = 0; k < 3; k++) {
         lo[k] = Math.min(lo[k], order[i].lo[k]); hi[k] = Math.max(hi[k], order[i].hi[k]);
      }
      System.arraycopy(lo, 0, nLo, node * 3, 3); System.arraycopy(hi, 0, nHi, node * 3, 3);
      if (to - from <= 3) {
         nA[node] = from; nB[node] = -(to);
         return;
      }
      int ax = hi[0] - lo[0] > hi[1] - lo[1] ? hi[0] - lo[0] > hi[2] - lo[2] ? 0 : 2 : hi[1] - lo[1] > hi[2] - lo[2] ? 1 : 2;
      Arrays.sort(order, from, to, Comparator.comparingDouble(b -> b.lo[ax] + b.hi[ax]));
      int mid = (from + to) / 2, a = nodes, b = nodes + 1;
      nodes += 2;
      nA[node] = a; nB[node] = b;
      split(a, from, mid);
      split(b, mid, to);
   }

   static final class Hit {
      double t; Box b; double nx, ny, nz, lx, ly, lz; int face;
      final int[] stack = new int[96];
   }

   boolean trace(double px, double py, double pz, double dx, double dy, double dz, double max, boolean any, Hit h) {
      h.t = max; h.b = null;
      double ix = 1 / (dx == 0 ? 1e-12 : dx), iy = 1 / (dy == 0 ? 1e-12 : dy), iz = 1 / (dz == 0 ? 1e-12 : dz);
      int sp = 0;
      h.stack[sp++] = 0;
      while (sp > 0) {
         int n = h.stack[--sp], q = n * 3;
         double a = (nLo[q] - px) * ix, b = (nHi[q] - px) * ix, lo = Math.min(a, b), hi = Math.max(a, b);
         a = (nLo[q + 1] - py) * iy; b = (nHi[q + 1] - py) * iy; lo = Math.max(lo, Math.min(a, b)); hi = Math.min(hi, Math.max(a, b));
         a = (nLo[q + 2] - pz) * iz; b = (nHi[q + 2] - pz) * iz; lo = Math.max(lo, Math.min(a, b)); hi = Math.min(hi, Math.max(a, b));
         if (hi < Math.max(lo, 0) || lo > h.t) continue;
         if (nB[n] > 0) {
            h.stack[sp++] = nA[n]; h.stack[sp++] = nB[n];
            continue;
         }
         for (int i = nA[n]; i < -nB[n]; i++) {
            Box o = order[i];
            if (any && o.m.noShadow) continue;
            double[] r = o.r;
            double x = px - o.cx, y = py - o.cy, z = pz - o.cz;
            double lx = r[0] * x + r[1] * y + r[2] * z, ly = r[3] * x + r[4] * y + r[5] * z, lz = r[6] * x + r[7] * y + r[8] * z;
            double ex = r[0] * dx + r[1] * dy + r[2] * dz, ey = r[3] * dx + r[4] * dy + r[5] * dz, ez = r[6] * dx + r[7] * dy + r[8] * dz;
            double jx = 1 / (ex == 0 ? 1e-12 : ex), jy = 1 / (ey == 0 ? 1e-12 : ey), jz = 1 / (ez == 0 ? 1e-12 : ez);
            double tx = (-lx * jx) - Math.abs(jx) * o.hx, ty = (-ly * jy) - Math.abs(jy) * o.hy, tz = (-lz * jz) - Math.abs(jz) * o.hz;
            double ux = (-lx * jx) + Math.abs(jx) * o.hx, uy = (-ly * jy) + Math.abs(jy) * o.hy, uz = (-lz * jz) + Math.abs(jz) * o.hz;
            double in = Math.max(tx, Math.max(ty, tz)), out = Math.min(ux, Math.min(uy, uz));
            if (in > out || in < 1e-5 || in >= h.t) continue;
            h.t = in; h.b = o;
            if (any) return true;
            int f = in == tx ? 0 : in == ty ? 1 : 2;
            double s = -Math.signum(f == 0 ? ex : f == 1 ? ey : ez);
            h.face = f; h.nx = r[f * 3] * s; h.ny = r[f * 3 + 1] * s; h.nz = r[f * 3 + 2] * s;
            h.lx = lx + ex * in; h.ly = ly + ey * in; h.lz = lz + ez * in;
         }
      }
      return h.b != null;
   }

   // ---------------------------------------------------------------- surfaces
   static final class Surf {
      double r, g, b;
   }

   void paint(Hit h, Surf s) {
      Box o = h.b;
      double u, v, hu, hv;
      if (h.face == 0) { u = h.lz; v = h.ly; hu = o.hz; hv = o.hy; }
      else if (h.face == 1) { u = h.lx; v = h.lz; hu = o.hx; hv = o.hz; }
      else { u = h.lx; v = h.ly; hu = o.hx; hv = o.hy; }
      int pu = (int) Math.floor((u + hu) * 16 + 1e-6), pv = (int) Math.floor((v + hv) * 16 + 1e-6);
      double edge = Math.min(Math.min(u + hu, hu - u), Math.min(v + hv, hv - v)) * 16;
      double[][] c = o.m.cols;
      int seed = o.id * 31 + h.face;
      double n = hash(pu, pv, seed), shade = .9 + .2 * n;
      double[] k = c[(int) (hash(pu / 2, pv / 2, seed + 5) * c.length)];
      switch (o.m.style) {
         case BRICK -> {
            int row = pv / 4, col = (pu + (row & 1) * 4) / 8;
            k = c[(int) (hash(row, col, seed) * c.length)];
            if (pv % 4 == 0 || (pu + (row & 1) * 4) % 8 == 0) shade *= .55; else if (pv % 4 == 3) shade *= 1.12;
         }
         case TILE -> {
            k = c[(int) (hash(o.id, h.face, 3) * c.length)];
            if (edge < 1) shade *= .62; else if (edge < 2) shade *= 1.1;
         }
         case PLANK -> {
            k = c[(int) (hash(pv / 4, seed, 1) * c.length)];
            shade = .86 + .24 * hash(pu / 4, pv, seed);
            if (pv % 4 == 0) shade *= .6;
         }
         case METAL -> {
            shade = .94 + .1 * hash(pu, pv / 3, seed);
            if (edge < .8) shade *= 1.35; else if (hash(pu / 2, pv / 2, seed + 9) > .93) shade *= .6;
         }
         case CRYSTAL -> {
            double f = (pu + pv * .5) / 5;
            k = c[(int) (hash((int) f, seed, 2) * c.length)];
            shade = .8 + .35 * (v + hv) / (2 * hv + 1e-9);
            if (edge < .9) shade *= 1.7;
         }
         case CLOTH, STAINED -> {
            shade *= .82 + .3 * hash(pu / 2, 0, seed);
            if (edge < .7) shade *= .85;
         }
         case PANE -> {
            int a = Math.floorMod(pu + pv, 8), d = Math.floorMod(pu - pv, 8);
            k = c[(int) (hash(Math.floorDiv(pu + pv, 8), Math.floorDiv(pu - pv, 8), seed) * c.length)];
            shade = a == 0 || d == 0 || edge < 1 ? .06 : .75 + .5 * n;
         }
         case ROCK -> k = c[(int) (hash(pu / 4, pv / 3, seed) * c.length)];
         default -> shade = 1;
      }
      s.r = k[0] * shade; s.g = k[1] * shade; s.b = k[2] * shade;
      if (o.m.style == STAINED) {
         double q = blob(pu, pv, seed);
         if (q > .6) {
            double d = Math.min(1, (q - .6) * 7) * .92;
            s.r += (.075 - s.r) * d; s.g += (.006 - s.g) * d; s.b += (.008 - s.b) * d;
         }
      }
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

   // ---------------------------------------------------------------- light
   void shade(double px, double py, double pz, double dx, double dy, double dz, SplittableRandom rnd, Hit h, Hit sh, double[] out, int depth) {
      boolean hit = trace(px, py, pz, dx, dy, dz, 400, false, h);
      double far = hit ? h.t : 400, r = 0, g = 0, b = 0;
      if (!hit) {
         double[] up = heaven == null ? sky : heaven.apply(new double[] {dx, dy, dz});
         r = up[0]; g = up[1]; b = up[2];
         if (stars) {
            double glow = Math.pow(Math.max(0, -dy + .15), 2) * 1.4;
            r += .13 * glow; g += .035 * glow; b += .3 * glow;
            int a = (int) Math.floor(Math.atan2(dx, dz) * 160), e = (int) Math.floor(Math.asin(dy) * 160);
            if (hash(a, e, 77) > .994) { double q = hash(e, a, 5) * .9; r += q * .8; g += q * .7; b += q; }
         }
      } else {
         Surf s = new Surf();
         paint(h, s);
         Mat m = h.b.m;
         double hx = px + dx * h.t + h.nx * 2e-4, hy = py + dy * h.t + h.ny * 2e-4, hz = pz + dz * h.t + h.nz * 2e-4, nx = h.nx, ny = h.ny, nz = h.nz;
         if (m.style == GLOW) {
            r = s.r * m.glow; g = s.g * m.glow; b = s.b * m.glow;
         } else {
            double open = 0;
            int ao = depth == 0 ? 2 : 1;
            for (int i = 0; i < ao; i++) {
               double z = rnd.nextDouble() * 2 - 1, a = rnd.nextDouble() * Math.PI * 2, q = Math.sqrt(1 - z * z);
               double[] d = norm(v(nx + q * Math.cos(a), ny + z, nz + q * Math.sin(a)));
               if (!trace(hx, hy, hz, d[0], d[1], d[2], 2.6, true, sh)) open += 1.0 / ao;
            }
            double lr = ambient[0] * (.25 + .75 * open), lg = ambient[1] * (.25 + .75 * open), lb = ambient[2] * (.25 + .75 * open), sr = 0, sg = 0, sb = 0;
            for (Light l : lights) {
               double x = l.x + (rnd.nextDouble() - .5) * l.size - hx, y = l.y + (rnd.nextDouble() - .5) * l.size - hy, z = l.z + (rnd.nextDouble() - .5) * l.size - hz;
               double d2 = x * x + y * y + z * z, d = Math.sqrt(d2), i = l.power / (1 + d2);
               if (i < .003) continue;
               x /= d; y /= d; z /= d;
               double c = nx * x + ny * y + nz * z;
               if (c <= 0) continue;
               if (l.dir != null) {
                  double q = -(x * l.dir[0] + y * l.dir[1] + z * l.dir[2]);
                  if (q < l.cos) continue;
                  i *= Math.min(1, (q - l.cos) / (1 - l.cos) * 4);
               }
               if (trace(hx, hy, hz, x, y, z, d - .02, true, sh)) continue;
               lr += l.c[0] * i * c; lg += l.c[1] * i * c; lb += l.c[2] * i * c;
               if (m.spec > 0) {
                  double[] half = norm(v(x - dx, y - dy, z - dz));
                  double p = Math.pow(Math.max(0, nx * half[0] + ny * half[1] + nz * half[2]), 28) * m.spec * i * .9;
                  sr += l.c[0] * p; sg += l.c[1] * p; sb += l.c[2] * p;
               }
            }
            double metal = m.style == METAL ? 1 : 0;
            r = s.r * (lr + m.glow) + sr * (metal * s.r * 4 + (1 - metal) * .3); g = s.g * (lg + m.glow) + sg * (metal * s.g * 4 + (1 - metal) * .3); b = s.b * (lb + m.glow) + sb * (metal * s.b * 4 + (1 - metal) * .3);
            double f = Math.pow(1 - Math.min(1, Math.abs(dx * nx + dy * ny + dz * nz)), 3);
            if (m.style == CRYSTAL) { r += s.r * f * .35; g += s.g * f * .35; b += s.b * f * .45; }
            double mirror = m.style == TILE && ny > .9 ? gloss + f * .3 : 0;
            if (depth == 0 && mirror > .02) {
               double j = .035;
               double[] d = norm(v(dx + (rnd.nextDouble() - .5) * j, -dy, dz + (rnd.nextDouble() - .5) * j)), q = new double[3];
               shade(hx, hy, hz, d[0], d[1], d[2], rnd, h, sh, q, 1);
               r += q[0] * mirror; g += q[1] * mirror; b += q[2] * mirror;
            }
         }
      }
      double keep = Math.exp(-Math.min(far, 200) / fogDepth);
      if (hit || !stars && heaven == null) { r = r * keep + fog[0] * (1 - keep); g = g * keep + fog[1] * (1 - keep); b = b * keep + fog[2] * (1 - keep); }
      if (depth == 0) for (Light l : lights) {
         if (!l.beam) continue;
         int steps = 8;
         double end = Math.min(far, 60), step = end / steps;
         for (int i = 0; i < steps; i++) {
            double t = (i + rnd.nextDouble()) * step, x = l.x - px - dx * t, y = l.y - py - dy * t, z = l.z - pz - dz * t, d = Math.sqrt(x * x + y * y + z * z);
            double q = -(x * l.dir[0] + y * l.dir[1] + z * l.dir[2]) / d;
            if (q < l.cos) continue;
            if (trace(px + dx * t, py + dy * t, pz + dz * t, x / d, y / d, z / d, d - .02, true, sh)) continue;
            double a = l.power / (12 + d * d) * step * (l.power > 1000 ? .00028 : .0011) * Math.min(1, (q - l.cos) / (1 - l.cos) * 3);
            r += l.c[0] * a; g += l.c[1] * a; b += l.c[2] * a;
         }
      }
      out[0] = r; out[1] = g; out[2] = b;
   }

   void render(File file, int wd, int ht, int spp) throws Exception {
      long start = System.currentTimeMillis();
      placeBlocks();
      build();
      double[] f = norm(sub(look, eye)), rt = norm(cross(f, v(0, 1, 0))), up = cross(rt, f);
      double k = Math.tan(Math.toRadians(fov / 2));
      float[] img = new float[wd * ht * 3];
      int side = (int) Math.round(Math.sqrt(spp));
      IntStream.range(0, ht).parallel().forEach(y -> {
         Hit h = new Hit(), sh = new Hit();
         double[] o = new double[3];
         for (int x = 0; x < wd; x++) {
            SplittableRandom rnd = new SplittableRandom(y * 73856093L ^ x * 19349663L);
            double r = 0, g = 0, b = 0;
            for (int s = 0; s < side * side; s++) {
               double sx = ((x + (s % side + rnd.nextDouble()) / side) / wd * 2 - 1) * k * wd / ht, sy = (1 - (y + (s / side + rnd.nextDouble()) / side) / ht * 2) * k;
               double[] d = norm(v(f[0] + rt[0] * sx + up[0] * sy, f[1] + rt[1] * sx + up[1] * sy, f[2] + rt[2] * sx + up[2] * sy));
               shade(eye[0], eye[1], eye[2], d[0], d[1], d[2], rnd, h, sh, o, 0);
               r += Math.min(o[0], 12); g += Math.min(o[1], 12); b += Math.min(o[2], 12);
            }
            int i = (y * wd + x) * 3, n = side * side;
            img[i] = (float) (r / n * exposure); img[i + 1] = (float) (g / n * exposure); img[i + 2] = (float) (b / n * exposure);
         }
      });
      float[] glow = new float[img.length];
      for (int i = 0; i < img.length; i += 3) {
         float m = Math.max(img[i], Math.max(img[i + 1], img[i + 2])), q = m > .9f ? (m - .9f) / m : 0;
         for (int c = 0; c < 3; c++) glow[i + c] = Math.min(4, img[i + c] * q);
      }
      float[] small = blur(glow, wd, ht, Math.max(1, wd / 200)), big = blur(glow, wd, ht, Math.max(2, wd / 40));
      BufferedImage out = new BufferedImage(wd, ht, BufferedImage.TYPE_INT_RGB);
      for (int y = 0; y < ht; y++) for (int x = 0; x < wd; x++) {
         int i = (y * wd + x) * 3, p = 0;
         double vx = x / (double) wd - .5, vy = y / (double) ht - .5, vig = 1 - .9 * (vx * vx + vy * vy);
         for (int c = 0; c < 3; c++) {
            double q = (img[i + c] + small[i + c] * .5 + big[i + c] * .55) * vig;
            q = q * (2.51 * q + .03) / (q * (2.43 * q + .59) + .14);
            p = p << 8 | (int) (Math.pow(Math.max(0, Math.min(1, q)), 1 / 2.2) * 255);
         }
         out.setRGB(x, y, p);
      }
      ImageIO.write(out, "png", file);
      System.out.println(file.getName() + ": " + boxes.size() + " boxes, " + (System.currentTimeMillis() - start) + " ms");
   }

   static float[] blur(float[] a, int w, int h, int r) {
      for (int pass = 0; pass < 3; pass++) {
         float[] b = new float[a.length], c = new float[a.length];
         for (int y = 0; y < h; y++) for (int k = 0; k < 3; k++) {
            double s = 0;
            for (int x = -r; x < w; x++) {
               if (x + r < w) s += a[(y * w + x + r) * 3 + k];
               if (x - r - 1 >= 0) s -= a[(y * w + x - r - 1) * 3 + k];
               if (x >= 0) b[(y * w + x) * 3 + k] = (float) (s / (2 * r + 1));
            }
         }
         for (int x = 0; x < w; x++) for (int k = 0; k < 3; k++) {
            double s = 0;
            for (int y = -r; y < h; y++) {
               if (y + r < h) s += b[((y + r) * w + x) * 3 + k];
               if (y - r - 1 >= 0) s -= b[((y - r - 1) * w + x) * 3 + k];
               if (y >= 0) c[(y * w + x) * 3 + k] = (float) (s / (2 * r + 1));
            }
         }
         a = c;
      }
      return a;
   }

   // ---------------------------------------------------------------- the Head Surgeon, 3.9 blocks tall
   void surgeon() {
      box(-4.5, 0, -2, -1, 24, 1.5, COAT); box(1, 0, -2, 4.5, 24, 1.5, COAT);
      box(-5, 0, -2.5, -.6, 5, 4, LEATHER); box(.6, 0, -2.5, 5, 5, 4, LEATHER);
      for (int i = 0; i < 14; i++) {
         double a = Math.PI * 2 * i / 14 + .22, low = 3 + 7 * hash(i, 3, 1);
         if (Math.sin(a) > .75) continue; // open in front, for the apron
         double[] t = v(Math.cos(a) * 5, 29, Math.sin(a) * 3.4), b = v(Math.cos(a) * 9.5, low, Math.sin(a) * 7.5);
         bar(t, b, v(-Math.sin(a), 0, Math.cos(a)), 4.4, .9, COAT);
         bar(mix(t, b, .1), v(Math.cos(a) * 8.4, low + 7, Math.sin(a) * 6.6), v(-Math.sin(a), 0, Math.cos(a)), 3.2, 1.6, COAT);
      }
      box(-5, 26, -3, 5, 35, 3, COAT); box(-6.2, 34, -3.6, 6.2, 44, 3.6, COAT); box(-8, 42, -3.8, 8, 46, 3.4, COAT);
      box(-9.5, 43, -3, -7, 47.2, 3, LEATHER); box(7, 43, -3, 9.5, 47.2, 3, LEATHER);
      bar(v(0, 42.5, 4), v(0, 27, 4), v(1, 0, 0), 8.4, .9, APRON);
      bar(v(0, 27.5, 4), v(0, 7, 7.6), v(1, 0, 0), 10, .8, APRON);
      bar(v(-3.4, 24, 5.4), v(-4.4, 4.5, 8.2), v(1, 0, 0), 3, .6, APRON);
      bar(v(-6, 45, 4.4), v(4.6, 29, 4.9), v(1, .6, 0), 1.5, .6, LEATHER); bar(v(6, 45, 4.4), v(-4.6, 29, 4.9), v(1, -.6, 0), 1.5, .6, LEATHER);
      disc(v(0, 37, 5.2), v(0, 0, 1), 1.5, .8, 4, BRASS);
      box(-6, 26, -3.8, 6, 28.6, 5.4, LEATHER); box(-1.6, 25.6, 5, 1.6, 29, 6, BRASS);
      for (int i = 0; i < 5; i++) {
         double x = -5.4 + i * .9;
         box(x, 18 + 2 * hash(i, 1, 1), 5.8, x + .5, 26.5, 6.3, STEEL);
      }
      box(3, 22, 5.6, 4.2, 26, 6.8, VIAL); box(4.7, 22.6, 5.2, 5.8, 26, 6.3, GREEN); box(2.8, 25.6, 5.4, 6, 26.6, 7, BRASS);
      // collar, hood, brass face
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (.93 + 1.14 * i / 8);
         bar(v(Math.cos(a) * 4, 45, Math.sin(a) * 3.4 + .4), v(Math.cos(a) * 6.2, 53.5, Math.sin(a) * 5.4 + .4), v(-Math.sin(a), 0, Math.cos(a)), 3, .8, COAT);
      }
      box(-2, 44, -2, 2, 48, 2, HOOD); box(-3.6, 47.4, -3.6, 3.6, 56.6, 3.4, HOOD); box(-3, 56.4, -3, 3, 57.6, 2.4, HOOD);
      box(-3.3, 47.8, 3, 3.3, 56, 4.4, BRASS); box(-2.4, 46.6, 3, 2.4, 48.4, 4.2, OLDBRASS); box(-.5, 50, 4.2, .5, 54.6, 5.2, OLDBRASS);
      for (int i = 0; i < 4; i++) box(-2 + i * 1.1, 47.4, 4.3, -1.4 + i * 1.1, 49.4, 4.7, HOOD);
      disc(v(1.7, 52.6, 4.6), v(0, 0, 1), 1.75, 1, 4, OLDBRASS); disc(v(1.7, 52.6, 5), v(0, 0, 1), 1.15, .9, 4, AMBER);
      for (double[] e : new double[][] {{-1.3, 53.6}, {-2.4, 52.4}, {-1.2, 51.6}}) { disc(v(e[0], e[1], 4.5), v(0, 0, 1), .75, .7, 3, OLDBRASS); disc(v(e[0], e[1], 4.8), v(0, 0, 1), .42, .7, 3, AMBER); }
      ring(v(0, 56, 0), v(0, 1, 0), 4.5, .7, 1.2, 8, LEATHER, 0);
      disc(v(-1.2, 58.6, 4.2), v(-.15, -.25, 1), 2.9, .6, 5, STEEL); disc(v(-1.2, 58.6, 4.55), v(-.15, -.25, 1), .7, .5, 3, HOOD);
      // its own arms: long, bandaged, a bone saw's worth of fingers
      for (int s = -1; s <= 1; s += 2) {
         double[] sh = v(s * 8.4, 44, 0), el = v(s * 12.6, 31.5, 1), wr = s < 0 ? v(-12, 21, 9) : v(10, 23.5, 11.5);
         limb(sh, el, 3.6, COAT); limb(mix(sh, el, .75), mix(el, wr, .25), 4.2, COAT); limb(el, wr, 2.5, BANDAGE); limb(mix(el, wr, .82), mix(el, wr, .95), 3.2, LEATHER);
         double[] d = norm(sub(wr, el)), hand = v(wr[0] + d[0] * 2, wr[1] + d[1] * 2, wr[2] + d[2] * 2);
         limb(wr, hand, 2.6, HOOD);
         for (int i = 0; i < 4; i++) {
            double[] k = v(hand[0] + (i - 1.5) * .85, hand[1] - 2.6, hand[2] + 1.6 - Math.abs(i - 1.5) * .3), e = v(k[0] + (i - 1.5) * .25, k[1] - 2.6, k[2] - (s < 0 ? .4 : 1));
            limb(hand, k, .75, HOOD); limb(k, e, .6, HOOD);
         }
         if (s < 0) { limb(v(-13, 17, 9.8), v(-13.4, 20, 14.6), 1, BRASS); bar(v(-13.4, 20, 14.4), v(-14.6, 27.5, 27), v(0, 1, 0), 1.9, .35, STEEL); }
      }
      // the harness and its four arms
      box(-4.4, 31, -7, 4.4, 45.6, -3.4, OLDBRASS); disc(v(0, 41, -7.2), v(0, 0, 1), 3, 1.2, 5, BRASS); disc(v(0, 35, -7.2), v(0, 0, 1), 2.2, 1.4, 5, IRON);
      double[][][] arm = {{v(-3.5, 44, -6), v(-15, 61, -9), v(-25.5, 57, 3)}, {v(3.5, 44, -6), v(14, 63, -9), v(27, 56, 2)}, {v(-3.5, 34, -6), v(-19, 41, -11), v(-28, 30, 2)}, {v(3.5, 34, -6), v(19, 43, -11), v(28, 32, 3)}};
      for (double[][] a : arm) {
         limb(a[0], a[1], 2.1, OLDBRASS); limb(a[1], a[2], 1.7, BRASS);
         double[] o = v(0, 1.9, 0);
         limb(v(a[0][0], a[0][1] - o[1], a[0][2]), v(a[1][0], a[1][1] - o[1] - .4, a[1][2]), .8, STEEL); limb(v(a[1][0], a[1][1] + 1.6, a[1][2]), v(a[2][0], a[2][1] + 1.4, a[2][2]), .7, STEEL);
         for (int j = 0; j < 3; j++) { disc(a[j], v(.3, 0, 1), j == 2 ? 1.7 : 2.3, 3, 4, IRON); disc(a[j], v(.3, 0, 1), j == 2 ? .9 : 1.2, 3.8, 3, BRASS); }
         for (int j = 1; j < 4; j++) limb(mix(a[0], a[1], j / 4.0 - .03), mix(a[0], a[1], j / 4.0 + .03), 2.8, BRASS);
         tube(a[0], a[2], 3 - a[1][1] * .12, .6, TUBE);
      }
      // lantern
      limb(v(-25.5, 57, 3), v(-25.5, 52, 5), .7, IRON); box(-28.3, 51, 2.2, -22.7, 52.2, 7.8, BRASS); box(-27.4, 52, 3.1, -23.6, 53.4, 6.9, OLDBRASS);
      box(-27, 45.4, 3.5, -24, 51, 6.5, AMBER); box(-28.3, 44.2, 2.2, -22.7, 45.4, 7.8, BRASS);
      for (int i = 0; i < 4; i++) { double x = i < 2 ? -28 : -23.6, z = i % 2 == 0 ? 2.5 : 6.9; box(x, 45, z, x + .6, 51.4, z + .6, OLDBRASS); }
      double[] l = w(v(-25.5, 48, 5));
      light(l[0], l[1], l[2], 0xffa850, 7 * unit * 16, .25);
      // the saw
      limb(v(27, 56, 2), v(29.5, 50, 8), 1.7, IRON); disc(v(29.5, 50, 9.6), v(-.25, 0, 1), 7.2, .5, 9, STEEL); disc(v(29.5, 50, 9.8), v(-.25, 0, 1), 2.2, 1.4, 5, BRASS);
      for (int i = 0; i < 18; i++) {
         double a = Math.PI * 2 * i / 18, c = Math.cos(a), q = Math.sin(a);
         limb(v(29.5 + c * 6.9, 50 + q * 6.9, 9.6 + c * 1.7), v(29.5 + c * 8.3 - q * .7, 50 + q * 8.3 + c * .7, 9.6 + c * 2), .8, STEEL);
      }
      // the hook
      double[] last = v(-28, 30, 2);
      double[][] hook = {v(-29.5, 23, 6), v(-30, 17, 8), v(-28.5, 12.5, 10), v(-25, 10.5, 11.5), v(-21.8, 12.6, 12.2), v(-21, 17, 12.4)};
      for (int i = 0; i < hook.length; i++) { limb(last, hook[i], i == 0 ? 1.4 : 1.7 - i * .24, i == 0 ? IRON : STEEL); last = hook[i]; }
      // the needle
      limb(v(28, 32, 3), v(26.8, 27, 7), 1.6, IRON); limb(v(26.8, 27, 7), v(25.4, 20.5, 11.5), 3, VIAL); limb(v(26.9, 27.4, 6.8), v(26.5, 25.8, 7.9), 3.8, BRASS); limb(v(25.7, 21.6, 10.8), v(25.3, 20, 11.9), 3.8, BRASS);
      limb(v(25.3, 20, 11.9), v(22.9, 9, 19.6), .55, STEEL);
      l = w(v(26, 24, 9));
      light(l[0], l[1], l[2], 0xa050ff, 1.6, .2);
   }

   /** The operating theatre: a funnel of empty standings round the table, after Padua's and London's. */
   void theatre(double swing, boolean dark) {
      int R = 30;
      for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
         double d = Math.hypot(x, z);
         if (d > R + .5) continue;
         if (d < 13.5) {
            set(x, -1, z, d < 2.6 ? DTILE : Math.abs(d - 9) < .55 || Math.abs(d - 13) < .5 ? BLACK : (x + z & 1) == 0 ? PALE : DTILE);
            set(x, -2, z, ROCKM);
            continue;
         }
         int tier = (int) Math.min(5, (d - 13.5) / 2.6);
         double in = (d - 13.5) - tier * 2.6;
         double a = Math.toDegrees(Math.atan2(z, x));
         boolean stair = false;
         for (int k = 0; k < 4; k++) if (Math.abs(Math.IEEEremainder(a - 45 - 90 * k, 360)) * d < 85) stair = true;
         if (d < 29) {
            int top = 2 + tier * 2 + (stair ? (int) in - 1 : 0);
            for (int y = -1; y <= top; y++) set(x, y, z, y == top ? (stair ? DTILE : OAK) : DEEP);
            if (!stair && in < 1) {
               part(x, top + 1.9, z, x + 1, top + 2.15, z + 1, SPRUCE);
               if ((x * 7 + z * 13 & 3) == 0) part(x + .4, top + 1, z + .4, x + .6, top + 1.9, z + .6, IRON);
            }
         } else for (int y = -1; y < 25; y++) set(x, y, z, y % 6 == 5 ? BLACK : TUFF);
         if (d >= 28 && d < 29) for (int y = 13; y < 25; y++) if (Math.abs(Math.IEEEremainder(a, 22.5)) < 2.6) set(x, y, z, BLACK);
      }
      for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
         double d = Math.hypot(x, z);
         if (d > R || d < 4) continue;
         int y = 24 + (int) Math.round(9 * Math.sqrt(1 - d * d / (R * R + 1.0)));
         double a = Math.toDegrees(Math.atan2(z, x));
         boolean rib = Math.abs(Math.IEEEremainder(a, 22.5)) * d < 50;
         set(x, y, z, rib ? OAK : DEEP); set(x, y + 1, z, DEEP);
         if (rib) set(x, y - 1, z, OAK);
      }
      // candles on the rails
      for (int k = 0; k < 24; k++) {
         double a = Math.PI * 2 * k / 24 + .13, d = 13.9 + 2.6 * (k % 3) + .1, x = Math.cos(a) * d + .5, z = Math.sin(a) * d + .5, y = 4.15 + 2 * (k % 3);
         part(x - .1, y, z - .1, x + .1, y + .35, z + .1, BONE); part(x - .05, y + .38, z - .05, x + .05, y + .52, z + .05, CANDLE);
         if (z < 8 && k % 2 == 0) light(x, y + .6, z, 0xff9038, dark ? .9 : 1.5, .1);
      }
      instruments();
      lamp(swing, dark);
   }

   void instruments() {
      // the table, the drains, the trays, the screens
      at(0, 0, 0, 0, 1);
      ring(v(8, .2, 8), v(0, 1, 0), 44, 1.2, .6, 40, IRON, 0); 
      at(-4.6, 0, 1.2, 24, 1);
      box(-9, 0, -4, -6, 12, 4, IRON); box(6, 0, -4, 9, 12, 4, IRON); box(-17, 12, -8, 17, 14.5, 8, SPRUCE); box(-16, 14.5, -7, 16, 16.5, 7, APRON); box(-15, 16, -5, -8, 18.5, 5, LINEN);
      for (double x : new double[] {-5, 2, 9}) box(x, 14, -8.4, x + 1.6, 17.1, 8.4, LEATHER);
      bar(v(12, 15, 8.2), v(12, 5, 8.6), v(1, 0, 0), 9, .5, APRON);
      at(5.4, 0, .4, -30, 1);
      box(-7, 13, -5, 7, 14, 5, STEEL); box(-.8, 0, -.8, .8, 13, .8, IRON); box(-5, 0, -.8, 5, 1, .8, IRON);
      for (int i = 0; i < 6; i++) box(-6 + i * 2, 14, -3 + hash(i, 1, 2) * 2, -5.4 + i * 2, 14.5, 3 + hash(i, 2, 2), STEEL);
      box(3.5, 14, -4, 5.5, 18, -2, VIAL);
      for (int s = -1; s <= 1; s += 2) {
         at(s * 9.3, 0, -5.4, -s * 40, 1);
         box(-16, 0, -.6, -15, 38, .6, BRASS); box(15, 0, -.6, 16, 38, .6, BRASS); box(-16, 37, -.6, 16, 38, .6, BRASS);
         for (int i = 0; i < 10; i++) box(-15 + i * 3, 4 + hash(i, s, 4) * 6, -.5 + (i & 1) * .9, -12 + i * 3, 37, .1 + (i & 1) * .9, APRON);
      }
   }

   void lamp(double swing, boolean dark) {
      double lx = swing, ly = 13.2 + Math.abs(swing) * .12, lz = -.5;
      at(lx, ly, lz, 0, 1);
      double tilt = -swing * .06;
      limb(v(0, 0, 0), v(-swing * 16, 280, 0), 1.6, IRON);
      disc(v(0, 6, 0), v(tilt, 1, 0), 40, 5, 10, OLDBRASS); disc(v(0, 11, 0), v(tilt, 1, 0), 24, 6, 8, BRASS); ring(v(0, 3, 0), v(tilt, 1, 0), 40, 2, 7, 22, BRASS, 0);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 8, r = i == 8 ? 0 : 27;
         double x = Math.cos(a) * r, z = Math.sin(a) * r;
         disc(v(x, 2.6 - x * tilt, z), v(tilt, 1, 0), i == 8 ? 10 : 7.6, 2.2, 5, BRASS); disc(v(x, 1.4 - x * tilt, z), v(tilt, 1, 0), i == 8 ? 8 : 6, 1.6, 5, dark ? IRON : LAMP);
      }
      if (!dark) spot(lx, ly - .4, lz, lx * 1.55, 0, 0, 44, 0xffdca8, 420, 2.4, true);
   }

   // ---------------------------------------------------------------- the First Patient
   void crown(double y, double z, double r, Mat gem) {
      ring(v(0, y, z), v(0, 1, 0), r, .8, 1.8, 8, GOLD, 0);
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * 2 * (i + .5) / 8, x = Math.cos(a) * r, q = z + Math.sin(a) * r;
         limb(v(x, y, q), v(x * 1.12, y + (i % 2 == 0 ? 4.6 : 3), z + (q - z) * 1.12), .9, GOLD);
         if (i % 2 == 0) shard(v(x * 1.05, y + .5, z + (q - z) * 1.05), v(x * 1.35, y + 6.5, z + (q - z) * 1.35), .9, gem);
      }
   }

   void kingHead(double y, double z, boolean lit) {
      box(-3, y, z - 3, 3, y + 7.6, z + 3, SKIN); box(-2.6, y - 1, z - 1, 2.6, y + 1.2, z + 3.2, SKIN); box(-.5, y + 2.6, z + 3, .5, y + 5, z + 3.8, SKIN);
      for (int s = -1; s <= 1; s += 2) { box(s * 1.5 - .9, y + 4, z + 2.9, s * 1.5 + .9, y + 5.4, z + 3.1, HOOD); box(s * 1.5 - .4, y + 4.4, z + 3, s * 1.5 + .4, y + 5, z + 3.25, lit ? EYE : VIAL); }
      box(-3.4, y + 6.2, z - 3.4, 3.4, y + 8.2, z + 3, HAIR);
      for (int i = 0; i < 9; i++) {
         double x = -3.4 + i * .85;
         bar(v(x, y + 7, z - 3.2), v(x * 1.35, y - 9 - 4 * hash(i, 2, 2), z - 4.4), v(1, 0, 0), 1, .6, HAIR);
      }
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) bar(v(s * 3.3, y + 7, z - 2 + i * 1.6), v(s * (4 + i * .3), y - 7 + i * 2 - 3 * hash(i, s, 3), z - 1 + i * 1.8), v(0, 0, 1), 1.2, .6, HAIR);
      for (int i = 0; i < 5; i++) bar(v(-1.8 + i * .9, y + .6, z + 3), v(-1.6 + i * .8, y - 5 - 3 * hash(i, 4, 4) + Math.abs(i - 2), z + 3.6), v(1, 0, 0), .9, .6, HAIR);
   }

   /** Phase one: the king in his bed that is also his throne. */
   void bedThrone(boolean king) {
      box(-24, 0, -30, 24, 6, 34, BLACK); box(-20, 6, -28, 20, 11, 24, DTILE);
      box(-15, 11, -26, 15, 22, 14, OAK); box(-14, 22, -25, 14, 25, 13, LINEN); box(-13, 25, -24, 13, 33, -16, LINEN); box(-12, 31, -24, 12, 41, -19, LINEN);
      for (int s = -1; s <= 1; s += 2) {
         box(s * 16 - 1.6, 11, 11, s * 16 + 1.6, 78, 14.2, OAK); box(s * 16 - 1.6, 11, -28, s * 16 + 1.6, 84, -24.8, OAK); box(s * 16 - 2.4, 76, 10.2, s * 16 + 2.4, 79, 15, GOLD);
         box(s * 15 - 2, 24, -22, s * 15 + 2, 31, 6, OAK); box(s * 15 - 2.6, 30, 3, s * 15 + 2.6, 33, 8, GOLD);
         for (int i = 0; i < 6; i++) { double z = 9 - i * 6.4; bar(v(s * 16.5, 77, z), v(s * (18 + (i & 1) * 1.4), 14 + 14 * hash(i, s, 5), z + 1), v(0, 0, 1), 5, .8, ROYAL); }
      }
      box(-18, 77, -29, 18, 80, 15.4, OAK); for (int i = 0; i < 9; i++) bar(v(-16 + i * 4, 78, 15.6), v(-16 + i * 4, 70 - 3 * hash(i, 1, 6), 16), v(1, 0, 0), 4.2, .7, ROYAL);
      box(-15, 25, -29, 15, 66, -26, OAK);
      for (int i = -5; i <= 5; i++) { double a = Math.PI / 2 - i * .27, r = 46 - Math.abs(i) * 3.4 + (i & 1) * 5; shard(v(i * 1.6, 56, -28), v(Math.cos(a) * r, 58 + Math.sin(a) * r, -31), 5 - Math.abs(i) * .35, i % 2 == 0 ? AMETHYST : PALECRY); }
      if (!king) return;
      // the king himself: thin, propped up, his lap covered
      bar(v(0, 27, -12), v(0, 27, 11), v(1, 0, 0), 15, 3.5, ROYAL); bar(v(0, 27.5, 11), v(0, 10, 15.6), v(1, 0, 0), 19, 1, ROYAL); bar(v(0, 13, 15.6), v(0, 9.6, 16.4), v(1, 0, 0), 19.4, 1.3, GOLD);
      for (int s = -1; s <= 1; s += 2) limb(v(s * 3, 29, -11), v(s * 3.4, 30.5, 3), 3.6, ROYAL);
      box(-4.4, 27, -17, 4.4, 43, -12, LINEN); box(-6.4, 40, -17.4, 6.4, 44, -11.6, ROYAL); box(-7.6, 43, -18, 7.6, 45, -12, HAIR); bar(v(-4.8, 44, -11.6), v(-3, 28, -9), v(1, 0, 0), 3, .8, ROYAL); bar(v(4.8, 44, -11.6), v(3, 28, -9), v(1, 0, 0), 3, .8, ROYAL);
      box(-2, 36, -12, 2, 41, -11, PALECRY);
      kingHead(46.5, -14, false); crown(54.4, -14, 4, AMETHYST); box(-1.4, 44, -15.6, 1.4, 47, -12.6, SKIN);
      for (int s = -1; s <= 1; s += 2) { limb(v(s * 7, 42, -14.5), v(s * 12, 34, -10), 2.8, ROYAL); limb(v(s * 12, 34, -10), v(s * 14.6, 33.8, 2), 1.8, SKIN); for (int i = 0; i < 4; i++) limb(v(s * 14.6 + (i - 1.5) * .8, 33.8, 2), v(s * 14.8 + (i - 1.5) * 1.1, 32, 7), .6, SKIN); }
      for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2; j++) {
         double x = s * (27 + j * 11), z = 8 - j * 14, h = 58 + j * 10;
         box(x - .7, 0, z - .7, x + .7, h, z + .7, BRASS); box(x - 4, 0, z - .8, x + 4, 1.4, z + .8, BRASS); box(x - 4.6, h, z - .8, x + 4.6, h + 1.3, z + .8, BRASS);
         for (int q = -1; q <= 1; q += 2) {
            box(x + q * 3.4 - 1.9, h - 12, z - 1.9, x + q * 3.4 + 1.9, h - 3, z + 1.9, VIAL); box(x + q * 3.4 - 2.3, h - 3.4, z - 2.3, x + q * 3.4 + 2.3, h - 1, z + 2.3, BRASS);
            tube(v(x + q * 3.4, h - 12, z), v(s * (4 + q), 39 - q * 6 + j * 3, -11.4), 12 + 4 * q + j * 5, .8, TUBE);
         }
      }
   }

   /** Phase two: the crystal has become his armour. 4.7 blocks tall. */
   void crystalKing() {
      for (int s = -1; s <= 1; s += 2) {
         double[] hip = v(s * 4, 33, 0), kn = v(s * 6.4, 18, 4 - s * 2), ft = v(s * 7.4, 2, -s * 3);
         limb(hip, kn, 5, IRON); limb(kn, ft, 4, IRON); box(ft[0] - 2.8, 0, ft[2] - 3, ft[0] + 2.8, 3.4, ft[2] + 5, IRON);
         shard(v(kn[0], 14, kn[2] + 1), v(kn[0] + s * 1.5, 26, kn[2] + 4.5), 4.6, AMETHYST); shard(v(ft[0], 2, ft[2] + 1), v(ft[0] + s, 16, ft[2] + 3.4), 4.4, AMETHYST); shard(v(ft[0], 2, ft[2] + 3), v(ft[0], 5, ft[2] + 10), 3, PALECRY);
         shard(v(s * 5, 38, 1), v(s * 9.4, 22, 3), 4.6, AMETHYST);
      }
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.02 + .96 * i / 8), low = 1 + 9 * hash(i, 8, 1); bar(v(Math.cos(a) * 6, 36, Math.sin(a) * 4), v(Math.cos(a) * 13, low, Math.sin(a) * 14), v(-Math.sin(a), 0, Math.cos(a)), 5.6, .9, ROYAL); }
      bar(v(0, 35, 4.4), v(.6, 9, 6.4), v(1, 0, 0), 6, .8, ROYAL); bar(v(.6, 11, 6.4), v(.6, 8, 6.7), v(1, 0, 0), 6.4, 1.1, GOLD);
      box(-6, 32, -4, 6, 37, 4.4, GOLD); box(-5.4, 36, -3.6, 5.4, 45, 3.6, IRON); box(-8, 44, -4.6, 8, 56, 4.6, IRON);
      for (int s = -1; s <= 1; s += 2) {
         shard(v(s * 1.6, 38, 4), v(s * 6.6, 57, 6.4), 5.6, AMETHYST); shard(v(s * 1, 41, 5), v(s * 2.6, 52, 6.8), 2.6, PALECRY); shard(v(s * 5.4, 40, 2), v(s * 9.4, 50, 4.6), 4, AMETHYST);
         for (int i = 0; i < 6; i++) { double a = .35 + i * .27; shard(v(s * 9, 53, -1 + (i % 2) * 2), v(s * (9 + Math.cos(a) * (14 - (i & 1) * 3)), 54 + Math.sin(a) * (15 - (i & 1) * 3), -4 + i * 1.3), 4.6 - i * .25, i % 3 == 1 ? PALECRY : AMETHYST); }
      }
      box(-1.4, 45, 4.6, 1.4, 50, 5.6, CORE);
      box(-2, 55, -2, 2, 59, 2, SKIN); kingHead(58, .5, true); crown(65.8, .5, 4.1, PALECRY);
      for (int i = 0; i < 5; i++) shard(v(-3.1 + i * .25, 58 + i * 1.6, 2.4 - i), v(-5.2, 60 + i * 2.2, 3.6 - i), 1.5, AMETHYST);
      double[] sh = v(-10, 52, 0), el = v(-16.5, 41, 3), hd = v(-16, 33, 12);
      limb(sh, el, 4.4, IRON); limb(el, hd, 3.6, IRON); shard(v(-16.8, 37, 7), v(-20, 49, -2), 4.4, AMETHYST); box(-18, 31, 11, -14, 35, 15, IRON);
      sh = v(10, 52, 0); el = v(17, 42, 1); double[] h2 = v(18, 31, 8);
      limb(sh, el, 4.4, IRON); limb(el, h2, 3, SKIN); shard(v(17, 38, 3), v(21, 50, -3), 4, AMETHYST);
      for (int i = 0; i < 4; i++) shard(v(18 + (i - 1.5) * 1.1, 31, 8), v(19 + (i - 1.5) * 2.4, 22.5, 12), 1.2, PALECRY);
      // the blade that was a sceptre
      double[] g0 = v(-17, 41, 14.5), g1 = v(-14.6, 26, 11.5), tip = v(-8.5, -.5, 7);
      limb(v(-17.6, 45, 15.2), g1, 1.7, GOLD); disc(v(-17.8, 46.4, 15.5), v(0, 0, 1), 2.4, 2, 4, GOLD); disc(v(-17.8, 46.4, 15.6), v(0, 0, 1), 1.3, 2.8, 3, CORE);
      limb(v(-20, 27.6, 12), v(-9.6, 25, 11), 2, GOLD);
      bar(g1, mix(g1, tip, .8), v(1, .25, 0), 5.8, 1.6, AMETHYST); bar(g1, mix(g1, tip, .9), v(1, .25, 0), 3, 2.4, PALECRY); bar(mix(g1, tip, .7), tip, v(1, .25, 0), 2.6, 1.4, PALECRY);
      for (int s = -1; s <= 1; s++) tube(v(s * 4, 50, -4.6), v(s * 12 + 2, 1, -26 + s * 3), -6, 1, TUBE);
      double[] l = w(v(0, 48, 12));
      light(l[0], l[1], l[2], 0xb070ff, 7 * unit * 16, .3);
   }

   /** Phase three: barely a man. Nine blocks from crown to tail, eleven across the wings. */
   void risen() {
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) {
         double[] root = v(s * 6, 78 - k * 11, -7), el = v(s * (34 - k * 4), 104 - k * 32, -16 - k * 2);
         limb(root, el, 4.6 - k * .6, AMETHYST); shard(mix(root, el, .55), v(el[0] + s * 12, el[1] + 15 - k * 12, el[2] + 1), 5.6 - k * .7, PALECRY);
         for (int i = 0; i < 9; i++) {
            double t = .2 + i * .1;
            double[] a = mix(root, el, Math.min(1, t));
            double len = (20 + i * 5.2) * (1 - k * .16), ang = -1.35 + i * .13 + (1 - k) * .16;
            shard(a, v(a[0] + s * Math.cos(ang) * len, a[1] + Math.sin(ang) * len, a[2] - 3 + (i & 1) * 1.6), 5.2 - k * .7, i % 4 == 2 ? PALECRY : AMETHYST);
         }
      }
      // spine and tail, a chandelier of crystal and tubes
      for (int i = 0; i < 9; i++) box(-2.6 + i * .16, 44 - i * 5, -3 - i * .5, 2.6 - i * .16, 48 - i * 5, 1.6 - i * .5, BONE);
      for (int i = 0; i < 14; i++) { double a = Math.PI * 2 * i / 14, len = 26 + 20 * hash(i, 4, 9); shard(v(Math.cos(a) * 5.4, 47, Math.sin(a) * 4.6), v(Math.cos(a) * 9.5, 47 - len, Math.sin(a) * 8.6 - 3), 4.6, i % 3 == 0 ? PALECRY : AMETHYST); }
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1 + i / 8.0), low = 4 + 16 * hash(i, 5, 5); bar(v(Math.cos(a) * 7, 50, Math.sin(a) * 5), v(Math.cos(a) * 15, low, Math.sin(a) * 14 - 3), v(-Math.sin(a), 0, Math.cos(a)), 6, .9, ROYAL); }
      for (int i = 0; i < 6; i++) tube(v(-5 + i * 2, 46, -4), v(-26 + i * 10.4, -26 - 12 * hash(i, 3, 1), -10 + 7 * hash(i, 1, 1)), i % 2 == 0 ? 8 : -6, 1.3, TUBE);
      // the open ribs and what beats in them
      box(-6, 46, -5, 6, 51, 5, GOLD); box(-2, 50, -5, 2, 80, -1.6, BONE); box(-1.2, 72, 5, 1.2, 80, 7, BONE);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) {
         double y = 54 + i * 4.4, o = 7.6 + Math.sin(i / 5.0 * Math.PI) * 3;
         limb(v(0, y + 1, -4), v(s * o, y, -1), 1.7, BONE); limb(v(s * o, y, -1), v(s * o * .92, y - 1, 5), 1.6, BONE); limb(v(s * o * .92, y - 1, 5), v(s * 3.2, y - 2.6, 9), 1.3, BONE);
      }
      for (int i = 0; i < 7; i++) { double a = Math.PI * 2 * i / 7; shard(v(0, 65, 1), v(Math.cos(a) * 5.6, 65 + Math.sin(a) * 8, 2.4), 3, PALECRY); }
      disc(v(0, 65, 2), v(0, 0, 1), 4, 5, 5, CORE);
      box(-10, 78, -4.6, 10, 84, 4.6, IRON); box(-2, 83, -2, 2, 89, 2, SKIN); kingHead(88, 1.4, true);
      for (int i = 0; i < 6; i++) shard(v(2.6, 88 + i * 1.3, 3 - i), v(6 + (i & 1) * 2, 91 + i * 1.7, 4.6 - i), 1.7, AMETHYST);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) shard(v(s * 9, 81, 0), v(s * (17 + i * 2.4), 96 - i * 6, -2 + i * 2.4), 4.8, i % 2 == 0 ? AMETHYST : PALECRY);
      // the crown, grown too large for him and come apart
      ring(v(0, 103, -3), v(0, .25, 1), 13, 1.8, 1.6, 20, GOLD, .22);
      for (int i = 0; i < 11; i++) { double a = Math.PI * 2 * i / 11 + .2, c = Math.cos(a), q = Math.sin(a); limb(v(c * 14.6, 103 + q * 14.6, -3), v(c * (19 + 4 * (i % 2)), 103 + q * (19 + 4 * (i % 2)), -3.6), 1.5, GOLD); if (i % 2 == 0) shard(v(c * 16, 103 + q * 16, -2), v(c * 27, 103 + q * 27, -3), 2, PALECRY); }
      // four arms
      double[][] el = {v(-25, 74, 7), v(25, 77, 7), v(-20, 58, 8), v(20, 57, 8)}, hd = {v(-33, 88, 19), v(28, 66, 25), v(-18, 48, 23), v(22, 44, 21)};
      for (int i = 0; i < 4; i++) {
         double s = i % 2 == 0 ? -1 : 1;
         double[] a = v(s * 10, i < 2 ? 81 : 73, 1);
         limb(a, el[i], i < 2 ? 4.4 : 3.2, i < 2 ? IRON : SKIN); limb(el[i], hd[i], i < 2 ? 3.2 : 2.2, SKIN); shard(mix(el[i], hd[i], .3), v(el[i][0] + s * 5, el[i][1] + 8, el[i][2] - 9), 4, AMETHYST);
         for (int f = 0; f < 5; f++) { double q = (f - 2) * 1.9; double[] k = v(hd[i][0] + q, hd[i][1] + (i == 0 ? 5 : -3.4), hd[i][2] + 2.4); limb(hd[i], k, 1.3, SKIN); shard(k, v(k[0] + q * .7, k[1] + (i == 0 ? 7 : -5.6), k[2] + 3.4), 1.3, PALECRY); }
      }
      double[] l = w(v(0, 65, 14));
      light(l[0], l[1], l[2], 0xc080ff, 22, .5);
      l = w(v(0, 100, -16)); light(l[0], l[1], l[2], 0x8040ff, 24, .8);
   }

   void cluster(double x, double y, double z, double size, int seed) {
      at(x, y, z, 0, 1);
      for (int i = 0; i < 8; i++) {
         double a = hash(i, seed, 1) * 6.28, lean = hash(i, seed, 2) * .8, len = size * 16 * (.45 + .6 * hash(i, seed, 3));
         shard(v(Math.cos(a) * 3, -2, Math.sin(a) * 3), v(Math.cos(a) * lean * len, len, Math.sin(a) * lean * len), 3 + size * 2.2 * hash(i, seed, 4), i % 3 == 0 ? PALECRY : AMETHYST);
      }
      light(x, y + size * .7, z + .3, 0x9050ff, size * 1.5, .4);
   }

   /** The buried throne room that was made a ward. */
   void ward(boolean broken) {
      int W = 13, near = 24, far = -14, H = 19;
      for (int x = -W; x <= W; x++) for (int z = far; z <= near; z++) {
         boolean carpet = Math.abs(x) <= 1;
         set(x, -1, z, carpet ? null : (x + z & 1) == 0 ? DTILE : BLACK); if (carpet) part(x, -1, z, x + 1, 0, z + 1, RED);
         set(x, -2, z, ROCKM);
         double c = Math.abs(x + .0) / W;
         int y = H + (int) Math.round(7 * (1 - c * c)) - (Math.floorMod(z, 7) == 0 ? 1 : 0);
         for (int q = 0; q < 2; q++) set(x, y + q, z, Math.floorMod(z, 7) == 0 ? BLACK : DEEP);
      }
      for (int s = -1; s <= 1; s += 2) for (int z = far; z <= near; z++) for (int y = 0; y <= H + 1; y++) {
         int k = Math.floorMod(z, 7);
         boolean win = k >= 3 && k <= 5 && y >= 6 && y <= (k == 4 ? 15 : 14);
         set(s * W + (s > 0 ? 0 : 0), y, z, win ? null : y < 2 || y == 17 ? BLACK : DEEP);
         if (win) set(s * (W + 1), y, z, (y + k) % 5 == 0 ? GLASSB : (y * 3 + k) % 4 == 0 ? ROCKM : GLASS); else set(s * (W + 1), y, z, ROCKM);
         if (k == 0) for (int d = 1; d <= 2; d++) if (y < 17 || d == 1) set(s * (W - d), y, z, y == 0 || y == 1 || y == 16 ? BLACK : TUFF);
         if (k == 0 && y >= 17) set(s * (W - 2 - (y - 16)), y, z, BLACK);
      }
      for (int x = -W; x <= W; x++) for (int y = 0; y < 27; y++) {
         double top = Math.abs(x) < 7 ? 8 + 12 * Math.sqrt(1 - x * x / 49.0) : 0;
         boolean win = Math.abs(x) <= 5 && y > 8 && y < top - 1 && Math.abs(x) != 2;
         set(x, y, far, win ? ((x * 3 + y * 5 & 7) == 0 ? GLASSB : GLASS) : Math.abs(x) < 7 && y >= top - 1 && y < top + 1 ? BLACK : DEEP);
      }
      light(0, 14, far + 2, 0x7048d8, 26, 3);
      for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 5; j++) {
         double z = -8 + j * 7;
         at(s * 9.6, 0, z, s * 90, 1);
         box(-8, 0, -15, -6.4, 14, -13.4, IRON); box(6.4, 0, -15, 8, 14, -13.4, IRON); box(-8, 0, 13, -6.4, 10, 14.6, IRON); box(6.4, 0, 13, 8, 10, 14.6, IRON);
         box(-7.6, 6, -14, 7.6, 7.6, 14, IRON); box(-7.2, 7.6, -13.6, 7.2, 10.4, 13.6, LINEN); box(-5.6, 10, -13, 5.6, 12.6, -8, LINEN);
         if ((j + s) % 2 != 0) bar(v(0, 11, -4), v(0, 11, 12), v(1, 0, 0), 16, 1.2, RED); else cluster(s * 9.6, .5, z, 1.3 + .7 * hash(j, s, 1), j * 3 + s);
         if (j < 4) {
            double cz = z + 3.4, cx = s * 10.4;
            part(cx - .08, 0, cz - .08, cx + .08, 3, cz + .08, BRASS); part(cx - .5, 2.9, cz - .08, cx + .5, 3.05, cz + .08, BRASS);
            for (int q = -1; q <= 1; q++) { part(cx + q * .42 - .06, 3.05, cz - .06, cx + q * .42 + .06, 3.4, cz + .06, BONE); part(cx + q * .42 - .04, 3.42, cz - .04, cx + q * .42 + .04, 3.56, cz + .04, CANDLE); }
            light(cx - s * .1, 3.7, cz, 0xff9a48, 3.4, .3);
         }
      }
      cluster(-6.5, 0, -11, 4.4, 40); cluster(6.8, 0, -11.4, 3.8, 41);
   }

   /** What is left of it: a broken floor and pieces of the hall over nothing. */
   void remains() {
      stars = true; sky = new double[] {.004, .002, .010};
      for (int x = -22; x <= 22; x++) for (int z = -20; z <= 24; z++) {
         double d = Math.hypot(x, z * .95), a = Math.atan2(z, x), edge = 14.5 + 2.4 * Math.sin(a * 3 + 1) + 1.6 * Math.sin(a * 7) + 1.6 * hash(x / 2, z / 2, 3);
         if (d > edge) continue;
         int deep = 1 + (int) ((edge - d) * .8 + hash(x, z, 1) * 2);
         for (int y = -1; y >= -1 - deep; y--) set(x, y, z, y == -1 ? Math.abs(x) <= 1 && d < edge - 2 ? RED : (x + z & 1) == 0 ? DTILE : BLACK : ROCKM);
      }
      int[][] col = {{-12, -9, 13}, {12, -9, 9}, {-14, 1, 6}, {14, 2, 12}, {-12, 9, 3}, {12, 10, 4}};
      for (int[] c : col) for (int y = 0; y < c[2]; y++) for (int x = 0; x < 2; x++) for (int z = 0; z < 2; z++) if (y < c[2] - 1 || hash(x, z, c[0]) > .5) set(c[0] + x, y, c[1] + z, y < 2 || y > 14 ? BLACK : TUFF);
      // pieces adrift: arches with their glass, slabs of floor, a bed or two
      for (int i = 0; i < 7; i++) {
         double a = -Math.PI * (.06 + .88 * i / 6), r = 27 + 5 * hash(i, 1, 1), y = -6 + 20 * hash(i, 2, 1);
         int cx = (int) (Math.cos(a) * r), cz = (int) (Math.sin(a) * r), cy = (int) y;
         for (int x = -4; x <= 4; x++) for (int q = 0; q < 14; q++) {
            double top = 6 + 7 * Math.sqrt(1 - x * x / 20.0);
            if (q > top + 1 || hash(x / 2 + i * 9, q / 2, 4) > .84 - (Math.abs(x) == 4 ? .1 : 0) + (q < 6 ? .1 : 0)) continue;
            set(cx + x, cy + q, cz, Math.abs(x) >= 3 || q > top - 1 || q == 0 ? DEEP : hash(x, q, i) > .3 ? (x + q) % 3 == 0 ? GLASSB : GLASS : null);
         }
      }
      for (int i = 0; i < 26; i++) {
         double a = hash(i, 5, 2) * 6.28, r = 17 + 13 * hash(i, 6, 2), s = .5 + 1.8 * hash(i, 7, 2);
         double[] ax = norm(v(1, .5 * hash(i, 1, 9) - .25, .8 * hash(i, 2, 9) - .4)), az = norm(cross(ax, v(0, 1, 0))), ay = cross(az, ax);
         raw(v(Math.cos(a) * r, -9 + 24 * hash(i, 8, 2), Math.sin(a) * r - 4), ax, ay, az, s, s * (.3 + .6 * hash(i, 9, 2)), s, i % 3 == 0 ? BLACK : i % 3 == 1 ? DEEP : ROCKM);
      }
      for (double[] c : new double[][] {{-10, -11, 4.6}, {10.6, -8.6, 3.8}, {-13.5, 5, 2.6}, {14, 6, 2.4}, {3, -13, 3.2}, {-9, 11, 1.4}, {8, 12, 1.2}}) cluster(c[0], 0, c[1], c[2], (int) (c[0] * 3));
      light(0, -16, -4, 0x8a3cff, 160, 4);
   }

   /** A hunter, for size: two blocks tall, seen from behind. */
   void hunter(double x, double z, double turnDeg) {
      at(x, 0, z, turnDeg, 1);
      box(-4, 0, -2, -.2, 12, 2, IRON); box(.2, 0, -2, 4, 12, 2, IRON); box(-4, 12, -2, 4, 24, 2, COAT); box(-4, 24, -4, 4, 32, 4, HOOD); box(-4.4, 23, 2, 4.4, 24.4, 3, STEEL);
      limb(v(-6, 23, 0), v(-7, 13, -3), 3.6, COAT); limb(v(6, 23, 0), v(8, 14, -4), 3.6, COAT); bar(v(8, 14, -4.6), v(12, 22, -20), v(0, 1, 0), 2, .6, STEEL); limb(v(7, 16.2, -7), v(9, 12.6, -8), 1, GOLD);
      bar(v(0, 24, 2.6), v(0, 5, 5), v(1, 0, 0), 8.6, .8, RED);
   }

   // ---------------------------------------------------------------- the great environments (owner 2026-12-23: "go crazy")
   static final Mat FLUID = mat(GLOW, .55, 0, 0x3fd08c), FLUIDP = mat(GLOW, .6, 0, 0x8a48e0), OCULUS = mat(GLOW, 2.6, 0, 0xb8ccff), MOON = mat(CRYSTAL, 1.5, 0, 0xb48cff, 0xa57af5, 0xc6a4ff),
      STONE = mat(ROCK, 0, .1, 0x6a6a70, 0x5f5f66, 0x75757b), DARKFIG = mat(CLOTH, 0, 0, 0x0c1a14, 0x0a1511), WINDOW = mat(GLOW, 3, 0, 0xffa64a);

   /** Model units are whole blocks from here. */
   void blocksAt(double x, double y, double z, double turnDeg) {
      at(x, y, z, turnDeg, 16);
   }

   void instance(int hex, double power, double x, double y, double z) {
      light(x, y, z, hex, power, .6);
   }

   void statue(double x, double y, double z, double turnDeg, double scale, boolean king) {
      int n = lights.size();
      force = STONE;
      at(x, y, z, turnDeg, scale);
      if (king) crystalKing(); else surgeon();
      force = null;
      while (lights.size() > n) lights.remove(lights.size() - 1);
   }

   /** A specimen jar sixteen blocks tall, with something in it. */
   void jar(double x, double y, double z, double turnDeg, int seed) {
      blocksAt(x, y, z, turnDeg);
      Mat fluid = seed % 3 == 0 ? FLUIDP : FLUID;
      disc(v(0, 1, 0), v(0, 1, 0), 5.6, 2, 8, OLDBRASS); disc(v(0, 9.5, 0), v(0, 1, 0), 4.4, 15, 8, fluid); disc(v(0, 17.6, 0), v(0, 1, 0), 5.2, 1.6, 8, BRASS); disc(v(0, 19, 0), v(0, 1, 0), 3, 1.6, 6, OLDBRASS);
      for (int i = 0; i < 8; i++) { double a = Math.PI * 2 * (i + .5) / 8; limb(v(Math.cos(a) * 4.8, 1, Math.sin(a) * 4.8), v(Math.cos(a) * 4.8, 17.5, Math.sin(a) * 4.8), .45, BRASS); }
      // a shape against the glass: curled, long, not quite a man
      double s = hash(seed, 1, 1) - .5;
      box(-1 + s, 12, 4.2, 1.2 + s, 14.6, 4.75, DARKFIG); box(-.5, 6.6, 4.2, .6, 12.2, 4.7, DARKFIG);
      for (int i = 0; i < 4; i++) box(-1.7 + i * .15, 11 - i * 1.1, 4.2, 1.8 - i * .15, 11.45 - i * 1.1, 4.72, DARKFIG);
      limb(v(-1.4, 11.4, 4.45), v(-2.6, 8.4, 4.3), .5, DARKFIG); limb(v(-2.6, 8.4, 4.3), v(-1, 6, 4.5), .45, DARKFIG); limb(v(1.5, 11.4, 4.45), v(2.5, 14.4, 4.2), .5, DARKFIG); limb(v(2.5, 14.4, 4.2), v(1.6, 16.4, 4.4), .4, DARKFIG);
      limb(v(-.3, 6.8, 4.5), v(-1.7, 4.6, 4.4), .6, DARKFIG); limb(v(-1.7, 4.6, 4.4), v(-.4, 2.6, 4.5), .5, DARKFIG); limb(v(.4, 6.8, 4.5), v(1.9, 5, 4.4), .6, DARKFIG); limb(v(1.9, 5, 4.4), v(1.2, 2.8, 4.5), .5, DARKFIG);
      double[] l = w(v(0, 9, 8));
      instance(seed % 3 == 0 ? 0x8a48e0 : 0x3fd08c, 55, l[0], l[1], l[2]);
   }

   void gear(double[] c, double[] n, double r, Mat m) {
      disc(c, n, r, 1.2, 10, m); disc(c, n, r * .35, 2.6, 6, IRON); ring(c, n, r * .72, .8, 2, 18, BRASS, 0);
      n = norm(n);
      double[] u = norm(cross(v(0, 1, 0), n)), q = cross(n, u);
      int teeth = (int) (r * 2.2);
      for (int i = 0; i < teeth; i++) {
         double a = Math.PI * 2 * i / teeth, x = Math.cos(a), y = Math.sin(a);
         double[] d = v(u[0] * x + q[0] * y, u[1] * x + q[1] * y, u[2] * x + q[2] * y);
         bar(v(c[0] + d[0] * r * .97, c[1] + d[1] * r * .97, c[2] + d[2] * r * .97), v(c[0] + d[0] * (r + 1.3), c[1] + d[1] * (r + 1.3), c[2] + d[2] * (r + 1.3)), cross(n, d), 1.3, 1.1, m);
      }
   }

   static double dome(double d) {
      return 72 + 34 * Math.sqrt(Math.max(0, 1 - d * d / (59.0 * 59)));
   }

   /** The Surgeon's theatre: 128 across, 106 to the crown of the dome. */
   void grandTheatre(boolean dark) {
      int R = 65;
      for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
         double d = Math.hypot(x, z), a = Math.toDegrees(Math.atan2(z, x));
         if (d > R) continue;
         if (d < 22.5) {
            Mat m = d < 4 ? DTILE : Math.abs(d - 12) < .6 || d > 21 ? BLACK : Math.abs(d - 13.5) < .6 ? OLDBRASS : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? PALE : DTILE;
            set(x, -1, z, m); set(x, -2, z, ROCKM);
            if (d > 21.2) for (int y = -6; y < -1; y++) set(x, y, z, DEEP);
         } else if (d < 27) {
            boolean bridge = Math.min(Math.abs(x), Math.abs(z)) <= 2;
            set(x, -4, z, FLUID); if (bridge) { set(x, -1, z, DTILE); if (Math.min(Math.abs(x), Math.abs(z)) == 2) set(x, 0, z, BLACK); }
         } else if (d < 57) {
            int tier = (int) Math.min(11, (d - 27) / 2.5), top = 1 + tier * 3;
            double in = d - 27 - tier * 2.5, side = Math.abs(Math.IEEEremainder(a - 22.5, 45)) * d * Math.PI / 180, gate = Math.min(Math.abs(x), Math.abs(z));
            boolean stair = side < 2.2;
            if (gate <= 3 && d < 42) { // the four ways in, under the standings
               set(x, -1, z, DTILE);
               for (int y = 8 - (gate == 3 ? 1 : 0); y <= Math.max(top, 9); y++) set(x, y, z, y == top ? OAK : BLACK);
               if (gate == 3) for (int y = 0; y < 8; y++) if (((int) d & 3) == 0) set(x, y, z, BLACK);
               continue;
            }
            if (stair) top += (int) (in * 1.2) - 2;
            for (int y = Math.max(-5, top - 5); y <= top; y++) set(x, y, z, y == top ? stair ? PALE : OAK : (int) Math.floor(a / 3) % 4 == 0 ? SPRUCE : DEEP);
            if (gate < 5 && d < 43) for (int y = -1; y < top; y++) set(x, y, z, BLACK);
            if (!stair && in < 1) {
               part(x, top + 1.9, z, x + 1, top + 2.2, z + 1, SPRUCE);
               if ((x * 7 + z * 13 & 3) == 0) part(x + .4, top + 1, z + .4, x + .6, top + 1.9, z + .6, BRASS);
               if ((x * 31 + z * 17 & 63) == 5) { part(x + .3, top + 2.2, z + .3, x + .7, top + 2.8, z + .7, CANDLE); if ((x * 31 + z * 17 & 255) == 5) instance(0xff9a40, 14, x + .5, top + 3.4, z + .5); }
            }
         } else {
            double lat = Math.abs(Math.IEEEremainder(a, 22.5)) * d * Math.PI / 180;
            set(x, 35, z, BLACK);
            for (int y = 32; y < 35; y++) if (d < 58.5) set(x, y, z, TUFF);
            for (int y = 36; y <= 73; y++) {
               double half = y < 50 ? 8.6 : 8.6 * (1 - Math.pow((y - 50) / 15.0, 1.7));
               boolean open = y < 65 && lat < half, trim = y < 66 && lat < half + 1.2;
               if (d < 60) { if (!open) set(x, y, z, trim ? BLACK : y == 68 || y == 73 ? BLACK : lat > 10.4 ? PALE : TUFF); }
               else if (d >= 63.5) set(x, y, z, DEEP);
               else if (!open && lat > 9.6) set(x, y, z, DEEP);
            }
         }
      }
      for (int x = -60; x <= 60; x++) for (int z = -60; z <= 60; z++) {
         double d = Math.hypot(x, z);
         if (d > 59.4) continue;
         double a = Math.toDegrees(Math.atan2(z, x)), rib = Math.abs(Math.IEEEremainder(a - 11.25, 22.5)) * d * Math.PI / 180;
         int hi = (int) dome(d), lo = (int) Math.min(hi, dome(d + 1.2));
         if (d < 8) { set(x, 106, z, (Math.abs(x) % 4 == 0 || Math.abs(z) % 4 == 0) ? IRON : OCULUS); continue; }
         boolean r = rib < 1.1 || Math.abs(d - 30) < .8 || Math.abs(d - 47) < .8 || d < 10;
         for (int y = lo; y <= hi; y++) set(x, y, z, r ? OLDBRASS : DEEP);
         if (r) set(x, lo - 1, z, OLDBRASS);
      }
      for (int k = 0; k < 16; k++) {
         double a = Math.PI * 2 * k / 16, x = Math.cos(a), z = Math.sin(a), turn = Math.toDegrees(Math.atan2(-x, -z));
         if (k % 4 == 2) { statue(x * 57, 36, z * 57, turn, 8.5, false); instance(0xffc890, 420, x * 41, 44, z * 41); }
         else jar(x * 61.4, 36, z * 61.4, turn, k + 3);
         if (k % 4 != 2) { blocksAt(0, 0, 0, 0); tube(v(x * 61, 56, z * 61), v(x * 5, 60, z * 5), 9 + 3 * (k % 3), .8, TUBE); }
      }
      // the works in the dome and the arms that hang from it
      blocksAt(0, 0, 0, 0);
      gear(v(-34, 84, -33), v(34, -26, 33), 12, OLDBRASS); gear(v(-15, 92, -40), v(15, -40, 40), 8, BRASS); gear(v(36, 85, -31), v(-36, -28, 31), 11, BRASS); gear(v(18, 91, -41), v(-18, -40, 41), 7, OLDBRASS); gear(v(0, 86, -48), v(0, -26, 48), 6.4, IRON);
      double[][][] arm = {{v(-30, 92, -18), v(-40, 66, -14), v(-23, 47, -9)}, {v(30, 92, -18), v(41, 68, -15), v(24, 50, -10)}, {v(-22, 95, 22), v(-34, 72, 24), v(-25, 54, 16)}, {v(22, 95, 22), v(35, 70, 24), v(26, 52, 15)}};
      for (int i = 0; i < 4; i++) {
         double[][] q = arm[i];
         limb(q[0], q[1], 2.8, OLDBRASS); limb(q[1], q[2], 2.2, BRASS); limb(v(q[0][0], q[0][1], q[0][2] + 2.4), v(q[1][0], q[1][1], q[1][2] + 2.4), .9, STEEL); limb(v(q[1][0], q[1][1] - 2, q[1][2] + 1), v(q[2][0], q[2][1] - 1.6, q[2][2] + 1), .8, STEEL);
         for (int j = 0; j < 3; j++) { disc(q[j], v(.2, 0, 1), 3 - j * .4, 4, 6, IRON); disc(q[j], v(.2, 0, 1), 1.7 - j * .2, 5, 5, BRASS); }
         for (int j = 1; j < 5; j++) limb(mix(q[0], q[1], j / 5.0 - .02), mix(q[0], q[1], j / 5.0 + .02), 3.6, BRASS);
      }
      double[] t = arm[1][2];
      disc(v(t[0] - 2, t[1] - 5, t[2] + 2), v(-.5, .1, 1), 7, .5, 9, STEEL); disc(v(t[0] - 2, t[1] - 5, t[2] + 2.2), v(-.5, .1, 1), 2, 1.6, 5, BRASS);
      for (int i = 0; i < 20; i++) { double a = Math.PI * 2 * i / 20, c = Math.cos(a), s = Math.sin(a); limb(v(t[0] - 2 + c * 6.3, t[1] - 5 + s * 6.9, t[2] + 2 + c * 3.1), v(t[0] - 2 + c * 7.6, t[1] - 5 + s * 8.3, t[2] + 2 + c * 3.7), .7, STEEL); }
      t = arm[0][2];
      limb(t, v(t[0] + 2, t[1] - 8, t[2] + 1), 3, FLUIDP); limb(v(t[0] + .4, t[1] - 1.4, t[2] + .2), v(t[0] - .2, t[1] + .8, t[2]), 3.8, BRASS); limb(v(t[0] + 1.9, t[1] - 7.4, t[2] + 1), v(t[0] + 2.3, t[1] - 9, t[2] + 1.1), 3.8, BRASS); limb(v(t[0] + 2.2, t[1] - 9, t[2] + 1), v(t[0] + 5, t[1] - 21, t[2] + 2.6), .5, STEEL);
      for (int i = 2; i < 4; i++) { t = arm[i][2]; double s = i == 2 ? 1 : -1; double[][] h = {t, v(t[0] + s, t[1] - 6, t[2]), v(t[0] + s * 4, t[1] - 10, t[2] - 1), v(t[0] + s * 8, t[1] - 8.6, t[2] - 2), v(t[0] + s * 8.8, t[1] - 5, t[2] - 2)}; for (int j = 1; j < 5; j++) limb(h[j - 1], h[j], 1.6 - j * .25, STEEL); }
      // the lamp, fifteen across, on four chains
      double y0 = 39;
      for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + Math.PI / 2 * i; for (int j = 0; j < 22; j++) { double[] p = mix(v(Math.cos(a) * 6, y0 + 2, Math.sin(a) * 6), v(Math.cos(a) * 17, 104, Math.sin(a) * 17), j / 22.0), q = mix(v(Math.cos(a) * 6, y0 + 2, Math.sin(a) * 6), v(Math.cos(a) * 17, 104, Math.sin(a) * 17), (j + .8) / 22.0); bar(p, q, (j & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), 1.1, .4, IRON); } }
      blocksAt(0, y0, 0, 0);
      disc(v(0, .8, 0), v(0, 1, 0), 8, 1.4, 12, OLDBRASS); disc(v(0, 2.2, 0), v(0, 1, 0), 5, 1.6, 8, BRASS); ring(v(0, 0, 0), v(0, 1, 0), 8, .7, 2.2, 26, BRASS, 0);
      for (int i = 0; i < 13; i++) { double r = i == 12 ? 0 : i < 8 ? 6 : 3, a = i < 8 ? Math.PI * 2 * i / 8 : Math.PI * 2 * (i + .5) / 4; double[] c = v(Math.cos(a) * r, 0, Math.sin(a) * r); disc(c, v(0, 1, 0), i < 8 ? 1.7 : 1.3, .7, 6, BRASS); disc(v(c[0], -.3, c[2]), v(0, 1, 0), i < 8 ? 1.35 : 1, .6, 6, dark ? IRON : LAMP); }
      if (!dark) spot(0, y0 - 1, 0, 0, 0, 0, 34, 0xffdca8, 3400, 7, true);
      spot(0, 103, 0, 0, 0, 0, 38, 0xa8c0ff, 5200, 8, true);
      instruments();
      for (int k = 0; k < 8; k++) { double a = Math.PI * 2 * (k + .5) / 8; instance(0x3fd08c, 16, Math.cos(a) * 24.8, -2, Math.sin(a) * 24.8); }
      instance(0x7f90d0, 900, 0, 66, 0);
   }

   /** One of the ward's iron beds, long side along z when turned 0. */
   void bed(double x, double y, double z, double turnDeg, boolean red) {
      at(x, y, z, turnDeg, 1.15);
      for (int s = -1; s <= 1; s += 2) { box(s * 7.2 - .8, 0, -15, s * 7.2 + .8, 15, -13.4, IRON); box(s * 7.2 - .8, 0, 13, s * 7.2 + .8, 11, 14.6, IRON); }
      box(-7.6, 13, -14.8, 7.6, 14.4, -13.6, IRON); box(-7.6, 6, -14, 7.6, 7.6, 14, IRON); box(-7.2, 7.6, -13.6, 7.2, 10.4, 13.6, LINEN); box(-5.6, 10, -13, 5.6, 12.6, -8, LINEN);
      bar(v(0, 11, -4), v(0, 11, 12), v(1, 0, 0), 16, 1.2, red ? RED : LINEN); bar(v(7.8, 11, 4), v(8.6, 3, 5), v(0, 0, 1), 13, .8, red ? RED : LINEN);
   }

   /** A great growth of crystal from a place, leaning one way. */
   void burst(double x, double y, double z, double lx, double ly, double lz, double len, int n, int seed) {
      blocksAt(x, y, z, 0);
      double[] lean = norm(v(lx, ly, lz));
      for (int i = 0; i < n; i++) {
         double[] d = norm(v(lean[0] + 1.3 * (hash(i, seed, 1) - .5), lean[1] + 1.3 * (hash(i, seed, 2) - .5), lean[2] + 1.3 * (hash(i, seed, 3) - .5)));
         double l = len * (.35 + .75 * hash(i, seed, 4)), o = len * .16;
         double[] b = v((hash(i, seed, 5) - .5) * o, (hash(i, seed, 6) - .5) * o, (hash(i, seed, 7) - .5) * o);
         shard(b, v(b[0] + d[0] * l, b[1] + d[1] * l, b[2] + d[2] * l), len * (.07 + .08 * hash(i, seed, 8)), i % 3 == 0 ? PALECRY : AMETHYST);
      }
      instance(0x9050ff, len * len * .28, x + lean[0] * len * .75, y + lean[1] * len * .75, z + lean[2] * len * .75);
   }

   /** Colours of a round window, or null for its stone. */
   static Mat rose(double x, double y, double r) {
      double d = Math.hypot(x, y) / r, a = Math.atan2(y, x);
      if (d > 1) return null;
      if (d < .16) return OCULUS;
      double petal = Math.abs(Math.IEEEremainder(a, Math.PI / 6)), wide = d < .58 ? .19 : .1;
      if (d < .2 || Math.abs(d - .58) < .035 || Math.abs(d - .95) < .05) return BLACK;
      if (d < .58) return petal < wide ? GLASS : BLACK;
      double p = Math.abs(Math.IEEEremainder(a, Math.PI / 12));
      return p < .1 ? ((int) Math.floor(a / (Math.PI / 12)) & 1) == 0 ? GLASSB : GLASS : BLACK;
   }

   static int vault(double x) {
      return 46 + (int) Math.round(18 * (1 - Math.pow(Math.min(1, Math.abs(x) / 19.0), 1.8)));
   }

   /** The Patient's ward: a buried cathedral 64 wide, 110 long and 64 high, the bed-throne on a stair at its end. */
   void cathedral(boolean king) {
      int near = 44, far = -64;
      for (int z = far; z <= near; z++) {
         int k = Math.floorMod(z, 14), c = k - 7; // piers at k 0
         for (int x = -32; x <= 32; x++) {
            int ax = Math.abs(x);
            set(x, -1, z, ax <= 3 ? RED : ax == 4 ? GOLD : ax < 19 && (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? DTILE : BLACK); set(x, -2, z, ROCKM);
            if (ax <= 19) {
               int hi = vault(ax), lo = Math.min(hi, vault(ax + 1));
               double diag = Math.abs(ax / 19.0 - Math.abs(c) / 7.0);
               boolean rib = k == 0 || k == 13 || diag < .085 || ax == 0;
               for (int y = lo; y <= hi; y++) set(x, y, z, rib ? PALE : DEEP);
               if (rib) set(x, lo - 1, z, PALE);
               set(x, hi + 1, z, ROCKM);
            } else if (ax < 31) { set(x, 22 + (k == 0 ? -1 : 0), z, k == 0 ? PALE : DEEP); set(x, 23, z, ROCKM); }
            if (ax >= 31) for (int y = 0; y < 24; y++) {
               boolean win = ax == 31 && Math.abs(c) <= 3 && y >= 7 && y < 18 - Math.abs(c);
               set(x, y, z, win ? null : ax == 32 && Math.abs(c) <= 3 && y >= 7 && y < 18 - Math.abs(c) ? (y / 3 + c) % 3 == 0 ? GLASSB : GLASS : y < 2 ? BLACK : DEEP);
            }
            if (ax == 19 || ax == 20) for (int y = 0; y <= 47; y++) {
               double half = y < 12 ? 5 : 5 * (1 - Math.pow((y - 12) / 7.0, 1.7));
               boolean arch = y < 19 && Math.abs(c) <= half, gal = y >= 25 && y < 32 - (Math.floorMod(c, 4) == 2 ? 0 : 1) && Math.floorMod(c, 4) != 0 && Math.abs(c) < 6, clear = y >= 35 && y < 46 - Math.abs(c) && Math.abs(c) <= 4;
               if (arch) continue;
               if (gal) { if (ax == 20 && y < 26) set(x, y, z, OAK); continue; }
               if (clear) { if (ax == 20) set(x, y, z, c == 0 || y % 5 == 0 ? BLACK : (y / 2 + c) % 4 == 0 ? GLASSB : GLASS); continue; }
               set(x, y, z, y == 22 || y == 23 || y == 33 || y == 46 ? BLACK : y < 19 && Math.abs(c) <= half + 1.3 ? BLACK : TUFF);
            }
            if (ax >= 21 && ax <= 25 && k != 0) set(x, 24, z, OAK);
            if (ax == 25) for (int y = 24; y < 33; y++) set(x, y, z, DEEP);
         }
         if (k <= 1 || k >= 12) for (int s = -1; s <= 1; s += 2) for (int y = 0; y < 47; y++) {
            boolean shaft = k == 0 || k == 13;
            for (int x = shaft ? 16 : 17; x <= 18; x++) set(s * x, y, z, y < 3 || y > 44 || y == 22 ? BLACK : shaft && x == 16 ? PALE : TUFF);
         }
         if (k == 0) for (int s = -1; s <= 1; s += 2) for (int y = 40; y < 47; y++) for (int x = 16 - (y - 40) / 2; x < 16; x++) set(s * x, y, z, PALE);
      }
      for (int x = -32; x <= 32; x++) for (int y = 0; y < 68; y++) {
         Mat r = rose(x, y - 41, 16);
         double t = 17 + 5 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.floorMod(x + 3, 6) - 3, 2) / 9.0));
         boolean lancet = Math.abs(x) < 16 && Math.floorMod(x + 3, 6) != 0 && y > 4 && y < t;
         set(x, y, far, r != null ? r : lancet ? (y / 2 + x) % 4 == 0 ? GLASSB : GLASS : Math.hypot(x, y - 41) < 18 ? BLACK : DEEP);
      }
      instance(0x7a50e8, 800, 0, 40, far + 6);
      // the stair
      for (int i = 0; i < 14; i++) for (int x = -12 - (13 - i) / 3; x <= 12 + (13 - i) / 3; x++) for (int z = far + 1; z <= -30 - i; z++) if (z > -32 - i || z == far + 1 || Math.abs(x) >= 11) set(x, i, z, Math.abs(x) <= 3 ? RED : Math.abs(x) == 4 ? GOLD : i % 2 == 0 ? BLACK : DTILE);
      for (int x = -12; x <= 12; x++) for (int z = far + 1; z <= -43; z++) set(x, 13, z, Math.abs(x) <= 3 ? RED : Math.abs(x) == 4 ? GOLD : BLACK);
      at(0, 14, -52, 0, 1.9);
      bedThrone(king);
      instance(0xffc890, 60, 0, 21, -45);
      blocksAt(0, 14, -60, 0);
      for (int i = -8; i <= 8; i++) { double a = Math.PI / 2 - i * .19, r = 34 - Math.abs(i) * 1.1 - (i & 1) * 8; shard(v(i * 1, 0, 0), v(Math.cos(a) * r, Math.sin(a) * r, 2 + Math.abs(i) * .7), 3.4 - Math.abs(i) * .12, (i & 1) == 0 ? AMETHYST : PALECRY); }
      instance(0x9a60ff, 200, 0, 34, -48); instance(0xffd0a0, 260, -8, 16, -18); instance(0xffd0a0, 260, 8, 16, -18);
      statue(-12.4, 0, -29, 14, 5.6, true); statue(12.4, 0, -29, -14, 5.6, true);
      // beds: two rows in the nave, one in each aisle, and those hung from the vault
      for (int j = 0; j < 9; j++) for (int s = -1; s <= 1; s += 2) {
         double z = 40 - j * 7.0;
         if (z > -24) { bed(s * 11.5, 0, z, -s * 90, (j + s) % 3 == 0); if (hash(j, s, 6) > .62) burst(s * 11.5, .6, z, -s * .2, 1, 0, 3.4, 9, j * 5 + s); }
         bed(s * 28, 0, z - 2, -s * 90, j % 2 == 0);
         bed(s * 28, 0, z - 34, -s * 90, j % 3 == 0);
      }
      for (int i = 0; i < 22; i++) {
         double x = -13 + 26 * hash(i, 1, 21), z = 36 - 62 * (i + hash(i, 2, 21)) / 22, y = 13 + 22 * hash(i, 3, 21), top = vault(x), turn = 360 * hash(i, 4, 21);
         bed(x, y, z, turn, i % 3 == 0);
         double c = Math.cos(Math.toRadians(turn)), s = Math.sin(Math.toRadians(turn));
         blocksAt(0, 0, 0, 0);
         for (int q = 0; q < 4; q++) { double px = (q < 2 ? -.5 : .5), pz = (q % 2 == 0 ? -1 : 1), wx = x + px * c + pz * s, wz = z - px * s + pz * c; limb(v(wx, y + .6, wz), v(x, y + 5, z), .09, IRON); }
         limb(v(x, y + 5, z), v(x, top, z), .2, IRON);
         if (i % 3 == 1) { part(x - .35, y - 2.2, z - .35, x + .35, y - 1, z + .35, VIAL); limb(v(x, y - 1, z), v(x, y + .5, z), .1, TUBE); instance(0xa050ff, 9, x, y - 2.8, z); }
      }
      // tubes from the galleries to the bed
      blocksAt(0, 0, 0, 0);
      for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 5; i++) tube(v(s * 19, 30, -14 - i * 8), v(s * (3 + i * .5), 21 - i, -52), 9 - i * 1.5, .7, TUBE);
      // the crystal coming through
      burst(20, 14, -6, -1, .6, .2, 17, 14, 31); burst(-20, 36, -34, 1, -.3, .4, 15, 12, 32); burst(19, 40, 8, -1, -.5, 0, 14, 12, 33); burst(-20, 2, 2, 1, .9, .1, 11, 11, 34); burst(13, -1, -26, -.1, 1, .5, 9, 9, 35); burst(-13, -1, -23, .2, 1, .4, 7, 9, 36);
      for (int z = 35; z > -30; z -= 14) for (int s = -1; s <= 1; s += 2) {
         double x = s * 15;
         part(x - .12, 0, z - .12, x + .12, 5, z + .12, BRASS); part(x - 1, 4.9, z - .12, x + 1, 5.1, z + .12, BRASS);
         for (int q = -2; q <= 2; q++) { part(x + q * .45 - .08, 5.1, z - .08, x + q * .45 + .08, 5.6, z + .08, BONE); part(x + q * .45 - .06, 5.65, z - .06, x + q * .45 + .06, 5.85, z + .06, CANDLE); }
         instance(0xff9a48, 34, x - s * .6, 6.6, z);
      }
      instance(0x8890d8, 700, 0, 38, 20); instance(0x8890d8, 500, 0, 36, -16);
   }

   /** A tower of the Citadel hanging point down. */
   void hangingTower(int cx, int top, int cz, int r, int len, int spire) {
      for (int x = -r - 1; x <= r + 1; x++) for (int z = -r - 1; z <= r + 1; z++) {
         double d = Math.hypot(x, z);
         if (d <= r + .3 && d > r - 1.4) for (int y = 0; y < len; y++) {
            boolean lit = d > r - .5 && y % 9 > 4 && y % 9 < 8 && Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z, x)) / 45 * 2), 2) == 0 && hash(cx + y / 9, x, z + cz) > .35;
            set(cx + x, top - y, cz + z, lit ? WINDOW : y % 9 == 0 ? BLACK : DEEP);
         }
         for (int y = 0; y < spire; y++) { double q = (r + 1.4) * (1 - y / (double) spire); if (d <= q && d > q - 1.8) set(cx + x, top - len - y, cz + z, y == 0 ? AMETHYST : BLACK); }
      }
   }

   /** The last phase: the hall torn open over the void, with the Citadel hanging above it. */
   void unmoored() {
      stars = true; sky = new double[] {.004, .002, .010};
      for (int x = -46; x <= 46; x++) for (int z = -44; z <= 46; z++) {
         double d = Math.hypot(x, z), a = Math.atan2(z, x), edge = 34 + 3.4 * Math.sin(a * 3 + 1) + 2.4 * Math.sin(a * 7) + 2.4 * hash(Math.floorDiv(x, 3), Math.floorDiv(z, 3), 3);
         if (d > edge) continue;
         int deep = 2 + (int) ((edge - d) * .95 + hash(x, z, 1) * 4 + 5 * hash(Math.floorDiv(x, 4), Math.floorDiv(z, 4), 6));
         int ax = Math.abs(x);
         for (int y = -1; y >= -1 - deep; y--) if (y > -4 || y < 2 - deep || d > edge - 2.5) set(x, y, z, y == -1 ? Math.abs(d - 24) < .7 || Math.abs(d - 10) < .6 ? GOLD : ax <= 3 ? RED : (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? DTILE : BLACK : y > -4 ? DEEP : ROCKM);
      }
      // bays of the hall still standing on the rim
      for (int k = 0; k < 10; k++) {
         double a = Math.PI * (1.5 + (k < 5 ? .2 + k * .14 : -.2 - (k - 5) * .14)), r = 31;
         int h = 34 - 5 * (k % 5) + (int) (6 * hash(k, 2, 2));
         double c = Math.cos(a), s = Math.sin(a);
         for (int l = -7; l <= 7; l++) for (int dd = 0; dd < 3; dd++) for (int y = 0; y < h; y++) {
            boolean pier = Math.abs(l) >= 5;
            double half = y < 14 ? 5 : 5 * (1 - Math.pow((y - 14) / 9.0, 1.7));
            if (!pier && (y < 23 && Math.abs(l) < half || dd == 0) || y > h - 7 && hash(l + 20 * k, y / 2, 5) > .55) continue;
            boolean win = !pier && y > 24 && y < 32 && Math.abs(l) < 4;
            int x = (int) Math.round(c * (r + dd) - s * l), z = (int) Math.round(s * (r + dd) + c * l);
            set(x, y, z, win ? (l + y) % 4 == 0 ? GLASSB : GLASS : y < 2 || y == 23 ? BLACK : pier && Math.abs(l) == 5 ? PALE : TUFF);
            if (half < 5 && !pier) continue;
         }
      }
      // the great window, whole, adrift behind him
      for (int x = -30; x <= 30; x++) for (int y = -30; y <= 30; y++) {
         double d = Math.hypot(x, y);
         if (d > 28 + 3 * hash(Math.floorDiv(x, 3), Math.floorDiv(y, 3), 8) || Math.abs(x - y * .35 - 5) < .8 + hash(y / 2, 1, 1)) continue;
         Mat m = rose(x, y, 25);
         for (int q = 0; q < 2; q++) { int dx = x - y * .35 > 5 ? 3 : 0; if (m == null || q == 0) set(x + dx, y + 36 - dx, -62 - q + dx, m != null ? m : d > 27 ? TUFF : BLACK); }
      }
      // the light he came out of
      blocksAt(0, 30, -190, 0);
      for (int i = 0; i < 220; i++) { double y = 1 - 2 * (i + .5) / 220, q = Math.sqrt(1 - y * y), a = i * 2.39996; shard(v(0, 0, 0), v(q * Math.cos(a) * 62, y * 62, q * Math.sin(a) * 62), 22, MOON); }
      for (int i = 0; i < 70; i++) { double a = Math.PI * 2 * i / 70, r = 78 + 14 * hash(i, 1, 31), s = 1.5 + 4 * hash(i, 2, 31); double[] ax = norm(v(1, hash(i, 3, 31) - .5, hash(i, 4, 31) - .5)), az = norm(cross(ax, v(0, 1, 0))); raw(w(v(Math.cos(a) * r, Math.sin(a) * r * .34 + Math.cos(a) * 18, Math.sin(a) * 30)), ax, cross(az, ax), az, s, s * .7, s, i % 3 == 0 ? DEEP : ROCKM); }
      // the Citadel overhead, upside down
      int T = 128;
      for (int x = -58; x <= 58; x++) for (int z = -92; z <= 4; z++) {
         double d = Math.hypot(x / 1.15, z + 44), e = 48 + 5 * hash(Math.floorDiv(x, 5), Math.floorDiv(z, 5), 12);
         if (d < e) for (int y = 0; y < 3 + (e - d) * .5; y++) if (y < 2 || y > (e - d) * .5) set(x, T + y, z, y == 0 ? DTILE : ROCKM);
      }
      hangingTower(0, T, -46, 11, 34, 34); hangingTower(-17, T, -40, 6, 26, 22); hangingTower(17, T, -40, 6, 28, 22); hangingTower(-12, T, -62, 6, 30, 24); hangingTower(13, T, -62, 5, 24, 20); hangingTower(-32, T, -50, 5, 20, 18); hangingTower(33, T, -52, 6, 17, 20);
      hangingTower(-27, T, -24, 5, 16, 16); hangingTower(27, T, -22, 5, 14, 16); hangingTower(-44, T, -38, 4, 11, 13); hangingTower(45, T, -36, 4, 12, 13); hangingTower(-6, T, -20, 4, 13, 14); hangingTower(9, T, -16, 3, 10, 12);
      for (int s = -1; s <= 1; s += 2) for (int x = 6; x < 32; x++) for (int z = -52; z < -32; z++) for (int y = 0; y < 12; y++) if (x == 31 || z == -52 || z == -33 || y == 11) set(s * x, T - y, z, y % 6 > 1 && y % 6 < 5 && x % 4 == 1 && z == -33 && hash(x * s, y / 6, 3) > .3 ? WINDOW : y == 11 ? BLACK : DEEP);
      for (int i = 0; i < 9; i++) instance(0xff9a48, 60, -36 + i * 9, T - 16 - 14 * hash(i, 1, 41), -26 + 6 * hash(i, 2, 41));
      // chains, tubes and pieces between them
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 9; i++) { double a = Math.PI * (1.08 + .84 * i / 8); tube(v(Math.cos(a) * 30, 2, Math.sin(a) * 30), v(Math.cos(a) * 22, T - 8, -42 + Math.sin(a) * 18), (i % 2 == 0 ? 9 : -9), 1, i % 3 == 0 ? IRON : TUBE); }
      for (int i = 0; i < 110; i++) {
         double a = hash(i, 5, 52) * 6.283, r = 42 + 46 * hash(i, 6, 52), s = .6 + 3.2 * Math.pow(hash(i, 7, 52), 2);
         double[] ax = norm(v(1, .9 * hash(i, 1, 59) - .45, 1.2 * hash(i, 2, 59) - .6)), az = norm(cross(ax, v(0, 1, 0)));
         raw(v(Math.cos(a) * r, -40 + 130 * hash(i, 8, 52), Math.sin(a) * r - 12), ax, cross(az, ax), az, s, s * (.4 + .9 * hash(i, 9, 52)), s, i % 4 == 0 ? BLACK : i % 4 == 1 ? DEEP : i % 4 == 2 ? TUFF : ROCKM);
      }
      for (int i = 0; i < 12; i++) bed(-34 + 68 * hash(i, 1, 61), 12 + 46 * hash(i, 2, 61), -46 + 22 * hash(i, 3, 61), 360 * hash(i, 4, 61), i % 2 == 0);
      burst(-27, -1, -14, .1, 1, .2, 13, 13, 71); burst(28, -1, -10, -.1, 1, .2, 11, 12, 72); burst(-30, -1, 12, 0, 1, 0, 6, 10, 73); burst(31, -1, 14, 0, 1, 0, 7, 10, 74); burst(-14, -1, -29, 0, 1, .1, 9, 11, 75); burst(16, -1, -28, 0, 1, .1, 10, 11, 76);
      burst(0, -26, 0, 0, -1, 0, 34, 24, 77); burst(-16, -16, 8, -.3, -1, .1, 20, 14, 78); burst(17, -16, 4, .3, -1, .1, 20, 14, 79);
      instance(0x9a60ff, 9000, 0, 34, -95); instance(0xa890e8, 5200, -40, 76, 30); instance(0xa890e8, 4200, 46, 74, 24); instance(0x8a3cff, 2600, 0, -40, 20); instance(0xb8a8f0, 2200, -30, 48, 42);
   }

   // ---------------------------------------------------------------- the lift (step one of the descent, 2026-12-23)
   static final Mat LINE = mat(GLOW, 1.7, 0, 0xa964ff), DOOR = mat(GLOW, .8, 0, 0xffa24a);

   static double octagon(double x, double z) {
      double a = Math.abs(x), b = Math.abs(z);
      return Math.max(Math.max(a, b), (a + b) * .7071);
   }

   /** The floor dial: twenty studs round a tilted face, lit as deep as the world has gone. In model pixels, facing +z. */
   void dial(int cleared, int chosen) {
      box(-7, 0, -5, 7, 2, 5, IRON); box(-5, 2, -3.6, 5, 4, 3.6, OLDBRASS); box(-2.6, 4, -2.4, 2.6, 13, 2.4, IRON); box(-4, 12, -3.4, 4, 15, 3.4, OLDBRASS);
      double[] n = norm(v(0, .62, .78)), c = v(0, 21, 0), u = v(1, 0, 0), q = cross(n, u);
      disc(c, n, 11.5, 2, 10, OLDBRASS); disc(v(c[0] + n[0], c[1] + n[1] * .7, c[2] + n[2] * .7), n, 9.8, 1.6, 10, IRON); ring(v(0, c[1] + n[1] * 1.2, n[2] * 1.2), n, 11.2, 1.1, 1.8, 26, BRASS, 0);
      for (int i = 1; i <= 20; i++) {
         double a = Math.toRadians(-130 + 260.0 * (i - 1) / 19), s = Math.sin(a) * 8.4, t = Math.cos(a) * 8.4, h = 1.9;
         double[] p = v(u[0] * s + q[0] * t + n[0] * h, c[1] + u[1] * s + q[1] * t + n[1] * h, u[2] * s + q[2] * t + n[2] * h);
         boolean boss = i % 10 == 0;
         disc(p, n, boss ? 1.35 : .75, boss ? 1.4 : 1, 4, i <= cleared ? CANDLE : i == cleared + 1 ? CORE : boss ? AMETHYST : OLDBRASS);
      }
      double a = Math.toRadians(-130 + 260.0 * (chosen - 1) / 19), s = Math.sin(a), t = Math.cos(a);
      double[] o = v(n[0] * 2.6, c[1] + n[1] * 2.6, n[2] * 2.6), tip = v(o[0] + (u[0] * s + q[0] * t) * 7, o[1] + (u[1] * s + q[1] * t) * 7, o[2] + (u[2] * s + q[2] * t) * 7);
      bar(o, tip, cross(n, sub(tip, o)), 1.1, .5, STEEL); disc(o, n, 1.9, 1.4, 5, BRASS); disc(v(o[0], o[1] + n[1] * .6, o[2] + n[2] * .6), n, 1, 1, 4, CORE);
      double[] w = w(v(0, 27, 8));
      light(w[0], w[1], w[2], 0xc890ff, 1.6, .2);
   }

   /** The car: a round cage nine across, open to the south, on four chains. Units are blocks; the floor's top is at y. */
   void car(double y, double chain, int cleared, int chosen, boolean gate) {
      blocksAt(0, y, 0, 0);
      disc(v(0, -.35, 0), v(0, 1, 0), 4.7, .6, 12, OLDBRASS); disc(v(0, -.06, 0), v(0, 1, 0), 4.2, .1, 12, SPRUCE); ring(v(0, .02, 0), v(0, 1, 0), 3, .1, .25, 24, BRASS, 0); ring(v(0, -.2, 0), v(0, 1, 0), 4.6, .3, .9, 24, BRASS, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * (i + .5) / 12, x = Math.cos(a) * 4.4, z = Math.sin(a) * 4.4;
         limb(v(x, 0, z), v(x, 5, z), .22, BRASS); disc(v(x, .3, z), v(0, 1, 0), .24, .5, 4, IRON); disc(v(x, 4.8, z), v(0, 1, 0), .24, .4, 4, IRON);
         double[] last = v(x, 5, z);
         for (int j = 1; j <= 5; j++) { double t = j / 5.0 * Math.PI / 2, r = 4.4 * Math.cos(t); double[] p = v(Math.cos(a) * r, 5 + 2.6 * Math.sin(t), Math.sin(a) * r); limb(last, p, .2, OLDBRASS); last = p; }
         double b = Math.PI * 2 * (i + 1.5) / 12;
         boolean front = i == 2;
         double[] p = v(x, 1.15, z), q = v(Math.cos(b) * 4.4, 1.15, Math.sin(b) * 4.4);
         if (!front) { limb(p, q, .16, BRASS); limb(v(p[0], .55, p[2]), v(q[0], .55, q[2]), .1, OLDBRASS); for (int j = 1; j < 5; j++) { double[] m = mix(p, q, j / 5.0); limb(v(m[0], 0, m[2]), m, .08, OLDBRASS); } }
         else if (gate) for (int j = 0; j < 8; j++) { double[] m = mix(p, q, j / 8.0), k = mix(p, q, (j + 1) / 8.0); limb(v(m[0], 0, m[2]), v(k[0], 3.4, k[2]), .07, BRASS); limb(v(k[0], 0, k[2]), v(m[0], 3.4, m[2]), .07, BRASS); }
      }
      ring(v(0, 5, 0), v(0, 1, 0), 4.4, .3, .4, 24, BRASS, 0); disc(v(0, 7.7, 0), v(0, 1, 0), .9, .7, 6, IRON);
      limb(v(0, 7.5, 0), v(0, 5.4, 0), .1, IRON); box(-.36, 4.5, -.36, .36, 5.3, .36, AMBER); box(-.48, 5.3, -.48, .48, 5.45, .48, BRASS); box(-.48, 4.36, -.48, .48, 4.5, .48, BRASS);
      for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + Math.PI / 2 * i, x = Math.cos(a) * 1.7, z = Math.sin(a) * 1.7; for (int j = 0; j < chain; j++) bar(v(x, 7 + j, z), v(x, 7.8 + j, z), (j & 1) == 0 ? v(1, 0, 0) : v(0, 0, 1), .32, .1, IRON); }
      light(0, y + 4.2, 0, 0xffb060, 26, .3);
      at(0, y, -2.7, 0, 1.15);
      dial(cleared, chosen);
   }

   /** The shaft from y down: stone at the top, crystal and light further on, an arch at each floor. */
   void shaft(int from, int to, double r, int first, int cleared, int every) {
      int n = (int) r + 3;
      for (int y = from; y > to; y--) {
         int at = Math.floorMod(from - y, every);
         double deep = (from - y) / (double) (from - to);
         for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
            double d = Math.hypot(x, z);
            if (d < r || d > r + 1.9) continue;
            boolean arch = z < 0 && Math.abs(x) <= 2 && at >= 3 && at <= 8 - (Math.abs(x) == 2 ? 1 : 0);
            int floor = first + (from - y) / every;
            if (arch) { set(x, y, z, null); if (d > r + .9) set(x, y, z - 1, floor <= cleared ? DOOR : ROCKM); if (d <= r + .9 && Math.abs(x) <= 2) for (int q = 0; q < 2; q++) part(x + .2 + q * .5, y, z + .1, x + .3 + q * .5, y + 1, z + .2, IRON); continue; }
            boolean trim = z < 0 && Math.abs(x) <= 3 && at >= 2 && at <= 9;
            set(x, y, z, at == 0 ? OLDBRASS : trim ? PALE : hash(x, y, z) < deep * .22 ? AMETHYST : at == 1 || at == every - 1 ? BLACK : deep > .6 && hash(x / 2, y / 2, z / 2) < deep * .6 ? ROCKM : DEEP);
         }
         if (at == 5) { int floor = first + (from - y) / every; if (floor <= cleared) instance(0xffa64a, 16, 0, y, -r + 1.4); }
      }
      for (int i = 0; i < 4; i++) { double a = Math.PI / 4 + Math.PI / 2 * i, x = Math.cos(a) * (r - .3), z = Math.sin(a) * (r - .3); part(x - .15, to, z - .15, x + .15, from, z + .15, IRON); }
   }

   /** The basement: the lift's machine room, once the ward's admissions hall. 45 across, 24 high. */
   void basement(int cleared, boolean carHere) {
      int R = 26;
      for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) {
         double o = octagon(x, z), d = Math.hypot(x, z);
         if (o > 25) continue;
         if (o < 22) {
            boolean bridge = Math.abs(x) <= 1 && z > 0;
            if (d >= 7 || bridge && d > 4.8) set(x, -1, z, d < 8.2 ? BLACK : Math.abs(d - 11) < .6 ? OLDBRASS : bridge ? RED : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? PALE : DTILE);
            if (d >= 7) set(x, -2, z, ROCKM);
            int y = 15 + (int) Math.round(8 * Math.sqrt(Math.max(0, 1 - o * o / 500)));
            double a = Math.toDegrees(Math.atan2(z, x));
            boolean rib = Math.abs(Math.IEEEremainder(a - 22.5, 45)) * d < 62;
            if (d > 5) { set(x, y, z, rib ? PALE : DEEP); set(x, y + 1, z, ROCKM); if (rib) set(x, y - 1, z, PALE); }
         } else for (int y = -2; y < 19; y++) {
            double a = Math.toDegrees(Math.atan2(z, x)), lat = Math.abs(Math.IEEEremainder(a, 45)) * d * Math.PI / 180;
            boolean niche = lat < 5 && y < 7 + 3 * Math.sqrt(Math.max(0, 1 - lat * lat / 25));
            if (niche && o < 23.6) { set(x, y, z, y < 0 ? BLACK : null); continue; }
            set(x, y, z, y == 0 || y == 12 ? BLACK : niche ? TUFF : lat > 7.6 ? PALE : lat < 6.2 && y < 8 + 3.6 * Math.sqrt(Math.max(0, 1 - lat * lat / 39)) ? BLACK : DEEP);
         }
      }
      shaft(-3, -60, 7, 1, cleared, 14);
      instance(0x9050ff, 900, 0, -44, 0);
      // the rail round the shaft
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 28; i++) { double a = Math.PI * 2 * i / 28 + Math.PI / 2 + Math.PI / 28; if (i == 0 || i == 27) { continue; } double b = a + Math.PI * 2 / 28; limb(v(Math.cos(a) * 7.7, 1.2, Math.sin(a) * 7.7), v(Math.cos(b) * 7.7, 1.2, Math.sin(b) * 7.7), .16, BRASS); limb(v(Math.cos(a) * 7.7, 0, Math.sin(a) * 7.7), v(Math.cos(a) * 7.7, 1.3, Math.sin(a) * 7.7), .18, OLDBRASS); }
      // the great indicator on the north wall: twenty marks and a hand
      double[] c = v(0, 11.2, -21.6);
      disc(v(0, 11.2, -22), v(0, 0, 1), 6.6, .5, 12, OLDBRASS); disc(v(0, 11.2, -21.8), v(0, 0, 1), 5.9, .5, 12, BLACK); ring(c, v(0, 0, 1), 6.4, .4, .9, 32, BRASS, 0); ring(c, v(0, 0, 1), 3.6, .2, .4, 24, BRASS, 0);
      for (int i = 1; i <= 20; i++) { double a = Math.toRadians(-130 + 260.0 * (i - 1) / 19); disc(v(Math.sin(a) * 5, 11.2 + Math.cos(a) * 5, -21.4), v(0, 0, 1), i % 10 == 0 ? .75 : .36, .5, 5, i <= cleared ? CANDLE : i == cleared + 1 ? CORE : i % 10 == 0 ? AMETHYST : OLDBRASS); }
      double h = Math.toRadians(-130);
      bar(v(0, 11.2, -21.2), v(Math.sin(h) * 4.2, 11.2 + Math.cos(h) * 4.2, -21.2), v(0, 0, 1), .2, .5, STEEL); disc(v(0, 11.2, -21.1), v(0, 0, 1), .9, .5, 6, BRASS);
      instance(0xffb868, 40, 0, 9, -17);
      // the winding gear overhead
      gear(v(-3.4, 18, -1.5), v(1, 0, 0), 4.6, OLDBRASS); gear(v(3.4, 18, -1.5), v(1, 0, 0), 4.6, OLDBRASS); limb(v(-9, 18, -1.5), v(9, 18, -1.5), .9, IRON); gear(v(8.4, 17, 2), v(1, 0, 0), 2.8, BRASS); gear(v(-8.4, 17, 2), v(1, 0, 0), 2.8, BRASS);
      if (carHere) car(0, 11, cleared, 1, false);
      // what is left of admissions: benches, a desk, trolleys, screens
      for (int s = -1; s <= 1; s += 2) {
         for (int j = 0; j < 3; j++) { at(s * 14, 0, 11 - j * 3.4, s * -90, 1); box(-26, 7, -4, 26, 9, 4, SPRUCE); box(-26, 9, -5, 26, 20, -3.6, SPRUCE); box(-24, 0, -4, -22, 8, 4, IRON); box(22, 0, -4, 24, 8, 4, IRON); }
         bed(s * 17, 0, -4, s * 70, s > 0); bed(s * 15.4, 0, -9, s * 48, false);
         for (int j = 0; j < 2; j++) { double x = s * (9.6 + j * 8), z = j == 0 ? 15.5 : -12; part(x - .12, 0, z - .12, x + .12, 4, z + .12, BRASS); part(x - .8, 3.9, z - .12, x + .8, 4.1, z + .12, BRASS); for (int q = -1; q <= 1; q++) { part(x + q * .7 - .1, 4.1, z - .1, x + q * .7 + .1, 4.6, z + .1, BONE); part(x + q * .7 - .06, 4.64, z - .06, x + q * .7 + .06, 4.84, z + .06, CANDLE); } instance(0xff9a48, 34, x, 5.4, z); }
      }
      at(-10.5, 0, -15, 24, 1.2);
      box(-22, 0, -7, 22, 15, 7, OAK); box(-24, 15, -9, 24, 17, 9, SPRUCE); box(-9, 17, -5, 9, 18.6, 6, BONE); box(-.4, 18, -5, .4, 19, 6, RED); box(14, 17, -2, 18, 26, 2, AMBER); box(13, 26, -3, 19, 27.4, 3, BRASS);
      cluster(9.6, 0, -13.6, 2.6, 81); cluster(6.6, -3, 3, 2.2, 82); cluster(-6.2, -4, -4, 2.6, 83); cluster(5, -9, -5.6, 3, 84);
   }

   /** The grand hall's floor round the hidden stone, once the last of the six has fallen. */
   void wakingHall(int lit) {
      int R = 27, sz = 0;
      for (int x = -R; x <= R; x++) for (int z = -R; z <= R + 4; z++) {
         double o = octagon(x, z + 4), d = Math.hypot(x, z);
         if (o > R) continue;
         if (o > R - 1.6) { for (int y = 0; y < 26; y++) { boolean win = Math.abs(x) % 9 < 4 && Math.abs(x) % 9 > 0 && z < -18 && y > 6 && y < 20; set(x, y, z, win ? GLASS : y < 2 || y == 22 ? BLACK : DEEP); if (win) set(x, y, z - 1, ROCKM); } continue; }
         if (d > 2.6) set(x, -1, z, (int) o % 6 == 5 ? PALE : ((int) o / 2 + Math.abs(x) / 3) % 2 == 0 ? DTILE : BLACK);
         set(x, -5, z, ROCKM); set(x, 26, z, Math.abs(x) % 9 == 0 || Math.floorMod(z, 9) == 0 ? OAK : DEEP);
         if (d <= 3.4 && d > 2.4) for (int y = -5; y < -1; y++) set(x, y, z, BLACK);
      }
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 4; k++) for (int y = 0; y < 26; y++) for (int q = 0; q < 9; q++) { int x = s * 14 + q % 3 - 1, z = -18 + k * 9 + q / 3; if (q != 4) set(x, y, z, y < 2 || y > 23 ? BLACK : PALE); }
      // the six channels: one is lit for each boss that falls
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI / 6 + Math.PI / 3 * i, b = a + .26, c = Math.cos(a), s = Math.sin(a);
         Mat m = i < lit ? LINE : IRON;
         double[] p = v(c * 3, .03, s * 3), q = v(c * 5.6, .03, s * 5.6), r = v(Math.cos(b) * 7.4, .03, Math.sin(b) * 7.4), e = v(Math.cos(b) * 10, .03, Math.sin(b) * 10);
         bar(p, q, v(0, 1, 0), .08, .2, m); bar(q, r, v(0, 1, 0), .08, .2, m); bar(r, e, v(0, 1, 0), .08, .2, m);
         ring(v(Math.cos(b) * 10.9, .03, Math.sin(b) * 10.9), v(0, 1, 0), .9, .16, .08, 12, m, 0); disc(v(Math.cos(b) * 10.9, .03, Math.sin(b) * 10.9), v(0, 1, 0), .34, .08, 5, m);
         if (i < lit) { instance(0xb070ff, 7, r[0], .8, r[2]); instance(0xb070ff, 5, e[0], .8, e[2]); }
      }
      ring(v(0, .03, 0), v(0, 1, 0), 2.9, .22, .08, 30, lit >= 6 ? LINE : IRON, 0);
      disc(v(0, lit >= 6 ? -.7 : -.35, 0), v(0, 1, 0), 2.5, .7, 10, OLDBRASS); disc(v(0, lit >= 6 ? -.32 : .02, 0), v(0, 1, 0), 2.2, .08, 10, BLACK); disc(v(0, lit >= 6 ? -.27 : .05, 0), v(0, 1, 0), .8, .08, 6, lit >= 6 ? LINE : IRON);
      if (lit >= 6) { spot(0, -7, 0, 0, 10, 0, 21, 0xb888ff, 520, 1.4, true); instance(0xb070ff, 40, 0, 1.6, 0); }
      for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) { double x = s * 11.4, z = -13 + k * 9; part(x - .12, 0, z - .12, x + .12, 4, z + .12, BRASS); part(x - .8, 3.9, z - .12, x + .8, 4.1, z + .12, BRASS); for (int q = -1; q <= 1; q++) { part(x + q * .7 - .1, 4.1, z - .1, x + q * .7 + .1, 4.6, z + .1, BONE); part(x + q * .7 - .06, 4.64, z - .06, x + q * .7 + .06, 4.84, z + .06, CANDLE); } instance(0xff9a48, 22, x - s * .5, 5.4, z); }
   }

   /** The vault under the grand hall as it is built (KeepVault), with its middle sunk: two of the twelve stones wake for each boss. */
   void wakingVault(int lit) {
      Mat sea = mat(TILE, 0, .25, 0x33594f, 0x2c4d45, 0x3a655a), brick = mat(BRICK, 0, .15, 0x5a8f84, 0x4f8177, 0x659c90), old = mat(ROCK, 0, .1, 0x4a4a50, 0x424247, 0x525258);
      Mat verd = mat(METAL, 0, .4, 0x4f9a83, 0x458a75), cold = mat(GLOW, .5, 0, 0x8fd0c8), RUNE = mat(GLOW, .95, 0, 0x9a58f0), bulb = mat(METAL, 0, .5, 0x55705f, 0x4b6455);
      for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) {
         double d = Math.hypot(x, z), turn = Math.atan2(z, x) / (Math.PI / 6), off = Math.abs(turn - Math.round(turn));
         if (d > 13) continue;
         if (d > 4.6) { set(x, -1, z, d < 7.4 ? d > 6.6 ? bulb : sea : Math.abs(d - 8.2) < .5 ? BLACK : old); set(x, -2, z, ROCKM); }
         else { for (int y = -4; y < -1; y++) if (d > 3.7) set(x, y, z, BLACK); if (d <= 3.7) set(x, -3, z, sea); }
         for (int h = 0; h <= 11; h++) {
            double wall = h <= 3 ? 10.6 : 10.6 - Math.pow((h - 3) / 6.0, 1.8) * 8.0;
            if (d > wall || h >= 10) set(x, h, z, h >= 1 && h <= 2 && off > .36 && d <= wall + 1.1 ? cold : h == 4 ? verd : h == 0 ? BLACK : hash(x, h, z) < .14 ? brick : sea);
         }
      }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI / 6 * i, c = Math.cos(a), s = Math.sin(a); boolean on = i / 2 < lit; Mat m = on ? RUNE : IRON;
         limb(v(c * 9.1, 0, s * 9.1), v(c * 8.2, 7, s * 8.2), 1.35, old);
         limb(v(c * 7.85, 1.2, s * 7.85), v(c * 7.3, 5.4, s * 7.3), .12, m); for (int q = 0; q < 3; q++) { double y = 2.1 + q * 1.15, k = 8.33 - y * .125 - .38, w = q == 1 ? .42 : .26; limb(v(c * k - s * w, y - .3, s * k + c * w), v(c * k, y, s * k), .13, m); limb(v(c * k + s * w, y - .3, s * k - c * w), v(c * k, y, s * k), .13, m); }
         bar(v(c * 4.7, .03, s * 4.7), v(c * 7.9, .03, s * 7.9), v(0, 1, 0), .08, .14, m);
         if (on) instance(0xb070ff, 7, c * 6.7, 2.6, s * 6.7);
      }
      ring(v(0, .03, 0), v(0, 1, 0), 4.6, .16, .1, 40, lit >= 6 ? RUNE : IRON, 0);
      disc(v(0, -1.7, 0), v(0, 1, 0), .9, .1, 8, LINE);
      for (int i = 0; i < 6; i++) { double a = Math.PI / 3 * i; bar(v(Math.cos(a) * 1.2, -1.75, Math.sin(a) * 1.2), v(Math.cos(a) * 3.5, -1.75, Math.sin(a) * 3.5), v(0, 1, 0), .08, .2, LINE); }
      spot(0, -5, 0, 0, 10, 0, 24, 0xb888ff, 260, 1.4, true); instance(0xb070ff, 26, 0, .4, 0);
      for (int s = -1; s <= 1; s += 2) { part(s * 7.6 - .45, 0, -.45, s * 7.6 + .45, .85, .45, OAK); part(s * 7.6 - .47, .5, -.47, s * 7.6 + .47, .6, .47, GOLD); }
   }

   /** The beast floor as the floor menu shows it: a sunken jungle, a stream, a giant's ribs over it. */
   void jungle() {
      Mat moss = mat(ROCK, 0, 0, 0x4d6b2c, 0x435f27, 0x587834), leaf = mat(ROCK, 0, 0, 0x2f5a22, 0x274d1d, 0x3a6a2a), water = mat(TILE, .05, 1, 0x1f4a55, 0x1f4a55), log = mat(PLANK, 0, 0, 0x4a3826, 0x3f2f20);
      for (int x = -34; x <= 34; x++) for (int z = -44; z <= 14; z++) {
         double s = x - 5 * Math.sin(z / 9.0);
         int y = Math.abs(s) < 3 ? -2 : (int) Math.round(Math.min(7, Math.max(-1, (Math.abs(s) - 4) * .22 + 1.6 * Math.sin(x / 5.0) * Math.cos(z / 6.0))));
         for (int q = y - 2; q <= y; q++) set(x, q, z, Math.abs(s) < 3 ? water : moss);
         if (z == -44 || Math.abs(x) == 34) for (int q = y; q < 28; q++) set(x, q, z, hash(x, q / 3, z) > .5 ? leaf : ROCKM);
      }
      for (int i = 0; i < 17; i++) {
         int x = (int) (8 + 24 * hash(i, 1, 90)) * (i % 2 == 0 ? 1 : -1), z = (int) (4 - 44 * hash(i, 2, 90)), h = 11 + (int) (9 * hash(i, 3, 90));
         for (int y = 0; y < h; y++) for (int q = 0; q < 4; q++) set(x + q % 2, y, z + q / 2, log);
         for (int a = -5; a <= 5; a++) for (int b = -3; b <= 3; b++) for (int c = -5; c <= 5; c++) if (a * a + b * b * 3 + c * c < 27 * (.7 + .5 * hash(x + a, b, z + c))) set(x + a, h + b, z + c, leaf);
      }
      blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 6; i++) for (int s = -1; s <= 1; s += 2) { double z = -8 - i * 3.6, c = 5 * Math.sin(z / 9); double[] last = v(c + s * 6.5, 0, z); for (int j = 1; j <= 6; j++) { double t = j / 6.0; double[] p = v(c + s * 6.5 * Math.cos(t * 1.5) * (1 + .25 * Math.sin(t * 3)), 9 * Math.sin(t * 1.57), z - t); limb(last, p, .9 - t * .3, BONE); last = p; } }
      light(20, 60, 10, 0xffe2a8, 5200, 5);
   }

   // ---------------------------------------------------------------- pictures
   interface Setup {
      void go(BossConcept c);
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]);
      dir.mkdirs();
      double scale = Double.parseDouble(args[1]);
      int spp = Integer.parseInt(args[2]);
      Map<String, int[]> size = new LinkedHashMap<>();
      Map<String, Setup> scenes = new LinkedHashMap<>();
      size.put("surgeon-arena", new int[] {1600, 960});
      scenes.put("surgeon-arena", c -> {
         c.theatre(2.2, false); c.at(.8, 0, -1.6, -6, 1.25); c.surgeon(); c.hunter(-2.2, 5.4, 14);
         c.eye = v(-4.4, 4.3, 12.2); c.look = v(.7, 5.9, -3); c.fov = 64; c.light(0, 17, 4, 0x8088b8, 260, 3); c.light(-3, 5, 7, 0xffd8a8, 16, 1); c.ambient = v(.1, .095, .12); c.exposure = 1.25;
      });
      size.put("surgeon-front", new int[] {800, 960});
      scenes.put("surgeon-front", c -> {
         c.theatre(0, false); c.at(0, 0, 2, 0, 1); c.surgeon(); c.eye = v(.6, 2.3, 9.4); c.look = v(0, 2.15, 2); c.fov = 42; c.light(-4, 4.5, 8.5, 0xffe0c0, 13, 1); c.light(5, 3, 7, 0x7088d0, 7, 1); c.ambient = v(.07, .07, .09);
      });
      size.put("surgeon-back", new int[] {800, 960});
      scenes.put("surgeon-back", c -> {
         c.theatre(0, false); c.at(0, 0, 2, 152, 1); c.surgeon(); c.eye = v(.6, 2.8, 9.4); c.look = v(0, 2.15, 2); c.fov = 37; c.light(-4, 5, 8.5, 0xffe0c0, 14, 1); c.light(5, 3, 7, 0x7088d0, 8, 1); c.ambient = v(.07, .07, .09);
      });
      size.put("surgeon-dark", new int[] {800, 960});
      scenes.put("surgeon-dark", c -> {
         c.theatre(-3, true); c.at(.3, 0, 2, 14, 1); c.surgeon(); c.eye = v(.6, 1.3, 8.6); c.look = v(-.1, 2.35, 2); c.fov = 40; c.light(4, 7, -5, 0x5068c0, 60, 1); c.light(-5, 3, 6, 0x4a58a0, 5, 1); c.ambient = v(.022, .024, .04); c.exposure = 1.15;
      });
      size.put("patient-arena", new int[] {1600, 960});
      scenes.put("patient-arena", c -> {
         c.remains(); c.at(0, 2.2, -5, 0, 1.45); c.risen(); c.hunter(-1.4, 6.8, 6);
         c.eye = v(-3.6, 3.2, 14.6); c.look = v(.1, 7.2, -5); c.fov = 60; c.light(-9, 10, 13, 0xb8b0e0, 150, 2); c.ambient = v(.1, .08, .16); c.fog = v(.012, .006, .03); c.fogDepth = 90;
      });
      size.put("patient-1", new int[] {800, 960});
      scenes.put("patient-1", c -> {
         c.ward(false); c.at(0, 0, -7, 0, 1); c.bedThrone(true); c.eye = v(1.5, 3.5, .6); c.look = v(0, 2.95, -7); c.fov = 47; c.light(-1.5, 4, -2, 0xffd0a0, 26, 1); c.light(3, 4, -1, 0xb090ff, 9, 1); c.light(.2, 4.3, -6.6, 0xffc890, 1.6, .3); c.ambient = v(.05, .045, .07);
      });
      size.put("patient-ward", new int[] {1600, 700});
      scenes.put("patient-ward", c -> {
         c.ward(false); c.at(0, 0, -9.5, 0, 1); c.bedThrone(true); c.hunter(-1.2, 9.5, 6); c.eye = v(-2.6, 3.4, 17); c.look = v(.6, 5.4, -9); c.fov = 52; c.light(0, 14, 5, 0x9098d0, 170, 3); c.light(-1.5, 4, -4.5, 0xffd0a0, 22, 1); c.light(.2, 4.3, -9.1, 0xffc890, 1.6, .3); c.ambient = v(.05, .045, .075);
      });
      size.put("patient-2", new int[] {800, 960});
      scenes.put("patient-2", c -> {
         c.ward(false); c.at(0, 0, -7, 0, 1); c.bedThrone(false); c.at(0, 0, 1.5, -10, 1); c.crystalKing(); c.eye = v(-.8, 1.9, 9.8); c.look = v(0, 2.55, 1.5); c.fov = 40; c.light(-4, 5.5, 8, 0xffd8b0, 22, 1); c.light(5, 4, 5, 0x9080ff, 12, 1); c.ambient = v(.05, .045, .07);
      });
      size.put("patient-3", new int[] {800, 960});
      scenes.put("patient-3", c -> {
         c.remains(); c.at(0, 2.4, -3, 12, 1); c.risen(); c.eye = v(1, 4.6, 12); c.look = v(0, 6.4, -3); c.fov = 47; c.light(-6, 9, 8, 0xc8b8e8, 60, 1); c.ambient = v(.07, .05, .11); c.fog = v(.012, .006, .03); c.fogDepth = 90;
      });
      size.put("theatre-gate", new int[] {1600, 1000});
      scenes.put("theatre-gate", c -> {
         c.grandTheatre(false); c.at(.6, 0, -2, 0, 1.6); c.surgeon(); c.hunter(-2.2, 10, 10);
         c.eye = v(-4.2, 2.6, 16.5); c.look = v(1.4, 17, -14); c.fov = 84; c.light(-6, 9, 13, 0xffe0c0, 70, 2); c.ambient = v(.1, .1, .125); c.fog = v(.022, .024, .03); c.fogDepth = 190; c.exposure = 1.15;
      });
      size.put("theatre-high", new int[] {1600, 1000});
      scenes.put("theatre-high", c -> {
         c.grandTheatre(false); c.at(0, 0, -4, 24, 1.6); c.surgeon(); c.hunter(-3, 12, 8);
         c.eye = v(-31, 35, 39); c.look = v(4, 30, -14); c.fov = 78; c.ambient = v(.1, .1, .125); c.fog = v(.022, .024, .03); c.fogDepth = 210; c.exposure = 1.15;
      });
      size.put("theatre-cut", new int[] {1600, 1200});
      scenes.put("theatre-cut", c -> {
         c.cut = p -> p[2] > 6; c.grandTheatre(false); c.at(0, 0, 0, 0, 1.6); c.surgeon(); c.hunter(-6, 4, 60);
         c.eye = v(-20, 66, 178); c.look = v(0, 51, 0); c.fov = 40; c.light(0, 90, 150, 0xb0b4d0, 42000, 6); c.ambient = v(.17, .17, .2); c.exposure = 1.25; c.fogDepth = 2000;
      });
      size.put("ward-door", new int[] {1600, 1000});
      scenes.put("ward-door", c -> {
         c.cathedral(true); c.hunter(-1.4, 31, 4);
         c.eye = v(-5, 4.2, 41); c.look = v(1.4, 21, -30); c.fov = 74; c.ambient = v(.05, .046, .075); c.fog = v(.016, .012, .034); c.fogDepth = 170; c.exposure = 1.2;
      });
      size.put("ward-gallery", new int[] {1600, 1000});
      scenes.put("ward-gallery", c -> {
         c.cathedral(true); c.eye = v(-13.6, 30, 24); c.look = v(4, 19, -34); c.fov = 72; c.ambient = v(.05, .046, .075); c.fog = v(.016, .012, .034); c.fogDepth = 170; c.exposure = 1.25;
      });
      size.put("ward-cut", new int[] {1600, 900});
      scenes.put("ward-cut", c -> {
         c.cut = p -> p[0] > 5; c.cathedral(true); c.hunter(1, 30, 90);
         c.eye = v(150, 48, 4); c.look = v(0, 31.5, -10); c.fov = 28; c.light(130, 60, 0, 0xb0b0d0, 34000, 6); c.ambient = v(.17, .16, .21); c.exposure = 1.25; c.fogDepth = 2000;
      });
      size.put("void-floor", new int[] {1600, 1000});
      scenes.put("void-floor", c -> {
         c.unmoored(); c.at(0, 5, -12, 0, 3.3); c.risen(); c.hunter(-2.4, 17, 6);
         c.eye = v(-5, 3.4, 26); c.look = v(.6, 25, -20); c.fov = 86; c.ambient = v(.09, .07, .15); c.fog = v(.02, .008, .05); c.fogDepth = 420; c.exposure = 1.1;
      });
      size.put("void-far", new int[] {1600, 1000});
      scenes.put("void-far", c -> {
         c.unmoored(); c.at(0, 5, -6, -24, 3.3); c.risen(); c.hunter(-2, 20, 6);
         c.eye = v(-70, 46, 118); c.look = v(2, 53, -24); c.fov = 64; c.ambient = v(.09, .07, .15); c.fog = v(.02, .008, .05); c.fogDepth = 460; c.exposure = 1.2;
      });
      size.put("lift-hall", new int[] {1600, 900});
      scenes.put("lift-hall", c -> {
         c.wakingHall(6); c.light(0, 20, 6, 0x9890d0, 260, 3); c.hunter(-3.4, 6.4, 24); c.eye = v(-7.5, 5.4, 14.5); c.look = v(.6, 1.6, -2); c.fov = 58; c.ambient = v(.05, .046, .07); c.fog = v(.012, .01, .02); c.fogDepth = 90; c.exposure = 1.3;
      });
      size.put("lift-vault", new int[] {1600, 900});
      scenes.put("lift-vault", c -> {
         c.wakingVault(6); c.hunter(1.6, 5.6, -10); c.light(0, 8, 3, 0x88c8c0, 34, 2); c.eye = v(-2.3, 5.2, 8.9); c.look = v(.5, 1.9, -3); c.fov = 78; c.ambient = v(.035, .05, .055); c.fog = v(.01, .014, .018); c.fogDepth = 60; c.exposure = 1.3;
      });
      size.put("lift-basement", new int[] {1600, 1000});
      scenes.put("lift-basement", c -> {
         c.basement(4, true); c.hunter(-.6, 12.4, 4); c.eye = v(-13.2, 8.2, 15.6); c.look = v(1.6, 6.4, -5); c.fov = 74; c.light(-9, 9, 14, 0xffd8b0, 130, 2); c.light(8, 13, 8, 0xa8a0e0, 90, 2); c.ambient = v(.12, .11, .14); c.fog = v(.014, .01, .022); c.fogDepth = 110; c.exposure = 1.35;
      });
      size.put("lift-dial", new int[] {800, 800});
      scenes.put("lift-dial", c -> {
         c.basement(4, true); c.eye = v(1.1, 2.5, .3); c.look = v(0, 1.45, -2.7); c.fov = 46; c.light(1.5, 3.4, .5, 0xffd8a8, 2.5, .5); c.ambient = v(.09, .08, .11); c.exposure = 1.3;
      });
      size.put("lift-ride", new int[] {1600, 1000});
      scenes.put("lift-ride", c -> {
         c.shaft(40, -72, 9, 1, 6, 14); c.car(0, 40, 6, 7, true); c.hunter(1.6, 1.4, 20); c.hunter(-2.2, .4, -30);
         c.light(0, -56, 0, 0x9050ff, 2600, 2); c.light(6, 12, 6, 0xffc890, 50, 1); c.eye = v(2.2, 10.6, 7.6); c.look = v(-.4, -6, -3.4); c.fov = 80; c.ambient = v(.075, .065, .1); c.fog = v(.03, .012, .07); c.fogDepth = 90; c.exposure = 1.3;
      });
      size.put("lift-cut", new int[] {900, 1300});
      scenes.put("lift-cut", c -> {
         c.cut = p -> p[2] > 1.5 && Math.hypot(p[0], p[2]) > 5 || p[2] > 5; c.basement(4, true); c.eye = v(-10, 6, 112); c.look = v(0, -16.5, 0); c.fov = 45; c.light(0, 20, 90, 0xb0b0d0, 9000, 5); c.ambient = v(.15, .14, .18); c.exposure = 1.25; c.fogDepth = 2000;
      });
      size.put("menu-floor", new int[] {1400, 370});
      scenes.put("menu-floor", c -> {
         c.jungle(); c.eye = v(1, 4.6, 11); c.look = v(-1, 4.4, -10); c.fov = 40; c.ambient = v(.16, .2, .15); c.fog = v(.12, .17, .11); c.fogDepth = 60;
      });
      for (Map.Entry<String, Setup> e : scenes.entrySet()) {
         if (args.length > 3 && !Arrays.asList(args).subList(3, args.length).contains(e.getKey())) continue;
         BossConcept c = new BossConcept();
         e.getValue().go(c);
         int[] s = size.get(e.getKey());
         c.render(new File(dir, e.getKey() + ".png"), (int) (s[0] * scale), (int) (s[1] * scale), spp);
      }
   }
}
