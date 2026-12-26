package com.sololeveling;

/**
 * The sums of The Low-Tide Court that the server and the client's art share (docs/gates/d7-low-tide-court.md, sections 2, 3
 * and 8): when the King's shell is open, where a wave runs and where one is out of its way, and where water lies. All places
 * are the gate's own.
 */
public final class GateD7Tide {
   /** What warns: violet, which bright sand and coral never have. */
   public static final int WARNS = 0x6A28E8;
   /** The moods its art knows: the sea far out, creatures half down, he has risen, he is below half, the same in a red gate, and it comes in. */
   public static final int OUT = 0, STIRS = 1, LORD = 2, HALF = 3, RED = 4, IN = 5;
   /** A wave: blocks a tick, where it begins, how high it reaches, how deep the lee behind something is. */
   public static final double RUN = 0.5, FROM = -46.0, TALL = 0.85, LEE = 4.0;
   /** Ticks a wave runs before it is over the bar. */
   public static final int CROSSES = 168;
   /** The stern, as something to stand behind: its half width and its face. */
   private static final double STERN = 9.0, FACE = -30.0;

   private GateD7Tide() {
   }

   public static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3.0 - 2.0 * t);
   }

   // ---------------------------------------------------------------- water that lies

   /** Below 1 it is inside this pool. */
   public static double pool(double[] p, double x, double z) {
      double u = (x - p[0]) / p[2], w = (z - p[1]) / p[3], a = Math.atan2(u, w);
      return Math.hypot(u, w) / (1.0 + 0.1 * Math.sin(a * 3 + p[0]) + 0.05 * Math.sin(a * 5 + p[1]));
   }

   /** A pool lies here in either arrangement: nothing small is strewn there. */
   static boolean wet(double x, double z) {
      for (double[][] all : GateD7Place.POOLS) {
         for (double[] p : all) {
            if (pool(p, x, z) < 1.25) {
               return true;
            }
         }
      }
      return false;
   }

   public static boolean pooled(int arrangement, double x, double z) {
      for (double[] p : pools(arrangement)) {
         if (pool(p, x, z) < 1.0) {
            return true;
         }
      }
      return false;
   }

   public static double[][] pools(int arrangement) {
      return GateD7Place.POOLS[arrangement & 1];
   }

   public static double inside(double x, double z) {
      return GateD7Place.inside(x, z);
   }

   public static double shore(double x, double z) {
      return GateD7Place.shore(x, z);
   }

   /** In the ending: how far south the water has come, so many ticks after he fell. */
   public static double comes(double t) {
      return -62.0 + 100.0 * smooth((t - 44.0) / 130.0);
   }

   /** In the ending: how high it stands over the bar. */
   public static double stands(double t) {
      return 0.03 + 0.3 * smooth((t - 90.0) / 130.0);
   }

   /** Where a gull was carved: its art flies it from there. */
   public static double[] gull(int n) {
      double a = Math.PI * 2 * Sculpt.hash(n, 1, 29), r = 12 + 18 * Sculpt.hash(n, 2, 29);
      return new double[]{Math.cos(a) * r, 13 + 9 * Sculpt.hash(n, 3, 29), GateD7Place.COURT + Math.sin(a) * r};
   }

   // ---------------------------------------------------------------- the wave

   /** Where a wave's front is after so many ticks, along the way it runs. */
   public static double front(double ticks) {
      return FROM + RUN * ticks;
   }

   /** Something here breaks the wave: {@code west} for one that comes from there and not from the north. The King stands at {@code kx, kz}. */
   public static boolean lee(int arrangement, double x, double z, boolean west, double kx, double kz) {
      if (!west && Math.abs(x + 2.0) < STERN && z > FACE - 1.0 && z < FACE + LEE + 1.0 || west && x > 8.0 && x < 8.0 + LEE && z < FACE && z > FACE - 7.0) {
         return true;
      }
      for (double[] s : GateD7Place.SEATS[arrangement & 1]) {
         if (behind(s[1], s[2], 2.3, x, z, west)) {
            return true;
         }
      }
      for (double[] r : GateD7Place.ROCKS[arrangement & 1]) {
         if (behind(r[0], r[1], r[2], x, z, west)) {
            return true;
         }
      }
      return behind(kx, kz, 1.7, x, z, west);
   }

   private static boolean behind(double bx, double bz, double r, double x, double z, boolean west) {
      double on = west ? x - bx : z - bz, off = Math.abs(west ? z - bz : x - bx);
      return on > -0.5 && on < r + LEE && off < r;
   }

   public static double[][] seats(int arrangement) {
      return GateD7Place.SEATS[arrangement & 1];
   }

   public static double[][] rocks(int arrangement) {
      return GateD7Place.ROCKS[arrangement & 1];
   }
}
