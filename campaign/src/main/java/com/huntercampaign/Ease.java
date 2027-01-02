package com.huntercampaign;

import net.minecraft.server.level.ServerPlayer;

/**
 * Nobody is stopped for good by a fight of the story. Whoever has come down three times in the same step is struck a little less hard,
 * and with every further fall a little less again. Nothing on the screen says so; what Tess says after a fall ("it's as tired as you
 * are") is all there is of it. Gone with the next step. Numbers and why: docs/campaign/FIGHTS.md.
 */
public final class Ease {
   /** So many falls change nothing; each one after that takes so much off every blow, so many times at most. */
   static final int FREE = 2, MOST = 5;
   static final float EACH = 0.13F;

   private Ease() {
   }

   /** Falls in the step the hunter is at. */
   public static int falls(ServerPlayer one) {
      String kept = Story.of(one).get("ease");
      int at = kept.lastIndexOf(':');
      return at > 0 && kept.substring(0, at).equals(Steps.now(one)) ? Integer.parseInt(kept.substring(at + 1)) : 0;
   }

   static void fell(ServerPlayer one) {
      String step = Steps.now(one);
      if (!step.isEmpty() && !step.equals("toll")) { // the blow in the square is no lost fight
         Story.of(one).set("ease", step + ":" + (falls(one) + 1));
      }
   }

   /** 0: as it is meant; up to 5. */
   public static int of(ServerPlayer one) {
      return Math.clamp(falls(one) - FREE, 0, MOST);
   }

   /** What a blow that is worth this share of a whole life takes of this hunter: less with armour, and less after many falls. */
   public static float blow(ServerPlayer one, float share) {
      return one.getMaxHealth() * share * (1.0F - Math.min(20, one.getArmorValue()) * 0.0175F) * (1.0F - EACH * of(one));
   }
}
