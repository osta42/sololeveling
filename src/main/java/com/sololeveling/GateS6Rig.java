package com.sololeveling;

/**
 * The one skeleton everybody in gate s6 has. A stance ({@link Key}) says where the hands are and where the blades point, as
 * one would say it to a pupil; {@link #solve} turns that into the angles of bones. Units are 1/16 of a block of a figure 41
 * high; it faces +z, its right hand is at -x. No game code here: the drawing and the checks outside the game use it too.
 */
public final class GateS6Rig {
   /** The bones, in the order {@link #solve} gives their angles. */
   public static final String[] JOINTS = {"body", "chest", "head", "armR", "foreR", "handR", "armL", "foreL", "handL", "legR", "shinR", "footR", "legL", "shinL", "footL"};
   /** How many numbers {@link #solve} gives: three angles a joint, how far the body has moved, and the turn of the whole figure. */
   public static final int OUT = JOINTS.length * 3 + 4;
   static final double HIP = 20, WAIST = 23, NECK = 33, SHOULDER_X = 6, SHOULDER_Y = 32, UPPER = 7.6, FORE = 7.2, LEG_X = 2, THIGH = 9.3, SHIN = 9.1, ANKLE = 1.6;

   private GateS6Rig() {
   }

   /** A stance. */
   public static final class Key {
      public static final int YAW = 0, TWIST = 1, LEAN = 2, SIDE = 3, CROUCH = 4, FWD = 5, FOOT_R = 6, FOOT_L = 7, SPREAD = 8, LIFT_R = 9, LIFT_L = 10, RP = 11, RD = 14, LP = 17, LD = 20, GRIP = 23, FLAT = 24, NOD = 25, LOOK = 26, TURN = 27, COUNT = 28;
      public final float[] k = new float[COUNT];

      public Key() {
         this.feet(4, -5, 2.4).right(-7, 19, 9, -.25, -.35, .9).left(7, 19, -3, .2, -.4, .9).body(32, 4, 2, 0, 1, 0);
      }

      public Key copy() {
         Key c = new Key();
         System.arraycopy(this.k, 0, c.k, 0, COUNT);
         return c;
      }

      /** Turn of the hips (to his left is more), of the chest over them, lean forward, lean to a side, knees, a step. */
      Key body(double yaw, double twist, double lean, double side, double crouch, double fwd) {
         return this.put(YAW, yaw, twist, lean, side, crouch, fwd);
      }

      Key feet(double right, double left, double spread) {
         return this.put(FOOT_R, right, left, spread);
      }

      Key right(double x, double y, double z, double dx, double dy, double dz) {
         return this.put(RP, x, y, z, dx, dy, dz);
      }

      Key left(double x, double y, double z, double dx, double dy, double dz) {
         return this.put(LP, x, y, z, dx, dy, dz);
      }

      /** Both hands on one hilt. */
      Key both() {
         return this.put(GRIP, 1);
      }

      /** 1: the edge cuts level. 0: it cuts up and down. */
      Key flat(double flat) {
         return this.put(FLAT, flat);
      }

      Key head(double nod, double look) {
         return this.put(NOD, nod, look);
      }

      Key turn(double turn) {
         return this.put(TURN, turn);
      }

      Key put(int from, double... v) {
         for (int i = 0; i < v.length; i++) {
            this.k[from + i] = (float)v[i];
         }
         return this;
      }

      /** What the right hand does, done by the left. The other hand is left alone. */
      Key other() {
         Key m = this.copy();
         float[] a = this.k, b = m.k;
         for (int i = 0; i < 6; i++) {
            int mirror = i % 3 == 0 ? -1 : 1;
            b[LP + i] = mirror * a[RP + i];
            b[RP + i] = mirror * a[LP + i];
         }
         b[YAW] = -a[YAW];
         b[TWIST] = -a[TWIST];
         b[SIDE] = -a[SIDE];
         b[LOOK] = -a[LOOK];
         b[TURN] = -a[TURN];
         b[FOOT_R] = a[FOOT_L];
         b[FOOT_L] = a[FOOT_R];
         b[LIFT_R] = a[LIFT_L];
         b[LIFT_L] = a[LIFT_R];
         return m;
      }

      /** The left hand of another stance. */
      Key leftOf(Key other) {
         System.arraycopy(other.k, LP, this.k, LP, 6);
         return this;
      }

      Key rightOf(Key other) {
         System.arraycopy(other.k, RP, this.k, RP, 6);
         return this;
      }

      /** Between this and another, 0 to 1. */
      public Key to(Key other, float t) {
         Key m = new Key();
         for (int i = 0; i < COUNT; i++) {
            m.k[i] = this.k[i] + (other.k[i] - this.k[i]) * t;
         }
         arc(this.k, other.k, m.k, RP, t);
         arc(this.k, other.k, m.k, LP, t);
         return m;
      }

