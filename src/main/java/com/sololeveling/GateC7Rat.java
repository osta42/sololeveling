package com.sololeveling;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What all who live on the Giant's Table have in common: they go by the flame. While it burns quietly few of them dare to
 * bite at once; when it lies down all of them come, and faster; when it leaps up whoever is idle covers its eyes, and every
 * blow at them counts for a quarter more. The Lord keeps the same rule ({@link GateC7Crumb}).
 */
public abstract class GateC7Rat extends FloorMob {
   /** Eyes covered in the flare; open after a mistake of its own. Out of the way of the creatures' own numbers. */
   public static final int COWER = FIRST + 30, OPEN = FIRST + 31;
   /** A flag: its eyes are red. */
   public static final int BOLD = 0;
   static final int WARN = 0xB030FF;
   private final int[] ready = new int[24];
   private int openFor, dazzled = -1;
   private double goX, goZ;
   private int going;
   protected int round = 1;
   /** A hunter has parried it in this move. */
   protected boolean parried;

   protected GateC7Rat(EntityType<? extends GateC7Rat> type, Level level) {
      super(type, level);
      this.round = this.random.nextBoolean() ? 1 : -1;
   }

   protected GateC7Rat(EntityType<? extends GateC7Rat> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   /** One tick of an attack of its own. */
   protected abstract void deed(ServerLevel level, int act);

   /** What it does when nothing keeps it from it. */
   protected abstract void hunt(ServerLevel level, ServerPlayer hunter, double distance);

   /** Its voice: high for the small. */
   protected float pitch() {
      return 1.4F;
   }

   // ---------------------------------------------------------------- the flame

   protected final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   static int flame(GateStage gate) {
      return gate == null ? GateC7.STEADY : gate.mood();
   }

   protected final boolean bold() {
      return flame(this.gate()) == GateC7.LOW;
   }

   protected final boolean dazzled() {
      return flame(this.gate()) == GateC7.FLARE;
   }

   /** The heaviest moves are not begun in the first second of the dark. */
   protected final boolean heavy() {
      return !this.bold() || GateC7.since(this.gate()) > 20;
   }

   /** A rest between two attacks: half as long in the dark. */
   protected final void rest(int ticks) {
      this.done(this.bold() ? ticks / 2 : ticks);
   }

   protected final boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   protected final void again(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   /** In the light only two of them, and one more for each hunter more, attack at the same time. */
   protected final boolean may() {
      GateStage gate = this.gate();
      if (gate == null || this.bold()) {
         return true;
      }
      int now = 0;
      for (FloorMob one : ((ServerLevel)this.level()).getEntitiesOfClass(FloorMob.class, this.getBoundingBox().inflate(24), m -> m != this && m.isAlive())) {
         if (one.act() >= FIRST && one.act() < COWER) {
            now++;
         }
      }
      return now < 1 + gate.party;
   }

   /** Stands open for so long: it can do nothing. */
   protected final void open(int ticks) {
      this.openFor = ticks;
      this.act(OPEN);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.tickCount % 4 == 0) {
         this.flag(BOLD, this.bold() && !this.asleep());
      }
      GateStage gate = this.gate();
      if (gate != null && this.dazzled() && !this.asleep() && this.dazzled != gate.memory.getOrDefault("round", 0) && this.act() == REST) {
         this.dazzled = gate.memory.getOrDefault("round", 0);
         this.act(COWER);
      }
      if (this.act() == REST && this.isAlive() && this.random.nextInt(170) == 0) {
         this.voice(SoundEvents.RABBIT_AMBIENT, 0.7F);
      }
   }

   protected final void voice(SoundEvent sound, float volume) {
      this.level().playSound(null, this.getX(), this.getY() + 0.5, this.getZ(), sound, net.minecraft.sounds.SoundSource.HOSTILE, volume, this.pitch() * (0.94F + this.random.nextFloat() * 0.12F));
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act == COWER) {
         if (this.age == 1) {
            this.voice(SoundEvents.FOX_HURT, 0.8F);
         }
         if (this.age >= 40) {
            this.done(12);
         }
      } else if (act == OPEN) {
         if (this.age % 6 == 1) {
            GateC7.stars(level, this);
         }
         if (this.age >= this.openFor) {
            this.done(12);
         }
      } else {
         if (this.age == 1) {
            this.parried = false;
         }
         this.deed(level, act);
      }
   }

