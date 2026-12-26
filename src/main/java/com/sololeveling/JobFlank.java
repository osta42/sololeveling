package com.sololeveling;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Flankers: round and in from behind, two quick blows, and away (docs/MOB-OVERHAUL.md, section 6; docs/jobs/flank.md). */
final class JobFlank implements MobJobs.Job {
   /** The heavy-footed: shorter circles, a longer warning, no leap, harder blows. */
   private static final Set<String> SLOW = Set.of("alexsmobs:komodo_dragon", "alexsmobs:straddler", "born_in_chaos_v1:skeleton_thrasher", "enderzoology:fallen_knight",
      "graveyard:revenant", "grimoireofgaia:anubis", "grimoireofgaia:mummy", "minecraft:wither_skeleton", "minecraft:zombified_piglin", "rottencreatures:mummy",
      "rottencreatures:zombie_lackey", "threateningly_mobs:elite_zombie_warrior", "undergroundworlds:wrapped");
   /** These circle in packs of their own accord. */
   private static final Set<String> CIRCLES = Set.of("mowziesmobs:umvuthana", "mowziesmobs:umvuthana_raptor");

   private static final class Ring {
      boolean circling;
      long until;
   }

   private static final Map<Mob, Ring> RINGS = new WeakHashMap<>();

   private static String id(Mob mob) {
      return mob.getType().builtInRegistryHolder().key().location().toString();
   }

   static boolean slow(Mob mob) {
      return SLOW.contains(id(mob)) || mob.getBbWidth() > 2.0F;
   }

   /** How near it must be to strike. */
   private static double reach(Mob mob) {
      return mob.getBbWidth() * 0.5 + 2.2;
   }

   @Override
   public int rest(Mob mob) {
      return slow(mob) ? 130 + mob.getRandom().nextInt(80) : 90 + mob.getRandom().nextInt(60);
   }

