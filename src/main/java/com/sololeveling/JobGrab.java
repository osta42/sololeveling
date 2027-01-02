package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Grabbers: seize a hunter and throw them (docs/MOB-OVERHAUL.md, section 6; docs/jobs/grab.md). */
final class JobGrab implements MobJobs.Job {
   private static final int DANGER = 0xFF5030, LINE = 0xE8E0C0;

   /** What it does with whom it has caught. */
   private enum Way {
      /** Held before it, then thrown. */
      HURL(22),
      /** Lifted over its head, then thrown. */
      LIFT(28),
      /** Swung round and let go. */
      WHIRL(24),
      /** Shaken in its teeth or on its horns, then tossed. */
      SHAKE(24),
      /** Pulled in from afar on a line, then thrown. */
      REEL(20),
      /** Snapped up without a step, then spat out. */
      SNAP(26);

      final int ticks;

      Way(int ticks) {
         this.ticks = ticks;
      }
   }

   private static Way way(Mob mob) {
      return switch (JobGrabTools.id(mob)) {
         case "foliaath", "gum_worm" -> Way.SNAP;
         case "zombie_fisherman", "barnacle" -> Way.REEL;
         case "sea_bear", "mauler", "ravager" -> Way.SHAKE;
         case "minotaur", "minotaurus", "oni", "coral_golem", "beast_horsehoe_crab", "marauder", "cowlin_brute" -> Way.WHIRL;
         case "cyclops", "executioner", "endersent", "nucleeper", "krampus_henchman", "pumpkin_bruiser", "zombie_bruiser" -> Way.LIFT;
         default -> Way.HURL;
      };
   }

   /** What the grip leaves behind, or null. Teeth bleed, dead hands rot; a bare fist does nothing more. */
   private static Wounds.Kind wound(Mob mob, Way way) {
      Families.Family family = Families.of(mob);
      if (family == null) {
         return null;
      }
      return switch (family) {
         case UNDEAD -> Wounds.Kind.ROT;
         case BEASTS, DRAKES -> way == Way.SHAKE ? Wounds.Kind.BLEED : null;
         case CONSTRUCTS -> Wounds.Kind.DENT;
         case FROST -> Wounds.Kind.FROST;
         case FLAME -> Wounds.Kind.BURN;
         case FOREST -> Wounds.Kind.VENOM;
         case VOID -> Wounds.Kind.UNMOORED;
      };
   }

   @Override
   public int rest(Mob mob) {
      return 140 + mob.getRandom().nextInt(80);
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      if (mob.isPassenger() || MobRules.grabs() && !Holds.can(target) || !mob.hasLineOfSight(target)) {
         return null;
      }
      Way way = way(mob);
      double gap = Math.hypot(target.getX() - mob.getX(), target.getZ() - mob.getZ()) - (mob.getBbWidth() + target.getBbWidth()) * 0.5;
      double up = target.getY() - mob.getY();
      if (way == Way.REEL && gap > 4.0) {
         return gap < 13.0 && Math.abs(up) < 7.0 ? new Seizing(mob, target, level, way, true) : null;
      }
      if (gap > (way == Way.SNAP ? 2.6 : 5.0) || up > mob.getBbHeight() * 0.7 + 0.5 || up < -1.5) {
         return null;
      }
      if (way != Way.SNAP && !mob.onGround() && !mob.isInWater() && !mob.isNoGravity()) {
         return null;
      }
      return new Seizing(mob, target, level, way, false);
   }

   private enum Stage {
      WARN, LUNGE, PULL, HOLD, REST
   }

   private static final class Seizing implements MobJobs.Act {
      private final Mob mob;
      private final ServerLevel level;
      private final Way way;
      /** Throws a line instead of itself. */
      private final boolean line;
      private final boolean heavy;
      private final int warn;
      private ServerPlayer who;
      private Stage stage = Stage.WARN;
      private int since;
      private float yaw;
      private Vec3 aim;
      private double left;
      private int hold;
      private float spin;
      private boolean thrown;
      private int pullFrom;

