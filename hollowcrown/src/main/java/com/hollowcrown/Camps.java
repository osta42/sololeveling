package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the 20 camps and what lines the Greywaste's roads stand (docs/HOLLOW_CROWN.md, "Camps and travel"), and how big
 * each camp is and what ground it stands on. Every camp is built by CampBuild (docs/CAMP_DESIGN.md). Pure data, the
 * same in every world.
 */
public final class Camps {
   /**
    * `route` is Terrain.PASS .. VERDANT_TRAIL, or -1 for the edge camps between two entrances. `y` is the camp's
    * ground, its rise included. Solo Leveling reads name, x, z, y, edge and route by reflection; the rest is ours.
    */
   public record Camp(String name, int x, int z, int y, boolean edge, int route, Size size, int rise, double tiltX, double tiltZ) {
   }

   /**
    * The camp's size grows inward with its garrison (owner's quiz, 2026-12-17). reach: blocks from the centre the
    * build covers, ditch included; the land is flat to here. slope: blocks past that over which a rise falls back.
    */
   public enum Size {
      /** The eight edge camps by the fog. No rise: they lie on the land (OuterCamp). */
      EDGE(17, 34, 0),
      /** The four at the forest's foot, the largest outside the valley. */
      FOOT(23, 38, 0),
      /** At the valleys' mouths: bank, ditch, palisade, two gate towers, four tents and the pavilion. */
      LARGE(20, 22, 5),
      /** The four inner camps, 322 out: a ring wall of pale stone and timber, two towers. The palace wall they leaned on is gone. */
      GATE(20, 18, 0);

      public final int reach, slope, rise;

      Size(int reach, int slope, int rise) {
         this.reach = reach;
         this.slope = slope;
         this.rise = rise;
      }
   }

   /**
    * One thing that stands beside a road of the Greywaste (built by WasteRoadside): `kind` as in ROADSIDE, `form` which of
    * its shapes, `boards` the places a signpost names (Waste.SITES, camps, "citadel"). Finds and trees keep off it (near).
    */
   public record Sign(int x, int z, int route, char kind, int form, List<String> boards) {
   }

   public static final List<Camp> ALL;
   public static final List<Sign> SIGNS;
   /** The largest reach of any camp. */
   static final int MAX_REACH = Size.LARGE.reach;
   /**
    * Owner's quiz (2026-12-20), "use the land": a camp on ground that varies less than this within 40 blocks
    * stands on a rise; on steeper ground it is cut into the hillside instead, the slope behind it.
    */
   private static final double FLAT_GROUND = 30;

