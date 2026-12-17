package com.hollowcrown;

import java.util.List;

/**
 * Standalone checks of CampRules (no game, no gradle). Compile and run from the repo root:
 *   javac -d <scratch> hollowcrown/src/main/java/com/hollowcrown/CampRules.java hollowcrown/tools/CampRulesCheck.java
 *   java -cp <scratch> com.hollowcrown.CampRulesCheck
 * Prints one line per check and the totals; exits non-zero on any failure.
 */
public final class CampRulesCheck {
   private static int passed, failed;

   private static void check(String what, boolean ok) {
      if (ok) {
         passed++;
      } else {
         failed++;
      }
      System.out.println((ok ? "PASS " : "FAIL ") + what);
   }

   public static void main(String[] args) {
      // safe radius: 48 is inside, 49 outside, the diagonal counts by distance
      check("radius: 48 blocks out is inside", CampRules.inSafeRadius(48, 0, 0, 0));
      check("radius: 49 blocks out is outside", !CampRules.inSafeRadius(49, 0, 0, 0));
      check("radius: diagonal 34,34 (48.08) is outside", !CampRules.inSafeRadius(34, 34, 0, 0));
      check("radius: centre is inside, offset by the camp", CampRules.inSafeRadius(1010, -20, 1000, -20));

      // garrison: 8 at the edge, 8 to 20 inward
      check("garrison: edge camps hold 8", CampRules.garrison(true, 0) == 8 && CampRules.garrison(true, 4) == 8);
      check("garrison: inner steps 8,11,14,17,20",
            CampRules.garrison(false, 0) == 8 && CampRules.garrison(false, 1) == 11 && CampRules.garrison(false, 2) == 14
                  && CampRules.garrison(false, 3) == 17 && CampRules.garrison(false, 4) == 20);
      check("garrison: out-of-range inner clamps to 8 and 20", CampRules.garrison(false, -3) == 8 && CampRules.garrison(false, 9) == 20);

      // roll: fixed for a camp in a world, varies with the world and the camp
      CampRules.Roll a = CampRules.roll("frost-gate", 1, false, 4, 1L);
      CampRules.Roll b = CampRules.roll("frost-gate", 1, false, 4, 1L);
      check("roll: the same camp and world give the same roll", a.equals(b));
      check("roll: the garrison follows the camp's place", a.garrison() == 20 && CampRules.roll("pass-edge", 0, true, 0, 1L).garrison() == 8);
      int leaning = 0, total = 0;
      for (int route = 0; route < 4; route++) {
         for (int i = 0; i < 200; i++) {
            total++;
            CampRules.Roll roll = CampRules.roll("route" + route + "-camp" + i, route, false, 2, 7L);
            if (roll.family().equals(new String[] {"undead", "frost", "flame", "forest"}[route])) {
               leaning++;
            }
         }
      }
      check("roll: about three in four lean to the route's family (" + leaning + " of " + total + ")",
            leaning * 100 / total >= 70 && leaning * 100 / total <= 90);
      check("roll: a different world can roll differently", !CampRules.roll("frost-gate", 1, false, 4, 2L).equals(a));

      // ledger: securing is once, secured stays secured
      CampRules.Ledger ledger = new CampRules.Ledger();
      check("ledger: a camp starts held", ledger.status("frost-gate") == CampRules.Status.HELD);
      check("ledger: securing a held camp returns true", ledger.secure("frost-gate"));
      check("ledger: securing it again returns false", !ledger.secure("frost-gate"));
      check("ledger: secured camps are listed in name order", ledger.secure("ember-edge") && ledger.securedNames().equals(List.of("ember-edge", "frost-gate")));

      // respawn: nearest secured camp first, then others by distance, only secured camps; bed added by the caller
      List<CampRules.Spot> spots = List.of(
            new CampRules.Spot("far", 2000, 0, false, 0),
            new CampRules.Spot("near", 100, 0, false, 0),
            new CampRules.Spot("mid", 900, 0, false, 0),
            new CampRules.Spot("held", 10, 0, false, 0));
      CampRules.Ledger respawn = new CampRules.Ledger();
      respawn.secure("far");
      respawn.secure("near");
      respawn.secure("mid");
      List<String> choices = CampRules.respawnChoices(spots, respawn, 0, 0);
      check("respawn: order is nearest secured, then the others by distance", choices.equals(List.of("near", "mid", "far")));
      check("respawn: a held camp is never offered", !choices.contains("held"));
      check("respawn: no secured camps gives no choices", CampRules.respawnChoices(spots, new CampRules.Ledger(), 0, 0).isEmpty());
      check("respawn: the order follows where the hunter died", CampRules.respawnChoices(spots, respawn, 2000, 0).get(0).equals("far"));

      // travel: secured camps, the next held inner camp on the route (the outermost), every edge camp once the fog lifts
      List<CampRules.Spot> route = List.of(
            new CampRules.Spot("frost-edge", 2900, 0, true, 1),
            new CampRules.Spot("frost-waste", 2200, 0, false, 1),
            new CampRules.Spot("frost-foot", 1570, 0, false, 1),
            new CampRules.Spot("frost-gate", 322, 0, false, 1),
            new CampRules.Spot("ember-waste", 0, 2200, false, 2),
            new CampRules.Spot("pass-edge", 0, -2900, true, 0));
      CampRules.Ledger travel = new CampRules.Ledger();
      check("travel: nothing secured and fog not lifted: only the route's next held camp is offered",
            CampRules.travelOptions(route, travel, 1, false).equals(List.of("frost-waste")));
      check("travel: with the fog lifted and nothing secured, the edge camps are offered as well",
            CampRules.travelOptions(route, travel, 1, true).equals(List.of("frost-edge", "frost-waste", "pass-edge")));
      travel.secure("frost-foot");
      check("travel: a secured camp is offered and the next held one is still the outermost held",
            CampRules.travelOptions(route, travel, 1, false).equals(List.of("frost-foot", "frost-waste")));
      check("travel: another route's held camp is not offered", !CampRules.travelOptions(route, travel, 1, false).contains("ember-waste"));
      List<String> lifted = CampRules.travelOptions(route, travel, 1, true);
      check("travel: once the fog has lifted every edge camp is offered",
            lifted.contains("frost-edge") && lifted.contains("pass-edge"));
      check("travel: nothing appears twice", lifted.size() == new java.util.HashSet<>(lifted).size());
      travel.secure("frost-edge");
      check("travel: a secured edge camp is listed once", CampRules.travelOptions(route, travel, 1, true).stream().filter("frost-edge"::equals).count() == 1);

      System.out.println(passed + " passed, " + failed + " failed");
      if (failed > 0) {
         System.exit(1);
      }
   }
}
