package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Takes the pictures of ValeCheck, which runs on the server's side, with an eye of its own. Only touched when there is a client. */
public final class ValePictures {
   /** So long the eye hangs there before the picture: the view sinks from the hunter's eyes to its own. */
   private static final int HANG = 14;
   private static String next;
   private static int left;

   static {
      NeoForge.EVENT_BUS.addListener(ValePictures::onTick);
   }

   private ValePictures() {
   }

   /** A picture from here to there, whatever the hunter looks at. */
   public static void take(String name, Vec3 from, Vec3 to) {
      Minecraft mc = Minecraft.getInstance();
      mc.execute(() -> {
         Vec3 d = to.subtract(from);
         Marker eye = new Marker(EntityType.MARKER, mc.level);
         eye.absMoveTo(from.x, from.y, from.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
         mc.options.hideGui = true;
         mc.setCameraEntity(eye);
         next = name;
         left = HANG;
      });
   }

   private static void onTick(ClientTickEvent.Post event) {
      if (next != null && --left <= 0) {
         Minecraft mc = Minecraft.getInstance();
         String name = next;
         next = null;
         Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), msg -> HollowCrown.LOG.info("[vale check] picture {}", name));
         mc.setCameraEntity(mc.player);
         mc.options.hideGui = false;
      }
   }

   public static int fps() {
      return Minecraft.getInstance().getFps();
   }
}
