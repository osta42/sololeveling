package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Burrowers (docs/MOB-OVERHAUL.md, section 6; docs/jobs/burrow.md): under, along below the floor as a running mound, and up again
 * below the hunter who was left alone longest.
 *
 * <p>Nobody may be lost down there. The creature is never invulnerable and keeps its gravity; every tick puts it where it belongs. Four
 * things bring it up: the move's own end; a watch on every tick of the server, if the move is not ticked any more or lasts too long; its death,
 * before anything drops; and a note saved with it while it is under, read when it is loaded again.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
final class JobBurrow implements MobJobs.Job {
   /** The longest it may be under, whatever happens. */
   static final int MOST = 160;
   private static final int RED = 0xE04838, DIG = 18, SINK = 8, TRAVEL = 90, MARK = 20, RISE = 5;
   private static final String TAG = "sl_burrow";
   private static final Map<Mob, Dive> UNDER = new HashMap<>();
   /** Loaded while a save had them under: put on their feet as soon as the ground there is loaded too. */
   private static final Map<Mob, Integer> LOST = new HashMap<>();
   /** When each hunter was last hurt by any creature, or last picked by one of these. */
   private static final Map<UUID, Long> TROUBLED = new HashMap<>();

   @Override
   public int rest(Mob mob) {
      return 160 + mob.getRandom().nextInt(100);
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      boolean fluid = mob.isInWater() || mob.isInLava();
      if (!JobLeapTools.ready(mob) || mob.isInvisible() || mob.isVehicle() || UNDER.containsKey(mob) || LOST.containsKey(mob) || !fluid && !mob.onGround()) {
         return null;
      }
      // from open ground only: some of these dig about by themselves
      double y = JobLeapTools.ground(level, mob.getX(), mob.getY(), mob.getZ(), 1.0, 1.5, true);
      if (Double.isNaN(y) || !fluid && !JobLeapTools.free(mob, mob.getX(), mob.getY() + 0.05, mob.getZ()) || level.getBlockState(BlockPos.containing(mob.getEyePosition())).isSuffocating(level, BlockPos.containing(mob.getEyePosition()))) {
         return null;
      }
      ServerPlayer prey = null;
      long longest = Long.MAX_VALUE;
      for (ServerPlayer hunter : java.util.List.copyOf(level.players())) {
         if (Fight.fair(hunter) && (hunter == target || Party.sameParty(hunter, target)) && hunter.distanceToSqr(mob) < 28.0 * 28.0 && Math.abs(hunter.getY() - mob.getY()) < 8.0 && mob.canAttack(hunter)
            && mob.hasLineOfSight(hunter)) {
            long when = TROUBLED.getOrDefault(hunter.getUUID(), 0L);
            if (prey == null || when < longest || when == longest && hunter.distanceToSqr(mob) > prey.distanceToSqr(mob)) {
               prey = hunter;
               longest = when;
            }
         }
      }
      if (prey == null) {
         return null;
      }
      TROUBLED.put(prey.getUUID(), level.getGameTime());
      return new Dive(mob, prey, level);
   }

   // ---------------------------------------------------------------- the move

   private static final class Dive implements MobJobs.Act {
      private enum Phase {
         DIG, TRAVEL, MARK, RISE, OUT
      }

      private final Mob mob;
      private final ServerPlayer prey;
      private final ServerLevel level;
      private final Vec3 home;
      private final double depth, radius;
      private Phase phase = Phase.DIG;
      private int since, stuck;
      /** Where the mound is, and the last place along its way where the creature fits. */
      private Vec3 mound, good;
      private boolean under;
      private long down, ticked;

      Dive(Mob mob, ServerPlayer prey, ServerLevel level) {
         this.mob = mob;
         this.prey = prey;
         this.level = level;
         this.home = mob.position();
         this.mound = this.home;
         this.good = this.home;
         this.depth = Math.min(mob.getBbHeight() + 0.8, 12.0);
         this.radius = Math.clamp(1.3 + mob.getBbWidth() * 0.75, 1.6, 5.0);
      }

