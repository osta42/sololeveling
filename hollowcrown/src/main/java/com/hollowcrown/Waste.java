package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * The Greywaste's plan (docs/overhaul/OUTER_LANDS_SPEC.md): which kind of land lies where and where its places stand.
 * Shared by the ground, the plants, the roads, the ruins, the monsters and the weather. Pure, the same in every world.
 */
public final class Waste {
   /** The six kinds of land. */
   public static final int DUNES = 0, RIDGES = 1, CHANNELS = 2, CRATERS = 3, FLATS = 4, BURIED = 5, KINDS = 6;

   /** How big a place is in the traveller's eye. */
   public enum Rank {
      /** Seen from afar. */
      MAJOR,
      MEDIUM,
      /** An entrance to a small chamber below. */
      UNDER,
      RIFT
   }

   /**
    * One place. `reach`: how far its build may go from x, z. Within it the ash's own relief is held level at the
    * centre's height, and it returns over as many blocks again. Places cut in rough land set `level` false.
    */
   public record Site(String name, Rank rank, int x, int z, int reach, boolean level) {
   }

   /** The middles of the lands: x, z, kind. Each column belongs to the nearest, with wandering, blended borders. */
   private static final int[][] LANDS = {
         {-2350, -520, DUNES}, {-1980, 420, FLATS}, {-2380, 900, RIDGES}, {-1650, 1080, BURIED}, {-1750, -1050, CRATERS}, {-2150, -1450, RIDGES},
         {-520, -2250, CHANNELS}, {-1150, -2050, DUNES}, {420, -2000, BURIED}, {560, -2620, RIDGES}, {1180, -1800, FLATS}, {1700, -1950, DUNES},
         {2050, -620, RIDGES}, {2000, -1250, CRATERS}, {2250, 420, DUNES}, {1800, 780, BURIED}, {2300, 1250, FLATS}, {1500, 1650, CHANNELS},
         {380, 2350, RIDGES}, {900, 2350, CRATERS}, {-420, 2050, CHANNELS}, {-700, 2600, DUNES}, {-1250, 1900, FLATS}, {-1700, 2050, CRATERS}};

   public static final List<Site> SITES;

   static {
      List<Site> s = new ArrayList<>();
      // the four great landmarks, one in sight of each road
      beside(s, "broken-arch", Rank.MAJOR, Terrain.PASS, 2280, 210, 46, false);
      beside(s, "sunken-tower", Rank.MAJOR, Terrain.FROST_TRAIL, 2130, 190, 40, true);
      beside(s, "petrified-giants", Rank.MAJOR, Terrain.EMBER_TRAIL, 2240, -200, 52, false);
      beside(s, "fallen-bastion", Rank.MAJOR, Terrain.VERDANT_TRAIL, 2300, 200, 50, true);
      // smaller ones, along the roads and out in the open
      beside(s, "west-watchtower", Rank.MEDIUM, Terrain.PASS, 1840, -70, 16, true);
      beside(s, "east-watchtower", Rank.MEDIUM, Terrain.EMBER_TRAIL, 1860, 75, 16, true);
      beside(s, "ash-shrine", Rank.MEDIUM, Terrain.FROST_TRAIL, 2520, -80, 18, true);
      beside(s, "old-crossroads", Rank.MEDIUM, Terrain.FROST_TRAIL, 1800, 0, 20, true);
      beside(s, "channel-bridge", Rank.MEDIUM, Terrain.VERDANT_TRAIL, 1940, 0, 34, false);
      s.add(new Site("mining-works", Rank.MEDIUM, 1690, 720, 26, true));
      s.add(new Site("crater-hold", Rank.MEDIUM, -1680, -1010, 34, false));
      s.add(new Site("singing-stones", Rank.MEDIUM, 1210, -1760, 24, true));
      s.add(new Site("roofless-hall", Rank.MEDIUM, -1610, 1130, 26, true));
      s.add(new Site("wanderers-ring", Rank.MEDIUM, 2230, 1200, 34, true)); // the roaming boss's own ground
      // ways down
      s.add(new Site("drowned-stair", Rank.UNDER, 455, -1945, 18, true));
      s.add(new Site("under-ruin", Rank.UNDER, -1900, 500, 18, true));
      s.add(new Site("stone-lift", Rank.UNDER, 1960, -700, 18, true));
      s.add(new Site("buried-arch", Rank.UNDER, -1230, -1980, 18, true));
      s.add(new Site("rock-crack", Rank.UNDER, -480, 2130, 18, false));
      // rifts
      s.add(new Site("rift-west", Rank.RIFT, -2180, -1380, 22, true));
      s.add(new Site("rift-east", Rank.RIFT, 1960, -1300, 22, true));
      s.add(new Site("rift-south", Rank.RIFT, 960, 2290, 22, true));
      // the places with files of their own come last, so the old ones keep their numbers
      for (WasteSite own : Places.ALL) {
         if (own.area == Places.Area.ASH) {
            s.add(own.site());
         }
      }
      SITES = List.copyOf(s);
   }

