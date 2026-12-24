package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The three who hold the Admitting Hall: the Waiting, the Clerk and the Porter. */
public final class Floor01Mobs {
   /** The Waiting. */
   public static final int REACH = FloorMob.FIRST, FALL = FloorMob.FIRST + 1;
   /** The Clerk. */
   public static final int STAMP = FloorMob.FIRST, SLIPS = FloorMob.FIRST + 1, HAND = FloorMob.FIRST + 2;
   /** The Porter. CRASH is what a pillar does to him, SKID a run that met nothing. */
   public static final int RUN = FloorMob.FIRST, SHOULDER = FloorMob.FIRST + 1, BELT = FloorMob.FIRST + 2, PUSH = FloorMob.FIRST + 3, CRASH = FloorMob.FIRST + 4, SKID = FloorMob.FIRST + 5;
   /** How far apart the three slips fly, in degrees, and how fast, in blocks a tick. */
   public static final float FAN = 13.0F, SLIP_SPEED = 0.75F, PUSH_SPEED = 0.8F;
   /** From the porter's middle to the front of his trolley. */
   private static final double TROLLEY = 3.4;
   private static final int GOLD = 0xFFD060;

   /** How high the i-th sheet starts when a clerk comes apart, in sixteenths. */
   public static int leaf(int i) {
      return 8 + i * 5 % 14 * 2;
   }

   private Floor01Mobs() {
   }

   /** What the three share: they turn to whoever woke them, and none stays stuck. */
   abstract static class Own extends FloorMob {
      private Vec3 start, last = Vec3.ZERO;
      private int stuck;

      Own(EntityType<? extends Own> type, Level level) {
         super(type, level);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.start == null) {
            this.start = this.position();
         }
         if (this.act() == WAKE && this.age > this.turns()) {
            ServerPlayer hunter = this.nearest();
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
         }
      }

      /** The tick of its waking at which it turns round. */
      int turns() {
         return 14;
      }

      Vec3 start() {
         return this.start == null ? this.position() : this.start;
      }

      /** Called while it wants to get somewhere: a hop after 2 seconds on one spot, its first place after 6. */
      void unstick(double distance, double near) {
         if (this.tickCount % 20 != 0) {
            return;
         }
         this.stuck = distance > near && this.position().distanceToSqr(this.last) < 0.25 ? this.stuck + 1 : 0;
         this.last = this.position();
         if (this.stuck == 2 || this.stuck == 4) {
            this.lunge(0.3, 0.44);
         } else if (this.stuck >= 6 && this.start != null) {
            this.stuck = 0;
            this.teleportTo(this.start.x, this.start.y, this.start.z);
         }
      }

      /** The sign of a blow that can be parried. */
      void flash(ServerLevel level, double ahead, double up, double aside) {
         double a = Math.toRadians(this.getYRot());
         double x = this.getX() - Math.sin(a) * ahead - Math.cos(a) * aside, z = this.getZ() + Math.cos(a) * ahead - Math.sin(a) * aside;
         Fx.shards(level, x, this.getY() + up, z, 9, 0.12, 0.1, GOLD);
         level.playSound(null, x, this.getY() + up, z, SoundEvents.AMETHYST_CLUSTER_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.6F);
      }

