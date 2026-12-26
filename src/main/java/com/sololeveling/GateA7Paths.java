package com.sololeveling;

import net.minecraft.util.Mth;

/**
 * Where the four whales of gate a7 are at any moment. The base tells the client a thing's place only once a second, so
 * the whales' props stand still at the heart and say only what they do and since when; the art draws them where this says,
 * and the server asks the same questions. Everything here is in the first arrangement's numbers: the second mirrors x.
 */
public final class GateA7Paths {
   /** What a whale does: a prop's state is this times 10, and the place it does it at. */
   public static final int TIED = 0, OUT = 1, COME = 2, OVER = 3, SINK = 4, ROAM = 5, END = 6;
   /** What the Mother does. */
   public static final int HAULED = 1, SINGS = 2, FREE = 3;
   /** Ticks from the third blow until the chain is out; until the wind of her tail comes down; the same from the hand on her brow. */
   public static final int RUNS = 30, WIND = 96, WIND_AGAIN = 58;
   /** Until she is at the rail; how long she waits there. */
   public static final int COMES = 44, WAITS = 400;
   /** The ending: they are round the ship; they sing; they go; it dawns; it is morning. */
   public static final int GATHER = 70, SING = 140, GO = 236, DARK = 330, DAWN = 350, MORNING = 420;
   /** Ticks in which a whale far out goes round the fleet once. The clock runs on this. */
   public static final int ROUND = 2400;
   /** How large each is: a whale is made a hundred blocks long. */
   public static final double[] SIZE = {.42, .42, .34, .92};
   public static final int MOTHER = 3;
   /** Where they are tied: slots 1 to 3, and in a hold three places at the Longreach herself. x, y, z, yaw in degrees. */
   static final double[][] HOME = {{-70, 7, 36, 180}, {-70, 5, -20, 180}, {4, 5, -82, 90}, {-29, 3, -16, 180}, {-29, 3, 26, 180}, {28, 2.5, 26, 0}};
   /** The brows at the rail, in the fight with Thole: x of her middle, y, z, yaw. */
   static final double[][] RAIL = {{-20.4, .2, 8, 174}, {-20.4, .2, 20, 174}, {-20.4, .2, -4, 6}};
   private static final double[][] CALM = {{35, 28, -5, -8, 5}, {30.5, 17, -3, -5, 3}};

   private GateA7Paths() {
   }

   /** x, y, z of the middle of a whale, then yaw, pitch and roll in degrees. Yaw 0 looks south, pitch up is positive. */
   public static double[] at(int whale, int does, int spot, double t, double clock) {
      if (whale == MOTHER) {
         return mother(does, spot, t, clock);
      }
      double breath = Math.sin(clock * Mth.TWO_PI / 120 + whale * 2);
      switch (does) {
         case TIED -> {
            double[] h = HOME[spot];
            return new double[]{h[0] + .3 * Math.sin(clock * Mth.TWO_PI / 240 + whale), h[1] + .5 * breath, h[2], h[3] + 1.6 * Math.sin(clock * Mth.TWO_PI / 300 + whale), 1.5 * breath, 2.5 * Math.sin(clock * Mth.TWO_PI / 200 + whale)};
         }
         case COME -> {
            double[] r = RAIL[spot];
            double up = ease(t / COMES);
            return new double[]{r[0] - 7 * (1 - up), r[1] - 26 * (1 - up) + .25 * breath, r[2], r[3], 26 * (1 - up) * Math.sin(Math.PI * up) + 1.2 * breath, (r[3] > 90 ? 7 : -7) * up};
         }
         case SINK -> {
            double[] r = RAIL[spot];
            double down = ease(t / 50);
            return new double[]{r[0] - 9 * down, r[1] - 28 * down, r[2], r[3], -18 * Math.sin(Math.PI * down), (r[3] > 90 ? 7 : -7) * (1 - down)};
         }
         default -> {
            double[] p = place(whale, does, spot, t, clock);
            if (does == END && t >= GATHER - 20 && t < GO + 14) {
               double[] e = END_AT[whale];
               double turn = ease((t - GATHER + 20) / 30) * (1 - ease((t - GO) / 14));
               double[] q = heading(p, place(whale, does, spot, t + 1, clock + 1));
               return new double[]{p[0], p[1] + .3 * breath, p[2], Mth.rotLerp((float)turn, (float)q[0], (float)e[3]), q[1] * (1 - turn), 0};
            }
            double[] q = heading(p, place(whale, does, spot, t + 1, clock + 1));
            return new double[]{p[0], p[1], p[2], q[0], q[1], roll(whale, does, spot, t, clock, q[0])};
         }
      }
   }