   private static final String[] ROUTES = {"pass", "frost", "ember", "verdant"};
   /** Inner camps on each route: at the forest's foot, at the valley's mouth, at the gate (owner, 2026-12-23: twelve). */
   private static final int[] INNER = {1570, 930, 322};
   private static final String[] INNER_NAMES = {"foot", "mouth", "gate"};
   private static final Size[] INNER_SIZES = {Size.FOOT, Size.LARGE, Size.GATE};
   private static final int EDGE = 2900;
   /**
    * What stands along the four roads, every one placed by hand and none at an even distance: kind and shape, blocks
    * from the centre, blocks to the side of the road's middle. S signpost and what it names, M broken milestone,
    * C cairn, D dead lamp, L lamp still lit in cold blue, F fire bowl, P base of a fallen statue, W broken wagon.
    */
   private static final String[] ROADSIDE = {
         "D1 1638 5; M0 1699 -5; L0 1744 -5; S0 1772 5 under-ruin,roofless-hall,pass-foot,citadel; C2 1806 6; D2 1849 -5; P0 1880 9; S0 1922 5 west-watchtower,crater-hold,citadel; C1 1974 -6;"
               + "L0 2043 5; S0 2066 -5 broken-arch,citadel; M1 2108 5; D0 2141 -5; S0 2172 5 verdant-pass-edge,citadel; W0 2221 8; C0 2262 -5; S0 2288 -5 rift-west,pass-frost-edge,citadel; F0 2306 6; D1 2351 5;"
               + "M2 2398 -5; C2 2441 6; D2 2513 5; L0 2594 -5; M0 2650 5; D0 2687 -5; C1 2738 6; S0 2783 5 citadel,pass-edge; D1 2829 -5; L0 2853 5",
         "C1 1631 5; S0 1662 -5 singing-stones,frost-foot,citadel; D0 1706 5; L0 1758 -5; D2 1838 5; M1 1871 -5; F0 1938 -6; S0 1984 5 sunken-tower,buried-arch,old-crossroads,citadel; C0 2009 -6; M0 2064 5;"
               + "D1 2097 -5; S0 2166 5 drowned-stair,citadel; L0 2196 5; C2 2243 -6; P1 2289 -9; D0 2341 5; M2 2383 -5; D2 2429 5; S0 2481 5 ash-shrine,citadel; L0 2552 5;"
               + "C1 2611 -6; W1 2662 8; D1 2703 -5; M0 2741 5; S0 2779 -5 citadel,frost-edge; F0 2818 6; D0 2856 -5",
         "S0 1661 5 mining-works,ember-foot,citadel; D2 1690 -5; C0 1729 -6; S0 1753 -5 stone-lift,citadel; M2 1797 5; L0 1846 5; S0 1872 -5 east-watchtower,citadel; D1 1921 5; C2 1953 -6; S0 2003 5 ember-verdant-edge,citadel;"
               + "F0 2021 6; M1 2074 -5; D0 2113 5; P2 2151 -9; S0 2203 5 wanderers-ring,citadel; L0 2219 -5; C1 2277 6; D2 2318 5; S0 2368 5 petrified-giants,rift-east,frost-ember-edge,citadel; M0 2427 5; L0 2489 -5;"
               + "C0 2549 -6; D1 2588 5; D0 2653 -5; M2 2694 5; F0 2743 6; S0 2787 -5 citadel,ember-edge; C2 2831 5; D2 2859 -5",
         "D0 1627 -5; S0 1659 5 verdant-foot,citadel; M2 1703 -5; C1 1741 5; L0 1799 5; D1 1833 -5; C0 1884 5; D2 1989 -5; S0 1996 5 channel-bridge,citadel; F0 2048 -6; M0 2091 5; P0 2137 9;"
               + "D0 2186 -5; L0 2202 -5; C2 2247 5; S0 2299 5 fallen-bastion,rock-crack,citadel; D1 2331 -5; M1 2374 5; W0 2408 -8; S0 2436 -5 rift-south,citadel; L0 2457 5; D2 2519 -5; C1 2587 6;"
               + "M2 2629 -5; D0 2667 5; F0 2708 -6; D1 2751 5; S0 2782 -5 citadel,verdant-edge; C0 2822 5; L0 2851 5"};

   static {
      List<Camp> camps = new ArrayList<>();
      List<Sign> signs = new ArrayList<>();
      for (int route = 0; route < 4; route++) {
         add(camps, ROUTES[route] + "-edge", EDGE, Terrain.routeAngle(route, EDGE), true, route, Size.EDGE);
         // between this entrance and the next one round
         add(camps, ROUTES[route] + "-" + ROUTES[(route + 1) % 4] + "-edge", EDGE, Terrain.routeAngle(route, EDGE) + Math.PI / 4, true, -1, Size.EDGE);
         for (int i = 0; i < INNER.length; i++) {
            int r = INNER[i];
            add(camps, ROUTES[route] + "-" + INNER_NAMES[i], r, Terrain.routeAngle(route, r), false, route, INNER_SIZES[i]);
         }
         for (String row : ROADSIDE[route].split(";")) {
            String[] w = row.trim().split(" ");
            int[] at = Waste.beside(route, Integer.parseInt(w[1]), Integer.parseInt(w[2]));
            signs.add(new Sign(at[0], at[1], route, w[0].charAt(0), w[0].charAt(1) - '0', w.length > 3 ? List.of(w[3].split(",")) : List.of()));
         }
      }
      ALL = List.copyOf(camps);
      SIGNS = List.copyOf(signs);
   }

