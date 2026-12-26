package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * What the giant is driven with, and how it is freed (docs/gates/b6-walking-hill.md, section 4): four spurs in its shoulders,
 * the hand that comes back over them, and the boulders that roll when the reins are pulled. Nothing the giant does here
 * can hurt a hunter; the boulders are the Goad's doing.
 */
public final class GateB6Harness {
   /** Where the spurs stand; 0 and 1 are on the east side, 2 and 3 on the west. */
   static final double[][] SITES = {{11, -21}, {12, -36}, {-11, -21}, {-12, -36}};
   /** Blows to pull one out; ticks before he may drive them in again. */
   static final int BLOWS = 4, AGAIN = 500;
   /** Bits of a spur's state, over its count of blows. */
   public static final int OUT = 8, SLACK = 16, WARN = 32, NEAR = 64;
   /** Ticks a boulder's way is shown, and how fast it rolls. */
   public static final int SHOWN = 34;
   public static final double PACE = 0.75;

   private static final class Rolling {
      FloorProp prop;
      double x, z, dir, end;
      int age;
      final Set<UUID> hit = new HashSet<>();
   }

   private final GateStage stage;
   private final FloorProp hall;
   private final FloorProp[] spurs = new FloorProp[4];
   private final int[] blows = new int[4], out = new int[4];
   private final List<Rolling> stones = new ArrayList<>();
   private boolean slack, warned, ended;
   private int side, handAge, waiting;
   private double tx, tz;

   GateB6Harness(GateStage stage, FloorProp hall) {
      this.stage = stage;
      this.hall = hall;
      for (int i = 0; i < 4; i++) {
         int which = i;
         double[] s = SITES[i];
         float yaw = (float)-Math.toDegrees(Math.atan2(-s[0], GateB6Shapes.SEAT - s[1]));
         this.spurs[i] = stage.prop("spur", s[0], 0, s[1], yaw, i % 2 == 1 ? NEAR : 0, 1.3F, 4.0F, (prop, hunter) -> this.struck(which, hunter));
      }
      this.show();
   }

   private GateB6Goad lord() {
      return this.stage.lord() instanceof GateB6Goad goad && goad.isAlive() ? goad : null;
   }

   /** Tells the hall what the giant does. */
   private void show() {
      int state = this.stage.arrangement == 0 ? 0 : GateB6.OTHER;
      state |= this.ended ? GateB6.ENDING | GateB6.FREE : this.slack ? GateB6.FREE : 0;
      if (this.side != 0) {
         state |= GateB6.hand(this.side, this.tx, this.tz);
      }
      if (this.hall.state() != state) {
         this.hall.state(state);
      }
   }

   private void show(int i) {
      int state = (this.out[i] > 0 ? OUT : Math.min(this.blows[i], BLOWS - 1)) | (this.slack ? SLACK : 0) | (this.warned && this.out[i] > 0 ? WARN : 0) | (i % 2 == 1 ? NEAR : 0);
      if (this.spurs[i].state() != state) {
         this.spurs[i].state(state);
      }
   }

   /** He has torn loose of his seat: no more chains, no more reins. */
   void loose() {
      this.slack = true;
      this.show();
      for (int i = 0; i < 4; i++) {
         this.show(i);
      }
   }