   /** Leans into her turns. */
   private static double roll(int whale, int does, int spot, double t, double clock, double yaw) {
      double[] a = place(whale, does, spot, t + 4, clock + 4), b = place(whale, does, spot, t + 5, clock + 5);
      return Math.clamp(-Mth.wrapDegrees(heading(a, b)[0] - yaw) * 2.2, -34, 34);
   }

   private static double[] heading(double[] p, double[] q) {
      double dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2], l = Math.hypot(dx, dz);
      return new double[]{Math.toDegrees(Math.atan2(dx, dz)), Math.clamp(Math.toDegrees(Math.atan2(dy, Math.max(.05, l))) * .85, -58, 58)};
   }

   static double ease(double x) {
      x = Math.clamp(x, 0, 1);
      return x * x * (3 - 2 * x);
   }

   private static double[] mix(double[] a, double[] b, double t) {
      return new double[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
   }

   /** Far out round the fleet. */
   private static double[] circle(int whale, double clock) {
      double a = whale * 2.15 + clock * Mth.TWO_PI / ROUND, r = whale == MOTHER ? 70 : 108 + 9 * whale;
      return new double[]{Math.cos(a) * r, whale == MOTHER ? 70 + 3 * Math.sin(a * 3) : 24 + 9 * whale + 6 * Math.sin(a * 4), Math.sin(a) * r};
   }

   private static final double[][] END_AT = {{-23, 1, 8, 172}, {-24, 1, 30, 176}, {21, 1, 14, 182}, {33, 13, -10, -4}};

   /** Over the ship she was tied to: across, up, along her keel; she dives under the cloud first. */
   private static final double[][] OVER_HOME = {{-20, 5, 0}, {-24, 1, -14}, {-36, -8, -24}, {-49, -11, -14}, {-46, -4, 0}, {-26, 6, 2}, {0, 11, 1}, {15, 17, 6}, {23, 32, 20}, {16, 48, 40}};
   /** Over the Longreach, from the rail to the west; she goes down again on the other side, short of the Quiet One. */
   private static final double[][] OVER_SHIP = {{-20.4, 0, 8}, {-27, -7, 6}, {-40, -10, 4}, {-36, -1, 5}, {-17, 9, 5}, {1, 13, 5}, {15, 9.5, 10}, {24, 0, 19}, {27, -13, 31}, {27, -26, 44}};

   private static double[] spline(double[][] p, double s) {
      s = Math.clamp(s, 0, p.length - 1.0001);
      int i = (int)s;
      double u = s - i;
      double[] a = p[Math.max(0, i - 1)], b = p[i], c = p[i + 1], d = p[Math.min(p.length - 1, i + 2)], out = new double[3];
      for (int k = 0; k < 3; k++) {
         out[k] = .5 * (2 * b[k] + (c[k] - a[k]) * u + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * u * u + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * u * u * u);
      }
      return out;
   }

   private static double[] place(int whale, int does, int spot, double t, double clock) {
      switch (does) {
         case OUT -> {
            if (spot >= 3) {
               // tied at the Longreach: from there she takes the way over that ship
               double[] h = HOME[spot], p = over(spot == 5, (t - RUNS) / (WIND - RUNS));
               double[] at = mix(new double[]{h[0], h[1], h[2]}, p, ease((t - RUNS) / 26));
               return mix(at, circle(whale, clock), ease((t - WIND - 60) / 160));
            }
            double s = Math.max(0, (t - RUNS) / (WIND - RUNS)) * 6;
            double[] p = spline(OVER_HOME, s), h = GateA7Place.out(new int[]{GateA7Place.SLOTS[spot][0], GateA7Place.SLOTS[spot][1], GateA7Place.SLOTS[spot][2], GateA7Place.SLOTS[spot][3]}, 0, p[0], p[1], p[2]);
            if (s > 8.9) {
               h[1] += (s - 8.9) * 2;
            }
            return mix(h, circle(whale, clock), ease((t - WIND - 14) / 170));
         }
         case OVER -> {
            double[] r = RAIL[spot];
            return mix(new double[]{r[0], r[1], r[2]}, over(false, t / WIND_AGAIN), ease(t / 20));
         }
         case END -> {
            double[] e = END_AT[whale];
            if (t < GATHER) {
               double up = ease(t / GATHER);
               return new double[]{e[0] * (1.5 - .5 * up), e[1] - 30 * (1 - up) * (1 - up), e[2] - (1 - up) * 14 * Math.cos(Math.toRadians(e[3]))};
            }
            if (t < GO) {
               return new double[]{e[0], e[1], e[2]};
            }
            return rising(whale, e, t);
         }
         default -> {
            return circle(whale, clock);
         }
      }
   }

   /** Out and round the masts, and up, and away. */
   private static double[] rising(int whale, double[] e, double t) {
      double s = t - GO - (whale == MOTHER ? 10 : whale * 4), g = Math.max(0, s), a0 = Math.atan2(e[2], e[0]), r0 = Math.hypot(e[0], e[2]);
      double a = a0 - g * g / (g + 40) * .032, out = ease(g / 50), r = r0 + (56 - r0) * out + g * g * .0024;
      return new double[]{Math.cos(a) * r, e[1] + g * g / (g + 60) * (whale == MOTHER ? 1.0 : 1.12), Math.sin(a) * r};
   }

   private static double[] over(boolean east, double share) {
      double[] p = spline(OVER_SHIP, Math.max(0, share) * 5);
      return p;
   }

   private static double[] mother(int does, int spot, double t, double clock) {
      double breath = Math.sin(clock * Mth.TWO_PI / 200);
      double[] a = CALM[0], b = CALM[1];
      if (does == END) {
         double[] from = spot == 1 ? new double[]{b[0], b[1], b[2]} : circle(MOTHER, clock);
         double[] e = END_AT[MOTHER];
         if (t < GO) {
            double u = ease(t / GATHER), away = spot == 1 ? 0 : Math.sin(Math.PI * Math.min(1, t / GATHER)) * 12;
            double[] p = mix(from, new double[]{e[0], e[1], e[2]}, u);
            return new double[]{p[0] + away, p[1] + .6 * breath, p[2], spot == 1 ? b[3] + (e[3] - b[3]) * u : Mth.rotLerp((float)u, (float)heading(from, circle(MOTHER, clock + 1))[0], (float)e[3]), 2 * breath, 0};
         }
         double[] p = rising(MOTHER, e, t), q = heading(p, rising(MOTHER, e, t + 1));
         double turn = ease((t - GO - 8) / 40);
         return new double[]{p[0], p[1], p[2], Mth.rotLerp((float)turn, (float)e[3], (float)q[0]), q[1] * turn, -16 * turn};
      }
      if (does == FREE) {
         double[] from = {b[0], b[1], b[2]}, to = circle(MOTHER, clock);
         // up and away from the ship first, and only then round her
         double[] mid = {48, 52, 14};
         double u = ease((t - 14) / 150), k = 1 - u;
         double[] p = {k * k * from[0] + 2 * k * u * mid[0] + u * u * to[0], k * k * from[1] + 2 * k * u * mid[1] + u * u * to[1], k * k * from[2] + 2 * k * u * mid[2] + u * u * to[2]};
         float yaw = (float)heading(to, circle(MOTHER, clock + 1))[0];
         return new double[]{p[0], p[1], p[2], Mth.rotLerp((float)ease((t - 60) / 110), (float)b[3], yaw), 24 * Math.sin(Math.PI * ease((t - 6) / 150)), -10 * u};
      }
      double u = does == TIED ? 0 : does == HAULED ? ease(t / 60) : 1, shiver = does == HAULED ? .12 * Math.sin(clock * Mth.TWO_PI / 7) : 0, sing = does == SINGS ? Math.sin(clock * Mth.TWO_PI / 80) : 0;
      return new double[]{a[0] + (b[0] - a[0]) * u + shiver, a[1] + (b[1] - a[1]) * u + (.9 - .5 * u) * breath + sing * .6, a[2] + (b[2] - a[2]) * u, a[3] + (b[3] - a[3]) * u + 1.4 * Math.sin(clock * Mth.TWO_PI / 400) * (1 - u), a[4] + (b[4] - a[4]) * u + breath + 2.2 * sing, (a[4] * .8) * (1 - u) + 7 * u + 1.5 * sing};
   }

   /** A point of a whale (in her own numbers, a hundred long, her nose to +z) in the gate's, in the first arrangement. */
   public static double[] point(int whale, double[] lie, double px, double py, double pz) {
      double k = SIZE[whale], yaw = Math.toRadians(lie[3]), pitch = Math.toRadians(lie[4]), roll = Math.toRadians(lie[5]);
      double x = px * Math.cos(roll) - py * Math.sin(roll), y = px * Math.sin(roll) + py * Math.cos(roll), z = pz;
      double y2 = y * Math.cos(pitch) + z * Math.sin(pitch), z2 = -y * Math.sin(pitch) + z * Math.cos(pitch);
      return new double[]{lie[0] + (x * Math.cos(yaw) + z2 * Math.sin(yaw)) * k, lie[1] + y2 * k, lie[2] + (-x * Math.sin(yaw) + z2 * Math.cos(yaw)) * k};
   }

   /** Where the chain of a whale begins, on the ship's side: slots, places of a hold, the Mother's windlass. */
   static double[] windlass(int whale, int spot) {
      if (whale == MOTHER) {
         return new double[]{11, 2, 0};
      }
      if (spot >= 3) {
         return new double[][]{{-12, 1.2, -16}, {-12, 1.2, 17}, {12, 1.2, 17}}[spot - 3];
      }
      return GateA7Place.out(GateA7Place.SLOTS[spot], 0, -6, 1.5, 0);
   }

   /** Where the green pin stands. */
   static double[] pin(int whale, int spot) {
      if (whale == MOTHER) {
         return new double[]{8.6, 0, 0};
      }
      if (spot >= 3) {
         return new double[][]{{-10.6, 0, -16}, {-10.6, 0, 17}, {10.6, 0, 17}}[spot - 3];
      }
      return GateA7Place.out(GateA7Place.SLOTS[spot], 0, -4, 0, 0);
   }

   /** Where a hand can be laid on her: on the deck, at the rail. */
   static double[] brow(int spot) {
      double[] r = RAIL[spot];
      return new double[]{-12.4, 0, r[2] + (r[3] > 90 ? -14.5 : 14.5)};
   }

   /** The point of a chain on a whale: under the band. */
   public static double[] band(int whale, double[] lie) {
      double side = whale == MOTHER ? -6.4 : 0;
      return point(whale, lie, side, whale == MOTHER ? -7.4 : -8.2, 1);
   }
}