      Seizing(Mob mob, ServerPlayer who, ServerLevel level, Way way, boolean line) {
         this.mob = mob;
         this.who = who;
         this.level = level;
         this.way = way;
         this.line = line;
         this.heavy = mob.getBbWidth() >= 1.3F || way == Way.LIFT;
         this.warn = this.heavy ? 22 : line ? 18 : 15;
         this.yaw = JobGrabTools.yaw(mob, who.getX(), who.getZ());
         this.aim = who.getBoundingBox().getCenter();
      }

      private void to(Stage next) {
         this.stage = next;
         this.since = -1;
      }

      @Override
      public boolean tick(int age) {
         if (!Fight.fair(this.who) || this.who.level() != this.level) {
            return false;
         }
         JobGrabTools.still(this.mob);
         boolean on = switch (this.stage) {
            case WARN -> this.warn();
            case LUNGE -> this.lunge();
            case PULL -> this.pull();
            case HOLD -> this.hold();
            case REST -> this.since < 14;
         };
         this.since++;
         return on;
      }

      // ------------------------------------------------- it comes

      private double reach() {
         return this.line ? 14.0 : this.way == Way.SNAP ? 3.2 : 6.0;
      }

      private boolean warn() {
         int t = this.since;
         // the last four ticks it goes where it looks: step aside
         if (t < this.warn - 4) {
            this.yaw = JobGrabTools.yaw(this.mob, this.who.getX(), this.who.getZ());
            this.aim = this.who.getBoundingBox().getCenter();
         }
         JobGrabTools.face(this.mob, this.yaw, 25.0F, JobGrabTools.pitch(this.mob, this.aim));
         if (t == 0) {
            this.mob.playAmbientSound();
            JobGrabTools.sound(this.mob, SoundEvents.RAVAGER_ROAR, 0.9F, JobGrabTools.voice(this.mob));
         }
         if (t == this.warn - 5) {
            this.mob.swing(InteractionHand.MAIN_HAND);
            JobGrabTools.sound(this.mob, this.line ? SoundEvents.FISHING_BOBBER_THROW : SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
         }
         Vec3 ahead = JobGrabTools.way(this.yaw);
         double half = this.mob.getBbWidth() * 0.5;
         if (t % 3 == 0) {
            if (this.line) {
               JobGrabTools.line(this.level, this.hand(), this.aim, DANGER, 0.8F, 0.6);
            } else {
               // the strip it will cross, as wide as its grip
               Vec3 side = new Vec3(-ahead.z, 0.0, ahead.x).scale(half + 0.6), from = this.mob.position().add(0.0, 0.15, 0.0).add(ahead.scale(half)), to = from.add(ahead.scale(this.reach()));
               JobGrabTools.line(this.level, from.add(side), to.add(side), DANGER, 1.2F, 0.5);
               JobGrabTools.line(this.level, from.subtract(side), to.subtract(side), DANGER, 1.2F, 0.5);
            }
            // open hands
            Vec3 grip = this.hand(), out = new Vec3(-ahead.z, 0.0, ahead.x).scale(half * 0.8 + 0.2);
            Fx.motes(this.level, grip.x + out.x, grip.y, grip.z + out.z, 2, 0.12, 0.01, DANGER);
            Fx.motes(this.level, grip.x - out.x, grip.y, grip.z - out.z, 2, 0.12, 0.01, DANGER);
         }
         // it draws back before it springs
         if (!this.line && this.way != Way.SNAP && t > 3 && t < this.warn - 5 && this.mob.onGround() && this.footing(ahead.scale(-1.0))) {
            this.mob.setDeltaMovement(-ahead.x * 0.07, this.mob.getDeltaMovement().y, -ahead.z * 0.07);
         }
         if (t >= this.warn) {
            this.left = this.reach();
            if (this.line) {
               return this.cast();
            }
            JobGrabTools.sound(this.mob, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, this.heavy ? 0.6F : 0.9F);
            this.to(Stage.LUNGE);
         }
         return true;
      }

      private Vec3 hand() {
         return this.mob.position().add(0.0, this.mob.getBbHeight() * 0.6, 0.0).add(JobGrabTools.way(this.yaw).scale(this.mob.getBbWidth() * 0.5 + 0.2));
      }

      private boolean footing(Vec3 ahead) {
         double d = this.mob.getBbWidth() * 0.5 + 0.8;
         return this.mob.isInWater() || this.mob.isNoGravity() || JobGrabTools.ground(this.level, this.mob.getX() + ahead.x * d, this.mob.getY(), this.mob.getZ() + ahead.z * d, 3);
      }

      private boolean lunge() {
         Vec3 ahead = JobGrabTools.way(this.yaw);
         JobGrabTools.turn(this.mob, this.yaw, 0.0F);
         ServerPlayer caught = this.touched(ahead);
         if (caught != null) {
            this.mob.setDeltaMovement(0.0, Math.min(0.0, this.mob.getDeltaMovement().y), 0.0);
            this.strike(caught, 0.5F);
            return true;
         }
         if (this.way == Way.SNAP) {
            if (this.since >= 4) {
               this.miss();
            }
            return true;
         }
         if (this.left <= 0.0 || this.since > 3 && this.mob.horizontalCollision && !this.mob.onGround() && this.mob.getDeltaMovement().y < 0.0 || this.since > 14 || !this.footing(ahead)) {
            this.miss();
            return true;
         }
         double speed = this.heavy ? 0.62 : 0.7, y = this.mob.getDeltaMovement().y;
         if (this.since == 0 && this.mob.onGround()) {
            y = 0.2;
         } else if (this.mob.horizontalCollision && this.mob.onGround()) {
            y = 0.42;
         }
         this.mob.setDeltaMovement(ahead.x * speed, y, ahead.z * speed);
         this.mob.hasImpulse = true;
         this.left -= speed;
         if (this.since % 2 == 0) {
            this.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, this.mob.getX(), this.mob.getY() + 0.1, this.mob.getZ(), 3, this.mob.getBbWidth() * 0.3, 0.05, this.mob.getBbWidth() * 0.3, 0.02);
         }
         return true;
      }

