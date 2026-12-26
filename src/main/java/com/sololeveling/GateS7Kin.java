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
 * What the fire of gate s7 made of what was in the houses (docs/gates/s7-burning-minute.md, section 4). No more than two attack
 * one hunter at once. The two great ones are in {@link GateS7Elites}.
 */
public abstract class GateS7Kin extends FloorMob {
   /** Flags its art sees: it lies open; its doors stand wide. */
   public static final int OPEN = 0, WIDE = 1;
   private static final float BARE = 1.5F;
   private int side = 1;
   private boolean struck;
   ServerPlayer mark;
   final Set<UUID> hit = new HashSet<>();

   GateS7Kin(EntityType<? extends GateS7Kin> type, Level level) {
      super(type, level);
   }

   GateS7Kin(EntityType<? extends GateS7Kin> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   static List<String> names() {
      return List.of("firedog", "flueswift", "pailman", "firehook", "inglenook", "weathercock");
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
      this.sound(SoundEvents.FIRECHARGE_USE, 0.8F, 1.4F);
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
         this.flag(WIDE, false);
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
      double top = GateS7.ground(gate, stage.x(wx), stage.z(wz)), here = stage.y(mob.getY());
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
      for (GateS7Kin other : level.getEntitiesOfClass(GateS7Kin.class, this.getBoundingBox().inflate(22.0, 10.0, 22.0))) {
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
      Fx.motes((ServerLevel)this.level(), this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.3, 0.02, GateS7.FIRE);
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
      Fx.slash((ServerLevel)this.level(), at.x, at.y + high, at.z, 2, 0.4, GateS7.FIRE);
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      this.struck = true;
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
         if (this.flag(OPEN)) {
            amount *= BARE;
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.2, 0.25, GateS7.FIRE);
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
      return SoundEvents.CHAIN_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.GLASS_BREAK;
   }

   /** The iron hound that logs lie on in the hearth, with its log. */
   public static final class Firedog extends GateS7Kin {
      public static final int LEAP = FIRST, SNAP = FIRST + 1;
      public static final int GOES = 14, LANDS = 21;
      private int leapt = -200;

      Firedog(EntityType<? extends Firedog> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "firedog";
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.2 && distance < 8.0 && this.tickCount - this.leapt > 90) {
            this.leapt = this.tickCount;
            return LEAP;
         }
         return distance < 2.6 ? SNAP : 0;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         if (act == SNAP) {
            this.aim(this.age < 9 ? 18.0F : 0.0F);
            if (this.age > 9 && this.age <= 12) {
               this.go(0.24);
            }
            if (this.age == 12) {
               this.swing(2.4, 90.0F, 0.6F);
               this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.2F, 1.3F);
            }
            this.ends(24);
            return;
         }
         this.aim(this.age < 9 ? 20.0F : 0.0F);
         if (this.age == 1) {
            this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.6F);
         }
         if (this.age == 6) {
            GateS7.lane(gate, this.position(), this.mark == null ? this.getYRot() : this.toward(this.mark), 7.0, 1.6, 10);
         }
         if (this.age > GOES && this.age <= LANDS) {
            this.go(0.95);
            strip(this, this.position(), this.getYRot(), 1.4, 1.6, 1.0F, this.hit);
            this.burns();
            Fx.motes(level, this.getX(), this.getY() + 0.8, this.getZ(), 3, 0.3, 0.02, GateS7.FIRE);
         }
         if (this.age == LANDS + 1) {
            this.sound(SoundEvents.ANVIL_LAND, 0.4F, 1.5F);
            this.opens();
         }
         this.ends(LANDS + 25);
      }
   }

   /** Which way a hunter is from here. */
   final float toward(ServerPlayer hunter) {
      return (float)(Mth.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
   }

   /** Whom this attack has just struck burns, once each. */
   private final Set<UUID> burnt = new HashSet<>();

   final void burns() {
      if (this.hit.isEmpty()) {
         this.burnt.clear();
         return;
      }
      for (ServerPlayer player : this.hunters(16.0)) {
         if (this.hit.contains(player.getUUID()) && this.burnt.add(player.getUUID()) && !player.isBlocking()) {
            Wounds.add(player, Wounds.Kind.BURN, this, 1);
         }
      }
   }

   /** A bird of soot. It leaves sparks behind it, and they all catch at once. */
   public static final class Flueswift extends GateS7Kin {
      public static final int TRAIL = FIRST, PECK = FIRST + 1;
      public static final int FLIES = 22, CATCHES = 38;
      private double round;
      private int trailed = -200;
      private Vec3 from, to;

      Flueswift(EntityType<? extends Flueswift> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
      }

      @Override
      public String shape() {
         return "flueswift";
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         return 0;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.round += 0.05;
         Vec3 to = hunter.position().add(Math.cos(this.round + this.getId()) * 5.5, 4.0 + Math.sin(this.round * 2.3) * 0.8, Math.sin(this.round + this.getId()) * 5.5), way = to.subtract(this.position());
         double far = way.length();
         this.setDeltaMovement(way.scale(Math.min(0.5, far * 0.13) / Math.max(0.01, far)));
         this.face(this.getX() + way.x, this.getZ() + way.z, 16.0F);
         if (this.gap <= 0 && far < 5.0 && this.room(level, hunter)) {
            this.mark = hunter;
            boolean trail = this.tickCount - this.trailed > 170;
            if (trail) {
               this.trailed = this.tickCount;
            }
            this.act(trail ? TRAIL : PECK);
         }
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         Vec3 at = this.mark == null ? this.ahead(4.0) : this.mark.position();
         if (act == TRAIL) {
            if (this.age == 1) {
               // over its hunter and on, low, from this side to the other
               Vec3 way = at.subtract(this.position()).multiply(1, 0, 1);
               way = way.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : way.normalize();
               double top = GateS7.ground(gate, gate.x(at.x), gate.z(at.z)), y = top > -90 ? gate.world(0, top, 0).y : at.y;
               this.from = new Vec3(at.x, y, at.z).subtract(way.scale(6.0));
               this.to = this.from.add(way.scale(12.0));
               this.sound(SoundEvents.PHANTOM_SWOOP, 1.2F, 1.4F);
            }
            if (this.from == null) {
               this.done(20);
               return;
            }
            this.face(this.to.x, this.to.z, 40.0F);
            Vec3 high = new Vec3(0, 1.7, 0);
            if (this.age <= 10) {
               this.setDeltaMovement(this.from.add(high).subtract(this.position()).scale(1.0 / Math.max(1, 11 - this.age)));
            } else if (this.age <= FLIES) {
               this.setDeltaMovement(this.to.add(high).subtract(this.position()).scale(1.0 / Math.max(1, FLIES + 1 - this.age)));
            } else {
               this.setDeltaMovement(0.0, 0.09, 0.0);
            }
            if (this.age == 12) {
               float yaw = (float)(Mth.atan2(this.to.z - this.from.z, this.to.x - this.from.x) * Mth.RAD_TO_DEG) - 90.0F;
               GateS7.strip(gate, this.from.lerp(this.to, 0.5), yaw, 6.0, 2.4, CATCHES - 12);
            }
            if (this.age == CATCHES) {
               float yaw = (float)(Mth.atan2(this.to.z - this.from.z, this.to.x - this.from.x) * Mth.RAD_TO_DEG) - 90.0F;
               strip(this, this.from, yaw, 12.0, 2.4, 0.8F, this.hit);
               this.sound(SoundEvents.FIRECHARGE_USE, 1.4F, 1.0F);
            }
            this.ends(CATCHES + 8);
            return;
         }
         if (this.age == 1) {
            double top = GateS7.ground(gate, gate.x(at.x), gate.z(at.z));
            this.to = new Vec3(at.x, top > -90 ? gate.world(0, top, 0).y : at.y, at.z);
            this.sound(SoundEvents.PHANTOM_AMBIENT, 1.2F, 1.6F);
            GateS7.mark(gate, this, this.to, 1.4, 22, 0.9F, () -> {
               this.setPos(this.to.x, this.to.y, this.to.z);
               this.sound(SoundEvents.DECORATED_POT_HIT, 1.4F, 0.8F);
               this.opens();
            });
         }
         if (this.to == null) {
            this.done(20);
            return;
         }
         if (this.age <= 14) {
            this.face(this.to.x, this.to.z, 24.0F);
            this.setDeltaMovement(0.0, 0.08, 0.0);
         } else if (this.age <= 22) {
            this.setDeltaMovement(this.to.subtract(this.position()).scale(1.0 / Math.max(1, 23 - this.age)));
         } else {
            this.setDeltaMovement(0.0, this.age >= 46 ? 0.3 : 0.0, 0.0);
         }
         this.ends(48);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.DECORATED_POT_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.DECORATED_POT_SHATTER;
      }
   }

   /** What is left of the bucket line. It has not noticed that it is too late. */
   public static final class Pailman extends GateS7Kin {
      public static final int THROW = FIRST, YOKE = FIRST + 1;

      Pailman(EntityType<? extends Pailman> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "pailman";
      }

      @Override
      double near() {
         return 6.5;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         return distance < 3.2 ? YOKE : distance < 13.0 ? THROW : 0;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         if (act == THROW) {
            this.aim(this.age < 15 ? 16.0F : 0.0F);
            if (this.age == 4) {
               this.sound(SoundEvents.BUCKET_FILL, 1.2F, 0.7F);
            }
            if (this.age == 18) {
               Vec3 to = this.mark == null ? this.ahead(6.0) : this.mark.position();
               Fight.hurl(this, this.ahead(0.9).add(0, 1.5, 0), to, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 0.7F, this.power(0.6F), 1.5, Wounds.Kind.FROST);
               this.sound(SoundEvents.BUCKET_EMPTY, 1.4F, 0.8F);
            }
            this.ends(34);
            return;
         }
         this.aim(this.age < 8 ? 12.0F : 0.0F);
         if (this.age == 1) {
            GateS7.mark(gate, this, this.position(), 3.0, 20, 1.0F, null);
            this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
         }
         if (this.age == 20) {
            this.slash(1.6, 0.8);
            this.sound(SoundEvents.GENERIC_SPLASH, 1.0F, 1.2F);
         }
         if (this.age == 26) {
            this.opens();
         }
         this.ends(52);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_EQUIP_LEATHER.value();
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.BUCKET_EMPTY;
      }
   }

   /** Roof beams that got up and took the long hook with them. */
   public static final class Firehook extends GateS7Kin {
      public static final int HOOK = FIRST, PULL = FIRST + 1;
      public static final int LANDS = 32;
      private int hooked = -200, pulled = -200;

      Firehook(EntityType<? extends Firehook> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "firehook";
      }

      @Override
      double near() {
         return 3.4;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.4 && distance < 7.4 && this.tickCount - this.hooked > 110) {
            this.hooked = this.tickCount;
            return HOOK;
         }
         if (distance < 9.0 && this.tickCount - this.pulled > 80) {
            this.pulled = this.tickCount;
            return PULL;
         }
         return 0;
      }

      @Override
      void play(ServerLevel level, GateStage gate, int act) {
         if (act == HOOK) {
            this.aim(this.age < 9 ? 14.0F : 0.0F);
            if (this.age == 9) {
               GateS7.lane(gate, this.position(), this.getYRot(), 7.0, 1.4, 9);
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.7F);
            }
            if (this.age == 18) {
               strip(this, this.position(), this.getYRot(), 7.0, 1.4, 0.6F, this.hit);
               this.slash(3.4, 1.2);
               for (ServerPlayer player : this.hunters(10.0)) {
                  if (this.hit.contains(player.getUUID()) && !player.isBlocking()) {
                     Fight.fling(player, this.ahead(1.8), 0.6);
                  }
               }
            }
            this.ends(34);
            return;
         }
         this.aim(this.age < 16 ? 10.0F : 0.0F);
         if (this.age == 4) {
            this.sound(SoundEvents.LADDER_STEP, 1.8F, 0.5F);
         }
         if (this.age == 10) {
            Vec3 at = this.mark == null ? this.ahead(5.0) : this.mark.position();
            GateS7.mark(gate, this, at, 2.6, LANDS - 10, 1.3F, () -> {
               this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0.8F, 0.6F);
               Fx.shards(level, at.x, at.y + 0.6, at.z, 20, 1.0, 0.35, GateS7.FIRE);
               level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState()), at.x, at.y + 0.5, at.z, 40, 1.0, 0.5, 1.0, 0.1);
            });
            // it comes from above: a beam, burning
            gate.prop("beam", gate.x(at.x), gate.y(at.y), gate.z(at.z), this.getYRot(), LANDS - 10).passing(LANDS + 14);
         }
         if (this.age == LANDS + 4) {
            this.opens();
         }
         this.ends(LANDS + 32);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOD_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.WOOD_BREAK;
      }
   }
}
