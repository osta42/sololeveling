package com.sololeveling;

import static com.sololeveling.Sculpt.cross;
import static com.sololeveling.Sculpt.hash;
import static com.sololeveling.Sculpt.mat;
import static com.sololeveling.Sculpt.mix;
import static com.sololeveling.Sculpt.norm;
import static com.sololeveling.Sculpt.sub;
import static com.sololeveling.Sculpt.v;

/** What blocks cannot show in gate a7: the sea of cloud, the ships far out, rigging, the four whales, chains and irons. In blocks; the crew is in {@link GateA7Bodies}. */
final class GateA7Shapes {
   static final Sculpt.Mat HULL = mat(Sculpt.PLANK, 0, .25, 0x17161c, 0x121117, 0x1e1c24), HULLT = mat(Sculpt.PLANK, 0, .2, 0x2a2229, 0x241d24, 0x322830), SAIL = mat(Sculpt.CLOTH, .01, .05, 0x1b1c26, 0x161720, 0x22232f),
      ROPE = mat(Sculpt.CLOTH, .02, .05, 0x9c8762, 0x8a7655, 0xac9670), ROPED = mat(Sculpt.CLOTH, 0, .05, 0x5c5040, 0x4c4236), IRONW = mat(Sculpt.METAL, 0, .7, 0x4a4e58, 0x3e424c, 0x575c68), IRONL = mat(Sculpt.METAL, 0, 1, 0xaab2c0, 0x99a1b0, 0xc0c8d4),
      GREENL = mat(Sculpt.GLOW, 2.2, 0, 0x46f0a4), STARG = mat(Sculpt.GLOW, 3.2, 0, 0x9dffd0), VIOL = mat(Sculpt.GLOW, 1.8, 0, 0xb48cff), AMBER = mat(Sculpt.GLOW, 4.4, 0, 0xffc46a), WOODC = mat(Sculpt.PLANK, 0, .2, 0x6a4c30, 0x5e4229, 0x775738), WOODD = mat(Sculpt.PLANK, 0, .2, 0x4a3422, 0x402c1c),
      OILC = mat(Sculpt.CLOTH, .012, .7, 0x1d2129, 0x171a21, 0x262b35), OILE = mat(Sculpt.CLOTH, .02, .4, 0x323844, 0x2a303a), BEARD = mat(Sculpt.CLOTH, .05, .1, 0xd6d2c4, 0xc4bfb0, 0xe4e0d4), HANDC = mat(Sculpt.ROCK, 0, .1, 0x9a7f6a, 0x8b715e), HOTG = mat(Sculpt.GLOW, 3.4, 0, 0x5affb0),
      EYED = mat(Sculpt.ROCK, 0, 1, 0x07080c), EYEW = mat(Sculpt.GLOW, 1.2, 0, 0xf0e4c4), GLASSG = mat(Sculpt.CRYSTAL, .1, .8, 0x9cc8b8, 0x86b4a4), CORKM = mat(Sculpt.CLOTH, 0, 0, 0xb08a5c);
   private static final Sculpt.Mat SKINT = mat(Sculpt.ROCK, .20, .5, 0x24427c, 0x1e3a72, 0x2c4c8a), SKINM = mat(Sculpt.ROCK, .24, .5, 0x3566a8, 0x2e5c9c, 0x3f74b6), BELLY = mat(Sculpt.ROCK, .26, .3, 0xb4d2e8, 0xa6c6e0, 0xc4def0), PLEAT = mat(Sculpt.ROCK, .16, .2, 0x4f7cb0, 0x4570a4),
      CLOUDD = mat(Sculpt.CLOTH, .03, 0, 0x26324f, 0x242f4b), CLOUDL = mat(Sculpt.CLOTH, .04, 0, 0x303f64, 0x2d3b5f), CLOUD = mat(Sculpt.CLOTH, .06, 0, 0x3c4f78, 0x394b73), CLOUDT = mat(Sculpt.CLOTH, .09, 0, 0x465e88, 0x435a83);
   /** From the foot of a billow to its crown. */
   private static final Sculpt.Mat[] BILLOW = {CLOUDD, CLOUDL, CLOUD, CLOUDT};
   static final int HEAPS = 84, FAR = 7, LINKS = 44, STRANDS = 26;
   /** Ships far out: x, z, how they lie, how large. */
   static final double[][] FLEET = {{118, -96, 40, 1.1}, {-128, 74, -30, 1.2}, {146, 60, 100, 1}, {-36, -152, 75, 1.1}, {74, -168, 20, 1.2}, {-158, -66, 5, 1}, {60, 150, 60, 1.1}};
   /** How a whale's body goes, from her nose: z, half as wide, up, down. */
   private static final double[][] BODY = {{48, 1.6, 1.2, .6}, {46, 4.6, 2.4, 2.8}, {42, 6.6, 3.8, 5}, {36, 8.4, 5.2, 7.4}, {28, 10, 6.6, 9.2}, {18, 10.8, 7.8, 10}, {8, 10.6, 8.2, 9.4}, {-2, 9.4, 7.8, 7.8}, {-12, 7.4, 6.6, 5.8}, {-22, 5.2, 5, 4}, {-31, 3.2, 3.6, 2.6}, {-39, 1.7, 2.6, 1.8}, {-45, 1.1, 1.6, 1.2}};

