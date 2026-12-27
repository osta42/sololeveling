package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * What lives on the backs of gate s4 since the light went (docs/gates/s4-eclipse-wyrm.md, section 6). No more than two attack
 * one hunter at once, and none of them walks over an edge.
 */
public abstract class GateS4Kin extends FloorMob {
   /** Flags its art sees: it lies open; it is under the scales, or its guard is up. */
   public static final int OPEN = 0, UNDER = 1;
   private static final float BARE = 1.5F;
   private int side = 1;
   private boolean struck;
   ServerPlayer mark;
   final Set<UUID> hit = new HashSet<>();

   GateS4Kin(EntityType<? extends GateS4Kin> type, Level level) {
      super(type, level);
   }

   GateS4Kin(EntityType<? extends GateS4Kin> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   static List<String> names() {
      return List.of("underscale", "halfshade", "gloamling", "outrider", "noonleech", "shed");
   }

   /** What it does next, a hunter this far off: one of its attacks, or 0 to come nearer. */
   abstract int choose(ServerPlayer hunter, double distance);

   /** One tick of one of its own attacks. */
   abstract void play(ServerLevel level, GateStage gate, int act);

   double near() {
      return 2.6;
   }

   final GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   @Override
   protected double senses() {
      GateStage gate = this.gate();
      return gate != null && gate.clear == GateRoll.Clear.HUNT ? 7.0 : 12.0;
   }

   /** As many awake as {@link GateStage#most} says; the others sleep on until there is room. */
   @Override
   public void rouse() {
      GateStage gate = this.gate();
      if (this.asleep() && !this.struck && gate != null && this.group() < 100 && gate.awake() >= gate.most()) {
         return;
      }
      super.rouse();
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getRandom().nextBoolean() ? 1 : -1;
      this.sound(SoundEvents.SCULK_CLICKING_STOP, 1.0F, 0.7F);
   }

   @Override
   protected int waking() {
      return 24;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() < FIRST) {
         this.flag(OPEN, false);
         this.flag(UNDER, false);
      }
   }

   // ---------------------------------------------------------------- walking

   final void rest() {
      this.getNavigation().stop();
      this.setDeltaMovement(0.0, this.isNoGravity() ? 0.0 : Math.min(0.0, this.getDeltaMovement().y), 0.0);
   }

   /** Whether there is ground there that this one could step on. */
   static boolean ground(FloorMob mob, FloorStage stage, double wx, double wz, double step) {
      if (!(stage instanceof GateStage gate)) {
         return true;
      }
      double top = GateS4.ground(gate, Mth.floor(stage.x(wx) + 0.5), Mth.floor(stage.z(wz) + 0.5)), here = stage.y(mob.getY());
      return top > here - 1.6 && top < here + step;
   }

   /** So far this way, over no edge. False if there was one, or something stood there. */
   static boolean drift(FloorMob mob, FloorStage stage, double dx, double dz, double room, double step) {
      double l = Math.max(0.001, Math.hypot(dx, dz));
      mob.getNavigation().stop();
      if (!ground(mob, stage, mob.getX() + dx + dx / l * room, mob.getZ() + dz + dz / l * room, step)) {
         mob.setDeltaMovement(0.0, Math.min(0.0, mob.getDeltaMovement().y), 0.0);
         return false;
      }
      Vec3 was = mob.position();
      mob.move(MoverType.SELF, new Vec3(dx, 0.0, dz));
      mob.setDeltaMovement(0.0, Math.min(0.0, mob.getDeltaMovement().y), 0.0);
      mob.hasImpulse = true;
      return mob.position().subtract(was).horizontalDistance() > l * 0.35;
   }

   /** So far along where it looks. */
   final boolean go(double blocks) {
      Vec3 ahead = this.ahead(1.0).subtract(this.position());
      return drift(this, this.stage, ahead.x * blocks, ahead.z * blocks, this.getBbWidth() * 0.5 + 0.3, 1.2);
   }

