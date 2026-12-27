package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * The paths through the valley: where they run and what they are worn from (docs/overhaul/valley-paths.md).
 * The four routes keep the winding lines they always had (Terrain.routeAngle) down to 376 from the centre; there each
 * bends round its gate camp's wall and finds its own way over the castle's meadow to the foot of the causeway. Small
 * side trails lead off them to the standing stones, hilltops with a view and hidden clearings; some are half lost. No
 * circular road, no straight one (owner, 2026-12-23). No game classes.
 */
public final class ValleyPaths {
   /** Where the causeway's ramp meets the meadow. */
   public static final int FOOT_X = 0, FOOT_Z = 214;
   /** Inside this distance the routes follow INNER instead of Terrain.routeAngle. */
   private static final double BEND = 376;

   /** The way in from the bend before each gate camp, by route number. North joins the western way; west and east join the southern one. */
   private static final double[][] INNER = {
         {-376, 10, -362, 22, -342, 35, -314, 42, -290, 52, -276, 78, -240, 98, -198, 110, -174, 144, -190, 188, -164, 220, -118, 212, -82, 238, -42, 234, -4, 256},
         {14, -376, 0, -364, -22, -352, -38, -330, -42, -302, -62, -280, -92, -268, -128, -218, -196, -196, -206, -132, -262, -92, -250, -40, -264, 20, -276, 78},
         {372, 51, 350, 42, 322, 38, 292, 40, 256, 28, 222, 46, 212, 86, 242, 124, 234, 168, 186, 178, 156, 210, 158, 252, 112, 274, 68, 252, 30, 262, 0, 250},
         {-14, 376, -32, 360, -37, 336, -32, 308, -14, 286, -4, 266, 4, 238, 0, 214}};
   /** The same as short straight pieces, x, z, x, z ..., with the last of the outer route before them. */
   private static final double[][] LINES = new double[4][];

   /** Kinds of side trail: well worn; half lost in the plants; the short spur from a route to its gate camp's entrance; a route's own way round the camp at the valley's mouth. */
   private static final int PLAIN = 0, FAINT = 1, SPUR = 2, ROUND = 3;
   /**
    * The side trails: kind, then the points each runs through from its fork. Found once by a search for the easiest
    * way over the finished land, with bends (tools: none needed at run time), then written down here.
    */
   private static final double[][] TRAILS = {
         {SPUR, -374, 10, -362, 4, -352, 1, -342, 0},
         {SPUR, 11, -376, 7, -364, 1, -353, 0, -342},
         {SPUR, 374, 51, 367, 34, 357, 12, 342, 0},
         {SPUR, -17, 377, -6, 366, 0, 354, 2, 342},
         {ROUND, -892, 1, -902, -8, -910, -16, -919, -23, -931, -25, -942, -23, -950, -18},
         {ROUND, 3, -902, -8, -907, -17, -913, -23, -921, -25, -931, -23, -942, -18, -950},
         {ROUND, 899, -12, 904, -2, 908, 10, 917, 20, 930, 25, 942, 23, 950, 18},
         {ROUND, 9, 905, -4, 906, -15, 911, -23, 920, -25, 931, -23, 942, -18, 950},
         {PLAIN, -416, 52, -432, 64, -443, 81, -447, 102, -450, 123, -446, 144, -444, 165, -443, 186, -434, 204, -417, 218, -396, 216, -375, 209, -357,
               221, -336, 227, -324, 243, -311, 261, -294, 277, -278, 294, -272, 304},
         {PLAIN, -479, -16, -475, -36, -489, -51, -503, -69, -504, -90, -504, -111, -510, -132, -499, -150, -492, -171, -490, -192, -483, -213, -473, -234,
               -472, -250},
         {FAINT, -698, 42, -712, 57, -727, 75, -742, 93, -755, 111, -756, 116},
         {PLAIN, -37, -450, -57, -458, -78, -462, -99, -463, -120, -465, -141, -461, -159, -448, -177, -435, -192, -421, -213, -413, -231, -401, -252,
               -391, -273, -387, -294, -387, -302, -386},
         {FAINT, -39, -638, -57, -653, -75, -669, -93, -680, -111, -692, -132, -700, -153, -700, -171, -686, -189, -676, -210, -679, -231, -684, -252,
               -684, -273, -684, -294, -683, -315, -678, -333, -669, -354, -668, -375, -672, -394, -662, -399, -642, -408, -624, -423, -609, -438, -594, -453,
               -579, -468, -564, -483, -549, -501, -535, -519, -519, -534, -505, -555, -496, -573, -488, -576, -486},
         {PLAIN, 39, -578, 57, -569, 78, -572, 96, -583, 117, -585, 138, -585, 159, -582, 180, -591, 195, -606, 200, -614},
         {FAINT, 200, -614, 222, -609, 243, -609, 264, -609, 282, -620, 303, -626, 310, -626},
         {FAINT, 8, -699, 23, -714, 36, -729, 54, -743, 72, -735, 87, -721, 105, -729, 120, -744, 138, -754, 153, -768, 171, -781, 192, -788, 212, -791,
               226, -798},
         {PLAIN, 559, 1, 557, 21, 555, 42, 555, 63, 548, 84, 561, 102, 575, 117, 586, 135, 591, 143},
         {PLAIN, 598, -35, 589, -54, 588, -75, 579, -93, 565, -111, 552, -129, 543, -147, 547, -168, 552, -189, 550, -210, 553, -231, 570, -246, 584, -261,
               595, -279, 610, -297, 612, -318, 615, -339, 618, -360, 620, -381, 621, -402, 622, -408},
         {FAINT, 399, 21, 402, 42, 394, 63, 400, 84, 402, 105, 396, 127, 394, 130},
         {FAINT, 47, 598, 69, 592, 90, 584, 108, 573, 129, 576, 150, 579, 168, 570, 183, 555, 196, 540, 205, 519, 219, 504, 234, 489, 249, 474, 267, 459,
               285, 450, 306, 442, 327, 433, 348, 424, 366, 414, 381, 400, 402, 393, 423, 384, 441, 374, 454, 364},
         {PLAIN, 18, 719, 36, 731, 57, 730, 75, 717, 87, 699, 108, 693, 129, 692, 142, 693, 148, 714, 153, 735, 168, 753, 189, 760, 207, 774, 223, 788,
               238, 794},
         {PLAIN, -13, 659, -33, 664, -51, 676, -69, 689, -90, 691, -111, 693, -132, 696, -153, 698, -174, 696, -195, 692, -216, 683, -237, 681, -258, 680,
               -276, 667, -294, 659, -307, 642, -324, 627, -342, 617, -363, 609, -384, 603, -405, 605, -426, 609, -447, 614, -468, 608}};

