package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * The party's pings on Xaero's minimap, by themselves (docs/PARTY-PING.md). Xaero's Minimap lets other mods add something
 * of their own to draw over the map; {@link MinimapPingLink} does that and is only touched when the mod is there. Nothing
 * of Xaero's is changed, and nothing is saved in the player's waypoints. Should a later Xaero look different, the marks
 * stay away and the chat line's [MARK ON MAP] click still works.
 */
final class MinimapPing {
   private static final Logger LOG = LogUtils.getLogger();
   private static boolean done;
   private static String state = "waiting";
   /** The minimap has drawn a ping at this time. */
   static long drawnAt;

   private MinimapPing() {
   }

   /** "on", "waiting" (Xaero has not started yet), "none" (no Xaero) or what went wrong. */
   static String state() {
      return state;
   }

   static void tick() {
      if (done) {
         return;
      }
      if (!RaidMarks.xaero()) {
         done = true;
         state = "none";
         return;
      }
      try {
         if (MinimapPingLink.add()) {
            done = true;
            state = "on";
         }
      } catch (LinkageError | RuntimeException e) {
         done = true;
         state = "failed: " + e;
         LOG.warn("Xaero's Minimap is not as expected: pings are not shown on it", e);
      }
   }
}