      /** Hands go round the body, not through it: the way out from the spine is kept. */
      private static void arc(float[] a, float[] b, float[] m, int at, float t) {
         double ra = Math.hypot(a[at], a[at + 2]), rb = Math.hypot(b[at], b[at + 2]), r = Math.hypot(m[at], m[at + 2]), want = ra + (rb - ra) * t;
         if (r > .5 && r < want) {
            double f = Math.min(want / r, 2.2);
            m[at] *= (float)f;
            m[at + 2] *= (float)f;
         }
      }
   }

   // ---------------------------------------------------------------- bones

   /** What the body, chest and shoulders do, and from that the arms and legs. {@code out} has {@link #OUT} places. */
   public static float[] solve(Key key, float[] out) {
      float[] k = key.k;
      double[] body = turn(k[Key.YAW], 0, 0), chest = mul(body, turn(k[Key.TWIST], k[Key.LEAN], k[Key.SIDE]));
      double[] hips = {0, HIP - k[Key.CROUCH], k[Key.FWD]}, waist = add(hips, apply(body, 0, WAIST - HIP, 0));
      angles(out, 0, body);
      angles(out, 1, turn(k[Key.TWIST], k[Key.LEAN], k[Key.SIDE]));
      double look = Math.clamp(k[Key.LOOK] - k[Key.YAW] - k[Key.TWIST], -78.0, 78.0);
      angles(out, 2, turn(look, k[Key.NOD] - k[Key.LEAN] * .75, -k[Key.SIDE] * .8));
      double[] rp = {k[Key.RP], k[Key.RP + 1], k[Key.RP + 2] + k[Key.FWD]}, rd = norm(k[Key.RD], k[Key.RD + 1], k[Key.RD + 2]);
      double[] lp = {k[Key.LP], k[Key.LP + 1], k[Key.LP + 2] + k[Key.FWD]}, ld = norm(k[Key.LD], k[Key.LD + 1], k[Key.LD + 2]);
      double g = k[Key.GRIP];
      if (g > 0) {
         for (int i = 0; i < 3; i++) {
            lp[i] += (rp[i] - rd[i] * 3.4 - lp[i]) * g;
            ld[i] += (rd[i] - ld[i]) * g;
         }
         ld = norm(ld[0], ld[1], ld[2]);
      }
      arm(out, 3, chest, add(waist, apply(chest, -SHOULDER_X, SHOULDER_Y - WAIST, 0)), rp, rd, -1, k[Key.FLAT]);
      arm(out, 6, chest, add(waist, apply(chest, SHOULDER_X, SHOULDER_Y - WAIST, 0)), lp, ld, 1, k[Key.FLAT]);
      leg(out, 9, body, add(hips, apply(body, -LEG_X, 0, 0)), new double[] {-k[Key.SPREAD], ANKLE + k[Key.LIFT_R], k[Key.FOOT_R]}, k[Key.YAW]);
      leg(out, 12, body, add(hips, apply(body, LEG_X, 0, 0)), new double[] {k[Key.SPREAD], ANKLE + k[Key.LIFT_L], k[Key.FOOT_L]}, k[Key.YAW]);
      int m = JOINTS.length * 3;
      out[m] = 0;
      out[m + 1] = -k[Key.CROUCH];
      out[m + 2] = k[Key.FWD];
      out[m + 3] = k[Key.TURN];
      return out;
   }

   private static void arm(float[] out, int joint, double[] chest, double[] shoulder, double[] hand, double[] blade, int side, double flat) {
      double[] pole = apply(chest, side * .75, -1, -.55);
      double[][] two = bend(shoulder, hand, UPPER, FORE, pole);
      double[] upper = frame(neg(two[0]), two[2]), fore = frame(neg(two[1]), two[2]);
      angles(out, joint, mul(back(chest), upper));
      angles(out, joint + 1, mul(back(upper), fore));
      // the edge: level across the blade, or upright along it
      double[] level = cross(new double[] {0, 1, 0}, blade), up = cross(blade, level);
      if (Math.sqrt(dot(level, level)) < .12) {
         level = new double[] {1, 0, 0};
         up = cross(blade, level);
      }
      level = norm(level[0], level[1], level[2]);
      up = norm(up[0], up[1], up[2]);
      double[] edge = norm(level[0] * flat + up[0] * (1 - flat), level[1] * flat + up[1] * (1 - flat), level[2] * flat + up[2] * (1 - flat));
      angles(out, joint + 2, mul(back(fore), frame(blade, edge)));
   }

