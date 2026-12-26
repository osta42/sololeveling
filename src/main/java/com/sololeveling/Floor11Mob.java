package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What the four kinds of floor 11 share: the way round the racks, warned lanes, and cooldowns. */
public abstract class Floor11Mob extends FloorMob {
   protected static final int WARN = 0xFF9238, COLD = 0xB9E6FF;
   private final int[] cool = new int[24];
   private int lost, still;
   private double wasX, wasZ;
   /** The last {@link #cut} was turned aside. */
   protected boolean parried;
   /** Whom the last {@link #cut} hurt. */
   protected final java.util.List<ServerPlayer> landed = new java.util.ArrayList<>();

   protected Floor11Mob(EntityType<? extends Floor11Mob> type, Level level) {
      super(type, level);
   }

   protected Floor11.Fight cold() {
      return this.stage != null && this.stage.plan instanceof Floor11 plan ? plan.fight : null;
   }

   /** Three wide: it needs more room than others. */
   protected boolean wide() {
      return false;
   }

   protected double fx() {
      return this.stage == null ? 0 : this.stage.x(this.getX());
   }

   protected double fz() {
      return this.stage == null ? 0 : this.stage.z(this.getZ());
   }

   // ---------------------------------------------------------------- walking

   /** Nothing stands between it and this hunter. */
   protected boolean open(ServerPlayer hunter) {
      Floor11.Fight cold = this.cold();
      return cold == null || cold.grid.clear(this.fx(), this.fz(), this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), 0.1);
   }

   /** Comes on round the racks until it is this near with nothing between, then turns to face them. False if there is no way. */
   protected boolean come(ServerPlayer hunter, double near, double speed) {
      Floor11.Fight cold = this.cold();
      double d = flat(this.getX(), this.getZ(), hunter);
      boolean open = this.open(hunter);
      if (cold == null || d <= near && open) {
         this.still = 0;
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         return true;
      }
      double x = this.fx(), z = this.fz();
      Vec3 to = cold.grid.step(x, z, hunter, this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), this.wide());
      if (to == null) {
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
         return false;
      }
      return this.walk(to, speed * cold.haste(this, hunter));
   }

   protected boolean walk(Vec3 to, double speed) {
      double x = this.fx(), z = this.fz();
      // caught on a corner: back to the middle of the place it stands on
      if (Math.hypot(x - this.wasX, z - this.wasZ) > 0.25) {
         this.wasX = x;
         this.wasZ = z;
         this.still = 0;
      } else if (++this.still > 24) {
         to = new Vec3(Math.round(x), 0, Math.round(z));
         if (this.still > 34) {
            this.still = 0;
         }
      }
      Vec3 at = this.stage.world(to.x, 0, to.z);
      if (Math.hypot(to.x - x, to.z - z) < 0.12) {
         return true;
      }
      this.getMoveControl().setWantedPosition(at.x, at.y, at.z, speed);
      return true;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      for (int i = 0; i < this.cool.length; i++) {
         if (this.cool[i] > 0) {
            this.cool[i]--;
         }
      }
      // nobody stays where no hunter can come: pushed into ice, or left on a shelf
      if (this.tickCount % 20 == 0 && !this.asleep() && this.cold() != null && this.isAlive() && this.grounded()) {
         int x = (int)Math.round(this.fx()), z = (int)Math.round(this.fz());
         ServerPlayer hunter = this.nearest();
         double hx = hunter == null ? 0 : this.stage.x(hunter.getX()), hz = hunter == null ? 0 : this.stage.z(hunter.getZ());
         boolean lost = hunter != null && (this.cold().grid.cut(x, z, hunter, hx, hz) || Math.abs(this.stage.y(this.getY())) > 1.2);
         this.lost = lost ? this.lost + 1 : 0;
         if (this.lost > 4) {
            int[] to = this.cold().grid.back(x, z, this.wide(), hunter, hx, hz);
            if (to == null) {
               // nothing near: beside the trolley, where everyone can come
               to = new int[] {0, 20};
            }
            Vec3 at = this.stage.world(to[0], 0, to[1]);
            this.moveTo(at.x, at.y, at.z, this.getYRot(), 0.0F);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, at.x, at.y + 1, at.z, 30, 0.5, 0.8, 0.5, 0.05);
            this.lost = 0;
         }
      }
   }

   /** False for what may be over the racks. */
   protected boolean grounded() {
      return true;
   }

   // ---------------------------------------------------------------- striking

   protected boolean ready(int act) {
      return this.cool[act] <= 0;
   }

   protected void begin(int act, int cooldown) {
      this.cool[act] = cooldown;
      this.act(act);
   }

   /** Not again before this many ticks. */
   protected void rest(int act, int cooldown) {
      this.cool[act] = cooldown;
   }

   /** A blow that can be parried, between two distances; it throws as far as this creature does. */
   protected int cut(double from, double reach, float arc, float power) {
      return this.cut(from, reach, arc, power, Fight.blocks(this) * Math.clamp(power, 0.6, 1.2));
   }

   protected int cut(double from, double reach, float arc, float power, double blocks) {
      int hit = 0;
      this.parried = false;
      this.landed.clear();
      for (ServerPlayer player : this.hunters(reach + 4.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d >= from && d <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 3.5 && this.hasLineOfSight(player)) {
            if (this.blow(player, power)) {
               Fight.throwBack(player, this.getX(), this.getZ(), blocks, 0.34);
               this.landed.add(player);
               hit++;
            }
         }
      }
      return hit;
   }

   /** Strikes this one hunter, who may parry it ({@link #parried}). */
   protected boolean blow(ServerPlayer player, float power) {
      float posture = Combat.posture(this);
      if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
         return true;
      }
      this.parried |= Combat.posture(this) > posture + 0.1F || Combat.staggered(this);
      return false;
   }

   /** How far it can go along this line before something stands in the way, no farther than this. */
   protected double run(float yaw, double most) {
      Floor11.Fight cold = this.cold();
      if (cold == null) {
         return 0;
      }
      double a = Math.toRadians(yaw), ax = -Math.sin(a), az = Math.cos(a), half = this.wide() ? 1.25 : 0.45, x = this.fx(), z = this.fz(), far = 0;
      for (double d = 0.5; d <= most + 0.01; d += 0.5) {
         double px = x + ax * d, pz = z + az * d;
         if (!cold.grid.clear(px, pz, px, pz, half) || this.wide() && cold.grid.narrow((int)Math.round(px), (int)Math.round(pz))) {
            break;
         }
         far = d;
      }
      return far;
   }

   /** Along where it looks, this many blocks a tick, whatever the floor says. */
   protected void dash(double speed) {
      double a = Math.toRadians(this.getYRot());
      this.setDeltaMovement(-Math.sin(a) * speed, Math.min(0, this.getDeltaMovement().y), Math.cos(a) * speed);
      this.hasImpulse = true;
   }

   /** Goes a little without turning: sideways or back, its eyes on them. In the floor's own places. False if there is no room. */
   protected boolean drift(double x, double z, double speed) {
      Floor11.Fight cold = this.cold();
      double dx = x - this.fx(), dz = z - this.fz(), d = Math.hypot(dx, dz);
      if (cold == null || !this.onGround()) {
         return cold != null;
      }
      if (d < 0.15) {
         return true;
      }
      dx /= d;
      dz /= d;
      if (!cold.grid.clear(this.fx() + dx * 0.4, this.fz() + dz * 0.4, this.fx() + dx, this.fz() + dz, this.wide() ? 1.2 : 0.4)) {
         return false;
      }
      double v = Math.min(speed, d);
      this.setDeltaMovement(dx * v, this.getDeltaMovement().y, dz * v);
      return true;
   }

   /** Round a hunter at this distance, facing them; {@code way} 1 or -1, or 0 to go straight back to that distance. False if something is in the way. */
   protected boolean wheel(ServerPlayer hunter, double radius, int way, double speed) {
      if (this.stage == null) {
         return false;
      }
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), a = Math.atan2(this.fz() - hz, this.fx() - hx) + way * 0.4;
      this.face(hunter.getX(), hunter.getZ(), 14.0F);
      return this.drift(hx + Math.cos(a) * radius, hz + Math.sin(a) * radius, speed);
   }

   /** Warns of a lane on the floor before it, for this many ticks. */
   protected void strip(float yaw, double wide, double length, int ticks) {
      if (this.stage != null) {
         this.stage.prop("strip", this.fx(), 0.01, this.fz(), yaw, strip(wide, length, ticks)).passing(ticks + 5);
      }
   }

   /** What a lane's art is told: its size in tenths and how long it warns. */
   static int strip(double wide, double length, int ticks) {
      return ticks * 1_000_000 + (int)Math.round(wide * 10) * 1000 + (int)Math.round(length * 10);
   }

   /** Whether they stand in a lane that begins at this place. */
   protected static boolean within(ServerPlayer player, double x, double z, float yaw, double wide, double length) {
      double a = Math.toRadians(yaw), ax = -Math.sin(a), az = Math.cos(a), px = player.getX() - x, pz = player.getZ() - z, along = px * ax + pz * az;
      return along > -0.4 && along < length + 0.3 && Math.abs(px * az - pz * ax) < wide / 2 + 0.25;
   }

   /** What it takes more, or less, than it should now. */
   protected float softness() {
      return 1.0F;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, source.getEntity() == null ? amount : amount * this.softness());
   }

   protected void hear(SoundEvent sound, float volume, float pitch) {
      this.level().playSound(null, this.getX(), this.getY() + 1.0, this.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
   }

   protected float toward(ServerPlayer player) {
      return (float)Math.toDegrees(Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0F;
   }

   protected void turn(float yaw) {
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.setYHeadRot(yaw);
   }

   // ---------------------------------------------------------------- the end

   /** One tick of its death, on the server. */
   protected void falling(ServerLevel level, int t) {
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel level) {
         this.setNoGravity(false);
         this.falling(level, this.deathTime);
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }
}
