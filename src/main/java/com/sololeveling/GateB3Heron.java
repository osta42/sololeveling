package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Heron Twins: the one above, and the life of both. When they change sides it is still this creature that stands above; the two only
 * exchange their plumage and, after a Crossing, their places, so that nobody can say which is which.
 */
public final class GateB3Heron extends GateLord {
   public static final int STITCH = FIRST, FAN = FIRST + 1, STOOP = FIRST + 2, CROSSING = FIRST + 3, CHANGE = FIRST + 4, DOWN = FIRST + 5, OPEN = FIRST + 6, SHAKES = FIRST + 7;
   public static final int DARK = 3;
   /** Ticks into the Stoop: up, over the ring, down. */
   public static final int LEAPS = 10, OVER = 26, LANDS = 38;
   private static final double WAVE = 11;
   private final Set<ServerPlayer> hit = new HashSet<>();
   private boolean parried;
   private Vec3 at;
   private double heading;
   private long stoop, fan, change, crossing;

   public GateB3Heron(EntityType<? extends GateB3Heron> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB3Heron.this.yBodyRot = GateB3Heron.this.getYRot();
            GateB3Heron.this.yHeadRot = GateB3Heron.this.getYRot();
         }
      };
   }

   @Override
   public String shape() {
      return this.flag(DARK) ? "heron_dark" : "heron_pale";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateB3Fight house() {
      return GateB3Fight.of(this.stage);
   }

   private GateB3Below below() {
      GateB3Fight house = this.house();
      return house != null && house.below != null && house.below.isAlive() ? house.below : null;
   }

   // ---------------------------------------------------------------- one life

   /** What was done to the other. */
   boolean through(DamageSource source, float amount) {
      int keep = this.invulnerableTime;
      this.invulnerableTime = 0;
      boolean done = super.hurt(source, amount);
      this.invulnerableTime = keep;
      return done;
   }

   /** The other one's bill came up through its foot. */
   boolean pierced() {
      int act = this.act();
      if (act == TURN || act == CROSSING || act == CHANGE || act == DOWN || act == STOOP && this.age > LEAPS) {
         return false;
      }
      this.clearFloor();
      this.roomHurt(this.getMaxHealth() * 0.035F);
      if (this.act() != TURN) {
         this.begin(DOWN);
      }
      this.sound(SoundEvents.PARROT_HURT, 3.0F, 0.4F);
      if (this.level() instanceof ServerLevel level) {
         Fx.shards(level, this.getX(), this.getY() + 2, this.getZ(), 40, 0.8, 0.5, GateB3Fight.WHITE);
      }
      return true;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == STOOP && this.age > LEAPS + 2 && this.age < LANDS || this.act() == CHANGE && this.age > 8 && this.age < 34 || super.untouched(source);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && (this.act() == DOWN || this.act() == OPEN) && source.getEntity() instanceof ServerPlayer) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   private void begin(int act) {
      this.parried = false;
      this.hit.clear();
      this.act(act);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.4F, 0.5F);
      long now = level.getGameTime();
      this.change = now + 440;
      this.stoop = now + 160;
      this.crossing = now + 260;
      if (this.house() != null) {
         this.house().splash(this.getX(), this.getZ(), 2.0F);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.clearFloor();
         this.setNoGravity(false);
         if (this.below() != null) {
            this.below().away();
         }
         this.sound(SoundEvents.PARROT_IMITATE_PHANTOM, 3.0F, 0.4F);
         this.crossing = level.getGameTime() + 80;
      }
      if (this.age == 22 && this.house() != null) {
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.6F);
         this.wave(level, this.position(), 0);
         for (ServerPlayer one : this.hunters(7)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
         }
      }
   }

   private boolean may(boolean lone) {
      GateB3Fight house = this.house();
      return house == null || lone || house.pair(false);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      GateB3Below other = this.below();
      boolean dark = this.flag(DARK);
      if (this.gap <= 0) {
         if (this.phase() >= 2 && now > this.crossing && other != null && other.free() && distance < 20 && this.cross(hunter)) {
            this.crossing = now + 420;
            this.change = now + 420;
            return;
         }
         if (this.phase() < 2 && now > this.change && other != null && other.free()) {
            this.change = now + 500;
            this.begin(CHANGE);
            other.change(this.position());
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.5F);
            return;
         }
         if (now > this.stoop && distance > (dark ? 2 : 6) && distance < 24 && this.may(false)) {
            this.stoop = now + (dark ? 150 : 280);
            this.begin(STOOP);
            return;
         }
         if (now > this.fan && distance < 5 && this.may(false)) {
            this.fan = now + (dark ? 110 : 170);
            this.begin(FAN);
            return;
         }
         if (distance < 5 && this.may(false)) {
            this.begin(STITCH);
            return;
         }
      }
      this.stalk(hunter, 3.8, 1.0);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case STITCH -> this.stitch(level, hunter);
         case FAN -> this.fan(level, hunter);
         case STOOP -> this.stoop(level, hunter);
         case CROSSING -> this.crossing(level);
         case CHANGE -> this.change(level);
         case SHAKES, OPEN, DOWN -> {
            this.getNavigation().stop();
            if (this.age % 14 == 0 && this.house() != null) {
               this.house().ring(this.getX(), this.getZ(), 1.6, GateB3Fight.FOAM);
            }
            if (this.age >= (act == DOWN ? 60 : act == OPEN ? 40 : 40)) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   /** Three quick stabs. */
   private void stitch(ServerLevel level, ServerPlayer hunter) {
      int[] on = {14, 26, 38};
      for (int i = 0; i < 3; i++) {
         if (this.age > on[i] - 12 && this.age < on[i] - 3) {
            this.turn(hunter, 13);
         }
         if (this.age == on[i] - 8) {
            Vec3 at = this.ahead(1.6);
            Fx.shards(level, at.x, this.getY() + 3.6, at.z, 6, 0.1, 0.14, GateB3Fight.WARN);
            this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.0F, 1.5F + 0.15F * i);
         }
         if (this.age == on[i]) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.3F);
            this.lunge(0.22, 0);
            if (this.swing(5.0, 34.0F, 0.7F) > 0 && i == 2) {
               for (ServerPlayer one : this.hunters(7)) {
                  if (this.off(one) < 20) {
                     Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                  }
               }
            }
            Vec3 at = this.ahead(4.4);
            level.sendParticles(ParticleTypes.SPLASH, at.x, this.getY() + 0.1, at.z, 14, 0.2, 0, 0.2, 0.2);
         }
      }
      if (this.parried && this.age > on[0]) {
         this.begin(OPEN);
         this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.6F);
         return;
      }
      if (this.age >= 64) {
         this.done(18);
      }
   }

   private void fan(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 16) {
         this.turn(hunter, 9);
      }
      if (this.age >= 4 && this.age < 22 && this.age % 4 == 0) {
         GateB3Fight.cone(level, this.position(), this.getYRot(), 5.4, 220);
      }
      if (this.age == 2) {
         this.sound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.5F);
      }
      if (this.age == 22) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
         this.sound(SoundEvents.PHANTOM_FLAP, 2.4F, 0.7F);
         this.swing(5.4, 220.0F, 1.1F);
         for (int i = 0; i < 16; i++) {
            double a = Math.toRadians(this.getYRot() - 100 + 200 * i / 15.0);
            level.sendParticles(ParticleTypes.SPLASH, this.getX() - Math.sin(a) * 4.6, this.getY() + 0.1, this.getZ() + Math.cos(a) * 4.6, 6, 0.3, 0, 0.3, 0.2);
         }
      }
      if (this.parried && this.age > 22) {
         this.begin(OPEN);
         return;
      }
      if (this.age >= 50) {
         this.done(18);
      }
   }

   /** Up out of sight and down on somebody; a wave runs out from it. */
   private void stoop(ServerLevel level, ServerPlayer hunter) {
      GateB3Fight house = this.house();
      if (this.age < LEAPS) {
         this.turn(hunter, 14);
      }
      if (this.age == 2) {
         Vec3 to = hunter == null || house == null ? this.position() : house.going(hunter, 6);
         this.at = new Vec3(to.x, this.stage == null ? this.getY() : this.stage.middle.getY(), to.z);
         this.markExactly(this.at.x, this.at.y, this.at.z, 3.0, LANDS - 2, 1.5F, GateB3Fight.WARN, null);
      }
      if (this.age == LEAPS) {
         this.sound(SoundEvents.PHANTOM_FLAP, 3.0F, 0.6F);
         if (house != null) {
            house.splash(this.getX(), this.getZ(), 1.4F);
         }
      }
      if (this.age == OVER && this.at != null) {
         this.setPos(this.at.x, this.at.y, this.at.z);
         this.sound(SoundEvents.PHANTOM_SWOOP, 3.0F, 0.6F);
      }
      if (this.age == LANDS && house != null && this.at != null) {
         house.crush(this.at.x, this.at.z, 4.2);
         house.splash(this.at.x, this.at.z, 2.4F);
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.2F);
         this.wave(level, this.at, 0.6F);
      }
      if (this.age >= LANDS + 36) {
         this.done(18);
      }
   }

   /** A ring runs out over the water. Who is off the water when it passes, in a jump or on a rock, does not feel it. */
   private void wave(ServerLevel level, Vec3 from, float power) {
      GateB3Fight house = this.house();
      if (house == null) {
         return;
      }
      int ticks = 28;
      this.stage.prop("ripple", this.stage.x(from.x), 0, this.stage.z(from.z), 0, 0).passing(ticks + 6);
      Set<ServerPlayer> felt = new HashSet<>();
      for (int t = 2; t <= ticks; t++) {
         double r = wide(t);
         this.stage.after(t, () -> {
            if (power <= 0 || !this.isAlive()) {
               return;
            }
            for (ServerPlayer one : this.hunters(WAVE + 12)) {
               double d = flat(from.x, from.z, one);
               if (Math.abs(d - r) < 0.45 && one.getY() < from.y + 0.35 && felt.add(one) && this.burnt(one, power)) {
                  Fight.throwBack(one, from.x, from.z, 2.5, 0.4);
               }
            }
         });
      }
   }

   /** How far the wave has come after so many ticks. */
   public static double wide(double t) {
      return Math.min(WAVE, 1 + t * (WAVE - 1) / 28);
   }

   /** Where the lanes would begin: one from here through the hunter, the other from the side. False where there is no room. */
   private boolean cross(ServerPlayer hunter) {
      GateB3Fight house = this.house();
      double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), d = Math.hypot(dx, dz);
      if (d < 0.5) {
         return false;
      }
      dx /= d;
      dz /= d;
      for (int s = -1; s <= 1; s += 2) {
         Vec3 from = new Vec3(hunter.getX() + dz * 9 * s, this.stage.middle.getY(), hunter.getZ() - dx * 9 * s);
         boolean clear = true;
         for (int i = 0; i <= 9 && clear; i++) {
            clear = house.place.open(this.stage.x(from.x - dz * s * 2 * i), this.stage.z(from.z + dx * s * 2 * i), 1.2) && house.place.open(this.stage.x(this.getX() + dx * 2 * i), this.stage.z(this.getZ() + dz * 2 * i), 1.2);
         }
         if (clear) {
            this.heading = GateB3Fight.yaw(dx, dz);
            this.begin(CROSSING);
            this.below().cross(from, GateB3Fight.yaw(-dz * s, dx * s));
            this.sound(SoundEvents.PARROT_IMITATE_PHANTOM, 2.4F, 0.5F);
            return true;
         }
      }
      return false;
   }

   private void crossing(ServerLevel level) {
      this.setYRot((float)this.heading);
      if (this.age >= 6 && this.age < 30 && this.age % 4 == 2) {
         GateB3Fight.lane(level, this.position(), this.heading, 18, 1.4);
      }
      if (this.age == 32) {
         this.sound(SoundEvents.PHANTOM_SWOOP, 2.6F, 0.7F);
      }
      if (this.age > 32 && this.age <= 46) {
         dash(this, this.house(), this.heading, this.age - 32, this.hit);
      }
      if (this.age == 50) {
         // they have changed sides, and nobody saw it: each is now the other
         GateB3Below other = this.below();
         if (other != null) {
            Vec3 a = this.position(), b = other.position();
            float ya = this.getYRot(), yb = other.getYRot();
            boolean dark = this.flag(DARK);
            this.setPos(b);
            this.setYRot(yb);
            this.flag(DARK, other.flag(DARK));
            other.setPos(a);
            other.setYRot(ya);
            other.flag(DARK, dark);
         }
         this.begin(SHAKES);
      }
   }

   /** One tick of a run over the water, from 1 to 14: 18 blocks. */
   static void dash(FloorMob one, GateB3Fight house, double yaw, int t, Set<ServerPlayer> hit) {
      double a = Math.toRadians(yaw), x = one.getX() - Math.sin(a) * 18 / 14, z = one.getZ() + Math.cos(a) * 18 / 14;
      if (t < 1 || t > 14 || house == null || !house.water(house.stage.x(x), house.stage.z(z)) && t > 3) {
         return;
      }
      one.setDeltaMovement(Vec3.ZERO);
      one.setPos(x, house.stage.middle.getY(), z);
      if (t % 3 == 0) {
         house.splash(x, z, 0.8F);
      }
      for (ServerPlayer hunter : house.stage.hunters()) {
         if (Math.hypot(hunter.getX() - x, hunter.getZ() - z) < 1.7 && hunter.getY() < one.getY() + 3 && hit.add(hunter)
            && Fight.hurt(hunter, one.damageSources().mobAttack(one), one.power(1.2F))) {
            Fight.throwBack(hunter, x + Math.sin(a), z - Math.cos(a), 4.5, 0.4);
         }
      }
   }

   private void change(ServerLevel level) {
      GateB3Fight house = this.house();
      this.getNavigation().stop();
      if (house != null && this.age % 5 == 0 && this.age < 24) {
         house.ring(this.getX(), this.getZ(), 1 + this.age * 0.1, GateB3Fight.FOAM);
      }
      if (this.age == 12 || this.age == 24) {
         if (house != null) {
            house.splash(this.getX(), this.getZ(), 1.4F);
         }
      }
      if (this.age == 20) {
         this.flag(DARK, !this.flag(DARK));
      }
      if (this.age >= 42) {
         this.done(14);
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   protected int dying() {
      return 66;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.below() != null) {
         this.below().meet(this.position());
      }
      this.setDeltaMovement(Vec3.ZERO);
      this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.7F);
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.deathTime > 34 && this.deathTime % 3 == 0) {
         Fx.motes(level, this.getX(), this.getY() + 3, this.getZ(), 14, 1.2, 0.05, GateB3Fight.FOAM);
      }
      if (this.deathTime >= this.dying()) {
         if (this.below() != null) {
            this.below().discard();
         }
         this.remove(RemovalReason.KILLED);
      }
   }
}
