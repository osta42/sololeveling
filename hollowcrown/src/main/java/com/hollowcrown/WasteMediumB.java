package com.hollowcrown;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The Greywaste: mining works, crater hold, singing stones, roofless hall and the wanderer's ring (docs/overhaul/outer/ash-ruins-b.md). */
final class WasteMediumB {
   private static final Map<String, List<int[]>> GUARDS = new ConcurrentHashMap<>();
   /** The places here whose company stands where `guards` says. The ring belongs to WasteWanderer. */
   static final java.util.Set<String> GUARDED = java.util.Set.of("mining-works", "crater-hold", "singing-stones", "roofless-hall");

   private WasteMediumB() {
   }

   static void build(WastePiece p) {
      WasteKit k = new WasteKit(p);
      switch (p.site.name()) {
         case "mining-works" -> WasteMine.draw(k);
         case "crater-hold" -> WasteHold.draw(k);
         case "singing-stones" -> WasteStones.draw(k);
         case "roofless-hall" -> WasteHall.draw(k);
         default -> WasteRing.draw(k);
      }
      k.join();
      GUARDS.put(p.site.name(), List.copyOf(k.guards));
   }

   /** Where a place's guards stand, x, y, z in the world (y is the block their feet are in), the strongest first. */
   static List<int[]> guards(String name) {
      WastePiece.of(Waste.site(name));
      return GUARDS.get(name);
   }
}