   private Camps() {
   }

   /** Every camp has its real build now; kept so callers read the same as before. */
   static boolean built(Camp camp) {
      return true;
   }

   private static void add(List<Camp> camps, String name, int r, double a, boolean edge, int route, Size size) {
      int x = (int) Math.round(r * Math.cos(a)), z = (int) Math.round(r * Math.sin(a));
      double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
      for (int dx = -40; dx <= 40; dx += 4) {
         for (int dz = -40; dz <= 40; dz += 4) {
            if (dx * dx + dz * dz <= 1600) {
               double g = Terrain.natural(x + dx, z + dz);
               lo = Math.min(lo, g);
               hi = Math.max(hi, g);
            }
         }
      }
      int rise = hi - lo < FLAT_GROUND ? size.rise : 0;
      double tiltX = 0, tiltZ = 0;
      if (outer(size)) {
         // the land's own lean, no steeper than a hunter notices
         tiltX = lean(Terrain.natural(x + 30, z) - Terrain.natural(x - 30, z));
         tiltZ = lean(Terrain.natural(x, z + 30) - Terrain.natural(x, z - 30));
      }
      camps.add(new Camp(name, x, z, (int) Math.round(Terrain.natural(x, z)) + rise, edge, route, size, rise, tiltX, tiltZ));
   }

   private static double lean(double over60) {
      return Math.clamp(over60 / 60, -0.07, 0.07);
   }

   /** The twelve outside the valley lie on a gentle slope of the land instead of a level pad. */
   private static boolean outer(Size size) {
      return size == Size.EDGE || size == Size.FOOT;
   }

   /** True within `reach` blocks of a camp's build, or beside something that stands by a road. */
   static boolean near(int x, int z, int reach) {
      for (Camp camp : ALL) {
         // the reaches were chosen for the old 5-block pad: a built camp covers more ground
         int r = reach + camp.size().reach - 5;
         if (Math.abs(x - camp.x) <= r && Math.abs(z - camp.z) <= r) {
            return true;
         }
      }
      for (Sign sign : SIGNS) {
         if (Math.abs(x - sign.x) <= 4 && Math.abs(z - sign.z) <= 4) {
            return true;
         }
      }
      return false;
   }

   /** True on the ground a camp's own build covers (CampBuild): the valley's plants grow right up to it. */
   static boolean pad(int x, int z) {
      for (int i = 0; i < ALL.size(); i++) {
         Camp camp = ALL.get(i);
         int dx = x - camp.x, dz = z - camp.z;
         double r = camp.size().reach + 0.5;
         if (Math.abs(dx) <= r && Math.abs(dz) <= r && dx * dx + dz * dz <= r * r) {
            return true;
         }
      }
      return false;
   }

   /** The ground with the camps levelled into it: flat across the build, then back to the land. */
   static double level(double ground, int x, int z) {
      for (int i = 0; i < ALL.size(); i++) {
         Camp camp = ALL.get(i);
         int dx = x - camp.x, dz = z - camp.z;
         double flat = camp.size().reach + 0.5, reach = flat + (camp.rise() > 0 || outer(camp.size()) ? camp.size().slope : 18);
         if (dx > -reach - 10 && dx < reach + 10 && dz > -reach - 10 && dz < reach + 10) {
            double lies = camp.y + dx * camp.tiltX + dz * camp.tiltZ;
                        // the foot of the slope wanders, so a rise does not read as rings drawn with a compass
                        double d = Math.sqrt(dx * dx + dz * dz);
                        if (d > flat) {
                           d = Math.max(flat, d + (outer(camp.size()) ? 9.0 : 4.0) * Terrain.noise(x / 11.0, z / 11.0, 317));
                        }
                        double t = Terrain.smooth(flat, reach, d);
            return lies + (ground - lies) * t;
         }
      }
      return ground;
   }
}
