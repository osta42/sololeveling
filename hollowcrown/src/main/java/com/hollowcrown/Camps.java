package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the 28 camps and the Greywaste's signposts stand (docs/HOLLOW_CROWN.md, "Camps and travel"). Places only:
 * for now a camp is a marked, levelled spot. Pure data, the same in every world.
 */
public final class Camps {
   /** `route` is Terrain.PASS .. VERDANT_TRAIL, or -1 for the edge camps between two entrances. */
   public record Camp(String name, int x, int z, int y, boolean edge, int route) {
   }

   public record Sign(int x, int z, int route) {
   }

   public static final List<Camp> ALL;
   public static final List<Sign> SIGNS;
   /** Flat to this far from a camp's centre, then the land returns over the rest of REACH. */
   private static final double FLAT = 12, REACH = 28;

      /** Camps with their real build (CampBuild); the rest keep the placeholder pad until it is approved. Set before ALL is made. */
      static final java.util.Set<String> BUILT = java.util.Set.of("verdant-mouth");
      /** How far a built camp reaches from its centre, ditch included; the land is flat to here. */
      static final int BUILT_REACH = 20;
      /** A built camp stands on a rise this many blocks above the land round it (owner's quiz: "set on a rise"). */
      static final int RISE = 5;
      /** Over how many blocks past BUILT_REACH the rise falls back to the land. */
      static final int BUILT_SLOPE = 22;

      private static final String[] ROUTES = {"pass", "frost", "ember", "verdant"};
   /** Inner camps on each route: in the Greywaste, at the mountains' foot, part-way, at the valley's mouth, at the gate. */
   private static final int[] INNER = {2200, 1570, 1150, 780, 322};
   private static final String[] INNER_NAMES = {"waste", "foot", "mid", "mouth", "gate"};
   private static final int EDGE = 2900;
   private static final int[] SIGN_AT = {2750, 2450, 1900, 1720};

   static {
      List<Camp> camps = new ArrayList<>();
      List<Sign> signs = new ArrayList<>();
      for (int route = 0; route < 4; route++) {
         add(camps, ROUTES[route] + "-edge", EDGE, Terrain.routeAngle(route, EDGE), true, route);
         // between this entrance and the next one round
         add(camps, ROUTES[route] + "-" + ROUTES[(route + 1) % 4] + "-edge", EDGE, Terrain.routeAngle(route, EDGE) + Math.PI / 4, true, -1);
         for (int i = 0; i < INNER.length; i++) {
            add(camps, ROUTES[route] + "-" + INNER_NAMES[i], INNER[i], Terrain.routeAngle(route, INNER[i]), false, route);
         }
         for (int r : SIGN_AT) {
            double a = Terrain.routeAngle(route, r);
            signs.add(new Sign((int) Math.round(r * Math.cos(a)), (int) Math.round(r * Math.sin(a)), route));
         }
      }
      ALL = List.copyOf(camps);
      SIGNS = List.copyOf(signs);
   }


   private Camps() {
   }

   static boolean built(Camp camp) {
      return BUILT.contains(camp.name());
   }

   private static void add(List<Camp> camps, String name, int r, double a, boolean edge, int route) {
      int x = (int) Math.round(r * Math.cos(a)), z = (int) Math.round(r * Math.sin(a));
            camps.add(new Camp(name, x, z, (int) Math.round(Terrain.natural(x, z)) + (BUILT.contains(name) ? RISE : 0), edge, route));
   }

   /** True within `reach` blocks of a camp or a signpost. */
   static boolean near(int x, int z, int reach) {
      for (Camp camp : ALL) {
         // a built camp covers more ground than the placeholder pad the reaches were chosen for
         int r = reach + (built(camp) ? BUILT_REACH - 5 : 0);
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

   /** The ground with the camps levelled into it. */
   static double level(double ground, int x, int z) {
      for (int i = 0; i < ALL.size(); i++) {
         Camp camp = ALL.get(i);
         int dx = x - camp.x, dz = z - camp.z;
         boolean built = built(camp);
                  double flat = built ? BUILT_REACH + 0.5 : FLAT, reach = built ? BUILT_REACH + BUILT_SLOPE : REACH;
         if (dx > -reach && dx < reach && dz > -reach && dz < reach) {
            double t = Terrain.smooth(flat, reach, Math.sqrt(dx * dx + dz * dz));
            return camp.y + (ground - camp.y) * t;
         }
      }
      return ground;
   }
}
