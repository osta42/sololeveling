package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Pictures and frame rates of every state of the air from the same place, on top of the screenshot run ({@link Shots}
 * brings the hunter there and holds the view). -Dhollowcrown.airshots=true; -Dhollowcrown.airshots.first: ticks before
 * the first state; .each: ticks of each; .states: which, in turn ("off": the air taken away, for frame rates).
 * Writes hc-air-(place)-(state).png and "[air]" lines.
 */
final class WasteAirShots {
   private static final int FIRST = Integer.getInteger("hollowcrown.airshots.first", 500), EACH = Integer.getInteger("hollowcrown.airshots.each", 240);
   private static final String[] STATES = System.getProperty("hollowcrown.airshots.states", "off,haze,fall,storm,clear").split(",");
   private static final String TAG = System.getProperty("hollowcrown.airshots.tag", "");
   private static Vec3 at = Vec3.ZERO;
   private static int place, t;
   private static long frames;

   private WasteAirShots() {
   }

   static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level == null || mc.player == null) {
         return;
      }
      if (mc.player.position().distanceTo(at) > 60) {
         at = mc.player.position();
         place++;
         t = 0;
      }
      int in = ++t - FIRST;
      if (in < 0 || in / EACH >= STATES.length) {
         return;
      }
      String state = STATES[in / EACH];
      int phase = in % EACH;
      if (phase == 0) {
         WasteAir.hold(state);
         mc.options.enableVsync().set(false); // so the frame rates can differ
         mc.options.framerateLimit().set(260);
      } else if (phase == EACH / 2) {
         frames = 0;
      } else if (phase > EACH / 2) {
         frames += mc.getFps();
      }
      if (phase == EACH - 2) {
         HollowCrown.LOG.info("[air] place {} {} {} fps {} particles {} sight {} storm {} land {} at {}", place, state, TAG, frames / (phase - EACH / 2), mc.particleEngine.countParticles(),
               Math.round(WasteAir.sight()), WasteAir.storm(), com.hollowcrown.Waste.land(mc.player.getBlockX(), mc.player.getBlockZ()), mc.player.blockPosition().toShortString());
         String name = "hc-air-" + place + "-" + state + TAG + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), message -> HollowCrown.LOG.info("[air] {}", name));
      }
   }
}
