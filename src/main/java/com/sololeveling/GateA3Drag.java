package com.sololeveling;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Moving sand in gate a3: the chutes of the terraces, the slope of the Bowl, and Meridian's Draw Down. A hunter is moved
 * by their own game, before their own step, as on the belts of floor 3: nothing is sent and nobody is jerked.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID, value = Dist.CLIENT)
final class GateA3Drag {
   private static FloorProp hall;
   private static GateA3Meridian lord;

   private GateA3Drag() {
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide || !player.isLocalPlayer() || !GateSpace.is(player.level())) {
         return;
      }
      if (player.tickCount % 10 == 0 || hall != null && (hall.isRemoved() || hall.level() != player.level())) {
         hall = null;
         lord = null;
         GateRoll.Roll roll = GateRoll.Roll.unpack(Sys.data(player).num("sgate.roll"));
         if (Sys.data(player).num("sgate.state") == 0 || roll.plan() == null || !roll.plan().id.equals("a3")) {
            return;
         }
         for (FloorProp prop : player.level().getEntitiesOfClass(FloorProp.class, player.getBoundingBox().inflate(100, 200, 100), p -> p.shape().equals("ga3/hall"))) {
            hall = prop;
         }
         for (GateA3Meridian one : player.level().getEntitiesOfClass(GateA3Meridian.class, player.getBoundingBox().inflate(90))) {
            lord = one;
         }
      }
      if (hall == null || player.isSpectator() || player.isPassenger() || player.getAbilities().flying) {
         return;
      }
      double x = player.getX() - hall.getX(), y = player.getY() - hall.getY(), z = player.getZ() - hall.getZ(), r = Math.hypot(x, z);
      int state = GateA3Sand.of(hall.state());
      if (state == GateA3Sand.UPRIGHT && player.onGround() && GateA3Glass.chute(x, z) && y > -.5 && y < 7) {
         for (FloorProp chute : player.level().getEntitiesOfClass(FloorProp.class, player.getBoundingBox().inflate(6, 8, 18), p -> p.shape().equals("ga3/chute"))) {
            if (chute.state() == 1 && Math.abs(chute.getX() - player.getX()) <= 3.4) {
               shift(player, new Vec3(0, 0, .12));
            }
         }
      }
      if (state != GateA3Sand.OVER || r < 1 || y < 98) {
         return;
      }
      double pull = 0;
      if (player.onGround() && Math.abs(y - Math.floor(y) - .5) < .1 && r < 38) {
         pull = .05;
      }
      if (lord != null && lord.isAlive() && lord.act() == GateA3Meridian.DRAW && r < 40 && !sheltered(x, z)) {
         float t = lord.acting(0);
         if (t >= 26 && t < 86) {
            pull += GateRoll.Roll.unpack(Sys.data(player).num("sgate.roll")).red() ? .17 : .14;
         }
      }
      if (pull > 0) {
         shift(player, new Vec3(-x / r * pull, 0, -z / r * pull));
      }
   }

   /** A pillar stands between this place and the neck, near enough to hold on to. */
   static boolean sheltered(double x, double z) {
      double r = Math.hypot(x, z);
      for (int[] at : GateA3Glass.STANDING) {
         double px = at[0] + .5, pz = at[1] + .5, along = (px * x + pz * z) / r;
         if (Math.hypot(px - x, pz - z) < 4 && Math.abs(px * z - pz * x) / r < 1.6 && along < r) {
            return true;
         }
      }
      return false;
   }

   private static void shift(Entity entity, Vec3 by) {
      Vec3 can = Entity.collideBoundingBox(entity, by, entity.getBoundingBox(), entity.level(), List.of());
      if (can.lengthSqr() > 1.0E-9) {
         entity.setPos(entity.getX() + can.x, entity.getY() + can.y, entity.getZ() + can.z);
      }
   }
}
