package com.sololeveling.client;

import com.sololeveling.AshDuel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Pictures of a Lord of the ash fighting on its own ground, from a hunter's eyes. Stands on the Hollow Crown's picture run,
 * which opens the world and brings the player to the place: {@code bash hollowcrown/tools/test-game.sh runAshShotsClient -Plord=Crake@open-graves}.
 * Only for tests; without the switch it does nothing.
 */
@EventBusSubscriber(modid = "solo_leveling", value = Dist.CLIENT)
final class AshShots {
   private static final String LORD = System.getProperty("sololeveling.ashshots", "");
   private static final int EACH = 25, ALL = 64;
   private static int t, taken;

   private AshShots() {
   }

   @SubscribeEvent
   static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (LORD.isEmpty() || mc.player == null || mc.getSingleplayerServer() == null) {
         return;
      }
      var id = mc.player.getUUID();
      int now = taken;
      mc.getSingleplayerServer().execute(() -> AshDuel.pose(mc.getSingleplayerServer().getPlayerList().getPlayer(id), LORD, now, ALL));
      if (!AshDuel.posed() || ++t < 60 || t % EACH != 0) {
         return;
      }
      mc.gui.getChat().clearMessages(false);
      if (taken >= ALL) {
         mc.stop();
         return;
      }
      Screenshot.grab(mc.gameDirectory, String.format("ash-%02d-%s.png", taken++, AshDuel.shown()), mc.getMainRenderTarget(), msg -> { });
   }
}