   /** A trail to one of the valley's sixteen places (docs/overhaul/VALLEY-JOURNEY.md, sections 5 and 6): it is only there once the place is. */
   private record Lead(String place, double... line) {
   }

   /**
    * Found the same way as the old ones, over the finished land, away from camps, rings and the other places. Where an old side
    * trail comes near, the new one leaves that and not the road. The Stone Yard's is only the few steps from the road to its gateposts.
    */
   private static final Lead[] LEADS = {
         new Lead("stone-yard", PLAIN, -456, 5, -459, 10, -463, 16),
         // from the road round to the front of the gate
         new Lead("westgate", PLAIN, -690, 50, -701, 59, -711, 73, -716, 91, -718, 108, -715, 121),
         // the few steps from the road to the barrow's forecourt
         new Lead("kings-barrow", PLAIN, 35, -542, 41, -538, 47, -532, 51, -526, 52, -522),
         // from the road to the passage under its columns, and a few steps from the old side trail to its northern way in
         new Lead("choir-steps", PLAIN, -33, 786, -46, 779, -58, 767, -70, 757, -80, 747, -88, 743),
         new Lead("choir-steps", PLAIN, -139, 697, -143, 701, -146, 706),
         new Lead("schoolhouse", PLAIN, -782, -50, -770, -70, -754, -90, -746, -98),
         new Lead("fever-house", FAINT, 546, -170, 570, -182, 590, -186),
         new Lead("root-cellar", PLAIN, 450, 366, 434, 350, 426, 330, 426, 310, 426, 290, 438, 270, 458, 246),
         new Lead("hunting-lodge", FAINT, -462, -570, -446, -554, -430, -546),
         new Lead("green-maze", FAINT, 278, 454, 286, 474, 294, 494, 294, 514),
         new Lead("night-bridge", PLAIN, -442, 194, -462, 202, -482, 218, -498, 230, -514, 242, -530, 246, -554, 250, -574, 258)};

   /** Whether trails and boards may lead to this place: it is built, or a test wants to see them all (-Dhollowcrown.valeleads=true, never in a real game). */
   static boolean leads(String place) {
      return Places.of(place) != null || Boolean.getBoolean("hollowcrown.valeleads");
   }

