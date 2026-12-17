package com.hollowcrown;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;

/**
 * The rules of the 28 camps (docs/HOLLOW_CROWN.md, "Camps and travel", locked 2026-12-17). Pure logic with no game
 * classes, so it can be checked on its own (tools/CampRulesCheck.java): the 48-block safe radius, the garrison and
 * family roll (fixed once per camp), the secured state, the respawn choices and the travel map.
 *
 * <p>Camps are named as {@code Camps.Camp.name()} gives them, for example {@code frost-waste} or {@code pass-verdant-edge}.
 * Families are named as {@code Families.Family.id()} gives them (lower case).
 */
public final class CampRules {
   /** Flat ground and the System prompt begin at this distance from a camp's centre. */
   public static final int SAFE_RADIUS = 48;
   public static final int EDGE_GARRISON = 8;
   public static final int GATE_GARRISON = 20;
   /** Inner camps, deepest first: the garrison grows by this much at each step inward. */
   private static final int INNER_STEPS = 5;

   /** Family ids in the order the Families enum lists them. The route's own family is the usual roll. */
   private static final String[] FAMILIES = {"undead", "beasts", "constructs", "drakes", "frost", "flame", "forest", "void"};
   /** Route index (Terrain.PASS, FROST, EMBER, VERDANT_TRAIL = 0..3) to the family it leans to. */
   private static final String[] ROUTE_FAMILY = {"undead", "frost", "flame", "forest"};
   /** One roll in this many (out of 4) takes the route's family; the rest may come from any family. */
   private static final int LEAN_OUT_OF = 4, LEAN_HITS = 3;

   public enum Status { HELD, SECURED }

   /** What a camp's roll fixes: its family, its garrison size, and a seed the elite is picked from. */
   public record Roll(String family, int garrison, long elitePick) {
   }

   /** A camp as the travel and respawn rules see it. */
   public record Spot(String name, int x, int z, boolean edge, int route) {
   }

   private CampRules() {
   }

   /** True inside the safe radius of a camp centred on (cx, cz). Edges count: 48 is inside. */
   public static boolean inSafeRadius(double x, double z, int cx, int cz) {
      double dx = x - cx, dz = z - cz;
      return dx * dx + dz * dz <= (double) SAFE_RADIUS * SAFE_RADIUS;
   }

   /**
    * Garrison size: 8 at the edge, growing inward to 20 at the palace gates. {@code inner} is the camp's place
    * along its route from the Greywaste (0) to the gate (4); edge camps ignore it.
    */
   public static int garrison(boolean edge, int inner) {
      if (edge) {
         return EDGE_GARRISON;
      }
      int step = Math.max(0, Math.min(INNER_STEPS - 1, inner));
      return EDGE_GARRISON + (GATE_GARRISON - EDGE_GARRISON) * step / (INNER_STEPS - 1);
   }

   /**
    * The camp's roll, fixed the first time it is needed and then kept until it is cleared. Deterministic for a world
    * seed and camp name, so every player who rolls it in the same world gets the same camp.
    */
   public static Roll roll(String name, int route, boolean edge, int inner, long worldSeed) {
      // java.util.Random gives correlated first values for seeds that differ a little, so mix the seed first
      Random random = new Random(mix(worldSeed * 0x9E3779B97F4A7C15L + name.hashCode()));
      String family;
      if (random.nextInt(LEAN_OUT_OF) < LEAN_HITS) {
         family = ROUTE_FAMILY[Math.max(0, Math.min(ROUTE_FAMILY.length - 1, route))];
      } else {
         family = FAMILIES[random.nextInt(FAMILIES.length)];
      }
      return new Roll(family, garrison(edge, inner), random.nextLong());
   }

   /** Which camps are secured, by name. Persisting it is for the caller; this is the state and its rules. */
   public static final class Ledger {
      private final Map<String, Status> status = new HashMap<>();

      public Status status(String name) {
         return status.getOrDefault(name, Status.HELD);
      }

      public boolean secured(String name) {
         return status(name) == Status.SECURED;
      }

      /** Marks a camp secured. Secured camps stay secured. Returns false if it already was. */
      public boolean secure(String name) {
         return status.put(name, Status.SECURED) != Status.SECURED;
      }

      /** The secured camps, in name order (a stable order for saving and for menus). */
      public List<String> securedNames() {
         List<String> names = new ArrayList<>();
         for (Map.Entry<String, Status> entry : status.entrySet()) {
            if (entry.getValue() == Status.SECURED) {
               names.add(entry.getKey());
            }
         }
         names.sort(Comparator.naturalOrder());
         return names;
      }
   }

   /**
    * The respawn screen's choices, in order: the nearest secured camp first, then the other secured camps by distance,
    * then the hunter's own bed (the caller adds the bed, which is always outside the fog). Only secured camps appear.
    */
   public static List<String> respawnChoices(List<Spot> camps, Ledger ledger, double x, double z) {
      List<Spot> secured = new ArrayList<>();
      for (Spot spot : camps) {
         if (ledger.secured(spot.name())) {
            secured.add(spot);
         }
      }
      secured.sort(Comparator.comparingDouble(spot -> distanceSquared(spot, x, z)));
      List<String> names = new ArrayList<>();
      for (Spot spot : secured) {
         names.add(spot.name());
      }
      return names;
   }

   /**
    * The camp map: every secured camp; the next held camp on the hunter's route (the outermost held inner camp on
    * that route, which is the one the hunter reaches first); and every edge camp once the fog has lifted for this
    * hunter, even while held. Ordered by name, without repeats.
    */
   public static List<String> travelOptions(List<Spot> camps, Ledger ledger, int route, boolean fogLifted) {
      List<String> out = new ArrayList<>();
      Spot next = null;
      for (Spot spot : camps) {
         if (ledger.secured(spot.name())) {
            out.add(spot.name());
         } else if (!spot.edge() && spot.route() == route && (next == null || outer(spot, next))) {
            next = spot;
         }
         if (fogLifted && spot.edge()) {
            out.add(spot.name());
         }
      }
      if (next != null) {
         out.add(next.name());
      }
      return new ArrayList<>(new TreeSet<>(out));
   }

   /** splitmix64 finaliser: spreads nearby inputs across all 64 bits. */
   private static long mix(long z) {
      z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
      z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
      return z ^ (z >>> 31);
   }

   private static boolean outer(Spot a, Spot b) {
      return distanceSquared(a, 0, 0) > distanceSquared(b, 0, 0);
   }

   private static double distanceSquared(Spot spot, double x, double z) {
      double dx = spot.x() - x, dz = spot.z() - z;
      return dx * dx + dz * dz;
   }
}