   private static void leg(float[] out, int joint, double[] body, double[] hip, double[] foot, double yaw) {
      double[] ahead = apply(turn(yaw * .6, 0, 0), foot[0] * .12, 0, 1);
      double[][] two = bend(hip, foot, THIGH, SHIN, ahead);
      double[] across = apply(turn(yaw * .6, 0, 0), 1, 0, 0);
      double[] thigh = frame(neg(two[0]), across), shin = frame(neg(two[1]), across);
      angles(out, joint, mul(back(body), thigh));
      angles(out, joint + 1, mul(back(thigh), shin));
      double tip = foot[1] > ANKLE + .3 ? Math.min(35, (foot[1] - ANKLE) * 7) : 0;
      angles(out, joint + 2, mul(back(shin), turn(yaw * .6, tip, 0)));
   }

   /** Two bones from a to b, the joint towards the pole: {way of the first, way of the second, axis they bend about}. */
   private static double[][] bend(double[] a, double[] b, double one, double two, double[] pole) {
      double[] d = {b[0] - a[0], b[1] - a[1], b[2] - a[2]};
      double far = Math.sqrt(dot(d, d)), l = Math.clamp(far, Math.abs(one - two) + .4, one + two - .05);
      d = far < 1e-6 ? new double[] {0, -1, 0} : norm(d[0], d[1], d[2]);
      double p = dot(pole, d);
      double[] out = norm(pole[0] - d[0] * p, pole[1] - d[1] * p, pole[2] - d[2] * p);
      double along = (one * one - two * two + l * l) / (2 * l), off = Math.sqrt(Math.max(0, one * one - along * along));
      double[] first = norm(d[0] * along + out[0] * off, d[1] * along + out[1] * off, d[2] * along + out[2] * off);
      double[] second = norm(d[0] * l - first[0] * one, d[1] * l - first[1] * one, d[2] * l - first[2] * one);
      return new double[][] {first, second, cross(d, out)};
   }

   // ---------------------------------------------------------------- turning things (rows by columns, 3 x 3)

   /** Y, then X, then Z, the way the drawing turns a bone. */
   private static double[] turn(double y, double x, double z) {
      double a = Math.toRadians(y), b = Math.toRadians(x), c = Math.toRadians(z);
      double[] ry = {Math.cos(a), 0, Math.sin(a), 0, 1, 0, -Math.sin(a), 0, Math.cos(a)}, rx = {1, 0, 0, 0, Math.cos(b), -Math.sin(b), 0, Math.sin(b), Math.cos(b)},
         rz = {Math.cos(c), -Math.sin(c), 0, Math.sin(c), Math.cos(c), 0, 0, 0, 1};
      return mul(mul(ry, rx), rz);
   }

   private static double[] mul(double[] a, double[] b) {
      double[] m = new double[9];
      for (int r = 0; r < 3; r++) {
         for (int c = 0; c < 3; c++) {
            m[r * 3 + c] = a[r * 3] * b[c] + a[r * 3 + 1] * b[3 + c] + a[r * 3 + 2] * b[6 + c];
         }
      }
      return m;
   }

   private static double[] back(double[] a) {
      return new double[] {a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]};
   }

   private static double[] apply(double[] m, double x, double y, double z) {
      return new double[] {m[0] * x + m[1] * y + m[2] * z, m[3] * x + m[4] * y + m[5] * z, m[6] * x + m[7] * y + m[8] * z};
   }

   /** The turn that takes "up" to {@code y} and "to the left" as near as can be to {@code x}. */
   private static double[] frame(double[] y, double[] x) {
      double p = dot(x, y);
      double[] a = norm(x[0] - y[0] * p, x[1] - y[1] * p, x[2] - y[2] * p), b = cross(a, y);
      return new double[] {a[0], y[0], b[0], a[1], y[1], b[1], a[2], y[2], b[2]};
   }

   private static void angles(float[] out, int joint, double[] m) {
      double x = Math.asin(Math.clamp(-m[5], -1.0, 1.0));
      double y = Math.atan2(m[2], m[8]), z = Math.atan2(m[3], m[4]);
      if (Math.abs(m[5]) > .9999) {
         y = Math.atan2(-m[6], m[0]);
         z = 0;
      }
      out[joint * 3] = (float)Math.toDegrees(x);
      out[joint * 3 + 1] = (float)Math.toDegrees(y);
      out[joint * 3 + 2] = (float)Math.toDegrees(z);
   }

   private static double dot(double[] a, double[] b) {
      return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
   }

   private static double[] add(double[] a, double[] b) {
      return new double[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
   }

   private static double[] neg(double[] a) {
      return new double[] {-a[0], -a[1], -a[2]};
   }

   private static double[] cross(double[] a, double[] b) {
      return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
   }

   private static double[] norm(double x, double y, double z) {
      double l = Math.sqrt(x * x + y * y + z * z);
      return l < 1e-9 ? new double[] {0, 1, 0} : new double[] {x / l, y / l, z / l};
   }
}