   /** What waits at the end of a trail: a hilltop's trodden ground. x, z. */
   static final int[][] LOOKOUTS = {{-417, 219}, {-302, -386}, {622, -408}, {238, 794}, {-468, 608}, {226, -798}};

   // the side trails as short pieces: x, z, dx, dz, 1 / length squared, kind; and which of them come near each square of 32 blocks
   private static final int CELL = 32, CELLS = 64;
   private static final double[][] PIECES;
   private static final int[][] INDEX = new int[CELLS * CELLS][];
   /** Side trails are known this far to either side. */
   private static final double REACH = 16;

   static {
      for (int i = 0; i < 4; i++) {
         double[] inner = curve(INNER[i], 0, 8);
         List<Double> all = new ArrayList<>();
         for (double r = 402; r > BEND + 1; r -= 3) {
            double a = Terrain.routeAngle(i, r);
            all.add(r * Math.cos(a));
            all.add(r * Math.sin(a));
         }
         for (double v : inner) {
            all.add(v);
         }
         LINES[i] = all.stream().mapToDouble(Double::doubleValue).toArray();
      }
      List<double[]> pieces = new ArrayList<>();
      List<List<Integer>> index = new ArrayList<>();
      for (int i = 0; i < CELLS * CELLS; i++) {
         index.add(null);
      }
      List<double[]> trails = new ArrayList<>(List.of(TRAILS));
      for (Lead lead : LEADS) {
         if (leads(lead.place)) {
            trails.add(lead.line);
         }
      }
      for (double[] trail : trails) {

         double[] line = curve(trail, 1, 4);
         for (int i = 0; i + 3 < line.length; i += 2) {
            double dx = line[i + 2] - line[i], dz = line[i + 3] - line[i + 1];
            for (int cx = cell(Math.min(line[i], line[i + 2]) - REACH); cx <= cell(Math.max(line[i], line[i + 2]) + REACH); cx++) {
               for (int cz = cell(Math.min(line[i + 1], line[i + 3]) - REACH); cz <= cell(Math.max(line[i + 1], line[i + 3]) + REACH); cz++) {
                  int k = cx * CELLS + cz;
                  if (index.get(k) == null) {
                     index.set(k, new ArrayList<>());
                  }
                  index.get(k).add(pieces.size());
               }
            }
            pieces.add(new double[] {line[i], line[i + 1], dx, dz, 1 / Math.max(1e-6, dx * dx + dz * dz), trail[0]});
         }
      }
      PIECES = pieces.toArray(new double[0][]);
      for (int i = 0; i < INDEX.length; i++) {
         INDEX[i] = index.get(i) == null ? null : index.get(i).stream().mapToInt(Integer::intValue).toArray();
      }
   }

   private ValleyPaths() {
   }

   private static int cell(double v) {
      return Math.floorDiv((int) Math.floor(v), CELL) + CELLS / 2;
   }

   /** A smooth curve through points (x, z, x, z ... from `from` on), as `steps` straight pieces between each two. */
   private static double[] curve(double[] p, int from, int steps) {
      int n = (p.length - from) / 2, k = 0;
      double[] out = new double[((n - 1) * steps + 1) * 2];
      for (int s = 0; s < n - 1; s++) {
         int a = Math.max(0, s - 1), c = s + 1, d = Math.min(n - 1, s + 2);
         for (int j = 0; j < steps; j++) {
            double t = j / (double) steps;
            for (int axis = 0; axis < 2; axis++) {
               double p0 = p[from + a * 2 + axis], p1 = p[from + s * 2 + axis], p2 = p[from + c * 2 + axis], p3 = p[from + d * 2 + axis];
               out[k++] = 0.5 * (2 * p1 + (p2 - p0) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (3 * p1 - p0 - 3 * p2 + p3) * t * t * t);
            }
         }
      }
      out[k++] = p[p.length - 2];
      out[k] = p[p.length - 1];
      return out;
   }

   /** The southern route from 446 out to the foot of the causeway, as x, z pairs: what the cypress avenue follows. */
   public static double[] avenue() {
      List<Double> out = new ArrayList<>();
      for (double r = 446; r > 403; r -= 2) {
         double a = Terrain.routeAngle(Terrain.VERDANT_TRAIL, r);
         out.add(r * Math.cos(a));
         out.add(r * Math.sin(a));
      }
      for (double v : LINES[Terrain.VERDANT_TRAIL]) {
         out.add(v);
      }
      return out.stream().mapToDouble(Double::doubleValue).toArray();
   }