      private void next(Phase phase) {
         this.phase = phase;
         this.since = -1;
         this.stuck = 0;
      }

      @Override
      public boolean tick(int age) {
         this.ticked = this.level.getGameTime();
         if (this.phase == Phase.OUT) {
            if (this.since < 0 || this.since >= 10) {
               return this.since++ < 0;
            }
            JobLeapTools.quiet(this.mob);
            this.since++;
            return true;
         }
         if (!Fight.fair(this.prey) || this.prey.level() != this.level) {
            return false;
         }
         JobLeapTools.quiet(this.mob);
         switch (this.phase) {
            case DIG -> this.dig();
            case TRAVEL -> this.travel();
            case MARK -> this.mark();
            default -> this.rise();
         }
         this.since++;
         return true;
      }

      private void put(Vec3 floor, double below) {
         this.mob.noPhysics = true;
         this.mob.fallDistance = 0.0F;
         this.mob.setDeltaMovement(Vec3.ZERO);
         this.mob.setPos(floor.x, floor.y - below, floor.z);
      }

      private void rumble(Vec3 at, float volume) {
         JobLeapTools.stepSound(this.level, at.x, at.y, at.z, volume, 0.55F);
      }

      private void dig() {
         JobLeapTools.face(this.mob, this.prey.getX() - this.home.x, this.prey.getZ() - this.home.z);
         JobLeapTools.dust(this.level, this.home.x, this.home.y, this.home.z, 10, this.mob.getBbWidth() * 0.5, 0.15);
         if (this.since % 4 == 0) {
            this.rumble(this.home, 1.3F);
         }
         if (this.since == 0) {
            this.mob.playAmbientSound();
         }
         if (this.since < SINK) {
            this.mob.setDeltaMovement(0.0, Math.min(0.0, this.mob.getDeltaMovement().y), 0.0);
            return;
         }
         if (!this.under) {
            this.under = true;
            this.down = this.level.getGameTime();
            CompoundTag note = new CompoundTag();
            note.putDouble("x", this.home.x);
            note.putDouble("y", this.home.y);
            note.putDouble("z", this.home.z);
            note.putString("in", this.level.dimension().location().toString());
            this.mob.getPersistentData().put(TAG, note);
            UNDER.put(this.mob, this);
            JobLeapTools.sound(this.mob, SoundEvents.WARDEN_DIG, 1.0F, JobLeapTools.pitch(this.mob));
         }
         this.put(this.home, this.depth * Math.min(1.0, (this.since - SINK + 1) / (double)(DIG - SINK)));
         if (this.since >= DIG) {
            this.mob.setInvisible(true);
            this.next(Phase.TRAVEL);
         }
      }

      private void travel() {
         double x = this.prey.getX() - this.mound.x, z = this.prey.getZ() - this.mound.z, far = Math.hypot(x, z);
         if (far > 0.6) {
            double v = Math.min(far, 0.55);
            Vec3 to = this.along(x / far * v, z / far * v);
            // round a corner of the wall it is at
            to = to != null ? to : this.along(Math.signum(x) * Math.min(Math.abs(x), v), 0.0);
            to = to != null ? to : this.along(0.0, Math.signum(z) * Math.min(Math.abs(z), v));
            if (to == null) {
               this.stuck++;
            } else {
               this.stuck = 0;
               this.mound = to;
               if (this.since % 2 == 0) {
                  Vec3 fits = this.fits(to);
                  this.good = fits != null ? fits : this.good;
               }
            }
         }
         this.put(this.mound, this.depth);
         JobLeapTools.dust(this.level, this.mound.x, this.mound.y, this.mound.z, 8, 0.2 + this.mob.getBbWidth() * 0.3, 0.12);
         if (this.since % 4 == 0) {
            this.rumble(this.mound, 1.0F);
         }
         if (far <= 0.8 && this.since > 6 || this.stuck > 8 || this.since >= TRAVEL) {
            this.choose();
            this.next(Phase.MARK);
         }
      }

