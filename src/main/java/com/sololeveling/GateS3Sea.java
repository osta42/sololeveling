package com.sololeveling;

/**
 * The Parted Sea's edge (docs/gates/s3-parted-sea.md, section 3): where the two walls of water stand, as plain arithmetic
 * that the builder, the server and the art all use, so that what is seen is what throws a hunter back. There is no block of
 * water. The sea is 48 slices of 4.5 blocks, from the shore to the drowned gate, in five parts that open and close alone.
 */
public final class GateS3Sea {
   /** Where the sea begins, how long a slice is, how many there are, and how high the water stands. */
   public static final double START = 98.0, LONG = 4.5;
   public static final int SLICES = 48;
   public static final double TOP = 64.0;
   /** Each part's first slice; the last number is the end. */
   private static final int[] FIRST = {0, 8, 16, 24, 32, 48};
   public static final int PARTS = 5, FLOOR = 4;
   /** A cap this wide holds nothing back; at the other the walls have met. */
   public static final int OPEN = 36, SHUT = -5;
   /** Where a part's shape stands, on the bed: near its middle, and never more than 200 from the beach, or it would not be drawn from there. */
   public static final int[] AT = {80, 44, 8, -28, -60}, UP = {52, 39, 26, 13, 0};
   /** The four terraces and the stairs: from, to, height above, height below. */
   static final int[][] TERRACES = {{64, 84, 52}, {29, 51, 39}, {-6, 16, 26}, {-39, -19, 13}};
   static final int[][] STAIRS = {{98, 84, 66, 52}, {64, 51, 52, 39}, {29, 16, 39, 26}, {-6, -19, 26, 13}, {-39, -52, 13, 0}};

   private GateS3Sea() {
   }

