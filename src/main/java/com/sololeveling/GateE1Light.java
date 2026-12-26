package com.sololeveling;

/**
 * The light of The Last Lamp (docs/gates/e1-last-lamp.md, section 2) as plain arithmetic: the server asks it who can be hurt,
 * the art draws it. One number holds an arm's angle, speed and width, so what is drawn is what counts. Angles are degrees
 * from south to the east: x = sin, z = cos. All places are the gate's own.
 */
public final class GateE1Light {
   /** Where an arm begins, half its width in degrees, and how far a storm lamp's ring reaches. */
   public static final double INNER = 4.2, HALF = 24.0, STORM = 4.5;
   /** Turning; growing thin before the Burning Glass; burning; running free and stopping at the end; going out; dark. */
   public static final int TURN = 0, WARN = 1, BURN = 2, LAST = 3, GOING = 4, OUT = 5;
   /** Ticks: how long it takes to grow thin, to stop, to go out. */
   public static final int THIN = 20, STOPS = 50, GOES = 40;
   /** The gallery's rail, the deck's edge, and between what the gallery can be crossed. */
   public static final double RAIL = 26.3, DECK = 16.4;
   /** A Rower's lane: how far from the middle it begins, half its width, its greatest length. */
   public static final double LANE_FROM = 30.0, LANE = 1.4, LANE_LONG = 24.0;
   /** How wide Wick's bell comes down, how wide oil burns, and half the sector of the Burning Glass. */
   public static final double BELL = 2.4, OIL = 2.2, GLASS = 60.0;
   /** The colour of every warning. */
   public static final int CRIMSON = 0xFF3048;

   private GateE1Light() {
   }

   static int pack(double angle, double speed, double half, boolean two, int mode) {
      int a = Math.floorMod((int)Math.round(angle * 4096.0 / 360.0), 4096), s = Math.clamp(Math.round(speed * 20.0), -127, 127) + 128;
      return a | s << 12 | Math.clamp(Math.round(half), 0, 31) << 20 | (two ? 1 << 25 : 0) | mode << 26;
   }

   public static int mode(int state) {
      return state >>> 26 & 7;
   }

   public static double speed(int state) {
      return ((state >>> 12 & 255) - 128) / 20.0;
   }

   /** Where the first arm points after so many ticks. */
   public static double angle(int state, double since) {
      double from = (state & 4095) * 360.0 / 4096.0, speed = speed(state);
      if (mode(state) == LAST) {
         double t = Math.min(since, STOPS);
         return from + speed * (t - t * t / (2.0 * STOPS));
      }
      return from + speed * since;
   }

   /** 1, or 2 with one opposite. */
   public static int arms(int state) {
      return (state >>> 25 & 1) + 1;
   }

   /** Half the width of this arm in degrees; 0 when it is out. */
   public static double half(int state, double since, int arm) {
      double half = state >>> 20 & 31;
      return switch (mode(state)) {
         case WARN -> HALF + (half - HALF) * smooth(since / THIN);
         case LAST -> arm == 0 ? half : half * (1.0 - smooth(since / STOPS));
         case GOING -> half * (1.0 - smooth(since / GOES));
         case OUT -> 0.0;
         default -> half;
      };
   }

   /** Whether a round body stands in an arm, if only with its edge. Nothing throws a shadow. */
   public static boolean lit(int state, double since, double x, double z, double body) {
      double d = Math.hypot(x, z);
      if (d + body < INNER) {
         return false;
      }
      double at = Math.toDegrees(Math.atan2(x, z)), angle = angle(state, since);
      for (int arm = 0; arm < arms(state); arm++) {
         double half = half(state, since, arm);
         if (half <= 0.05) {
            continue;
         }
         double off = Math.abs(wrap(at - angle - arm * 180.0)) - half;
         if (off <= 0.0 || (off < 90.0 ? d * Math.sin(Math.toRadians(off)) : d) <= body) {
            return true;
         }
      }
      return false;
   }

   /** Whether a round body stands in a ring of light. */
   public static boolean ringed(double lampX, double lampZ, double reach, double x, double z, double body) {
      return Math.hypot(x - lampX, z - lampZ) <= reach + body;
   }

   public static double wrap(double degrees) {
      double d = degrees % 360.0;
      return d > 180.0 ? d - 360.0 : d <= -180.0 ? d + 360.0 : d;
   }

   public static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   /** How long a Rower's lane is, from here along a hunter's yaw: over the rail, along the gallery, and to its other rail or the deck's wall. */
   public static double lane(double x, double z, double yaw) {
      double dx = -Math.sin(Math.toRadians(yaw)), dz = Math.cos(Math.toRadians(yaw));
      boolean in = false;
      for (double s = 0.0; s < LANE_LONG; s += 0.25) {
         double r = Math.hypot(x + dx * s, z + dz * s);
         in |= r < 23.0;
         if (r < 18.6 || in && r > 23.6) {
            return s;
         }
      }
      return LANE_LONG;
   }

   /** The storm lamps: x, the ground's height, z. Four on the gallery, two on the deck. */
   static double[][] lamps(int arrangement) {
      double[] gallery = arrangement == 0 ? new double[]{50, 130, 230, 310} : new double[]{40, 145, 215, 320}, deck = arrangement == 0 ? new double[]{90, 270} : new double[]{45, 225};
      double[][] all = new double[6][];
      for (int i = 0; i < 6; i++) {
         double a = Math.toRadians(i < 4 ? gallery[i] : deck[i - 4]), r = i < 4 ? 21.0 : 11.5;
         all[i] = new double[]{Math.round(Math.sin(a) * r), i < 4 ? 0 : 4, Math.round(Math.cos(a) * r)};
      }
      return all;
   }
}