      private Vec3 along(double x, double z) {
         if (x * x + z * z < 1.0E-4) {
            return null;
         }
         double y = JobLeapTools.ground(this.level, this.mound.x + x, this.mound.y, this.mound.z + z, 1.4, 3.5, true);
         return Double.isNaN(y) ? null : new Vec3(this.mound.x + x, y, this.mound.z + z);
      }

      /** This place, or a little above it for a wide one on rough ground, if the body fits; in our own halls only where home is in sight. */
      private Vec3 fits(Vec3 at) {
         if (Fight.ours(this.mob) && !JobLeapTools.sees(this.mob, this.home.add(0.0, 1.5, 0.0), at.add(0.0, 1.5, 0.0))) {
            return null;
         }
         for (double up = 0.0; up <= 1.5; up += 0.5) {
            if (JobLeapTools.free(this.mob, at.x, at.y + up + 0.05, at.z)) {
               return at.add(0.0, up, 0.0);
            }
         }
         return null;
      }

      /** Where it comes up: at the mound, or as near to it as there is room. */
      private void choose() {
         for (double far = 0.0; far <= 3.0; far += 1.0) {
            for (int i = 0; i < (far == 0.0 ? 1 : 8); i++) {
               double a = Math.PI * 2 * i / 8, x = this.mound.x + Math.cos(a) * far, z = this.mound.z + Math.sin(a) * far;
               double y = JobLeapTools.ground(this.level, x, this.mound.y, z, 1.4, 2.0, true);
               Vec3 at = Double.isNaN(y) ? null : new Vec3(x, y, z);
               if (at != null && JobLeapTools.sees(this.mob, this.mound.add(0.0, 1.4, 0.0), at.add(0.0, 1.4, 0.0))) {
                  at = this.fits(at);
                  if (at != null) {
                     this.good = at;
                     return;
                  }
               }
            }
         }
      }

      private void mark() {
         if (this.since == 0) {
            this.level.playSound(null, this.good.x, this.good.y, this.good.z, SoundEvents.WARDEN_EMERGE, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.4F * JobLeapTools.pitch(this.mob));
         }
         this.put(this.good, this.depth);
         JobLeapTools.warn(this.level, this.good, this.radius, RED, this.since);
         JobLeapTools.dust(this.level, this.good.x, this.good.y, this.good.z, 6 + this.since, this.radius * 0.4, 0.05 + this.since * 0.015);
         if (this.since % 4 == 0) {
            this.rumble(this.good, 1.5F);
         }
         if (this.since >= MARK) {
            this.seen();
            this.mob.swing(InteractionHand.MAIN_HAND);
            JobLeapTools.sound(this.mob, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5F, JobLeapTools.pitch(this.mob));
            JobLeapTools.burst(this.mob, this.level, this.good, this.radius, MobJobs.power(this.mob, 1.4F), Fight.blocks(this.mob) * 1.2);
            this.next(Phase.RISE);
         }
      }

      private void rise() {
         this.put(this.good, this.depth * Math.max(0.0, 1.0 - (this.since + 1) / (double)RISE));
         JobLeapTools.dust(this.level, this.good.x, this.good.y, this.good.z, 20, this.mob.getBbWidth() * 0.5, 0.3);
         if (this.since + 1 >= RISE) {
            this.up(this.good);
         }
      }

      private void seen() {
         this.mob.setInvisible(this.mob.hasEffect(MobEffects.INVISIBILITY));
      }

      /** On its feet there, whole, seen, and forgotten here. */
      private void up(Vec3 at) {
         UNDER.remove(this.mob, this);
         this.under = false;
         this.seen();
         stand(this.mob, at);
         this.next(Phase.OUT);
      }

      /** Up at once, at the best place there is. */
      void surface() {
         if (!this.under) {
            return;
         }
         Vec3 at = this.good;
         if (!JobLeapTools.free(this.mob, at.x, at.y + 0.05, at.z)) {
            at = room(this.mob, this.home);
         }
         JobLeapTools.dust(this.level, at.x, at.y, at.z, 30, this.mob.getBbWidth() * 0.5, 0.2);
         this.rumble(at, 1.3F);
         this.up(at);
      }

