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

/**
 * The Drummer: every blow of his falls on the beat, and between two beats he can be answered. Four answers in a row and he has lost it.
 */
public final class GateC6Drummer extends GateLord {
   public static final int DOWNBEAT = FIRST, SWEEPS = FIRST + 1, LEAP = FIRST + 2, STICKS = FIRST + 3, ROLL = FIRST + 4, LOST = FIRST + 5, OPEN = FIRST + 6;
   /** Flags: the first of the four plates behind him that ring; the other three follow it. */
   public static final int PLATE = 3;
   /** Ticks he stands without the beat; ticks he is in the air. */
   public static final int LOSES = 90, FLIES = 16;
   /** Beats the Long Roll has, and how far its gap moves from one to the next. */
   public static final int WALLS = 4;
   public static final double SHIFT = 50, SWEEP = 6;
   private boolean parried;
   private int half = GateC6.HALF[0], open, plates, answeredAt = -9, checked, deaf;
   private long leap, sticks, roll;
   private double gap, side;
   private Vec3 from, to;

   public GateC6Drummer(EntityType<? extends GateC6Drummer> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC6Drummer.this.yBodyRot = GateC6Drummer.this.getYRot();
            GateC6Drummer.this.yHeadRot = GateC6Drummer.this.getYRot();
         }
      };
   }

   @Override
   public String shape() {
      return "drummer";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateC6Fight house() {
      return GateC6Fight.of(this.stage);
   }

   // ---------------------------------------------------------------- the answers

   /** Struck between two beats, a parry, or a ring from the rim: that many plates more. */
   void answered(int plates, boolean sure) {
      GateC6Fight house = this.house();
      int act = this.act();
      if (house == null || !this.isAlive() || act == LOST || act == TURN || act == SLEEP || act == WAKE || this.deaf > 0) {
         return;
      }
      int beat = house.beat();
      if (!sure && beat == this.answeredAt) {
         return;
      }
      this.answeredAt = beat;
      this.plates = Math.min(4, this.plates + plates);
      this.show();
      house.rings(this.position().add(0, 5, 0), this.plates * 2);
      this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.7F + 0.2F * this.plates);
      if (this.plates >= 4) {
         this.loses();
      }
   }

   /** One of the drums on the rim was struck while he was at it. */
   void drowned() {
      if (this.act() == ROLL) {
         this.plates = 4;
         this.show();
         this.loses();
      }
   }

   private void loses() {
      this.clearFloor();
      this.land();
      this.begin(LOST);
      this.sound(SoundEvents.BELL_RESONATE, 4.0F, 0.6F);
      this.sound(SoundEvents.SHIELD_BREAK, 2.0F, 0.5F);
      if (this.level() instanceof ServerLevel level) {
         Fx.shards(level, this.getX(), this.getY() + 3, this.getZ(), 46, 1.2, 0.5, GateC6Fight.GOLD);
      }
   }

   private void show() {
      for (int i = 0; i < 4; i++) {
         this.flag(PLATE + i, i < this.plates);
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateC6Fight house = this.house();
      if (this.deaf > 0) {
         this.deaf--;
      }
      if (house == null || house.phase() != 0 || this.tickCount == this.checked) {
         return;
      }
      this.checked = this.tickCount;
      if (this.plates > 0 && this.act() != LOST && house.beat() - this.answeredAt > 2) {
         this.plates--;
         this.answeredAt = house.beat() - 1;
         this.show();
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      GateC6Fight house = this.house();
      boolean by = !this.level().isClientSide && source.getEntity() instanceof ServerPlayer, answer = by && house != null && house.off();
      if (by) {
         amount *= (this.act() == LOST || this.act() == OPEN ? 1.25F : 1) * (answer ? GateC6.ANSWER : 1);
      }
      boolean done = super.hurt(source, amount);
      if (done && answer && this.isAlive()) {
         this.answered(1, false);
      }
      return done;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   @Override
   protected boolean canReel() {
      return this.act() != LEAP && this.act() != LOST && super.canReel();
   }

   // ---------------------------------------------------------------- the fight

   private void begin(int act) {
      this.half = GateC6.HALF[Math.clamp(this.phase() - 1, 0, GateC6.HALF.length - 1)];
      this.parried = false;
      this.act(act);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      long now = level.getGameTime();
      this.leap = now + 130;
      this.sticks = now + 220;
      this.roll = now + 200;
      this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 4.0F, 0.5F);
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.clearFloor();
         this.land();
         this.plates = 0;
         this.show();
         this.roll = level.getGameTime() + 110;
      }
      if (this.age == 18) {
         // the skin of his chest tears
         this.sound(SoundEvents.SHEEP_SHEAR, 3.0F, 0.5F);
         this.sound(SoundEvents.ITEM_BREAK, 3.0F, 0.5F);
         Vec3 at = this.ahead(1.6);
         Fx.shards(level, at.x, this.getY() + 3.4, at.z, 40, 0.7, 0.5, GateC6Fight.GOLD);
      }
      if (this.age == 26) {
         this.sound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.5F);
         for (ServerPlayer one : this.hunters(8)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
         }
      }
      if (this.age == 40) {
         GateC6Fight house = this.house();
         if (house != null) {
            house.tempo(phase - 1);
         }
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      GateC6Fight house = this.house();
      if (this.gap <= 0 && (house == null || house.lifts())) {
         boolean same = Math.abs(hunter.getY() - this.getY()) < 2;
         if (this.phase() >= 2 && now > this.roll && distance < 16 && same) {
            this.roll = now + 560;
            this.begin(ROLL);
            return;
         }
         if (now > this.leap && (distance > 8 || !same) && house != null) {
            double[] land = this.landing(house, hunter);
            if (land != null) {
               this.leap = now + (same ? 240 : 110);
               this.to = this.stage.world(land[0], land[1], land[2]);
               this.begin(LEAP);
               return;
            }
         }
         if (now > this.sticks && distance < 26 && same) {
            this.sticks = now + 330;
            this.begin(STICKS);
            return;
         }
         if (same && distance < SWEEP + 0.4 && this.random.nextInt(5) < 2) {
            this.begin(SWEEPS);
            return;
         }
         if (same && distance < 8) {
            this.begin(DOWNBEAT);
            return;
         }
      }
      this.stalk(hunter, 5, 1.0);
   }

   /** A place near this hunter where he can come down, or null. */
   private double[] landing(GateC6Fight house, ServerPlayer hunter) {
      double[] at = house.going(hunter, 10);
      int level = GateC6Fight.level(this.stage.y(hunter.getY()));
      for (int i = 0; i < 17; i++) {
         double r = i == 0 ? 0 : i < 9 ? 1.6 : 3, a = i * Math.PI / 4, x = at[0] + Math.cos(a) * r, z = at[1] + Math.sin(a) * r;
         if ((level != GateC6Place.TOP || GateC6Place.far(x, z) < 17.5) && GateC6Place.clear(house.stage, x, level, z, 1, 6)) {
            return new double[] {x, level, z};
         }
      }
      return null;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case DOWNBEAT -> this.downbeat(level, hunter);
         case SWEEPS -> this.sweeps(level, hunter);
         case LEAP -> this.leap(level);
         case STICKS -> this.sticks(level);
         case ROLL -> this.roll(level, hunter);
         case LOST -> {
            this.getNavigation().stop();
            if (this.age % 12 == 0) {
               this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, 0.6F + 0.05F * (this.age % 5));
            }
            if (this.age >= LOSES) {
               this.plates = 0;
               this.show();
               // he listens for nothing until he has the beat again
               this.deaf = 5 * this.half;
               this.done(10);
            }
         }
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(12);
            }
         }
         default -> this.done(10);
      }
   }

   /** What his beaters do to the ground: it is heard, and a ring runs from there. */
   private void beats(ServerLevel level, Vec3 at, float power) {
      this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 4.0F, 0.5F);
      this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.5F);
      level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 24, 1.4, 0.1, 1.4, 0.08);
      GateC6Fight house = this.house();
      if (house != null) {
         double x = this.stage.x(at.x), z = this.stage.z(at.z);
         int on = GateC6Fight.level(this.stage.y(at.y));
         // to the far rim of the skin; on the terraces it is lost sooner
         house.ring(x, z, on, on == GateC6Place.TOP ? GateC6Place.SKIN + GateC6Place.far(x, z) : 20, this.phase() >= 2, false, this, power);
      }
   }

   private void downbeat(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         double far = hunter == null ? 3.6 : Math.clamp(flat(this.getX(), this.getZ(), hunter), 2.6, 5.4);
         this.turn(hunter, 180);
         this.to = this.ahead(far);
         this.markExactly(this.to.x, this.getY(), this.to.z, 3.0, this.half - 1, 1.2F, GateC6Fight.WARN, null);
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.0F, 0.5F);
      }
      if (this.age == this.half) {
         this.beats(level, this.to == null ? this.ahead(3.6) : this.to, 0.8F);
      }
      if (this.age >= this.half + 26) {
         this.done(14);
      }
   }

   /** Two beats, one blow on each; the second from the other side. */
   private void sweeps(ServerLevel level, ServerPlayer hunter) {
      int first = this.half, second = 3 * this.half;
      if (this.age < first - 4 || this.age > first + 6 && this.age < second - 5) {
         this.turn(hunter, 8);
      }
      if (this.age < first && this.age % 4 == 1 || this.age > second - 18 && this.age < second && this.age % 4 == 1) {
         GateC6Fight.cone(level, this.position(), this.getYRot(), SWEEP, 150);
      }
      if (this.age == first || this.age == second) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
         this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3.0F, 0.7F);
         this.swing(SWEEP, 150.0F, 1.0F);
         if (this.parried) {
            this.answered(1, true);
            if (this.act() == SWEEPS) {
               this.open = 34;
               this.begin(OPEN);
               this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.6F);
            }
            return;
         }
      }
      if (this.age >= second + 24) {
         this.done(14);
      }
   }

   private void land() {
      this.noPhysics = false;
      this.setNoGravity(false);
   }

   private void leap(ServerLevel level) {
      int lands = 3 * this.half, up = lands - FLIES;
      if (this.to == null) {
         this.to = this.position();
      }
      this.face(this.to.x, this.to.z, 12);
      if (this.age == this.half) {
         this.markExactly(this.to.x, this.to.y, this.to.z, 3.4, 2 * this.half - 1, 1.3F, GateC6Fight.WARN, null);
         this.sound(SoundEvents.RAVAGER_AMBIENT, 2.0F, 0.5F);
      }
      if (this.age == up) {
         this.from = this.position();
         this.noPhysics = true;
         this.setNoGravity(true);
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.0F, 0.4F);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 20, 1.0, 0.1, 1.0, 0.06);
      }
      if (this.age >= up && this.age < lands && this.from != null) {
         double k = (this.age - up + 1) / (double)FLIES, high = Math.max(4, this.to.y - this.from.y + 4) * 4 * k * (1 - k);
         Vec3 at = new Vec3(this.from.x + (this.to.x - this.from.x) * k, this.from.y + (this.to.y - this.from.y) * k + high, this.from.z + (this.to.z - this.from.z) * k);
         this.setDeltaMovement(at.subtract(this.position()));
         this.hasImpulse = true;
         this.fallDistance = 0;
      }
      if (this.age == lands) {
         this.land();
         this.setDeltaMovement(Vec3.ZERO);
         if (this.from != null) {
            this.teleportTo(this.to.x, this.to.y, this.to.z);
         }
         this.from = null;
         this.beats(level, this.position(), 0.9F);
      }
      if (this.age == lands + this.half && this.phase() >= 3) {
         this.beats(level, this.position(), 0.8F);
      }
      if (this.age >= lands + 30) {
         this.done(14);
      }
   }

   /** Five times, every half beat, under everybody. */
   private void sticks(ServerLevel level) {
      GateC6Fight house = this.house();
      if (this.age % this.half == 1 && this.age < 5 * this.half) {
         for (ServerPlayer one : this.hunters(30)) {
            double[] at = house == null ? null : house.going(one, 9);
            int on = house == null ? 0 : GateC6Fight.level(this.stage.y(one.getY()));
            if (at != null && house.place.stand(at[0], at[1]) != on) {
               continue;
            }
            Vec3 w = at == null ? one.position() : this.stage.world(at[0], on, at[1]);
            this.markExactly(w.x, w.y, w.z, 1.8, this.half - 1, 0.75F, GateC6Fight.WARN, () -> {
               if (this.stage != null) {
                  this.stage.prop("bulge", this.stage.x(w.x), this.stage.y(w.y), this.stage.z(w.z), 0, 0).passing(12);
               }
            });
         }
      }
      if (this.age % this.half == 0 && this.age <= 5 * this.half) {
         this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3.0F, this.age / this.half % 2 == 0 ? 0.7F : 0.6F);
      }
      if (this.age >= 6 * this.half + 6) {
         this.done(16);
      }
   }

   /** Four beats, four walls, and a gap that moves on the same way each time. Then he is out of breath. */
   private void roll(ServerLevel level, ServerPlayer hunter) {
      int n = (this.age - this.half) / (2 * this.half);
      if (this.age == 1) {
         this.side = this.random.nextBoolean() ? SHIFT : -SHIFT;
         this.gap = hunter == null ? 0 : Math.toDegrees(Math.atan2(hunter.getX() - this.getX(), hunter.getZ() - this.getZ())) + this.side * 0.6;
         this.sound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.4F);
      }
      if (this.age < this.half + 6 * this.half && this.age % 4 == 1) {
         // where the next gap will be
         double a = Math.toRadians(this.gap + this.side * (this.age < this.half ? 0 : n + 1));
         if (this.age < this.half || n + 1 < WALLS) {
            for (int side = -1; side <= 1; side++) {
               double q = a + side * Math.toRadians(GateC6.GAP / 2);
               for (double r = 2.4; r < 12; r += 0.9) {
                  if (side != 0 || r > 9) {
                     GateC6Fight.dust(level, this.getX() + Math.sin(q) * r, this.getY() + 0.2, this.getZ() + Math.cos(q) * r, GateC6Fight.WHITE, 1.3F);
                  }
               }
            }
         }
      }
      if (this.age >= this.half && (this.age - this.half) % (2 * this.half) == 0 && n < WALLS) {
         this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 4.0F, 0.5F);
         this.sound(SoundEvents.WARDEN_SONIC_BOOM, 0.5F, 0.6F);
         GateC6Fight house = this.house();
         if (house != null) {
            double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
            house.wall(x, z, this.step(), GateC6Place.SKIN + GateC6Place.far(x, z), this.gap + this.side * n, this, 1.0F);
         }
      }
      if (this.age >= this.half + 6 * this.half + 16) {
         this.open = 60;
         this.begin(OPEN);
      }
   }

   private int step() {
      return this.stage == null ? 0 : GateC6Fight.level(this.stage.y(this.getY()));
   }
}
