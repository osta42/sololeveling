package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the 28 camps and the Greywaste's signposts stand (docs/HOLLOW_CROWN.md, "Camps and travel"), and how big
 * each camp is and what ground it stands on. Every camp is built by CampBuild (docs/CAMP_DESIGN.md). Pure data, the
 * same in every world.
 */
public final class Camps {
   /**
    * `route` is Terrain.PASS .. VERDANT_TRAIL, or -1 for the edge camps between two entrances. `y` is the camp's
    * ground, its rise included. Solo Leveling reads name, x, z, y, edge and route by reflection; the rest is ours.
    */
   public record Camp(String name, int x, int z, int y, boolean edge, int route, Size size, int rise) {
   }

   /**
    * The camp's size grows inward with its garrison (owner's quiz, 2026-12-17). reach: blocks from the centre the
    * build covers, ditch included; the land is flat to here. slope: blocks past that over which a rise falls back.
    */
   public enum Size {
      /** The eight edge camps: a ring of stakes, two tents, a fire, the waygate. */
      SMALL(12, 14, 3),
      /** In the Greywaste and at the mountains' foot: a palisade, a plain gate, three tents and the elite's tent. */
      MEDIUM(15, 18, 4),
      /** Part-way and at the valleys' mouths: bank, ditch, palisade, two gate towers, four tents and the pavilion. */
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

   public record Sign(int x, int z, int route) {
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
   /** Inner camps on each route: in the Greywaste, at the mountains' foot, part-way, at the valley's mouth, at the gate. */
      private static final int[] INNER = {2200, 1570, 1225, 930, 322};
      /**
       * Frost and Ember climb through slot gorges: their part-way camps stand where the gorge opens out most (surveyed
       * 2026-12-20), Frost's on a shoulder, Ember's in the widest bay of its canyon, cliffs behind.
       */
      private static final int[] MID = {1225, 1225, 1225, 1225};
   private static final String[] INNER_NAMES = {"waste", "foot", "mid", "mouth", "gate"};
   private static final Size[] INNER_SIZES = {Size.MEDIUM, Size.MEDIUM, Size.LARGE, Size.LARGE, Size.GATE};
   private static final int EDGE = 2900;
   private static final int[] SIGN_AT = {2750, 2450, 1900, 1720};

   static {
      List<Camp> camps = new ArrayList<>();
      List<Sign> signs = new ArrayList<>();
      for (int route = 0; route < 4; route++) {
         add(camps, ROUTES[route] + "-edge", EDGE, Terrain.routeAngle(route, EDGE), true, route, Size.SMALL);
         // between this entrance and the next one round
         add(camps, ROUTES[route] + "-" + ROUTES[(route + 1) % 4] + "-edge", EDGE, Terrain.routeAngle(route, EDGE) + Math.PI / 4, true, -1, Size.SMALL);
         for (int i = 0; i < INNER.length; i++) {
                        int r = i == 2 ? MID[route] : INNER[i];
                        add(camps, ROUTES[route] + "-" + INNER_NAMES[i], r, Terrain.routeAngle(route, r), false, route, INNER_SIZES[i]);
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
      camps.add(new Camp(name, x, z, (int) Math.round(Terrain.natural(x, z)) + rise, edge, route, size, rise));
   }

   /** True within `reach` blocks of a camp's build or a signpost. */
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
         double flat = camp.size().reach + 0.5, reach = flat + (camp.rise() > 0 ? camp.size().slope : 18);
         if (dx > -reach - 4 && dx < reach + 4 && dz > -reach - 4 && dz < reach + 4) {
                        // the foot of the slope wanders, so a rise does not read as rings drawn with a compass
                        double d = Math.sqrt(dx * dx + dz * dz);
                        if (d > flat) {
                           d = Math.max(flat, d + 4.0 * Terrain.noise(x / 11.0, z / 11.0, 317));
                        }
                        double t = Terrain.smooth(flat, reach, d);
            return camp.y + (ground - camp.y) * t;
         }
      }
      return ground;
   }
}