      @Override
      public void stop() {
         this.surface();
         JobLeapTools.wake(this.mob);
      }
   }

   // ---------------------------------------------------------------- never lost

   private static void stand(Mob mob, Vec3 at) {
      mob.noPhysics = false;
      mob.fallDistance = 0.0F;
      mob.setDeltaMovement(Vec3.ZERO);
      mob.setPos(at.x, at.y + 0.02, at.z);
      mob.hasImpulse = true;
      mob.getPersistentData().remove(TAG);
   }

   /** The nearest place to this one where its body fits, upwards first; this one if there is none. */
   private static Vec3 room(Mob mob, Vec3 near) {
      for (double up = 0.0; up <= 12.0; up += 0.5) {
         for (int i = -1; i < (up > 4.0 ? 0 : 8); i++) {
            double far = i < 0 ? 0.0 : 1.5, x = near.x + Math.cos(Math.PI * i / 4) * far, z = near.z + Math.sin(Math.PI * i / 4) * far;
            if (JobLeapTools.free(mob, x, near.y + up + 0.05, z)) {
               return new Vec3(x, near.y + up, z);
            }
         }
      }
      return near;
   }

   /** Its own mind forgets whom it cannot see. Before the jobs look at it, it is told again. */
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onTick(EntityTickEvent.Post event) {
      if (!UNDER.isEmpty() && event.getEntity() instanceof Mob mob) {
         Dive dive = UNDER.get(mob);
         if (dive != null && mob.isAlive() && Fight.fair(dive.prey) && dive.prey.level() == mob.level() && !(mob.getTarget() instanceof ServerPlayer)) {
            mob.setTarget(dive.prey);
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (!UNDER.isEmpty()) {
         for (Map.Entry<Mob, Dive> one : new ArrayList<>(UNDER.entrySet())) {
            Mob mob = one.getKey();
            Dive dive = one.getValue();
            long now = dive.level.getGameTime();
            if (mob.isRemoved()) {
               // unloaded: the note was saved with it
               UNDER.remove(mob);
            } else if (now - dive.ticked > 5L || now - dive.down > MOST) {
               dive.stop();
            }
         }
      }
      if (!LOST.isEmpty()) {
         for (Map.Entry<Mob, Integer> one : List.copyOf(LOST.entrySet())) {
            Mob mob = one.getKey();
            CompoundTag note = mob.getPersistentData().getCompound(TAG);
            if (mob.isRemoved() || !mob.getPersistentData().contains(TAG)) {
               LOST.remove(mob);
               continue;
            }
            Vec3 home = new Vec3(note.getDouble("x"), note.getDouble("y"), note.getDouble("z"));
            boolean same = note.getString("in").equals(mob.level().dimension().location().toString());
            if (same && mob.level().isLoaded(BlockPos.containing(home))) {
               stand(mob, room(mob, home));
               LOST.remove(mob);
            } else if (one.getValue() > 40) {
               // its hole is far away: up where it is
               stand(mob, room(mob, mob.position()));
               LOST.remove(mob);
            } else {
               mob.fallDistance = 0.0F;
               mob.setDeltaMovement(Vec3.ZERO);
               LOST.put(mob, one.getValue() + 1);
            }
         }
      }
   }

   /** Killed below: up first, so that what it drops lies on the floor. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (!UNDER.isEmpty() && event.getEntity() instanceof Mob mob) {
         Dive dive = UNDER.get(mob);
         if (dive != null) {
            dive.surface();
         }
      }
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof Mob mob && mob.getPersistentData().contains(TAG) && !UNDER.containsKey(mob)) {
         LOST.put(mob, 0);
      }
   }

   @SubscribeEvent
   public static void onHurt(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getSource().getEntity() instanceof Mob) {
         TROUBLED.put(player.getUUID(), player.level().getGameTime());
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      TROUBLED.remove(event.getEntity().getUUID());
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      UNDER.clear();
      LOST.clear();
      TROUBLED.clear();
   }
}
