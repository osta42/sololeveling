package com.hollowcrown;

import net.minecraft.server.level.ServerLevel;

/** What other mods may ask about the Citadel. Solo Leveling's quest book reads it by reflection. */
public final class CitadelState {
   private CitadelState() {
   }

   /** The bosses fallen in this world, one bit each: 0 the warden of the road, 1 the Paladin, 2 the Aptrgangr, 3 the Apostle, 4 the Abomination, 5 Maledictus. */
   public static int fallen(ServerLevel level) {
      return Clears.of(level).bits;
   }

   /** The king is at rest: the valley blooms (Bloom). Asked again and again, it does nothing more. */
   public static void rest(ServerLevel level) {
      Clears clears = Clears.of(level);
      if (!clears.rest) {
         clears.rest = true;
         clears.setDirty();
      }
   }
}