      /** Hits everyone in a lane before it, once each. {@code parried}: whether a weapon can turn it aside. */
      void sweep(double from, double to, double half, float power, boolean parried, Set<UUID> struck, double fling) {
         double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a);
         for (ServerPlayer player : this.hunters(to + 6.0)) {
            double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), on = dx * fx + dz * fz, off = dx * fz - dz * fx;
            if (on < from || on > to || Math.abs(off) > half + 0.3 || Math.abs(player.getY() - this.getY()) > 2.4 || !struck.add(player.getUUID())) {
               continue;
            }
            boolean hit = parried ? player.hurt(this.damageSources().mobAttack(this), this.power(power)) : this.burnt(player, power);
            if (hit && fling > 0.0) {
               double s = off >= 0 ? 1 : -1;
               player.setDeltaMovement(fx * fling * 0.6 + fz * s * fling * 0.5, 0.34, fz * fling * 0.6 - fx * s * fling * 0.5);
               player.hurtMarked = true;
            }
         }
      }

      /** Free ground ahead for something this wide, up to {@code most} blocks. */
      double free(double wide, double from, double most) {
         double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a);
         for (double d = from; d < most; d += 0.4) {
            double x = this.getX() + fx * d, z = this.getZ() + fz * d;
            if (!this.level().noBlockCollision(this, new AABB(x - wide / 2, this.getY() + 0.1, z - wide / 2, x + wide / 2, this.getY() + 1.6, z + wide / 2))) {
               return d;
            }
         }
         return most;
      }

      FloorProp put(String shape, double x, double y, double z, float yaw, int state, int ticks) {
         return this.stage == null ? null : this.stage.prop(shape, this.stage.x(x), this.stage.y(y), this.stage.z(z), yaw, state).passing(ticks);
      }

      @Override
      protected SoundEvent getAmbientSound() {
         return null;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_STAND_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.WOOL_BREAK;
      }
   }

   // ---------------------------------------------------------------- the Waiting

   /** Sits until called, stands, and comes on: a slow blow to parry, and its whole length thrown forward. */
   public static final class Waiting extends Own {
      private final Set<UUID> struck = new HashSet<>();
      private int fell;

      public Waiting(EntityType<? extends Waiting> type, Level level) {
         super(type, level);
      }

      /** Four of them, by coat and hat ({@link #form}). */
      @Override
      public String shape() {
         return "waiting" + Math.clamp(this.form(), 1, 4);
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected void woken(ServerLevel level) {
         // always these two, one after the other, and never for anything else: something is standing up
         this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 1.9F);
         if (this.stage != null) {
            this.stage.after(10, () -> this.sound(SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.7F));
            this.stage.after(14, () -> this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.2F, 0.5F));
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.fell > 0) {
            this.fell--;
         }
         // two may strike at once; the others stand off
         List<Waiting> near = level.getEntitiesOfClass(Waiting.class, this.getBoundingBox().inflate(9.0), w -> w != this && w.isAlive() && w.act() >= FIRST && w.age < 24);
         boolean wait = near.size() >= 2;
         this.stalk(hunter, wait ? 4.2 : 2.0, 1.0);
         this.unstick(distance, 4.6);
         if (this.gap > 0 || wait) {
            return;
         }
         if (distance < 2.7 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            this.act(REACH);
         } else if (this.fell <= 0 && distance > 3.8 && distance < 6.6 && this.hasLineOfSight(hunter)) {
            this.act(FALL);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == REACH) {
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 0.9F, 1.3F);
            } else if (this.age == 10) {
               this.flash(level, -0.3, 1.5, 0.6);
               this.flash(level, -0.3, 1.5, -0.6);
            } else if (this.age == 17) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
               this.swing(2.8, 80.0F, 1.0F);
            } else if (this.age >= 30) {
               this.done(50);
            }
            return;
         }
         if (hunter != null && this.age < 14) {
            this.face(hunter.getX(), hunter.getZ(), 8.0F);
         }
         if (this.age == 1) {
            this.struck.clear();
            this.fell = 140;
         }
         if (this.age < 20 && this.age % 4 == 1) {
            this.sound(SoundEvents.CHAIN_HIT, 0.9F, 1.6F + this.age * 0.02F);
         }
         if (this.age == 12) {
            this.flash(level, 0.5, 2.0, 0.0);
         }
         if (this.age == 20) {
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.6F);
            this.lunge(0.75, 0.2);
         }
         if (this.age >= 21 && this.age <= 27) {
            this.sweep(-0.4, 2.3, 0.8, 1.3F, true, this.struck, 0.0);
         }
         if (this.age == 27) {
            this.sound(SoundEvents.PLAYER_BIG_FALL, 1.0F, 0.7F);
            level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.3, this.getZ(), 30, 0.8, 0.1, 0.8, 0.0);
         }
         if (this.age >= 70) {
            this.done(26);
         }
      }

      @Override
      protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
         this.playSound(SoundEvents.WOOL_STEP, 0.5F, 0.8F);
         this.playSound(SoundEvents.CHAIN_STEP, 0.25F, 1.9F);
      }
   }

   // ---------------------------------------------------------------- the Clerk

   /** Keeps its distance and stamps; must be gone after. */
   public static final class Clerk extends Own {
      private int close, stamp, slips;
      private double[] far = new double[3];
      private Vec3 from = Vec3.ZERO;
      private float aim;
      private final Set<UUID> struck = new HashSet<>();

      public Clerk(EntityType<? extends Clerk> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "clerk";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      int turns() {
         return 22;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.COPPER_BULB_TURN_ON, 1.4F, 0.7F);
         if (this.stage != null) {
            this.stage.after(12, () -> this.sound(SoundEvents.VILLAGER_NO, 1.0F, 0.5F));
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.stamp > 0) {
            this.stamp--;
         }
         if (this.slips > 0) {
            this.slips--;
         }
         this.close = distance < 4.0 ? this.close + 1 : 0;
         boolean cornered = this.close > 40 || this.position().distanceTo(this.start()) > 26.0;
         if (distance < 8.0 && !cornered) {
            if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               // away from the hunter, but never out of its own part of the hall
               Vec3 off = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize(), home = this.start().subtract(this.position()).multiply(1, 0, 1);
               Vec3 to = this.position().add(off.scale(4.0)).add(home.length() > 10.0 ? home.normalize().scale(2.5) : Vec3.ZERO);
               if (!this.getNavigation().moveTo(to.x, to.y, to.z, 0.7)) {
                  Vec3 side = new Vec3(-off.z, 0, off.x).scale(this.tickCount / 60 % 2 == 0 ? 4.0 : -4.0);
                  this.getNavigation().moveTo(this.getX() + side.x, this.getY(), this.getZ() + side.z, 0.7);
               }
            }
         } else if (distance > 14.0 && this.position().distanceTo(this.start()) < 24.0) {
            this.stalk(hunter, 13.0, 0.9);
            this.unstick(distance, 15.0);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance < 3.0 && (this.close > 14 || cornered)) {
            this.act(HAND);
         } else if (this.stamp <= 0 && distance < 22.0 && (this.stage == null || this.stage.memory.getOrDefault("stamps", 0) < 2)) {
            this.act(STAMP);
         } else if (this.slips <= 0 && distance < 17.0 && distance > 3.5 && this.hasLineOfSight(hunter)) {
            this.act(SLIPS);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case STAMP -> {
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 1) {
                  this.stamp = 90;
                  this.sound(SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.6F);
               } else if (this.age == 12) {
                  this.sound(SoundEvents.PISTON_EXTEND, 1.6F, 0.6F);
                  Vec3 at = hunter == null ? this.ahead(4.0) : hunter.position();
                  this.stamped(level, at.x, hunter == null || !hunter.onGround() ? this.ground(at) : at.y, at.z);
               } else if (this.age >= 26) {
                  this.done(22);
               }
            }
            case SLIPS -> {
               if (hunter != null && this.age < 15) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 1) {
                  this.slips = 110;
                  this.sound(SoundEvents.SHEEP_SHEAR, 1.4F, 0.5F);
               } else if (this.age == 16) {
                  this.sound(SoundEvents.BOOK_PAGE_TURN, 2.0F, 1.5F);
                  this.aim = this.getYRot();
                  this.from = this.position();
                  this.struck.clear();
                  int state = 0;
                  for (int i = 0; i < 3; i++) {
                     Vec3 a = this.from.add(0, 1.5, 0), d = this.along(i);
                     HitResult hit = level.clip(new ClipContext(a, a.add(d.scale(18.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                     this.far[i] = hit.getType() == HitResult.Type.MISS ? 18.0 : hit.getLocation().distanceTo(a);
                     state |= Math.clamp((int)Math.round(this.far[i]), 1, 31) << i * 5;
                  }
                  this.put("slips", this.getX(), this.getY(), this.getZ(), this.aim, state, 32);
               }
               if (this.age > 16 && this.age <= 42) {
                  this.fly();
               }
               if (this.age >= 42) {
                  this.done(18);
               }
            }
            default -> {
               if (hunter != null && this.age < 11) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.0F, 0.8F);
               } else if (this.age == 8) {
                  this.flash(level, 0.1, 2.5, 0.5);
               } else if (this.age == 15) {
                  this.sound(SoundEvents.ANVIL_LAND, 0.5F, 1.4F);
                  this.swing(2.6, 90.0F, 0.8F);
               } else if (this.age >= 28) {
                  this.close = 0;
                  this.done(40);
               }
            }
         }
      }

      private Vec3 along(int slip) {
         double a = Math.toRadians(this.aim + (slip - 1) * FAN);
         return new Vec3(-Math.sin(a), 0, Math.cos(a));
      }

      /** The slips go on their way: the art draws them from the same numbers. */
      private void fly() {
         double on = (this.age - 16) * SLIP_SPEED;
         for (int i = 0; i < 3; i++) {
            if (on > this.far[i]) {
               continue;
            }
            Vec3 at = this.from.add(this.along(i).scale(on));
            for (ServerPlayer player : this.hunters(26.0)) {
               if (Math.hypot(player.getX() - at.x, player.getZ() - at.z) < 0.75 && player.getY() < at.y + 2.0 && player.getY() + 1.8 > at.y + 1.0) {
                  this.far[i] = 0.0;
                  player.invulnerableTime = 0;
                  this.burnt(player, 0.5F);
                  break;
               }
            }
         }
      }

      private double ground(Vec3 at) {
         HitResult hit = this.level().clip(new ClipContext(at.add(0, 0.5, 0), at.add(0, -6.0, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return hit.getType() == HitResult.Type.MISS ? this.getY() : hit.getLocation().y;
      }

      /** A red square; 24 ticks later the great stamp comes down on it out of the dark. */
      private void stamped(ServerLevel level, double x, double y, double z) {
         if (this.stage == null) {
            this.mark(x, y, z, 1.6, 24, 1.6F, 0xFF4030, null);
            return;
         }
         FloorStage on = this.stage;
         this.put("stamp", x, y + 0.02, z, 0.0F, 0, 48);
         on.memory.merge("stamps", 1, Integer::sum);
         on.after(24, () -> {
            on.memory.merge("stamps", -1, Integer::sum);
            level.playSound(null, x, y, z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.5F);
            level.playSound(null, x, y, z, SoundEvents.PISTON_CONTRACT, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
            level.sendParticles(ParticleTypes.SQUID_INK, x, y + 0.2, z, 26, 1.2, 0.05, 1.2, 0.05);
            if (on.won) {
               return;
            }
            for (ServerPlayer player : on.hunters()) {
               if (Math.abs(player.getX() - x) < 1.75 && Math.abs(player.getZ() - z) < 1.75 && player.getY() > y - 1.0 && player.getY() < y + 3.0) {
                  this.burnt(player, 1.6F);
               }
            }
            if (Math.abs(on.y(y)) < 0.3) {
               Floor01.spill(on, on.x(x), on.z(z));
            }
         });
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.BOOK_PUT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.CHAIN_BREAK;
      }

      @Override
      protected void tickDeath() {
         super.tickDeath();
         if (this.level() instanceof ServerLevel level) {
            if (this.deathTime == 3) {
               this.sound(SoundEvents.COPPER_BULB_TURN_OFF, 1.4F, 0.6F);
            }
            if (this.deathTime % 8 == 4) {
               this.sound(SoundEvents.BOOK_PAGE_TURN, 0.8F, 0.7F + this.deathTime * 0.01F);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Porter

   /** Runs his trolley down any clear lane; the room is what stops him. Below half health he fights with his belts. */
   public static final class Porter extends Own {
      private final Set<UUID> struck = new HashSet<>();
      private double lane, gone;
      private boolean wall;
      private int run = 40;
      private float aim;

      public Porter(EntityType<? extends Porter> type, Level level) {
         super(type, level);
      }

      /** Form 1 pushes his trolley, form 2 has let go of it. */
      @Override
      public String shape() {
         return "porter";
      }

      @Override
      protected int waking() {
         return 36;
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      int turns() {
         return 20;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.5F);
         if (this.stage != null) {
            this.stage.after(16, () -> this.sound(SoundEvents.MINECART_RIDING, 0.8F, 1.6F));
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.run > 0) {
            this.run--;
         }
         if (this.form() == 1 && this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.act(PUSH);
            return;
         }
         this.stalk(hunter, 2.4, this.form() == 1 ? 0.9 : 1.15);
         this.unstick(distance, 5.0);
         if (this.tickCount % 24 == 0 && this.form() == 1 && !this.getNavigation().isDone()) {
            this.sound(SoundEvents.MINECART_INSIDE, 0.35F, 1.7F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance < 3.1) {
            this.act(this.form() == 2 && this.random.nextBoolean() ? BELT : SHOULDER);
         } else if (this.form() == 2 && distance < 5.8) {
            this.act(BELT);
         } else if (this.form() == 1 && this.run <= 0 && distance > 5.0 && distance < 38.0 && Math.abs(hunter.getY() - this.getY()) < 1.2) {
            // only down a clear line of ten blocks or more
            float yaw = this.getYRot();
            this.setYRot((float)Math.toDegrees(Math.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX())) - 90.0F);
            double clear = this.free(1.4, 0.8, 42.0);
            this.setYRot(yaw);
            if (clear > 10.0) {
               this.act(RUN);
            } else {
               this.run = 20;
            }
         }
      }

      private void lane(ServerLevel level, int ticks) {
         this.aim = this.getYRot();
         double clear = this.free(1.4, 0.8, 40.0);
         this.wall = clear < 40.0;
         this.lane = clear;
         this.put("lane", this.getX(), this.getY() + 0.02, this.getZ(), this.aim, Math.clamp((int)Math.ceil(clear), 2, 42), ticks);
      }

      private void hold() {
         this.setYRot(this.aim);
         this.yBodyRot = this.aim;
         this.setYHeadRot(this.aim);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case RUN -> {
               if (this.age <= 8 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 30.0F);
               }
               if (this.age == 1) {
                  this.run = 160;
                  this.struck.clear();
                  this.gone = 0;
                  this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
               }
               if (this.age == 8) {
                  this.lane(level, 34);
               }
               if (this.age % 5 == 0 && this.age < 36) {
                  this.sound(SoundEvents.GRINDSTONE_USE, 0.8F, 1.2F + this.age * 0.02F);
               }
               if (this.age < 36) {
                  if (this.age >= 8) {
                     this.hold();
                  }
                  return;
               }
               this.hold();
               // the lane that was shown is the lane that is run
               double left = this.lane - TROLLEY - this.gone;
               if (left <= 0.0) {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                  this.crash(level);
                  return;
               }
               double speed = Math.min(0.7, left + 0.05), a = Math.toRadians(this.aim);
               this.setDeltaMovement(-Math.sin(a) * speed, this.getDeltaMovement().y, Math.cos(a) * speed);
               this.hasImpulse = true;
               this.gone += speed;
               this.sweep(-0.6, TROLLEY + 0.5, 1.2, 3.0F, false, this.struck, 1.1);
               if (this.age % 4 == 0) {
                  this.sound(SoundEvents.MINECART_INSIDE, 0.9F, 1.5F);
                  Vec3 at = this.ahead(1.6);
                  level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.1, at.z, 5, 0.5, 0.05, 0.5, 0.2);
               }
               if (this.age > 110) {
                  this.crash(level);
               }
            }
            case CRASH -> {
               if (this.age >= 60) {
                  this.done(20);
               }
            }
            case SKID -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.7F);
               }
               if (this.age >= 20) {
                  this.done(24);
               }
            }
            case SHOULDER -> {
               if (hunter != null && this.age < 14) {
                  this.face(hunter.getX(), hunter.getZ(), 8.0F);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
               } else if (this.age == 13) {
                  this.flash(level, 0.4, 2.4, -0.9);
               } else if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.6F, 0.5F);
                  this.lunge(0.45, 0.0);
                  this.struck.clear();
                  this.sweep(-0.4, 3.0, 1.9, 1.5F, true, this.struck, 1.0);
               } else if (this.age >= 38) {
                  this.done(60);
               }
            }
            case BELT -> {
               if (hunter != null && this.age < 17) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age < 22 && this.age % 5 == 1) {
                  this.sound(SoundEvents.BREEZE_WHIRL, 0.8F, 0.9F + this.age * 0.04F);
               }
               if (this.age == 15) {
                  this.flash(level, 0.2, 3.4, 0.4);
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.FIREWORK_ROCKET_BLAST, 1.4F, 1.5F);
                  this.struck.clear();
                  this.sweep(0.0, 6.0, 0.7, 2.0F, true, this.struck, 0.0);
                  for (int i = 1; i <= 6; i++) {
                     Vec3 at = this.ahead(i);
                     level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.4, at.z, 3, 0.15, 0.1, 0.15, 0.1);
                  }
               }
               if (this.age >= 44) {
                  this.done(46);
               }
            }
            default -> {
               // he lets go of it: once
               if (this.age <= 6 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 40.0F);
               }
               if (this.age == 1) {
                  this.struck.clear();
                  this.sound(SoundEvents.LEASH_KNOT_BREAK, 2.0F, 0.5F);
               }
               if (this.age == 6) {
                  this.lane(level, 30);
               }
               if (this.age >= 6 && this.age < 40) {
                  this.hold();
               }
               if (this.age == 30) {
                  this.form(2);
                  this.sound(SoundEvents.PISTON_EXTEND, 2.0F, 0.5F);
                  double run = Math.max(0.0, this.lane - TROLLEY);
                  this.put("runaway", this.getX(), this.getY(), this.getZ(), this.aim, (int)Math.round(run * 10), (int)(run / PUSH_SPEED) + 200);
               }
               if (this.age > 30) {
                  double run = Math.max(0.0, this.lane - TROLLEY), on = (this.age - 30) * PUSH_SPEED;
                  if (on < run) {
                     this.sweep(on - 0.2, on + TROLLEY + 0.3, 1.2, 2.0F, false, this.struck, 1.0);
                  } else if (on - PUSH_SPEED < run) {
                     Vec3 at = this.ahead(this.lane);
                     level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.7F);
                  }
                  if (on >= run && this.age > 46 || this.age > 90) {
                     this.done(20);
                  }
               }
            }
         }
      }

      private void crash(ServerLevel level) {
         if (!this.wall) {
            this.act(SKID);
            return;
         }
         Vec3 at = this.ahead(TROLLEY);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 0.6F);
         level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.6, at.z, 18, 0.6, 0.4, 0.6, 0.05);
         level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(0xE8C070).toVector3f(), 1.4F), at.x, at.y + 0.8, at.z, 24, 0.8, 0.5, 0.8, 0.1);
         this.act(CRASH);
      }

      /** Stunned against a pillar, he takes half as much again. */
      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.act() == CRASH ? amount * 1.5F : amount);
      }

      /** Nothing stops a run but the room, and nothing his last push. */
      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != RUN && this.act() != PUSH;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_EQUIP_LEATHER.value();
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.PLAYER_BIG_FALL;
      }
   }
}
