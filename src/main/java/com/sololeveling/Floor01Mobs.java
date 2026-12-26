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
   /** Three of them together: one catches an arm (GRASP) and holds it (HOLD), a second takes the other (GRIP), a third strikes (VERDICT). */
   public static final int GRASP = FloorMob.FIRST + 2, HOLD = FloorMob.FIRST + 3, GRIP = FloorMob.FIRST + 4, VERDICT = FloorMob.FIRST + 5;
   /** The Clerk. */
   public static final int STAMP = FloorMob.FIRST, SLIPS = FloorMob.FIRST + 1, HAND = FloorMob.FIRST + 2, PAGE = FloorMob.FIRST + 3;
   /** The Porter. CRASH is what a pillar does to him, SKID a run that met nothing. */
   public static final int RUN = FloorMob.FIRST, SHOULDER = FloorMob.FIRST + 1, BELT = FloorMob.FIRST + 2, PUSH = FloorMob.FIRST + 3, CRASH = FloorMob.FIRST + 4, SKID = FloorMob.FIRST + 5;
   /** He takes a hunter off the floor, carries them, and throws them down his lane. */
   public static final int LIFT = FloorMob.FIRST + 6, CARRY = FloorMob.FIRST + 7, HEAVE = FloorMob.FIRST + 8;
   /** A run turned once: he brakes and swings round, then goes again. ROLL looks as RUN does from its 36th tick. */
   public static final int VEER = FloorMob.FIRST + 9, ROLL = FloorMob.FIRST + 10;
   /** The clerk's page: how wide its ring is, how long it is laid out before it cuts, how often it cuts, how long it lies. */
   public static final double PAGE_WIDE = 2.0 * DeepBoss.WIDER;
   public static final int PAGE_LAID = 24, PAGE_BEAT = 16, PAGE_LIES = 106;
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
      void sweep(double from, double to, double half, float power, boolean parried, Set<UUID> struck, double blocks) {
         double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a);
         for (ServerPlayer player : this.hunters(to + 6.0)) {
            double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), on = dx * fx + dz * fz, off = dx * fz - dz * fx;
            if (on < from || on > to || Math.abs(off) > half + 0.3 || Math.abs(player.getY() - this.getY()) > 2.4 || !struck.add(player.getUUID())) {
               continue;
            }
            boolean hit = parried ? Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power)) : this.burnt(player, power);
            if (hit && blocks > 0.0) {
               // on along the lane, and out of it to whichever side they stood
               double s = off >= 0 ? 1 : -1;
               Fight.throwBack(player, player.getX() - fx * 0.6 - fz * s * 0.5, player.getZ() - fz * 0.6 + fx * s * 0.5, blocks, 0.36);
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

      /** As {@link #free}, along another direction than it looks. */
      double clear(float yaw, double wide, double from, double most) {
         float now = this.getYRot();
         this.setYRot(yaw);
         double clear = this.free(wide, from, most);
         this.setYRot(now);
         return clear;
      }

      static float towards(double fromX, double fromZ, double x, double z) {
         return (float)Math.toDegrees(Math.atan2(z - fromZ, x - fromX)) - 90.0F;
      }

      /** Steps this way while it goes on looking at the hunter. False if a wall or a drop is there: then it must find a way round. */
      boolean drift(double x, double z, double speed, ServerPlayer hunter) {
         double l = Math.hypot(x, z);
         if (l < 1.0E-4) {
            return true;
         }
         x /= l;
         z /= l;
         if (this.onGround()) {
            AABB there = this.getBoundingBox().move(x * 0.7, 0.0, z * 0.7);
            // what it can step on to is no wall; what has no floor is no way
            if (!this.level().noBlockCollision(this, there.move(0.0, 1.05, 0.0)) || this.level().noBlockCollision(this, new AABB(there.minX, there.minY - 1.2, there.minZ, there.maxX, there.minY + 1.0, there.maxZ))) {
               return false;
            }
            this.getNavigation().stop();
            this.setDeltaMovement(x * speed, this.getDeltaMovement().y, z * speed);
         }
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         return true;
      }

      /** Free to stand at, on a floor. */
      boolean stands(Vec3 at) {
         AABB there = this.getDimensions(this.getPose()).makeBoundingBox(at.x, at.y + 0.05, at.z);
         return this.level().noBlockCollision(this, there) && !this.level().noBlockCollision(this, there.move(0.0, -0.6, 0.0));
      }

      /** Glides to a place in a fight, a bit of the way each tick. */
      void close(Vec3 to, double most) {
         Vec3 way = to.subtract(this.position()).multiply(1, 0, 1);
         double l = way.length(), v = Math.min(most, l * 0.35);
         this.setDeltaMovement(l < 0.05 ? 0 : way.x / l * v, this.getDeltaMovement().y, l < 0.05 ? 0 : way.z / l * v);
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

   /**
    * Sits until called, stands, and comes from its own side: a slow blow to parry, its whole length thrown forward, and
    * three together who hold a hunter between two of them for the third.
    */
   public static final class Waiting extends Own {
      private final Set<UUID> struck = new HashSet<>();
      /** Ticks until it may fall upon someone, stands off no longer, may catch hold; until when it walks round instead of stepping. */
      private int fell, back, grasp = 60, round;
      private boolean caught;
      /** Whom it went for last: those with the same one share the sides out. */
      private ServerPlayer mine;
      private Waiting lead, helper;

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
         this.mine = hunter;
         this.fell = Math.max(0, this.fell - 1);
         this.back = Math.max(0, this.back - 1);
         this.grasp = Math.max(0, this.grasp - 1);
         this.round = Math.max(0, this.round - 1);
         // two may strike at once; the others stand off, and all of them while three are at work
         List<Waiting> near = level.getEntitiesOfClass(Waiting.class, this.getBoundingBox().inflate(9.0), w -> w != this && w.isAlive() && w.act() >= FIRST && w.age < 24);
         boolean wait = near.size() >= 2 || this.back > 0 || Holds.held(hunter);
         this.circle(level, hunter, distance, wait ? 4.7 : 2.0);
         this.unstick(distance, 5.8);
         if (this.gap > 0 || wait) {
            return;
         }
         boolean even = Math.abs(hunter.getY() - this.getY()) < 2.0;
         if (this.grasp <= 0 && distance < 2.7 && even && Holds.can(hunter) && this.crew(level).size() >= 2) {
            // one try for all of them, whether it lands or not
            for (Waiting other : this.crew(level)) {
               other.grasp = Math.max(other.grasp, 220);
            }
            this.grasp = 260;
            this.act(GRASP);
         } else if (distance < 2.7 && even) {
            this.act(REACH);
         } else if (this.fell <= 0 && distance > 3.8 && distance < 6.6 && this.hasLineOfSight(hunter)) {
            this.act(FALL);
         }
      }

      /** The others near enough to help who have nothing in hand, the nearest first. */
      private List<Waiting> crew(ServerLevel level) {
         return level.getEntitiesOfClass(Waiting.class, this.getBoundingBox().inflate(8.0, 2.0, 8.0), w -> w != this && w.isAlive() && w.act() == REST && !Combat.staggered(w)).stream()
            .sorted(java.util.Comparator.comparingDouble(w -> w.distanceToSqr(this))).toList();
      }

      /** Each keeps its own side of the hunter: the first where it is, the others spread evenly round. Those who wait go slowly round. */
      private void circle(ServerLevel level, ServerPlayer hunter, double distance, double radius) {
         if (Math.abs(hunter.getY() - this.getY()) > 2.0) {
            this.stalk(hunter, radius, 1.0);
            return;
         }
         List<Waiting> all = level.getEntitiesOfClass(Waiting.class, hunter.getBoundingBox().inflate(18.0, 4.0, 18.0), w -> w.isAlive() && w.act() != SLEEP && w.mine == hunter).stream()
            .sorted(java.util.Comparator.comparingInt(net.minecraft.world.entity.Entity::getId)).toList();
         int place = Math.max(0, all.indexOf(this));
         double now = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()), want = now;
         if (place > 0) {
            Waiting first = all.get(0);
            want = Math.atan2(first.getZ() - hunter.getZ(), first.getX() - hunter.getX()) + Math.PI * 2 * place / Math.max(3, all.size());
         } else if (radius > 3.0) {
            want = now + ((this.getId() & 1) == 0 ? 0.35 : -0.35);
         }
         if (distance > 8.5 || this.round > 0) {
            // far off, or something in the way: it finds a path, to its own side if one can stand there
            if (distance <= radius) {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               Vec3 side = hunter.position().add(Math.cos(want) * 5.0, 0.0, Math.sin(want) * 5.0);
               if (this.round > 0 || !this.stands(side) || !this.getNavigation().moveTo(side.x, side.y, side.z, 1.0)) {
                  this.getNavigation().moveTo(hunter, 1.0);
               }
            }
            return;
         }
         double turn = Math.IEEEremainder(want - now, Math.PI * 2), out = Math.clamp((radius - distance) * 0.7, -1.0, 1.0), along = Math.clamp(turn * distance * 0.5, -1.0, 1.0);
         double x = Math.cos(now) * out - Math.sin(now) * along, z = Math.sin(now) * out + Math.cos(now) * along;
         if (Math.hypot(x, z) < 0.15) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
         } else if (!this.drift(x, z, radius > 3.0 ? 0.13 : 0.17, hunter)) {
            this.round = 25;
         }
      }

      /** Called over by one who has caught somebody. */
      private void serve(Waiting lead, ServerPlayer hunter, int act) {
         this.lead = lead;
         this.grasp = 260;
         this.prey(hunter);
         this.act(act);
      }

      /** It has an arm: a second takes the other, a third raises its hand. */
      private void caught(ServerLevel level, ServerPlayer hunter) {
         List<Waiting> crew = this.crew(level);
         if (crew.size() < 2 || !Holds.seize(this, hunter, 40, 0.95, 0.0, p -> Fight.throwBack(p, this.getX(), this.getZ(), 1.5, 0.25))) {
            Fight.throwBack(hunter, this.getX(), this.getZ(), Fight.blocks(this), 0.3);
            return;
         }
         this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.8F);
         this.act(HOLD);
         this.helper = crew.get(0);
         crew.get(0).serve(this, hunter, GRIP);
         crew.get(1).serve(this, hunter, VERDICT);
         for (int i = 2; i < crew.size(); i++) {
            crew.get(i).grasp = Math.max(crew.get(i).grasp, 160);
         }
      }

      /** Whether the one who called still has hold. */
      private boolean holds() {
         return this.lead != null && this.lead.isAlive() && this.lead.act() == HOLD && Holds.of(this.lead) != null;
      }

      private void together(ServerLevel level, int act, ServerPlayer hunter) {
         switch (act) {
            case GRASP -> {
               if (hunter != null && this.age < 17) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 1) {
                  this.caught = false;
                  this.sound(SoundEvents.BREEZE_INHALE, 1.1F, 0.8F);
               } else if (this.age == 12) {
                  this.flash(level, 0.2, 1.6, 1.1);
                  this.flash(level, 0.2, 1.6, -1.1);
                  this.sound(SoundEvents.CHAIN_HIT, 1.2F, 1.4F);
               } else if (this.age == 18) {
                  this.sound(SoundEvents.PLAYER_ATTACK_WEAK, 1.2F, 0.7F);
                  this.lunge(0.45, 0.05);
               }
               if (this.age >= 19 && this.age <= 22 && !this.caught && hunter != null && Fight.fair(hunter) && flat(this.getX(), this.getZ(), hunter) < 2.1 && this.off(hunter) < 60.0F && Math.abs(hunter.getY() - this.getY()) < 1.6) {
                  // one try: a parry ends it
                  this.caught = true;
                  if (Fight.hurt(hunter, this.damageSources().mobAttack(this), this.power(0.5F))) {
                     this.caught(level, hunter);
                     if (this.act() != GRASP) {
                        return;
                     }
                  }
               }
               if (this.age >= 40) {
                  this.back = 30;
                  this.done(46);
               }
            }
            case HOLD -> {
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               if (this.helper == null || !this.helper.isAlive() || this.helper.act() != GRIP) {
                  // one alone cannot hold a hunter
                  Holds.drop(this);
               }
               if (this.age % 9 == 4) {
                  this.sound(SoundEvents.WOOL_STEP, 1.0F, 0.6F);
               }
               if (Holds.of(this) == null || this.age > 46) {
                  Holds.drop(this);
                  this.helper = null;
                  this.back = 36;
                  this.done(50);
               }
            }
            case GRIP -> {
               if (!this.holds()) {
                  this.lead = null;
                  this.back = 36;
                  this.done(40);
                  return;
               }
               if (this.age <= 14) {
                  this.close(this.lead.ahead(1.9), 0.4);
               } else {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               }
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 20.0F);
               }
               if (this.age == 8) {
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.7F);
               }
            }
            default -> {
               boolean held = this.holds();
               if (this.lead != null && !held && this.age < 28) {
                  // they were let go before its hand was up
                  this.lead = null;
                  this.done(16);
                  return;
               }
               if (hunter != null && this.age < 33) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
                  if (held && this.age < 30) {
                     // to whichever open side is nearer, between the two who hold
                     Vec3 line = this.lead.ahead(1.0).subtract(this.lead.position()), side = new Vec3(-line.z, 0, line.x);
                     double s = this.position().subtract(hunter.position()).dot(side) >= 0 ? 1.7 : -1.7;
                     this.close(hunter.position().add(side.scale(s)), 0.34);
                  }
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.2F, 0.6F);
               } else if (this.age == 26) {
                  this.flash(level, 0.1, 2.6, -0.4);
               } else if (this.age == 34) {
                  this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.2F, 0.6F);
                  if (held) {
                     Holds.drop(this.lead);
                  }
                  this.lead = null;
                  if (hunter != null && Fight.fair(hunter) && flat(this.getX(), this.getZ(), hunter) < 3.2 && this.off(hunter) < 60.0F && Math.abs(hunter.getY() - this.getY()) < 2.4
                     && Fight.hurt(hunter, this.damageSources().mobAttack(this), this.power(1.5F))) {
                     Fight.throwBack(hunter, this.getX(), this.getZ(), Fight.blocks(this) * 1.5, 0.4);
                     Wounds.add(hunter, Wounds.Kind.ROT, this, 1);
                     Fx.shards(level, hunter.getX(), hunter.getY() + 1.2, hunter.getZ(), 14, 0.3, 0.3, 0x7A8A30);
                  }
               } else if (this.age >= 54) {
                  this.back = 36;
                  this.done(40);
               }
            }
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act >= GRASP) {
            this.together(level, act, hunter);
            return;
         }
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
               // its turn is over: back into the ring
               this.back = 34;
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
            this.sweep(-0.4, 2.3, 0.8, 1.3F, true, this.struck, Fight.blocks(this));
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

   /** Keeps its distance, puts a pillar or the desk between itself and whoever comes, and stamps; must be gone after. */
   public static final class Clerk extends Own {
      private int close, stamp, slips, page = 70;
      /** Where it is hiding, for how much longer it tries to get there, and when it may look for another place. */
      private Vec3 cover;
      private int going, looked;
      /** The page on the floor: ticks it has lain, -1 for none; where; and how far each hunter on it has moved since it last cut. */
      private int lain = -1;
      private Vec3 laid = Vec3.ZERO;
      private FloorProp sheet;
      private final java.util.Map<UUID, Vec3> stood = new java.util.HashMap<>();
      private final java.util.Map<UUID, Double> moved = new java.util.HashMap<>();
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
         this.page = Math.max(0, this.page - 1);
         this.looked = Math.max(0, this.looked - 1);
         this.close = distance < 4.0 ? this.close + 1 : 0;
         boolean cornered = this.close > 40 || this.position().distanceTo(this.start()) > 26.0;
         if (this.cover == null && this.looked <= 0 && distance < 8.0 && !cornered) {
            this.looked = 140;
            this.cover = this.hide(hunter);
            this.going = 90;
         }
         if (this.cover != null && (cornered || --this.going <= 0 || this.position().subtract(this.cover).horizontalDistance() < 0.9)) {
            this.cover = null;
            this.getNavigation().stop();
         }
         if (this.cover != null) {
            if ((this.tickCount % 10 == 0 || this.getNavigation().isDone()) && !this.getNavigation().moveTo(this.cover.x, this.cover.y, this.cover.z, 1.15)) {
               this.cover = null;
            }
         } else if (distance < 8.0 && !cornered && (this.start().subtract(this.position()).horizontalDistance() < 14.0 || distance < 5.0)
            && this.drift(this.getX() - hunter.getX(), this.getZ() - hunter.getZ(), 0.08, hunter)) {
            // backwards, a step at a time, its lamp on the hunter
         } else if (distance < 8.0 && !cornered) {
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
         } else if (this.page <= 0 && this.lain < 0 && distance < 20.0) {
            this.act(PAGE);
         } else if (this.stamp <= 0 && distance < 22.0 && (this.stage == null || this.stage.memory.getOrDefault("stamps", 0) < 2)) {
            this.act(STAMP);
         } else if (this.slips <= 0 && distance < 17.0 && distance > 3.5 && this.hasLineOfSight(hunter)) {
            this.act(SLIPS);
         }
      }

      private static final double[] DESK = {-14, -7, 0, 7, 14};

      /** The nearest place behind a pillar or the desk where this hunter cannot see it, and which does not lead past them. */
      private Vec3 hide(ServerPlayer hunter) {
         if (this.stage == null) {
            return null;
         }
         List<Vec3> places = new java.util.ArrayList<>();
         for (int side = -1; side <= 1; side += 2) {
            for (int z = 25; z >= -35; z -= 12) {
               Vec3 pillar = this.stage.world(side * 28, 0, z), off = pillar.subtract(hunter.position()).multiply(1, 0, 1);
               if (off.length() > 0.5) {
                  places.add(pillar.add(off.normalize().scale(2.7)));
               }
            }
         }
         for (double x : DESK) {
            places.add(this.stage.world(x, 0, -47.5));
         }
         Vec3 best = null, eye = hunter.getEyePosition(), to = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize();
         double nearest = 16.0;
         for (Vec3 at : places) {
            Vec3 way = at.subtract(this.position()).multiply(1, 0, 1);
            double far = way.length();
            if (far < 1.5 || far >= nearest || at.subtract(this.start()).horizontalDistance() > 22.0 || at.subtract(hunter.position()).horizontalDistance() < 5.0 || way.normalize().dot(to) > 0.6 || !this.stands(at)) {
               continue;
            }
            if (this.level().clip(new ClipContext(eye, at.add(0, 1.8, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS) {
               continue;
            }
            best = at;
            nearest = far;
         }
         return best;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.lain >= 0) {
            this.lies(level);
         }
      }

      /** One tick of the page on the floor. Whoever keeps moving is safe on it; whoever stands is cut, and bleeds. */
      private void lies(ServerLevel level) {
         int t = this.lain++;
         boolean beat = t >= PAGE_LAID && (t - PAGE_LAID) % PAGE_BEAT == 0;
         if (t >= PAGE_LIES - 4 || this.stage != null && this.stage.won) {
            this.lift();
            return;
         }
         if (this.sheet == null && t % 4 == 0) {
            circle(level, this.laid.x, this.laid.y + 0.1, this.laid.z, PAGE_WIDE, 0xC01020, 18);
         }
         if (beat) {
            level.playSound(null, this.laid.x, this.laid.y, this.laid.z, SoundEvents.SHEEP_SHEAR, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.7F);
         } else if ((t - PAGE_LAID + 6) % PAGE_BEAT == 0 && t > 6) {
            level.playSound(null, this.laid.x, this.laid.y, this.laid.z, SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.6F);
         }
         for (ServerPlayer player : this.hunters(60.0)) {
            UUID id = player.getUUID();
            Vec3 now = player.position(), before = this.stood.put(id, now);
            double way = this.moved.merge(id, before == null ? 0.0 : now.subtract(before).horizontalDistance(), Double::sum);
            if (!beat) {
               continue;
            }
            this.moved.put(id, 0.0);
            if (way < 0.9 && flat(this.laid.x, this.laid.z, player) <= PAGE_WIDE + 0.2 && Math.abs(player.getY() - this.laid.y) < 1.4 && this.burnt(player, 0.35F)) {
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
               Fx.shards(level, player.getX(), player.getY() + 0.3, player.getZ(), 10, 0.3, 0.2, 0xC01020);
            }
         }
      }

      private void lift() {
         this.lain = -1;
         this.stood.clear();
         this.moved.clear();
         if (this.sheet != null) {
            this.sheet.discard();
            this.sheet = null;
         }
      }

      @Override
      public void remove(RemovalReason reason) {
         this.lift();
         super.remove(reason);
      }

      /** Whoever stands furthest off within reach, or null: what comes down from above finds them too. */
      private ServerPlayer farthest(double reach) {
         return this.hunters(reach).stream().max(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(null);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case PAGE -> {
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 1) {
                  this.page = 230;
                  this.sound(SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.5F);
               } else if (this.age == 9) {
                  this.sound(SoundEvents.PISTON_EXTEND, 1.2F, 0.9F);
               } else if (this.age == 15) {
                  this.sound(SoundEvents.SHEEP_SHEAR, 1.4F, 0.6F);
               } else if (this.age == 23) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.6F);
                  this.lift();
                  Vec3 at = hunter == null ? this.ahead(4.0) : hunter.position();
                  this.laid = new Vec3(at.x, this.ground(at), at.z);
                  this.lain = 0;
                  this.sheet = this.put("page", at.x, this.laid.y + 0.02, at.z, this.getYRot(), 0, PAGE_LIES);
               } else if (this.age >= 42) {
                  this.done(20);
               }
            }
            case STAMP -> {
               if (this.age == 1 && this.random.nextBoolean()) {
                  ServerPlayer back = this.farthest(22.0);
                  if (back != null) {
                     hunter = back;
                     this.prey(back);
                  }
               }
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
                  if (this.burnt(player, 0.5F)) {
                     Fight.throwBack(player, this.from.x, this.from.z, 1.0, 0.2);
                  }
                  break;
               }
            }
         }
      }

      private double ground(Vec3 at) {
         HitResult hit = this.level().clip(new ClipContext(at.add(0, 0.5, 0), at.add(0, -6.0, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return hit.getType() == HitResult.Type.MISS ? this.getY() : hit.getLocation().y;
      }

      /** A red square, a third wider than it was; 24 ticks later the great stamp comes down on it out of the dark, and what stands round it is splashed. */
      private void stamped(ServerLevel level, double x, double y, double z) {
         if (this.stage == null) {
            this.mark(x, y, z, 1.6, 24, 1.6F, 0xFF4030, null);
            return;
         }
         FloorStage on = this.stage;
         FloorProp drawn = this.put("stamp", x, y + 0.02, z, 0.0F, 0, 48);
         if (drawn != null) {
            drawn.size((float)WIDER);
         }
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
               double half = 1.5 * WIDER, off = Math.max(Math.abs(player.getX() - x), Math.abs(player.getZ() - z));
               if (off > half + Fight.SPLASH || player.getY() < y - 1.0 || player.getY() > y + 3.0) {
                  continue;
               }
               float share = off <= half * 0.5 ? 1.0F : off <= half + 0.25 ? Fight.EDGE_SHARE : Fight.SPLASH_SHARE;
               if (this.burnt(player, 1.6F * share)) {
                  Fight.throwBack(player, x, z, Fight.blocks(this) * (share == 1.0F ? 1.4 : share == Fight.EDGE_SHARE ? 1.0 : 0.5), 0.3 + 0.2 * share);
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
            if (this.deathTime == 1) {
               this.lift();
            }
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

   /**
    * Runs his trolley down any clear lane, and turns it once on the way; the room is what stops him. Whoever stands close is
    * picked up and thrown down the lane he runs next. Below half health he fights with his belts.
    */
   public static final class Porter extends Own {
      private final Set<UUID> struck = new HashSet<>();
      private double lane, gone;
      private boolean wall, turned, tried;
      private int run = 40, lift = 80;
      private float heave;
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
         this.lift = Math.max(0, this.lift - 1);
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
         if (this.lift <= 0 && distance < 3.3 && Math.abs(hunter.getY() - this.getY()) < 1.6 && Holds.can(hunter)) {
            this.act(LIFT);
         } else if (distance < 3.1) {
            this.act(this.form() == 2 && this.random.nextBoolean() ? BELT : SHOULDER);
         } else if (this.form() == 2 && distance < 5.8) {
            this.act(BELT);
         } else if (this.form() == 1 && this.run <= 0 && distance > 5.0 && distance < 38.0 && Math.abs(hunter.getY() - this.getY()) < 1.2) {
            // only down a clear line of ten blocks or more
            double clear = this.clear(towards(this.getX(), this.getZ(), hunter.getX(), hunter.getZ()), 1.4, 0.8, 42.0);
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

      /** Where he throws someone: at another hunter if one is there, else down the longest clear lane near where he looks. */
      private float throwing(ServerPlayer held) {
         float best = this.getYRot();
         double top = -1.0;
         for (int i = -7; i <= 8; i++) {
            float yaw = this.getYRot() + i * 22.5F;
            double score = Math.min(this.clear(yaw, 1.4, 0.8, 30.0), 24.0) - Math.abs(i) * 0.6;
            if (score > top) {
               top = score;
               best = yaw;
            }
         }
         for (ServerPlayer other : this.hunters(15.0)) {
            float yaw = towards(this.getX(), this.getZ(), other.getX(), other.getZ());
            if (other != held && flat(this.getX(), this.getZ(), other) > 3.0 && this.hasLineOfSight(other) && this.clear(yaw, 1.4, 0.8, 12.0) > 6.0) {
               return yaw;
            }
         }
         return best;
      }

      /** One tick of the trolley's run down the lane that was shown. */
      private void roll(ServerLevel level, ServerPlayer hunter) {
         this.hold();
         double left = this.lane - TROLLEY - this.gone;
         if (left <= 0.0) {
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            this.crash(level);
            return;
         }
         double a = Math.toRadians(this.aim), fx = -Math.sin(a), fz = Math.cos(a);
         if (!this.turned && this.gone > 5.0 && left > 2.0 && hunter != null && Math.abs(hunter.getY() - this.getY()) < 1.4) {
            // they have stepped out of it: once, he turns after them
            double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ();
            if (dx * fx + dz * fz < TROLLEY + 3.0 && Math.abs(dx * fz - dz * fx) > 1.8 && this.clear(towards(0, 0, dx, dz), 1.4, 0.8, 14.0) > TROLLEY + 4.0) {
               this.turned = true;
               this.act(VEER);
               return;
            }
         }
         double speed = Math.min(0.7, left + 0.05);
         this.setDeltaMovement(fx * speed, this.getDeltaMovement().y, fz * speed);
         this.hasImpulse = true;
         this.gone += speed;
         this.sweep(-0.6, TROLLEY + 0.5, 1.2, 1.8F, false, this.struck, Fight.blocks(this) * 1.2);
         if (this.age % 4 == 0) {
            this.sound(SoundEvents.MINECART_INSIDE, 0.9F, 1.5F);
            Vec3 at = this.ahead(1.6);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.1, at.z, 5, 0.5, 0.05, 0.5, 0.2);
         }
         if (this.age > 110) {
            this.crash(level);
         }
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
                  this.turned = false;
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
               this.roll(level, hunter);
            }
            case VEER -> {
               // the wheels lock, the trolley swings round, and a second lane is shown before he goes
               if (this.age == 1) {
                  this.sound(SoundEvents.GRINDSTONE_USE, 1.8F, 0.5F);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.8F);
               }
               if (this.age <= 7) {
                  double left = this.lane - TROLLEY - this.gone, speed = Math.clamp(left, 0.0, 0.55 * (1.0 - this.age / 8.0)), a = Math.toRadians(this.aim);
                  this.setDeltaMovement(-Math.sin(a) * speed, this.getDeltaMovement().y, Math.cos(a) * speed);
                  this.gone += speed;
                  level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.8, 0.05, 0.8, 0.25);
               } else {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               }
               if (this.age >= 4 && this.age < 14 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 20.0F);
               } else if (this.age == 14) {
                  this.struck.clear();
                  this.gone = 0;
                  if (this.free(1.4, 0.8, 42.0) < TROLLEY + 2.0) {
                     this.act(SKID);
                     return;
                  }
                  this.lane(level, 28);
               } else if (this.age > 14) {
                  this.hold();
                  if (this.age % 5 == 0) {
                     this.sound(SoundEvents.GRINDSTONE_USE, 0.8F, 1.2F + this.age * 0.02F);
                  }
                  if (this.age >= 36) {
                     this.act(ROLL);
                  }
               }
            }
            case ROLL -> this.roll(level, hunter);
            case LIFT -> {
               if (hunter != null && this.age < 19) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age == 1) {
                  this.lift = 280;
                  this.tried = false;
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.4F);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 0.7F);
               } else if (this.age == 14) {
                  this.flash(level, 0.8, 1.6, 1.4);
                  this.flash(level, 0.8, 1.6, -1.4);
               } else if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.6F, 0.5F);
                  this.lunge(0.35, 0.0);
               }
               if (this.age >= 21 && this.age <= 24 && !this.tried && hunter != null && Fight.fair(hunter) && flat(this.getX(), this.getZ(), hunter) < 3.3 && this.off(hunter) < 50.0F && Math.abs(hunter.getY() - this.getY()) < 1.8) {
                  this.tried = true;
                  if (Fight.hurt(hunter, this.damageSources().mobAttack(this), this.power(0.6F))) {
                     if (Holds.seize(this, hunter, 36, 1.25, 1.7, this::heave)) {
                        this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.7F);
                        this.heave = this.throwing(hunter);
                        this.act(CARRY);
                        return;
                     }
                     Fight.throwBack(hunter, this.getX(), this.getZ(), Fight.blocks(this), 0.36);
                  }
               }
               if (this.age >= 44) {
                  this.done(40);
               }
            }
            case CARRY -> {
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               if (Holds.of(this) == null || this.age > 42) {
                  // freed by a friend, or gone
                  Holds.drop(this);
                  this.done(44);
                  return;
               }
               if (this.age > 6) {
                  double a = Math.toRadians(this.heave);
                  this.face(this.getX() - Math.sin(a) * 4.0, this.getZ() + Math.cos(a) * 4.0, 8.0F);
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.6F, 0.5F);
               }
            }
            case HEAVE -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.0F, 0.5F);
               }
               if (this.age >= 16) {
                  // and after them with the trolley, if the way is clear: his lane is shown as ever
                  if (this.form() == 1 && hunter != null && Math.abs(hunter.getY() - this.getY()) < 1.4 && this.clear(towards(this.getX(), this.getZ(), hunter.getX(), hunter.getZ()), 1.4, 0.8, 14.0) > TROLLEY + 3.0) {
                     this.act(RUN);
                  } else {
                     this.done(40);
                  }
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
                  this.sweep(-0.4, 3.0, 1.9, 1.5F, true, this.struck, Fight.blocks(this));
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
                  this.sweep(0.0, 6.0, 0.7, 1.5F, true, this.struck, Fight.blocks(this) * 0.8);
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
                     this.sweep(on - 0.2, on + TROLLEY + 0.3, 1.2, 1.6F, false, this.struck, Fight.blocks(this) * 1.2);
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

      /** The hold has run its time: away with them. */
      private void heave(ServerPlayer held) {
         if (!this.isAlive() || this.act() != CARRY) {
            return;
         }
         Holds.toss(this, held, 10.0, this.power(0.9F));
         this.prey(held);
         this.act(HEAVE);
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
         return super.canReel() && this.act() != RUN && this.act() != VEER && this.act() != ROLL && this.act() != PUSH;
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
