package com.hollowcrown.client;

/**
 * When the Greywaste's air does what: a pure function of the world's age in ticks, so every player in a world sees the
 * same (docs/overhaul/outer/ash-weather.md). No game classes: hollowcrown/tools/WasteAirShare.java counts the shares.
 *
 * Time runs in spells of five minutes, six to a half hour. Each half hour holds one storm, always followed by a clear
 * spell (the wind has carried the ash off), and four quieter spells in a shuffled order.
 */
public final class WasteAirClock {
   public static final int SPELL = 6000, BLOCK = 6, TURN = 1300;
   public static final int HAZE = 0, FALL = 1, CLEAR = 2, STORM = 3;
   public static final String[] NAMES = {"haze", "fall", "clear", "storm"};
   /** The storm's own hours, in ticks from its spell's start: wind up, ash up, ash down, wind down. The worst lasts 90 s. */
   private static final double WIND_UP = 1500, THICK_FROM = 900, THICK = 2300, THIN_FROM = 4100, THIN = 5500, WIND_FROM = 4300, WIND_DOWN = 6900;
   /** Blocks one sees at the storm's worst, before the land's own share. */
   private static final double STORM_SIGHT = 68;
   // sight in blocks, ash fall 0 to 1, wind 0 to 1, clearness 0 to 1
   private static final double[][] KIND = {{340, 0.34, 0.22, 0}, {215, 1.0, 0.12, 0}, {1500, 0.03, 0.30, 1}, {290, 0.4, 0.3, 0}};

   /** The air at one moment. `tint`: -1 cool to 1 warm. `angle`: where the wind blows to, in radians from +x towards +z. */
   public record Air(double sight, double fall, double wind, double storm, double clear, double tint, double angle) {
   }

   private WasteAirClock() {
   }

   /** What kind of spell the n-th is. */
   public static int kind(long n) {
      long block = Math.floorDiv(n, BLOCK);
      int at = (int) Math.floorMod(n, BLOCK);
      int storm = 1 + (int) (hash(block, 11) * 4); // 1 to 4: a quiet spell before it and the clear one after it lie in the same half hour
      if (at == storm) {
         return STORM;
      }
      if (at == storm + 1) {
         return CLEAR;
      }
      int left = at < storm ? at : at - 2, turn = (int) (hash(block, 12) * 4);
      return new int[] {HAZE, FALL, HAZE, CLEAR}[(left + turn) % 4];
   }

   public static Air at(double ticks) {
      long n = (long) Math.floor(ticks / SPELL);
      double in = ticks - n * (double) SPELL;
      double[] now = KIND[kind(n)];
      double[] v = now;
      // spells melt into each other round their borders
      if (in < TURN / 2.0) {
         v = mix(KIND[kind(n - 1)], now, smooth(-TURN / 2.0, TURN / 2.0, in));
      } else if (in > SPELL - TURN / 2.0) {
         v = mix(now, KIND[kind(n + 1)], smooth(SPELL - TURN / 2.0, SPELL + TURN / 2.0, in));
      }
      double thick = 0, blow = 0;
      for (int k = 0; k < 2; k++) { // this spell's storm, or the end of the last one's wind
         if (kind(n - k) == STORM) {
            double t = in + k * SPELL;
            thick = Math.max(thick, smooth(THICK_FROM, THICK, t) * (1 - smooth(THIN_FROM, THIN, t)));
            blow = Math.max(blow, smooth(0, WIND_UP, t) * (1 - smooth(WIND_FROM, WIND_DOWN, t)));
         }
      }
      double drift = 0.24 * noise(ticks / 2700, 21) * (1 - thick);
      return made(v[0] * Math.exp(drift), v[1] * (1 + 0.3 * noise(ticks / 1500, 22)), v[2], v[3], thick, blow, ticks);
   }

   /** A state held still, for pictures and tests; the small drifts go on. */
   public static Air held(int kind, double ticks) {
      double[] v = KIND[kind];
      return made(v[0], v[1], v[2], v[3], kind == STORM ? 1 : 0, kind == STORM ? 1 : 0, ticks);
   }

   private static Air made(double sight, double fall, double wind, double clear, double thick, double blow, double ticks) {
      return new Air(Math.exp(Math.log(sight) + (Math.log(STORM_SIGHT) - Math.log(sight)) * thick), Math.max(0, fall + (0.6 - fall) * thick), wind + (1 - wind) * blow, thick, clear * (1 - thick),
            noise(ticks / 4300, 23), 0.55 * noise(ticks / 9000, 24)); // from the west, as the drifts lie
   }

   /** The wind's gusts, about 0.55 to 1.35. */
   public static double gust(double ticks) {
      return 0.95 + 0.28 * noise(ticks / 46, 25) + 0.17 * noise(ticks / 17, 26);
   }

   private static double[] mix(double[] a, double[] b, double t) {
      double[] out = new double[a.length];
      out[0] = Math.exp(Math.log(a[0]) + (Math.log(b[0]) - Math.log(a[0])) * t);
      for (int i = 1; i < a.length; i++) {
         out[i] = a[i] + (b[i] - a[i]) * t;
      }
      return out;
   }

   static double smooth(double from, double to, double v) {
      double t = Math.max(0, Math.min(1, (v - from) / (to - from)));
      return t * t * (3 - 2 * t);
   }

   /** Smooth noise along a line, -1 to 1. */
   private static double noise(double x, int salt) {
      long i = (long) Math.floor(x);
      double t = x - i;
      double a = hash(i, salt), b = hash(i + 1, salt);
      return 2 * (a + (b - a) * t * t * (3 - 2 * t)) - 1;
   }

   private static double hash(long n, int salt) {
      long h = n * 0x9E3779B97F4A7C15L + salt * 0xC2B2AE3D27D4EB4FL;
      h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
      h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
      return ((h ^ h >>> 31) >>> 11) * 0x1.0p-53;
   }
}
