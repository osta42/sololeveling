package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

/** What a fire leaves (docs/floors/14-incinerator.md, section 6): slag, char, ash and brass. None of them is a flame. */
public final class Floor14Mobs {
   /** The fire has touched it: it shines, and takes half as much again. */
   public static final int GLOW = 0;
   /** Not an attack: it glows, for the test's pictures. */
   public static final int HEAT = 90;
   private static final int YELLOW = 0xFFC24A;

   static DeferredHolder<EntityType<?>, EntityType<Clinker>> CLINKER;
   static DeferredHolder<EntityType<?>, EntityType<Raker>> RAKER;
   static DeferredHolder<EntityType<?>, EntityType<Pall>> PALL;
   static DeferredHolder<EntityType<?>, EntityType<Tally>> TALLY;

   private Floor14Mobs() {
   }

   static void register() {
      CLINKER = FloorMob.type(14, "clinker", Clinker::new, 1.4F, 1.1F);
      RAKER = FloorMob.type(14, "raker", Raker::new, 1.1F, 3.1F);
      PALL = FloorMob.type(14, "pall", Pall::new, 1.2F, 2.6F);
      TALLY = FloorMob.type(14, "tally", Tally::new, 2.4F, 5.0F);
   }

   /** What all four share: the glow, blows that bricks stop, a warning drawn in yellow, and never being lost. */
   public abstract static class Leftover extends FloorMob {
      /** The lane whose mouth it sleeps in, or -1. */
      int lane = -1;
      private final int[] ready = new int[32];
      private int glow, lost;
      private Vec3 spot, last = Vec3.ZERO;
      private boolean going;

      Leftover(EntityType<? extends Leftover> type, Level level) {
         super(type, level);
      }

      Floor14Fight fires() {
         return this.stage == null ? null : Floor14.on(this.stage);
      }

      void heat(int ticks) {
         this.glow = Math.max(this.glow, ticks);
         if (!this.flag(GLOW)) {
            this.flag(GLOW, true);
            this.sound(SoundEvents.FIRECHARGE_USE, 0.5F, 1.5F);
         }
      }

