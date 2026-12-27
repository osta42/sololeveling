package com.sololeveling.partymap;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

/**
 * Tells Xaero's maps, on the side that runs the world, who is in whose party. Xaero then sends and draws those players by
 * itself, so the other players need no jar of ours. Whatever names one of Xaero's classes is in {@link MinimapLink} and
 * {@link WorldMapLink}, which load only when that map is there.
 */
@Mod(PartyMap.ID)
public final class PartyMap {
   public static final String ID = "party_map";
   static final Logger LOG = com.mojang.logging.LogUtils.getLogger();

   public PartyMap() {
      NeoForge.EVENT_BUS.register(this);
   }

   @SubscribeEvent
   public void onServerStarted(ServerStartedEvent event) {
      boolean minimap = link("xaerominimap", () -> MinimapLink.register(event.getServer()));
      // asked by the world map only for a player who has no minimap; with both, it reads the minimap's list
      boolean world = link("xaeroworldmap", () -> WorldMapLink.register(event.getServer()));
      LOG.info("[party map] party members are shown on: minimap {}, world map {}", minimap ? "yes" : "no", world ? "yes" : "no");
   }

   /** A version of Xaero's that has changed costs the markers, never the game. */
   private static boolean link(String mod, Runnable how) {
      if (!ModList.get().isLoaded(mod)) {
         return false;
      }
      try {
         how.run();
         return true;
      } catch (LinkageError | RuntimeException e) {
         LOG.warn("[party map] this version of {} cannot be told about parties: {}", mod, e.toString());
         return false;
      }
   }
}
