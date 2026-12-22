package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * What stands along the four routes (owner's form, 2026-12-21: signposts and milestones, lanterns or braziers, forks
 * and side trails to secrets, lookout points; built 2026-12-22). Braziers line the old stone road by the palace and
 * burn blue across the Greywaste, timber lamp posts light the meadow trail, cairn lamps the mountain tracks;
 * milestones count the way; a faint side trail leaves the route for every ruin worth finding, with a fingerpost at
 * the fork; and the valley's best knolls carry a lookout terrace with a beacon. All at fixed places, the same in
 * every world. No game classes.
 */
public final class Wayside {
   /** Claude's defaults (2026-12-22), for the owner to change: blocks between one lamp and the next, and so on. */
   public static final int LAMP_EVERY = 65, BRAZIER_EVERY = 34, WASTE_BRAZIER_EVERY = 170, CAIRN_EVERY = 110, MILESTONE_EVERY = 133, LOOKOUTS = 6;
   /** A side trail is cut to a ruin this close to a route, no further. */
   public static final int SIDE_TRAIL_REACH = 240;

   public record Piece(Trees.Shape shape, int x, int z, int y, int turn, String kind) {
   }

   private record Trail(double[][] p, int x0, int z0, int x1, int z1) {
   }

   private static final int N = 0, E = 1, S = 2, W = 3;
   public static final Trees.Shape[] LAMP, CAIRN, BRAZIER, WASTE_BRAZIER, MILESTONE, SIGNPOST, LOOKOUT;
   public static final List<Piece> PIECES;
   private static final List<Trail> TRAILS;

   static {
      LAMP = new Trees.Shape[] {lamp(false), lamp(true)};
      CAIRN = new Trees.Shape[] {cairn(1), cairn(2)};
      BRAZIER = new Trees.Shape[] {brazier(false)};
      WASTE_BRAZIER = new Trees.Shape[] {brazier(true)};
      MILESTONE = new Trees.Shape[] {milestone(0), milestone(1), milestone(2)};
      SIGNPOST = new Trees.Shape[] {signpost(true), signpost(false)};
      LOOKOUT = new Trees.Shape[] {lookout(0), lookout(1)};
      Trees.ALL.put("wayside: lamp", LAMP);
      Trees.ALL.put("wayside: cairn", CAIRN);
      Trees.ALL.put("wayside: brazier", new Trees.Shape[] {BRAZIER[0], WASTE_BRAZIER[0]});
      Trees.ALL.put("wayside: milestone", MILESTONE);
      Trees.ALL.put("wayside: signpost", SIGNPOST);
      Trees.ALL.put("wayside: lookout", LOOKOUT);
      List<Piece> pieces = new ArrayList<>();
      List<Trail> trails = new ArrayList<>();
      lookouts(pieces);
      sideTrails(pieces, trails);
      alongRoutes(pieces);
      for (Camps.Sign sign : Camps.SIGNS) {
         // the Greywaste's fingerposts: the third arm points inward, to the mountains
         pieces.add(new Piece(SIGNPOST[0], sign.x(), sign.z(), Terrain.height(sign.x(), sign.z()), facing(-sign.x(), -sign.z()), "signpost"));
      }
      PIECES = List.copyOf(pieces);
      TRAILS = List.copyOf(trails);
   }

   private Wayside() {
   }

   // ---- where things stand ----

   private static double[] at(int route, double r) {
      double a = Terrain.routeAngle(route, r);
      return new double[] {r * Math.cos(a), r * Math.sin(a)};
   }

