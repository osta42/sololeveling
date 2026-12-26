package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What the fog made: it can only be hurt in the light (docs/gates/e1-last-lamp.md, section 2). It hangs outside the rail until its turn and climbs over. */
public abstract class GateE1Foggy extends FloorMob {
   /** It stands in the light: its art shows it in true colours. */
   public static final int LIT = 0;
   static final int CLIMB = 26;
   private int litFor, flinched = -1000;
   private Vec3 hung, ground;

   protected GateE1Foggy(EntityType<? extends GateE1Foggy> type, Level level) {
      super(type, level);
   }

   protected abstract String figure();

   @Override
   public final String shape() {
      return this.flag(LIT) ? this.figure() + "lit" : this.figure();
   }

   public final boolean lit() {
      return this.flag(LIT);
   }

   /** Ticks it has now stood in the light. */
   final int litFor() {
      return this.litFor;
   }

   /** For the light's first touch in a while: true if it was taken aback. */
   protected boolean flinch() {
      return false;
   }

   /** How much more a blow does now. */
   protected float open() {
      return 1.0F;
   }

   /** The gate's own place of it, from the lamp. */
   final double x() {
      return this.stage.x(this.getX());
   }

   final double z() {
      return this.stage.z(this.getZ());
   }

   final double radius() {
      return Math.hypot(this.x(), this.z());
   }

   /** Degrees from south to the east. */
   final double around() {
      return Math.toDegrees(Math.atan2(this.x(), this.z()));
   }

   static float yaw(double x, double z) {
      return (float)-Math.toDegrees(Math.atan2(x, z));
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateE1Lamp lamp = this.stage == null ? null : GateE1Lamp.of(this.stage);
      if (lamp != null) {
         boolean lit = lamp.lit(this);
         if (lit != this.lit()) {
            this.flag(LIT, lit);
         }
         this.litFor = lit ? this.litFor + 1 : 0;
         if (lit && this.litFor == 1 && !this.asleep() && this.act() != WAKE && this.tickCount - this.flinched > 140 && this.flinch()) {
            this.flinched = this.tickCount;
         }
      }
      if (this.act() == WAKE) {
         this.climb();
      }
      if (this.tickCount % 6 == 0 && !this.lit() && !this.asleep()) {
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 1, this.getBbWidth() * 0.4, 0.2, this.getBbWidth() * 0.4, 0.005);
      }
   }

   /** Up out of the fog, over the rail, and down on the stones. */
   private void climb() {
      if (this.hung == null) {
         this.hung = this.position();
         double r = Math.max(1.0, this.radius());
         this.ground = this.landing(this.x() / r, this.z() / r);
         this.noPhysics = true;
      }
      double t = Math.min(1.0, this.age / (double)this.waking()), rise = GateE1Light.smooth(t / 0.55), over = GateE1Light.smooth((t - 0.45) / 0.5);
      double top = this.stage.middle.getY() + this.crest(), y = this.hung.y + (top - this.hung.y) * rise + (this.ground.y - top) * GateE1Light.smooth((t - 0.72) / 0.28);
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(this.hung.x + (this.ground.x - this.hung.x) * over, y, this.hung.z + (this.ground.z - this.hung.z) * over);
      this.fallDistance = 0.0F;
      if (this.age >= this.waking() - 1) {
         this.setPos(this.ground);
         this.landed();
      }
   }

   /** Where it comes to stand, outward from the lamp along (x, z). */
   protected Vec3 landing(double x, double z) {
      return this.stage.world(x * 23.6, 0.0, z * 23.6);
   }

   /** How high it must go to clear the rail. */
   protected double crest() {
      return 1.6;
   }

   protected void landed() {
      this.noPhysics = false;
      this.setNoGravity(false);
   }

   @Override
   protected int waking() {
      return CLIMB;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.PLAYER_SWIM, 0.8F, 0.6F);
      this.sound(SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.7F);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level && source.getEntity() != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (this.asleep()) {
            // only this one: the others wait for their own turn
            this.rouse();
            this.fogged(level, source);
            return false;
         }
         if (!this.lit()) {
            this.fogged(level, source);
            return false;
         }
         amount *= this.open();
      }
      return super.hurt(source, amount);
   }

   /** The blade goes through grey air. */
   private void fogged(ServerLevel level, DamageSource source) {
      if (this.invulnerableTime > 0) {
         return;
      }
      this.invulnerableTime = 8;
      level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 7, 0.3, 0.3, 0.3, 0.03);
      this.sound(SoundEvents.WOOL_HIT, 1.0F, 0.5F);
      if (this.stage != null && source.getEntity() instanceof ServerPlayer hunter) {
         String key = "fog." + hunter.getStringUUID();
         int told = this.stage.memory.getOrDefault(key, 0);
         if (told < 3 && this.stage.age - this.stage.memory.getOrDefault(key + ".at", -200) > 100) {
            this.stage.memory.put(key, told + 1);
            this.stage.memory.put(key + ".at", this.stage.age);
            hunter.displayClientMessage(net.minecraft.network.chat.Component.translatable("gatee1.fog"), true);
         }
      }
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.level() instanceof ServerLevel level) {
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 3, this.getBbWidth() * 0.4, this.getBbHeight() * 0.3, this.getBbWidth() * 0.4, 0.02);
      }
   }
}