   private GateA7Shapes() {
   }

   static void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> hall(s);
         case "mother" -> whale(s, GateA7Paths.SIZE[3], 2, 26);
         case "kin" -> whale(s, GateA7Paths.SIZE[0], 1.5, 18);
         case "chain" -> chain(s);
         case "rope" -> {
            s.blocksAt(0, 0, 0, 0);
            for (int i = 0; i < STRANDS; i++) {
               s.bone("r" + i, "root", v(0, 0, 0));
               s.box(-.07, -.07, 0, .07, .07, 1.04, i % 2 == 0 ? ROPE : ROPED);
            }
         }
         case "pin" -> pin(s);
         case "brow" -> brow(s);
         case "iron" -> iron(s);
         case "cask" -> {
            s.blocksAt(0, 0, 0, 0);
            s.bone("cask", "root", v(0, 1.1, 0));
            cask(s, 0, 1.1, 0, v(1, 0, 0), 1.05, 2.5);
         }
         case "anchor" -> anchor(s);
         case "bottle" -> bottle(s);
         case "coat" -> coat(s);
         default -> GateA7Bodies.carve(name, s);
      }
   }

   // ================================================================ the whales

   private static double[] skin(double ring, double a) {
      double f = Math.max(0, Math.min(BODY.length - 1.001, ring));
      int i = (int)f;
      f -= i;
      double[] p = BODY[i], q = BODY[i + 1];
      double r = p[1] + (q[1] - p[1]) * f, up = p[2] + (q[2] - p[2]) * f, down = p[3] + (q[3] - p[3]) * f, c = Math.cos(a), t = Math.sin(a);
      return v(c * r, t > 0 ? t * up : t * down, p[0] + (q[0] - p[0]) * f);
   }

   /** The bone a place along her belongs to: whale, rear, stock. */
   private static String part(double z) {
      return z > 0 ? "whale" : z > -22 ? "rear" : "stock";
   }

   /** Bones: whale (all of her) with rear, stock, fluke behind one another; finL, finR with tipL, tipR; lidL, lidR; band. */
   private static void whale(SculptProps s, double k, double fine, int round) {
      s.at(0, 0, 0, 0, k * 16);
      s.bone("whale", "root", v(0, 0, 0));
      s.bone("rear", "whale", v(0, 0, 0));
      s.bone("stock", "rear", v(0, .4, -22));
      s.bone("fluke", "stock", v(0, .2, -42));
      int rings = (int)((BODY.length - 1) * fine);
      for (int i = 0; i < rings; i++) {
         double s0 = i / fine, s1 = (i + 1.06) / fine;
         s.bone(part(skin((s0 + s1) / 2, 0)[2]), "root", null);
         for (int n = 0; n < round; n++) {
            double a0 = Math.PI * 2 * n / round, a1 = Math.PI * 2 * (n + 1) / round, am = (a0 + a1) / 2, down = Math.sin(am);
            double[] p = skin(s0, am), q = skin(s1, am), e = skin((s0 + s1) / 2, a0), f = skin((s0 + s1) / 2, a1), w = sub(f, e);
            Sculpt.Mat m = down < -.34 && s0 < 7.6 ? (n & 1) == 0 && s0 > .8 ? PLEAT : BELLY : down < .3 ? SKINM : SKINT;
            s.bar(p, q, sub(e, f), Math.sqrt(Sculpt.dot(w, w)) * 1.07, m == PLEAT ? .4 : .9, m);
         }
      }
      s.bone("whale", "root", null);
      s.disc(v(0, .2, 47.6), v(0, 0, 1), 1.6, 1.4, 5, SKINT);
      for (int d = -1; d <= 1; d += 2) {
         String side = d < 0 ? "R" : "L";
         for (int i = 0; i < 9; i++) {
            double t = i / 9.0, u = (i + 1.1) / 9.0, a = -.12 - .22 * Math.sin(t * 2.8), b = -.12 - .22 * Math.sin(u * 2.8);
            double[] p = skin(.3 + t * 3.1, d > 0 ? a : Math.PI - a), q = skin(.3 + u * 3.1, d > 0 ? b : Math.PI - b);
            s.limb(v(p[0] * 1.045, p[1] * 1.03, p[2]), v(q[0] * 1.045, q[1] * 1.03, q[2]), .55, EYED);
         }
         double a = -.16;
         double[] p = skin(3.55, d > 0 ? a : Math.PI - a), out = v(d, -.1, .12);
         s.disc(v(p[0] * 1.03, p[1], p[2]), out, 1.45, .8, 8, SKINT);
         s.disc(v(p[0] * 1.065, p[1], p[2]), out, 1.0, .7, 8, EYEW);
         s.disc(v(p[0] * 1.10, p[1], p[2]), out, .62, .6, 6, EYED);
         s.box(p[0] * 1.142 - .12, p[1] + .16, p[2] + .1, p[0] * 1.142 + .12, p[1] + .44, p[2] + .38, STARG);
         s.bar(v(p[0] * 1.07, p[1] + 1.2, p[2] - 1.7), v(p[0] * 1.07, p[1] + 1.3, p[2] + 1.6), v(0, 1, 0), .7, 1.1, SKINT);
         s.bone("lid" + side, "whale", v(p[0] * 1.1, p[1] + 1.1, p[2]));
         s.bar(v(p[0] * 1.115, p[1] + 1.1, p[2]), v(p[0] * 1.115, p[1] - 1.0, p[2]), v(0, 0, 1), 2.1, .8, SKINM);
         fin(s, d, side);
         s.bone("fluke", "stock", null);
         double[][] fl = {{0, 0, -44, 4}, {6, .5, -47.5, 6}, {12, 1.2, -52, 4.6}, {17, 2.4, -57, 1.8}};
         for (int i = 0; i + 1 < fl.length; i++) {
            double[] f = fl[i], h = fl[i + 1];
            s.bar(v(d * f[0], f[1], f[2]), v(d * h[0], h[1], h[2]), v(0, 0, 1), (f[3] + h[3]) * .55, .8, SKINT);
            s.limb(v(d * f[0], f[1], f[2] - f[3] * .6), v(d * h[0], h[1], h[2] - h[3] * .5), .3, GREENL);
         }
         s.bone("whale", "root", null);
      }
      // knobs on her head like a sprinkle of stars, and a road of light along her side
      int n = k > .6 ? 130 : 54;
      for (int i = 0; i < n; i++) {
         for (int d = -1; d <= 1; d += 2) {
            double along = i % 3 == 0 ? 3.6 * hash(i, d + 3, 5) : 11.4 * (i + hash(i, d + 3, 5)) / n, a = i % 3 == 0 ? .35 + 1.1 * hash(i, d + 3, 6) : .06 + .24 * Math.sin(along * 1.1) + .16 * (hash(i, d + 3, 7) - .5);
            double size = (i % 3 == 0 ? .30 : .36) * (.6 + hash(i, d + 3, 8));
            double[] p = skin(along, d > 0 ? a : Math.PI - a);
            s.bone(part(p[2]), "root", null);
            s.box(p[0] * 1.05 - size / 2, p[1] * 1.05 - size / 2, p[2] - size, p[0] * 1.05 + size / 2, p[1] * 1.05 + size / 2, p[2] + size, i % 7 == 0 ? VIOL : STARG);
         }
      }
      s.bone("rear", "whale", null);
      s.shard(v(0, 5.6, -13), v(0, 10, -20), 2.6, SKINT);
      // the band and its harness: round her, never in her
      s.bone("band", "whale", v(0, 0, 2));
      for (int j = 0; j < 2; j++) {
         for (int i = 0; i < 24; i++) {
            double at = 5.9 + j * .9, a0 = Math.PI * 2 * i / 24, a1 = Math.PI * 2 * (i + 1.05) / 24;
            double[] p = skin(at, a0), q = skin(at, a1);
            s.bar(v(p[0] * 1.08, p[1] * 1.08, p[2]), v(q[0] * 1.08, q[1] * 1.08, q[2]), v(0, 0, 1), 1.5, .7, i % 6 == 0 ? IRONL : i % 2 == 0 ? IRONW : ROPED);
            if (j == 0 && i % 3 == 0) {
               double[] u = skin(6.8, a0);
               s.bar(v(p[0] * 1.08, p[1] * 1.08, p[2]), v(u[0] * 1.08, u[1] * 1.08, u[2]), sub(q, p), .9, .5, IRONW);
            }
         }
      }
      s.ring(v(k > .6 ? -6.4 : 0, k > .6 ? -7.8 : -9.4, 1), v(0, 0, 1), 1.3, .5, .5, 8, IRONL, 0);
   }

   private static void fin(SculptProps s, int d, String side) {
      double[][] fin = {{9.4, -4.5, 25, 6.4}, {17, -8.5, 20, 6.2}, {25, -11, 13, 5}, {32, -11.4, 5, 3.4}, {36, -10, -1, 1.4}};
      s.bone("fin" + side, "whale", v(d * 9, -4.2, 24));
      for (int i = 0; i + 1 < fin.length; i++) {
         if (i == 2) {
            s.bone("tip" + side, "fin" + side, v(d * 25, -11, 13));
         }
         double[] f = fin[i], h = fin[i + 1];
         for (int e = 0; e < 3; e++) {
            double o0 = (e - 1) * f[3] * .5, o1 = (e - 1) * h[3] * .5;
            s.bar(v(d * f[0], f[1], f[2] + o0), v(d * h[0] * 1.01, h[1], h[2] + o1), v(0, 0, 1), f[3] * .5, e == 1 ? 1.3 : .8, e == 2 ? SKINT : SKINM);
         }
         s.limb(v(d * f[0], f[1], f[2] + f[3] * .78), v(d * h[0], h[1], h[2] + h[3] * .78), .36, GREENL);
      }
   }

   // ================================================================ things

   /** Links k0 to k43, each made at the origin along z; the art lays them from place to place. */
   private static void chain(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      for (int i = 0; i < LINKS; i++) {
         s.bone("k" + i, "root", v(0, 0, 0));
         double w = .3, t = .17;
         boolean flat = i % 2 == 0;
         for (int d = -1; d <= 1; d += 2) {
            double x = flat ? d * w : 0, y = flat ? 0 : d * w;
            s.box(x - t / 2, y - t / 2, -.1, x + t / 2, y + t / 2, 1.1, i % 5 == 0 ? IRONW : IRONL);
            double z = d < 0 ? -.1 : 1.1;
            s.box(flat ? -w : -t / 2, flat ? -t / 2 : -w, z - t / 2, flat ? w : t / 2, flat ? t / 2 : w, z + t / 2, IRONL);
         }
      }
   }

   static void cask(SculptProps s, double x, double y, double z, double[] axis, double r, double l) {
      axis = norm(axis);
      double[] u = norm(cross(Math.abs(axis[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), axis)), q = cross(axis, u);
      int n = 12;
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2 * i / n, c = Math.cos(a), t = Math.sin(a);
         double[] out = v(u[0] * c + q[0] * t, u[1] * c + q[1] * t, u[2] * c + q[2] * t), side = cross(axis, out);
         for (int d = -1; d <= 1; d += 2) {
            // staves that belly out
            double[] mid = v(x + out[0] * r, y + out[1] * r, z + out[2] * r), end = v(x + out[0] * r * .84 + axis[0] * d * l / 2, y + out[1] * r * .84 + axis[1] * d * l / 2, z + out[2] * r * .84 + axis[2] * d * l / 2);
            s.bar(mid, end, side, r * .56, r * .12, i % 3 == 0 ? WOODD : WOODC);
         }
      }
      for (int d = -1; d <= 1; d += 2) {
         double[] e = v(x + axis[0] * d * l * .44, y + axis[1] * d * l * .44, z + axis[2] * d * l * .44);
         s.disc(e, axis, r * .82, l * .04, 6, WOODD);
         s.ring(v(x + axis[0] * d * l * .4, y + axis[1] * d * l * .4, z + axis[2] * d * l * .4), axis, r * .92, r * .1, l * .08, 12, IRONW, 0);
         s.ring(v(x + axis[0] * d * l * .17, y + axis[1] * d * l * .17, z + axis[2] * d * l * .17), axis, r * 1.02, r * .1, l * .07, 12, IRONW, 0);
      }
   }

   /** The green pin in its iron, and the light round it on the deck. */
   private static void pin(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("foot", "root", v(0, 0, 0));
      s.disc(v(0, .12, 0), v(0, 1, 0), .62, .24, 6, IRONW);
      s.disc(v(0, .34, 0), v(0, 1, 0), .42, .3, 6, IRONL);
      s.ring(v(0, .62, 0), v(1, 0, 0), .34, .14, .2, 10, IRONL, 0);
      s.bone("pin", "root", v(0, .3, 0));
      s.limb(v(0, .2, 0), v(0, 1.5, 0), .2, HOTG);
      s.disc(v(0, 1.55, 0), v(0, 1, 0), .3, .18, 6, HOTG);
      s.ring(v(0, 1.92, 0), v(0, 0, 1), .26, .1, .1, 10, HOTG, 0);
      s.bone("ring", "root", v(0, 0, 0));
      s.ring(v(0, .05, 0), v(0, 1, 0), 1.5, .12, .05, 22, GREENL, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.bar(v(Math.cos(a) * 1.0, .05, Math.sin(a) * 1.0), v(Math.cos(a) * 1.34, .05, Math.sin(a) * 1.34), v(-Math.sin(a), 0, Math.cos(a)), .12, .05, GREENL);
      }
   }

   private static void brow(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("ring", "root", v(0, 0, 0));
      s.ring(v(0, .05, 0), v(0, 1, 0), 1.7, .16, .05, 24, GREENL, 0);
      s.ring(v(0, .05, 0), v(0, 1, 0), 1.25, .07, .05, 18, STARG, 0);
      s.bone("motes", "root", v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double a = i * 2.4, r = .4 + 1.1 * hash(i, 1, 21), y = .3 + 2.6 * hash(i, 2, 21), w = .05 + .05 * hash(i, 3, 21);
         s.box(Math.cos(a) * r - w, y - w, Math.sin(a) * r - w, Math.cos(a) * r + w, y + w, Math.sin(a) * r + w, i % 4 == 0 ? VIOL : STARG);
      }
   }

   /** One of his irons: made along z, its point at +z, its middle at the pivot. */
   private static void iron(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("iron", "root", v(0, 0, 0));
      iron(s, v(0, 0, -3), v(0, 0, 3.6), 1);
   }

   static void iron(SculptProps s, double[] from, double[] to, double k) {
      double[] d = sub(to, from), f = norm(d), side = norm(cross(Math.abs(f[1]) > .9 ? v(1, 0, 0) : v(0, 1, 0), f));
      double[] neck = mix(from, to, .74), barb = mix(from, to, .88);
      s.limb(from, mix(from, to, .7), .2 * k, WOODD);
      s.limb(mix(from, to, .68), barb, .13 * k, IRONL);
      s.shard(mix(from, to, .84), to, .42 * k, IRONL);
      for (int e = -1; e <= 1; e += 2) {
         s.limb(barb, v(neck[0] + side[0] * .46 * k * e, neck[1] + side[1] * .46 * k * e, neck[2] + side[2] * .46 * k * e), .13 * k, IRONL);
      }
      for (int i = 0; i < 4; i++) {
         s.ring(mix(from, to, .6 + i * .03), f, .16 * k, .08 * k, .16 * k, 7, i % 2 == 0 ? ROPE : ROPED, 0);
      }
   }

   /** The capstan's head and bars; its foot is real blocks. */
   private static void anchor(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("bars", "root", v(0, 1.4, 0));
      s.disc(v(0, 2.2, 0), v(0, 1, 0), 1.0, .5, 8, WOODD);
      s.ring(v(0, 2.2, 0), v(0, 1, 0), 1.06, .12, .3, 14, IRONW, 0);
      for (int i = 0; i < 6; i++) {
         double a = Math.PI * i / 3;
         s.limb(v(Math.cos(a) * .7, 2.2, Math.sin(a) * .7), v(Math.cos(a) * 2.7, 2.25, Math.sin(a) * 2.7), .2, WOODC);
      }
      for (int i = 0; i < 5; i++) {
         s.ring(v(0, .5 + i * .28, 0), v(0, 1, 0), .92 - .05 * Math.abs(i - 2), .2, .24, 14, i % 2 == 0 ? IRONL : IRONW, 0);
      }
      s.bone("glow", "root", v(0, 0, 0));
      s.ring(v(0, .05, 0), v(0, 1, 0), 3.0, .1, .05, 28, GREENL, 0);
      for (int i = 0; i < 6; i++) {
         double a = i * 1.047 + .3;
         s.bone("crack" + i, "bars", v(0, 1.4, 0));
         s.shard(v(Math.cos(a) * .6, 1.0 + .2 * i, Math.sin(a) * .6), v(Math.cos(a) * 1.25, 1.2 + .2 * i, Math.sin(a) * 1.25), .2, AMBER);
      }
   }

   private static void bottle(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("glass", "root", v(0, 0, 0));
      for (int i = 0; i < 8; i++) {
         double a = Math.PI * i / 4;
         s.bar(v(Math.cos(a) * .16, .02, Math.sin(a) * .16), v(Math.cos(a) * .16, .3, Math.sin(a) * .16), v(-Math.sin(a), 0, Math.cos(a)), .06, .02, GLASSG);
         s.bar(v(Math.cos(a) * .15, .3, Math.sin(a) * .15), v(Math.cos(a) * .06, .42, Math.sin(a) * .06), v(-Math.sin(a), 0, Math.cos(a)), .06, .02, GLASSG);
      }
      s.disc(v(0, .02, 0), v(0, 1, 0), .16, .03, 6, GLASSG);
      s.ring(v(0, .46, 0), v(0, 1, 0), .06, .02, .1, 8, GLASSG, 0);
      s.bone("cork", "root", v(0, .5, 0));
      s.disc(v(0, .54, 0), v(0, 1, 0), .055, .12, 5, CORKM);
      s.bone("spark", "root", v(0, .18, 0));
      s.box(-.035, .145, -.035, .035, .215, .035, HOTG);
   }

   /** What is left of him: a coat, folded down on itself, a hat, and the iron beside it. */
   private static void coat(SculptProps s) {
      s.at(0, 0, 0, 0, 1.12);
      s.bone("coat", "root", v(0, 0, 0));
      for (int i = 0; i < 16; i++) {
         double a = Math.PI * 2 * i / 16, c = Math.cos(a), t = Math.sin(a), r = 17 + 6 * hash(i, 3, 31);
         s.bar(v(c * 5, 9, t * 5), v(c * r, .8, t * r * .8), v(-t, 0, c), 8, 1.6, i % 3 == 0 ? OILE : OILC);
      }
      s.box(-9, 4, -7, 9, 11, 6, OILC);
      s.disc(v(2, 13, 1), norm(v(.12, 1, .1)), 16, 1.8, 9, OILC);
      s.disc(v(2.4, 16.5, 1.4), norm(v(.12, 1, .1)), 9, 6, 7, OILC);
      s.blocksAt(0, 0, 0, 0);
      iron(s, v(-2.6, .2, -4), v(-1.9, .24, 4.4), 1.3);
   }

   // ================================================================ the hall

   private static void hall(SculptProps s) {
      s.blocksAt(0, 0, 0, 0);
      s.bone("sea", "root", v(0, -9, 0));
      // under everything one floor of cloud, in slabs, so that no gap shows the depth
      for (int x = -6; x < 6; x++) {
         for (int z = -6; z < 6; z++) {
            double r = Math.hypot(x + .5, z + .5);
            if (r < 6.3) {
               double y = -9.4 + 1.1 * hash(x, z, 41);
               s.box(x * 42 - 1, y - 2, z * 42 - 1, x * 42 + 43, y, z * 42 + 43, hash(x, z, 42) < .5 ? CLOUDD : CLOUD);
            }
         }
      }
      for (int i = 0; i < HEAPS; i++) {
         double[] h = heap(i);
         s.bone("h" + i, "sea", v(h[0], -9, h[1]));
         for (int j = 0; j < 6; j++) {
            // billows: round, one shouldering the next, paler towards the crown
            double r = h[2] * (.18 + .36 * hash(i, j, 43)), a = j * 1.05 + hash(i, j, 45) * 6.3, o = j == 0 ? 0 : h[2] * (.45 + .4 * hash(i, j, 46)), x = h[0] + Math.cos(a) * o, z = h[1] + Math.sin(a) * o;
            double top = -7.6 + 1.5 * hash(i, j, 47) + (h[3] > 130 ? 6 * hash(i, 2, 48) * hash(i, j, 49) : 0), foot = -10.6;
            for (int l = 0; l < 4; l++) {
               double y = foot + (top - foot) * new double[]{.42, .72, .9, 1}[l], turn = a + l * .5;
               s.disc(v(x + .12 * r * Math.cos(turn), y - .9, z + .12 * r * Math.sin(turn)), v(0, 1, 0), r * new double[]{1.16, 1, .74, .36}[l], 1.8, 4, BILLOW[l]);
            }
         }
      }
      for (int i = 0; i < FAR; i++) {
         double[] f = FLEET[i];
         s.at(f[0], -1, f[1], f[2], f[3] * 16);
         s.bone("far" + i, "sea", v(0, 0, 0));
         ship(s, i);
      }
      s.blocksAt(0, 0, 0, 0);
      rigging(s);
   }

   /** Where a heap of cloud lies: x, z, how large, how far off. */
   static double[] heap(int i) {
      double a = i * 2.39996, r = 16 + 224 * Math.pow((i + .5) / HEAPS, .62);
      return new double[]{Math.cos(a) * r, Math.sin(a) * r, 13 + 13 * hash(i, 1, 40) + r * .05, r};
   }

   /** A black ship far out. */
   private static void ship(SculptProps s, int seed) {
      double l = 22;
      for (int i = 0; i < 12; i++) {
         double t = i / 11.0, z = -l + 2 * l * t, wide = 6.2 * Math.pow(Math.sin(Math.PI * (.12 + .8 * t)), .6), rise = 2.2 * Math.pow(Math.abs(t - .45) * 1.9, 3);
         for (int d = -1; d <= 1; d += 2) {
            s.bar(v(d * wide, rise + 1, z), v(d * wide * .82, rise - 4.6, z), v(0, 0, 1), 4.2, .5, i % 4 == 0 ? HULLT : HULL);
            s.bar(v(d * wide * .82, rise - 4.4, z), v(d * .4, rise - 8, z), v(0, 0, 1), 4.2, .5, HULL);
            if (i % 3 == 1) {
               s.box(d * wide * 1.0 - .3, rise - 2.7, z - .4, d * wide * 1.0 + .3, rise - 1.8, z + .4, AMBER);
            }
         }
         s.box(-wide, rise - .9, z - 2.1, wide, rise - .6, z + 2.1, HULLT);
      }
      s.limb(v(0, 1.6, -l), v(0, 6, -l - 9), .5, HULLT);
      for (int m = 0; m < 3; m++) {
         double z = -12 + m * 12, h = m == 1 ? 34 : 28;
         s.limb(v(0, -1, z), v(0, h + 4, z - .6), .7, HULLT);
         for (int q = 0; q < 3; q++) {
            double y = h * (.42 + q * .25), w = 11 - q * 2.6;
            s.limb(v(-w, y, z + .6), v(w, y, z + .6), .36, HULLT);
            for (int e = 0; e < 3; e++) {
               double x0 = -w + 1 + e * (2 * w - 2) / 3, x1 = x0 + (2 * w - 2) / 3 + .1, d = .5 + .25 * hash(e, q, seed);
               s.box(x0, y - 1.3 - d * .3, z + .2, x1, y - .2, z + 1.5, SAIL);
            }
         }
         s.box(-.35, h * .42 - 3.4, z + .8, .35, h * .42 - 2.6, z + 1.5, AMBER);
      }
      s.box(-3.4, .6, l - 8, 3.4, 4.2, l - 1.5, HULLT);
      for (int d = -1; d <= 1; d++) {
         s.box(d * 2 - .5, 2, l - 1.5, d * 2 + .5, 3.1, l - 1.3, AMBER);
      }
   }

   /** Shrouds with their steps on the Longreach ("rig"), and in both arrangements ("a", "b") those of the other ships and the ropes between them (h0 to h5, which slacken and tighten). */
   private static void rigging(SculptProps s) {
      s.bone("rig", "root", v(0, 0, 0));
      for (int z : new int[]{-14, 14}) {
         for (int d = -1; d <= 1; d += 2) {
            shrouds(s, v(d * 14, 1.5, z), v(d * .8, 27, z), v(0, 0, 1), 3.4, 5, 15, .13);
         }
      }
      // stays from mast to mast, and from the foremast to the bowsprit
      s.tube(v(0, 48, -14), v(0, 44, 14), 1.6, .14, ROPED);
      s.tube(v(0, 28, -28), v(0, 40, -14), 1.0, .14, ROPED);
      s.tube(v(0, 45, 14), v(0, 7, 48), 1.4, .16, ROPED);
      s.tube(v(0, 32, 14), v(0, 5, 42), 1.0, .14, ROPED);
      for (int arrangement = 0; arrangement < 2; arrangement++) {
         String on = arrangement == 0 ? "a" : "b";
         s.bone(on, "root", v(0, 0, 0));
         for (int slot = 0; slot < 3; slot++) {
            int[] place = GateA7Place.SLOTS[slot];
            int m = GateA7Place.SHIPS[arrangement][slot] == GateA7Place.ROPEWALK ? 3 : -3;
            for (int z : new int[]{11, -9}) {
               for (int d = -1; d <= 1; d += 2) {
                  double top = z == 11 ? 19 : 16;
                  double[] a = GateA7Place.out(place, arrangement, d * 8, 1.4, z), b = GateA7Place.out(place, arrangement, m, top, z), c = GateA7Place.out(place, arrangement, 0, 0, z + 1), o = GateA7Place.out(place, arrangement, 0, 0, z);
                  shrouds(s, a, b, sub(c, o), 2, 3, 9, .11);
               }
            }
         }
         double x = arrangement == 0 ? 1 : -1;
         double[][][] ropes = {{{-42, 2, 27}, {-15, 1, 22}}, {{-42, 0, -14}, {-15, 1, -8}}, {{-42, 2, 19}, {-42, 0, -3}}, {{-34, 0, -26}, {-14, 1, -54}}, {{-14, 1, 30}, {-7, -1, 62}}, {{14, 1, 30}, {8, -1, 62}}};
         for (int i = 0; i < ropes.length; i++) {
            double[] p = ropes[i][0], q = ropes[i][1];
            if (i == 3) {
               continue;
            }
            s.bone(on + "h" + i, on, v(x * (p[0] + q[0]) / 2, (p[1] + q[1]) / 2, (p[2] + q[2]) / 2));
            s.tube(v(x * p[0], p[1], p[2]), v(x * q[0], q[1], q[2]), 2.4, .24, ROPE);
         }
      }
   }

   /** Ropes that run together up a mast from the rail, with steps between them. */
   private static void shrouds(SculptProps s, double[] foot, double[] top, double[] along, double half, int ropes, int steps, double thick) {
      along = norm(along);
      for (int i = 0; i < ropes; i++) {
         double o = -half + 2 * half * i / (ropes - 1);
         s.limb(v(foot[0] + along[0] * o, foot[1], foot[2] + along[2] * o), v(top[0] + along[0] * o * .12, top[1], top[2] + along[2] * o * .12), thick, ROPED);
      }
      for (int k = 1; k <= steps; k++) {
         double t = k / (steps + 2.0), o = half * (1 - .88 * t);
         double[] p = mix(foot, top, t);
         s.limb(v(p[0] - along[0] * o, p[1], p[2] - along[2] * o), v(p[0] + along[0] * o, p[1], p[2] + along[2] * o), thick * .7, ROPE);
      }
   }
}
