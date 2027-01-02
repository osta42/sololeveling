package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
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
         return this.open(this.position().add(0, Math.min(1.6, this.getBbHeight() * 0.7), 0), player.position().add(0, 1.0, 0));
      }

      boolean open(Vec3 from, Vec3 to) {
         return this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      /** Room for its body here, and floor under it. */
      boolean stands(Vec3 at) {
         var box = this.getDimensions(this.getPose()).makeBoundingBox(at).deflate(0.05);
         return this.level().noCollision(this, box.move(0, 0.1, 0)) && !this.level().noCollision(this, box.move(0, -1.2, 0));
      }

      private int side = this.random.nextBoolean() ? 1 : -1;

      /**
       * Goes round its hunter with its face to them, no nearer than {@code near} and no farther than {@code far}. It turns
       * about before a wall or a stair. From far off, or with bricks between, it walks as always.
       */
      void sidle(ServerPlayer hunter, double near, double far, double speed) {
         double x = this.getX() - hunter.getX(), z = this.getZ() - hunter.getZ(), d = Math.hypot(x, z);
         if (d < 0.1 || d > far + 2.0 || Math.abs(hunter.getY() - this.getY()) > 2.5 || !this.clear(hunter)) {
            this.come(hunter, near, speed);
            return;
         }
         this.getNavigation().stop();
         this.going = false;
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         if (!this.onGround() || this.hurtTime > 0) {
            return;
         }
         double out = d < near ? 1.0 : d > far ? -1.0 : 0.0, v = this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 0.75 * speed;
         for (int i = 0; i < 2; i++) {
            Vec3 way = new Vec3((x * out - z * this.side) / d, 0, (z * out + x * this.side) / d).normalize();
            Vec3 next = this.position().add(way.scale(1.1));
            if (this.stands(next) || this.stands(next.add(0, 1, 0))) {
               this.setDeltaMovement(way.x * v, this.getDeltaMovement().y, way.z * v);
               return;
            }
            this.side = -this.side;
         }
      }

      /** An area now, by the shared rule, that leaves a wound on whoever it hurt. */
      void burst(double x, double y, double z, double radius, float power, Wounds.Kind wound) {
         Map<ServerPlayer, Float> before = new HashMap<>();
         for (ServerPlayer player : this.hunters(radius + 8.0)) {
            before.put(player, player.getHealth() + player.getAbsorptionAmount());
         }
         Fight.burst(this, x, y, z, radius, this.power(power), Fight.blocks(this));
         before.forEach((player, had) -> {
            if (player.getHealth() + player.getAbsorptionAmount() < had) {
               Wounds.add(player, wound, this, 1);
            }
         });
      }

      /** One blow from a limb or a tool: 0 it missed, 1 it struck, 2 it was turned aside. {@code push} is a share of how far its blows throw. */
      int blow(ServerPlayer player, float power, double push) {
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            if (push > 0) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * push, 0.35);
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
      void breathe(double reach, float arc, float power, double push, java.util.function.Consumer<ServerPlayer> then) {
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            if (flat(this.getX(), this.getZ(), player) <= reach + 0.3 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.5 && this.clear(player)
               && this.burnt(player, power)) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * push, 0.3);
               if (then != null) {
                  then.accept(player);
               }
            }
         }
      }

      void dust(ServerLevel level, double x, double z, float size) {
         ParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(YELLOW).toVector3f(), size);
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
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

      /** Both edges of a way from one point to another, in yellow. */
      void way(ServerLevel level, Vec3 from, Vec3 to, double wide) {
         Vec3 along = to.subtract(from).multiply(1, 0, 1);
         double far = along.length();
         if (far < 0.1) {
            return;
         }
         along = along.scale(1.0 / far);
         for (double d = 0.4; d <= far; d += 0.55) {
            for (int e = -1; e <= 1; e += 2) {
               this.dust(level, from.x + along.x * d - along.z * wide / 2 * e, from.z + along.z * d + along.x * wide / 2 * e, 1.3F);
            }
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
      public static final int ROLL = 10, CRACK = 11, LIES = 12, RIDE = 13, BOUNCE = 14;
      /** It died with a hunter near: it swells, and bursts. */
      public static final int BURSTS = 1;
      private static final double SPEED = 0.62;
      private static final int FUSE = 16;
      private final Set<UUID> struck = new HashSet<>();
      /** Where this roll goes, corner by corner. */
      private List<Vec3> course = List.of();
      private int leg;
      private double run;
      private Float bank;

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
         if (this.ready(ROLL) || this.ready(CRACK) && distance < 5.0) {
            this.come(hunter, 1.6, 1.0);
         } else {
            // it has done its worst for now: round them, out of a sword's reach
            this.sidle(hunter, 4.2, 6.0, 1.0);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (distance < 2.3 && this.ready(CRACK)) {
            this.begin(CRACK, 54, 120);
         } else if (distance < 7.5 && distance > 1.4 && this.ready(ROLL) && this.clear(hunter)) {
            this.bank = null;
            this.begin(ROLL, 34, 60);
         } else if (distance < 13.0 && this.ready(ROLL) && this.tickCount % 10 == 0 && !this.clear(hunter)) {
            // bricks between: round the corner, off a wall
            this.bank = this.corner(hunter);
            if (this.bank != null) {
               this.begin(ROLL, 34, 60);
            }
         }
      }

      /** The way a roll takes if it sets out like this: eight blocks, and seven more from each of two walls. */
      private List<Vec3> course(float yaw) {
         List<Vec3> all = new ArrayList<>();
         double a = Math.toRadians(yaw), left = 8.0, half = this.getBbWidth() / 2.0;
         Vec3 way = new Vec3(-Math.sin(a), 0, Math.cos(a)), at = this.position().add(0, 1.15, 0);
         all.add(at);
         for (int i = 0; i < 3; i++) {
            BlockHitResult hit = this.level().clip(new ClipContext(at, at.add(way.scale(left + half)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() == HitResult.Type.MISS || hit.getDirection().getAxis().isVertical()) {
               all.add(at.add(way.scale(left)));
               break;
            }
            boolean x = hit.getDirection().getAxis() == net.minecraft.core.Direction.Axis.X;
            double into = Math.max(0.2, Math.abs(x ? way.x : way.z));
            at = at.add(way.scale(Math.max(0.0, hit.getLocation().distanceTo(at) - half / into)));
            all.add(at);
            way = x ? new Vec3(-way.x, 0, way.z) : new Vec3(way.x, 0, -way.z);
            left = 7.0;
         }
         return all;
      }

      /** A direction whose rebound passes this hunter, or null. */
      private Float corner(ServerPlayer hunter) {
         for (int i = 0; i < 24; i++) {
            float yaw = i * 15.0F;
            List<Vec3> way = this.course(yaw);
            for (int k = 1; k + 1 < way.size(); k++) {
               Vec3 a = way.get(k), b = way.get(k + 1), d = b.subtract(a);
               double t = Math.clamp(hunter.position().subtract(a).multiply(1, 0, 1).dot(d) / Math.max(0.01, d.lengthSqr()), 0.0, 1.0);
               if (flat(a.x + d.x * t, a.z + d.z * t, hunter) < 0.9) {
                  return yaw;
               }
            }
         }
         return null;
      }

      /** One tick along its course: hits whom it meets, and springs off walls. False once the way is over. */
      private boolean rolling(ServerLevel level, float power) {
         if (this.leg + 1 >= this.course.size()) {
            return false;
         }
         Vec3 from = this.course.get(this.leg), way = this.course.get(this.leg + 1).subtract(from);
         double far = way.length();
         if (this.run >= far - 0.2 || this.run > 1.5 && this.horizontalCollision) {
            this.leg++;
            this.run = 0;
            if (this.leg + 1 >= this.course.size()) {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               return false;
            }
            Vec3 next = this.course.get(this.leg + 1);
            this.struck.clear();
            this.face(next.x + (next.x - this.course.get(this.leg).x), next.z + (next.z - this.course.get(this.leg).z), 360.0F);
            this.begin(BOUNCE, 0, 0);
            this.sound(SoundEvents.GLASS_BREAK, 1.2F, 0.8F);
            this.sound(SoundEvents.ANVIL_LAND, 0.6F, 1.5F);
            level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.6, this.getZ(), 6, 0.3, 0.3, 0.3, 0.0);
            return true;
         }
         way = way.scale(1.0 / far);
         this.setDeltaMovement(way.x * SPEED, this.getDeltaMovement().y, way.z * SPEED);
         this.run += SPEED;
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.BASALT_BREAK, 1.0F, 0.8F);
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.2, this.getZ(), 4, 0.3, 0.1, 0.3, 0.01);
         }
         for (ServerPlayer player : this.hunters(3.0)) {
            double[] at = this.line(player);
            if (at[0] > -0.5 && at[0] < 1.4 && at[1] < 1.1 && Math.abs(player.getY() - this.getY()) < 1.5 && this.struck.add(player.getUUID()) && this.blow(player, power, 1.0) == 2) {
               // back the way it came
               this.begin(LIES, 30, 0);
               this.setDeltaMovement(-way.x * 1.35, 0.38, -way.z * 1.35);
               this.hasImpulse = true;
               this.sound(SoundEvents.GLASS_BREAK, 1.4F, 0.6F);
               return true;
            }
         }
         return true;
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
               if (this.bank != null) {
                  double a = Math.toRadians(this.bank);
                  this.face(this.getX() - Math.sin(a) * 5, this.getZ() + Math.cos(a) * 5, 30.0F);
               } else {
                  this.turn(target, 10, 18.0F);
               }
               if (t == 1) {
                  this.struck.clear();
                  this.course = List.of();
                  this.leg = 0;
                  this.run = 0;
                  this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.5F);
               }
               if (t < 16) {
                  this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                  if (t <= 13 && t % 3 == 1) {
                     // the whole way is shown, round the corners too
                     this.course = this.course(this.getYRot());
                  }
                  if (t % 3 == 1) {
                     for (int i = 0; i + 1 < this.course.size(); i++) {
                        this.way(level, this.course.get(i), this.course.get(i + 1), 1.6);
                     }
                  }
                  return;
               }
               if (!this.rolling(level, 0.7F) && t >= 34 || t >= 40) {
                  this.done(12);
               }
            }
            case BOUNCE -> {
               if (t < 3) {
                  // flat against the bricks
                  this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               } else if (!this.rolling(level, 0.5F) && t >= 19 || t >= 26) {
                  this.done(14);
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
         return 46;
      }

      @Override
      void falling(ServerLevel level, int t) {
         if (t == 1) {
            this.flag(BURSTS, !this.hunters(5.0).isEmpty());
            if (this.flag(BURSTS)) {
               this.sound(SoundEvents.CREEPER_PRIMED, 1.0F, 1.3F);
            }
         }
         int since = t;
         if (this.flag(BURSTS)) {
            double wide = 2.0 * WIDER;
            if (t < FUSE) {
               if (t % 3 == 1) {
                  circle(level, this.getX(), this.getY() + 0.15, this.getZ(), wide, YELLOW, 22);
                  this.sound(SoundEvents.GLASS_HIT, 1.3F, 0.6F + t * 0.07F);
               }
               return;
            }
            since = t - FUSE + 1;
            if (since == 1) {
               this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 1.5F);
               level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.6, this.getZ(), 16, 0.5, 0.3, 0.5, 0.0);
               level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 34, 0.9, 0.3, 0.9, 0.1);
               this.burst(this.getX(), this.getY(), this.getZ(), wide, 0.8F, Wounds.Kind.BURN);
            }
         }
         if (since == 1) {
            this.sound(SoundEvents.BASALT_BREAK, 1.6F, 0.6F);
            this.sound(SoundEvents.GLASS_BREAK, 1.2F, 0.7F);
         } else if (since == 14) {
            this.sound(SoundEvents.CHAIN_PLACE, 0.8F, 1.8F);
         }
      }
   }

   // ---------------------------------------------------------------- char

   /** Never have the lane between you. */
   public static final class Raker extends Leftover {
      public static final int HAUL = 10, BACKHAND = 11, STOKE = 12, OPEN = 13, EMBERS = 14, VAULT = 15;
      private static final int FLIGHT = 15;
      private int waited;
      private final List<Vec3> spots = new ArrayList<>();
      private Vec3 over;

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

      /** The far kerb of a living lane beside it, if the hunter is on this side and there is room to come down; else null. */
      private Vec3 across(Floor14Fight fires, ServerPlayer hunter) {
         if (fires == null || this.stage.y(this.getY()) < -2 || !this.onGround()) {
            return null;
         }
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), them = this.stage.z(hunter.getZ());
         for (int lane = 0; lane < 6; lane++) {
            double middle = Floor14.middle(lane), side = Math.signum(z - middle), far = Math.abs(z - middle);
            if (!fires.alive(lane) || far < 3.4 || far > 7.0 || (them - middle) * side < 1.0) {
               continue;
            }
            for (int i = 0; i < 5; i++) {
               double tx = Math.clamp(x + (i + 1) / 2 * (i % 2 == 0 ? 2.5 : -2.5), -42, 42), tz = middle - side * 4.9, high = Floor14.ground(tx, tz, 0.6);
               Vec3 at = this.stage.world(tx, high, tz);
               if (Math.abs(at.y - this.getY()) < 1.1 && Floor14.ground((x + tx) / 2, middle, 1.0) < high + 1.0 && this.stands(at) && this.open(this.position().add(0, 1.4, 0), at.add(0, 1.4, 0))
                  && this.open(this.position().add(0, 4.0, 0), at.add(0, 4.0, 0))) {
                  return at;
               }
            }
         }
         return null;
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
            if (this.ready(BACKHAND)) {
               this.come(hunter, 2.5, 1.0);
            } else {
               // a rake's length off, round them
               this.sidle(hunter, 4.0, 6.0, 1.0);
            }
            if (distance < 3.4) {
               this.waited = 0;
            }
         }
         if (this.gap > 0 || !same || !this.clear(hunter)) {
            return;
         }
         if (lane < 0 && distance < 5.5 && this.ready(VAULT) && !this.ready(BACKHAND)) {
            this.over = this.across(fires, hunter);
            if (this.over != null) {
               this.waited = 0;
               this.begin(VAULT, 38, 200);
               return;
            }
         }
         if (distance < 3.3 && this.ready(BACKHAND)) {
            this.begin(BACKHAND, 26, 45);
         } else if (distance > 4.5 && distance < 13.0 && this.ready(EMBERS)) {
            this.begin(EMBERS, 46, 150);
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
            case EMBERS -> {
               this.turn(target, 10, 14.0F);
               if (t == 1) {
                  this.spots.clear();
               }
               if (t == 3 || t == 9 || t == 15) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
                  this.sound(SoundEvents.BASALT_BREAK, 1.4F, 0.7F);
               }
               if (t > 3 && t < 22) {
                  // it draws them together out of the ash, beside its feet
                  Vec3 at = this.ahead(1.5);
                  level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y + 0.15, at.z, 1 + t / 6, 0.7, 0.05, 0.7, 0.01);
               }
               if (t == 10) {
                  double d = target == null ? 7.0 : Math.clamp(flat(this.getX(), this.getZ(), target), 3.5, 12.0), y = target != null && Math.abs(target.getY() - this.getY()) < 2.5 ? target.getY() : this.getY();
                  Vec3 from = this.position().add(0, 1.2, 0);
                  for (int i = -2; i <= 2; i++) {
                     double a = Math.toRadians(this.getYRot() + i * 27), far = Math.abs(i) == 2 ? d * 0.8 : d;
                     Vec3 at = new Vec3(this.getX() - Math.sin(a) * far, y, this.getZ() + Math.cos(a) * far);
                     if (this.open(from, at.add(0, 0.8, 0))) {
                        this.spots.add(at);
                        this.markExactly(at.x, at.y, at.z, 1.5, 12 + (int)Math.max(6, far / 1.1), 0.0F, YELLOW, null);
                     }
                  }
               }
               if (t == 22) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
                  this.sound(SoundEvents.FIRECHARGE_USE, 1.6F, 0.8F);
                  Vec3 from = this.ahead(1.5).add(0, 0.7, 0);
                  for (Vec3 at : this.spots) {
                     Fight.hurl(this, from, at.add(0, 0.1, 0), Blocks.MAGMA_BLOCK.defaultBlockState(), 0.34F, this.power(0.55F), 1.5).landed = down -> {
                        level.sendParticles(ParticleTypes.LAVA, down.x, down.y + 0.2, down.z, 5, 0.3, 0.1, 0.3, 0.0);
                        level.sendParticles(ParticleTypes.FLAME, down.x, down.y + 0.2, down.z, 12, 0.5, 0.1, 0.5, 0.04);
                        for (ServerPlayer player : this.hunters(40.0)) {
                           // struck by it just now
                           if (player.position().distanceTo(down) < 2.2 && player.hurtTime >= 9 && player.getLastHurtByMob() == this) {
                              Wounds.add(player, Wounds.Kind.BURN, this, 1);
                           }
                        }
                     };
                  }
                  this.spots.clear();
               }
               if (t >= 46) {
                  this.done(12);
               }
            }
            case VAULT -> {
               if (this.over == null) {
                  // only shown
                  if (t >= 38) {
                     this.done(10);
                  }
                  return;
               }
               if (t < 10) {
                  this.face(this.over.x, this.over.z, 24.0F);
               }
               if (t == 2) {
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.6F, 1.5F);
               }
               if (t == 10) {
                  // over the fire's ground on its own rake
                  this.over = this.over.subtract(this.position()).multiply(1, 0, 1).scale(1.0 / FLIGHT);
                  this.setDeltaMovement(this.over.x, 0.64, this.over.z);
                  this.hasImpulse = true;
                  this.sound(SoundEvents.ANVIL_LAND, 0.7F, 1.6F);
                  this.sound(SoundEvents.WOOD_BREAK, 1.2F, 0.6F);
               } else if (t > 10 && t < 10 + FLIGHT) {
                  this.setDeltaMovement(this.over.x, this.getDeltaMovement().y, this.over.z);
                  level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.6, this.getZ(), 4, 0.4, 0.3, 0.4, 0.0);
               } else if (t == 10 + FLIGHT) {
                  this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                  this.sound(SoundEvents.BASALT_BREAK, 1.4F, 0.5F);
                  level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1, this.getZ(), 14, 0.5, 0.05, 0.5, 0.04);
               } else if (t > 10 + FLIGHT && target != null) {
                  this.face(target.getX(), target.getZ(), 16.0F);
               }
               if (t >= 38) {
                  this.done(6);
               }
            }
            case BACKHAND -> {
               this.turn(target, 10, 12.0F);
               if (t == 1) {
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.6F, 1.6F);
               }
               if (t == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  this.cut(3.2, 110.0F, 1.0F, 1.0);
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
                  this.breathe(8.0, 40.0F, 1.3F, 1.0, null);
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
      public static final int HEM = 10, SIFT = 11, FOLD = 12, LOOSE = 13, WRAP = 14, HELD = 15;
      private static final int HOLDS = 36;
      private int last;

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
         if (this.tickCount - this.last > 1 || this.tickCount % 60 == 0) {
            // after each attack: to whoever stands farthest from their friends
            hunter = this.alone(hunter);
            this.prey(hunter);
            distance = flat(this.getX(), this.getZ(), hunter);
         }
         this.last = this.tickCount;
         double speed = this.flag(GLOW) ? 0.5 : 1.0;
         if (this.gap <= 0 && (this.ready(FOLD) || this.ready(HEM) || !this.flag(GLOW) && this.ready(WRAP))) {
            this.come(hunter, 1.9, speed);
         } else {
            this.sidle(hunter, 3.6, 5.4, speed);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5 || !this.clear(hunter)) {
            return;
         }
         if (distance < 3.6 && !this.flag(GLOW) && this.ready(WRAP) && Holds.can(hunter) && this.quiet(hunter)) {
            this.begin(WRAP, 36, 240);
         } else if (distance < 2.3 && this.ready(FOLD)) {
            this.begin(FOLD, 46, 100);
         } else if (distance < 2.8 && this.ready(HEM)) {
            this.begin(HEM, 26, 40);
         } else if (distance > 2.6 && distance < 6.6 && this.ready(SIFT)) {
            this.begin(SIFT, 36, 110);
         }
      }

      private ServerPlayer alone(ServerPlayer hunter) {
         List<ServerPlayer> all = this.hunters(this.reaches());
         if (all.size() < 2) {
            return hunter;
         }
         ServerPlayer best = hunter;
         double most = -1;
         for (ServerPlayer one : all) {
            double least = 1e9;
            for (ServerPlayer other : all) {
               least = other == one ? least : Math.min(least, other.distanceToSqr(one));
            }
            if (least > most) {
               most = least;
               best = one;
            }
         }
         return best;
      }

      /** Ticks until the ground this one stands on burns, 0 while it does, -1 if nothing is coming. */
      private int fire(ServerPlayer player) {
         Floor14Fight fires = this.fires();
         return fires == null || this.stage.y(player.getY()) < -2 ? -1 : fires.until(Floor14Fight.laneAt(this.stage.z(player.getZ())));
      }

      private boolean quiet(ServerPlayer player) {
         return this.fire(player) < 0;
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
                  if (this.cut(2.8, 120.0F, 0.6F, 0.7)) {
                     this.begin(LOOSE, 30, 0);
                     return;
                  }
               }
               if (t >= 26) {
                  this.done(12);
               }
            }
            case WRAP -> {
               this.turn(target, 13, 10.0F);
               if (t == 1) {
                  this.sound(SoundEvents.BRUSH_SAND, 1.6F, 0.4F);
                  this.sound(SoundEvents.BREEZE_INHALE, 0.8F, 1.1F);
               }
               if (t < 18 && t % 3 == 1) {
                  this.strip(level, 3.8, 2.0);
               }
               if (t >= 14 && t < 18 && this.stands(this.ahead(0.7))) {
                  this.lunge(0.34, this.getDeltaMovement().y);
               }
               if (t == 18) {
                  this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                  this.sound(SoundEvents.SAND_BREAK, 1.8F, 0.5F);
                  ServerPlayer caught = null;
                  for (ServerPlayer player : this.hunters(6.0)) {
                     double[] at = this.line(player);
                     if (at[0] > -0.6 && at[0] < 2.4 && at[1] < 1.2 && Math.abs(player.getY() - this.getY()) < 2.0 && this.clear(player) && (caught == null || player == target)) {
                        caught = player;
                     }
                  }
                  int how = caught == null ? 0 : this.blow(caught, 0.5F, 0.0);
                  if (how == 2) {
                     this.begin(LOOSE, 30, 0);
                     return;
                  }
                  if (how == 1) {
                     Wounds.add(caught, Wounds.Kind.ROT, this, 1);
                     if (Holds.seize(this, caught, HOLDS, 0.35, 0.1, this::spit)) {
                        this.begin(HELD, 0, 0);
                        return;
                     }
                  }
               }
               if (t >= 36) {
                  this.done(14);
               }
            }
            case HELD -> {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               ServerPlayer held = Holds.of(this);
               if (held == null) {
                  // a friend has cut them out: it hangs in rags, and blows count in full
                  this.sound(SoundEvents.SAND_BREAK, 2.0F, 0.9F);
                  level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1.4, this.getZ(), 24, 0.5, 0.7, 0.5, 0.05);
                  this.begin(LOOSE, 30, 0);
                  return;
               }
               int fire = this.fire(held);
               if (this.flag(GLOW) || fire >= 0 && fire <= 16 || t > HOLDS + 20) {
                  // baked, it cannot hold; and it will not wait for that with its arms full
                  Holds.drop(this);
                  this.begin(LOOSE, 30, 0);
                  return;
               }
               if (t % 12 == 0) {
                  this.burnt(held, 0.15F);
                  this.sound(SoundEvents.BRUSH_SAND, 1.2F, 0.5F);
               }
               if (t == 18) {
                  Wounds.add(held, Wounds.Kind.ROT, this, 1);
               }
               if (t % 4 == 0) {
                  level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 1.2, this.getZ(), 10, 0.6, 0.6, 0.6, 0.0);
                  // seen from across the hall: this one needs a friend
                  circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 1.3, Wounds.Kind.ROT.colour, 10);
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
                  this.breathe(7.0, 50.0F, 0.5F, 0.5, player -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this));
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

      /** Nobody came: it lets them out, a few blocks off. */
      private void spit(ServerPlayer player) {
         this.sound(SoundEvents.SAND_FALL, 1.8F, 0.8F);
         Holds.toss(this, player, 4.0, this.power(0.4F));
         if (this.act() == HELD) {
            this.done(24);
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
      public static final int SLEEVE = 10, COUNT = 11, BREATH = 12, TOTAL = 13, READ = 14, SCATTER = 15, NAME = 16, SMOKE = 17;
      /** Below half: quicker, and Count throws seven. */
      public static final int HALF = 1;

      private static final int THROWS = 30, APPEARS = 24;
      private Vec3 to;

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

      /** While it reads, and while it has blown itself hollow, its back is where a hunter should be. */
      @Override
      protected boolean kicks() {
         return this.act() != READ && this.act() != BREATH;
      }

      /** Somewhere in its court beside or behind this hunter, or null. */
      private Vec3 behind(ServerPlayer hunter) {
         double from = Math.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX());
         for (int i = 0; i < 9; i++) {
            double a = from + Math.toRadians((i + 1) / 2 * (i % 2 == 0 ? 40 : -40));
            Vec3 at = new Vec3(hunter.getX() + Math.cos(a) * 3.4, this.getY(), hunter.getZ() + Math.sin(a) * 3.4);
            if (this.stage != null) {
               double x = this.stage.x(at.x), z = this.stage.z(at.z);
               if (Math.abs(x) > 27 || z < -54 || z > -29.5 || x < -11.5 && z < -40.5 && z > -50.5) {
                  continue;
               }
               at = this.stage.world(x, 0, z);
            }
            if (this.stands(at) && this.open(hunter.position().add(0, 1.2, 0), at.add(0, 1.2, 0))) {
               return at;
            }
         }
         return null;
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
         this.numbered(level);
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
         } else if (this.ready(NAME) && distance < 28.0 && !named(hunter) && this.clear(hunter)) {
            this.begin(NAME, 48, 260);
         } else if (level0 && distance < 4.4 && this.ready(SLEEVE)) {
            this.begin(SLEEVE, 34, 45);
         } else if (level0 && distance < 11.0 && this.ready(BREATH) && this.clear(hunter)) {
            this.begin(BREATH, 72, 150);
         } else if (level0 && distance > 6.0 && this.ready(SMOKE) && (this.to = this.behind(hunter)) != null) {
            this.begin(SMOKE, 44, this.flag(HALF) ? 160 : 260);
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
                  if (this.cut(4.6, 140.0F, 1.3F, 1.0)) {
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
                  // one for whom it looks at, the next for somebody else
                  List<ServerPlayer> all = this.hunters(60.0);
                  int n = (t - 16) / 9;
                  all.remove(target);
                  target = n % 2 == 0 || all.isEmpty() ? target : all.get(n / 2 % all.size());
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
            case NAME -> {
               this.turn(target, THROWS, 9.0F);
               if (t == 4 || t == 12 || t == 20) {
                  // it takes one off its own coat, and looks for whose it is
                  this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 1.2F + t * 0.03F);
                  this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.6F, 0.8F + t * 0.03F);
               }
               if (t < THROWS && t % 3 == 1 && target != null) {
                  circle(level, target.getX(), target.getY() + 0.15, target.getZ(), 1.9 - t * 0.04, YELLOW, 14);
                  circle(level, target.getX(), target.getY() + 2.3, target.getZ(), 0.35, YELLOW, 5);
               }
               if (t == THROWS && target != null) {
                  this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 1.7F);
                  Vec3 from = this.ahead(1.4).add(0, 3.4, 0), way = target.position().add(0, 1.2, 0).subtract(from);
                  if (way.length() < 34.0 && this.clear(target)) {
                     for (double d = 0; d < 1; d += 0.05) {
                        Fx.shards(level, from.x + way.x * d, from.y + way.y * d, from.z + way.z * d, 2, 0.05, 0.02, YELLOW);
                     }
                     int how = this.blow(target, 0.5F, 0.3);
                     if (how == 1) {
                        name(target, this);
                     } else if (how == 2) {
                        // sent back: it must read its own
                        this.heat(60);
                        this.begin(SCATTER, 40, 0);
                        this.sound(SoundEvents.CHAIN_FALL, 2.0F, 1.6F);
                        return;
                     }
                  }
               }
               if (t >= 48) {
                  this.done(10);
               }
            }
            case SMOKE -> {
               this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
               if (t == 1) {
                  this.sound(SoundEvents.FIRE_EXTINGUISH, 1.6F, 0.5F);
                  this.sound(SoundEvents.CHAIN_FALL, 1.6F, 1.6F);
                  if (this.to != null) {
                     this.mark(this.to.x, this.to.y, this.to.z, 1.7, APPEARS - 2, 0.6F, YELLOW, null);
                  }
               }
               if (t < APPEARS && t % 2 == 0) {
                  this.smoke(level, this.position(), 4);
                  if (this.to != null) {
                     this.smoke(level, this.to, 1 + t / 6);
                  }
               }
               if (t == APPEARS) {
                  if (this.to != null) {
                     this.teleportTo(this.to.x, this.to.y, this.to.z);
                     this.to = null;
                  }
                  this.smoke(level, this.position(), 14);
                  this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 1.5F);
                  this.sound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.6F);
               }
               if (t >= APPEARS && target != null) {
                  this.face(target.getX(), target.getZ(), t == APPEARS ? 360.0F : 9.0F);
               }
               if (t >= 44) {
                  this.done(8);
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
                  this.breathe(12.0, 50.0F, 1.5F, 1.0, null);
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
                  this.mark(this.getX(), this.getY(), this.getZ(), 5.0, 31, 1.6F, YELLOW, () -> {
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

      private void smoke(ServerLevel level, Vec3 at, int count) {
         level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.6, at.z, count * 3, 0.8, 1.3, 0.8, 0.02);
         level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.6, at.z, count, 0.8, 0.5, 0.8, 0.01);
      }

      /** The number hangs over whoever carries it, for their friends to see as well. */
      private void numbered(ServerLevel level) {
         if (this.tickCount % 4 != 0) {
            return;
         }
         for (ServerPlayer player : this.hunters(80.0)) {
            Named one = NAMED.get(player.getUUID());
            if (one != null && one.by == this && named(player)) {
               circle(level, player.getX(), player.getY() + 2.4, player.getZ(), 0.4, YELLOW, 6);
               if (this.tickCount % 20 == 0) {
                  level.playSound(null, player.blockPosition(), SoundEvents.CHAIN_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.9F);
               }
            }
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

   // ---------------------------------------------------------------- whose number it has

   private static final int NAMED_FOR = 120;
   private static final float NAMED_MORE = 1.2F;

   private record Named(Tally by, long until) {
   }

   private static final Map<UUID, Named> NAMED = new HashMap<>();

   private static void name(ServerPlayer player, Tally by) {
      long now = by.level().getGameTime();
      NAMED.values().removeIf(one -> one.until <= now || !one.by.isAlive());
      NAMED.put(player.getUUID(), new Named(by, now + NAMED_FOR));
      player.displayClientMessage(net.minecraft.network.chat.Component.translatable("floor14.named").withColor(YELLOW), true);
   }

   private static boolean named(ServerPlayer player) {
      Named one = NAMED.get(player.getUUID());
      return one != null && one.by.isAlive() && !one.by.isRemoved() && one.by.level() == player.level() && one.until > player.level().getGameTime();
   }

   /** Whoever is named takes a fifth more from every creature, until it is over or the Tally is. */
   @EventBusSubscriber(modid = SoloLeveling.MODID)
   public static final class Numbers {
      private Numbers() {
      }

      @SubscribeEvent
      public static void onIncoming(LivingIncomingDamageEvent event) {
         if (!NAMED.isEmpty() && event.getEntity() instanceof ServerPlayer player && event.getSource().getEntity() instanceof net.minecraft.world.entity.Mob && named(player)) {
            event.setAmount(event.getAmount() * NAMED_MORE);
         }
      }
   }
}
