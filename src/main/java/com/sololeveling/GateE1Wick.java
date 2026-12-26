package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Wick, the Lampkeeper (docs/gates/e1-last-lamp.md, section 7): a candle in a coat, who will not let the lamp go out. */
public final class GateE1Wick extends GateLord {
   public static final int POLE = FIRST, TWICE = FIRST + 1, SNUFF = FIRST + 2, GLASS = FIRST + 3, HANG = FIRST + 4, STUN = FIRST + 5, OIL = FIRST + 6;
   public static final int LIT = GateE1Foggy.LIT;
   /** Ticks: the pole's blow and the one back; the bell; the lamp drawn thin and its sweep; how long he hangs on the chain after. */
   public static final int BLOW = 18, BACK = 32, BELL = 24, STUCK = 44, HOOKS = 38, SWEEPS = 44, HANGS = 70, FLASKS = 20;
   private int glassAt = 220, oilAt = 120, tired;
   private double start, sweep = 1.0;
   private float held;
   private boolean quick;
   private Vec3 under;
   private final java.util.Set<java.util.UUID> burnt = new java.util.HashSet<>();

   public GateE1Wick(EntityType<? extends GateE1Wick> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return this.flag(LIT) ? "wicklit" : "wick";
   }

   @Override
   protected double throwing() {
      // the deck is small
      return 4.0;
   }

