package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the camps (20 since the 2026-12-22 overhaul: 8 edge, 12 inner) and the Greywaste's signposts stand (docs/HOLLOW_CROWN.md, "Camps and travel"), and how big
 * each camp is and what ground it stands on. Every camp is built by CampBuild (docs/CAMP_DESIGN.md). Pure data, the
 * same in every world.
 */
public final class Camps {
   /**
    * `route` is Terrain.PASS .. VERDANT_TRAIL, or -1 for the edge camps between two entrances. `y` is the camp's
    * ground, its rise included. Solo Leveling reads name, x, z, y, edge and route by reflection; the rest is ours.
    */
   public record Camp(String name, int x, int z, int y, boolean edge, int route, Size size, int rise, Site site) {
   }

   /**
    * What the camp's ground is, found by looking at the land along its route (owner's form, 2026-12-21: camps fitted
    * to the land, different layouts and sizes). The site decides the layout CampBuild draws.
    */
   public enum Site {
      /** Open ground: the old expedition camp as first designed. */
      PLAIN,
      /** On a rise: a ring of stakes and a lookout, no palisade. */
      HILLTOP,
      /** Beside water: the wall stands open towards the bank. */
      RIVERBANK,
      /** Pitched inside old walls of the kingdom: masonry stands in for part of the wall. */
      RUIN,
      /** Under a mountainside: the rock is the camp's back wall. */
      CLIFF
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
      /** The four palace-gate camps: built against the palace wall in pale stone and timber, two towers. */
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
   /** Inner rings on each route: in the Greywaste, at the mountains' foot, part-way, at the valley's mouth, at the gate. */
   private static final int[] INNER = {2200, 1570, 1225, 930, 322};
   /**
    * The four gate camps (owner, 2026-12-22): out in the meadow near the castle, beside the road and not on it, so
    * nothing blocks the gate and hunters have a camp close by to raid the castle from again. Between GATE_FROM and
    * GATE_TO blocks from the middle, GATE_ASIDE blocks to one side of the road.
    */
   static final int GATE_FROM = 400, GATE_TO = 480, GATE_ASIDE = 50;
   private static final String[] INNER_NAMES = {"waste", "foot", "mid", "mouth", "gate"};
   /**
    * Which rings are built. Claude's default awaiting the owner's word (2026-12-22): 12 inner camps, three a route
    * (foot, mouth, gate), so nobody crosses the Greywaste and the range without a camp. All true gives the old 20.
    */
   public static final boolean[] INNER_BUILT = {false, true, false, true, true};
   /** A camp may stand this far along its route from its ring, to find a rise, a bank or a cliff. */
   private static final int SLIDE = 90;
   /** The ground each route's valley camp and outer camp look for first (pass, frost, ember, verdant). */
   private static final Site[] VALLEY_FIRST = {Site.RIVERBANK, Site.HILLTOP, Site.RIVERBANK, Site.CLIFF};
   private static final Site[] OUTER_FIRST = {Site.CLIFF, Site.HILLTOP, Site.CLIFF, Site.HILLTOP};
   private static final int EDGE = 2900;
   private static final int[] SIGN_AT = {2750, 2450, 1900, 1720};