   /** Blocks sideways to the middle of the nearest path of any kind; side trails count one more, being narrower. Side trails are only known within 16 blocks. */
   public static double way(int x, int z) {
      double way = main(x, z);
      return way <= 1 ? way : Math.min(way, 1 + side(x, z, null));
   }

   /** Blocks sideways to the nearest of the four routes; exact within about 80 blocks of one, at least 80 beyond. */
   public static double main(int x, int z) {
      double r2 = (double) x * x + (double) z * z;
      if (r2 > 480.0 * 480.0) {
         return Terrain.trail(x, z);
      }
      double best = r2 > BEND * BEND ? Terrain.trail(x, z) : 1e9;
      for (int i = 0; i < 4; i++) {
         best = Math.min(best, line(i, x, z));
      }
      return best;
   }

   private static double line(int route, int x, int z) {
      double[] line = LINES[route];
      double best = 1e9;
      for (int i = 0; i + 3 < line.length; i += 2) {
         double ax = line[i], az = line[i + 1];
         if (Math.abs(x - ax) > 100 || Math.abs(z - az) > 100) {
            continue;
         }
         double dx = line[i + 2] - ax, dz = line[i + 3] - az, t = Terrain.clamp(((x - ax) * dx + (z - az) * dz) / Math.max(1e-6, dx * dx + dz * dz));
         best = Math.min(best, Math.hypot(x - ax - t * dx, z - az - t * dz));
      }
      return best;
   }

   /** Blocks to the nearest side trail, 99 beyond REACH; its kind goes into `kind` if given. */
   private static double side(int x, int z, int[] kind) {
      int cx = cell(x), cz = cell(z);
      if (cx < 0 || cz < 0 || cx >= CELLS || cz >= CELLS || INDEX[cx * CELLS + cz] == null) {
         return 99;
      }
      // a trail never runs quite true: it wanders a block or two either way
      double wx = x + 3.4 * Terrain.noise(x / 17.0, z / 17.0, 873), wz = z + 3.4 * Terrain.noise(x / 17.0, z / 17.0, 874);
      double best = REACH * REACH;
      boolean found = false;
      for (int i : INDEX[cx * CELLS + cz]) {
         double[] p = PIECES[i];
         boolean wander = p[5] <= FAINT;
         double ax = (wander ? wx : x) - p[0], az = (wander ? wz : z) - p[1], t = Terrain.clamp((ax * p[2] + az * p[3]) * p[4]);
         double ex = ax - t * p[2], ez = az - t * p[3], d = ex * ex + ez * ez;
         if (d < best) {
            best = d;
            found = true;
            if (kind != null) {
               kind[0] = (int) p[5];
            }
         }
      }
      double d = found ? Math.sqrt(best) : 99;
      for (int[] look : LOOKOUTS) {
         if (Math.abs(x - look[0]) < REACH && Math.abs(z - look[1]) < REACH) {
            d = Math.min(d, Math.max(0, Math.hypot(x - look[0], z - look[1]) - 2.6)); // room to stand on top
         }
      }
      return d;
   }

   /** Which route's country a column lies in. */
   private static int route(int x, int z, double r) {
      if (r < BEND) {
         int best = 0;
         double d = 1e9;
         for (int i = 0; i < 4; i++) {
            double e = line(i, x, z);
            if (e < d - 0.01) {
               d = e;
               best = i;
            }
         }
         return best;
      }
      return Math.abs(x) > Math.abs(z) ? (x < 0 ? Terrain.PASS : Terrain.EMBER_TRAIL) : z < 0 ? Terrain.FROST_TRAIL : Terrain.VERDANT_TRAIL;
   }

   /** Half the worn width of a route here: 3 to 5 wide, with an open spot now and then; steadier near the castle. */
   static double half(int x, int z, double old) {
      double loose = 1 - 0.6 * old;
      return 2.0 + 0.3 * old + loose * (0.4 * Terrain.noise(x / 26.0, z / 26.0, 152) + 0.4 * Terrain.noise(x / 6.0, z / 6.0, 165))
            + 1.1 * Terrain.smooth(0.45, 0.75, Terrain.noise(x / 58.0, z / 58.0, 868));
   }

