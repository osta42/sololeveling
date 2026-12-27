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

   /** The Citadel stands in this level. */
   public static boolean stands(ServerLevel level) {
      return Citadel.ENABLED && level.dimension() == net.minecraft.world.level.Level.OVERWORLD && HollowCrown.owns(level.getChunkSource().getGenerator());
   }

   /** The middle of a camp or of a place in the ash by its name, x and z; null if there is none of that name. */
   public static int[] place(String name) {
      for (Camps.Camp camp : Camps.ALL) {
         if (camp.name().equals(name)) {
            return new int[] {camp.x(), camp.z()};
         }
      }
      for (Waste.Site site : Waste.SITES) {
         if (site.name().equals(name)) {
            return new int[] {site.x(), site.z()};
         }
      }
      return null;
   }

   /** This hunter has cleared the guarded room of this number (docs/overhaul/enemies.md). */
   public static boolean roomCleared(net.minecraft.world.entity.player.Player player, int room) {
      return (CitadelHostiles.cleared(player) >> room & 1) != 0;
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