   static {
      List<Camp> camps = new ArrayList<>();
      List<Sign> signs = new ArrayList<>();
      for (int route = 0; route < 4; route++) {
         fit(camps, ROUTES[route] + "-edge", route, EDGE, -SLIDE, 0, true, null);
         // between this entrance and the next one round
         double between = Terrain.routeAngle(route, EDGE) + Math.PI / 4;
         int bx = (int) Math.round(EDGE * Math.cos(between)), bz = (int) Math.round(EDGE * Math.sin(between));
         add(camps, ROUTES[route] + "-" + ROUTES[(route + 1) % 4] + "-edge", bx, bz, true, -1, (int) survey(bx, bz, Size.SMALL.reach, camps.size())[0]);
         for (int i = 0; i < INNER.length; i++) {
            if (!INNER_BUILT[i]) {
               continue;
            }
            if (i == INNER.length - 1) {
               beside(camps, ROUTES[route] + "-gate", route);
            } else {
               // the valley camp may stand anywhere from the stream crossings to the mouth; the foot camp may climb
               // to the first rock. Each route looks for a different kind of ground first, so no two read alike.
               boolean inValley = INNER[i] < Region.RANGE_INNER;
               fit(camps, ROUTES[route] + "-" + INNER_NAMES[i], route, INNER[i], inValley ? -430 : -150, SLIDE, false, (inValley ? VALLEY_FIRST : OUTER_FIRST)[route]);
            }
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

   /** Sets a gate camp beside its road: the best ground on either side between GATE_FROM and GATE_TO. */
   private static void beside(List<Camp> camps, String name, int route) {
      int bestX = 0, bestZ = 0, bestKind = -1;
      double best = -1e9;
      for (int r = GATE_FROM; r <= GATE_TO; r += 8) {
         double a = Terrain.routeAngle(route, r), b = Terrain.routeAngle(route, r + 8);
         double tx = (r + 8) * Math.cos(b) - r * Math.cos(a), tz = (r + 8) * Math.sin(b) - r * Math.sin(a), len = Math.hypot(tx, tz);
         for (int side = -1; side <= 1; side += 2) {
            int x = (int) Math.round(r * Math.cos(a) - side * GATE_ASIDE * tz / len), z = (int) Math.round(r * Math.sin(a) + side * GATE_ASIDE * tx / len);
            double[] found = survey(x, z, Size.LARGE.reach, camps.size());
            // each route takes the other side of its road from the last, so the four do not mirror each other
            double score = found[1] + (side == (route % 2 == 0 ? 1 : -1) ? 0.4 : 0) - (r - GATE_FROM) / 400.0 - (Terrain.trail(x, z) < 40 ? 100 : 0);
            if (score > best) {
               best = score;
               bestX = x;
               bestZ = z;
               bestKind = (int) found[0];
            }
         }
      }
      add(camps, name, bestX, bestZ, false, route, bestKind);
   }

   /** Looks along the route from `from` to `to` blocks off the ring for the best ground, and sets the camp there. */
   private static void fit(List<Camp> camps, String name, int route, int ring, int from, int to, boolean edge, Site first) {
      int bestX = 0, bestZ = 0, bestKind = -1;
      double best = -1e9;
      for (int off = from; off <= to; off += 6) {
         double r = ring + off, a = Terrain.routeAngle(route, r);
         int x = (int) Math.round(r * Math.cos(a)), z = (int) Math.round(r * Math.sin(a));
         double[] found = survey(x, z, Size.LARGE.reach, camps.size());
         double score = found[1] - Math.abs(off) / 600.0 + (first != null && (int) found[0] == first.ordinal() ? 1.5 : 0);
         if (score > best) {
            best = score;
            bestX = x;
            bestZ = z;
            bestKind = (int) found[0];
         }
      }
      add(camps, name, bestX, bestZ, edge, route, bestKind);
   }

   /**
    * What the ground at (x, z) offers a camp: {site ordinal, score}. Water, lava or a ring of stones under the camp
    * rule the place out (a very low score). Uses the land before any camp is levelled into it.
    */
   private static double[] survey(int x, int z, int reach, int index) {
      double r = Math.hypot(x, z), h = Terrain.natural(x, z);
      boolean valley = r < Region.RANGE_INNER + 20, range = Terrain.mountain(x, z) > Land.ROCK;
      double bad = 0, nearWater = 1e9, around = 0, highest = -1e9, lo = h, hi = h;
      for (int i = 0; i < 16; i++) {
         double a = i * Math.PI / 8;
         for (int ring = 0; ring < 3; ring++) {
            double d = ring == 0 ? reach * 0.5 : ring == 1 ? reach + 3 : reach + 12;
            int px = x + (int) Math.round(d * Math.cos(a)), pz = z + (int) Math.round(d * Math.sin(a));
            boolean wet = valley && Terrain.water(px, pz) != Terrain.NO_WATER || Terrain.lava(px, pz) != Terrain.NO_WATER
                  || Terrain.streamWater(px, pz) != Terrain.NO_WATER;
            if (wet && ring < 2) {
               bad += 100;
            }
            if (wet && Terrain.lava(px, pz) == Terrain.NO_WATER) {
               nearWater = Math.min(nearWater, d);
            }
            double g = Terrain.natural(px, pz);
            if (ring < 2) {
               lo = Math.min(lo, g);
               hi = Math.max(hi, g);
            }
         }
         double far = Terrain.natural(x + (int) Math.round(48 * Math.cos(a)), z + (int) Math.round(48 * Math.sin(a)));
         around += far / 16;
         highest = Math.max(highest, Terrain.natural(x + (int) Math.round((reach + 14) * Math.cos(a)), z + (int) Math.round((reach + 14) * Math.sin(a))));
      }
      for (int[] ring : Terrain.RINGS) {
         if (Math.hypot(x - ring[0], z - ring[1]) < reach + 45) {
            bad += 100;
         }
      }
      // rough ground costs a little everywhere: the camp is levelled into it
      double rough = (hi - lo) / 12;
      if (nearWater < 1e8) {
         return new double[] {Site.RIVERBANK.ordinal(), 2.4 + (1 - nearWater / (reach + 12)) - rough - bad};
      }
      if (!range && h - around >= 3.5 && hi - h < 2) {
         return new double[] {Site.HILLTOP.ordinal(), 2 + Math.min(1, (h - around) / 12) - rough - bad};
      }
      if (range && highest - h >= 12) {
         return new double[] {Site.CLIFF.ordinal(), 2 + Math.min(1, (highest - h) / 40) - rough - bad};
      }
      // open ground: every other such camp stands in old walls of the kingdom (in the Greywaste and the valley)
      boolean walls = !range && (Terrain.hash(index, 7, 941) & 1) == 0;
      return new double[] {(walls ? Site.RUIN : Site.PLAIN).ordinal(), (walls ? 0.6 : 0.5) - rough - bad};
   }

   /** `kind` is a Site's ordinal, or -1 for a palace-gate camp. The site and the ring decide the size. */
   private static void add(List<Camp> camps, String name, int x, int z, boolean edge, int route, int kind) {
      Site site = kind < 0 ? Site.PLAIN : Site.values()[kind];
      Size size;
      if (kind < 0) {
         size = Size.GATE;
      } else if (edge) {
         // the small camps of the edge; the ones in old walls or under a rise are a little bigger
         size = site == Site.RUIN || site == Site.RIVERBANK ? Size.MEDIUM : Size.SMALL;
      } else if (name.endsWith("-mouth") || name.endsWith("-mid") || name.endsWith("-gate")) {
         size = site == Site.HILLTOP || site == Site.RUIN ? Size.MEDIUM : Size.LARGE;
      } else {
         size = site == Site.CLIFF || site == Site.RIVERBANK ? Size.LARGE : Size.MEDIUM;
      }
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
      // a hilltop camp already stands high; a riverbank camp stays level with its bank
      int rise = size != Size.GATE && site != Site.HILLTOP && site != Site.RIVERBANK && site != Site.CLIFF && hi - lo < FLAT_GROUND ? size.rise : 0;
      camps.add(new Camp(name, x, z, (int) Math.round(Terrain.natural(x, z)) + rise, edge, route, size, rise, site));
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