      private void miss() {
         this.mob.setDeltaMovement(0.0, Math.min(0.0, this.mob.getDeltaMovement().y), 0.0);
         this.to(Stage.REST);
      }

      /** Whoever is within its grip: the one it went for first, else anybody in the way. */
      private ServerPlayer touched(Vec3 ahead) {
         double more = this.way == Way.SNAP ? this.reach() * 0.5 : 0.5;
         AABB grip = this.mob.getBoundingBox().inflate(0.35, 0.3, 0.35).expandTowards(ahead.x * more * 2.0, 0.0, ahead.z * more * 2.0);
         ServerPlayer found = null;
         for (ServerPlayer player : java.util.List.copyOf(this.level.players())) {
            if (Fight.fair(player) && player.getBoundingBox().intersects(grip) && this.mob.hasLineOfSight(player)
               && player.position().subtract(this.mob.position()).multiply(1.0, 0.0, 1.0).dot(ahead) > -0.2 && (found == null || player == this.who)) {
               found = player;
            }
         }
         return found;
      }

      /** The blow comes first: whoever parries or dodges it is not seized. */
      private void strike(ServerPlayer player, float share) {
         this.mob.swing(InteractionHand.MAIN_HAND);
         if (!Fight.hurt(player, this.mob.damageSources().mobAttack(this.mob), MobJobs.power(this.mob, share)) || !Fight.fair(player)) {
            this.miss();
            return;
         }
         this.who = player;
         if (this.line) {
            this.pullFrom = this.mob.tickCount;
            JobGrabTools.sound(this.mob, SoundEvents.FISHING_BOBBER_RETRIEVE, 1.5F, 0.6F);
            this.to(Stage.PULL);
         } else {
            this.seize();
         }
      }

      // ------------------------------------------------- the line