   /** The level each place is held at, worked out once: the middle of the relief it stands on, so little is dug or heaped. */
   private static final class Level {
      static final double[] AT = new double[SITES.size()];

      static {
         for (int i = 0; i < AT.length; i++) {
            Site s = SITES.get(i);
            for (int k = 0; k < 25; k++) {
               int x = s.x + (k % 5 - 2) * s.reach / 3, z = s.z + (k / 5 - 2) * s.reach / 3;
               AT[i] += WasteLand.raise(x, z, Math.sqrt((double) x * x + (double) z * z)) / 25;
            }
         }
      }
   }

   private Waste() {
   }

   private static void beside(List<Site> s, String name, Rank rank, int route, double r, double off, int reach, boolean level) {
      int[] at = beside(route, r, off);
      s.add(new Site(name, rank, at[0], at[1], reach, level));
   }

   /** A place `off` blocks to the side of a road, `r` from the centre. */
   public static int[] beside(int route, double r, double off) {
      double a = Terrain.routeAngle(route, r + 2), b = Terrain.routeAngle(route, r - 2), c = Terrain.routeAngle(route, r);
      double dx = (r + 2) * Math.cos(a) - (r - 2) * Math.cos(b), dz = (r + 2) * Math.sin(a) - (r - 2) * Math.sin(b), len = Math.hypot(dx, dz);
      return new int[] {(int) Math.round(r * Math.cos(c) - off * dz / len), (int) Math.round(r * Math.sin(c) + off * dx / len)};
   }

   public static Site site(String name) {
      for (Site s : SITES) {
         if (s.name.equals(name)) {
            return s;
         }
      }
      throw new IllegalArgumentException(name);
   }

   /** True within `more` blocks of a place's reach. */
   public static boolean near(int x, int z, int more) {
      for (int i = 0; i < SITES.size(); i++) {
         Site s = SITES.get(i);
         long dx = x - s.x, dz = z - s.z, r = s.reach + more;
         if (Math.abs(dx) <= r && Math.abs(dz) <= r && dx * dx + dz * dz <= r * r) {
            return true;
         }
      }
      return false;
   }

   /** How much a column belongs to each kind of land; the six add up to 1. */
   public static double[] lands(int x, int z) {
      double wx = x + 130 * Terrain.noise(x / 310.0, z / 310.0, 1101) + 30 * Terrain.noise(x / 70.0, z / 70.0, 1102);
      double wz = z + 130 * Terrain.noise(x / 310.0, z / 310.0, 1103) + 30 * Terrain.noise(x / 70.0, z / 70.0, 1104);
      double[] near = new double[KINDS], out = new double[KINDS];
      java.util.Arrays.fill(near, Double.MAX_VALUE);
      double best = Double.MAX_VALUE, sum = 0;
      for (int[] land : LANDS) {
         double dx = wx - land[0], dz = wz - land[1], d = dx * dx + dz * dz;
         near[land[2]] = Math.min(near[land[2]], d);
         best = Math.min(best, d);
      }
      best = Math.sqrt(best);
      for (int k = 0; k < KINDS; k++) {
         if (near[k] < (best + 150) * (best + 150)) {
            out[k] = 1 - Terrain.smooth(0, 150, Math.sqrt(near[k]) - best);
            sum += out[k];
         }
      }
      for (int k = 0; k < KINDS; k++) {
         out[k] /= sum;
      }
      return out;
   }

   /** The kind of land a column mostly is. */
   public static int land(int x, int z) {
      double[] w = lands(x, z);
      int best = 0;
      for (int k = 1; k < KINDS; k++) {
         best = w[k] > w[best] ? k : best;
      }
      return best;
   }

   /** What the Greywaste adds to the plain's height: WasteLand's relief, held level where a place stands. */
   static double raise(int x, int z, double r) {
      double y = WasteLand.raise(x, z, r);
      for (int i = 0; i < SITES.size(); i++) {
         double k = hold(SITES.get(i), x, z);
         y = k > 0 ? y + (Level.AT[i] - y) * k : y;
      }
      return y;
   }

   /** 1 where a place holds the ground level, 0 where the land has its own shape. */
   static double held(int x, int z) {
      double most = 0;
      for (int i = 0; i < SITES.size(); i++) {
         most = Math.max(most, hold(SITES.get(i), x, z));
      }
      return most;
   }

   private static double hold(Site s, int x, int z) {
      double dx = x - s.x, dz = z - s.z, far = 2.2 * s.reach + 8;
      if (!s.level || Math.abs(dx) >= far || Math.abs(dz) >= far) {
         return 0;
      }
      return 1 - Terrain.smooth(s.reach * 0.7, 2 * s.reach, Math.sqrt(dx * dx + dz * dz) + 7 * Terrain.noise(x / 23.0, z / 23.0, 1105));
   }
}
