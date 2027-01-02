package com.sololeveling;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Guards (docs/MOB-OVERHAUL.md, section 6; docs/jobs/guard.md): a raised guard that stops most of what comes from ahead, a place
 * before the weaker ones, and a long warned sweep. The guard breaks by a hit from behind, by posture, or once it has borne enough.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
final class JobGuard implements MobJobs.Job {
   private static final int SHIELD = 0x9FC8FF, SWEEP = 0xFFB040, OPEN = 0xFFE08A;
   private static final int RAISE = 14, HOLD = 84, REEL = 26, WARN = 22, PASS = 5, AFTER = 10;
   /** What of a blow from ahead still lands on the guard, and on an ally behind it. */
   private static final float LANDS = 0.3F, BEHIND_LANDS = 0.6F;
   /** One guard stops no more than this share of the creature's health. */
   private static final float BEARS = 0.15F;
   /** Half of the arc a sweep covers, in degrees. */
   private static final float ARC = 80.0F;

   /** A guard that is up. It counts only while its move keeps it fresh, so one that was broken off anyhow is gone the next moment. */
   private static final class Block {
      float yaw, borne;
      boolean broken;
      long fresh;
   }

   private static final Map<Mob, Block> UP = new WeakHashMap<>();
   /** The blow on its way: whose guard cut it, and what share of it lands. */
   private static Block cutBy;
   private static Mob cutGuard;
   private static LivingEntity cutFor;
   private static float cutLands;

   private static Block up(Mob mob) {
      Block block = UP.get(mob);
      return block == null || block.broken || mob.level().getGameTime() - block.fresh > 2L || !mob.isAlive() || Combat.staggered(mob) ? null : block;
   }

   /** Whether its guard is up now. */
   static boolean guarding(Mob mob) {
      return up(mob) != null;
   }

   // ---------------------------------------------------------------- what a guard stops

   private static Vec3 ahead(float yaw) {
      double a = Math.toRadians(yaw);
      return new Vec3(-Math.sin(a), 0.0, Math.cos(a));
   }

   /** 1 straight ahead of this creature, -1 straight behind it. */
   private static double facing(Mob mob, float yaw, Vec3 from) {
      Vec3 way = new Vec3(from.x - mob.getX(), 0.0, from.z - mob.getZ());
      return way.lengthSqr() < 1.0E-3 ? 0.0 : way.normalize().dot(ahead(yaw));
   }

   private static Vec3 from(DamageSource source, ServerPlayer hunter) {
      // an arrow or a blade comes from where its hunter stands
      return source.sourcePositionRaw() != null && source.getDirectEntity() == null ? source.sourcePositionRaw() : hunter.position();
   }

   /** After levels and defence, so what is cut is what would have landed. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (UP.isEmpty() || !(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel)) {
         return;
      }
      cutBy = null;
      cutGuard = null;
      cutFor = null;
      DamageSource source = event.getSource();
      if (!(source.getEntity() instanceof ServerPlayer hunter) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || mob.isDamageSourceBlocked(source)) {
         // its own mod's shield is stopping this one already: never both
         return;
      }
      Vec3 from = from(source, hunter);
      Block own = up(mob);
      if (own != null) {
         if (facing(mob, own.yaw, from) > 0.2) {
            cut(event, mob, own, LANDS);
         }
         return;
      }
      if (JobCast.warded(mob)) {
         return;
      }
      for (Map.Entry<Mob, Block> one : UP.entrySet()) {
         Mob guard = one.getKey();
         Block block = guard == null || guard.level() != mob.level() ? null : up(guard);
         if (block != null && between(guard, block, from, mob)) {
            cut(event, guard, block, BEHIND_LANDS);
            return;
         }
      }
   }

   private static void cut(LivingIncomingDamageEvent event, Mob guard, Block block, float lands) {
      event.setAmount(event.getAmount() * lands);
      cutBy = block;
      cutGuard = guard;
      cutFor = event.getEntity();
      cutLands = lands;
   }

   /** Whether the guard stands in the way from there to this ally, close before it. */
   private static boolean between(Mob guard, Block block, Vec3 from, Mob ally) {
      Vec3 way = new Vec3(ally.getX() - from.x, 0.0, ally.getZ() - from.z), at = new Vec3(guard.getX() - from.x, 0.0, guard.getZ() - from.z);
      double far = way.length();
      if (far < 1.0 || guard.distanceToSqr(ally) > Mth.square(4.0 + guard.getBbWidth()) || Math.abs(guard.getY() - ally.getY()) > 3.0 || facing(guard, block.yaw, from) < 0.2) {
         return false;
      }
      double along = at.dot(way) / far;
      return along > 0.3 && along < far - 0.3 && at.lengthSqr() - along * along < Mth.square(guard.getBbWidth() * 0.5 + 0.7);
   }