      /** What a blow does to it when it is cold. */
      float cold() {
         return 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() != null) {
            amount *= this.flag(GLOW) ? 1.5F : this.cold();
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.spot == null) {
            this.spot = this.position();
         }
         if (this.glow > 0 && --this.glow == 0) {
            this.flag(GLOW, false);
            this.sound(SoundEvents.FIRE_EXTINGUISH, 0.4F, 1.6F);
         }
         if (this.glow > 0 && this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 2, this.getBbWidth() * 0.4, this.getBbHeight() * 0.3, this.getBbWidth() * 0.4, 0.01);
         }
         if (this.act() == REEL && this.age == 1) {
            this.clearFloor();
         }
         if (this.tickCount % 20 == 0) {
            // what gets nowhere for six seconds is set down where it can be fought
            this.lost = this.going && this.act() == REST && this.position().distanceToSqr(this.last) < 0.8 ? this.lost + 20 : 0;
            this.last = this.position();
            if (this.lost >= 120) {
               this.lost = 0;
               this.found(level);
            }
         }
      }

      void found(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         Floor14Fight fires = this.fires();
         Vec3 to = this.position().distanceToSqr(this.spot) > 16.0 || hunter == null || fires == null ? this.spot : fires.safeNear(hunter);
         this.away(level, to);
      }

      void away(ServerLevel level, Vec3 to) {
         level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1, this.getZ(), 16, 0.4, 0.6, 0.4, 0.02);
         this.getNavigation().stop();
         this.teleportTo(to.x, to.y, to.z);
         level.sendParticles(ParticleTypes.POOF, to.x, to.y + 1, to.z, 16, 0.4, 0.6, 0.4, 0.02);
      }

      boolean ready(int act) {
         return this.tickCount >= this.ready[act];
      }

      /** Begins an attack that may come again only this many ticks after it is over. */
      void begin(int act, int lasts, int rest) {
         this.ready[act] = this.tickCount + lasts + rest;
         this.going = false;
         this.act(act);
      }

      void soon(int act) {
         this.ready[act] = Math.min(this.ready[act], this.tickCount);
      }

      /** Walks to a place; true when it stands there. */
      boolean go(double x, double y, double z, double near, double speed) {
         if (Math.hypot(x - this.getX(), z - this.getZ()) <= near && Math.abs(y - this.getY()) < 2.5) {
            this.getNavigation().stop();
            this.going = false;
            return true;
         }
         this.going = true;
         if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(x, y, z, speed);
         }
         return false;
      }

      boolean come(ServerPlayer hunter, double near, double speed) {
         if (this.go(hunter.getX(), hunter.getY(), hunter.getZ(), near, speed)) {
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
            return true;
         }
         return false;
      }

      /** Neither a fire wall nor a pier stands between. */
      boolean clear(ServerPlayer player) {
         Vec3 from = this.position().add(0, Math.min(1.6, this.getBbHeight() * 0.7), 0), to = player.position().add(0, 1.0, 0);
         return this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      /** One blow from a limb or a tool: 0 it missed, 1 it struck, 2 it was turned aside. */
      int blow(ServerPlayer player, float power, double push) {
         if (player.hurt(this.damageSources().mobAttack(this), this.power(power))) {
            if (push > 0) {
               player.knockback(push, this.getX() - player.getX(), this.getZ() - player.getZ());
            }
            return 1;
         }
         PlayerData data = Sys.data(player);
         return data.time("parry.until") == 0L && data.time("parry.cd") == player.level().getGameTime() + 5L ? 2 : 0;
      }

      /** A swing at everyone before it. True if one of them parried. */
      boolean cut(double reach, float arc, float power, double push) {
         boolean parried = false;
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.5 && this.clear(player)) {
               parried |= this.blow(player, power, push) == 2;
            }
         }
         return parried;
      }

      /** What is blown out over a fan of floor: no parry, but bricks stop it. */
      void breathe(double reach, float arc, float power, java.util.function.Consumer<ServerPlayer> then) {
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            if (flat(this.getX(), this.getZ(), player) <= reach + 0.3 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.5 && this.clear(player)
               && this.burnt(player, power) && then != null) {
               then.accept(player);
            }
         }
      }

      private void dust(ServerLevel level, double x, double z, float size) {
         ParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(YELLOW).toVector3f(), size);
         for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, this.getY(), z) < 60 * 60) {
               level.sendParticles(player, dust, true, x, this.getY() + 0.15, z, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }

      /** Both edges and the end of a fan, in yellow. */
      void fan(ServerLevel level, double reach, float arc) {
         double yaw = Math.toRadians(this.getYRot()), half = Math.toRadians(arc / 2.0);
         for (int e = -1; e <= 1; e += 2) {
            for (double d = 1.0; d <= reach; d += 0.6) {
               this.dust(level, this.getX() - Math.sin(yaw + e * half) * d, this.getZ() + Math.cos(yaw + e * half) * d, 1.4F);
            }
         }
         int n = (int)(reach * half * 2 / 0.6);
         for (int i = 1; i < n; i++) {
            double a = yaw - half + 2 * half * i / n;
            this.dust(level, this.getX() - Math.sin(a) * reach, this.getZ() + Math.cos(a) * reach, 1.4F);
         }
      }

      /** A straight strip before it, in yellow. */
      void strip(ServerLevel level, double reach, double wide) {
         double yaw = Math.toRadians(this.getYRot()), fx = -Math.sin(yaw), fz = Math.cos(yaw);
         for (int e = -1; e <= 1; e += 2) {
            for (double d = 0.8; d <= reach; d += 0.5) {
               this.dust(level, this.getX() + fx * d - fz * wide / 2 * e, this.getZ() + fz * d + fx * wide / 2 * e, 1.3F);
            }
         }
         for (double w = -wide / 2; w <= wide / 2; w += 0.35) {
            this.dust(level, this.getX() + fx * reach - fz * w, this.getZ() + fz * reach + fx * w, 1.3F);
         }
      }

      /** How far along and how far beside the line it looks down someone stands. */
      double[] line(ServerPlayer player) {
         double yaw = Math.toRadians(this.getYRot()), fx = -Math.sin(yaw), fz = Math.cos(yaw), x = player.getX() - this.getX(), z = player.getZ() - this.getZ();
         return new double[] {x * fx + z * fz, Math.abs(x * fz - z * fx)};
      }

      void turn(ServerPlayer target, int until, float speed) {
         if (target != null && this.age < until) {
            this.face(target.getX(), target.getZ(), speed);
         }
      }

      @Override
      protected final void attack(ServerLevel level, int act) {
         if (act == HEAT) {
            this.heat(200);
            if (this.age > 60) {
               this.done(10);
            }
            return;
         }
         this.strike(level, act, this.nearest());
      }

      abstract void strike(ServerLevel level, int act, ServerPlayer target);

      @Override
      protected void tickDeath() {
         this.deathTime++;
         if (this.level() instanceof ServerLevel level) {
            if (this.deathTime % 4 == 0) {
               level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + this.getBbHeight() * 0.4, this.getZ(), 12, this.getBbWidth() * 0.5, this.getBbHeight() * 0.3, this.getBbWidth() * 0.5, 0.0);
               level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 3, this.getBbWidth() * 0.3, this.getBbHeight() * 0.3, this.getBbWidth() * 0.3, 0.01);
            }
            this.falling(level, this.deathTime);
            if (this.deathTime >= this.dying()) {
               this.remove(RemovalReason.KILLED);
            }
         }
      }

      void falling(ServerLevel level, int t) {
      }
   }

   // ---------------------------------------------------------------- slag

   /** What is left on a grate: it comes with the fire. */
   public static final class Clinker extends Leftover {
      public static final int ROLL = 10, CRACK = 11, LIES = 12, RIDE = 13;
      private final Set<UUID> struck = new HashSet<>();

      public Clinker(EntityType<? extends Clinker> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "clinker";
      }

      @Override
      protected int waking() {
         return 6;
      }

      /** Somebody is being pulled. */
      void hurry() {
         this.soon(ROLL);
         this.gap = 0;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (Math.abs(this.stage == null ? 0 : this.stage.x(this.getX())) > 46.2) {
            // out of the mouth, on the front of the fire
            this.begin(RIDE, 0, 0);
            return;
         }
         this.come(hunter, 1.6, 1.0);
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (distance < 2.3 && this.ready(CRACK)) {
            this.begin(CRACK, 54, 120);
         } else if (distance < 7.5 && distance > 1.4 && this.ready(ROLL) && this.clear(hunter)) {
            this.begin(ROLL, 34, 50);
         }
      }

      @Override
      void strike(ServerLevel level, int act, ServerPlayer target) {
         int t = this.age;
         switch (act) {
            case RIDE -> {
               double in = this.stage == null ? 0 : -Math.signum(this.stage.x(this.getX()));
               this.setDeltaMovement(in * 0.8, this.getDeltaMovement().y, 0.0);
               this.face(this.getX() + in * 5, this.getZ(), 40.0F);
               if (t % 5 == 1) {
                  this.sound(SoundEvents.BASALT_BREAK, 1.2F, 0.7F);
               }
               if (t >= 16) {
                  this.done(14);
               }
            }
            case ROLL -> {
               this.turn(target, 10, 18.0F);
               if (t == 1) {
                  this.struck.clear();
                  this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.5F);
               }
               if (t < 16) {
                  this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                  if (t % 3 == 1) {
                     this.strip(level, 8.0, 1.6);
                  }
                  return;
               }
               if (t < 29 && !(t > 17 && this.horizontalCollision)) {
                  Vec3 way = this.ahead(1.0).subtract(this.position());
                  this.setDeltaMovement(way.x * 0.62, this.getDeltaMovement().y, way.z * 0.62);
                  if (t % 3 == 0) {
                     this.sound(SoundEvents.BASALT_BREAK, 1.0F, 0.8F);
                     level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 4, 0.3, 0.1, 0.3, 0.01);
                  }
                  for (ServerPlayer player : this.hunters(3.0)) {
                     double[] at = this.line(player);
                     if (at[0] > -0.5 && at[0] < 1.4 && at[1] < 1.1 && Math.abs(player.getY() - this.getY()) < 1.5 && this.struck.add(player.getUUID()) && this.blow(player, 0.7F, 0.9) == 2) {
                        // back the way it came
                        this.begin(LIES, 30, 0);
                        this.setDeltaMovement(-way.x * 1.35, 0.38, -way.z * 1.35);
                        this.hasImpulse = true;
                        this.sound(SoundEvents.GLASS_BREAK, 1.4F, 0.6F);
                        return;
                     }
                  }
               } else if (t >= 34) {
                  this.done(12);
               } else {
                  this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               }
            }
            case LIES -> {
               if (t >= 30) {
                  this.done(8);
               }
            }
            case CRACK -> {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               if (t == 1) {
                  this.mark(this.getX(), this.getY(), this.getZ(), 2.2, 21, 0.9F, YELLOW, () -> {
                     this.sound(SoundEvents.GLASS_BREAK, 1.8F, 0.5F);
                     this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 1.5F);
                     level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.6, this.getZ(), 14, 0.5, 0.3, 0.5, 0.0);
                     level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 26, 0.8, 0.3, 0.8, 0.08);
                  });
               }
               if (t < 22 && t % Math.max(2, 7 - t / 4) == 0) {
                  this.sound(SoundEvents.GLASS_HIT, 1.2F, 0.6F + t * 0.05F);
               }
               if (t >= 54) {
                  this.done(10);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected int dying() {
         return 34;
      }

      @Override
      void falling(ServerLevel level, int t) {
         if (t == 1) {
            this.sound(SoundEvents.BASALT_BREAK, 1.6F, 0.6F);
            this.sound(SoundEvents.GLASS_BREAK, 1.2F, 0.7F);
         } else if (t == 14) {
            this.sound(SoundEvents.CHAIN_PLACE, 0.8F, 1.8F);
         }
      }
   }

   // ---------------------------------------------------------------- char

   /** Never have the lane between you. */
   public static final class Raker extends Leftover {
      public static final int HAUL = 10, BACKHAND = 11, STOKE = 12, OPEN = 13;
      private int waited;

      public Raker(EntityType<? extends Raker> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "raker";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.6F, 1.7F);
         this.sound(SoundEvents.WOOD_BREAK, 1.2F, 0.5F);
      }

      /** The living lane that lies between, or that the hunter stands in; -1 for none. */
      private int between(Floor14Fight fires, ServerPlayer hunter) {
         if (fires == null || this.stage.y(hunter.getY()) < -2 || this.stage.y(this.getY()) < -2) {
            return -1;
         }
         double me = this.stage.z(this.getZ()), them = this.stage.z(hunter.getZ());
         int best = -1;
         for (int lane = 0; lane < 6; lane++) {
            double z = Floor14.middle(lane);
            boolean across = Math.abs(me - z) > 3.4 && (me - z) * (them - z) < 0 || Math.abs(them - z) <= 4 && Math.abs(me - z) > 3.4 && Math.abs(me - z) < 10;
            if (across && fires.alive(lane) && (best < 0 || Math.abs(z - them) < Math.abs(Floor14.middle(best) - them))) {
               best = lane;
            }
         }
         return best;
      }

      /** Hauling must leave an answer: never into a fire that is about to break out or burns. */
      private boolean fair(Floor14Fight fires, int lane) {
         int until = lane < 0 || fires == null ? -1 : fires.until(lane);
         return until < 0 || until >= 24;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor14Fight fires = this.fires();
         int lane = this.between(fires, hunter);
         boolean same = Math.abs(hunter.getY() - this.getY()) < 2.5;
         if (this.tickCount % 46 == 0) {
            this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 0.7F, 1.7F + 0.2F * this.random.nextFloat());
         }
         if (lane >= 0 && this.waited < 140 && distance > 3.2) {
            // at the kerb, with the fire's ground before it
            double z = Floor14.middle(lane), side = Math.signum(this.stage.z(this.getZ()) - z);
            double x = Math.clamp(this.stage.x(hunter.getX()), -44, 44);
            Vec3 at = this.stage.world(x, Floor14.ground(x, z + side * 4.6, 0.4), z + side * 4.6);
            if (this.go(at.x, at.y, at.z, 1.3, 1.0)) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
               this.waited++;
            }
         } else {
            this.waited = lane < 0 ? 0 : this.waited;
            this.come(hunter, 2.5, 1.0);
            if (distance < 3.4) {
               this.waited = 0;
            }
         }
         if (this.gap > 0 || !same || !this.clear(hunter)) {
            return;
         }
         if (distance < 3.3 && this.ready(BACKHAND)) {
            this.begin(BACKHAND, 26, 45);
         } else if (distance > 3.0 && distance < 6.8 && this.ready(HAUL) && this.fair(fires, lane) && this.fair(fires, Floor14Fight.laneAt(this.stage == null ? 99 : this.stage.z(hunter.getZ())))) {
            this.begin(HAUL, 34, 90);
         } else if (distance > 2.0 && distance < 7.4 && this.ready(STOKE)) {
            this.begin(STOKE, 42, 130);
         }
      }

      @Override
      void strike(ServerLevel level, int act, ServerPlayer target) {
         int t = this.age;
         switch (act) {
            case HAUL -> {
               this.turn(target, 9, 14.0F);
               if (t == 3) {
                  this.sound(SoundEvents.CHAIN_HIT, 1.8F, 0.6F);
               }
               if (t < 18 && t % 3 == 1) {
                  this.strip(level, 7.0, 1.4);
               }
               if (t == 8) {
                  // it is thrown past them: iron on brick
                  Vec3 at = this.ahead(6.8);
                  level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 1.7F);
                  level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.2, at.z, 8, 0.4, 0.1, 0.4, 0.1);
               }
               if (t == 18) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.5F);
                  for (ServerPlayer player : this.hunters(10.0)) {
                     double[] at = this.line(player);
                     if (at[0] > 0.5 && at[0] < 7.3 && at[1] < 0.95 && Math.abs(player.getY() - this.getY()) < 2.5 && this.clear(player)) {
                        int how = this.blow(player, 0.8F, 0.0);
                        if (how == 2) {
                           this.begin(OPEN, 40, 0);
                           this.sound(SoundEvents.ANVIL_LAND, 1.0F, 1.4F);
                           return;
                        }
                        Floor14Fight fires = this.fires();
                        if (how == 1 && fires != null) {
                           fires.pull(player, this);
                        }
                     }
                  }
               }
               if (t >= 34) {
                  this.done(12);
               }
            }
            case OPEN -> {
               if (t >= 40) {
                  this.done(10);
               }
            }
            case BACKHAND -> {
               this.turn(target, 10, 12.0F);
               if (t == 1) {
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.6F, 1.6F);
               }
               if (t == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  this.cut(3.2, 110.0F, 1.0F, 0.7);
               }
               if (t >= 26) {
                  this.done(10);
               }
            }
            case STOKE -> {
               this.turn(target, 15, 8.0F);
               if (t == 2) {
                  this.sound(SoundEvents.BASALT_BREAK, 1.6F, 0.6F);
                  this.sound(SoundEvents.BREEZE_INHALE, 0.8F, 0.6F);
               }
               if (t < 24) {
                  if (t % 3 == 1) {
                     this.fan(level, 8.0, 40.0F);
                  }
                  Vec3 at = this.ahead(2.4 - t * 0.07);
                  level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y + 0.3 + t * 0.08, at.z, 1, 0.1, 0.1, 0.1, 0.01);
               }
               if (t == 24) {
                  this.sound(SoundEvents.FIRECHARGE_USE, 1.8F, 0.6F);
                  double yaw = Math.toRadians(this.getYRot());
                  for (int i = 0; i < 44; i++) {
                     double a = yaw + Math.toRadians((this.random.nextDouble() - 0.5) * 38), speed = 0.25 + 0.5 * this.random.nextDouble();
                     level.sendParticles(i % 3 == 0 ? ParticleTypes.POOF : ParticleTypes.FLAME, this.getX() - Math.sin(a) * 1.2, this.getY() + 0.5 + this.random.nextDouble() * 0.6, this.getZ() + Math.cos(a) * 1.2, 0, -Math.sin(a), 0.08, Math.cos(a), speed);
                  }
                  this.breathe(8.0, 40.0F, 1.3F, null);
               }
               if (t >= 42) {
                  this.done(14);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      void falling(ServerLevel level, int t) {
         if (t == 2) {
            this.sound(SoundEvents.FIRE_EXTINGUISH, 0.8F, 0.6F);
         } else if (t == 12) {
            this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.2F, 1.4F);
         } else if (t == 25) {
            this.sound(SoundEvents.WOOD_BREAK, 1.8F, 0.5F);
            this.sound(SoundEvents.CHAIN_FALL, 1.4F, 0.6F);
         }
      }
   }

   // ---------------------------------------------------------------- ash

   /** Bring it to the fire. */
   public static final class Pall extends Leftover {
      public static final int HEM = 10, SIFT = 11, FOLD = 12, LOOSE = 13;

      public Pall(EntityType<? extends Pall> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return this.flag(GLOW) ? "pallhot" : "pall";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SAND_FALL, 1.6F, 0.5F);
      }

      @Override
      float cold() {
         return this.act() == LOOSE ? 1.0F : 1.0F / 3.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean struck = super.hurt(source, amount);
         if (struck && this.level() instanceof ServerLevel level) {
            // a hole, and it closes
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1.4, this.getZ(), 6, 0.3, 0.4, 0.3, 0.02);
            this.sound(SoundEvents.SAND_BREAK, 0.8F, 0.6F);
         }
         return struck;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.come(hunter, 1.9, this.flag(GLOW) ? 0.5 : 1.0);
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5 || !this.clear(hunter)) {
            return;
         }
         if (distance < 2.3 && this.ready(FOLD)) {
            this.begin(FOLD, 46, 100);
         } else if (distance < 2.8 && this.ready(HEM)) {
            this.begin(HEM, 26, 40);
         } else if (distance > 2.6 && distance < 6.6 && this.ready(SIFT)) {
            this.begin(SIFT, 36, 110);
         }
      }

      @Override
      void strike(ServerLevel level, int act, ServerPlayer target) {
         int t = this.age;
         switch (act) {
            case HEM -> {
               this.turn(target, 9, 10.0F);
               if (t == 1) {
                  this.sound(SoundEvents.BRUSH_SAND, 1.4F, 0.6F);
               }
               if (t == 13) {
                  this.sound(SoundEvents.SAND_BREAK, 1.4F, 0.7F);
                  if (this.cut(2.8, 120.0F, 0.6F, 0.4)) {
                     this.begin(LOOSE, 30, 0);
                     return;
                  }
               }
               if (t >= 26) {
                  this.done(12);
               }
            }
            case LOOSE -> {
               if (t >= 30) {
                  this.done(10);
               }
            }
            case SIFT -> {
               this.turn(target, 12, 9.0F);
               if (t == 1) {
                  this.sound(SoundEvents.BREEZE_INHALE, 0.9F, 0.8F);
               }
               if (t < 20 && t % 3 == 1) {
                  this.fan(level, 7.0, 50.0F);
               }
               if (t == 20) {
                  this.sound(SoundEvents.SAND_FALL, 2.0F, 0.6F);
                  double yaw = Math.toRadians(this.getYRot());
                  for (int i = 0; i < 40; i++) {
                     double a = yaw + Math.toRadians((this.random.nextDouble() - 0.5) * 48);
                     level.sendParticles(i % 4 == 0 ? ParticleTypes.SMOKE : ParticleTypes.POOF, this.getX() - Math.sin(a), this.getY() + 0.6 + this.random.nextDouble() * 1.4, this.getZ() + Math.cos(a), 0, -Math.sin(a), 0.0, Math.cos(a),
                        0.2 + 0.4 * this.random.nextDouble());
                  }
                  this.breathe(7.0, 50.0F, 0.5F, player -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this));
               }
               if (t >= 36) {
                  this.done(14);
               }
            }
            case FOLD -> {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               if (t == 1) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.2F, 0.5F);
                  this.mark(this.getX(), this.getY(), this.getZ(), 2.4, 25, 1.4F, YELLOW, () -> {
                     this.sound(SoundEvents.FIRECHARGE_USE, 1.6F, 0.5F);
                     this.sound(SoundEvents.SAND_BREAK, 2.0F, 0.5F);
                     this.heat(50);
                  });
               }
               if (t >= 46) {
                  this.done(12);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      void falling(ServerLevel level, int t) {
         if (t == 1) {
            this.sound(SoundEvents.SAND_FALL, 1.8F, 0.7F);
         }
         if (t < 24 && t % 2 == 0) {
            level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 1.6 - t * 0.05, this.getZ(), 10, 0.3, 0.4, 0.3, 0.0);
         }
      }
   }

   // ---------------------------------------------------------------- brass

   /** The fire itself, in a coat of what would not burn. It stops to read. */
   public static final class Tally extends Leftover {
      public static final int SLEEVE = 10, COUNT = 11, BREATH = 12, TOTAL = 13, READ = 14, SCATTER = 15;
      /** Below half: quicker, and Count throws seven. */
      public static final int HALF = 1;

      public Tally(EntityType<? extends Tally> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "tally";
      }

      @Override
      protected int waking() {
         return 50;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 1.8F);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != READ;
      }

      /** The names are lit. Whatever it was doing, it turns to them. */
      void read() {
         if (this.asleep() || this.act() == WAKE) {
            return;
         }
         this.clearFloor();
         this.heat(READS);
         this.begin(READ, 0, 0);
      }

      private static final int READS = Floor14Fight.READS;

      @Override
      void found(ServerLevel level) {
         if (this.stage != null) {
            this.away(level, this.stage.world(0, 0, -53));
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (!this.flag(HALF) && this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.flag(HALF, true);
         }
         int act = this.act();
         // thousands of small plates, like rain on a roof; when they fall silent it is breathing in
         boolean silent = act == SLEEP || act == READ || act == BREATH && this.age < 30 || act == TOTAL && this.age < 32;
         if (!silent && this.tickCount % 5 == 0) {
            this.sound(SoundEvents.CHAIN_STEP, 0.8F, 1.7F + 0.3F * this.random.nextFloat());
            if (this.tickCount % 15 == 0) {
               this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.6F, 1.4F + 0.3F * this.random.nextFloat());
            }
         }
         if (!silent && this.tickCount % 40 == 0) {
            this.sound(SoundEvents.BLAZE_BURN, 1.2F, 0.4F);
         }
         if (this.tickCount % 6 == 0 && this.isAlive()) {
            level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 4.6, this.getZ(), 2, 0.4, 0.3, 0.4, 0.02);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         double speed = this.flag(HALF) ? 1.2 : 1.0;
         if (this.stage == null) {
            this.stalk(hunter, 3.4, speed);
         } else {
            // it keeps to the court, the last break and the last lane
            double x = Math.clamp(this.stage.x(hunter.getX()), -27.0, 27.0), z = Math.clamp(this.stage.z(hunter.getZ()), -54.0, -29.5);
            if (x < -11.5 && z < -40.5 && z > -50.5) {
               x = -11.5; // the stairs
            }
            boolean out = Math.hypot(x - this.stage.x(hunter.getX()), z - this.stage.z(hunter.getZ())) > 1.0;
            Vec3 to = this.stage.world(x, 0, z);
            if (this.go(to.x, to.y, to.z, out ? 1.8 : 3.2, speed)) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
         }
         if (this.gap > 0) {
            return;
         }
         boolean level0 = Math.abs(hunter.getY() - this.getY()) < 3.0;
         if (level0 && this.flag(HALF) && distance < 5.2 && this.ready(TOTAL)) {
            this.begin(TOTAL, 58, 220);
         } else if (level0 && distance < 4.4 && this.ready(SLEEVE)) {
            this.begin(SLEEVE, 34, 45);
         } else if (level0 && distance < 11.0 && this.ready(BREATH) && this.clear(hunter)) {
            this.begin(BREATH, 72, 150);
         } else if (this.ready(COUNT) && distance < 60.0) {
            this.begin(COUNT, 70, 140);
         }
      }

      @Override
      void strike(ServerLevel level, int act, ServerPlayer target) {
         int t = this.age;
         switch (act) {
            case SLEEVE -> {
               this.turn(target, 13, 8.0F);
               if (t < 16 && t % 3 == 0) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 1.4F + t * 0.03F);
               }
               if (t == 15) {
                  Vec3 at = this.ahead(1.6);
                  Fx.shards(level, at.x, at.y + 3.4, at.z, 12, 0.4, 0.2, YELLOW);
               }
               if (t == 18) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
                  this.sound(SoundEvents.CHAIN_BREAK, 1.8F, 1.3F);
                  if (this.cut(4.6, 140.0F, 1.4F, 0.9)) {
                     this.begin(SCATTER, 40, 0);
                     this.sound(SoundEvents.CHAIN_FALL, 2.0F, 1.6F);
                     return;
                  }
               }
               if (t >= 34) {
                  this.done(14);
               }
            }
            case SCATTER -> {
               if (t >= 40) {
                  this.done(10);
               }
            }
            case COUNT -> {
               this.turn(target, 60, 5.0F);
               if (t == 2 || t == 6 || t == 10) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 1.9F);
               }
               int many = this.flag(HALF) ? 7 : 5;
               if (t >= 16 && (t - 16) % 9 == 0 && (t - 16) / 9 < many && target != null) {
                  double x = target.getX(), y = target.getY(), z = target.getZ();
                  this.mark(x, y, z, 1.5, 18, 0.6F, YELLOW, () -> level.playSound(null, x, y, z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.5F, 1.8F));
                  level.playSound(null, x, y, z, SoundEvents.CHAIN_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.9F);
                  if (this.stage != null) {
                     this.stage.prop("tag", this.stage.x(x), this.stage.y(y), this.stage.z(z), this.getYRot(), 0).size(1.6F).passing(34);
                  }
               }
               if (t >= 16 + 9 * many + 4) {
                  this.done(14);
               }
            }
            case BREATH -> {
               this.turn(target, 18, 5.0F);
               if (t == 1) {
                  this.sound(SoundEvents.BREEZE_INHALE, 2.4F, 0.4F);
               }
               if (t < 28) {
                  if (t % 3 == 1) {
                     this.fan(level, 12.0, 50.0F);
                  }
                  for (int i = 0; i < 2; i++) {
                     double a = this.random.nextDouble() * Math.PI * 2, d = 4 + 3 * this.random.nextDouble();
                     level.sendParticles(ParticleTypes.POOF, this.getX() + Math.cos(a) * d, this.getY() + 0.15, this.getZ() + Math.sin(a) * d, 0, -Math.cos(a), 0.0, -Math.sin(a), 0.35);
                  }
               }
               if (t == 28) {
                  this.sound(SoundEvents.FIRECHARGE_USE, 3.0F, 0.4F);
                  this.sound(SoundEvents.BLAZE_SHOOT, 2.4F, 0.4F);
                  this.breathe(12.0, 50.0F, 1.8F, null);
                  // it has blown itself hollow
                  this.heat(40);
               }
               if (t >= 28 && t < 36) {
                  double yaw = Math.toRadians(this.getYRot());
                  for (int i = 0; i < 16; i++) {
                     double a = yaw + Math.toRadians((this.random.nextDouble() - 0.5) * 46);
                     level.sendParticles(i % 6 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, this.getX() - Math.sin(a) * 1.6, this.getY() + 0.5 + this.random.nextDouble() * 2.4, this.getZ() + Math.cos(a) * 1.6, 0, -Math.sin(a), -0.04,
                        Math.cos(a), 0.4 + 0.5 * this.random.nextDouble());
                  }
               }
               if (t >= 72) {
                  this.done(12);
               }
            }
            case TOTAL -> {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               if (t == 1) {
                  this.sound(SoundEvents.BREEZE_INHALE, 2.4F, 0.6F);
                  this.mark(this.getX(), this.getY(), this.getZ(), 5.0, 31, 2.6F, YELLOW, () -> {
                     this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.6F);
                     this.sound(SoundEvents.CHAIN_BREAK, 3.0F, 1.0F);
                     level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.8, this.getZ(), 90, 2.2, 0.5, 2.2, 0.12);
                     Fx.shards(level, this.getX(), this.getY() + 1.6, this.getZ(), 40, 2.0, 0.5, YELLOW);
                  });
               }
               if (t >= 58) {
                  this.done(16);
               }
            }
            case READ -> {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               this.face(this.getX(), this.getZ() - 5.0, 14.0F);
               if (t >= READS) {
                  this.done(20);
               }
            }
            default -> this.done(10);
         }
      }

      @Override
      protected int dying() {
         return 84;
      }

      @Override
      void falling(ServerLevel level, int t) {
         if (t == 1) {
            this.sound(SoundEvents.FIRE_EXTINGUISH, 2.0F, 0.4F);
         }
         if (t >= 24 && t < 76 && t % 3 == 0) {
            this.sound(t % 2 == 0 ? SoundEvents.CHAIN_FALL : SoundEvents.CHAIN_PLACE, 1.6F, 1.3F + 0.6F * this.random.nextFloat());
         }
         if (t == 80) {
            this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 2.0F);
         }
      }
   }
}
