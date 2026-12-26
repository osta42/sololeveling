package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Chargers (docs/MOB-OVERHAUL.md, section 6; docs/jobs/charge.md): back up, scrape the ground while the lane is drawn, then straight
 * through everybody in it. A wall at the end stuns them for two seconds; a ledge or lava stops them short.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
final class JobCharge implements MobJobs.Job {
   private static final int ORANGE = 0xF07828, STUN = 40;
   private static final ResourceLocation STEP = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "charge_step");
   /** Stunned at a wall until this game time: they strike nobody. */
   private static final Map<Mob, Long> STUNNED = new WeakHashMap<>();

   @Override
   public int rest(Mob mob) {
      return 130 + mob.getRandom().nextInt(80);
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      double x = target.getX() - mob.getX(), z = target.getZ() - mob.getZ(), far = Math.hypot(x, z);
      if (!JobLeapTools.ready(mob) || !mob.onGround() || far < 4.0 + mob.getBbWidth() * 0.5 || far > 20.0 || Math.abs(target.getY() - mob.getY()) > 4.0 || !mob.hasLineOfSight(target)) {
         return null;
      }
      Lane lane = lane(mob, x / far, z / far, far + 7.0);
      return lane.length < far - 1.0 - mob.getBbWidth() * 0.5 ? null : new Charge(mob, target, level);
   }

   /** Some stunned creatures' own minds would bite all the same. */
   @SubscribeEvent
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (!STUNNED.isEmpty() && event.getSource().getDirectEntity() instanceof Mob mob) {
         Long until = STUNNED.get(mob);
         if (until != null) {
            if (until > mob.level().getGameTime()) {
               event.setCanceled(true);
            } else {
               STUNNED.remove(mob);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the lane

   /** Where it will run: a point every block, and whether a wall ends it. */
   private record Lane(List<Vec3> points, double length, boolean wall) {
   }

   private static double step(Mob mob) {
      return mob.getBbHeight() > 3.0F ? 2.1 : 1.1;
   }

   private static Lane lane(Mob mob, double dx, double dz, double most) {
      List<Vec3> points = new ArrayList<>();
      double y = mob.getY(), high = step(mob);
      int i = 1;
      for (; i <= most; i++) {
         double x = mob.getX() + dx * i, z = mob.getZ() + dz * i;
         if (!mob.level().isLoaded(BlockPos.containing(x, y, z))) {
            return new Lane(points, i - 1, false);
         }
         double up = 0.0;
         while (up <= high && !JobLeapTools.free(mob, x, y + up + 0.05, z)) {
            up += 0.5;
         }
         if (up > high) {
            return new Lane(points, i - 1, true);
         }
         y += up;
         double down = 0.0;
         while (down < 3.5 && JobLeapTools.free(mob, x, y - 0.25, z)) {
            y -= 0.25;
            down += 0.25;
         }
         if (down >= 3.5 || !mob.fireImmune() && (mob.level().getFluidState(BlockPos.containing(x, y - 0.3, z)).is(FluidTags.LAVA) || mob.level().getFluidState(BlockPos.containing(x, y + 0.1, z)).is(FluidTags.LAVA))) {
            return new Lane(points, i - 1, false);
         }
         points.add(new Vec3(x, y, z));
      }
      return new Lane(points, i - 1, false);
   }

   // ---------------------------------------------------------------- the move

   private static final class Charge implements MobJobs.Act {
      private enum Phase {
         BACK, SCRAPE, RUN, SKID, STUNNED
      }

      private final Mob mob;
      private final ServerPlayer prey;
      private final ServerLevel level;
      private final double top;
      private final boolean big;
      private final Set<UUID> struck = new HashSet<>();
      private Phase phase = Phase.BACK;
      private int since, runs, stuck;
      private int scrape;
      private double dx, dz, gone;
      private Vec3 last;
      private Lane lane;

      Charge(Mob mob, ServerPlayer prey, ServerLevel level) {
         this.mob = mob;
         this.prey = prey;
         this.level = level;
         this.big = mob.getBbWidth() > 1.3F;
         this.top = Math.clamp(0.62 + mob.getBbWidth() * 0.09, 0.65, 0.95);
         this.scrape = this.big ? 22 : 18;
      }

      private void next(Phase phase) {
         this.phase = phase;
         this.since = -1;
         this.stuck = 0;
      }

      @Override
      public boolean tick(int age) {
         if (age > 260) {
            return false;
         }
         JobLeapTools.quiet(this.mob);
         boolean on = switch (this.phase) {
            case BACK -> this.back();
            case SCRAPE -> this.scrape();
            case RUN -> this.run();
            case SKID -> this.skid();
            case STUNNED -> this.stunned();
         };
         this.since++;
         return on;
      }

      private double fall() {
         return this.mob.onGround() ? -0.1 : this.mob.getDeltaMovement().y;
      }

      private void hold() {
         JobLeapTools.push(this.mob, 0.0, this.fall(), 0.0);
      }

      private boolean aim() {
         double x = this.prey.getX() - this.mob.getX(), z = this.prey.getZ() - this.mob.getZ(), l = Math.hypot(x, z);
         if (!Fight.fair(this.prey) || this.prey.level() != this.level || l < 0.1) {
            return false;
         }
         this.dx = x / l;
         this.dz = z / l;
         JobLeapTools.face(this.mob, x, z);
         return true;
      }

      private boolean back() {
         if (!this.aim()) {
            return false;
         }
         if (this.since == 0) {
            this.mob.playAmbientSound();
         }
         double bx = this.mob.getX() - this.dx * 0.8, bz = this.mob.getZ() - this.dz * 0.8;
         boolean room = JobLeapTools.free(this.mob, bx, this.mob.getY() + 0.1, bz) && !Double.isNaN(JobLeapTools.ground(this.level, bx, this.mob.getY(), bz, 0.6, 1.3, false));
         if (room) {
            JobLeapTools.push(this.mob, -this.dx * 0.16, this.fall(), -this.dz * 0.16);
         } else {
            this.hold();
         }
         if (this.since >= 12) {
            return this.lock();
         }
         return true;
      }

      /** From here on the line no longer moves: what is drawn is where it runs. */
      private boolean lock() {
         if (!this.aim()) {
            return false;
         }
         double far = this.mob.distanceTo(this.prey);
         this.lane = lane(this.mob, this.dx, this.dz, Math.min(26.0, far + 8.0));
         if (this.lane.length < 4.0) {
            return false;
         }
         this.next(Phase.SCRAPE);
         return true;
      }

      private void draw() {
         double half = this.mob.getBbWidth() * 0.5 + 0.35;
         for (Vec3 at : this.lane.points) {
            JobLeapTools.dot(this.level, at.x - this.dz * half, at.y + 0.15, at.z + this.dx * half, ORANGE);
            JobLeapTools.dot(this.level, at.x + this.dz * half, at.y + 0.15, at.z - this.dx * half, ORANGE);
         }
      }

      private boolean scrape() {
         this.hold();
         JobLeapTools.face(this.mob, this.dx, this.dz);
         if (this.since % 5 == 0) {
            this.draw();
         }
         // a hoof, a claw, a track: the ground flies out behind it, left and right in turn
         if (this.since % 2 == 0) {
            double side = this.since / 7 % 2 == 0 ? 0.3 : -0.3, w = this.mob.getBbWidth();
            JobLeapTools.dust(this.level, this.mob.getX() - this.dx * w * 0.5 - this.dz * w * side, this.mob.getY(), this.mob.getZ() - this.dz * w * 0.5 + this.dx * w * side, 8, 0.15 + w * 0.1, 0.12);
         }
         if (this.since % 7 == 0) {
            JobLeapTools.stepSound(this.level, this.mob.getX(), this.mob.getY(), this.mob.getZ(), 1.4F, 0.6F);
            this.mob.swing(InteractionHand.MAIN_HAND, true);
         }
         if (this.since == this.scrape - 8) {
            JobLeapTools.sound(this.mob, this.big ? SoundEvents.RAVAGER_ROAR : SoundEvents.HOGLIN_ANGRY, 1.2F, JobLeapTools.pitch(this.mob));
         }
         if (this.since >= this.scrape) {
            AttributeInstance step = this.mob.getAttribute(Attributes.STEP_HEIGHT);
            if (step != null) {
               double more = step(this.mob) - step.getValue();
               if (more > 0.0) {
                  // transient: never saved with the creature
                  step.addOrUpdateTransientModifier(new AttributeModifier(STEP, more, AttributeModifier.Operation.ADD_VALUE));
               }
            }
            this.runs++;
            this.gone = 0.0;
            this.last = this.mob.position();
            this.struck.clear();
            this.next(Phase.RUN);
         }
         return true;
      }

      private boolean run() {
         Vec3 now = this.mob.position();
         double moved = Math.hypot(now.x - this.last.x, now.z - this.last.z), v = this.top * Math.min(1.0, 0.45 + 0.14 * this.since), left = this.lane.length - this.gone - moved;
         this.gone += moved;
         this.last = now;
         this.stuck = this.since > 1 && this.mob.horizontalCollision && moved < v * 0.4 ? this.stuck + 1 : 0;
         if (this.stuck >= 2) {
            this.crash();
            return true;
         }
         if (this.lane.wall ? left < -3.0 : left <= 0.2) {
            this.next(Phase.SKID);
            return true;
         }
         if (this.since > 70) {
            return false;
         }
         if (!this.lane.wall && left < 3.0) {
            v = Math.max(0.2, v * left / 3.0);
         }
         JobLeapTools.face(this.mob, this.dx, this.dz);
         JobLeapTools.push(this.mob, this.dx * v, this.fall(), this.dz * v);
         this.strike(v);
         JobLeapTools.dust(this.level, now.x, now.y, now.z, this.big ? 10 : 5, this.mob.getBbWidth() * 0.4, 0.1);
         if (this.since % 3 == 0) {
            JobLeapTools.sound(this.mob, this.big ? SoundEvents.RAVAGER_STEP : SoundEvents.HOGLIN_STEP, 1.3F, JobLeapTools.pitch(this.mob));
         }
         return true;
      }

      private void strike(double v) {
         AABB box = this.mob.getBoundingBox().inflate(0.35, 0.2, 0.35).expandTowards(this.dx * v, 0.0, this.dz * v);
         for (ServerPlayer player : List.copyOf(this.level.players())) {
            if (!Fight.fair(player) || !player.getBoundingBox().intersects(box) || !this.struck.add(player.getUUID())) {
               continue;
            }
            if (Fight.hurt(player, this.mob.damageSources().mobAttack(this.mob), MobJobs.power(this.mob, this.big ? 1.4F : 1.2F))) {
               // on, and out of the lane to the side they stand on
               double side = (player.getZ() - this.mob.getZ()) * this.dx - (player.getX() - this.mob.getX()) * this.dz < 0.0 ? -1.0 : 1.0;
               double x = this.dx * 0.7 - this.dz * side * 0.7, z = this.dz * 0.7 + this.dx * side * 0.7;
               Fight.throwBack(player, player.getX() - x, player.getZ() - z, Fight.blocks(this.mob) * 1.25, 0.45);
               Wounds.add(player, Wounds.of(this.mob), this.mob, 1);
               JobLeapTools.sound(this.mob, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.7F);
            }
         }
      }

      private void crash() {
         double reach = this.mob.getBbWidth() * 0.5 + 0.4;
         BlockPos at = BlockPos.containing(this.mob.getX() + this.dx * reach, this.mob.getY() + this.mob.getBbHeight() * 0.5, this.mob.getZ() + this.dz * reach);
         BlockState wall = this.level.getBlockState(at);
         if (!wall.isAir()) {
            this.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, wall), at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 30, reach * 0.6, 0.5, reach * 0.6, 0.2);
         }
         JobLeapTools.sound(this.mob, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4F, 0.8F);
         JobLeapTools.sound(this.mob, SoundEvents.RAVAGER_STUNNED, 1.2F, JobLeapTools.pitch(this.mob));
         JobLeapTools.push(this.mob, -this.dx * 0.3, 0.2, -this.dz * 0.3);
         STUNNED.put(this.mob, this.level.getGameTime() + STUN);
         this.next(Phase.STUNNED);
      }

      private boolean stunned() {
         if (this.since > 3) {
            this.hold();
         }
         if (this.since % 3 == 0) {
            double r = 0.3 + this.mob.getBbWidth() * 0.4, y = this.mob.getY() + this.mob.getBbHeight() + 0.3;
            for (int i = 0; i < 3; i++) {
               double a = this.since * 0.25 + Math.PI * 2 * i / 3;
               JobLeapTools.dot(this.level, this.mob.getX() + Math.cos(a) * r, y, this.mob.getZ() + Math.sin(a) * r, Combat.STAGGER_GOLD);
            }
         }
         return this.since < STUN;
      }

      private boolean skid() {
         Vec3 v = this.mob.getDeltaMovement();
         JobLeapTools.push(this.mob, v.x * 0.5, this.fall(), v.z * 0.5);
         JobLeapTools.dust(this.level, this.mob.getX(), this.mob.getY(), this.mob.getZ(), 6, this.mob.getBbWidth() * 0.4, 0.1);
         if (this.since < 10) {
            return true;
         }
         // hurt and having missed everybody, it turns and comes once more
         if (this.runs == 1 && this.struck.isEmpty() && this.mob.getHealth() < this.mob.getMaxHealth() * 0.5F && Fight.fair(this.prey) && this.mob.distanceTo(this.prey) < 24.0F
            && this.mob.hasLineOfSight(this.prey)) {
            this.unstep();
            this.scrape = this.big ? 20 : 14;
            return this.lock();
         }
         return false;
      }

      private void unstep() {
         AttributeInstance step = this.mob.getAttribute(Attributes.STEP_HEIGHT);
         if (step != null) {
            step.removeModifier(STEP);
         }
      }

      @Override
      public void stop() {
         this.unstep();
         JobLeapTools.wake(this.mob);
         STUNNED.remove(this.mob);
         if (this.phase == Phase.RUN) {
            JobLeapTools.push(this.mob, 0.0, this.fall(), 0.0);
         }
      }
   }
}