   /**
    * The path's own block at an unlocked column, or 0 where the land shows. GRASS means trodden turf: no plant grows on
    * it. Earth and gravel in the valley, each route its own mix; cobble and the old road's bricks come in towards the castle.
    */
   static int surface(int x, int z, double r, double way, double u) {
      double main = main(x, z);
      int[] kind = {PLAIN};
      double side = side(x, z, kind), old = 1 - Terrain.smooth(225, 470, r + 60 * Terrain.noise(x / 40.0, z / 40.0, 157));
      int route = main < 4 ? route(x, z, r) : -1;
      if (route >= 0) {
         double half = half(x, z, old);
         if (main <= half && !(main > half - 0.9 && u < 0.45 - 0.25 * old)) {
            return road(x, z, r, route, main / half, old, u);
         }
         if (main <= half + 0.9 && u > 0.6 && side > 1.5) {
            return Mat.GRASS; // short grass beside the path
         }
      }
      if (side > 2.2) {
         return 0;
      }
      if (kind[0] == ROUND) {
         return side > 1.8 || side > 1.1 && u < 0.35 ? 0 : road(x, z, r, route(x, z, r), side / 1.8, old, u);
      }
      if (kind[0] == SPUR) {
         return side > 1.7 || side > 1 && u < 0.35 ? 0 : road(x, z, r, 0, side / 1.7, Math.max(old, 0.5), u);
      }
      double worn = Terrain.noise(x / 6.0, z / 6.0, 165), patch = Terrain.noise(x / 5.0, z / 5.0, 869);
      double wide = (kind[0] == FAINT ? 0.95 : 1.3) + 0.35 * worn;
      if (side > wide) {
         return side < wide + 0.8 && u < 0.35 ? Mat.GRASS : 0;
      }
      if (kind[0] == FAINT) {
         // half lost: bare in stretches, only trodden grass and moss between them, now and then nothing at all
         double lost = Terrain.noise(x / 17.0, z / 17.0, 870);
         if (lost > 0.42) {
            return u < 0.4 ? Mat.GRASS : 0;
         }
         if (lost > 0) {
            return patch > 0.2 ? Mat.MOSS : Mat.GRASS;
         }
      }
      return patch > 0.42 ? Mat.GRAVEL : patch > 0.05 || u < 0.15 ? Mat.COARSE : patch < -0.45 ? Mat.ROOTED : Mat.PATH;
   }

   /** One block of a route's surface, `out` 0 in the middle to 1 at the edge. Blocks change in patches a few across, not as speckle. */
   private static int road(int x, int z, double r, int route, double out, double old, double u) {
      double patch = Terrain.noise(x / 9.0, z / 9.0, 851) * 0.5 + 0.5, fine = Terrain.clamp(0.5 + 0.62 * Terrain.noise(x / 3.6, z / 3.6, 871) + 0.3 * (u - 0.5));
      if (route == Terrain.PASS && r > 330) {
         // the west keeps stretches of the old stone road
         old = Math.max(old, 0.62 * Terrain.smooth(0.02, 0.3, Terrain.noise(x / 44.0, z / 44.0, 872)));
      }
      double v = (Terrain.hash(x, z, 852) & 0xFFFF) / 65536.0;
      if (0.35 * v + 0.65 * (1 - patch) < old * 1.05 - 0.12) {
         return fine < 0.3 ? Mat.COBBLE : fine < 0.5 ? Mat.MOSSY_COBBLE : fine < 0.72 ? Mat.STONE_BRICKS : fine < 0.86 ? Mat.MOSSY_BRICKS : Mat.CRACKED_BRICKS;
      }
      boolean rim = out > 0.62;
      return switch (route) {
         case Terrain.FROST_TRAIL -> fine < 0.16 ? Mat.ANDESITE : fine > 0.86 ? Mat.MOSSY_COBBLE : patch > 0.42 ? Mat.GRAVEL : rim ? Mat.COARSE : Mat.PATH;
         case Terrain.EMBER_TRAIL -> rim && patch > 0.5 ? Mat.PODZOL : fine < 0.3 ? Mat.ROOTED : patch < 0.4 || rim ? Mat.COARSE : Mat.PATH;
         case Terrain.VERDANT_TRAIL -> rim && patch > 0.45 ? Mat.MOSS : fine > 0.84 ? Mat.GRAVEL : fine < 0.2 ? Mat.COARSE : Mat.PATH;
         default -> patch > 0.68 ? (fine < 0.7 ? Mat.GRAVEL : Mat.COARSE) : rim && fine > 0.4 ? Mat.COARSE : Mat.PATH;
      };
   }
}
