package com.sololeveling.client;

import com.sololeveling.FloorProp;
import com.sololeveling.GateE6Wind;
import com.sololeveling.SoloLeveling;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The wind of Kite Hill in a hunter's own game. It moves the hunter here, a little each tick, so that it is as smooth as
 * their own steps; and it keeps what the drawing needs to turn with the wind and not to jump: the way everything points,
 * how far the sails have gone round, where the clouds are.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID, value = Dist.CLIENT)
final class GateE6Gale {
   /** The hall that tells the wind, while there is one. */
   private static FloorProp hall;
   private static float seen = Float.NaN;
   /** Where to all things point, in degrees round from south to east (+z to +x), how fast that turns, how hard it blows for the eye. */
   private static float points, turning, strength = 0.35F;
   private static float sails, cloudX, cloudZ;

   private GateE6Gale() {
   }

   // ---------------------------------------------------------------- the push

   @SubscribeEvent
   public static void onPlayer(PlayerTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LocalPlayer player) || player != Minecraft.getInstance().player || hall == null) {
         return;
      }
      if (hall.isRemoved() || hall.level() != player.level()) {
         hall = null;
         return;
      }
      if (!player.isAlive() || player.isSpectator() || player.getAbilities().flying || player.isPassenger()) {
         return;
      }
      double feels = GateE6Wind.feels(hall.state(), hall.since(0.0F), player.getX() - hall.getX(), player.getZ() - hall.getZ());
      if (player.isShiftKeyDown()) {
         feels *= 0.4;
      }
      if (feels <= 0.01) {
         return;
      }
      int way = GateE6Wind.way(hall.state());
      double wx = GateE6Wind.wx(way), wz = GateE6Wind.wz(way);
      Vec3 now = player.getDeltaMovement();
      double more = GateE6Wind.push(feels, player.onGround(), now.x * wx + now.z * wz);
      player.setDeltaMovement(now.x + wx * more, now.y, now.z + wz * more);
   }

   // ---------------------------------------------------------------- for the eye

   /** The hall is being drawn: brings everything up to this moment. */
   static void look(FloorProp prop, float clock, int state, float since) {
      hall = prop;
      int way = GateE6Wind.way(state), what = GateE6Wind.what(state);
      float to = (float)Math.toDegrees(Math.atan2(GateE6Wind.wx(way), GateE6Wind.wz(way)));
      float want = what == GateE6Wind.STILL ? 0.0F : what == GateE6Wind.GUST ? 0.35F + 0.65F * FloorArt.hold(since, 2, 24, GateE6Wind.LASTS - 20, GateE6Wind.LASTS) : 0.35F;
      float by = clock - seen;
      if (Float.isNaN(seen) || by < 0.0F || by > 60.0F) {
         points = to;
         turning = 0.0F;
         strength = want;
         sails = clock * 3.0F % 360.0F;
         seen = clock;
         return;
      }
      seen = clock;
      while (by > 0.0F) {
         float step = Math.min(by, 0.5F);
         by -= step;
         turning += (Mth.wrapDegrees(to - points) * 0.022F - turning * 0.24F) * step;
         points = Mth.wrapDegrees(points + turning * step);
         strength += (want - strength) * (what == GateE6Wind.STILL ? 0.045F : 0.14F) * step;
         sails = (sails + (strength < 0.02F ? 0.0F : 1.2F + 9.0F * strength * strength) * Math.min(1.0F, strength * 4.0F) * step) % 360.0F;
         float drift = 0.02F + 0.42F * strength * strength;
         if (what == GateE6Wind.STILL) {
            drift *= Math.min(1.0F, strength * 4.0F);
         }
         cloudX += FloorArt.sin((float)Math.toRadians(points)) * drift * step;
         cloudZ += Mth.cos((float)Math.toRadians(points)) * drift * step;
      }
   }

   static FloorProp hall() {
      return hall;
   }

   static float points() {
      return points;
   }

   static float strength() {
      return strength;
   }

   static float sails() {
      return sails;
   }

   static float cloudX() {
      return cloudX;
   }

   static float cloudZ() {
      return cloudZ;
   }

   /** How hard a gust blows here now, 0 to 1, for what stands in the open or behind a stone. */
   static float gust(double x, double z) {
      if (hall == null || hall.isRemoved()) {
         return 0.0F;
      }
      int state = hall.state();
      return GateE6Wind.what(state) == GateE6Wind.GUST ? (float)(GateE6Wind.blows(GateE6Wind.way(state), hall.since(0.0F), x, z) * GateE6Wind.open(GateE6Wind.arrangement(state), GateE6Wind.way(state), x, z)) : 0.0F;
   }
}
