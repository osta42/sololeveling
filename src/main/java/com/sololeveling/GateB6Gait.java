package com.sololeveling;

/**
 * How the giant walks (docs/gates/b6-walking-hill.md, section 3), told from one clock, so that the server's thuds and the
 * client's limbs are the same steps. Nothing here ever moves a hunter: the land goes by, and dips.
 */
public final class GateB6Gait {
   /** The clock both sides read: it comes round after a whole number of strides and of lands. */
   public static final long CLOCK = 72000L;
   /** The ending: it slows down for so long, then sits down between these ticks; the land comes up by so much. */
   public static final int SLOWS = 110, SITS = 160, SAT = 260;
   public static final double RISE = 33;
   /** The hand: over his head, closed, lifted, let go, and back to its walk. */
   public static final int OVER = 46, SHUT = 58, LIFTED = 72, LETS = 116, AWAY = 172;
   public static final double LIFT = 5;

   private GateB6Gait() {
   }

   /** Ticks it has walked: the clock itself, until the ending began {@code since} ticks ago; then slower and slower. */
   public static double walked(double clock, boolean ending, double since) {
      if (!ending) {
         return clock;
      }
      double t = Math.min(since, SLOWS);
      return clock - since + t - t * t / (2 * SLOWS);
   }

   private static double ramp(double t, double from, double to) {
      double x = Math.clamp((t - from) / (to - from), 0.0, 1.0);
      return x * x * (3 - 2 * x);
   }

   /** How much of its stride is left in the ending: 1 while it walks, 0 when it stands. */
   public static double stride(boolean ending, double since) {
      return ending ? 1 - ramp(since, SLOWS - 70, SLOWS) : 1;
   }

   /** How far the land has come up in the ending. */
   public static double risen(boolean ending, double since) {
      return ending ? RISE * ramp(since, SITS, SAT) : 0;
   }

   /** The land dips when a foot comes down, and comes back. */
   public static double dip(double walked) {
      double t = Math.floorMod((long)Math.floor(walked), (long)GateB6Shapes.STEP) + walked - Math.floor(walked);
      return 0.42 * ramp(t, 0, 5) * (1 - ramp(t, 6, 34));
   }

   /** It rocks fore and aft, half a degree. */
   public static double pitch(double walked) {
      return 0.5 * Math.sin(Math.PI * 2 * walked / (2 * GateB6Shapes.STEP));
   }

   /** Which limb comes down at this footfall (counted from the clock). */
   public static int limb(long walked) {
      return (int)Math.floorMod(walked / GateB6Shapes.STEP, 4L);
   }

   /** Where limb k's foot is: how far south of its middle place, and how high over the land. */
   public static double[] foot(int k, double walked) {
      double at = walked / GateB6Shapes.STRIDE - k * 0.25, f = at - Math.floor(at), half = GateB6Shapes.SPEED * GateB6Shapes.STRIDE * 0.75 / 2;
      if (f < 0.75) {
         return new double[] {-half + 2 * half * f / 0.75, 0};
      }
      double t = (f - 0.75) / 0.25;
      return new double[] {half - 2 * half * ramp(t, 0, 1), 8.5 * Math.sin(Math.PI * t)};
   }

   /** How high over the ground the one in its hand is, so many ticks after the hand set out. */
   public static double carried(double t) {
      double shake = t > LIFTED && t < LETS ? 0.5 * Math.sin((t - LIFTED) * 0.7) : 0;
      return t < SHUT || t > LETS + 8 ? 0 : LIFT * ramp(t, SHUT, LIFTED) * (t < LETS ? 1 : 1 - Math.pow((t - LETS) / 8.0, 2)) + shake;
   }
}
