package com.sololeveling;

import static com.sololeveling.Sculpt.*;

/** The drakes of the Bleeding Pens, carved on the joints of {@link Floor15Rig}. Measured in blocks, facing +z, their left +x. */
final class Floor15Drakes {
   static final Mat HIDE = mat(CRYSTAL, 0, .8, 0x1d2430, 0x181e29, 0x232c3b, 0x151a24), PLATE = mat(CRYSTAL, 0, .9, 0x2a3950, 0x233146, 0x32445e, 0x1f2a3c), BELLY = mat(CLOTH, 0, .1, 0x333846, 0x2b303d, 0x3c4251),
      PLUM = mat(CLOTH, .1, .1, 0x4a2946, 0x40233d, 0x553050), PLUM2 = mat(CLOTH, .1, .1, 0x5a3355, 0x4f2c4a, 0x643a5e), BONES = mat(CRYSTAL, 0, .6, 0x222a38, 0x1c2330, 0x2a3445), CLAW = mat(CRYSTAL, 0, .8, 0x8b8474, 0x7a7466, 0x9d9684),
      SCAR = mat(METAL, 0, .4, 0x9aa3ae, 0x8b949f, 0xaab3bd), PALEEYE = mat(GLOW, 3.5, 0, 0xf2d27a), PUPIL = mat(GLOW, .6, 0, 0x14100a), GUM = mat(CLOTH, 0, .3, 0x4a2330, 0x3e1d28), FLAME = mat(GLOW, 2.5, 0, 0x9a4cff),
      VEIN = mat(GLOW, 1.6, 0, 0xa764ff);
   private static final Mat CANVAS = Floor15Shapes.CANVAS, SEAM = Floor15Shapes.SEAM, DANGER = Floor15Shapes.DANGER, FAIR = Floor15Shapes.FAIR;
   private static final double[] UP = v(0, 1, 0), X = v(1, 0, 0);

   private final SculptProps s;
   private final Floor15Rig.Frame f;
   private final double g;
   /** How thick the neck begins and ends, as shares of the girth. */
   private double neckFrom = .44, neckTo = .25, spines = 1;
   private boolean mother;

   private Floor15Drakes(SculptProps s, Floor15Rig.Frame f) {
      this.s = s;
      this.f = f;
      this.g = f.girth;
   }

   static void make(String name, SculptProps s) {
      switch (name) {
         case "mother" -> new Floor15Drakes(s, Floor15Rig.MOTHER).mother();
         case "tapped" -> new Floor15Drakes(s, Floor15Rig.TAPPED).tapped();
         case "beater" -> new Floor15Drakes(s, Floor15Rig.BEATER).beater();
         case "eyas" -> new Floor15Drakes(s, Floor15Rig.EYAS).eyas();
         case "hung" -> new Floor15Drakes(s, Floor15Rig.HUNG).hung();
         default -> {
         }
      }
   }

   private static double[] add(double[] p, double x, double y, double z) {
      return v(p[0] + x, p[1] + y, p[2] + z);
   }

   private static double lerp(double a, double b, double t) {
      return a + (b - a) * t;
   }

   /** An eight-sided length of body: wide, high. */
   private void oct(double[] a, double[] b, double w, double h, Mat m) {
      this.s.bar(a, b, X, w, h * .52, m);
      this.s.bar(a, b, X, w * .56, h, m);
      this.s.bar(a, b, X, w * .82, h * .8, m);
   }

   private void bone(String name, String parent) {
      double[] at = this.f.pivot.get(name);
      this.s.bone(name, parent == null ? this.f.parent.get(name) : parent, at == null ? v(0, 0, 0) : at);
   }

   // ---------------------------------------------------------------- what all share

   private double front() {
      return this.f.neck[0][2] + .1 * this.g;
   }

   private double back() {
      return this.f.tail[0][2] - .06 * this.g;
   }

   private static final double[] WIDE = {.46, .62, .74, .8, .88, .97, 1, .84}, HIGH = {.5, .64, .73, .8, .9, 1.02, 1.04, .84};

   /** The middle of the body at a share of the way from tail to neck, and how wide and high it is there. */
   private double[] hull(double t) {
      double y = lerp(this.f.tail[0][1], this.f.neck[0][1], t) - .14 * this.g - .08 * this.g * Math.sin(Math.PI * t), at = t * 8 - .5;
      int i = Math.clamp((int)Math.floor(at), 0, 6);
      double u = Math.clamp(at - i, 0, 1);
      return new double[] {y, lerp(WIDE[i], WIDE[i + 1], u) * this.g, lerp(HIGH[i], HIGH[i + 1], u) * this.g, lerp(this.back(), this.front(), t)};
   }