   private void struck(int i, ServerPlayer hunter) {
      double[] s = SITES[i];
      if (this.out[i] > 0 || this.ended) {
         return;
      }
      GateB6Goad lord = this.lord();
      if (lord == null) {
         // it sits as fast as he does; until he shows himself it does not give
         this.stage.sound(SoundEvents.CHAIN_HIT, s[0], 1, s[1], 1.4F, 0.5F);
         this.stage.say("spur");
         return;
      }
      this.blows[i]++;
      this.stage.sound(SoundEvents.CHAIN_BREAK, s[0], 1, s[1], 1.8F, 0.5F + this.blows[i] * 0.12F);
      Fx.shards(this.stage.level, hunter.getX() * 0.3 + this.spurs[i].getX() * 0.7, this.spurs[i].getY() + 1.4, hunter.getZ() * 0.3 + this.spurs[i].getZ() * 0.7, 8, 0.4, 0.2, 0xB4BAC2);
      if (this.blows[i] >= BLOWS) {
         this.out[i] = 1;
         this.blows[i] = 0;
         this.stage.sound(SoundEvents.ANVIL_LAND, s[0], 1, s[1], 1.4F, 0.6F);
         this.stage.sound(SoundEvents.RAVAGER_AMBIENT, s[0] * 2, -4, s[1] - 20, 4.0F, 0.4F);
         Fx.shards(this.stage.level, this.spurs[i].getX(), this.spurs[i].getY() + 0.5, this.spurs[i].getZ(), 30, 0.8, 0.4, 0xA8403C);
         lord.tugged(60);
         if (this.out[i ^ 1] > 0) {
            this.waiting = s[0] > 0 ? 1 : 2;
         }
      }
      this.show(i);
   }

   /** Whether it is time for him to drive in what was pulled out. */
   boolean due() {
      if (this.side != 0 || this.waiting != 0) {
         return false;
      }
      for (int one : this.out) {
         if (one > AGAIN) {
            return true;
         }
      }
      return false;
   }

   /** Rings round the holes; then they are in again. */
   void warn(GateB6Goad lord, int ticks) {
      this.warned = true;
      for (int i = 0; i < 4; i++) {
         if (this.out[i] > 0) {
            this.show(i);
            Vec3 at = this.stage.world(SITES[i][0], 0, SITES[i][1]);
            lord.ring(at, 2.2, ticks, 1.0F);
         }
      }
   }

   void driven(boolean done) {
      if (!this.warned) {
         return;
      }
      this.warned = false;
      for (int i = 0; i < 4; i++) {
         if (done && this.out[i] > 0) {
            this.out[i] = 0;
            this.stage.sound(SoundEvents.ANVIL_PLACE, SITES[i][0], 1, SITES[i][1], 1.6F, 0.5F);
         }
         this.show(i);
      }
      if (done) {
         this.stage.sound(SoundEvents.RAVAGER_HURT, 0, 4, -70, 5.0F, 0.4F);
      }
   }

   static boolean ground(double x, double z) {
      return Math.hypot(x, z - GateB6Place.GZ) < GateB6Place.ROUND;
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      for (int i = 0; i < 4; i++) {
         if (this.out[i] > 0) {
            this.out[i]++;
         }
      }
      GateB6Goad lord = this.lord();
      if (this.waiting != 0 && this.side == 0 && lord != null && !this.ended && ground(this.stage.x(lord.getX()), this.stage.z(lord.getZ())) && lord.tugged(90)) {
         // that arm is free
         this.side = this.waiting;
         this.waiting = 0;
         this.handAge = 0;
         this.tx = Math.round(this.stage.x(lord.getX()));
         this.tz = Math.round(this.stage.z(lord.getZ()));
         this.stage.say("hand");
         this.stage.sound(SoundEvents.WARDEN_AGITATED, this.side == 1 ? 34 : -34, 2, -34, 5.0F, 0.4F);
         this.show();
      }
      if (this.side != 0) {
         this.hand(lord);
      }
      this.roll(lord);
   }

   private void hand(GateB6Goad lord) {
      this.handAge++;
      Vec3 at = this.stage.world(this.tx, 0, this.tz);
      if (this.handAge < GateB6Gait.SHUT && this.handAge % 4 == 0) {
         // warm light where it will close: a help, not a warning
         DeepBoss.circle(this.stage.level, at.x, at.y + 0.2, at.z, 3.2, 0xFFB040, 22);
      }
      if (this.handAge == GateB6Gait.SHUT) {
         this.stage.sound(SoundEvents.RAVAGER_STEP, this.tx, 2, this.tz, 4.0F, 0.4F);
         this.stage.sound(SoundEvents.GRAVEL_BREAK, this.tx, 2, this.tz, 3.0F, 0.5F);
         if (lord != null && lord.position().distanceToSqr(at) < 6.0 * 6.0) {
            lord.grasped(at);
         }
      }
      if (this.handAge >= GateB6Gait.AWAY) {
         this.side = 0;
         this.show();
      }
   }

