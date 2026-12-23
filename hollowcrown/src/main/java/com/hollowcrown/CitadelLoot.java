package com.hollowcrown;

/**
 * Which loot table a chest in the Citadel gets, by where it stands. The builders only place the chest; the tables are
 * `loot_table/citadel/`: medical (west wing, garden), research (east wing), military (gatehouse, south range),
 * rare (chapel, throne room and above, vault), common (everywhere else).
 */
final class CitadelLoot {
   private CitadelLoot() {
   }

   static String table(int x, int y, int z) {
      int up = y - Citadel.F;
      boolean keep = Math.abs(x) <= 25 && z >= -50 && z <= 25;
      String kind = keep ? up < 0 || up >= 64 ? "rare" : "common"
         : z > 90 && Math.abs(x) <= 28 ? "military"
         : x < -24 || Math.hypot(x - 70, z - 104) <= 14 ? "medical" : x > 24 ? "research" : "common"; // west is negative x; the glass garden stands round 70, 104
      return HollowCrown.MODID + ":citadel/" + kind;
   }
}