   private void circle(ServerPlayer hunter, double pace, double in) {
      this.face(hunter.getX(), hunter.getZ(), 16.0F);
      double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
      dx /= l;
      dz /= l;
      if (!drift(this, this.stage, dx * in - dz * this.side * pace, dz * in + dx * this.side * pace, 0.8, 1.2)) {
         this.side = -this.side;
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.tickCount % 60 == 0 && this.getRandom().nextInt(3) == 0) {
         this.side = -this.side;
      }
      if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 4.0 && this.room(level, hunter)) {
         int next = this.choose(hunter, distance);
         if (next != 0) {
            this.mark = hunter;
            this.act(next);
            return;
         }
         this.stalk(hunter, Math.max(1.4, this.near() - 0.6), 1.0);
         return;
      }
      double wait = this.near() + 2.4;
      if (distance > wait + 2.0) {
         this.stalk(hunter, wait, 1.0);
      } else {
         this.circle(hunter, 0.08, distance < wait - 0.6 ? -0.08 : distance > wait + 0.8 ? 0.06 : 0.0);
      }
   }

   /** Manners: two at a time at one hunter. */
   final boolean room(ServerLevel level, ServerPlayer hunter) {
      int now = 0;
      for (GateS4Kin other : level.getEntitiesOfClass(GateS4Kin.class, this.getBoundingBox().inflate(22.0, 10.0, 22.0))) {
         if (other != this && other.isAlive() && other.act() >= FIRST && other.mark == hunter && !other.flag(OPEN)) {
            now++;
         }
      }
      return now < 2;
   }

   // ---------------------------------------------------------------- blows

   @Override
   protected final void attack(ServerLevel level, int act) {
      GateStage gate = this.gate();
      if (gate == null) {
         this.done(20);
      } else {
         if (this.age <= 1) {
            this.hit.clear();
         }
         this.play(level, gate, act);
      }
   }

   /** Faces whom it is for, and holds its feet still. */
   final void aim(float turn) {
      if (this.mark != null && this.mark.isAlive() && turn > 0) {
         this.face(this.mark.getX(), this.mark.getZ(), turn);
      }
      this.rest();
   }

   /** Lies open now; {@link #ends} closes it. */
   final void opens() {
      this.flag(OPEN, true);
      Fx.motes((ServerLevel)this.level(), this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.3, 0.02, GateS4.GOLD);
   }

   final void ends(int at) {
      if (this.age >= at) {
         this.flag(OPEN, false);
         this.done(16 + this.getRandom().nextInt(18));
      }
   }

   /** Everyone in a strip from here, once each: {@code hit} remembers them. A blow with a body: it can be parried. */
   static int strip(FloorMob mob, Vec3 from, float yaw, double length, double wide, float power, Set<UUID> hit) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      int many = 0;
      for (ServerPlayer player : mob.hunters(length + 16.0)) {
         double rx = player.getX() - from.x, rz = player.getZ() - from.z, along = rx * dx + rz * dz, off = Math.abs(rx * dz - rz * dx);
         if (along < -0.6 || along > length + 0.3 || off > wide / 2.0 + 0.3 || Math.abs(player.getY() - from.y) > 3.0 || hit != null && !hit.add(player.getUUID())) {
            continue;
         }
         if (Fight.hurt(player, mob.damageSources().mobAttack(mob), mob.power(power))) {
            Fight.throwBack(player, from.x, from.z, mob.throwing() * Math.min(1.1, 0.4 + power * 0.6), 0.36);
            many++;
         }
      }
      return many;
   }

   final void slash(double far, double high) {
      Vec3 at = this.ahead(far);
      Fx.slash((ServerLevel)this.level(), at.x, at.y + high, at.z, 2, 0.4, GateS4.GOLD);
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      this.struck = true;
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
         if (this.flag(OPEN)) {
            amount *= BARE;
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.2, 0.25, GateS4.GOLD);
         } else {
            float turned = this.turned(hunter);
            if (turned < 1.0F) {
               this.sound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.7F);
               Vec3 at = this.ahead(this.getBbWidth() * 0.5 + 0.4);
               Fx.shards((ServerLevel)this.level(), at.x, at.y + this.getBbHeight() * 0.55, at.z, 5, 0.2, 0.3, 0xC8C0D8);
               amount *= turned;
            }
         }
      }
      return super.hurt(source, amount);
   }

   /** What part of this hunter's blow gets through. */
   float turned(ServerPlayer hunter) {
      return 1.0F;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.SCULK_BLOCK_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SCULK_SHRIEKER_BREAK;
   }

   // ---------------------------------------------------------------- the six

   /** A louse as wide as a shield; its back is a scale like the others. */
   public static final class Underscale extends GateS4Kin {
      public static final int UP = FIRST, NIP = FIRST + 1;
      /** It runs under the scales until this tick at the latest, then comes up so many ticks later. */
      public static final int RUNS = 50, COMES = 20;
      private int went = -200, up;

      Underscale(EntityType<? extends Underscale> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "underscale";
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.0 && distance < 14.0 && this.tickCount - this.went > 130) {
            this.went = this.tickCount;
            return UP;
         }
         return distance < 2.4 ? NIP : 0;
      }

      @Override
      float turned(ServerPlayer hunter) {
         return this.flag(UNDER) ? 0.25F : 1.0F;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         if (act == NIP) {
            this.aim(this.age < 9 ? 16.0F : 0.0F);
            if (this.age == 6) {
               this.sound(SoundEvents.SILVERFISH_AMBIENT, 1.0F, 0.6F);
            }
            if (this.age > 9 && this.age <= 12) {
               this.go(0.22);
            }
            if (this.age == 12) {
               for (ServerPlayer player : this.hunters(6.0)) {
                  if (flat(this.getX(), this.getZ(), player) < 2.6 && this.off(player) < 45.0F && Math.abs(player.getY() - this.getY()) < 2.0 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))) {
                     Wounds.add(player, Wounds.Kind.BLEED, this, 1);
                  }
               }
               this.sound(SoundEvents.SILVERFISH_STEP, 1.2F, 0.5F);
            }
            this.ends(24);
            return;
         }
         if (this.age == 1) {
            this.up = 0;
            this.sound(SoundEvents.SCULK_BLOCK_BREAK, 1.4F, 0.7F);
         }
         if (this.age == 8) {
            this.flag(UNDER, true);
         }
         if (this.up == 0) {
            this.aim(0.0F);
            if (this.age > 8) {
               boolean near = this.mark == null || !this.mark.isAlive() || flat(this.getX(), this.getZ(), this.mark) < 0.9;
               if (!near) {
                  this.face(this.mark.getX(), this.mark.getZ(), 40.0F);
                  near = !this.go(0.34);
               }
               if (this.age % 4 == 0) {
                  level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, this.getBlockStateOn()), this.getX(), this.getY() + 0.3, this.getZ(), 6, 0.4, 0.1, 0.4, 0.02);
                  this.sound(SoundEvents.SILVERFISH_STEP, 0.7F, 0.6F);
               }
               if (near || this.age >= RUNS) {
                  this.up = this.age;
                  GateS4.mark(gate, this, this.position(), 1.6, COMES, 1.0F, () -> this.sound(SoundEvents.ANVIL_LAND, 0.5F, 1.4F));
               }
            }
            return;
         }
         this.rest();
         int since = this.age - this.up;
         if (since == COMES - 1) {
            this.flag(UNDER, false);
         }
         if (since == COMES + 3) {
            this.opens();
         }
         this.ends(this.up + COMES + 33);
      }

      /** For its art: ticks since it came up, below 0 before; it knows only its flags and its clock. */
      @Override
      protected void parried(ServerPlayer player) {
      }
   }

   /** One half of it lit and one not; two of them are one figure. */
   public static final class Halfshade extends GateS4Kin {
      public static final int CUT = FIRST, CHANGE = FIRST + 1;
      public static final int GOES = 14, CUTS = 26;
      private int changed = -200;

      Halfshade(EntityType<? extends Halfshade> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "halfshade";
      }

      private Halfshade brother(ServerLevel level) {
         Halfshade best = null;
         double least = 24.0 * 24.0;
         for (Halfshade other : level.getEntitiesOfClass(Halfshade.class, this.getBoundingBox().inflate(24.0, 8.0, 24.0))) {
            double far = other.distanceToSqr(this);
            if (other != this && other.isAlive() && !other.asleep() && other.act() < FIRST && far < least) {
               least = far;
               best = other;
            }
         }
         return best;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         // one before, one behind: whoever is not looked at comes nearer
         Halfshade other = this.brother(level);
         if (other != null && this.getId() > other.getId() && distance > 3.0 && distance < 12.0 && this.gap > 0) {
            Vec3 behind = hunter.position().add(hunter.position().subtract(other.position()).multiply(1, 0, 1).normalize().scale(4.0));
            if (behind.distanceToSqr(this.position()) > 2.0 && ground(this, this.stage, behind.x, behind.z, 2.0)) {
               if (this.tickCount % 8 == 0) {
                  this.getNavigation().moveTo(behind.x, behind.y, behind.z, 1.15);
               }
               return;
            }
         }
         super.fight(level, hunter, distance);
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (this.tickCount - this.changed > 140 && distance > 2.0 && distance < 11.0 && this.brother((ServerLevel)this.level()) != null) {
            this.changed = this.tickCount;
            return CHANGE;
         }
         return distance < 3.2 ? CUT : 0;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         if (act == CUT) {
            this.aim(this.age < 10 ? 16.0F : 0.0F);
            if (this.age > 9 && this.age <= 12) {
               this.go(0.3);
            }
            if (this.age == 13) {
               this.swing(3.0, 120.0F, 0.8F);
               this.slash(1.6, 1.4);
            }
            if (this.age == 18) {
               this.opens();
            }
            this.ends(36);
            return;
         }
         this.aim(this.age < CUTS - 3 ? 24.0F : 0.0F);
         if (this.age == 2) {
            this.sound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.2F, 0.7F);
         }
         if (this.age == GOES) {
            Halfshade other = this.brother(level);
            if (other != null) {
               Vec3 a = this.position(), b = other.position();
               Fx.motes(level, a.x, a.y + 1.2, a.z, 10, 0.3, 0.02, GateS4.SHADE);
               Fx.motes(level, b.x, b.y + 1.2, b.z, 10, 0.3, 0.02, GateS4.GOLD);
               this.teleportTo(b.x, b.y, b.z);
               other.teleportTo(a.x, a.y, a.z);
               other.changed = this.changed;
            }
            this.sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2F, 0.6F);
         }
         if (this.age > CUTS - 6 && this.age < CUTS && this.mark != null && flat(this.getX(), this.getZ(), this.mark) > 1.8) {
            this.go(0.5);
         }
         if (this.age == CUTS) {
            this.swing(3.2, 120.0F, 1.0F);
            this.slash(1.7, 1.4);
         }
         if (this.age == CUTS + 5) {
            this.opens();
         }
         this.ends(CUTS + 28);
      }
   }

   /** A wyrmling, all wing and mouth. */
   public static final class Gloamling extends GateS4Kin {
      public static final int SPIT = FIRST, STOOP = FIRST + 1;
      private double round;
      private int stooped = -200;
      private Vec3 to;

      Gloamling(EntityType<? extends Gloamling> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
      }

      @Override
      public String shape() {
         return "gloamling";
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         return 0;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         // it hangs in the wind, a little to the north of its hunter, and swings from side to side
         this.round += 0.045;
         Vec3 to = hunter.position().add(Math.sin(this.round + this.getId()) * 7.0, 4.6 + Math.sin(this.round * 2.1) * 0.9, -4.0 + Math.cos(this.round * 0.7 + this.getId()) * 5.0), way = to.subtract(this.position());
         double far = way.length();
         this.setDeltaMovement(way.scale(Math.min(0.46, far * 0.12) / Math.max(0.01, far)));
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         if (this.gap <= 0 && far < 5.0 && this.room(level, hunter)) {
            this.mark = hunter;
            boolean stoop = this.tickCount - this.stooped > 150 && this.getRandom().nextInt(2) == 0;
            if (stoop) {
               this.stooped = this.tickCount;
            }
            this.act(stoop ? STOOP : SPIT);
         }
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         if (act == SPIT) {
            this.aim(18.0F);
            if (this.age == 4) {
               this.sound(SoundEvents.BREEZE_INHALE, 0.9F, 1.4F);
            }
            if (this.age == 18 && this.mark != null) {
               Fight.hurl(this, this.position().add(this.ahead(0.9).subtract(this.position())).add(0, 0.5, 0), this.mark.position(), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 0.6F, this.power(0.6F), 1.4);
               this.sound(SoundEvents.LLAMA_SPIT, 1.2F, 0.6F);
            }
            this.ends(30);
            return;
         }
         if (this.age == 1) {
            this.to = null;
            if (this.mark == null) {
               this.done(20);
               return;
            }
            this.sound(SoundEvents.PHANTOM_SWOOP, 1.4F, 0.8F);
            double top = GateS4.ground(gate, Mth.floor(gate.x(this.mark.getX()) + 0.5), Mth.floor(gate.z(this.mark.getZ()) + 0.5));
            this.to = new Vec3(this.mark.getX(), top > -90 ? gate.world(0, top, 0).y : this.mark.getY(), this.mark.getZ());
            GateS4.mark(gate, this, this.to, 1.5, 22, 1.0F, () -> {
               this.setPos(this.to.x, this.to.y, this.to.z);
               this.sound(SoundEvents.ANVIL_LAND, 0.4F, 1.6F);
               this.opens();
            });
         }
         if (this.age <= 14) {
            this.face(this.to.x, this.to.z, 20.0F);
            this.setDeltaMovement(0.0, 0.07, 0.0);
         } else if (this.age <= 22) {
            this.setDeltaMovement(this.to.subtract(this.position()).scale(1.0 / Math.max(1, 23 - this.age)));
         } else {
            this.setDeltaMovement(0.0, this.age >= 50 ? 0.3 : 0.0, 0.0);
         }
         this.ends(52);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.PHANTOM_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.PHANTOM_DEATH;
      }
   }

   /** Who rode them once. The strap still holds. */
   public static final class Outrider extends GateS4Kin {
      public static final int HOOK = FIRST, HAUL = FIRST + 1;
      private int hooked = -200;

      Outrider(EntityType<? extends Outrider> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "outrider";
      }

      @Override
      float turned(ServerPlayer hunter) {
         return this.act() == REST && this.off(hunter) < 75.0F ? 0.25F : 1.0F;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.6 && distance < 7.0 && this.tickCount - this.hooked > 120) {
            this.hooked = this.tickCount;
            return HOOK;
         }
         return distance < 3.2 ? HAUL : 0;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         if (act == HOOK) {
            this.aim(this.age < 11 ? 14.0F : 0.0F);
            if (this.age == 9) {
               GateS4.lane(gate, this.position(), this.getYRot(), 7.0, 1.4, 9);
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.7F);
            }
            if (this.age == 18) {
               strip(this, this.position(), this.getYRot(), 7.0, 1.4, 0.6F, this.hit);
               this.slash(3.4, 1.2);
               for (ServerPlayer player : this.hunters(10.0)) {
                  if (this.hit.contains(player.getUUID()) && !player.isBlocking() && !GateS4Flight.holds(player)) {
                     Fight.fling(player, this.ahead(1.8), 0.6);
                  }
               }
            }
            this.ends(34);
            return;
         }
         this.aim(this.age < 8 ? 12.0F : 0.0F);
         if (this.age == 1) {
            GateS4.mark(gate, this, this.position(), 3.4, 20, 1.0F, null);
            this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
         }
         if (this.age == 20) {
            this.slash(2.4, 1.0);
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.6F);
         }
         if (this.age == 25) {
            this.opens();
         }
         this.ends(51);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_STAND_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.CHAIN_BREAK;
      }
   }

   /** Fat with light it has sucked out of the scales. {@link #form} is how many of its seams have burst, from 1. */
   public static final class Noonleech extends GateS4Kin {
      public static final int ROLL = FIRST, DRAW = FIRST + 1, SPILL = FIRST + 2, SEAM = FIRST + 3;
      public static final int ROLLS = 24, BITES = 44;
      /** How far it draws hunters to itself. */
      static final double PULL = 11.0;
      private int last;

      Noonleech(EntityType<? extends Noonleech> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "noonleech";
      }

      @Override
      double near() {
         return 3.6;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         int pick = this.getRandom().nextInt(3), next = distance > 5.0 && distance < 13.0 ? pick == 0 ? DRAW : ROLL : distance < 7.0 ? pick == 0 ? DRAW : SPILL : 0;
         next = next == this.last && next != 0 ? next == SPILL ? DRAW : next == DRAW && distance > 4.0 ? ROLL : SPILL : next;
         this.last = next;
         return next;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         int seams = 1 + Math.min(3, (int)((1.0F - this.getHealth() / this.getMaxHealth()) * 4.0F));
         if (this.isAlive() && !this.asleep() && seams > this.form() && this.act() != SEAM) {
            this.form(seams);
            this.act(SEAM);
         }
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         switch (act) {
            case ROLL -> {
               if (this.age <= ROLLS) {
                  this.aim(this.age < 14 ? 10.0F : 0.0F);
                  if (this.age == 1) {
                     this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.6F);
                  }
                  if (this.age == 13) {
                     GateS4.lane(gate, this.position(), this.getYRot(), 12.0, 3.0, 11);
                  }
                  return;
               }
               if (this.age <= ROLLS + 20) {
                  boolean went = this.go(0.62);
                  strip(this, this.position(), this.getYRot(), 1.8, 3.0, 1.3F, this.hit);
                  if (this.age % 4 == 0) {
                     this.sound(SoundEvents.RAVAGER_STEP, 1.2F, 0.6F);
                  }
                  if (!went) {
                     this.age = ROLLS + 20;
                  }
               } else {
                  this.rest();
                  if (this.age == ROLLS + 22) {
                     this.opens();
                  }
               }
               this.ends(ROLLS + 46);
            }
            case DRAW -> {
               this.aim(this.age < BITES - 4 ? 5.0F : 0.0F);
               if (this.age == 6) {
                  this.sound(SoundEvents.BREEZE_INHALE, 2.4F, 0.4F);
               }
               if (this.age % 3 == 0 && this.age > 8 && this.age < BITES) {
                  Vec3 at = this.ahead(4.0 + level.random.nextDouble() * 6.0), way = this.position().subtract(at);
                  level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, at.x + level.random.nextGaussian() * 2, at.y + 1, at.z + level.random.nextGaussian() * 2, 0, way.x, 0.2, way.z, 0.12);
               }
               if (this.age == BITES) {
                  this.swing(3.4, 110.0F, 1.2F);
                  this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.8F, 0.5F);
               }
               if (this.age == BITES + 5) {
                  this.opens();
               }
               this.ends(BITES + 32);
            }
            case SPILL -> {
               this.aim(6.0F);
               if (this.age == 4) {
                  this.sound(SoundEvents.PUFFER_FISH_BLOW_UP, 1.8F, 0.5F);
               }
               if (this.age == 6 || this.age == 13 || this.age == 20) {
                  ServerPlayer hunter = this.age == 6 ? this.mark : this.nearest();
                  if (hunter != null) {
                     GateS4.mark(gate, this, hunter.position(), 1.8, 24, 0.8F, null);
                     Vec3 at = hunter.position();
                     gate.after(24, () -> Fx.shards(level, at.x, at.y + 0.4, at.z, 16, 0.7, 0.35, GateS4.GOLD));
                  }
               }
               this.ends(56);
            }
            default -> {
               this.rest();
               if (this.age == 1) {
                  this.sound(SoundEvents.HONEY_BLOCK_BREAK, 2.0F, 0.5F);
                  this.opens();
               }
               if (this.age % 5 == 1) {
                  Fx.shards(level, this.getX(), this.getY() + 1.6, this.getZ(), 8, 0.8, 0.3, GateS4.GOLD);
               }
               this.ends(40);
            }
         }
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.HONEY_BLOCK_HIT;
      }
   }

   /** His cast skin. It has not noticed that it is empty. */
   public static final class Shed extends GateS4Kin {
      public static final int RING = FIRST, BILLOW = FIRST + 1, WHIP = FIRST + 2;
      public static final int CLOSES = 50, FALLS = 30;
      static final double WIDE = 3.4;
      private int ringed = -400, cuts;
      private Vec3 round;
      private float gapAt;
      private FloorProp coil;

      Shed(EntityType<? extends Shed> type, Level level) {
         super(type, level, BossEvent.BossBarColor.PURPLE);
      }

      @Override
      public String shape() {
         return "shed";
      }

      @Override
      double near() {
         return 3.4;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.0 && distance < 12.0 && this.tickCount - this.ringed > 260) {
            this.ringed = this.tickCount;
            return RING;
         }
         return distance < 8.0 && this.getRandom().nextInt(5) < 2 ? BILLOW : distance < 4.0 ? WHIP : 0;
      }

      /** How wide the ring still is, so many ticks after it began. */
      public static double wide(double t) {
         return t < 18 ? WIDE : Mth.clampedLerp(WIDE, 0.7, (t - 18.0) / (CLOSES - 18.0));
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         switch (act) {
            case RING -> this.ring(level, gate);
            case BILLOW -> {
               this.aim(this.age < 18 ? 9.0F : 0.0F);
               if (this.age == 2) {
                  this.sound(SoundEvents.BREEZE_INHALE, 2.0F, 0.5F);
               }
               if (this.age == 18) {
                  GateS4.lane(gate, this.position(), this.getYRot(), 9.0, 2.6, FALLS - 18);
               }
               if (this.age == FALLS) {
                  strip(this, this.position(), this.getYRot(), 9.0, 2.6, 1.4F, this.hit);
                  this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.5F);
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.6F);
                  this.opens();
               }
               this.ends(FALLS + 40);
            }
            default -> {
               this.aim(this.age < 10 ? 14.0F : 0.0F);
               if (this.age == 14) {
                  this.swing(4.0, 170.0F, 0.8F);
                  this.slash(2.4, 0.9);
               }
               if (this.age == 18) {
                  this.opens();
               }
               this.ends(34);
            }
         }
      }

      private void ring(ServerLevel level, GateStage gate) {
         this.rest();
         if (this.age == 1) {
            this.round = this.mark != null ? this.mark.position() : this.position();
            this.cuts = 0;
            // its tail end lies low on the far side from where it began
            this.gapAt = (float)Math.toDegrees(Math.atan2(this.round.z - this.getZ(), this.round.x - this.getX()));
            this.coil = gate.prop("coil", gate.x(this.round.x), gate.y(this.round.y) + 0.02, gate.z(this.round.z), this.gapAt, 0);
            this.coil.passing(CLOSES + 12);
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 0.6F);
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.4F);
         }
         double wide = wide(this.age);
         if (this.age > 12 && this.age < CLOSES) {
            for (ServerPlayer player : this.hunters(16.0)) {
               double far = flat(this.round.x, this.round.z, player), up = player.getY() - this.round.y;
               double at = Math.toDegrees(Math.atan2(player.getZ() - this.round.z, player.getX() - this.round.x));
               if (Math.abs(far - wide) < 0.6 && up < 1.0 && up > -1.5 && Math.abs(Mth.wrapDegrees(at - this.gapAt)) > 32.0 && this.hit.add(player.getUUID()) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F))) {
                  Fight.fling(player, this.round, 0.4);
               }
            }
         }
         if (this.age % 10 == 5 && this.age < CLOSES) {
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.5F + this.age * 0.01F);
         }
         if (this.age == CLOSES) {
            this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
            for (ServerPlayer player : this.hunters(16.0)) {
               if (flat(this.round.x, this.round.z, player) < wide(CLOSES - 14) && Math.abs(player.getY() - this.round.y) < 2.0) {
                  Fight.hurt(player, Fight.area(this), this.power(1.4F));
               }
            }
         }
         if (this.age == CLOSES + 8 && ground(this, this.stage, this.round.x, this.round.z, 3.0)) {
            this.teleportTo(this.round.x, this.round.y, this.round.z);
         }
         if (this.age == CLOSES + 12) {
            this.opens();
         }
         this.ends(CLOSES + 34);
      }

      /** Cut through: three blows and the ring is no ring. */
      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean did = super.hurt(source, amount);
         if (did && this.act() == RING && this.age < CLOSES && source.getEntity() instanceof ServerPlayer && ++this.cuts >= 3) {
            if (this.coil != null) {
               this.coil.state(1);
               this.coil.passing(16);
            }
            this.sound(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 2.0F, 0.6F);
            this.age = CLOSES + 11;
            if (ground(this, this.stage, this.round.x, this.round.z, 3.0)) {
               this.teleportTo(this.round.x, this.round.y, this.round.z);
            }
         }
         return did;
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_EQUIP_LEATHER.value();
      }
   }
}
