package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What is going on in one Moth Observatory: its glasses, who has been woken, whose turn it is. */
final class GateC1Fight {
   /** Warnings are coral red with a white line: nothing else here is red. */
   static final int RED = 0xFF4A3C, WHITE = 0xFFFFFF, PALE = 0xD8E6FF;
   private static final Map<GateStage, GateC1Fight> ALL = new WeakHashMap<>();

   final GateStage stage;
   final GateC1Place place;
   final List<GateC1Glass> glasses = new ArrayList<>();
   GateC1Glass great;
   FloorProp curtain, shutter, stars, lamp, window, orrery;
   boolean found;
   private int called, lastBlow = -100;

   GateC1Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateC1Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateC1Fight of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- the glasses

   GateC1Glass glass(boolean great, double x, double y, double z, int angle) {
      GateC1Glass glass = new GateC1Glass(this.stage, great, x, y, z, angle);
      this.glasses.add(glass);
      if (great) {
         this.great = glass;
         // ten grips round the wheel, so that a hunter close to the pier can still strike past it
         for (int i = 0; i < 10; i++) {
            double a = Math.PI * 2 * i / 10;
            this.stage.prop("grip", x + Math.sin(a) * 3.3, y + 0.7, z + Math.cos(a) * 3.3, 0, 0, 1.5F, 1.4F, (prop, hunter) -> this.turned(glass, hunter));
         }
      } else {
         this.stage.prop("grip", x, y, z, 0, 0, 1.7F, 2.2F, (prop, hunter) -> this.turned(glass, hunter));
      }
      return glass;
   }

   private void turned(GateC1Glass glass, ServerPlayer hunter) {
      if (glass.struck(hunter) && this.stage.lord() instanceof GateC1Astronomer he && he.isAlive()) {
         he.robbed();
      }
   }

   /** The glass whose light shines on this creature, or null. */
   GateC1Glass lit(FloorMob mob) {
      for (GateC1Glass one : this.glasses) {
         if (one.shines() && one.over(mob)) {
            return one;
         }
      }
      return null;
   }

   /** The nearest glass that shines, no farther off than this, or null. */
   GateC1Glass bright(FloorMob mob, double reach) {
      GateC1Glass best = null;
      for (GateC1Glass one : this.glasses) {
         if (one.shines() && one.far(mob) <= one.to + reach && (best == null || one.far(mob) < best.far(mob))) {
            best = one;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- manners

   /** One blow is begun at a time, with a breath between. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < Math.max(6, 20 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   // ---------------------------------------------------------------- waking

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, GateC1Place.Crag crag) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         if (!this.stage.near(crag.x(), crag.z(), crag.r() - 1.5) && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.isAlive() && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   /** The next free place on a crag, three blocks clear, counting from {@code k}. */
   double[] spot(GateC1Place.Crag crag, int[] k) {
      for (int tries = 0; tries < 120; tries++, k[0]++) {
         double a = k[0] * 2.39996, r = 3.4 + (k[0] * 1.9) % (crag.r() - 6.2), x = crag.x() + Math.cos(a) * r, z = crag.z() + Math.sin(a) * r;
         if (this.free(x, crag.y(), z)) {
            k[0]++;
            return new double[] {x, crag.y(), z};
         }
      }
      return new double[] {crag.x() + 3, crag.y(), crag.z()};
   }

   private boolean free(double x, double y, double z) {
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int up = 0; up < 4; up++) {
               BlockPos at = this.stage.middle.offset((int)Math.round(x) + dx, (int)y + up, (int)Math.round(z) + dz);
               if (!this.stage.level.getBlockState(at).getCollisionShape(this.stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- the door

   void bar() {
      double[] d = this.place.door();
      this.curtain = this.stage.prop("curtain", d[0] - d[2] * 0.4, GateC1Place.FLOOR - 0.4, d[1] - d[3] * 0.4, yaw(-d[2], -d[3]), 0);
      this.barriers(Blocks.AIR, Blocks.BARRIER);
   }

   void unbar() {
      if (this.curtain != null) {
         this.curtain.state(1);
         this.barriers(Blocks.BARRIER, Blocks.AIR);
         this.curtain = null;
      }
   }

   private void barriers(Block from, Block to) {
      for (BlockPos one : this.place.curtain()) {
         BlockPos at = this.stage.middle.offset(one);
         if (this.stage.level.getBlockState(at).is(from)) {
            this.stage.level.setBlock(at, to.defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- light and dust

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two red edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.6; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : RED, side == 0 ? 0.8F : 1.4F);
         }
      }
   }

   /** The edges of a cone before a creature, and a white arc across its end. */
   static void cone(ServerLevel level, Vec3 from, double yaw, double length, double wide) {
      for (int side = -1; side <= 1; side += 2) {
         double a = Math.toRadians(yaw + side * wide / 2);
         for (double t = 0.8; t <= length; t += 0.8) {
            dust(level, from.x - Math.sin(a) * t, from.y + 0.15, from.z + Math.cos(a) * t, RED, 1.4F);
         }
      }
      int parts = (int)(Math.toRadians(wide) * length / 0.8);
      for (int i = 0; i <= parts; i++) {
         double a = Math.toRadians(yaw - wide / 2 + wide * i / parts);
         dust(level, from.x - Math.sin(a) * length, from.y + 0.15, from.z + Math.cos(a) * length, WHITE, 1.0F);
      }
   }

   void tick() {
      this.glasses.forEach(GateC1Glass::tick);
   }
}
