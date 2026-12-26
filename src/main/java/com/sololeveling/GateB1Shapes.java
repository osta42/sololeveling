package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

import com.sololeveling.GateB1Place.Hall;
import com.sololeveling.GateB1Place.Skin;
import com.sololeveling.Sculpt.Mat;
import java.util.List;

/** What is carved in the Amber Court: the comb of its walls, its larders and lids, the amber at its end. Its people are in {@link GateB1Bodies}. */
final class GateB1Shapes {
   static final Mat WAX = mat(Sculpt.CLOTH, .03, .3, 0xb0741c, 0x9c6416, 0xc48628), WAXD = mat(Sculpt.CLOTH, 0, .2, 0x6a4012, 0x5a350e, 0x7c4c18),
      HONEY = mat(Sculpt.CRYSTAL, .28, 1, 0xffa818, 0xf09410, 0xffbc38), HONEYL = mat(Sculpt.GLOW, 1.5, 0, 0xff9c20, 0xf08a14), CHITIN = mat(Sculpt.METAL, 0, .9, 0x1e1712, 0x17110d, 0x2a2018),
      GILT = mat(Sculpt.METAL, .05, .9, 0xd8962a, 0xc48420, 0xeaac42), WING = mat(Sculpt.CRYSTAL, .3, 1, 0xffdc98, 0xf4cc80, 0xffe8b8);
   static final Mat INK = mat(Sculpt.CLOTH, 0, 0, 0x1a100a, 0x140c07, 0x221509), CREAM = mat(Sculpt.CLOTH, .04, .2, 0xe8d2a0, 0xdcc48e, 0xf2dfb4), TALLOW = mat(Sculpt.CRYSTAL, .06, .4, 0xe6cf9a, 0xd8be86, 0xf0dcb0),
      FLAME = mat(Sculpt.GLOW, 4, 0, 0xffd070), WHITEHOT = mat(Sculpt.GLOW, 6, 0, 0xfff4e0), REDSEAL = mat(Sculpt.GLOW, 2.4, 0, 0xff3818), HOTIRON = mat(Sculpt.GLOW, 3, 0, 0xff5a20),
      FROST = mat(Sculpt.CRYSTAL, .3, 1, 0xd6e8f6, 0xc2dbef, 0xe8f3fb), DAY = mat(Sculpt.GLOW, 2, 0, 0xe6f0ff), PALEHONEY = mat(Sculpt.CRYSTAL, .2, .4, 0xe8d6a8, 0xdcc894, 0xf2e4c0), CRACK = mat(Sculpt.GLOW, 5, 0, 0xfff0c0),
      BRASSY = mat(Sculpt.METAL, 0, .8, 0xa87a34, 0x98702f, 0xba8b40), DULL = mat(Sculpt.CLOTH, 0, .1, 0x5e4a30, 0x524028, 0x6b5538), SPARK = mat(Sculpt.GLOW, 4, 0, 0xffcf70);

   private GateB1Shapes() {
   }

   static final List<String> NAMES = List.of("hall", "comb", "comblet", "piece", "larder", "seventh", "young", "lid", "film", "waxwall", "caps", "crooked", "tap", "opencell", "lake", "pale", "kept", "swarm", "day",
      "queen", "usher", "cupbearer", "chandler", "sealer");

