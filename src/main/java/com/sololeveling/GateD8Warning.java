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

/** The Standing Warning, where the pack's Cumulonimbus cannot be had: the storm that had to be there, since somebody had warned of it. */
public final class GateD8Warning extends GateLord {
   public static final int FORK = FIRST, GUST = FIRST + 1, HAIL = FIRST + 2, POUR = FIRST + 3, BLACKENS = FIRST + 4, OPEN = 40;
   /** Its downpour: ticks until it is gone, until it comes down. */
   public static final int RISES = 22, FALLS = 48;
   private boolean parried;
   private int open, last;
   private long gust, hail, pour;
   private Vec3 land = Vec3.ZERO;
   private final Set<ServerPlayer> hit = new HashSet<>();

   public GateD8Warning(EntityType<? extends GateD8Warning> type, Level level) {
      super(type, level, BossEvent.BossBarColor.BLUE);
   }

   @Override
   public String shape() {
      return "warning";
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateD8Warning.this.yBodyRot = GateD8Warning.this.getYRot();
            GateD8Warning.this.yHeadRot = GateD8Warning.this.getYRot();
         }
      };
   }

   @Override
   protected double throwing() {
      return 4.0;
   }

   @Override
   public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
      return false;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   private void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.clearFloor();
      this.act(OPEN);
   }

   /** A mast has taken the lightning, and it stood by the mast. */
   void earthed() {
      if (this.act() == WAKE || this.act() == TURN || !this.isAlive()) {
         return;
      }
      this.roomHurt(this.getMaxHealth() * 0.03F);
      if (this.isAlive()) {
         this.opened(96);
      }
   }

   void blackens() {
      if (this.isAlive() && this.act() != OPEN && this.act() != TURN) {
         this.clearFloor();
         this.act(BLACKENS);
      }
   }

   private boolean black() {
      GateD8Storm storm = GateD8Storm.of(this.stage);
      return storm != null && storm.dark();
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 0.6F);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         GateD8Storm storm = GateD8Storm.of(this.stage);
         long now = level.getGameTime();
         if (now > this.pour && distance > 5) {
            this.pour = now + (this.black() ? 240 : 320);
            this.land = hunter.position();
            this.act(POUR);
            return;
         }
         if (distance < 4.6) {
            this.last = this.last == FORK && now > this.gust ? GUST : FORK;
            if (this.last == GUST) {
               this.gust = now + 120;
            }
            this.act(this.last);
            return;
         }
         if (now > this.hail && distance < 16 && (storm == null || storm.turn())) {
            this.hail = now + 150;
            this.act(HAIL);
            return;
         }
         if (now > this.gust && distance < 8) {
            this.gust = now + 130;
            this.act(GUST);
            return;
         }
      }
      this.stalk(hunter, 3.2, 1.0);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.age == 1) {
         this.parried = false;
         this.hit.clear();
      }
      switch (act) {
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(12);
            }
         }
         case FORK -> {
            // the signal mast, both cones on it, from right to left
            if (this.age < 13) {
               this.turn(hunter, 12);
            }
            if (this.age == 13) {
               Vec3 at = this.ahead(1.6);
               Fx.shards(level, at.x, this.getY() + 3, at.z, 10, 0.2, 0.2, GateD8Storm.WHITE);
               this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 1.4F);
            }
            if (this.age == 18) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
               Vec3 at = this.ahead(2.4);
               Fx.slash(level, at.x, this.getY() + 1.3, at.z, 2.4, 0.3, GateD8Storm.SKY);
               this.lunge(0.35, 0);
               this.swing(4.4, 150, 1.0F);
            }
            if (this.parried) {
               this.opened(44);
            } else if (this.age >= 46) {
               this.done(this.black() ? 18 : 26);
            }
         }
         case GUST -> {
            if (this.age < 16) {
               this.turn(hunter, 10);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 2.0F, 0.6F);
            }
            if (this.age == 8 || this.age == 16) {
               GateD8Storm.lane(level, this.position(), this.getYRot(), 9, 0.8, 0.42);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2.0F, 0.6F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (int i = 0; i < 26; i++) {
                  double s = level.random.nextDouble() * 1.0 - 0.5;
                  level.sendParticles(ParticleTypes.CLOUD, this.getX() + dx, this.getY() + 1.2, this.getZ() + dz, 0, dx - dz * s, 0.02, dz + dx * s, 0.7);
               }
               for (ServerPlayer one : this.hunters(10)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (along > -0.5 && along < 9.3 && across < 1.1 + 0.42 * Math.max(0, along) && Math.abs(one.getY() - this.getY()) < 3 && Fight.hurt(one, Fight.area(this), this.power(0.6F))) {
                     Fight.throwBack(one, this.getX(), this.getZ(), 7, 0.35);
                  }
               }
            }
            if (this.age >= 50) {
               this.done(26);
            }
         }
         case HAIL -> {
            this.turn(hunter, 6);
            if ((this.age == 10 || this.age == 20 || this.age == 30 || this.age == 40 && this.black()) && hunter != null) {
               Vec3 at = hunter.position();
               if (this.age > 10) {
                  double a = level.random.nextDouble() * Math.PI * 2;
                  at = at.add(Math.cos(a) * 1.6, 0, Math.sin(a) * 1.6);
               }
               this.hail(level, at);
            }
            if (this.age >= 72) {
               this.done(24);
            }
         }
         case POUR -> {
            if (this.age == 1) {
               if (this.land == Vec3.ZERO) {
                  this.land = this.ahead(6);
               }
               this.sound(SoundEvents.WEATHER_RAIN_ABOVE, 2.0F, 0.7F);
               this.mark(this.land.x, this.land.y, this.land.z, 2.6, FALLS, 1.3F, GateD8Storm.MAGENTA, () -> {
                  this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3.0F, 0.6F);
                  level.sendParticles(ParticleTypes.SPLASH, this.land.x, this.land.y + 0.4, this.land.z, 90, 1.8, 0.3, 1.8, 0.2);
                  level.sendParticles(ParticleTypes.CLOUD, this.land.x, this.land.y + 0.4, this.land.z, 30, 1.6, 0.3, 1.6, 0.08);
               });
            }
            if (this.age == RISES) {
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2, this.getZ(), 40, 0.9, 1.4, 0.9, 0.05);
            }
            if (this.age == RISES + 8) {
               this.teleportTo(this.land.x, this.land.y, this.land.z);
            }
            if (this.age > RISES && this.age < FALLS && this.age % 2 == 0) {
               level.sendParticles(ParticleTypes.FALLING_WATER, this.land.x, this.land.y + 6, this.land.z, 14, 1.4, 1, 1.4, 0);
            }
            if (this.age >= FALLS + 54) {
               this.land = Vec3.ZERO;
               this.done(16);
            }
         }
         case BLACKENS -> {
            this.getNavigation().stop();
            if (this.age == 24) {
               this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 3.0F, 0.8F);
               level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 2.6, this.getZ(), 50, 1, 1, 1, 0.4);
            }
            if (this.age >= 46) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   private void hail(ServerLevel level, Vec3 at) {
      if (this.stage != null) {
         this.stage.prop("hail", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), level.random.nextInt(360), 0).passing(44);
      }
      this.mark(at.x, at.y, at.z, 1.5, 24, 0.7F, GateD8Storm.MAGENTA, () -> {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.8F);
         level.sendParticles(ParticleTypes.ITEM_SNOWBALL, at.x, at.y + 0.3, at.z, 24, 0.7, 0.2, 0.7, 0.1);
      });
   }
}