   private void body() {
      this.bone("whole", null);
      this.bone("body", null);
      for (int i = 0; i < 8; i++) {
         double[] h = this.hull((i + .5) / 8), a = this.hull(i / 8.0), b = this.hull((i + 1) / 8.0);
         this.oct(v(0, a[0], a[3] - .02 * this.g), v(0, b[0], b[3] + .02 * this.g), h[1], h[2], HIDE);
         // the belly's plates overlap from throat to tail
         this.s.bar(v(0, a[0] - h[2] * .5, a[3] - .05 * this.g), v(0, b[0] - h[2] * .54, b[3]), X, h[1] * .5, .06 * this.g, BELLY);
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int row = 0; row < 3; row++) {
            double a = Math.toRadians(52 - 37 * row);
            int n = row == 1 ? 7 : 6;
            for (int i = 0; i < n; i++) {
               double t = .93 - (i + (row == 1 ? 0 : .5)) * .85 / n;
               double[] p = this.hull(t), q = this.hull(Math.max(0, t - .17));
               double cx = Math.cos(a), sy = Math.sin(a);
               double[] from = v(side * cx * p[1] * .49, p[0] + sy * p[2] * .49, p[3]), to = v(side * cx * (q[1] * .5 + .045 * this.g), q[0] + sy * (q[2] * .5 + .045 * this.g), q[3]);
               this.s.bar(from, to, v(-side * sy, cx, 0), (.27 - .02 * i) * this.g, .05 * this.g, PLATE);
            }
         }
      }
      int n = (int)Math.round(7 * this.spines) + 2;
      for (int i = 0; i < n; i++) {
         double t = .97 - i * .95 / (n - 1);
         double[] p = this.hull(t);
         double tall = (.2 + .12 * Math.sin(Math.PI * Math.min(1, t * 1.1))) * this.g * (i % 2 == 0 ? 1 : .72);
         this.s.shard(v(0, p[0] + p[2] * .46, p[3]), v(0, p[0] + p[2] * .46 + tall, p[3] - tall * .9), .1 * this.g, i % 2 == 0 ? PLATE : BONES);
      }
      this.necks();
      this.tails();
      this.head();
   }

   private double[] joint(int i) {
      return i < this.f.neck.length ? this.f.neck[i] : this.f.head;
   }

   private void necks() {
      int n = this.f.neck.length;
      for (int i = 0; i < n; i++) {
         this.bone("n" + i, null);
         double w = lerp(this.neckFrom, this.neckTo, i / (double)n) * this.g, w2 = lerp(this.neckFrom, this.neckTo, (i + 1) / (double)n) * this.g;
         double[] a = this.joint(i), b = this.joint(i + 1), mid = mix(a, b, .5), d = norm(sub(b, a)), back = cross(d, X);
         if (back[1] < 0) {
            back = v(-back[0], -back[1], -back[2]);
         }
         this.oct(mix(a, b, -.16), mix(a, b, .54), w, w * 1.06, HIDE);
         this.oct(mix(a, b, .46), mix(a, b, 1.12), w2, w2 * 1.06, HIDE);
         // throat plates
         for (int k = 0; k < 3; k++) {
            double[] p = mix(a, b, k / 3.0), q = mix(a, b, (k + 1.25) / 3.0);
            double r = lerp(w, w2, (k + .5) / 3) * .52;
            this.s.bar(v(0, p[1] - back[1] * r, p[2] - back[2] * r), v(0, q[1] - back[1] * r * 1.08, q[2] - back[2] * r * 1.08), X, r * 1.1, .05 * this.g, BELLY);
         }
         for (int k = 0; k < 2; k++) {
            double[] p = mix(a, b, .25 + .5 * k);
            double r = lerp(w, w2, .25 + .5 * k) * .5, tall = (.15 - .02 * i) * this.g * this.spines;
            this.s.shard(v(0, p[1] + back[1] * r, p[2] + back[2] * r), v(0, p[1] + back[1] * (r + tall) - d[1] * tall, p[2] + back[2] * (r + tall) - d[2] * tall), .07 * this.g, PLATE);
            for (int side = -1; side <= 1; side += 2) {
               double[] q = mix(a, b, Math.min(1, .55 + .5 * k));
               this.s.bar(v(side * r * .94, p[1], p[2]), v(side * (r + .02 * this.g), q[1], q[2]), back, r * 1.0, .04 * this.g, PLATE);
            }
         }
         // violet that shows down the throat when it is furious, or about to breathe
         this.s.bone("th" + i, "n" + i, a);
         double r = (w + w2) * .25;
         for (int k = 0; k < 3; k++) {
            double[] p = mix(a, b, k / 3.0 + .06), q = mix(a, b, k / 3.0 + .27);
            double out = r * 1.13;
            this.s.bar(v(0, p[1] - back[1] * out, p[2] - back[2] * out), v(0, q[1] - back[1] * out, q[2] - back[2] * out), X, r * .66, .05 * this.g, VEIN);
            for (int side = -1; side <= 1; side += 2) {
               this.s.bar(v(side * r * .95, p[1] - back[1] * r * .5, p[2] - back[2] * r * .5), v(side * r * 1.0, q[1], q[2]), back, .035 * this.g, .06 * this.g, VEIN);
            }
         }
      }
   }

   private void tails() {
      int n = this.f.tail.length;
      for (int i = 0; i < n; i++) {
         this.bone("t" + i, null);
         double[] a = this.f.tail[i], b = i + 1 < n ? this.f.tail[i + 1] : this.f.tip;
         double w = lerp(.44, .07, i / (double)n) * this.g, w2 = lerp(.44, .07, (i + 1) / (double)n) * this.g;
         this.oct(mix(a, b, -.14), mix(a, b, .54), w, w, HIDE);
         this.oct(mix(a, b, .46), mix(a, b, 1.08), w2 * 1.1, w2 * 1.1, HIDE);
         this.s.bar(v(0, a[1] - w * .48, a[2]), v(0, b[1] - w2 * .54, b[2]), X, w * .6, .04 * this.g, BELLY);
         for (int k = 0; k < 2; k++) {
            double[] p = mix(a, b, .2 + .5 * k);
            double r = lerp(w, w2, .2 + .5 * k) * .5, tall = (.15 - .015 * i) * this.g * this.spines;
            this.s.shard(v(0, p[1] + r * .9, p[2]), v(0, p[1] + r + tall * .8, p[2] - tall), .06 * this.g, PLATE);
         }
      }
      // it ends in a blade like a leaf
      double[] t = this.f.tip;
      double l = .3 * this.g;
      this.s.bar(add(t, 0, 0, l * .3), add(t, 0, 0, -l), X, l * .3, .03 * this.g, PLATE);
      for (int side = -1; side <= 1; side += 2) {
         this.s.bar(add(t, 0, 0, l * .1), add(t, side * l * .5, 0, -l * .35), UP, .025 * this.g, l * .3, PLUM);
         this.s.bar(add(t, side * l * .5, 0, -l * .3), add(t, 0, 0, -l * 1.1), UP, .022 * this.g, l * .22, PLUM2);
      }
   }

   private double hornLeft = 1, hornRight = 1, horns = 1.7;

   private void head() {
      double h = this.f.headSize, n = this.f.nose, y = this.f.head[1], z = this.f.head[2];
      this.bone("head", null);
      this.oct(v(0, y + .02 * h, z - .42 * h), v(0, y + .1 * h, z + .95 * h), .98 * h, .92 * h, HIDE);
      this.oct(v(0, y + .08 * h, z + .8 * h), v(0, y - .02 * h, z + n * .62), .72 * h, .54 * h, HIDE);
      this.oct(v(0, y - .01 * h, z + n * .56), v(0, y - .1 * h, z + n * .9), .52 * h, .4 * h, HIDE);
      this.oct(v(0, y - .1 * h, z + n * .86), v(0, y - .14 * h, z + n), .38 * h, .28 * h, PLATE);
      // the ridge along the nose, the brows, the cheeks
      this.s.bar(v(0, y + .56 * h, z + .5 * h), v(0, y + .12 * h, z + n * .9), X, .16 * h, .16 * h, PLATE);
      for (int side = -1; side <= 1; side += 2) {
         this.s.bar(v(side * .5 * h, y + .56 * h, z + .1 * h), v(side * .3 * h, y + .33 * h, z + 1.35 * h), UP, .16 * h, .22 * h, PLATE);
         this.s.shard(v(side * .46 * h, y - .12 * h, z + .3 * h), v(side * .82 * h, y - .05 * h, z - .75 * h), .24 * h, PLATE);
         this.s.shard(v(side * .4 * h, y - .3 * h, z + .2 * h), v(side * .6 * h, y - .5 * h, z - .5 * h), .16 * h, BONES);
         this.s.box(side * .17 * h - .05 * h, y - .02 * h, z + n * .93, side * .17 * h + .05 * h, y + .06 * h, z + n * .985, PUPIL);
         double long_ = this.horns * h * (side > 0 ? this.hornLeft : this.hornRight), whole = this.horns * h;
         double[] a = v(side * .32 * h, y + .42 * h, z + .02 * h), b = v(side * .5 * h, y + .42 * h + long_ * .36, z - long_ * .55), c = v(side * .56 * h, y + .42 * h + whole * .4, z - whole);
         this.s.bar(a, b, X, .24 * h, .24 * h, CLAW);
         this.s.bar(a, b, v(1, 1, 0), .22 * h, .22 * h, CLAW);
         if (long_ == whole) {
            this.s.shard(b, c, .2 * h, CLAW);
         }
         this.s.shard(v(side * .42 * h, y + .18 * h, z - .2 * h), v(side * .74 * h, y + .36 * h, z - .2 * h - whole * .5), .15 * h, CLAW);
         int teeth = this.mother ? 7 : 4;
         for (int i = 0; i < teeth; i++) {
            double t = (i + .5) / teeth, tz = z + lerp(1.0 * h, n * .97, t), tx = side * lerp(.33, .17, t) * h, l = (i == teeth - 1 ? .26 : .13 + .06 * hash(i, side, 3)) * h;
            this.s.bar(v(tx, y - .16 * h, tz), v(tx * .96, y - .18 * h - l, tz + .02 * h), X, .06 * h, .08 * h, CLAW);
         }
      }
      // gold, narrow, and never quite shut while it looks at you
      this.s.bone("eyes", "head", v(0, y, z));
      for (int side = -1; side <= 1; side += 2) {
         double[] a = v(side * .465 * h, y + .24 * h, z + .5 * h), b = v(side * .375 * h, y + .2 * h, z + 1.02 * h);
         this.s.bar(a, b, UP, .17 * h, .1 * h, PALEEYE);
         double[] m = mix(a, b, .52);
         this.s.box(m[0] - .07 * h, m[1] - .085 * h, m[2] - .03 * h, m[0] + .07 * h, m[1] + .085 * h, m[2] + .03 * h, PUPIL);
      }
      this.s.bone("lid", "head", v(0, y, z));
      for (int side = -1; side <= 1; side += 2) {
         this.s.bar(v(side * .47 * h, y + .25 * h, z + .46 * h), v(side * .37 * h, y + .21 * h, z + 1.06 * h), UP, .2 * h, .12 * h, PLATE);
         this.s.bar(v(side * .49 * h, y + .17 * h, z + .5 * h), v(side * .4 * h, y + .14 * h, z + 1.02 * h), UP, .025 * h, .1 * h, SCAR);
      }
      this.bone("jaw", null);
      this.s.bar(v(0, y - .32 * h, z + .3 * h), v(0, y - .34 * h, z + n * .62), X, .58 * h, .2 * h, HIDE);
      this.s.bar(v(0, y - .33 * h, z + n * .56), v(0, y - .3 * h, z + n * .93), X, .36 * h, .15 * h, HIDE);
      this.s.bar(v(0, y - .24 * h, z + .5 * h), v(0, y - .23 * h, z + n * .8), X, .3 * h, .05 * h, GUM);
      this.s.bar(v(0, y - .43 * h, z + .4 * h), v(0, y - .42 * h, z + n * .8), X, .3 * h, .08 * h, BELLY);
      this.s.shard(v(0, y - .38 * h, z + n * .82), v(0, y - .66 * h, z + n * .66), .12 * h, PLATE);
      for (int side = -1; side <= 1; side += 2) {
         int teeth = this.mother ? 6 : 3;
         for (int i = 0; i < teeth; i++) {
            double t = (i + .7) / teeth, tz = z + lerp(1.0 * h, n * .9, Math.min(1, t)), tx = side * lerp(.27, .14, t) * h;
            this.s.bar(v(tx, y - .27 * h, tz), v(tx, y - .13 * h, tz + .02 * h), X, .05 * h, .06 * h, CLAW);
         }
      }
      // the light behind the teeth
      this.s.bone("maw", "head", v(0, y, z));
      this.s.bar(v(0, y - .2 * h, z + .5 * h), v(0, y - .2 * h, z + n * .72), X, .4 * h, .07 * h, VEIN);
      this.s.box(-.2 * h, y - .22 * h, z + .3 * h, .2 * h, y - .06 * h, z + .8 * h, Floor06Pipe.SLUG);
   }

   private double legs = 1, feet = 1;

   private void legs() {
      for (int side = -1; side <= 1; side += 2) {
         String e = side > 0 ? "l" : "r";
         double[] a = Floor15Rig.side(this.f.shoulder, side), b = Floor15Rig.side(this.f.elbow, side), c = Floor15Rig.side(this.f.wrist, side);
         double u = this.g * this.legs, ground = this.f == Floor15Rig.TAPPED ? c[1] - .32 : .13 * u * this.feet;
         this.bone("f" + e, null);
         this.leg(a, b, .42 * u, .28 * u);
         this.scales(a, b, side, .42 * u);
         this.bone("f" + e + "2", null);
         this.leg(b, c, .27 * u, .19 * u);
         this.s.shard(add(b, 0, 0, -.04 * u), add(b, side * .04 * u, .12 * u, -.36 * u), .12 * u, PLATE);
         this.bone("f" + e + "3", null);
         double[] foot = v(c[0], ground, c[2] + .07 * u);
         this.leg(add(c, 0, .05 * u, 0), foot, .19 * u, .17 * u);
         this.toes(foot, side, .24 * u * this.feet, this.mother && side > 0);
         a = Floor15Rig.side(this.f.hip, side);
         b = Floor15Rig.side(this.f.knee, side);
         c = Floor15Rig.side(this.f.hock, side);
         double[] d = Floor15Rig.side(this.f.paw, side);
         this.bone("h" + e, null);
         this.leg(a, b, .46 * u, .3 * u);
         this.scales(a, b, side, .46 * u);
         this.bone("h" + e + "2", null);
         this.leg(b, c, .28 * u, .17 * u);
         this.s.shard(add(c, 0, .02 * u, 0), add(c, 0, .2 * u, -.3 * u), .1 * u, PLATE);
         this.bone("h" + e + "3", null);
         foot = v(d[0], .13 * u * this.feet, d[2]);
         this.leg(c, foot, .18 * u, .16 * u);
         this.toes(foot, side, .23 * u * this.feet, false);
      }
   }

   /** Rows of scales over the outside of a shoulder or a thigh: broad above, small below, each row over the next. */
   private void scales(double[] a, double[] b, int side, double w) {
      double[] d = norm(sub(b, a)), n = norm(cross(X, d));
      if (n[2] < 0) {
         n = v(-n[0], -n[1], -n[2]);
      }
      double l = Math.sqrt(sub(b, a)[0] * sub(b, a)[0] + sub(b, a)[1] * sub(b, a)[1] + sub(b, a)[2] * sub(b, a)[2]);
      for (int row = 4; row >= 0; row--) {
         double at = -.16 * l + row * .17 * l, size = w * (1 - .1 * row) * (row == 0 ? .8 : 1);
         for (int k = -1; k <= 1; k++) {
            double across = (k + (row % 2 == 0 ? 0 : .34 * (k == 0 ? 1 : 0))) * size * .34, out = w * (.44 - .1 * k * k - .02 * row) + .012 * w * (5 - row);
            double[] p = add(a, side * out + d[0] * at + n[0] * across, d[1] * at + n[1] * across, d[2] * at + n[2] * across), q = add(p, d[0] * l * .2 + side * w * .07, d[1] * l * .2, d[2] * l * .2);
            this.s.bar(p, q, n, size * .33, w * .1, (row + k) % 3 == 0 ? HIDE : PLATE);
            this.s.shard(q, add(q, d[0] * l * .09, d[1] * l * .09, d[2] * l * .09), size * .2, PLATE);
         }
      }
   }

   private void leg(double[] a, double[] b, double w, double w2) {
      double[] m = mix(a, b, .5);
      this.oct(mix(a, b, -.1), mix(a, b, .56), w * .8, w, HIDE);
      this.oct(m, mix(a, b, 1.06), w2, w2 * 1.06, HIDE);
      double[] d = norm(sub(b, a)), n = norm(cross(X, d));
      if (n[2] < 0) {
         n = v(-n[0], -n[1], -n[2]);
      }
      this.s.bar(add(a, n[0] * w * .46, n[1] * w * .46, n[2] * w * .46), add(m, n[0] * w * .5, n[1] * w * .5, n[2] * w * .5), X, w * .5, w * .16, PLATE);
      this.s.bar(add(m, n[0] * w2 * .5, n[1] * w2 * .5, n[2] * w2 * .5), add(b, n[0] * w2 * .56, n[1] * w2 * .56, n[2] * w2 * .56), X, w2 * .6, w2 * .18, PLATE);
   }

   private void toes(double[] foot, int side, double l, boolean broken) {
      this.oct(add(foot, 0, 0, -l * .4), add(foot, 0, -l * .1, l * .5), l * 1.0, l * .62, HIDE);
      for (int k = 0; k < 4; k++) {
         // counted from the inside
         double a = side * (-34 + 23 * k) * Math.PI / 180, dx = Math.sin(a), dz = Math.cos(a), floor = foot[1] - l * .5;
         double[] p = add(foot, dx * l * .4, 0, dz * l * .4), q = v(foot[0] + dx * l * 1.15, floor + l * .34, foot[2] + dz * l * 1.15);
         this.s.bar(p, q, v(dz, 0, -dx), l * .3, l * .36, HIDE);
         this.s.bar(add(q, 0, l * .16, 0), add(q, dx * l * .1, -l * .02, dz * l * .12), v(dz, 0, -dx), l * .24, l * .2, PLATE);
         double[] tip = v(foot[0] + dx * l * 1.85, floor + .02 * l, foot[2] + dz * l * 1.85);
         if (broken && k == 2) {
            this.s.bar(q, mix(q, tip, .42), v(dz, 0, -dx), l * .2, l * .2, CLAW);
         } else {
            this.s.shard(q, tip, l * .2, CLAW);
         }
      }
      double[] heel = add(foot, 0, -.1 * l, -l * .4);
      this.s.shard(heel, v(heel[0], foot[1] - l * .46, heel[2] - l * .7), l * .18, CLAW);
   }

   private boolean torn;

   private void wings(boolean veins) {
      double arm = this.f.arm, fore = this.f.fore, len = this.f.finger, th = .09 * this.g + .012 * len;
      for (int side = -1; side <= 1; side += 2) {
         String w = side > 0 ? "wl" : "wr";
         double[] at = Floor15Rig.side(this.f.wing, side), el = Floor15Rig.along(at, side, 15, arm), wr = Floor15Rig.along(el, side, 0, fore);
         this.bone(w, null);
         this.oct(add(at, 0, 0, .1 * this.g), add(at, 0, -.1 * this.g, -.32 * this.g), .3 * this.g, .3 * this.g, HIDE);
         this.bone(w + "1", null);
         this.limb2(at, el, th * 1.5, th * 1.15, side);
         this.bone(w + "2", null);
         this.limb2(el, wr, th * 1.1, th * .8, side);
         this.s.disc(el, UP, th * .8, th * 1.1, 6, HIDE);
         this.s.disc(wr, UP, th * .72, th, 6, HIDE);
         // the thumb, a hook
         double k = this.f == Floor15Rig.TAPPED ? .34 : .09 * len;
         double[] kn = add(wr, side * k * .7, .02, k * .5);
         this.s.bar(wr, kn, UP, th * .5, th * .5, HIDE);
         this.s.shard(kn, add(kn, side * k * .9, -k * .1, -k * .1), th * .5, CLAW);
         // skin behind arm and forearm: it is drawn together when the wing is folded
         double thin = .006 * len, reach3 = len * .6;
         this.bone(w + "s", null);
         this.skin(at, el, .62 * reach3, .98 * reach3, side, thin, -.02 * len, 5);
         this.bone(w + "t", null);
         this.skin(el, wr, .98 * reach3, .99 * reach3, side, thin, -.034 * len, 7);
         double[] share = {1, .93, .8, .6};
         for (int j = 0; j < 4; j++) {
            String b = w + "3" + j;
            this.bone(b, null);
            double a = Floor15Rig.FINGERS[j], l = len * share[j], drop = .012 * len * j;
            double[] d = sub(Floor15Rig.along(v(0, 0, 0), side, a, 1), v(0, 0, 0)), base = add(wr, 0, -drop, 0);
            double[] p1 = add(base, d[0] * l * .4, .012 * len, d[2] * l * .4), p2 = add(base, d[0] * l * .75, 0, d[2] * l * .75), p3 = add(base, d[0] * l, -.02 * len, d[2] * l);
            this.s.bar(base, p1, UP, th * .5, th * .5, BONES);
            this.s.bar(p1, p2, UP, th * .36, th * .36, BONES);
            this.s.bar(p2, p3, UP, th * .22, th * .22, BONES);
            this.s.disc(p1, UP, th * .34, th * .5, 5, PLATE);
            // the skin from this finger to the next, or to the forearm's
            double next = j < 3 ? Floor15Rig.FINGERS[j + 1] : 90, l2 = j < 3 ? len * share[j + 1] : reach3;
            int n = this.mother ? 10 : 6;
            for (int i = 0; i < n; i++) {
               double r = (i + .5) / n;
               boolean last = i == n - 1;
               if (this.torn && hash(i, j, side + 5) < .13) {
                  continue;
               }
               // the edge hangs in a scallop between two fingers
               double[] p = Floor15Rig.along(base, side, a, l * r), q = Floor15Rig.along(base, side, next, l2 * r);
               p[1] = q[1] = base[1] - .003 * len * (i % 2) - .012 * len * r;
               double wide = Math.min(l, l2) / n * 1.18;
               if (last) {
                  double[] m = mix(p, q, .5), in = norm(sub(base, m));
                  m = add(m, in[0] * wide * .7, 0, in[2] * wide * .7);
                  this.s.bar(p, m, UP, thin, wide * .8, PLUM2);
                  this.s.bar(m, q, UP, thin, wide * .8, PLUM2);
               } else {
                  this.s.bar(p, q, UP, thin, wide, i % 2 == 0 ? PLUM : PLUM2);
               }
            }
            if (veins) {
               this.s.bone("v" + w + j, b, base);
               for (int i = 0; i < 5; i++) {
                  double[] p = Floor15Rig.along(base, side, a + 2 + (i % 2) * 3, l * (.05 + i * .17)), q = Floor15Rig.along(base, side, a + 2 + ((i + 1) % 2) * 3, l * (.05 + (i + 1) * .17));
                  this.s.bar(p, q, UP, .03 * len, th * .16, VEIN);
                  double[] o = Floor15Rig.along(base, side, lerp(a, next, .7), l * (.18 + (i + 1) * .16));
                  this.s.bar(q, o, UP, .028 * len, th * .1, VEIN);
               }
            }
         }
         if (veins) {
            this.s.bone("v" + w + "a", w + "1", at);
            this.s.bar(at, el, UP, th * .3, th * 1.62, VEIN);
            this.s.bone("v" + w + "b", w + "2", el);
            this.s.bar(el, wr, UP, th * .22, th * 1.2, VEIN);
         }
      }
   }

   private void limb2(double[] a, double[] b, double w, double w2, int side) {
      for (int k = 0; k < 2; k++) {
         double[] p = mix(a, b, k * .5 - .02), q = mix(a, b, k * .5 + .54);
         double t = k == 0 ? w : w2;
         this.s.bar(p, q, UP, t * .56, t, HIDE);
         this.s.bar(p, q, UP, t, t * .56, HIDE);
         this.s.bar(p, q, UP, t * .8, t * .8, HIDE);
         this.s.bar(add(p, 0, t * .42, 0), add(q, 0, t * .5, 0), UP, t * .16, t * .4, PLATE);
      }
   }

   private void skin(double[] a, double[] b, double la, double lb, int side, double thin, double drop, int n) {
      for (int i = 0; i < n; i++) {
         double t = (i + .5) / n;
         double[] p = mix(a, b, t);
         double l = lerp(la, lb, t) * (1 - .1 * Math.sin(Math.PI * t)), wide = Math.abs(b[0] - a[0]) / n * 1.1;
         this.s.bar(add(p, 0, drop - thin * .6 * (i % 2), 0), add(p, 0, drop - thin * .6 * (i % 2) - .03 * l, -l), X, wide, thin, i % 2 == 0 ? PLUM : PLUM2);
      }
   }

   /** A band of canvas about the body, from one share of its length to another. */
   private void band(double t0, double t1, Mat m) {
      for (int i = 0; i < 2; i++) {
         double[] a = this.hull(lerp(t0, t1, i * .5)), b = this.hull(lerp(t0, t1, i * .5 + .5)), h = this.hull(lerp(t0, t1, i * .5 + .25));
         this.oct(v(0, a[0], a[3]), v(0, b[0], b[3]), h[1] + .13 * this.g, h[2] + .13 * this.g, m);
      }
      for (double t : new double[] {t0, t1}) {
         double[] a = this.hull(t), h = this.hull(t);
         this.oct(v(0, a[0], a[3] - .02 * this.g), v(0, a[0], a[3] + .02 * this.g), h[1] + .16 * this.g, h[2] + .16 * this.g, SEAM);
      }
   }

   private void buckle(double t, double size) {
      double[] h = this.hull(t);
      for (int side = -1; side <= 1; side += 2) {
         double x = side * (h[1] * .5 + .075 * this.g), y = h[0] + .06 * this.g;
         for (int k = -1; k <= 1; k += 2) {
            this.s.box(x - .02 * this.g, y + k * size - .02 * this.g, h[3] - size, x + .02 * this.g, y + k * size + .02 * this.g, h[3] + size, BRASS);
            this.s.box(x - .024 * this.g, y - size, h[3] + k * size - .02 * this.g, x + .024 * this.g, y + size, h[3] + k * size + .02 * this.g, BRASS);
         }
         this.s.box(x - .03 * this.g, y - .02 * this.g, h[3] - size, x + .03 * this.g, y + .02 * this.g, h[3] + size * .6, OLDBRASS);
      }
   }

   private void cuff(double[] a, double[] b, double w, double from, double to) {
      double[] p = mix(a, b, from), q = mix(a, b, to);
      this.oct(p, q, w, w, CANVAS);
      this.oct(mix(p, q, -.12), mix(p, q, .14), w * 1.1, w * 1.1, BRASS);
      this.oct(mix(p, q, .86), mix(p, q, 1.12), w * 1.1, w * 1.1, BRASS);
   }

   // ---------------------------------------------------------------- warnings on the ground: glowing lines, no more

   /** A piece of a ring round (0, z): its sides, its edge, and rays that thin out. */
   private void fan(String name, double z, double r, double middle, double wide, Mat m) {
      this.s.bone(name, "root", v(0, 0, z));
      int n = Math.max(3, (int)Math.round(wide * r / 110));
      double t = .06 + .006 * r;
      for (int i = 0; i < n; i++) {
         this.s.bar(this.at(z, r, middle - wide / 2 + wide * i / n, .07), this.at(z, r, middle - wide / 2 + wide * (i + 1) / n, .07), UP, .05, t * 1.6, m);
      }
      if (wide < 350) {
         for (int k = -1; k <= 1; k += 2) {
            this.s.bar(this.at(z, r * .12, middle + k * wide / 2, .072), this.at(z, r, middle + k * wide / 2, .072), UP, .05, t * 1.6, m);
         }
      }
      int rays = Math.max(2, (int)Math.round(wide / 17));
      for (int i = 1; i < rays; i++) {
         double a = middle - wide / 2 + wide * i / rays;
         this.s.bar(this.at(z, r * (i % 2 == 0 ? .5 : .68), a, .066), this.at(z, r * .96, a, .066), UP, .04, t * .7, m);
      }
   }

   private double[] at(double z, double r, double degrees, double y) {
      double a = Math.toRadians(degrees);
      return v(Math.sin(a) * r, y, z + Math.cos(a) * r);
   }

   private void lane(String name, double from, double to, double wide, Mat m) {
      this.s.bone(name, "root", v(0, 0, 0));
      for (int k = -1; k <= 1; k += 2) {
         this.s.bar(v(k * wide / 2, .07, from), v(k * wide / 2, .07, to), UP, .05, .12, m);
      }
      this.s.bar(v(-wide / 2, .074, to), v(wide / 2, .074, to), UP, .05, .12, m);
      for (double z = from + 1; z < to - .5; z += 1.6) {
         for (int k = -1; k <= 1; k += 2) {
            this.s.bar(v(k * wide * .3, .066, z), v(0, .066, z + wide * .24), UP, .04, .1, m);
         }
      }
   }

   // ---------------------------------------------------------------- the four, and the ones that hang

   private void mother() {
      this.mother = true;
      this.horns = 1.9;
      this.body();
      this.legs();
      this.wings(true);
      this.bone("body", null);
      // the girth, as broad as a bed
      this.band(.4, .58, CANVAS);
      this.buckle(.49, .42);
      double[] h = this.hull(.49);
      this.s.disc(v(0, h[0] - h[2] * .5 - .42, h[3]), UP, .5, .2, 7, OLDBRASS);
      // silver where other straps have been
      for (int i = 0; i < 9; i++) {
         int side = i % 2 == 0 ? 1 : -1;
         double t = .12 + .09 * i, a = Math.toRadians(-10 + 60 * hash(i, 1, 6));
         double[] p = this.hull(t), q = this.hull(t + .05);
         this.s.bar(v(side * Math.cos(a) * (p[1] * .5 + .27), p[0] + Math.sin(a) * (p[2] * .5 + .27), p[3]), v(side * Math.cos(a - .5) * (q[1] * .5 + .27), q[0] + Math.sin(a - .5) * (q[2] * .5 + .27), q[3]), v(0, 0, 1), .16, .08, SCAR);
      }
      // the bridle: a brass muzzle whose jaw strap she has long since bitten through
      double hs = this.f.headSize, y = this.f.head[1], z = this.f.head[2];
      this.bone("head", null);
      this.oct(v(0, y + .04 * hs, z + 2.4), v(0, y + .02 * hs, z + 2.72), .84 * hs, .64 * hs, BRASS);
      this.oct(v(0, y - .06 * hs, z + 4.2), v(0, y - .07 * hs, z + 4.46), .6 * hs, .48 * hs, OLDBRASS);
      for (int side = -1; side <= 1; side += 2) {
         this.s.bar(v(side * .5 * hs, y - .02 * hs, z - .1), v(side * .41 * hs, y, z + 2.5), UP, .22, .1, CANVAS);
         this.s.bar(v(side * .4 * hs, y, z + 2.6), v(side * .29 * hs, y - .06 * hs, z + 4.3), UP, .16, .09, CANVAS);
         this.s.bar(v(side * .42 * hs, y - .1 * hs, z + 2.55), v(side * .5 * hs, y - .62 * hs, z + 2.3), v(0, 0, 1), .24, .08, CANVAS);
         this.s.disc(v(side * .45 * hs, y, z + 2.56), X, .2, .14, 6, BRASS);
      }
      for (int side = -1; side <= 1; side += 2) {
         String e = side > 0 ? "l" : "r";
         this.bone("f" + e + "2", null);
         double[] a = Floor15Rig.side(this.f.elbow, side), b = Floor15Rig.side(this.f.wrist, side);
         this.cuff(a, b, 1.34, .55, .86);
         this.ringOn(mix(a, b, .7), side);
         this.bone("h" + e + "3", null);
         a = Floor15Rig.side(this.f.hock, side);
         b = Floor15Rig.side(this.f.paw, side);
         this.cuff(a, b, 1.18, .08, .5);
         this.ringOn(mix(a, b, .3), side);
      }
      this.fan("wrake", 0, 11, 0, 120, FAIR);
      this.fan("wbite", 4, 16, 0, 30, FAIR);
      this.fan("wtail", 0, 15, 180, 130, FAIR);
      this.fan("wlash", 0, 17, 180, 170, FAIR);
      this.fan("wfire", 14, 26, 0, 44, DANGER);
      this.fan("wfire2", 14, 14, 0, 44, DANGER);
      this.fan("wgale", 0, 20, 0, 90, DANGER);
      for (int i = 0; i < 5; i++) {
         this.lane("wc" + i, 4, 22, 2.4, DANGER);
      }
      Floor15Shapes.shade(this.s, "s");
      // her fire: tongues that the client throws out along the ground
      for (int i = 0; i < 24; i++) {
         this.s.bone("blaze" + i, "root", v(0, 0, 0));
         double w = .7 + .5 * hash(i, 1, 2);
         this.s.shard(v(0, -.2, -.9), v(.2 * (i % 3 - 1), .5 + .6 * hash(i, 2, 2), 1.7), w, FLAME);
         this.s.shard(v(.2, -.1, -.4), v(-.15, .3, 1.2), w * .6, i % 3 == 0 ? Floor06Pipe.SHINE : Floor06Pipe.SLUG);
      }
      for (int i = 0; i < 8; i++) {
         this.s.bone("smoke" + i, "root", v(0, 0, 0));
         this.s.box(-.4, -.3, -.4, .4, .4, .4, Floor15Shapes.SHADE);
         this.s.bar(v(-.5, -.1, .1), v(.5, .2, -.2), UP, .5, .5, IRON);
      }
   }

   private void ringOn(double[] at, int side) {
      this.s.ring(add(at, side * .82, 0, 0), v(0, 0, 1), .3, .12, .16, 7, STEEL, 0);
   }

   private void tapped() {
      this.neckFrom = .42;
      this.neckTo = .2;
      this.legs = .62;
      this.horns = 2.2;
      this.body();
      this.legs();
      this.wings(true);
      // a square of its neck is shaved, and there the collar sits
      this.bone("n1", null);
      double[] a = this.f.neck[1], b = this.f.neck[2];
      this.oct(mix(a, b, -.05), mix(a, b, .5), .53, .53, mat(CLOTH, 0, .05, 0x6d7280, 0x636876, 0x787d8a));
      this.oct(mix(a, b, .06), mix(a, b, .34), .62, .62, CANVAS);
      this.oct(mix(a, b, .15), mix(a, b, .24), .68, .68, BRASS);
      this.s.ring(add(mix(a, b, .2), 0, -.02, .42), X, .12, .05, .07, 7, BRASS, 0);
      this.bone("body", null);
      this.band(.62, .72, CANVAS);
      this.buckle(.67, .09);
      this.lane("wlane", .5, 13, 3, FAIR);
      this.dust();
   }

   private void beater() {
      this.neckFrom = .46;
      this.neckTo = .3;
      this.hornLeft = .55;
      this.horns = 1.6;
      this.torn = true;
      this.body();
      this.legs();
      this.wings(true);
      this.bone("n0", null);
      double[] a = this.f.neck[0], b = this.f.neck[1];
      this.oct(mix(a, b, .35), mix(a, b, .75), 1.36, 1.36, CANVAS);
      this.oct(mix(a, b, .5), mix(a, b, .6), 1.44, 1.44, BRASS);
      this.bone("body", null);
      // the sling it has torn itself out of
      this.band(.36, .58, CANVAS);
      this.buckle(.47, .22);
      for (int side = -1; side <= 1; side += 2) {
         double[] h = this.hull(.47);
         double x = side * (h[1] * .5 + .2);
         this.s.bone("c" + (side > 0 ? "l" : "r"), "body", v(x, h[0] + .3, h[3]));
         Floor15Shapes.links(this.s, v(x, h[0] + .3, h[3]), v(x + side * .1, h[0] - 1.7, h[3] - .1), .24, 9);
         this.s.box(x + side * .1 - .14, h[0] - 2.05, h[3] - .2, x + side * .1 + .14, h[0] - 1.65, h[3], OLDBRASS);
         this.s.bone("r" + (side > 0 ? "l" : "r"), "body", v(x, h[0] - .5, h[3] - .5));
         this.s.bar(v(x, h[0] - .3, h[3] - .5), v(x + side * .2, h[0] - 1.6, h[3] - .8), v(0, 0, 1), .6, .06, CANVAS);
         this.s.bar(v(x + side * .2, h[0] - 1.5, h[3] - .72), v(x + side * .1, h[0] - 2.1, h[3] - 1.1), v(0, 0, 1), .34, .05, SEAM);
         this.bone("body", null);
      }
      this.fan("whalfl", 0, 7, 90, 180, DANGER);
      this.fan("whalfr", 0, 7, -90, 180, DANGER);
      // an area: a third wider than its number (DeepBoss.WIDER)
      this.fan("wdrop", 0, 5.98, 0, 360, DANGER);
      this.fan("wclaw", 0, 5.2, 0, 80, FAIR);
      this.fan("wgale", 0, 14, 0, 70, DANGER);
      this.dust();
   }

   /** What a grown one leaves of itself as it goes: motes that rise. */
   private void dust() {
      for (int i = 0; i < 10; i++) {
         this.s.bone("dust" + i, "root", v(0, 0, 0));
         double w = .07 + .07 * hash(i, 3, 3);
         this.s.bar(v(-w, 0, 0), v(w, w, 0), UP, w, w, i % 3 == 0 ? VEIN : PLATE);
      }
   }

   private void eyas() {
      this.neckFrom = .56;
      this.neckTo = .46;
      this.legs = .8;
      this.feet = 1.5;
      this.horns = .42;
      this.spines = .6;
      this.body();
      this.legs();
      Mat linen = mat(CLOTH, 0, .03, 0xcfc8b8, 0xc2bbab, 0xdbd5c6);
      this.bone("body", null);
      // the wings, bound down
      for (int side = -1; side <= 1; side += 2) {
         double x = side * .33;
         double[] wrist = v(x * 1.12, 1.03, .32);
         this.s.bar(v(x * .8, 1.06, .02), wrist, UP, .1, .11, HIDE);
         this.s.disc(wrist, X, .06, .1, 6, PLATE);
         for (int k = 0; k < 4; k++) {
            // four fingers laid together, and the skin in pleats between them
            double y = .98 - .1 * k, back = -.62 + .09 * k, o = x * (1.14 + .05 * k);
            this.s.bar(add(wrist, 0, -.03 * k, -.02), v(o, y - .08, back * .4), X, .045, .05, BONES);
            this.s.bar(v(o, y - .08, back * .4), v(o * .98, y - .2, back), X, .032, .036, BONES);
            this.s.bar(add(wrist, -side * .03, -.05 - .03 * k, -.04), v(o - side * .035, y - .15, back * .45), X, .03, .12, k % 2 == 0 ? PLUM : PLUM2);
            this.s.bar(v(o - side * .035, y - .14, back * .4), v(o * .98 - side * .035, y - .27, back * .94), X, .028, .11, k % 2 == 0 ? PLUM2 : PLUM);
         }
         this.s.shard(v(x * 1.1, 1.04, .3), v(x * 1.25, 1.14, .48), .06, CLAW);
      }
      for (int i = 0; i < 4; i++) {
         double t = .26 + .16 * i;
         double[] a = this.hull(t), b = this.hull(t + .12);
         double w = .8 + .02 * (i % 2);
         this.oct(v(0, a[0] + .05, a[3]), v(0, b[0] + .05 + .03 * (i % 2), b[3]), w, a[2] * .86 + .2, i % 2 == 0 ? linen : mat(CLOTH, 0, .03, 0xb9b1a0, 0xaca493, 0xc5bdad));
      }
      this.s.bar(v(.12, 1.12, .1), v(.34, 1.3, -.05), v(0, 0, 1), .1, .03, linen);
      this.s.bar(v(.12, 1.12, .06), v(-.06, 1.34, .16), v(0, 0, 1), .1, .03, linen);
      this.s.bar(v(.3, 1.28, -.03), v(.42, 1.06, -.12), v(0, 0, 1), .08, .03, linen);
      // the tag at its throat
      this.bone("n0", null);
      double[] a = this.f.neck[0], b = this.f.neck[1];
      this.oct(mix(a, b, .5), mix(a, b, .8), .38, .38, CANVAS);
      this.s.bone("tag", "n0", v(0, .92, .86));
      this.s.box(-.13, .62, .84, .13, .86, .875, BRASS);
      this.s.box(-.03, .84, .8, .03, .95, .86, OLDBRASS);
      for (int i = 7; i <= 10; i++) {
         this.s.bone("tag" + i, "tag", v(0, .92, .86));
         Floor15Shapes.number(this.s, 0, .74, .875, .16, i, Floor15Shapes.SHADE);
      }
      this.s.bone("whop", "root", v(0, 0, 0));
      this.s.ring(v(0, .07, 0), UP, 2.1, .1, .05, 26, FAIR, 0);
      this.s.ring(v(0, .066, 0), UP, 1.45, .05, .04, 20, FAIR, .3);
   }

   private void hung() {
      this.neckTo = .28;
      this.body();
      this.legs();
      this.wings(false);
      // straps over the folded wings
      this.bone("body", null);
      for (double t : new double[] {.3, .62}) {
         double[] h = this.hull(t);
         for (int side = -1; side <= 1; side += 2) {
            this.s.bar(v(side * (h[1] * .5 + .5), h[0] - .2, h[3]), v(side * .7, h[0] + 1.9, h[3]), v(0, 0, 1), .24, .06, CANVAS);
         }
         this.s.bar(v(-.75, h[0] + 1.88, h[3]), v(.75, h[0] + 1.88, h[3]), v(0, 0, 1), .24, .06, CANVAS);
         this.s.box(.3, h[0] + 1.9, h[3] - .16, .6, h[0] + 1.96, h[3] + .16, BRASS);
      }
      this.band(.36, .66, CANVAS);
      this.bone("n0", null);
      double[] a = this.f.neck[0], b = this.f.neck[1];
      this.oct(mix(a, b, .4), mix(a, b, .75), .92, .92, CANVAS);
      this.oct(mix(a, b, .52), mix(a, b, .63), .99, .99, BRASS);
      // the sling's sides, its spreader, its chains
      this.s.bone("sling", "root", v(0, 0, 0));
      double[] h = this.hull(.51);
      for (int side = -1; side <= 1; side += 2) {
         for (int k = -1; k <= 1; k += 2) {
            this.s.bar(v(side * (h[1] * .5 + .1), h[0] - .1, h[3] + k * .4), v(side * 1.5, 6.1, h[3] + k * .5), v(0, 0, 1), .5, .07, CANVAS);
         }
         this.s.bar(v(side * 1.5, 6.05, h[3] - .9), v(side * 1.5, 6.05, h[3] + .9), UP, .2, .2, OLDBRASS);
         Floor15Shapes.links(this.s, v(side * 1.5, 6.1, h[3]), v(side * .5, 10.2, h[3]), .24, 14);
      }
      // the line that bleeds it: an S from its neck to the runnel
      this.s.bone("line", "root", v(0, 0, 0));
      double[][] p = {{.45, 3.2, 1.9}, {.8, 2.4, 2.6}, {.9, 1.5, 2.9}, {.8, .8, 3.6}, {.7, .06, 4.6}};
      for (int i = 0; i + 1 < p.length; i++) {
         Floor06Pipe.pipe(this.s, p[i], p[i + 1], .3);
      }
      Floor06Pipe.pipe(this.s, p[4], v(.7, .06, 17.4), .3);
      this.s.bone("dryline", "root", v(0, 0, 0));
      for (int i = 0; i + 1 < p.length; i++) {
         this.s.bar(p[i], p[i + 1], X, .22, .22, Floor06Pipe.EMPTY);
      }
      this.s.bar(p[4], v(.7, .1, 17.4), X, .22, .22, Floor06Pipe.EMPTY);
      this.s.bone("slug", "root", v(0, 0, 0));
      this.s.box(-.12, -.12, -.3, .12, .12, .3, Floor06Pipe.SLUG);
   }
}
