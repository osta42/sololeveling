package com.sololeveling.partymap;

import com.sololeveling.Floors;
import com.sololeveling.GateSpace;
import com.sololeveling.Party;
import com.sololeveling.Pocket;
import com.sololeveling.SealedGates;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Who is on whose map. */
public final class Friends {
   private static boolean warned;

   private Friends() {
   }

   /**
    * True if the viewer's maps show the other hunter: both in one party and in the same world, however far apart. A gate
    * and a floor are places of their own: there only hunters in the same run see each other.
    */
   public static boolean shown(Player viewer, Player other) {
      try {
         return viewer instanceof ServerPlayer a && other instanceof ServerPlayer b && a != b && a.level() == b.level() && Party.sameParty(a, b) && sameRun(a, b);
      } catch (LinkageError | RuntimeException e) {
         if (!warned) {
            warned = true;
            PartyMap.LOG.warn("[party map] this version of Solo Leveling does not say who is in a party: nobody is shown", e);
         }
         return false;
      }
   }

   private static boolean sameRun(ServerPlayer a, ServerPlayer b) {
      int floor = Floors.floor(a);
      GateSpace.Layout gate = SealedGates.layoutOf(a); // one object for each run
      if (floor != Floors.floor(b) || gate != SealedGates.layoutOf(b)) {
         return false;
      }
      return (floor > 0 || a.level().dimension() != Pocket.DIMENSION) && (gate != null || a.level().dimension() != GateSpace.DIMENSION);
   }
}
