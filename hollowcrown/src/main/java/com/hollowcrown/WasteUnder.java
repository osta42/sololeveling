package com.hollowcrown;

import java.util.Map;

/** The Greywaste: the five ways down and the chambers below. Each is drawn in a class of its own; WasteUnderKit digs and lines. */
final class WasteUnder {
   /** Where a guard may stand in each: dx, dy, dz of its feet from the site's middle and the ground there (WastePiece.y0). At least 3 blocks of air above. */
   static final Map<String, int[][]> GUARDS = Map.of(
         "drowned-stair", WasteUnderStair.GUARDS,
         "under-ruin", WasteUnderStore.GUARDS,
         "stone-lift", WasteUnderLift.GUARDS,
         "buried-arch", WasteUnderStreet.GUARDS,
         "rock-crack", WasteUnderCrack.GUARDS);

   private WasteUnder() {
   }

   static void build(WastePiece p) {
      WasteUnderKit k = new WasteUnderKit(p);
      switch (p.site.name()) {
         case "drowned-stair" -> WasteUnderStair.build(k);
         case "under-ruin" -> WasteUnderStore.build(k);
         case "stone-lift" -> WasteUnderLift.build(k);
         case "buried-arch" -> WasteUnderStreet.build(k);
         case "rock-crack" -> WasteUnderCrack.build(k);
         default -> throw new IllegalStateException("no way down called " + p.site.name());
      }
      k.join();
   }
}
