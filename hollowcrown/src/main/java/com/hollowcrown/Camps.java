package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the 20 camps and the Greywaste's signposts stand (docs/HOLLOW_CROWN.md, "Camps and travel"), and how big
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
   /** Inner camps on each route: at the forest's foot, at the valley's mouth, at the gate (owner, 2026-12-23: twelve). */
   private static final int[] INNER = {1570, 930, 322};
   private static final String[] INNER_NAMES = {"foot", "mouth", "gate"};
   private static final Size[] INNER_SIZES = {Size.FOOT, Size.LARGE, Size.GATE};
   private static final int EDGE = 2900;
   private static final int[] SIGN_AT = {2750, 2450, 1900, 1720};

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