   private GateE1Lamp lamp() {
      return this.stage == null ? null : GateE1Lamp.of(this.stage);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateE1Lamp lamp = this.lamp();
      if (lamp == null) {
         return;
      }
      // while he holds the chain his own flame flares up and lights him
      boolean lit = this.act() == GLASS || lamp.lit(this);
      if (lit != this.flag(LIT)) {
         this.flag(LIT, lit);
      }
      if (this.act() != GLASS && lamp.drawn() && !this.stage.won) {
         // something tore him from the chain
         lamp.rest(this.stage.x(this.getX()), this.stage.z(this.getZ()), 40);
         this.glassAt = Math.max(this.glassAt, 300);
      }
      this.glassAt--;
      this.oilAt--;
      if (!this.quick && this.getHealth() < this.getMaxHealth() * 0.5F && this.act() != GLASS) {
         this.quick = true;
         lamp.faster(1.35, false);
         this.sound(SoundEvents.GRINDSTONE_USE, 1.6F, 0.6F);
      }
      if (this.tickCount % 30 == 0) {
         this.sound(SoundEvents.CANDLE_AMBIENT, 1.4F, 0.6F);
      }
      if (this.tickCount % 5 == 0) {
         level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 4.9, this.getZ(), 1, 0.05, 0.1, 0.05, 0.01);
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.FIRECHARGE_USE, 1.6F, 0.5F);
   }

   private double lampAngle(double x, double z) {
      return Math.toDegrees(Math.atan2(this.stage.x(x), this.stage.z(z)));
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 3.2, 1.0);
      if (this.gap > 0) {
         return;
      }
      if (this.glassAt <= 0 && this.lamp() != null) {
         this.act(GLASS);
      } else if (this.phase() > 1 && this.oilAt <= 0 && distance > 4.5 && distance < 20.0) {
         this.act(OIL);
      } else if (distance < 4.3) {
         this.act(this.tired >= 2 || this.random.nextFloat() < 0.28F ? SNUFF : this.random.nextInt(3) == 0 ? TWICE : POLE);
      } else if (distance < 7.0 && this.random.nextInt(14) == 0) {
         this.act(SNUFF);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == POLE || this.act() == TWICE) {
         this.act(STUN);
         this.sound(SoundEvents.ANVIL_LAND, 0.7F, 1.6F);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case POLE, TWICE -> {
            if (this.age == 1) {
               this.tired++;
               this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.6F);
               this.sound(SoundEvents.BLAZE_AMBIENT, 1.0F, 0.6F);
            }
            if (this.age < 12 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 11.0F);
            }
            if (this.age == BLOW || act == TWICE && this.age == BACK) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
               this.swing(4.6, 150.0F, this.age == BLOW ? 1.0F : 0.6F);
            }
            if (act == TWICE && this.age > BLOW + 2 && this.age < BACK - 4 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 7.0F);
            }
            // a parry may have ended it
            if (this.act() == act && this.age >= (act == POLE ? 38 : 52)) {
               this.done(16);
            }
         }
         case SNUFF -> this.snuff(level, hunter);
         case GLASS -> this.glass(level);
         case HANG -> {
            if (this.age >= HANGS) {
               this.done(20);
            }
         }
         case OIL -> this.oil(hunter);
         default -> {
            if (this.age >= 24) {
               this.done(10);
            }
         }
      }
   }

   /** The bell comes down where the hunter stood, puts out what burns there, and sticks. */
   private void snuff(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.tired = 0;
         Vec3 to = hunter == null ? this.ahead(3.0) : hunter.position();
         double x = to.x - this.getX(), z = to.z - this.getZ(), d = Math.max(0.1, Math.hypot(x, z)), reach = Math.clamp(d, 1.6, 5.0);
         this.under = new Vec3(this.getX() + x / d * reach, this.getY(), this.getZ() + z / d * reach);
         this.sound(SoundEvents.BELL_RESONATE, 2.0F, 0.8F);
         this.stage.prop("sweep", this.stage.x(this.under.x), this.stage.y(this.under.y), this.stage.z(this.under.z), 0, 1).passing(BELL + 1);
      }
      this.face(this.under.x, this.under.z, this.age < BELL ? 16.0F : 0.0F);
      if (this.age == BELL) {
         Fight.burst(this, this.under.x, this.under.y, this.under.z, GateE1Light.BELL, this.power(1.4F), this.throwing());
         Fx.ring(level, this.under.x, this.under.y + 0.2, this.under.z, GateE1Light.CRIMSON);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, this.under.x, this.under.y + 0.4, this.under.z, 30, 1.2, 0.2, 1.2, 0.03);
         this.sound(SoundEvents.BELL_BLOCK, 3.0F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
         GateE1Lamp lamp = this.lamp();
         if (lamp != null) {
            lamp.snuff(this.stage.x(this.under.x), this.stage.z(this.under.z), GateE1Light.BELL + 0.8);
         }
      }
      if (this.age == BELL + 12 || this.age == BELL + 28) {
         this.sound(SoundEvents.CHAIN_HIT, 1.4F, 0.6F);
      }
      if (this.age >= BELL + STUCK) {
         this.done(18);
      }
   }

   /** He hooks the lamp's chain and draws the light through a sector, round the hunter who is farthest away. */
   private void glass(ServerLevel level) {
      GateE1Lamp lamp = this.lamp();
      if (lamp == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         ServerPlayer far = null;
         for (ServerPlayer one : this.hunters(60.0)) {
            if (far == null || one.distanceToSqr(this) > far.distanceToSqr(this)) {
               far = one;
            }
         }
         double middle = far == null ? this.lampAngle(this.getX(), this.getZ()) : this.lampAngle(far.getX(), far.getZ());
         this.sweep = this.random.nextBoolean() ? 1.0 : -1.0;
         this.start = middle - this.sweep * GateE1Light.GLASS;
         this.held = this.getHealth();
         this.burnt.clear();
         lamp.thin(this.start, HOOKS);
         this.stage.prop("sweep", 0, 0, 0, (float)-middle, 0).passing(HOOKS + SWEEPS);
         this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.5F);
         this.stage.sound(SoundEvents.BEACON_POWER_SELECT, 0, 12, 0, 3.0F, 0.6F);
      }
      Vec3 middle = this.stage.world(0, 4, 0);
      this.face(middle.x, middle.z, 14.0F);
      if (this.held - this.getHealth() >= this.getMaxHealth() * 0.06F) {
         // his hold is broken: the light falls open on him
         this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.9F);
         this.sound(SoundEvents.BLAZE_HURT, 1.6F, 0.6F);
         this.rested(lamp);
         return;
      }
      if (this.age % 10 == 0 && this.age < HOOKS) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 10, 0, 3.0F, 0.6F + this.age * 0.015F);
      }
      if (this.age == HOOKS) {
         lamp.burn(this.start, this.sweep, SWEEPS);
         this.stage.sound(SoundEvents.BEACON_ACTIVATE, 0, 10, 0, 4.0F, 1.6F);
         this.stage.sound(SoundEvents.FIRECHARGE_USE, 0, 6, 0, 4.0F, 0.5F);
      }
      if (this.age > HOOKS) {
         for (ServerPlayer one : this.hunters(60.0)) {
            if (!this.burnt.contains(one.getUUID()) && lamp.burns(one)) {
               this.burnt.add(one.getUUID());
               if (this.burnt(one, 1.3F)) {
                  Wounds.add(one, Wounds.Kind.BURN, this, 1);
                  Fight.throwBack(one, middle.x, middle.z, 3.0, 0.35);
               }
            }
         }
         if (this.age % 4 == 0) {
            this.stage.sound(SoundEvents.BLAZE_BURN, 0, 5, 0, 2.0F, 0.6F);
         }
      }
      if (this.age >= HOOKS + SWEEPS) {
         this.rested(lamp);
      }
   }

   private void rested(GateE1Lamp lamp) {
      lamp.rest(this.stage.x(this.getX()), this.stage.z(this.getZ()), HANGS + 6);
      this.stage.sound(SoundEvents.BEACON_DEACTIVATE, 0, 10, 0, 3.0F, 1.4F);
      this.glassAt = 500;
      this.act(HANG);
   }

   /** Red gate: three flasks in a fan. */
   private void oil(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.BOTTLE_FILL, 1.6F, 0.6F);
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }
      if (this.age == FLASKS && hunter != null) {
         this.sound(SoundEvents.WITCH_THROW, 1.6F, 0.6F);
         Vec3 from = this.position().add(0.0, 3.2, 0.0), way = hunter.position().subtract(this.position());
         for (int i = -1; i <= 1; i++) {
            Vec3 to = this.position().add(way.yRot((float)Math.toRadians(i * 24)));
            Hurled flask = Fight.hurl(this, from, new Vec3(to.x, hunter.getY(), to.z), Blocks.LANTERN.defaultBlockState(), 0.8F, this.power(0.8F), 1.6, Wounds.Kind.BURN);
            flask.landed = at -> {
               GateE1Lamp lamp = this.lamp();
               if (lamp != null && this.isAlive()) {
                  double y = this.stage.y(at.y) > 2.5 ? 4.0 : 0.0;
                  if (Math.hypot(this.stage.x(at.x), this.stage.z(at.z)) < 25.0) {
                     lamp.oil(this.stage.x(at.x), y, this.stage.z(at.z), 120);
                     this.patch(at.x, this.stage.middle.getY() + y, at.z, GateE1Light.OIL, 120, false);
                  }
               }
            };
         }
      }
      if (this.age >= 40) {
         this.oilAt = 220;
         this.done(16);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      // he trims his own wick: the flame turns white, and the lamp turns the other way
      if (this.age == 1) {
         this.sound(SoundEvents.SHEEP_SHEAR, 2.0F, 0.6F);
         GateE1Lamp lamp = this.lamp();
         if (lamp != null) {
            this.quick = true;
            lamp.rest(this.stage.x(this.getX()), this.stage.z(this.getZ()), 40);
         }
      }
      if (this.age == 26) {
         this.sound(SoundEvents.SHEEP_SHEAR, 2.0F, 0.8F);
         this.sound(SoundEvents.FIRECHARGE_USE, 2.4F, 0.6F);
         level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 4.4, this.getZ(), 40, 0.3, 0.6, 0.3, 0.06);
         for (ServerPlayer one : this.hunters(5.0)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
         }
         GateE1Lamp lamp = this.lamp();
         if (lamp != null) {
            lamp.faster(1.35, true);
         }
         this.glassAt = Math.max(this.glassAt, 120);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level && source.getEntity() != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (!this.flag(LIT)) {
            if (this.invulnerableTime <= 0) {
               this.invulnerableTime = 8;
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2.0, this.getZ(), 8, 0.4, 0.6, 0.4, 0.03);
               this.sound(SoundEvents.WOOL_HIT, 1.2F, 0.5F);
            }
            return false;
         }
         if (this.act() == SNUFF && this.age > BELL) {
            amount *= 1.25F;
         }
      }
      return super.hurt(source, amount);
   }
}