      private boolean cast() {
         Vec3 from = this.hand(), dir = this.aim.subtract(from).normalize(), to = from.add(dir.scale(this.reach()));
         var wall = this.level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.mob));
         to = wall.getLocation();
         ServerPlayer first = null;
         double best = Double.MAX_VALUE;
         for (ServerPlayer player : java.util.List.copyOf(this.level.players())) {
            if (Fight.fair(player) && player.getBoundingBox().inflate(0.35).clip(from, to).isPresent() && player.distanceToSqr(from) < best) {
               best = player.distanceToSqr(from);
               first = player;
            }
         }
         JobGrabTools.line(this.level, from, first == null ? to : first.getBoundingBox().getCenter(), LINE, 0.7F, 0.25);
         if (first == null || MobRules.grabs() && !Holds.can(first)) {
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.miss();
         } else {
            this.strike(first, 0.3F);
         }
         return true;
      }

      private boolean pull() {
         // a friend's blow cuts the line
         if (!MobRules.grabs() || this.mob.getLastHurtByMob() instanceof ServerPlayer friend && friend != this.who && this.mob.getLastHurtByMobTimestamp() > this.pullFrom) {
            this.miss();
            return true;
         }
         Vec3 to = this.mob.position().add(JobGrabTools.way(this.mob.getYRot()).scale(this.ahead())), way = to.subtract(this.who.position());
         JobGrabTools.face(this.mob, JobGrabTools.yaw(this.mob, this.who.getX(), this.who.getZ()), 30.0F, 0.0F);
         if (way.length() < 2.4) {
            this.seize();
            return true;
         }
         if (this.since > 30 || way.length() > 18.0) {
            this.miss();
            return true;
         }
         Vec3 go = way.normalize().scale(0.75);
         this.who.setDeltaMovement(go.x, go.y + (this.who.horizontalCollision ? 0.35 : 0.08), go.z);
         this.who.hurtMarked = true;
         this.who.fallDistance = 0.0F;
         if (this.since % 2 == 0) {
            JobGrabTools.line(this.level, this.hand(), this.who.getBoundingBox().getCenter(), LINE, 0.7F, 0.3);
         }
         return true;
      }

      // ------------------------------------------------- it has them

      private double ahead() {
         return Math.min(3.2, this.mob.getBbWidth() * 0.5 + 0.6);
      }

      private void seize() {
         double ahead = this.ahead(), up = Mth.clamp(this.mob.getBbHeight() * 0.35, 0.2, 2.0);
         if (this.way == Way.LIFT) {
            double over = Math.min(3.2, this.mob.getBbHeight() + 0.15);
            if (this.level.noCollision(this.who, this.who.getDimensions(this.who.getPose()).makeBoundingBox(this.mob.position().add(0.0, over, 0.0)))) {
               ahead = 0.35;
               up = over;
            }
         } else if (this.way == Way.SNAP) {
            ahead = Math.min(1.6, this.mob.getBbWidth() * 0.5 + 0.2);
            up = Mth.clamp(this.mob.getBbHeight() * 0.5, 0.2, 2.4);
         }
         this.hold = this.way.ticks + (this.heavy ? 4 : 0);
         this.choose();
         if (this.way == Way.WHIRL) {
            // once round (a very wide one: part of it), and it ends facing where the throw goes. Slow enough for the hunter's own game to follow
            double most = Math.min(20.0, Math.toDegrees(0.55 / ahead));
            double turn = Mth.positiveModulo(this.yaw - this.mob.getYRot(), 360.0F);
            if (turn < (most >= 14.0 ? 360.0 : 120.0)) {
               turn += 360.0;
            }
            this.hold = Mth.clamp((int)Math.round(turn / most), 20, 40);
            this.spin = (float)(turn / this.hold);
         }
         if (!Holds.seize(this.mob, this.who, this.hold, ahead, up, this::toss)) {
            Fight.throwBack(this.who, this.mob.getX(), this.mob.getZ(), Fight.blocks(this.mob), 0.35);
            this.miss();
            return;
         }
         Wounds.Kind wound = wound(this.mob, this.way);
         if (wound != null) {
            Wounds.add(this.who, wound, this.mob, 1);
         }
         JobGrabTools.sound(this.mob, SoundEvents.CHAIN_FALL, 1.5F, 0.6F);
         Fx.ring(this.level, this.who.getX(), this.who.getY() + 1.0, this.who.getZ(), DANGER);
         this.to(Stage.HOLD);
      }

      private double blocks() {
         return this.heavy ? 8.0 : this.mob.getBbWidth() > 0.8F ? 7.0 : 6.0;
      }

      /** Where the throw goes: at another hunter, else the open way that asks for the smallest turn. */
      private void choose() {
         ServerPlayer friend = null;
         double best = this.blocks() + 5.0;
         for (ServerPlayer other : java.util.List.copyOf(this.level.players())) {
            double far = other.distanceTo(this.mob);
            if (other != this.who && Fight.fair(other) && far > 2.2 && far < best && Math.abs(other.getY() - this.mob.getY()) < 4.0 && this.mob.hasLineOfSight(other)) {
               best = far;
               friend = other;
            }
         }
         if (friend != null) {
            this.yaw = JobGrabTools.yaw(this.mob, friend.getX(), friend.getZ());
            return;
         }
         float now = this.mob.getYRot();
         Vec3 from = this.mob.position().add(0.0, Math.max(1.0, this.mob.getBbHeight() * 0.6), 0.0);
         for (int i = 0; i < 12; i++) {
            float yaw = now + (i + 1) / 2 * 30.0F * (i % 2 == 0 ? 1.0F : -1.0F);
            Vec3 to = from.add(JobGrabTools.way(yaw).scale(this.blocks()));
            if (JobGrabTools.clear(this.mob, from, to) && JobGrabTools.ground(this.level, to.x, this.mob.getY(), to.z, 5)) {
               this.yaw = yaw;
               return;
            }
         }
         this.yaw = now;
      }

      private void toss(ServerPlayer player) {
         this.thrown = true;
         JobGrabTools.turn(this.mob, this.yaw, -10.0F);
         this.mob.swing(InteractionHand.MAIN_HAND);
         Holds.toss(this.mob, player, this.blocks(), MobJobs.power(this.mob, 0.8F));
         JobGrabTools.sound(this.mob, this.way == Way.SNAP ? SoundEvents.LLAMA_SPIT : SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.6F, this.heavy ? 0.6F : 0.8F);
         Fx.slash(this.level, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.3, DANGER);
      }

      private boolean hold() {
         if (this.thrown || Holds.of(this.mob) != this.who) {
            // thrown, or a friend broke the grip: either way it needs a moment
            this.miss();
            return true;
         }
         this.mob.setDeltaMovement(0.0, Math.min(0.0, this.mob.getDeltaMovement().y), 0.0);
         int t = this.since, rest = this.hold - t;
         if (this.way == Way.WHIRL) {
            JobGrabTools.turn(this.mob, this.mob.getYRot() + this.spin, 0.0F);
            if (t % 5 == 0) {
               JobGrabTools.sound(this.mob, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F + t * 0.015F);
               this.level.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, this.who.getX(), this.who.getY() + 0.8, this.who.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            }
            return true;
         }
         if (t % 5 == 0 && rest > 5) {
            this.choose();
         }
         if (this.way == Way.SHAKE && rest > 8) {
            // from side to side, and a bite each time it turns back
            JobGrabTools.turn(this.mob, this.mob.getYRot() + (t % 6 < 3 ? 14.0F : -14.0F), t % 6 < 3 ? 15.0F : -10.0F);
            if (t % 6 == 5) {
               Fight.hurt(this.who, Fight.area(this.mob), MobJobs.power(this.mob, 0.12F));
               JobGrabTools.sound(this.mob, SoundEvents.FOX_BITE, 1.4F, 0.6F);
            }
         } else if (this.way == Way.SNAP && rest > 8) {
            // chewing
            JobGrabTools.turn(this.mob, this.mob.getYRot(), t % 8 < 4 ? -35.0F : -15.0F);
            if (t % 8 == 7) {
               Fight.hurt(this.who, Fight.area(this.mob), MobJobs.power(this.mob, 0.15F));
               JobGrabTools.sound(this.mob, SoundEvents.GENERIC_EAT, 1.4F, 0.6F);
            }
         } else {
            JobGrabTools.face(this.mob, this.yaw, 24.0F, this.way == Way.LIFT ? -40.0F : 0.0F);
         }
         if (rest == 8) {
            // the throw is coming: a friend sees where it will go
            this.mob.playAmbientSound();
            Vec3 from = this.mob.position().add(0.0, 0.2, 0.0);
            JobGrabTools.line(this.level, from, from.add(JobGrabTools.way(this.yaw).scale(this.blocks())), DANGER, 1.2F, 0.4);
         }
         return true;
      }

      @Override
      public void stop() {
         if (Holds.of(this.mob) != null) {
            Holds.drop(this.mob);
         }
         JobGrabTools.free(this.mob);
      }
   }
}