   @Override
   protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.hunt(level, hunter, distance);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parried = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.dazzled()) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.RABBIT_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.RABBIT_DEATH;
   }

   @Override
   public float getVoicePitch() {
      return this.pitch();
   }

   // ---------------------------------------------------------------- moving

   /** Runs to a place round its hunter: {@code turn} degrees from their back, so far out. True once it is there. */
   protected final boolean about(ServerPlayer hunter, double turn, double far, double speed) {
      double a = Math.toRadians(hunter.getYRot() + 180 + turn), x = hunter.getX() - Math.sin(a) * far, z = hunter.getZ() + Math.cos(a) * far;
      return this.to(x, z, speed);
   }

   /** Goes to a place if there is ground; true once it is there. */
   protected final boolean to(double x, double z, double speed) {
      if (Math.hypot(x - this.getX(), z - this.getZ()) < 0.9) {
         return true;
      }
      if (--this.going <= 0 || Math.hypot(x - this.goX, z - this.goZ) > 2.5 && this.going < 6 || this.getNavigation().isDone()) {
         this.goX = x;
         this.goZ = z;
         this.going = 10;
         double y = GateA3Creature.ground(this.level(), x, this.getY(), z, 4);
         if (Double.isNaN(y) || !this.getNavigation().moveTo(x, y, z, speed)) {
            this.round = -this.round;
         }
      }
      return false;
   }

   /** How far it can go this way over firm ground, no farther than {@code most}: half a block short of an edge or a wall. */
   static double free(FloorMob mob, Vec3 way, double most) {
      double y = mob.getY();
      for (double d = 0.5; d <= most; d += 0.5) {
         double g = GateA3Creature.ground(mob.level(), mob.getX() + way.x * d, y, mob.getZ() + way.z * d, 2);
         if (Double.isNaN(g) || g > y + 1.1) {
            return Math.max(0, d - 1);
         }
         y = g;
      }
      return most;
   }

   /** Throws itself forward by about so many blocks, but never over an edge. */
   protected final void dash(Vec3 way, double blocks, double up) {
      double far = free(this, way, blocks + 1) - 0.6;
      if (far < 0.4) {
         return;
      }
      double v = Math.min(blocks, far) * 0.2;
      this.setDeltaMovement(way.x * v, up, way.z * v);
      this.hasImpulse = true;
   }

   /** A blow before it, at everybody in reach: throws so far and leaves a wound. How many were hurt. */
   static int blow(FloorMob mob, List<ServerPlayer> hunters, float amount, double reach, float arc, double blocks, Wounds.Kind wound) {
      int hit = 0;
      for (ServerPlayer player : hunters) {
         double x = player.getX() - mob.getX(), z = player.getZ() - mob.getZ();
         float off = Math.abs(net.minecraft.util.Mth.wrapDegrees((float)Math.toDegrees(net.minecraft.util.Mth.atan2(z, x)) - 90.0F - mob.getYRot()));
         if (Math.hypot(x, z) <= reach + 0.4 && off <= arc / 2 && Math.abs(player.getY() - mob.getY()) < 2.6 && Fight.hurt(player, mob.damageSources().mobAttack(mob), amount)) {
            Fight.throwBack(player, mob.getX(), mob.getZ(), blocks, 0.32);
            if (wound != null) {
               Wounds.add(player, wound, mob, 1);
            }
            hit++;
         }
      }
      return hit;
   }

   protected final int blow(double reach, float arc, float power, double blocks, Wounds.Kind wound) {
      return blow(this, this.hunters(reach + 3), this.power(power), reach, arc, blocks, wound);
   }
}