   /** After {@link Combat#onDamaged}: a stagger won here must not be used up by the very same blow. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (UP.isEmpty() || !(event.getEntity() instanceof Mob mob) || !(event.getSource().getEntity() instanceof ServerPlayer hunter) || !(mob.level() instanceof ServerLevel level) || event.getNewDamage() <= 0.0F) {
         return;
      }
      if (cutBy != null && cutFor == mob) {
         Block block = cutBy;
         Mob guard = cutGuard;
         float stopped = event.getNewDamage() * (1.0F - cutLands) / cutLands;
         cutBy = null;
         cutGuard = null;
         cutFor = null;
         block.borne += stopped;
         // what the shield stops, its bearer feels
         float weapon = event.getSource().getDirectEntity() == hunter ? Combat.weaponFactor(Mastery.of(hunter.getMainHandItem())) : 0.5F;
         Combat.addPosture(guard, stopped * weapon, hunter);
         Vec3 at = plate(guard, block.yaw, 0.0F).add(0.0, guard.getBbHeight() * 0.55, 0.0);
         Fx.shards(level, at.x, at.y, at.z, 9, 0.25, 0.3, SHIELD);
         level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 6, 0.2, 0.3, 0.2, 0.2);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.1F, guard.getBbWidth() > 1.3F ? 0.55F : 0.75F);
         if (block.borne >= guard.getMaxHealth() * BEARS) {
            block.broken = true;
         }
         return;
      }
      Block own = up(mob);
      if (own != null && event.getSource().getDirectEntity() != null && facing(mob, own.yaw, hunter.position()) < -0.2) {
         own.broken = true;
      }
   }

   // ---------------------------------------------------------------- walking

   private static boolean weaker(Mob mob, Mob ally) {
      return ally != mob && ally.isAlive() && ally.getTarget() instanceof ServerPlayer && !(ally instanceof DeepBoss) && MobJobs.of(ally) != MobJobs.Kind.GUARD && ally.getMaxHealth() < mob.getMaxHealth()
         && ally.getBbWidth() < mob.getBbWidth() * 2.5F;
   }

   /** Who needs cover most: casters and shooters first, then the nearest weaker one. Null if there is nobody. */
   private static Mob ward(Mob mob, ServerLevel level) {
      Mob best = null;
      double top = Double.MAX_VALUE;
      for (Mob ally : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(12.0, 4.0, 12.0), other -> weaker(mob, other))) {
         MobJobs.Kind kind = MobJobs.of(ally);
         double score = ally.distanceTo(mob) - (kind == MobJobs.Kind.CAST || kind == MobJobs.Kind.SHOOT ? 10.0 : 0.0);
         if (score < top && mob.hasLineOfSight(ally)) {
            top = score;
            best = ally;
         }
      }
      return best;
   }

   /** The place before an ally, towards the hunter. */
   private static Vec3 post(Mob mob, Mob ally, ServerPlayer target) {
      Vec3 way = new Vec3(target.getX() - ally.getX(), 0.0, target.getZ() - ally.getZ());
      double far = way.length(), off = Math.min((mob.getBbWidth() + ally.getBbWidth()) * 0.5 + 1.2, far * 0.6);
      return far < 0.5 ? ally.position() : ally.position().add(way.scale(off / far));
   }

   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      // whoever comes close is fought in its own way
      if (mob.distanceTo(target) < reach(mob) + 1.5) {
         return;
      }
      Mob ally = ward(mob, level);
      if (ally != null) {
         Vec3 to = post(mob, ally, target);
         if (mob.position().distanceToSqr(to) > 1.5) {
            mob.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
         } else {
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
         }
      }
   }

   // ---------------------------------------------------------------- the moves

   private static double reach(Mob mob) {
      return Math.min(mob.getBbWidth(), 5.0F) * 0.5 + 3.4;
   }

   private static boolean near(Mob mob, ServerLevel level) {
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (Fight.fair(player) && player.distanceTo(mob) <= reach(mob) && mob.hasLineOfSight(player)) {
            return true;
         }
      }
      return false;
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      double far = mob.distanceTo(target);
      if (mob.isInvulnerable() || mob.isInvisible() || mob.isPassenger() || far > 16.0 || !mob.hasLineOfSight(target)) {
         return null;
      }
      boolean near = near(mob, level);
      if (mob.isBlocking()) {
         // its own shield is up
         return near ? new Stand(mob, target, level, true) : null;
      }
      return new Stand(mob, target, level, near && mob.getRandom().nextFloat() < 0.5F);
   }

   @Override
   public int rest(Mob mob) {
      return 120 + mob.getRandom().nextInt(70);
   }

   private static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
   }

   /** A point of the shield, this many degrees to the side. */
   private static Vec3 plate(Mob mob, float yaw, float side) {
      return mob.position().add(ahead(yaw + side).scale(mob.getBbWidth() * 0.5 + 0.7));
   }

   private enum Part {
      RAISE, HOLD, REEL, SWEEP
   }

   /** A guard and the sweep after it, or the sweep alone. */
   private static final class Stand implements MobJobs.Act {
      final Mob mob;
      final ServerPlayer target;
      final ServerLevel level;
      final Block block = new Block();
      final Set<UUID> struck = new HashSet<>();
      final double reach;
      Part part;
      int since;
      int side;

      Stand(Mob mob, ServerPlayer target, ServerLevel level, boolean sweep) {
         this.mob = mob;
         this.target = target;
         this.level = level;
         this.reach = reach(mob);
         this.block.yaw = mob.yBodyRot;
         this.part = sweep ? Part.SWEEP : Part.RAISE;
         this.side = mob.getRandom().nextBoolean() ? 1 : -1;
      }

      private void go(Part next) {
         this.part = next;
         this.since = -1;
      }

      /** Turns towards its hunter, no faster than this, and stays turned that way whatever its legs do. */
      private void turn(float most) {
         if (most > 0.0F) {
            float to = (float)Math.toDegrees(Mth.atan2(this.target.getZ() - this.mob.getZ(), this.target.getX() - this.mob.getX())) - 90.0F;
            this.block.yaw = Mth.approachDegrees(this.block.yaw, to, most);
         }
         this.mob.setYRot(this.block.yaw);
         this.mob.yBodyRot = this.block.yaw;
         this.mob.setYHeadRot(this.block.yaw);
      }

      private void sound(net.minecraft.sounds.SoundEvent what, float loud, float pitch) {
         this.level.playSound(null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), what, SoundSource.HOSTILE, loud, this.mob.getBbWidth() > 1.3F ? pitch * 0.8F : pitch);
      }

      /** The shield itself: a curved wall of light as tall as the creature, thinner the more it has borne. */
      private void wall(float share) {
         float left = 1.0F - this.block.borne / Math.max(1.0F, this.mob.getMaxHealth() * BEARS);
         int rows = Mth.clamp(Math.round(this.mob.getBbHeight() * 1.5F), 2, 6), points = Mth.clamp(Math.round(this.mob.getBbWidth() * 4.0F) + 4, 6, 16);
         for (int row = 0; row < rows * share; row++) {
            for (int i = 0; i <= points; i++) {
               boolean edge = row == 0 || row == rows - 1 || i == 0 || i == points;
               if (!edge && this.mob.getRandom().nextFloat() > left * 0.7F) {
                  continue;
               }
               Vec3 at = plate(this.mob, this.block.yaw, -65.0F + 130.0F * i / points);
               dust(this.level, at.x, this.mob.getY() + 0.15 + this.mob.getBbHeight() * row / (rows - 1.0), at.z, SHIELD, edge ? 1.1F : 0.7F);
            }
         }
      }

      @Override
      public boolean tick(int age) {
         if (!Fight.fair(this.target) || this.target.level() != this.level || this.mob.distanceToSqr(this.target) > 24.0 * 24.0) {
            return false;
         }
         boolean more = switch (this.part) {
            case RAISE -> this.raise();
            case HOLD -> this.hold();
            case REEL -> this.reel();
            case SWEEP -> this.sweep();
         };
         this.since++;
         return more;
      }

      private boolean raise() {
         this.mob.getNavigation().stop();
         this.turn(12.0F);
         if (this.since == 0) {
            this.sound(SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 1.6F, 0.8F);
         }
         if (this.since % 4 == 0) {
            this.wall((this.since + 1.0F) / RAISE);
         }
         if (this.since >= RAISE) {
            this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.5F);
            Vec3 at = plate(this.mob, this.block.yaw, 0.0F);
            Fx.ring(this.level, at.x, this.mob.getY() + this.mob.getBbHeight() * 0.5, at.z, SHIELD);
            this.block.fresh = this.level.getGameTime();
            UP.put(this.mob, this.block);
            this.go(Part.HOLD);
         }
         return true;
      }

      private boolean hold() {
         if (this.block.broken) {
            UP.remove(this.mob);
            this.mob.getNavigation().stop();
            Vec3 at = plate(this.mob, this.block.yaw, 0.0F);
            Fx.shards(this.level, at.x, this.mob.getY() + this.mob.getBbHeight() * 0.5, at.z, 26, this.mob.getBbWidth() * 0.4, 0.4, SHIELD);
            this.sound(SoundEvents.SHIELD_BREAK, 1.6F, 0.7F);
            this.sound(SoundEvents.GLASS_BREAK, 1.0F, 0.7F);
            this.go(Part.REEL);
            return true;
         }
         this.block.fresh = this.level.getGameTime();
         if (this.since % 5 == 0) {
            this.walk();
            this.wall(1.0F);
         }
         // its own goals may send it on at a run
         this.mob.getNavigation().setSpeedModifier(0.6);
         // slower than a hunter can run round it
         this.turn(this.mob.getBbWidth() > 1.3F ? 2.4F : 3.4F);
         if (this.since < HOLD) {
            return true;
         }
         UP.remove(this.mob);
         this.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.2F, 0.7F);
         if (!near(this.mob, this.level)) {
            return false;
         }
         this.go(Part.SWEEP);
         return true;
      }

      /** Behind the shield: to its place before an ally, or step by step at the hunter. */
      private void walk() {
         Mob ally = ward(this.mob, this.level);
         Vec3 to = ally == null ? this.target.position() : post(this.mob, ally, this.target);
         double enough = ally == null ? this.reach * 0.65 : 0.8;
         if (this.mob.position().distanceToSqr(to) > enough * enough) {
            this.mob.getNavigation().moveTo(to.x, to.y, to.z, 0.6);
         } else {
            this.mob.getNavigation().stop();
         }
      }

      /** Its guard is broken: it stands open for a moment. */
      private boolean reel() {
         this.mob.getNavigation().stop();
         this.turn(0.0F);
         if (this.since % 5 == 0) {
            Fx.motes(this.level, this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() + 0.2, this.mob.getZ(), 4, this.mob.getBbWidth() * 0.4, 0.02, OPEN);
         }
         return this.since < REEL;
      }

      private boolean sweep() {
         this.mob.getNavigation().stop();
         // the last ten ticks it no longer turns: whoever has gone round it is safe
         this.turn(this.since < WARN - 10 ? 9.0F : 0.0F);
         // what floats shows it on the hunter's floor
         double floor = (this.mob.onGround() ? this.mob.getY() : Math.min(this.mob.getY(), this.target.getY())) + 0.15;
         if (this.since == 0) {
            this.sound(SoundEvents.IRON_GOLEM_REPAIR, 1.3F, 0.55F);
            this.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.6F, 0.6F);
         }
         if (this.since < WARN) {
            if (this.since % 3 == 0) {
               int points = (int)(this.reach * 5.0);
               for (int i = 0; i <= points; i++) {
                  Vec3 at = this.mob.position().add(ahead(this.block.yaw - ARC + 2.0F * ARC * i / points).scale(this.reach));
                  dust(this.level, at.x, floor, at.z, SWEEP, 1.5F);
               }
               for (int edge = -1; edge <= 1; edge += 2) {
                  for (double d = this.mob.getBbWidth() * 0.5; d < this.reach; d += 0.6) {
                     Vec3 at = this.mob.position().add(ahead(this.block.yaw + ARC * edge).scale(d));
                     dust(this.level, at.x, floor, at.z, SWEEP, 1.2F);
                  }
               }
               // the weapon drawn back: light gathers on the side it will come from
               Vec3 back = this.mob.position().add(ahead(this.block.yaw - this.side * 110.0F).scale(this.mob.getBbWidth() * 0.5 + 0.8));
               Fx.motes(this.level, back.x, this.mob.getY() + this.mob.getBbHeight() * 0.55, back.z, 4, 0.15, 0.02, SWEEP);
            }
            if (this.since == WARN - 3) {
               this.mob.swing(InteractionHand.MAIN_HAND, true);
            }
            return true;
         }
         int step = this.since - WARN;
         if (step == 0) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.55F);
         }
         if (step < PASS) {
            float from = -ARC + 2.0F * ARC * step / PASS, to = from + 2.0F * ARC / PASS;
            for (int i = 1; i <= 2; i++) {
               Vec3 at = this.mob.position().add(ahead(this.block.yaw + this.side * (from + to) * 0.5F).scale(this.reach * (0.3 + 0.27 * i)));
               Fx.slash(this.level, at.x, this.mob.getY() + Math.min(1.1, this.mob.getBbHeight() * 0.5), at.z, 2, 0.25, SWEEP);
            }
            for (ServerPlayer player : java.util.List.copyOf(this.level.players())) {
               this.strike(player, step == 0 ? -ARC - 5.0F : from, to);
            }
         }
         return step < PASS + AFTER;
      }

      private void strike(ServerPlayer player, float from, float to) {
         Vec3 way = player.position().subtract(this.mob.position());
         if (!Fight.fair(player) || this.struck.contains(player.getUUID()) || way.horizontalDistance() > this.reach + 0.3 || way.y > this.mob.getBbHeight() + 0.5 || way.y < -3.0) {
            return;
         }
         float at = Mth.wrapDegrees((float)Math.toDegrees(Mth.atan2(way.z, way.x)) - 90.0F - this.block.yaw) * this.side;
         // the blade has come this far: whoever steps into what it has passed is not hit
         if (way.horizontalDistance() > this.mob.getBbWidth() * 0.5 && (at < from || at > to) || !this.mob.hasLineOfSight(player)) {
            return;
         }
         this.struck.add(player.getUUID());
         if (Fight.hurt(player, this.mob.damageSources().mobAttack(this.mob), MobJobs.power(this.mob, 1.25F))) {
            Fight.throwBack(player, this.mob.getX(), this.mob.getZ(), Fight.blocks(this.mob) * 1.4, 0.4);
            this.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.4F, 0.6F);
         }
      }

      @Override
      public void stop() {
         UP.remove(this.mob, this.block);
         // the next path has its own speed again
         this.mob.getNavigation().stop();
      }
   }
}