   static void carve(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "comb" -> comb(s, 41, 6.4);
         case "comblet" -> comb(s, 27, 5.0);
         case "piece" -> piece(s);
         case "larder" -> larder(s);
         case "seventh" -> seventh(s);
         case "young" -> young(s);
         case "lid" -> lid(s);
         case "film" -> film(s);
         case "waxwall" -> waxwall(s);
         case "caps" -> caps(s);
         case "crooked" -> crooked(s);
         case "tap" -> tap(s);
         case "opencell" -> opencell(s);
         case "lake" -> lake(s, HONEY, false);
         case "pale" -> lake(s, PALEHONEY, true);
         case "kept" -> kept(s);
         case "swarm" -> swarm(s);
         case "day" -> day(s);
         default -> GateB1Bodies.carve(name, s);
      }
   }

   // ---------------------------------------------------------------- tools

   private static double[] add(double[] a, double[] b, double t) {
      return v(a[0] + b[0] * t, a[1] + b[1] * t, a[2] + b[2] * t);
   }

   /** A six-sided plate with corners along {@code u}. */
   static void plate(SculptProps s, double[] c, double[] n, double[] u, double r, double thick, Mat m) {
      n = norm(n);
      u = norm(u);
      double[] q = cross(n, u);
      double f = r * 0.8660254;
      for (int i = 0; i < 3; i++) {
         double a = Math.PI / 6 + Math.PI / 3 * i, co = Math.cos(a), si = Math.sin(a);
         double[] d = v(u[0] * co + q[0] * si, u[1] * co + q[1] * si, u[2] * co + q[2] * si);
         s.bar(add(c, d, -f), add(c, d, f), cross(n, d), r, thick * (1 + i * 0.02), m);
      }
   }

   /** The rim of a six-sided figure, corners along {@code u}: edges {@code from} to {@code to}. */
   static void rim(SculptProps s, double[] c, double[] n, double[] u, double r, double deep, double thick, int from, int to, Mat m) {
      n = norm(n);
      u = norm(u);
      double[] q = cross(n, u);
      for (int i = from; i < to; i++) {
         double a = Math.PI / 3 * i, b = a + Math.PI / 3;
         double[] p = add(add(c, u, r * Math.cos(a)), q, r * Math.sin(a)), e = add(add(c, u, r * Math.cos(b)), q, r * Math.sin(b));
         s.bar(p, e, n, deep, thick, m);
      }
   }

   /** The mark of the house: a six-sided seal under a crown of three points, on a plate that looks along {@code n}. */
   static void seal(SculptProps s, double[] c, double[] n, double[] u, double r, double thick, Mat m) {
      n = norm(n);
      u = norm(u);
      double[] q = cross(n, u);
      rim(s, c, n, u, r * 0.6, thick, r * 0.16, 0, 6, m);
      for (int k = -1; k <= 1; k++) {
         double[] a = add(add(c, u, k * r * 0.3), q, r * 0.5), b = add(add(c, u, k * r * 0.46), q, r * (k == 0 ? 0.98 : 0.84));
         s.bar(a, b, n, thick, r * 0.14, m);
      }
   }

   /** A turned body round an upright line: pairs of radius and height. */
   static void lathe(SculptProps s, double cx, double cz, double[][] p, int parts, double thick, Mat m) {
      for (int i = 0; i + 1 < p.length; i++) {
         for (int k = 0; k < parts; k++) {
            double a = Math.PI * 2 * k / parts, c = Math.cos(a), z = Math.sin(a), r = Math.max(p[i][0], p[i + 1][0]);
            s.bar(v(cx + c * p[i][0], p[i][1], cz + z * p[i][0]), v(cx + c * p[i + 1][0], p[i + 1][1], cz + z * p[i + 1][0]), v(-z, 0, c), 2 * Math.PI * r / parts * 1.04, thick, m);
         }
      }
   }

   // ---------------------------------------------------------------- the walls

   /** Every rim and every cell's face, and what is fixed to the walls. Bones that begin with a0 or a1 belong to one arrangement alone. */
   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      GateB1Place[] both = {GateB1Place.of(0), GateB1Place.of(1)};
      List<Skin> first = both[0].skins(), second = both[1].skins();
      for (int k = 0; k < 3; k++) {
         wall(s, first.get(k), k, both, 2);
      }
      for (int k = 3; k < first.size(); k++) {
         wall(s, first.get(k), k, both, 0);
      }
      for (int k = 3; k < second.size(); k++) {
         wall(s, second.get(k), k, both, 1);
      }
      ropes(s);
      for (int a = 0; a < 2; a++) {
         vats(s, both[a], a);
      }
      cradles(s, both[0].nursery);
      arch(s);
   }

   private static boolean shown(GateB1Place place, Skin skin, double u, double v) {
      return place.hollow(skin.at(u, v, 1.4)) && !place.hollow(skin.at(u, v, -1.0));
   }

   private static void wall(SculptProps s, Skin skin, int k, GateB1Place[] both, int only) {
      double r = skin.cell, du = 1.5 * r, dv = Math.sqrt(3) * r;
      int i0 = skin.round > 0 ? 0 : (int)Math.floor(skin.from / du), i1 = skin.round > 0 ? skin.round - 1 : (int)Math.ceil(skin.to / du);
      boolean dim = skin instanceof GateB1Place.HallSkin h && h.hall.kind() == GateB1Place.SEALED, soft = skin instanceof GateB1Place.HallSkin h2 && h2.hall.kind() == GateB1Place.NURSERY;
      for (int i = i0; i <= i1; i++) {
         double off = (i & 1) * 0.5;
         for (int j = (int)Math.floor(skin.low / dv) - 1; j <= (int)Math.ceil(skin.high / dv) + 1; j++) {
            double u = i * du, w = (j + off) * dv;
            for (int e = -1; e < 3; e++) {
               double a = Math.PI / 3 * e, b = a + Math.PI / 3, u0 = u, w0 = w, u1 = u, w1 = w;
               if (e >= 0) {
                  u0 = u + r * Math.cos(a);
                  w0 = w + r * Math.sin(a);
                  u1 = u + r * Math.cos(b);
                  w1 = w + r * Math.sin(b);
               }
               double mu = (u0 + u1) / 2, mw = (w0 + w1) / 2;
               if (Math.min(w0, w1) < skin.low - 0.4 || Math.max(w0, w1) > skin.high + 0.4 || skin.round == 0 && (Math.min(u0, u1) < skin.from || Math.max(u0, u1) > skin.to)) {
                  continue;
               }
               boolean in0 = only != 1 && shown(both[0], skin, mu, mw), in1 = only != 0 && shown(both[1], skin, mu, mw);
               if (!in0 && !in1) {
                  continue;
               }
               String own = only == 0 || !in1 ? "a0" : only == 1 || !in0 ? "a1" : "w";
               s.bone(own + "_" + k + "_" + (int)Math.floor(u / 12) + "_" + (int)Math.floor((w - skin.low) / 12), "root", null);
               double lift = k == 0 ? 0.5 : k > 2 ? 0.4 : 0.0;
               double[] here = skin.at(mu, mw, 0.7 + lift), out = skin.at(mu, mw, 1.7 + lift), n = norm(sub(out, here));
               if (e < 0) {
                  int kind = skin.kind(skin.round > 0 ? Math.floorMod(i, skin.round) : i, j);
                  if (kind != 4) {
                     Mat fill = dim ? kind == 3 ? WAXD : kind == 2 ? DULL : INK : soft ? kind == 3 ? HONEYL : kind == 2 ? CREAM : kind == 1 ? TALLOW : WAX : kind == 3 ? HONEYL : kind == 2 ? HONEY : kind == 1 ? WAX : WAXD;
                     plate(s, here, n, sub(skin.at(u + 0.4, w, 0.7 + lift), here), r * 0.93, 0.3, fill);
                  }
               } else {
                  s.bar(skin.at(u0, w0, 0.9 + lift), skin.at(u1, w1, 0.9 + lift), n, 0.9 + lift, r * 0.17, dim ? hash(i, j, 1) > 0.5 ? DULL : WAXD : hash(i, j, 1) > 0.3 ? WAX : WAXD);
               }
            }
         }
      }
   }

   /** Honey falling in ropes from the roof to the lake, with thicker beads that creep down. */
   private static void ropes(SculptProps s) {
      for (int i = 0; i < GateB1Place.ROPES.length; i++) {
         double[] rope = GateB1Place.ROPES[i];
         double x = rope[0], z = rope[1], t = rope[2], top = i < 5 ? 53 : 41.5;
         s.bone("rope" + i, "root", v(x, top, z));
         double[] last = v(x, top, z);
         for (int k = 1; k <= 7; k++) {
            double[] p = v(x + 0.35 * Math.sin(k * 1.7 + i), top - (top + 8) * k / 7, z + 0.35 * Math.cos(k * 2.1 + i));
            s.limb(last, p, t * (1.25 - 0.35 * Math.sin(Math.PI * k / 7.0)), HONEY);
            s.bar(last, p, v(1, 0, 1), t * 0.86, t * 0.86, k % 2 == 0 ? HONEYL : HONEY);
            last = p;
         }
         s.disc(v(x, top - 0.4, z), v(0, 1, 0), t * 2, 1, 4, HONEY);
         s.disc(v(x, top - 1.4, z), v(0, 1, 0), t * 1.3, 1.2, 4, HONEY);
         s.disc(v(x, -7.9, z), v(0, 1, 0), t * 2.6, 0.5, 5, HONEYL);
         s.disc(v(x, -7.6, z), v(0, 1, 0), t * 1.5, 0.7, 4, HONEY);
         for (int k = 0; k < 3; k++) {
            s.bone("bead" + i + "_" + k, "rope" + i, v(x, top - 2, z));
            s.disc(v(x, top - 2, z), v(0, 1, 0), t * 0.82, 1.7, 4, HONEYL);
            s.disc(v(x, top - 2, z), v(0, 1, 0), t * 0.6, 2.6, 4, HONEY);
         }
      }
   }

   /** Three vats on the walls of the Pouring Hall, each letting its honey down into a pool. */
   private static void vats(SculptProps s, GateB1Place place, int a) {
      Hall hall = place.pouring;
      for (int i = 0; i < 3; i++) {
         double x = place.hallPools[i][0], z = place.hallPools[i][1], y = hall.y(), dx = x - hall.x(), dz = z - hall.z(), l = Math.hypot(dx, dz);
         dx /= l;
         dz /= l;
         String name = "a" + a + "_vat" + i;
         s.bone(name, "root", null);
         double vx = x + dx * 1.4, vz = z + dz * 1.4;
         lathe(s, vx, vz, new double[][] {{0.7, y + 7.4}, {1.7, y + 8}, {2.3, y + 9.4}, {2.4, y + 11}, {2.1, y + 11.6}}, 8, 0.25, BRASSY);
         s.ring(v(vx, y + 11.5, vz), v(0, 1, 0), 2.25, 0.35, 0.35, 8, GILT, 0);
         s.ring(v(vx, y + 9.2, vz), v(0, 1, 0), 2.35, 0.2, 0.3, 8, GILT, 0);
         s.disc(v(vx, y + 11.1, vz), v(0, 1, 0), 2, 0.3, 4, HONEYL);
         for (int side = -1; side <= 1; side += 2) {
            s.limb(v(vx - dz * side * 2, y + 10.6, vz + dx * side * 2), v(vx - dz * side * 1.7 + dx * 4, y + 14.4, vz + dx * side * 1.7 + dz * 4), 0.35, CHITIN);
            s.limb(v(vx - dz * side * 1.6, y + 8.2, vz + dx * side * 1.6), v(vx - dz * side * 1.4 + dx * 4, y + 6.8, vz + dx * side * 1.4 + dz * 4), 0.35, CHITIN);
         }
         s.limb(v(vx, y + 8, vz), v(x, y + 7.2, z), 0.6, BRASSY);
         s.disc(v(x, y + 7.1, z), v(0, 1, 0), 0.5, 0.6, 4, GILT);
         s.bone("a" + a + "_pour" + i, "root", v(x, y + 7, z));
         s.limb(v(x, y + 7, z), v(x, y, z), 0.42, HONEYL);
         s.bar(v(x, y + 7, z), v(x, y - 0.05, z), v(1, 0, 1), 0.5, 0.3, HONEY);
         s.disc(v(x, y + 0.02, z), v(0, 1, 0), 0.9, 0.2, 4, HONEYL);
      }
   }

   /** Forty small ones asleep in the Nursery's walls, eight that breathe together at a time. */
   private static void cradles(SculptProps s, Hall hall) {
      Skin skin = new GateB1Place.HallSkin(hall);
      int made = 0;
      for (int n = 0; n < 200 && made < 40; n++) {
         double u = hash(n, 3, 91) * skin.to, w = 2.2 + hash(n, 4, 91) * 9;
         double[] c = GateB1Place.cell(u, w, skin.cell);
         double cu = c[0] * 1.5 * skin.cell, cw = (c[1] + ((int)c[0] & 1) * 0.5) * Math.sqrt(3) * skin.cell;
         if (cw < 1.6 || !shown(GateB1Place.of(0), skin, cu, cw)) {
            continue;
         }
         double[] p = skin.at(cu, cw, 1.2), n1 = norm(sub(skin.at(cu, cw, 2.2), p));
         s.bone("a0_cradle" + made % 5 + "_" + made / 5, "root", p);
         s.disc(p, n1, 0.7, 0.5, 4, CREAM);
         s.disc(add(p, n1, 0.3), n1, 0.42, 0.45, 4, HONEYL);
         s.disc(v(p[0] + n1[0] * 0.4, p[1] + 0.42, p[2] + n1[2] * 0.4), n1, 0.24, 0.4, 3, SPARK);
         made++;
      }
   }

   /** The six-sided arch the hunters first look through, and wax that drips from it. */
   private static void arch(SculptProps s) {
      s.bone("arch", "root", null);
      double[][] line = {{-9.4, 0}, {-9.4, 10}, {-6.2, 16.2}, {6.2, 16.2}, {9.4, 10}, {9.4, 0}};
      for (int i = 1; i < line.length; i++) {
         double[] a = v(line[i - 1][0], line[i - 1][1], 47), b = v(line[i][0], line[i][1], 47);
         s.bar(a, b, v(0, 0, 1), 2.2, 1.0, WAX);
         s.bar(v(a[0], a[1], 48.1), v(b[0], b[1], 48.1), v(0, 0, 1), 0.3, 0.5, GILT);
      }
      for (int i = 0; i < 13; i++) {
         double x = -6 + i, l = 0.5 + 2.2 * hash(i, 5, 77);
         s.shard(v(x, 15.9, 47.2 + 0.6 * hash(i, 6, 77)), v(x, 15.9 - l, 47.2 + 0.6 * hash(i, 6, 77)), 0.5, i % 3 == 0 ? HONEY : WAX);
      }
      seal(s, v(0, 16.4, 48.3), v(0, 0, 1), v(1, 0, 0), 1.7, 0.3, GILT);
   }

   // ---------------------------------------------------------------- combs

   /** A comb that hangs like a curtain, its foot at the origin, looking north and south. */
   private static void comb(SculptProps s, double high, double half) {
      s.blocksAt(0, 0, 0, 0);
      double r = 1.36, du = 1.5 * r, dv = Math.sqrt(3) * r;
      int n = (int)(half / du);
      for (int i = -n; i <= n; i++) {
         for (int j = 0; j * dv < high; j++) {
            double y = high - (j + (i & 1) * 0.5) * dv, low = high * 0.46 * Math.pow(Math.abs(i) / (n + 0.5), 2) + 2 * hash(i, 2, 5);
            if (y < low) {
               continue;
            }
            s.bone("c" + (int)(y / 10), "root", v(0, high, 0));
            double q = GateB1Place.smooth(i, j, 2.6, 33) * 0.7 + 0.3 * hash(i, j, 34), swell = 0.4 * Math.sin((y / high) * 5 + i * 0.6);
            double[] c = v(i * du, y, swell);
            plate(s, c, v(0, 0, 1), v(1, 0, 0), r * 0.95, 1.1, q > 0.74 ? HONEYL : q > 0.5 ? HONEY : WAXD);
            rim(s, c, v(0, 0, 1), v(1, 0, 0), r, 1.6, r * 0.2, y - dv < low ? -3 : 0, 3, WAX);
         }
      }
   }

   /** A piece of comb that has come down: three wide, four high, standing in the floor. */
   private static void piece(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("piece", "root", v(0, 0, 0));
      double r = 0.8, du = 1.5 * r, dv = Math.sqrt(3) * r;
      for (int i = -1; i <= 1; i++) {
         for (int j = 0; j < 4; j++) {
            double y = (j + (i & 1) * 0.5) * dv + 0.1;
            if (y > 3.6 - Math.abs(i) * 0.6) {
               continue;
            }
            double q = hash(i, j, 8);
            plate(s, v(i * du, y, 0), v(0, 0, 1), v(1, 0, 0), r * 0.95, 0.8, q > 0.6 ? HONEY : q > 0.45 ? HONEYL : WAXD);
            rim(s, v(i * du, y, 0), v(0, 0, 1), v(1, 0, 0), r, 1.05, 0.18, 0, 6, WAX);
         }
      }
      for (int i = 0; i < 7; i++) {
         double a = i * 0.9;
         s.shard(v(Math.cos(a) * 0.7, -0.2, Math.sin(a) * 0.6), v(Math.cos(a) * 1.9, 0.5 * hash(i, 1, 9), Math.sin(a) * 1.3), 0.5, i % 2 == 0 ? WAX : WAXD);
      }
   }

   // ---------------------------------------------------------------- her larder

   private static final double[][] BULB = {{0.5, 4}, {1.5, 5}, {1.8, 6.4}, {1.25, 8}, {0.25, 9}};

   /** A bulb of amber on a stalk of wax. Bones: honey (how full), crack1 to crack5, whole, stump, dull. */
   private static void larder(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      stalk(s);
      s.bone("whole", "root", v(0, 4, 0));
      for (int k = 0; k < 6; k++) {
         double a = Math.PI / 3 * k + Math.PI / 6;
         for (int i = 0; i + 1 < BULB.length; i++) {
            s.limb(v(Math.cos(a) * (BULB[i][0] + 0.12), BULB[i][1], Math.sin(a) * (BULB[i][0] + 0.12)), v(Math.cos(a) * (BULB[i + 1][0] + 0.12), BULB[i + 1][1], Math.sin(a) * (BULB[i + 1][0] + 0.12)), 0.2, WAX);
         }
      }
      s.ring(v(0, 6.4, 0), v(0, 1, 0), 1.86, 0.14, 0.34, 12, GILT, 0);
      s.shard(v(0, 8.8, 0), v(0, 10, 0), 0.4, GILT);
      s.bone("honey", "whole", v(0, 4, 0));
      lathe(s, 0, 0, BULB, 6, 0.3, HONEYL);
      s.disc(v(0, 6.2, 0), v(0, 1, 0), 1.4, 0.3, 3, HONEY);
      s.bone("dull", "whole", v(0, 4, 0));
      lathe(s, 0, 0, new double[][] {{0.45, 4}, {1.42, 5}, {1.72, 6.4}, {1.18, 8}, {0.2, 9}}, 6, 0.24, DULL);
      for (int c = 1; c <= 5; c++) {
         s.bone("crack" + c, "whole", v(0, 6, 0));
         double a = c * 2.3, y = 8.2;
         double[] last = v(Math.cos(a) * 1.35, y, Math.sin(a) * 1.35);
         for (int k = 1; k <= 5; k++) {
            y -= 0.6;
            a += (hash(c, k, 3) - 0.5) * 0.8;
            double r = y > 6.4 ? 1.95 - (y - 6.4) * 0.36 : 1.95 - (6.4 - y) * 0.2;
            double[] p = v(Math.cos(a) * r, y, Math.sin(a) * r);
            s.limb(last, p, 0.11, CRACK);
            last = p;
         }
      }
      s.bone("stump", "root", v(0, 4, 0));
      for (int k = 0; k < 7; k++) {
         double a = Math.PI * 2 * k / 7;
         s.shard(v(Math.cos(a) * 0.4, 3.9, Math.sin(a) * 0.4), v(Math.cos(a) * (0.9 + 0.5 * hash(k, 1, 4)), 4.8 + 1.1 * hash(k, 2, 4), Math.sin(a) * (0.9 + 0.5 * hash(k, 1, 4))), 0.42, k % 2 == 0 ? HONEY : WAX);
      }
   }

   private static void stalk(SculptProps s) {
      for (int k = 0; k < 5; k++) {
         double a = Math.PI * 2 * k / 5;
         s.tube(v(Math.cos(a) * 1.5, -0.1, Math.sin(a) * 1.5), v(Math.cos(a + 0.9) * 0.3, 4.1, Math.sin(a + 0.9) * 0.3), 0.7, 0.42, k % 2 == 0 ? WAXD : WAX);
      }
      s.disc(v(0, 0.12, 0), v(0, 1, 0), 1.8, 0.3, 3, WAXD);
      s.disc(v(0, 4, 0), v(0, 1, 0), 0.7, 0.5, 3, GILT);
   }

   /** The seventh cell: dark, and shut with her seal. Bones: cap (its seal), inside. */
   private static void seventh(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      stalk(s);
      for (int k = 0; k < 6; k++) {
         double a = Math.PI / 3 * k + Math.PI / 6;
         for (int i = 0; i + 1 < BULB.length; i++) {
            // the side to the south stays open: the cap lies over it
            if (k == 1 && i > 0 && i < 3) {
               continue;
            }
            double c = Math.cos(a), z = Math.sin(a), r = Math.max(BULB[i][0], BULB[i + 1][0]);
            s.bar(v(c * BULB[i][0], BULB[i][1], z * BULB[i][0]), v(c * BULB[i + 1][0], BULB[i + 1][1], z * BULB[i + 1][0]), v(-z, 0, c), 2 * Math.PI * r / 6 * 1.04, 0.35, k % 2 == 0 ? WAXD : INK);
            s.limb(v(Math.cos(a + 0.52) * (BULB[i][0] + 0.2), BULB[i][1], Math.sin(a + 0.52) * (BULB[i][0] + 0.2)), v(Math.cos(a + 0.52) * (BULB[i + 1][0] + 0.2), BULB[i + 1][1], Math.sin(a + 0.52) * (BULB[i + 1][0] + 0.2)), 0.2, DULL);
         }
      }
      s.shard(v(0, 8.8, 0), v(0, 10, 0), 0.4, DULL);
      s.bone("inside", "root", v(0, 6.4, 1));
      s.disc(v(0, 6.4, 0.5), v(0, 0, 1), 0.9, 0.2, 3, HONEYL);
      s.bone("cap", "root", v(-0.9, 7.5, 1.9));
      plate(s, v(0, 6.4, 1.85), v(0, 0.02, 1), v(1, 0, 0), 1.45, 0.3, WAXD);
      seal(s, v(0, 6.4, 2.06), v(0, 0, 1), v(1, 0, 0), 1.2, 0.16, GILT);
      rim(s, v(0, 6.4, 1.95), v(0, 0, 1), v(1, 0, 0), 1.45, 0.4, 0.16, 0, 6, GILT);
   }

   /** Someone very small. A block and a half as carved; it is put down at a quarter of that. Bones: wing0 to wing3, head. */
   private static void young(SculptProps s) {
      s.box(-2, 8, -1.6, 2, 14, 1.6, CHITIN);
      s.box(-1.5, 9, 1.4, 1.5, 13.4, 2, GILT);
      s.limb(v(0, 9, -1), v(0, 4, -4), 3.4, GILT);
      s.limb(v(0, 5, -4), v(0, 0, -3), 2.4, HONEYL);
      s.shard(v(0, 1, -3), v(0, -3, 0), 1, GILT);
      s.bone("head", "root", v(0, 14, 0));
      s.box(-2.2, 14, -2, 2.2, 18.4, 2, CHITIN);
      for (int d = -1; d <= 1; d += 2) {
         s.box(d * 1.2 - 0.7, 15.2, 1.6, d * 1.2 + 0.7, 17, 2.4, SPARK);
         s.limb(v(d, 18, 1), v(d * 3.4, 22, 3.4), 0.5, GILT);
         s.limb(v(d * 2, 12, 0), v(d * 3.6, 8, 2.6), 0.8, CHITIN);
      }
      for (int i = -1; i <= 1; i++) {
         s.shard(v(i * 1.3, 18, -0.4), v(i * 2.3, 21.6 - Math.abs(i), -1), 0.9, GILT);
      }
      for (int i = 0; i < 4; i++) {
         int d = i % 2 == 0 ? -1 : 1;
         s.bone("wing" + i, "root", v(d * 1.4, 13, -1.4));
         double[] a = v(d * 1.4, 13, -1.4), b = i < 2 ? v(d * 13, 20, -4) : v(d * 10, 9, -4.6);
         s.bar(a, b, v(0, 1, 0), 4, 0.25, WING);
         s.limb(a, b, 0.5, GILT);
      }
   }

   // ---------------------------------------------------------------- lids, films, walls of wax

   /** The way out of the roof: six leaves of wax, 11 across, frost on what lies outside. Bones: r0 to r5 stand round, l0 to l5 open. */
   private static void lid(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      rim(s, v(0, 0, 0), v(0, 1, 0), v(1, 0, 0), 5.7, 0.9, 0.6, 0, 6, WAX);
      rim(s, v(0, 0.3, 0), v(0, 1, 0), v(1, 0, 0), 5.2, 0.4, 0.3, 0, 6, FROST);
      for (int i = 0; i < 6; i++) {
         s.bone("r" + i, "root", v(0, 0, 0));
         s.bone("l" + i, "r" + i, v(0, 0, -4.8));
         // a leaf: wide at the rim, a point in the middle, looking north; its bone is turned round by the art
         for (int k = 0; k < 6; k++) {
            double z = -4.75 + k * 0.8, w = 5.4 * (1 - k / 6.4);
            s.box(-w / 2, -0.15 - k * 0.03, z, w / 2, 0.2 - k * 0.03, z + 0.82, k % 2 == 0 ? WAX : WAXD);
         }
         s.limb(v(0, -0.2, -4.7), v(0, -0.45, -0.1), 0.26, GILT);
         for (int d = -1; d <= 1; d += 2) {
            s.limb(v(d * 2.65, 0.1, -4.6), v(d * 0.05, 0, 0), 0.2, FROST);
            s.limb(v(d * 1.5, -0.25, -4.6), v(d * 0.7, -0.35, -2.2), 0.14, FROST);
         }
      }
      s.bone("edge", "root", v(0, 0, 0));
      rim(s, v(0, 0.45, 0), v(0, 1, 0), v(1, 0, 0), 5.35, 0.12, 0.14, 0, 6, DAY);
   }

   /** The wax drawn over the way to the Court: 7 wide, 8 high, its foot at the origin. */
   private static void film(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("film", "root", v(0, 0, 0));
      double r = 0.95, du = 1.5 * r, dv = Math.sqrt(3) * r;
      for (int i = -3; i <= 3; i++) {
         for (int j = 0; j < 6; j++) {
            double y = (j + (i & 1) * 0.5) * dv + 0.4;
            if (y > 8.4 - Math.abs(i) * 0.7) {
               continue;
            }
            plate(s, v(i * du, y, 0.15 * Math.sin(i + j)), v(0, 0, 1), v(1, 0, 0), r * 0.96, 0.35, hash(i, j, 12) > 0.6 ? HONEY : hash(i, j, 12) > 0.3 ? WAX : TALLOW);
            rim(s, v(i * du, y, 0), v(0, 0, 1), v(1, 0, 0), r, 0.6, 0.14, 0, 3, WAX);
         }
      }
      plate(s, v(0, 4, 0.4), v(0, 0, 1), v(1, 0, 0), 1.6, 0.3, WAXD);
      seal(s, v(0, 4, 0.62), v(0, 0, 1), v(1, 0, 0), 1.35, 0.16, GILT);
      plate(s, v(0, 4, -0.4), v(0, 0, 1), v(1, 0, 0), 1.6, 0.3, WAXD);
      s.bone("runs", "root", v(0, 0, 0));
      for (int i = 0; i < 9; i++) {
         s.disc(v(-3.2 + i * 0.8, 0.06, (hash(i, 1, 6) - 0.5) * 1.6), v(0, 1, 0), 0.6 + 0.5 * hash(i, 2, 6), 0.16, 3, WAX);
      }
   }

   /** A wall a Chandler beats out of the floor: 5 wide, 2 high. Bones: wall, crack1, crack2. */
   private static void waxwall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("wall", "root", v(0, 0, 0));
      for (int i = 0; i < 7; i++) {
         double x = -2.4 + i * 0.8, h = 1.7 + 0.6 * hash(i, 3, 14);
         s.bar(v(x, -0.1, 0), v(x + 0.1 * (hash(i, 4, 14) - 0.5), h, 0), v(1, 0, 0), 0.84, 0.8 - 0.1 * (i & 1), i % 3 == 1 ? CREAM : TALLOW);
         s.shard(v(x, h - 0.3, 0), v(x, h + 0.5 * hash(i, 5, 14), 0), 0.5, TALLOW);
      }
      s.box(-2.8, 0, -0.55, 2.8, 0.25, 0.55, CREAM);
      for (int c = 1; c <= 2; c++) {
         s.bone("crack" + c, "wall", v(0, 0, 0));
         double x = c == 1 ? -1 : 0.9;
         for (int z = -1; z <= 1; z += 2) {
            s.limb(v(x, 2, z * 0.42), v(x + 0.4, 1.2, z * 0.44), 0.08, INK);
            s.limb(v(x + 0.4, 1.2, z * 0.44), v(x - 0.1, 0.3, z * 0.44), 0.08, INK);
            s.limb(v(x + 0.4, 1.2, z * 0.44), v(x + 1, 0.9, z * 0.44), 0.06, INK);
         }
      }
   }

   // ---------------------------------------------------------------- the Sealed House

   /** Where along the wall and how high the crooked one is, by the hall's own skin; in arrangement 1 it is in the wall across, 48 farther along. */
   static final double CROOKED_U = 17.5, CROOKED_V = 1.6;

   /** Ninety cells for ones like her, every one of them stamped shut, from this side. The middle of the hall's floor is the origin; the ways in lie south-west and south-east. */
   private static void caps(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      Skin skin = new GateB1Place.HallSkin(new Hall(GateB1Place.SEALED, 0, 0, 16, 0, 16));
      for (int row = 0; row < 4; row++) {
         for (int i = 0; i < 32; i++) {
            double u = i * 3.0 + (row & 1) * 1.5, w = 1.9 + row * 2.6;
            double[] p = skin.at(u, w, 1.1), n = norm(sub(skin.at(u, w, 2.1), p));
            // doors in either arrangement, the tap's pipe, and the place of the crooked one
            boolean way = p[2] > 1.5 && Math.abs(p[0]) > 7.5 && w < 9.5, tap = p[2] < -2 && Math.abs(p[0]) > 8 && Math.abs(p[0]) < 14 && w < 7, crooked = Math.hypot(u - CROOKED_U, w - CROOKED_V) < 2.4 || Math.hypot(u - CROOKED_U - 48, w - CROOKED_V) < 2.4;
            if (way || tap || crooked) {
               continue;
            }
            double[] along = sub(skin.at(u + 0.3, w, 1.1), p);
            // seen from inside, the way along the wall runs to the left
            along = v(-along[0], -along[1], -along[2]);
            s.bone("k" + row / 2 + "_" + i / 4, "root", null);
            plate(s, p, n, along, 1.12, 0.36, hash(i, row, 6) > 0.5 ? WAXD : DULL);
            s.disc(add(p, n, 0.16), n, 0.8, 0.12, 3, WAX);
            seal(s, add(p, n, 0.26), n, along, 0.82, 0.1, row == 0 && hash(i, 3, 6) > 0.7 ? DULL : GILT);
         }
      }
   }

   /** One seal is not straight, and has a hair of a crack. Bones: cap; leaf. */
   private static void crooked(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, 1.2, -0.35), v(0, 0, 1), 1, 0.3, 3, INK);
      rim(s, v(0, 1.2, 0), v(0, 0, 1), v(1, 0, 0), 1.14, 0.5, 0.16, 0, 6, WAXD);
      s.bone("leaf", "root", v(0, 0.7, 0));
      s.bar(v(-0.6, 0.62, -0.05), v(0.6, 0.62, -0.05), v(0, 0, 1), 0.7, 0.08, CREAM);
      s.bone("cap", "root", v(0, 0.3, 0.2));
      double t = Math.toRadians(20);
      double[] u = v(Math.cos(t), Math.sin(t), 0);
      plate(s, v(0, 1.2, 0.12), v(0, 0, 1), u, 1.08, 0.3, WAXD);
      s.disc(v(0, 1.2, 0.26), v(0, 0, 1), 0.8, 0.12, 3, WAX);
      seal(s, v(0, 1.2, 0.36), v(0, 0, 1), u, 0.82, 0.1, GILT);
      s.limb(v(-0.5, 1.9, 0.34), v(-0.1, 1.4, 0.36), 0.04, CRACK);
      s.limb(v(-0.1, 1.4, 0.36), v(-0.3, 0.9, 0.36), 0.03, CRACK);
   }

   /** The Great Tap: a wheel on a pipe full of honey. Bones: wheel, pipe, pale. */
   private static void tap(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.box(-0.9, 0, -0.9, 0.9, 0.5, 0.9, BRASSY);
      s.box(-0.7, 0.5, -0.7, 0.7, 0.8, 0.7, GILT);
      s.bone("pipe", "root", v(0, 0, 0));
      s.limb(v(0, 0.7, -0.1), v(0, 9.4, -0.1), 0.62, HONEYL);
      s.limb(v(0, 9.2, -0.1), v(0, 11, -3), 0.62, HONEYL);
      s.bone("pale", "root", v(0, 0, 0));
      s.limb(v(0, 0.7, -0.1), v(0, 9.4, -0.1), 0.6, PALEHONEY);
      s.limb(v(0, 9.2, -0.1), v(0, 11, -3), 0.6, PALEHONEY);
      s.bone("root", "", null);
      for (int k = 0; k < 4; k++) {
         double a = Math.PI / 2 * k + Math.PI / 4;
         s.limb(v(Math.cos(a) * 0.46, 0.7, -0.1 + Math.sin(a) * 0.46), v(Math.cos(a) * 0.46, 9.5, -0.1 + Math.sin(a) * 0.46), 0.14, BRASSY);
      }
      for (double y : new double[] {1.1, 3.6, 6.1, 8.8}) {
         s.ring(v(0, y, -0.1), v(0, 1, 0), 0.52, 0.18, 0.3, 8, GILT, 0);
      }
      s.limb(v(0, 2.2, 0.2), v(0, 2.2, 0.9), 0.3, BRASSY);
      s.bone("wheel", "root", v(0, 2.2, 0.95));
      s.ring(v(0, 2.2, 0.95), v(0, 0, 1), 1.05, 0.2, 0.22, 12, GILT, 0);
      s.disc(v(0, 2.2, 0.95), v(0, 0, 1), 0.28, 0.32, 4, BRASSY);
      for (int k = 0; k < 6; k++) {
         double a = Math.PI / 3 * k;
         s.limb(v(0, 2.2, 0.95), v(Math.cos(a) * 1.05, 2.2 + Math.sin(a) * 1.05, 0.95), 0.13, BRASSY);
         s.disc(v(Math.cos(a) * 1.22, 2.2 + Math.sin(a) * 1.22, 0.95), v(0, 0, 1), 0.16, 0.24, 3, GILT);
      }
   }

   /** What a hold is about: one cell for a queen that nobody ever sealed. Three across, four high. Bones: glow, small, petal0 to petal5. */
   private static void opencell(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.disc(v(0, 0.15, 0), v(0, 1, 0), 1.7, 0.4, 3, WAXD);
      rim(s, v(0, 0.3, 0), v(0, 1, 0), v(1, 0, 0), 1.75, 0.5, 0.3, 0, 6, GILT);
      lathe(s, 0, 0, new double[][] {{1.0, 0.3}, {1.35, 1.1}, {1.4, 2.0}}, 6, 0.24, WAX);
      for (int k = 0; k < 6; k++) {
         double a = Math.PI / 3 * k;
         s.bone("petal" + k, "root", v(Math.cos(a) * 1.35, 1.9, Math.sin(a) * 1.35));
         s.bar(v(Math.cos(a) * 1.36, 1.8, Math.sin(a) * 1.36), v(Math.cos(a) * 1.8, 3.4, Math.sin(a) * 1.8), v(-Math.sin(a), 0, Math.cos(a)), 1.1, 0.16, CREAM);
         s.shard(v(Math.cos(a) * 1.75, 3.2, Math.sin(a) * 1.75), v(Math.cos(a) * 1.95, 4.1, Math.sin(a) * 1.95), 0.5, GILT);
      }
      s.bone("glow", "root", v(0, 1.2, 0));
      s.disc(v(0, 1.9, 0), v(0, 1, 0), 1.2, 0.3, 3, HONEYL);
      s.disc(v(0, 2.1, 0), v(0, 1, 0), 0.8, 0.2, 3, HONEY);
      s.bone("small", "root", v(0, 2.3, 0));
      s.limb(v(-0.42, 2.4, 0.1), v(0.1, 2.5, 0.1), 0.4, GILT);
      s.limb(v(0.1, 2.5, 0.1), v(0.4, 2.42, 0.2), 0.34, CHITIN);
      s.disc(v(0.52, 2.5, 0.28), v(0, 1, 0), 0.2, 0.32, 3, CHITIN);
      s.box(0.5, 2.42, 0.42, 0.62, 2.54, 0.5, SPARK);
      for (int d = -1; d <= 1; d += 2) {
         s.bar(v(0, 2.7, 0.1), v(-0.7, 2.66, 0.1 + d * 0.5), v(0, 0, 1), 0.3, 0.04, WING);
      }
   }

   // ---------------------------------------------------------------- the end

   /** A sheet over the lake: under a time limit it rises, at the end it goes pale from the middle out. Cut in rings so that light falls on it evenly. */
   private static void lake(SculptProps s, Mat m, boolean rings) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24;
         for (int k = 0; k < 4; k++) {
            double r0 = 17 + k * 4.9, r1 = r0 + 5;
            s.bone(rings ? "ring" + k : "sheet" + i / 6, "root", v(0, 0, 0));
            s.bar(v(Math.cos(a) * r0, 0, Math.sin(a) * r0), v(Math.cos(a) * r1, 0, Math.sin(a) * r1), v(-Math.sin(a), 0, Math.cos(a)), 2 * Math.PI * r1 / 24 * 1.02, 0.1, m);
         }
      }
      s.bone("canal", "root", v(0, 0, 0));
      for (int z = 0; z < 10; z++) {
         s.box(-11.4, -0.06, 34 + z * 4.2, 11.4, 0.04, 38.2 + z * 4.2, m);
      }
   }

   static final double KEPT_WIDE = 5.0, KEPT_HIGH = 12.4;

   /**
    * The honey that closed over her, set hard: six sides, ten across. Nothing carved can be clear, so what would be clear is
    * open: heavy corners, a thick foot and lid, and panes that leave a window with a rough edge on each side.
    * Bones: foot, posts (they grow), lid, flaws.
    */
   private static void kept(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      double r = KEPT_WIDE, h = KEPT_HIGH;
      s.bone("foot", "root", v(0, 0, 0));
      plate(s, v(0, 0.7, 0), v(0, 1, 0), v(1, 0, 0), r, 1.5, HONEY);
      plate(s, v(0, 1.5, 0), v(0, 1, 0), v(1, 0, 0), r * 0.86, 0.3, HONEYL);
      for (int i = 0; i < 11; i++) {
         double a = i * 0.571;
         s.disc(v(Math.cos(a) * (r + 0.3), 0.05, Math.sin(a) * (r + 0.3)), v(0, 1, 0), 1 + 0.9 * hash(i, 1, 21), 0.3, 3, HONEY);
      }
      s.bone("posts", "root", v(0, 1, 0));
      for (int i = 0; i < 6; i++) {
         double a = Math.PI / 3 * i, b = a + Math.PI / 3, m = (a + b) / 2, f = r * 0.866;
         double[] p = v(Math.cos(a) * r, 1, Math.sin(a) * r), q = v(Math.cos(a) * r * 0.98, h, Math.sin(a) * r * 0.98), n = v(Math.cos(m), 0, Math.sin(m)), t = v(-Math.sin(m), 0, Math.cos(m));
         s.bar(p, q, v(-Math.sin(a), 0, Math.cos(a)), 0.95, 0.95, HONEY);
         s.bar(mix(p, q, 0.01), mix(p, q, 0.99), v(Math.cos(a + 0.8), 0, Math.sin(a + 0.8)), 0.8, 0.8, HONEYL);
         // the pane's rough edge: teeth from both corners, long below and above, short in the middle
         for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 9; k++) {
               double y = 1.4 + k * (h - 1.6) / 9, open = Math.sin(Math.PI * (k + 0.5) / 9), l = 1.9 - 1.45 * Math.pow(open, 0.6) + 0.5 * hash(i * 3 + side, k, 22);
               double[] from = v(n[0] * f + t[0] * side * r * 0.47, y + 0.65, n[2] * f + t[2] * side * r * 0.47);
               s.bar(from, v(from[0] - t[0] * side * l, y + 0.65 + 0.3 * (hash(i, k, 23) - 0.5), from[2] - t[2] * side * l), v(0, 1, 0), 1.36, 0.5 - 0.1 * (k & 1), hash(i, k * 2 + side, 24) > 0.3 ? HONEY : WING);
            }
         }
      }
      s.bone("lid", "root", v(0, h, 0));
      plate(s, v(0, h, 0), v(0, 1, 0), v(1, 0, 0), r * 0.99, 0.9, HONEY);
      plate(s, v(0, h + 0.55, 0), v(0, 1, 0), v(1, 0, 0), r * 0.8, 0.5, HONEYL);
      plate(s, v(0, h + 0.95, 0), v(0, 1, 0), v(1, 0, 0), r * 0.5, 0.5, HONEY);
      rim(s, v(0, h + 0.3, 0), v(0, 1, 0), v(1, 0, 0), r, 0.7, 0.4, 0, 6, WING);
      s.bone("flaws", "root", v(0, 1, 0));
      for (int i = 0; i < 26; i++) {
         double a = hash(i, 1, 25) * Math.PI * 2, d = 2.6 + 1.4 * hash(i, 2, 25), y = 2 + 9.6 * hash(i, 3, 25), q = 0.08 + 0.14 * hash(i, 4, 25);
         s.box(Math.cos(a) * d - q, y - q, Math.sin(a) * d - q, Math.cos(a) * d + q, y + q, Math.sin(a) * d + q, i % 3 == 0 ? SPARK : WING);
      }
   }

   /** The court, going after her: three hundred sparks with wings in twelve swarms. */
   private static void swarm(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int g = 0; g < 12; g++) {
         s.bone("s" + g, "root", v(0, 0, 0));
         for (int i = 0; i < 25; i++) {
            double a = hash(g, i, 31) * Math.PI * 2, r = 1.5 * Math.sqrt(hash(g, i, 32)) + 0.4, y = 9 * hash(g, i, 33), q = 0.07 + 0.06 * hash(g, i, 34);
            double x = Math.cos(a) * r, z = Math.sin(a) * r;
            s.box(x - q, y - q, z - q * 1.6, x + q, y + q, z + q * 1.6, SPARK);
            s.bar(v(x - q * 3, y + q * 2, z), v(x + q * 3, y + q * 2, z), v(0, 0, 1), q * 1.6, 0.02, WING);
         }
      }
   }

   /** Daylight through an open roof: thin shafts, a block apart, each no more than a line. Its foot is the origin; the art draws it out. */
   private static void day(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("day", "root", v(0, 0, 0));
      for (int i = 0; i < 26; i++) {
         double a = i * 2.39996, r = 4.6 * Math.sqrt((i + 0.5) / 26), x = Math.cos(a) * r, z = Math.sin(a) * r, y = 3 * hash(i, 1, 44);
         for (int k = 0; k < 4; k++) {
            s.box(x - 0.03, y + k * 2.4, z - 0.03, x + 0.03, y + k * 2.4 + 1.2 + hash(i, k, 45), z + 0.03, DAY);
         }
      }
   }
}