   // ---------------------------------------------------------------- boulders

   /** Three of them, off one shoulder blade and across: one at the hunter, one on each side. */
   void haul(double dir, double z) {
      for (int i = -1; i <= 1; i++) {
         double at = Math.clamp(z + i * 7.5, -43.0, -13.0), wide = Math.sqrt(Math.max(9, 19.5 * 19.5 - (at - GateB6Place.GZ) * (at - GateB6Place.GZ))) - 1.5;
         if (this.stones.stream().anyMatch(s -> s.age < SHOWN && Math.abs(s.z - at) < 2.5)) {
            continue;
         }
         Rolling r = new Rolling();
         r.dir = dir;
         r.x = -dir * wide;
         r.z = at;
         r.end = dir * wide;
         r.prop = this.stage.prop("stone", r.x, 0, at, dir > 0 ? -90 : 90, (int)Math.round(wide * 2));
         this.stones.add(r);
      }
      this.stage.sound(SoundEvents.GRAVEL_FALL, -dir * 24, 6, z, 4.0F, 0.5F);
   }

   private void roll(GateB6Goad lord) {
      for (Iterator<Rolling> it = this.stones.iterator(); it.hasNext();) {
         Rolling r = it.next();
         if (++r.age <= SHOWN) {
            continue;
         }
         r.x += r.dir * PACE;
         Vec3 at = this.stage.world(r.x, 0, r.z);
         if (r.age % 5 == 0) {
            this.stage.sound(SoundEvents.STONE_STEP, r.x, 0, r.z, 2.0F, 0.5F);
            this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRASS_BLOCK.defaultBlockState()), at.x, at.y + 0.2, at.z, 5, 0.6, 0.1, 0.6, 0.05);
         }
         boolean stop = r.dir > 0 ? r.x > r.end : r.x < r.end;
         if (lord != null) {
            for (ServerPlayer hunter : this.stage.hunters()) {
               if (!r.hit.contains(hunter.getUUID()) && Math.hypot(hunter.getX() - at.x, hunter.getZ() - at.z) < 1.65 && Math.abs(hunter.getY() - at.y) < 2.4) {
                  r.hit.add(hunter.getUUID());
                  lord.rolls(hunter, at.x - r.dir * 2.0, at.z);
               }
            }
            if (lord.loose() && Math.hypot(lord.getX() - at.x, lord.getZ() - at.z) < 2.1) {
               lord.stoned();
               stop = true;
            }
         }
         for (int i = 0; i < 4; i++) {
            // iron as thick as a man: one may stand behind it
            stop |= this.out[i] == 0 && Math.hypot(SITES[i][0] - r.x, SITES[i][1] - r.z) < 1.5;
         }
         BlockPos on = BlockPos.containing(at.x + r.dir * 1.0, at.y + 0.6, at.z);
         if (stop || !this.stage.level.getBlockState(on).getCollisionShape(this.stage.level, on).isEmpty()) {
            Fx.shards(this.stage.level, at.x, at.y + 1.0, at.z, 34, 0.9, 0.4, 0x8A8A78);
            this.stage.sound(SoundEvents.DEEPSLATE_BREAK, r.x, 1, r.z, 2.4F, 0.6F);
            r.prop.discard();
            it.remove();
         }
      }
   }

   /** He is gone: all of it falls off, and the rest is the giant's own time. */
   void end() {
      this.ended = true;
      this.side = 0;
      this.slack = true;
      this.warned = false;
      for (Rolling r : this.stones) {
         r.prop.discard();
      }
      this.stones.clear();
      this.show();
      for (int i = 0; i < 4; i++) {
         if (this.out[i] == 0) {
            this.out[i] = 1;
         }
         this.show(i);
      }
   }
}
