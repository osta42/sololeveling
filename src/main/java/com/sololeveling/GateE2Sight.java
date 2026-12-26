package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * What counts as looked at (docs/gates/e2-unreaped-field.md, section 2), settled here and nowhere else. A hunter sees something if it is
 * in view, a little wider than a screen shows; near enough; and at least one of three points of it lies behind no wall and behind no more
 * than two blocks of standing wheat. Who has chaff in their eyes sees nothing.
 */
final class GateE2Sight {
   static final double SIDE = 54, UP = 42, FAR = 40, WHEAT = 2.0;
   private static final double TAN_SIDE = Math.tan(Math.toRadians(SIDE)), TAN_UP = Math.tan(Math.toRadians(UP));
   private final GateStage stage;
   /** Until when, in the stage's ticks, a hunter has chaff in their eyes. */
   private final Map<UUID, Integer> dusty = new HashMap<>();

   GateE2Sight(GateStage stage) {
      this.stage = stage;
   }

   void dust(ServerPlayer hunter, int ticks) {
      this.dusty.put(hunter.getUUID(), this.stage.age + ticks);
   }

   boolean dusty(ServerPlayer hunter) {
      return this.dusty.getOrDefault(hunter.getUUID(), 0) > this.stage.age;
   }

   /** Any hunter on their feet sees it now. */
   boolean watched(LivingEntity what) {
      for (ServerPlayer hunter : this.stage.hunters()) {
         if (!this.dusty(hunter) && sees(hunter, what)) {
            return true;
         }
      }
      return false;
   }

   static boolean sees(ServerPlayer hunter, LivingEntity what) {
      Vec3 eye = hunter.getEyePosition();
      double high = what.getBbHeight();
      for (int i = 0; i < 3; i++) {
         Vec3 at = new Vec3(what.getX(), what.getY() + high * (i == 0 ? 0.9 : i == 1 ? 0.6 : 0.25), what.getZ());
         if (inView(hunter.getYRot(), hunter.getXRot(), at.subtract(eye)) && clear((ServerLevel)hunter.level(), eye, at)) {
            return true;
         }
      }
      return false;
   }

   /** Whether this way lies within the view of a head turned so, measured across and up as on a screen. */
   static boolean inView(float yaw, float pitch, Vec3 to) {
      if (to.lengthSqr() > FAR * FAR) {
         return false;
      }
      double a = Math.toRadians(yaw), b = Math.toRadians(pitch), sa = Math.sin(a), ca = Math.cos(a), sb = Math.sin(b), cb = Math.cos(b);
      double ahead = -sa * cb * to.x - sb * to.y + ca * cb * to.z;
      double right = -ca * to.x - sa * to.z;
      double up = -sa * sb * to.x + cb * to.y + ca * sb * to.z;
      return ahead > 0 && Math.abs(right) <= ahead * TAN_SIDE + 0.35 && Math.abs(up) <= ahead * TAN_UP + 0.8;
   }

   /** No wall between, and no more than two blocks of standing wheat. */
   static boolean clear(ServerLevel level, Vec3 from, Vec3 to) {
      Vec3 way = to.subtract(from);
      double far = way.length(), wheat = 0, step = 0.25;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      long last = Long.MIN_VALUE;
      boolean hides = false;
      for (double d = 0.2; d < far - 0.3; d += step) {
         double k = d / far;
         pos.set(Mth.floor(from.x + way.x * k), Mth.floor(from.y + way.y * k), Mth.floor(from.z + way.z * k));
         if (pos.asLong() != last) {
            last = pos.asLong();
            BlockState state = level.getBlockState(pos);
            hides = GateE2Wheat.hides(state);
            if (!hides && !state.isAir() && state.isSolidRender(level, pos)) {
               return false;
            }
         }
         if (hides && (wheat += step) > WHEAT) {
            return false;
         }
      }
      return true;
   }
}