   /** Quarter turns that bring a shape's front (its +z side) round to face along (dx, dz). */
   private static int facing(double dx, double dz) {
      return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? 3 : 1) : (dz > 0 ? 0 : 2);
   }

   private static boolean free(List<Piece> pieces, int x, int z, int apart) {
      if (Terrain.water(x, z) != Terrain.NO_WATER || Terrain.streamWater(x, z) != Terrain.NO_WATER || Camps.near(x, z, 6) || Ruins.near(x, z, 1)) {
         return false;
      }
      for (Piece p : pieces) {
         if (Math.abs(p.x - x) < apart && Math.abs(p.z - z) < apart) {
            return false;
         }
      }
      return true;
   }

   /** Sets a piece `off` blocks to one side of a route (the other side if the first will not do), facing the trail. */
   private static void beside(List<Piece> pieces, Trees.Shape shape, String kind, int route, double r, int side, double off, boolean both) {
      double[] p = at(route, r), q = at(route, r + 2);
      double tx = q[0] - p[0], tz = q[1] - p[1], len = Math.hypot(tx, tz);
      double nx = -tz / len, nz = tx / len;
      int on = Terrain.height((int) Math.round(p[0]), (int) Math.round(p[1]));
      for (int attempt = 0; attempt < 2; attempt++) {
         int s = attempt == 0 ? side : -side;
         int x = (int) Math.round(p[0] + nx * s * off), z = (int) Math.round(p[1] + nz * s * off), y = Terrain.height(x, z);
         if (free(pieces, x, z, 4) && Math.abs(y - on) <= 2) {
            pieces.add(new Piece(shape, x, z, y, facing(-nx * s, -nz * s), kind));
            if (!both) {
               return;
            }
         }
      }
   }

   private static void alongRoutes(List<Piece> pieces) {
      for (int route = 0; route < 4; route++) {
         int n = 0;
         // the king's approach: braziers in pairs on the old stone road
         for (int r = Region.PALACE + 62; r <= Region.PALACE + 135; r += BRAZIER_EVERY) {
            beside(pieces, BRAZIER[0], "brazier", route, r, 1, 5, true);
         }
         // the meadow trail: timber lamps, and milestones across from them
         for (int r = Region.PALACE + 170; r <= Region.RANGE_INNER - 25; r += LAMP_EVERY) {
            beside(pieces, LAMP[n % 4 == 3 ? 1 : 0], "lamp", route, r, n++ % 2 == 0 ? 1 : -1, 4.5, false);
         }
         for (int r = Region.PALACE + 205; r <= Region.RANGE_INNER - 40; r += MILESTONE_EVERY) {
            beside(pieces, MILESTONE[n++ % 3], "milestone", route, r, n % 2 == 0 ? 1 : -1, 4, false);
         }
         // the mountain track: a lamp on a cairn
         for (int r = Region.RANGE_INNER + 40; r <= Region.RANGE_OUTER - 30; r += CAIRN_EVERY) {
            beside(pieces, CAIRN[n++ % 2], "cairn", route, r, n % 2 == 0 ? 1 : -1, 4, false);
         }
         // the Greywaste road: blue fire in dark stone, and milestones
         for (int r = Region.RANGE_OUTER + 70; r <= 2860; r += WASTE_BRAZIER_EVERY) {
            beside(pieces, WASTE_BRAZIER[0], "waste brazier", route, r, n++ % 2 == 0 ? 1 : -1, 5, false);
         }
         for (int r = Region.RANGE_OUTER + 150; r <= 2800; r += MILESTONE_EVERY * 2) {
            beside(pieces, MILESTONE[n++ % 3], "milestone", route, r, n % 2 == 0 ? 1 : -1, 4.5, false);
         }
      }
   }

   /** The valley's most prominent knolls, each with a terrace that looks to the Spire. */
   private static void lookouts(List<Piece> pieces) {
      List<double[]> found = new ArrayList<>();
      for (int x = -900; x <= 900; x += 6) {
         for (int z = -900; z <= 900; z += 6) {
            double r = Math.hypot(x, z), way = Terrain.trail(x, z);
            if (r < Region.PALACE + 170 || r > Region.RANGE_INNER - 80 || way < 22 || way > 170 || Terrain.shore(x, z) < 12) {
               continue;
            }
            int h = Terrain.height(x, z);
            double around = 0;
            boolean top = true;
            for (int i = 0; i < 8 && top; i++) {
               double a = i * Math.PI / 4;
               top = Terrain.height(x + (int) Math.round(13 * Math.cos(a)), z + (int) Math.round(13 * Math.sin(a))) <= h
                     && Terrain.height(x + (int) Math.round(5 * Math.cos(a)), z + (int) Math.round(5 * Math.sin(a))) >= h - 1
                     && Terrain.water(x + (int) Math.round(7 * Math.cos(a)), z + (int) Math.round(7 * Math.sin(a))) == Terrain.NO_WATER;
               around += Terrain.height(x + (int) Math.round(38 * Math.cos(a)), z + (int) Math.round(38 * Math.sin(a))) / 8.0;
            }
            if (top && h - around >= 3.5 && !Camps.near(x, z, 45) && !Ruins.near(x, z, 16) && Flora.woods(x, z) < 0.25) {
               found.add(new double[] {x, z, h - around + 0.001 * (Terrain.hash(x, z, 941) & 255)});
            }
         }
      }
      found.sort((a, b) -> Double.compare(b[2], a[2]));
      int placed = 0;
      for (double[] f : found) {
         int x = (int) f[0], z = (int) f[1];
         boolean far = true;
         for (Piece p : pieces) {
            far &= Math.hypot(p.x - x, p.z - z) >= 300;
         }
         if (far && placed < LOOKOUTS) {
            pieces.add(new Piece(LOOKOUT[placed % 2], x, z, Terrain.height(x, z), facing(-x, -z), "lookout"));
            placed++;
         }
      }
   }

   /** A faint trail from the nearest route to each ruin worth finding and each lookout, and a fingerpost at the fork. */
   private static void sideTrails(List<Piece> pieces, List<Trail> trails) {
      List<int[]> targets = new ArrayList<>();
      for (Piece p : pieces) {
         targets.add(new int[] {p.x, p.z, 5});
      }
      for (Ruins.Site s : Ruins.SITES) {
         if (s.kind() != Ruins.STATUE) {
            targets.add(new int[] {s.x(), s.z(), s.kind() == Ruins.FARM ? 7 : s.kind() == Ruins.LANDMARK ? 13 : s.kind() == Ruins.BRIDGE ? 12 : Ruins.REACH[s.kind()] - 3});
         }
      }
      int count = 0;
      for (int[] t : targets) {
         double best = SIDE_TRAIL_REACH;
         double[] from = null;
         int route = 0;
         double fromR = 0;
         for (int k = 0; k < 4; k++) {
            for (double r = Region.PALACE + 70; r <= Region.RANGE_INNER - 10; r += 4) {
               double[] p = at(k, r);
               double d = Math.hypot(p[0] - t[0], p[1] - t[1]);
               if (d < best) {
                  best = d;
                  from = p;
                  route = k;
                  fromR = r;
               }
            }
         }
         if (from == null || best < t[2] + 12) {
            continue;
         }
         double dx = t[0] - from[0], dz = t[1] - from[1], len = Math.hypot(dx, dz), ux = dx / len, uz = dz / len;
         double reach = len - t[2];
         int n = Math.max(4, (int) (reach / 3));
         double bow = Math.min(16, reach * 0.14) * ((Terrain.hash(t[0], t[1], 942) & 1) == 0 ? 1 : -1);
         double[][] p = new double[n + 1][];
         int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
         for (int i = 0; i <= n; i++) {
            double f = i / (double) n, along = reach * f;
            double out = bow * Math.sin(Math.PI * f) + 3.5 * Math.sin(Math.PI * f) * Terrain.noise(along / 17.0, count * 7.7, 943);
            p[i] = new double[] {from[0] + ux * along - uz * out, from[1] + uz * along + ux * out};
            x0 = Math.min(x0, (int) p[i][0]);
            z0 = Math.min(z0, (int) p[i][1]);
            x1 = Math.max(x1, (int) p[i][0] + 1);
            z1 = Math.max(z1, (int) p[i][1] + 1);
         }
         trails.add(new Trail(p, x0, z0, x1, z1));
         count++;
         // the fingerpost in the corner of the fork
         double[] ahead = at(route, fromR + 2);
         double tx = ahead[0] - from[0], tz = ahead[1] - from[1], tl = Math.hypot(tx, tz);
         for (int attempt = 0; attempt < 2; attempt++) {
            double s = attempt == 0 ? 3.5 : -3.5;
            int x = (int) Math.round(from[0] + ux * 4.5 + tx / tl * s), z = (int) Math.round(from[1] + uz * 4.5 + tz / tl * s);
            if (free(pieces, x, z, 3)) {
               pieces.add(new Piece(SIGNPOST[count % 2], x, z, Terrain.height(x, z), facing(ux, uz), "signpost"));
               break;
            }
         }
      }
   }

   /** Blocks to the nearest side trail; large where there is none. */
   static double side(int x, int z) {
      double best = 99;
      for (Trail t : TRAILS) {
         if (x < t.x0 - 3 || x > t.x1 + 3 || z < t.z0 - 3 || z > t.z1 + 3) {
            continue;
         }
         for (int i = 0; i + 1 < t.p.length; i++) {
            double ax = t.p[i][0], az = t.p[i][1], bx = t.p[i + 1][0] - ax, bz = t.p[i + 1][1] - az;
            double f = Terrain.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz));
            best = Math.min(best, Math.hypot(x - ax - bx * f, z - az - bz * f));
         }
      }
      return best;
   }

   /** True where a tree would stand in a side trail or on something built by the wayside. */
   static boolean near(int x, int z, int reach) {
      for (Piece p : PIECES) {
         int r = reach + (p.shape.reach > 3 ? p.shape.reach + 4 : 1);
         if (Math.abs(x - p.x) <= r && Math.abs(z - p.z) <= r) {
            return true;
         }
      }
      return side(x, z) < 1.6 + reach;
   }

   // ---- the shapes: each one's front is its +z side ----

   private static Trees.B builder(int salt) {
      return new Trees.B(new Random(77000 + salt));
   }

   /** A timber post on a stone foot, an arm, and a lantern hanging from it over the trail. */
   private static Trees.Shape lamp(boolean two) {
      Trees.B b = builder(two ? 2 : 1);
      b.hard(0, 0, 0, Mat.MOSSY_COBBLE_WALL);
      for (int y = 1; y <= 4; y++) {
         b.hard(0, y, 0, Mat.SPRUCE_FENCE);
      }
      b.hard(0, 4, 1, Mat.SPRUCE_FENCE);
      b.hard(0, 3, 1, Mat.of(Mat.LANTERN, 1));
      if (two) {
         b.hard(0, 4, -1, Mat.SPRUCE_FENCE);
         b.hard(0, 3, -1, Mat.of(Mat.LANTERN, 1));
      }
      b.hard(0, 5, 0, Mat.of(Mat.SPRUCE_SLAB, 0));
      return Ruins.done(b, 0, 9, 0, 2);
   }

   /** A cairn of fieldstone with a lantern set on its top stone. */
   private static Trees.Shape cairn(int i) {
      Trees.B b = builder(10 + i);
      b.hard(0, 0, 0, Mat.COBBLE);
      b.hard(0, 1, 0, i == 1 ? Mat.MOSSY_COBBLE : Mat.COBBLE);
      b.hard(0, 2, 0, Mat.COBBLE_WALL);
      b.hard(0, 3, 0, Mat.of(Mat.LANTERN, 0));
      b.hard(1, 0, 0, Mat.of(Mat.COBBLE_SLAB, 0));
      b.hard(0, 0, i == 1 ? -1 : 1, Mat.COBBLE);
      b.hard(-1, 0, i == 1 ? 0 : 1, Mat.of(Mat.COBBLE_SLAB, 0));
      return Ruins.done(b, 0, 9, 0, 3);
   }

   /** A fire bowl on a carved stem: pale dressed stone by the palace, dark stone and blue fire in the Greywaste. */
   private static Trees.Shape brazier(boolean waste) {
      Trees.B b = builder(waste ? 21 : 20);
      b.hard(0, 0, 0, waste ? Mat.DARK_CHISELED : Mat.CHISELED);
      b.hard(0, 1, 0, waste ? Mat.DARK_WALL : Mat.BRICK_WALL);
      b.hard(0, 2, 0, waste ? Mat.DARK_BRICKS : Mat.STONE_BRICKS);
      int stairs = waste ? Mat.DARK_STAIRS : Mat.BRICK_STAIRS;
      b.hard(1, 2, 0, Mat.stair(stairs, W, true));
      b.hard(-1, 2, 0, Mat.stair(stairs, E, true));
      b.hard(0, 2, 1, Mat.stair(stairs, N, true));
      b.hard(0, 2, -1, Mat.stair(stairs, S, true));
      b.hard(0, 3, 0, waste ? Mat.SOUL_FIRE : Mat.FIRE);
      for (int[] s : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         b.hard(s[0], 0, s[1], Mat.stair(stairs, s[0] > 0 ? W : s[0] < 0 ? E : s[1] > 0 ? N : S, false));
      }
      return Ruins.done(b, 0, 9, 0, 3);
   }

   /** A stone that counts the way: standing, leaning with its cap beside it, or sunk to its shoulders. */
   private static Trees.Shape milestone(int i) {
      Trees.B b = builder(30 + i);
      if (i == 0) {
         b.hard(0, 0, 0, Mat.MOSSY_BRICKS);
         b.hard(0, 1, 0, Mat.CHISELED);
         b.hard(0, 2, 0, Mat.of(Mat.BRICK_SLAB, 0));
      } else if (i == 1) {
         b.hard(0, 0, 0, Mat.CHISELED);
         b.hard(0, 1, 0, Mat.of(Mat.MOSSY_BRICK_SLAB, 0));
         b.hard(1, 0, 0, Mat.of(Mat.BRICK_SLAB, 0));
      } else {
         b.hard(0, 0, 0, Mat.CRACKED_BRICKS);
         b.hard(0, 1, 0, Mat.CHISELED);
         b.hard(0, 2, 0, Mat.of(Mat.BRICK_WALL, Mat.UP));
         b.hard(0, 0, -1, Mat.stair(Mat.MOSSY_BRICK_STAIRS, S, false));
      }
      b.soft(i == 1 ? 0 : 1, 0, 1, Mat.MOSS_CARPET);
      return Ruins.done(b, 0, 9, 0, 2);
   }

   /** A fingerpost: two arms along the trail, a third down the side trail, and a lantern on its top. */
   private static Trees.Shape signpost(boolean three) {
      Trees.B b = builder(three ? 40 : 41);
      b.hard(0, 0, 0, Mat.COBBLE_WALL);
      for (int y = 1; y <= 4; y++) {
         b.hard(0, y, 0, Mat.SPRUCE_FENCE);
      }
      b.hard(0, 5, 0, Mat.of(Mat.LANTERN, 0));
      // boards on edge: an open trapdoor stands against the side its facing looks away from
      b.hard(1, 4, 0, Mat.of(Mat.SPRUCE_TRAPDOOR, N | 4));
      b.hard(2, 4, 0, Mat.of(Mat.SPRUCE_TRAPDOOR, N | 4));
      b.hard(-1, 3, 0, Mat.of(Mat.SPRUCE_TRAPDOOR, S | 4));
      b.hard(-2, 3, 0, Mat.of(Mat.SPRUCE_TRAPDOOR, S | 4));
      b.hard(0, three ? 2 : 3, 1, Mat.of(Mat.SPRUCE_TRAPDOOR, E | 4));
      if (three) {
         b.hard(0, 2, 2, Mat.of(Mat.SPRUCE_TRAPDOOR, E | 4));
      }
      b.hard(1, 0, 1, Mat.of(Mat.COBBLE_SLAB, 0));
      return new Trees.Shape(b, false);
   }

   /**
    * A lookout: a round stone terrace one step up, a parapet round the side that looks to the Spire with a lamp at
    * each end of it, a bench, steps up the back, and a beacon on a pillar that can be seen across the valley.
    */
   private static Trees.Shape lookout(int i) {
      Trees.B b = builder(50 + i);
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z), a = Math.abs(Math.atan2(x, z)); // 0 at the front
            if (d <= 4.6) {
               double u = b.r();
               b.hard(x, 0, z, d < 1.5 ? Mat.POLISHED_ANDESITE : d > 3.6 ? Mat.POLISHED_ANDESITE : u < 0.3 ? Mat.MOSSY_BRICKS : u < 0.5 ? Mat.CRACKED_BRICKS : Mat.STONE_BRICKS);
               if (d > 3.6 && a < 2.15 && b.r() > (i == 0 ? 0.06 : 0.25)) {
                  b.hard(x, 1, z, b.r() < 0.3 ? Mat.MOSSY_BRICK_WALL : Mat.BRICK_WALL);
               }
            } else if (d <= 5.7 && a >= 2.15) {
               b.hard(x, 0, z, Mat.stair(b.r() < 0.4 ? Mat.MOSSY_BRICK_STAIRS : Mat.BRICK_STAIRS, Math.abs(x) >= Math.abs(z) ? (x > 0 ? W : E) : (z > 0 ? N : S), false));
            }
         }
      }
      // a lamp at each end of the parapet
      for (int side = -1; side <= 1; side += 2) {
         b.hard(4 * side, 1, -2, Mat.STONE_BRICKS);
         b.hard(4 * side, 2, -2, Mat.BRICK_WALL);
         b.hard(4 * side, 3, -2, Mat.of(Mat.LANTERN, 0));
      }
      // the bench, facing the view
      for (int x = -1; x <= 1; x++) {
         b.hard(x, 1, 1, Mat.stair(Mat.BRICK_STAIRS, N, false));
      }
      // the beacon
      b.hard(0, 1, -3, Mat.CHISELED);
      b.hard(0, 2, -3, Mat.STONE_BRICKS);
      b.hard(0, 3, -3, Mat.BRICK_WALL);
      b.hard(0, 4, -3, Mat.STONE_BRICKS);
      b.hard(1, 4, -3, Mat.stair(Mat.BRICK_STAIRS, W, true));
      b.hard(-1, 4, -3, Mat.stair(Mat.BRICK_STAIRS, E, true));
      b.hard(0, 4, -2, Mat.stair(Mat.BRICK_STAIRS, N, true));
      b.hard(0, 4, -4, Mat.stair(Mat.BRICK_STAIRS, S, true));
      b.hard(0, 5, -3, Mat.FIRE);
      return Ruins.done(b, 0.05, 1, 0.08, 4);
   }
}
