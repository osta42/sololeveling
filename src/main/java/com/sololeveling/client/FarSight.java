package com.sololeveling.client;

import com.sololeveling.FloorPlan;
import com.sololeveling.Pocket;
import com.sololeveling.Sys;
import net.minecraft.client.Minecraft;

/**
 * A floor of the descent whose far end lies past the hunter's view distance asks for more while they stand on it (owner,
 * 2026-12-24: "Yes, just those", floors 11 and 15; the pack itself stays at 8 chunks). The setting is never touched, only
 * what the game reads from it (OptionsMixin, IntegratedServerMixin), so nothing can be saved or left behind by a crash.
 * It never lowers a view distance, and a server's own limit still holds.
 */
public final class FarSight {
   /** Chunks the floor asks for, 0 for none. The game's own server reads it on its own thread. */
   private static volatile int asked;

   private FarSight() {
   }

   /** What the game should take for this view distance. */
   public static int least(int chosen) {
      return Math.max(chosen, asked);
   }

   static void tick(Minecraft mc) {
      int wants = 0;
      if (mc.player != null && mc.level != null && Pocket.is(mc.level)) {
         FloorPlan plan = FloorPlan.of(Sys.data(mc.player).num("spire.now"));
         wants = plan == null ? 0 : plan.sight();
      }
      if (FloorArt.gate() != null) {
         wants = FloorArt.gate().sight();
      }
      if (wants != asked) {
         asked = wants;
         // the server sends each hunter as much land as their game has asked for
         mc.options.broadcastOptions();
      }
   }
}
