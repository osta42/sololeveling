package com.sololeveling;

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

/** The Night Nurse: asleep in the ward beside the way; and, where the pack's Priest cannot be had, the one who holds the ropes. */
public final class GateB5Nurse extends GateLord {
   public static final int SNUFF = FIRST, ROCK = FIRST + 1, QUILT = FIRST + 2, DRIFT = FIRST + 3, COUNT = FIRST + 4, OPEN = 40;
   /** Ticks she gathers for her leap, and ticks she is in the air. */
   public static final int LIFTS = 20, AIR = 34;
   private boolean parried;
   private int open, last;
   private long quilt, drift, count;
   private Vec3 land = Vec3.ZERO;
   private final java.util.Set<ServerPlayer> hit = new java.util.HashSet<>();

   public GateB5Nurse(EntityType<? extends GateB5Nurse> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   public String shape() {
      return "nurse";
   }

   /** Half as large again where she is the Lord. */
   @Override
   public float scale() {
      return this.getBbHeight() > 4.5F ? 1.5F : 1.0F;
   }

   private boolean leads() {
      return this.stage instanceof GateStage gate && gate.lord() == this;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB5Nurse.this.yBodyRot = GateB5Nurse.this.getYRot();
            GateB5Nurse.this.yHeadRot = GateB5Nurse.this.getYRot();
         }
      };
   }

   @Override
   protected double throwing() {
      return this.scale() > 1 ? 5.0 : 3.5;
   }

   @Override
   protected int dying() {
      return this.scale() > 1 ? 70 : 44;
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

   /** The moon itself has struck her. */
   void dazed() {
      if (this.act() == TURN || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      this.roomHurt(this.getMaxHealth() * 0.025F);
      if (this.isAlive() && this.act() != TURN) {
         this.opened(90);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, this.act() == OPEN && !this.level().isClientSide && !this.leads() ? amount * 1.25F : amount);
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 2.0F, 0.5F);
      this.sound(SoundEvents.CANDLE_EXTINGUISH, 2.0F, 0.6F);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         GateB5Hour hour = GateB5Hour.of(this.stage);
         if (!this.leads() && hour != null && !hour.turn()) {
            this.stalk(hunter, 4, 1.0);
            return;
         }
         long now = level.getGameTime();
         double big = this.scale();
         if (this.leads() && now > this.count && this.stage.group(4).isEmpty()) {
            this.count = now + 520;
            this.act(COUNT);
            return;
         }
         if (distance > 8 * big && now > this.drift && this.onGround()) {
            this.drift = now + 160;
            Vec3 at = GateB5Nursery.down(level, hunter.position(), 6);
            if (GateB5Nursery.ground(level, at)) {
               this.land = at;
               this.act(DRIFT);
               return;
            }
         }
         if (distance > 3 && distance < 11 && now > this.quilt) {
            this.quilt = now + (this.phase() > 1 ? 150 : 210);
            this.act(QUILT);
            return;
         }
         if (distance < 4.2 * big + 0.6) {
            this.last = this.last == SNUFF ? ROCK : SNUFF;
            this.act(this.last);
            return;
         }
      }
      this.stalk(hunter, this.gap > 14 ? 5.5 : 3.0, 1.0);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void glint(ServerLevel level, double up) {
      Vec3 at = this.ahead(1.3 * this.scale());
      Fx.shards(level, at.x, this.getY() + up * this.scale(), at.z, 8, 0.15, 0.15, GateB5Hour.WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.3F, 1.5F);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      double big = this.scale();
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
         case SNUFF -> {
            // the bell comes down over a light
            if (this.age < 14) {
               this.turn(hunter, 12);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BRUSH_GENERIC, 1.6F, 0.5F);
            }
            if (this.age == 14) {
               Vec3 at = this.ahead(2.9 * big);
               this.mark(at.x, this.getY(), at.z, 1.25 * big, 12, 1.4F, GateB5Hour.CORAL, () -> {
                  this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.6F);
                  this.sound(SoundEvents.CANDLE_EXTINGUISH, 2.0F, 0.6F);
                  level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.2, at.z, 14, 0.5, 0.1, 0.5, 0.02);
               });
            }
            if (this.age >= 62) {
               this.done(26);
            }
         }
         case ROCK -> {
            if (this.age < 13 || this.age > 20 && this.age < 29) {
               this.turn(hunter, 12);
            }
            if (this.age == 10 || this.age == 26) {
               this.glint(level, 1.8);
            }
            if (this.age == 16 || this.age == 32) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
               Vec3 at = this.ahead(2 * big);
               Fx.slash(level, at.x, this.getY() + 1.2 * big, at.z, 2, 0.4, GateB5Hour.SILVER);
               this.lunge(0.35, 0);
               this.swing(3.3 * big, 150, this.age == 16 ? 0.8F : 1.0F);
            }
            this.end(62, 24, 40);
         }
         case QUILT -> {
            if (this.age < 16) {
               this.turn(hunter, 12);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.5F);
            }
            if (this.age == 8 || this.age == 13 || this.age == 18) {
               GateB5Hour.lane(level, this.position(), this.getYRot(), 12, 1.9);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.2F, 0.7F);
            }
            if (this.age >= 22 && this.age <= 36) {
               // it slides out along the ground: who is in the air has it pass below them
               double far = quilt(this.age), a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               level.sendParticles(ParticleTypes.CLOUD, this.getX() + dx * far, this.getY() + 0.2, this.getZ() + dz * far, 4, 0.8, 0.05, 0.8, 0.01);
               for (ServerPlayer one : this.hunters(16)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (along > far - 2.4 && along < far + 0.6 && across < 2.0 && one.getY() < this.getY() + 0.7 && one.getY() > this.getY() - 1.5 && this.hit.add(one) && Fight.hurt(one, Fight.area(this), this.power(0.7F))) {
                     GateB5Hour hour = GateB5Hour.of(this.stage);
                     if (hour != null) {
                        hour.heavy(one, 80);
                     }
                  }
               }
            }
            if (this.age >= 64) {
               this.done(26);
            }
         }
         case DRIFT -> {
            if (this.age == 1) {
               if (this.land == Vec3.ZERO) {
                  this.land = this.ahead(6);
               }
               this.sound(SoundEvents.BREEZE_INHALE, 1.6F, 0.6F);
               this.mark(this.land.x, this.land.y, this.land.z, 2.0 * big, LIFTS + AIR, 1.3F, GateB5Hour.CORAL, () -> this.sound(SoundEvents.WOOL_FALL, 3.0F, 0.4F));
            }
            if (this.age < LIFTS + AIR) {
               this.face(this.land.x, this.land.z, 14);
            }
            if (this.age == LIFTS) {
               GateB5Nursery.leap(this, this.land, AIR);
               this.sound(SoundEvents.BREEZE_JUMP, 1.6F, 0.6F);
            }
            if (this.age >= LIFTS + AIR + 34) {
               this.done(24);
            }
         }
         case COUNT -> {
            this.turn(hunter, 5);
            if (this.age == 12 || this.age == 26) {
               this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 3.0F, this.age == 12 ? 0.8F : 1.0F);
            }
            if (this.age == 34 && this.stage instanceof GateStage gate && !gate.won) {
               for (int i = 0; i < 2 && gate.awake() < gate.most(); i++) {
                  Vec3 at = this.ahead(0);
                  double a = Math.toRadians(this.getYRot() + (i == 0 ? 90 : -90)), x = at.x + Math.cos(a) * 3.5, z = at.z + Math.sin(a) * 3.5;
                  if (!GateB5Nursery.ground(level, new Vec3(x, this.getY(), z))) {
                     continue;
                  }
                  GateB5Nursery.Woolgather one = gate.add(4, GateB5.woolgather(), gate.x(x), gate.y(this.getY()), gate.z(z), this.getYRot());
                  if (one != null) {
                     GateStage.worthless(one);
                     one.rouse();
                     level.sendParticles(ParticleTypes.CLOUD, x, this.getY() + 0.6, z, 20, 0.5, 0.4, 0.5, 0.02);
                  }
               }
            }
            if (this.age >= 58) {
               this.done(20);
            }
         }
         default -> this.done(10);
      }
   }

   /** How far the quilt's edge has slid at this tick; its art knows it too. */
   public static double quilt(double t) {
      return 1.5 + 10.5 * Math.clamp((t - 22) / 14.0, 0.0, 1.0);
   }

   private void end(int at, int gap, int open) {
      if (this.parried) {
         this.opened(open);
      } else if (this.age >= at) {
         this.done(gap);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.clearFloor();
         this.setNoGravity(false);
         this.sound(SoundEvents.CANDLE_EXTINGUISH, 3.0F, 0.4F);
      }
      if (this.age == 26) {
         this.sound(SoundEvents.BELL_RESONATE, 4.0F, 0.7F);
         Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), GateB5Hour.SILVER);
         for (ServerPlayer one : this.hunters(6)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.3);
         }
      }
   }
}