   private static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   /** Smooth noise from 0 to 1, as in the scene this gate comes from. */
   public static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = smooth(x - i), w = smooth(z - j);
      return (Sculpt.hash(i, j, seed) * (1 - u) + Sculpt.hash(i + 1, j, seed) * u) * (1 - w) + (Sculpt.hash(i, j + 1, seed) * (1 - u) + Sculpt.hash(i + 1, j + 1, seed) * u) * w;
   }

   /** The middle of the road. */
   public static double middle(int arrangement, double z) {
      return z < -58 || z > 102 ? 0.0 : (arrangement == 0 ? 8.0 : -8.0) * Math.sin(2 * Math.PI * (102 - z) / 160.0);
   }

   /** The height of the bed under hunters' feet. */
   public static double bed(double z) {
      if (z >= 98) {
         return 66;
      }
      for (int[] s : STAIRS) {
         if (z <= s[0] && z >= s[1]) {
            return s[2] + (s[3] - s[2]) * (s[0] - z) / (s[0] - s[1]);
         }
      }
      for (int[] t : TERRACES) {
         if (z > t[0] && z < t[1]) {
            return t[2];
         }
      }
      return 0;
   }

   /** The terrace this lies on, 0 to 3, or -1. */
   public static int terrace(double z) {
      for (int i = 0; i < 4; i++) {
         if (z >= TERRACES[i][0] && z <= TERRACES[i][1]) {
            return i;
         }
      }
      return -1;
   }

   /** Half the dry width at the bed, with nothing holding or letting go. */
   public static double half(double z) {
      if (z <= -52) {
         return z < -105 ? 14 : Math.max(14.0, Math.sqrt(Math.max(0.0, 900 - (z + 78) * (z + 78))));
      }
      double wide = 0;
      for (int[] t : TERRACES) {
         wide = Math.max(wide, smooth((z - t[0] + 4.5) / 9) * smooth((t[1] + 4.5 - z) / 9));
      }
      return 15 + 9 * wide;
   }

   /** The middle of the gallery in the reef (arrangement 1). */
   static double gallery(double z) {
      double[][] line = {{35, -21}, {24, -27}, {4, -27}, {-12, -25}, {-23, -16}};
      if (z >= line[0][0]) {
         return line[0][1];
      }
      for (int i = 0; i + 1 < line.length; i++) {
         if (z >= line[i + 1][0]) {
            return line[i][1] + (line[i + 1][1] - line[i][1]) * (line[i][0] - z) / (line[i][0] - line[i + 1][0]);
         }
      }
      return line[4][1];
   }

   /** The sea goes round the wreck, and round the reef: how wide it is held on the west side for that, or -1. */
   static double round(int arrangement, double z) {
      double in = smooth((44 - z) / 11) * smooth((z + 34) / 11);
      if (in <= 0) {
         return -1;
      }
      double x = arrangement == 0 ? -35.6 : gallery(z) - 5.4 - 9.0 * smooth((16 - z) / 6) * smooth((z + 8) / 6), h = half(z), wide = middle(arrangement, z) - x;
      return h + Math.max(0, wide - h) * in;
   }

   public static double end(int k) {
      return START - LONG * k;
   }

   public static int slice(double z) {
      return Math.clamp((int)Math.floor((START - z) / LONG), 0, SLICES - 1);
   }

   public static int part(int slice) {
      return slice < 8 ? 0 : slice < 16 ? 1 : slice < 24 ? 2 : slice < 32 ? 3 : 4;
   }

   public static int first(int part) {
      return FIRST[part];
   }

   /** How far from the middle the water stands at the end {@code k} of a slice, held back as far as {@code cap}. */
   private static double wide(int arrangement, int side, int k, double cap) {
      double z = end(k), w = Math.min(half(z), cap), r = side > 0 ? -1 : round(arrangement, z);
      return r < 0 ? w : Math.max(w, SHUT + (r - SHUT) * Math.clamp((cap - SHUT) / 19.0, 0.0, 1.0));
   }

   /** Where the skin is at the bed, at the end {@code k} of a slice ({@code side} -1 west, 1 east). */
   public static double at(int arrangement, int side, int k, double cap) {
      return middle(arrangement, end(k)) + side * wide(arrangement, side, k, cap);
   }

   /** Where the skin is at the bed. */
   public static double edge(int arrangement, int side, double z, double cap) {
      int k = slice(z);
      double t = Math.clamp((end(k) - z) / LONG, 0.0, 1.0);
      return at(arrangement, side, k, cap) * (1 - t) + at(arrangement, side, k + 1, cap) * t;
   }

   /** How much farther out it is at this height over the bed: out as it rises, then curling in. */
   public static double lean(double z, double high) {
      double t = TOP - bed(z);
      if (t < 3) {
         return 0;
      }
      double h = Math.clamp(high, 0.0, t);
      return 0.1 * h - 7.0 * (t / 64.0) * Math.pow(h / t, 5);
   }

   /** How far the tiles stand out of the true skin: hardly at the foot, more where nobody reaches. */
   static double swell(int side, double z, double high) {
      double much = 0.35 + 2.4 * smooth((high - 5) / 20);
      return much * (1.5 * noise(z + 400, high, 13, 5 + side) + 0.5 * noise(z + 400, high, 5, 8 + side) - 0.8);
   }

   /** What is seen of the skin there, for things that swim in it. */
   public static double face(int arrangement, int side, double z, double y, double cap) {
      double h = y - bed(z);
      return edge(arrangement, side, z, cap) + side * (lean(z, h) + swell(side, z, h));
   }

   // ---------------------------------------------------------------- how a part is told where to stand

   /** What a part's prop is told: the cap it leaves, the cap it goes to, the ticks that takes, and whether the slices follow one another from the north. */
   static int pack(int from, int to, int ticks, boolean follow) {
      return from + 5 | to + 5 << 6 | Math.min(255, ticks / 5) << 12 | (follow ? 1 << 20 : 0);
   }

   /** Ticks between two slices that follow one another. */
   public static final int FOLLOW = 5;

   /** The cap of a slice now. */
   public static double cap(int state, double since, int slice) {
      int from = (state & 63) - 5, to = (state >> 6 & 63) - 5, ticks = (state >> 12 & 255) * 5;
      if ((state >> 20 & 1) != 0) {
         since -= FOLLOW * (FIRST[part(slice) + 1] - 1 - slice);
      }
      return ticks == 0 ? to : from + (to - from) * smooth(since / ticks);
   }
}