   /** By turns it circles out of reach and presses in its own way. A group spreads evenly round its hunter. */
   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      double d = JobFlankSteer.flat(mob, target);
      if (mob.isPassenger() || CIRCLES.contains(id(mob)) || d > 14.0 || Math.abs(mob.getY() - target.getY()) > 4.0 || !mob.getSensing().hasLineOfSight(target)) {
         return;
      }
      boolean slow = slow(mob);
      long now = level.getGameTime();
      Ring ring = RINGS.computeIfAbsent(mob, m -> new Ring());
      if (now >= ring.until) {
         ring.circling = !ring.circling;
         ring.until = now + (ring.circling ? (slow ? 30 + mob.getRandom().nextInt(30) : 50 + mob.getRandom().nextInt(40)) : slow ? 80 + mob.getRandom().nextInt(50) : 50 + mob.getRandom().nextInt(30));
      }
      if (!ring.circling || mob.swinging) {
         return;
      }
      double mine = JobFlankSteer.angle(mob, target), way = (mob.getId() & 1) == 0 ? 1.0 : -1.0, step = slow ? 0.5 : 0.9;
      List<Mob> pack = level.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(16.0, 6.0, 16.0), other -> other.isAlive() && other.getTarget() == target && MobJobs.of(other) == MobJobs.Kind.FLANK);
      double turn = way * step;
      int place = 0;
      if (pack.size() > 1) {
         pack.sort(Comparator.comparingInt(Mob::getId));
         place = Math.max(0, pack.indexOf(mob));
         // the places themselves wander slowly round the hunter
         turn = Mth.clamp(JobFlankSteer.wrap(now * 0.015 % (Math.PI * 2) + place * Math.PI * 2 / pack.size() - mine), -step, step);
      }
      double radius = (slow ? 4.5 : 5.5) + mob.getBbWidth() * 0.5 + place % 2;
      JobFlankSteer.walk(mob, target, slow ? 0.85 : 1.1, 12, true, radius, mine + turn, mine + turn * 0.5, mine - turn);
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      if (mob.isPassenger() || mob.isVehicle() || !mob.onGround() && !mob.isInWater() || JobFlankSteer.flat(mob, target) > 13.0 || Math.abs(mob.getY() - target.getY()) > 3.0
         || !mob.getSensing().hasLineOfSight(target)) {
         return null;
      }
      return new Rush(mob, target, level);
   }

   private static final class Rush implements MobJobs.Act {
      private enum Part {
         ROUND, WARN, IN, BETWEEN, AWAY
      }

      private final Mob mob;
      private final ServerPlayer target;
      private final ServerLevel level;
      private final boolean slow;
      private final Wounds.Kind wound;
      private final double side;
      private Part part = Part.ROUND;
      private int since, lost;

      Rush(Mob mob, ServerPlayer target, ServerLevel level) {
         this.mob = mob;
         this.target = target;
         this.level = level;
         this.slow = slow(mob);
         this.wound = Wounds.of(mob);
         this.side = mob.getRandom().nextBoolean() ? 1.0 : -1.0;
      }

      private void next(Part part, int age) {
         this.part = part;
         this.since = age + 1;
         this.mob.getNavigation().stop();
      }

      private void sound(SoundEvent sound, float volume, float pitch) {
         this.level.playSound(null, this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() * 0.6, this.mob.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
      }

      @Override
      public boolean tick(int age) {
         if (!Fight.fair(this.target) || this.target.level() != this.level || this.mob.distanceToSqr(this.target) > 22.0 * 22.0) {
            return false;
         }
         JobFlankSteer.hold(this.mob);
         JobFlankSteer.watch(this.mob, this.target);
         int t = age - this.since;
         double d = JobFlankSteer.flat(this.mob, this.target);
         return switch (this.part) {
            case ROUND -> this.round(t, age, d);
            case WARN -> this.warn(t, age);
            case IN -> this.in(t, age, d);
            case BETWEEN -> this.between(t, age, d);
            case AWAY -> this.away(t);
         };
      }

      /** Round the hunter to their back, never through them. Whoever keeps turning to it is attacked from the front. */
      private boolean round(int t, int age, double d) {
         if (t % 5 != 0) {
            return true;
         }
         double mine = JobFlankSteer.angle(this.mob, this.target);
         Vec3 look = Vec3.directionFromRotation(0.0F, this.target.getYRot());
         double left = JobFlankSteer.wrap(Math.atan2(-look.z, -look.x) - mine);
         double near = 6.0 + this.mob.getBbWidth() * 0.5;
         boolean ready = d <= near && Math.abs(this.mob.getY() - this.target.getY()) < 3.0 && this.mob.getSensing().hasLineOfSight(this.target);
         if (ready && Math.abs(left) < 0.75) {
            this.next(Part.WARN, age);
            return true;
         }
         double to = mine + Mth.clamp(left, -1.0, 1.0), radius = 4.2 + this.mob.getBbWidth() * 0.5, speed = this.slow ? 1.1 : 1.4;
         boolean going = JobFlankSteer.go(this.mob, JobFlankSteer.spot(this.mob, this.target, to, radius), speed)
            || JobFlankSteer.go(this.mob, JobFlankSteer.spot(this.mob, this.target, to, radius + 1.5), speed);
         this.lost = going ? 0 : this.lost + 1;
         if (this.lost > 2 || t >= (this.slow ? 80 : 55)) {
            if (!ready) {
               return false;
            }
            this.next(Part.WARN, age);
         }
         return true;
      }

      /** It stands and gathers itself: a growl, a glint at its head and a trail of light to whom it means. */
      private boolean warn(int t, int age) {
         if (t == 0) {
            this.mob.playAmbientSound();
            this.sound(Families.of(this.mob) == Families.Family.BEASTS ? SoundEvents.WOLF_GROWL : SoundEvents.TRIDENT_RETURN, 1.4F, this.slow ? 0.55F : 0.8F);
            Fx.ring(this.level, this.mob.getX(), this.mob.getY() + 0.15, this.mob.getZ(), this.wound.colour);
         }
         if (t % 3 == 0) {
            Fx.shards(this.level, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), 3, this.mob.getBbWidth() * 0.3, 0.05, this.wound.colour);
            Vec3 way = this.target.position().subtract(this.mob.position());
            for (int i = 1; i <= 5; i++) {
               Fx.motes(this.level, this.mob.getX() + way.x * i / 6.0, this.mob.getY() + way.y * i / 6.0 + 0.15, this.mob.getZ() + way.z * i / 6.0, 1, 0.05, 0.0, this.wound.colour);
            }
         }
         if (t >= (this.slow ? 20 : 14)) {
            this.next(Part.IN, age);
         }
         return true;
      }

      /** Quick ones leap in, heavy ones stride. */
      private boolean in(int t, int age, double d) {
         double reach = reach(this.mob);
         if (t == 0) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, this.slow ? 0.6F : 1.3F);
            if (d > reach) {
               this.close(d, reach * 0.8);
            }
         } else if (this.slow && t % 4 == 0 && d > reach) {
            this.mob.getNavigation().moveTo(this.target, 1.4);
         }
         if (d <= reach || t >= (this.slow ? 16 : 11)) {
            this.next(this.strike(this.slow ? 0.6F : 0.45F, false) ? Part.AWAY : Part.BETWEEN, age);
         }
         return true;
      }

      private void close(double d, double at) {
         if (!this.slow) {
            Vec3 to = JobFlankSteer.spot(this.mob, this.target, JobFlankSteer.angle(this.mob, this.target), at);
            if (to != null && this.mob.isInWater()) {
               this.mob.setDeltaMovement(to.subtract(this.mob.position()).normalize().scale(Math.min(0.9, d * 0.2)));
               this.mob.hasImpulse = true;
               return;
            }
            if (to != null && this.mob.onGround()) {
               Fight.fling(this.mob, to, 0.75);
               return;
            }
         }
         this.mob.getNavigation().moveTo(this.target, 1.4);
      }

      /** Ten ticks between the blows, so that each can be parried and each counts. Quick ones slip round to the side for the second. */
      private boolean between(int t, int age, double d) {
         int gap = this.slow ? 14 : 10;
         double reach = reach(this.mob);
         if (t == 1) {
            Vec3 to = this.slow || !this.mob.onGround() ? null : JobFlankSteer.spot(this.mob, this.target, JobFlankSteer.angle(this.mob, this.target) + this.side * 1.2, reach * 0.85);
            if (to != null) {
               Fight.fling(this.mob, to, 0.45);
            } else if (d > reach * 0.8) {
               this.mob.getNavigation().moveTo(this.target, 1.3);
            }
         }
         if (t == gap - 6) {
            Fx.shards(this.level, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), 6, this.mob.getBbWidth() * 0.3, 0.1, this.wound.colour);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, this.slow ? 0.8F : 1.7F);
         }
         if (t >= gap - 1) {
            this.strike(this.slow ? 0.9F : 0.6F, true);
            this.next(Part.AWAY, age);
         }
         return true;
      }

      /** Hits every hunter in front of it. True if somebody parried it. */
      private boolean strike(float share, boolean last) {
         JobFlankSteer.face(this.mob, this.target);
         this.mob.swing(last ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, true);
         Vec3 ahead = Vec3.directionFromRotation(0.0F, this.mob.getYRot());
         double half = this.mob.getBbWidth() * 0.5 + 0.7;
         this.level.sendParticles(Fx.of(Fx.SLASH, this.wound.colour), this.mob.getX() + ahead.x * half, this.mob.getY() + Math.min(this.mob.getBbHeight() * 0.6, 1.4), this.mob.getZ() + ahead.z * half, 1, 0.0, 0.0, 0.0, 0.0);
         this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, this.slow ? 0.6F : 1.1F);
         boolean parried = false;
         for (ServerPlayer player : List.copyOf(this.level.players())) {
            Vec3 way = player.position().subtract(this.mob.position());
            double d = way.horizontalDistance();
            if (!Fight.fair(player) || d > reach(this.mob) + 0.4 || way.y > this.mob.getBbHeight() + 0.5 || way.y < -2.0 || d > 0.5 && (way.x * ahead.x + way.z * ahead.z) / d < 0.4
               || !this.mob.getSensing().hasLineOfSight(player)) {
               continue;
            }
            if (Fight.hurt(player, this.mob.damageSources().mobAttack(this.mob), MobJobs.power(this.mob, share))) {
               if (last) {
                  Fight.throwBack(player, this.mob.getX(), this.mob.getZ(), Fight.blocks(this.mob), 0.32);
                  Wounds.add(player, this.wound, this.mob, 1);
               }
            } else {
               // a parry sets both of these in the same moment (Combat.parried)
               PlayerData data = Sys.data(player);
               parried |= data.time("parry.until") == 0L && data.time("parry.cd") == this.level.getGameTime() + 5L;
            }
         }
         return parried;
      }

      private boolean away(int t) {
         if (t == 0) {
            double mine = JobFlankSteer.angle(this.mob, this.target), radius = (this.slow ? 5.0 : 7.5) + this.mob.getBbWidth() * 0.5, speed = this.slow ? 1.0 : 1.4;
            for (double turn : new double[] {0.0, 0.6, -0.6, 1.2, -1.2}) {
               if (JobFlankSteer.go(this.mob, JobFlankSteer.spot(this.mob, this.target, mine + turn, radius), speed)) {
                  break;
               }
            }
         }
         return t < (this.slow ? 18 : 26) && (t < 4 || !this.mob.getNavigation().isDone());
      }

      @Override
      public void stop() {
         this.mob.getNavigation().stop();
         // it stays out for a moment before it presses again
         Ring ring = RINGS.computeIfAbsent(this.mob, m -> new Ring());
         ring.circling = true;
         ring.until = this.level.getGameTime() + (this.slow ? 20 : 40);
      }
   }
}
