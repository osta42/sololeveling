package com.sololeveling;

import java.util.HashSet;
import java.util.List;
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
 * The Carver. Again and again he turns his back on the hunters and works on a figure. Strike him then, and it is done the sooner;
 * break it early, and he comes for whoever did it; break it late, and he falls on his knees; too late, and it gets up.
 */
public final class GateC2Carver extends GateLord {
   public static final int CHISEL = FIRST, DRIVE = FIRST + 1, SHAVINGS = FIRST + 2, SETTING = FIRST + 3, GRIEF = FIRST + 4, CARVE = FIRST + 5;
   /** On his knees among the pieces; before empty places with hanging arms; a blow of his was turned. */
   public static final int KNEEL = FIRST + 6, EMPTY = FIRST + 7, OPEN = FIRST + 8;
   /** Ticks from one stroke of the mallet to the next, and to the first. */
   public static final int STROKE = 24;
   private static final int RUN = 24, RAN = 38;
   private GateC2Fight.Figure figure, other;
   private ServerPlayer culprit;
   private Vec3 from;
   private double heading;
   private boolean hurried, parried;
   private int empties, walked;
   private long carve = -1, drive, shavings, setting, grows, alone;
   private final Set<ServerPlayer> hit = new HashSet<>();

   public GateC2Carver(EntityType<? extends GateC2Carver> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PINK);
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC2Carver.this.yBodyRot = GateC2Carver.this.getYRot();
            GateC2Carver.this.yHeadRot = GateC2Carver.this.getYRot();
         }
      };
   }

   @Override
   public String shape() {
      return "carver";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateC2Fight house() {
      return GateC2Fight.of(this.stage);
   }

   /** Whose figures he works on: his own in the Workshop, those about the spring, or, while he is loose in the village, any. */
   private int his() {
      if (this.stage instanceof GateStage gate) {
         if (gate.clear == GateRoll.Clear.HOLD) {
            return 1;
         }
         return gate.clear == GateRoll.Clear.HUNT && this.phase() < 2 ? -1 : 0;
      }
      return -1;
   }

   private int strokes() {
      return this.phase() >= 2 ? 3 : 2;
   }

   // ---------------------------------------------------------------- what is done to him, and to them

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         int act = this.act();
         if (act == CARVE || act == KNEEL || act == EMPTY || act == OPEN) {
            amount *= 1.25F;
         }
         if (act == CARVE && !this.hurried && this.level() instanceof ServerLevel level) {
            // he does not turn round: he hastens
            this.hurried = true;
            this.sound(SoundEvents.PILLAGER_HURT, 1.6F, 0.5F);
            if (this.figure != null) {
               Fx.motes(level, this.figure.prop.getX(), this.figure.prop.getY() + 1.6, this.figure.prop.getZ(), 14, 0.4, 0.12, GateC2Fight.WHITE);
            }
         }
      }
      return super.hurt(source, amount);
   }

   /** A hunter has broken a figure. */
   void broken(GateC2Fight.Figure one, ServerPlayer hunter) {
      if (this.act() != CARVE || !(this.level() instanceof ServerLevel level)) {
         return;
      }
      this.clearFloor();
      this.after();
      if ((one == this.figure || one == this.other) && one.stage >= 2) {
         this.begin(KNEEL);
         this.sound(SoundEvents.PILLAGER_DEATH, 2.4F, 0.4F);
         this.stage.sound(SoundEvents.ANVIL_LAND, this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), 0.8F, 0.6F);
         Fx.shards(level, this.getX(), this.getY() + 1, this.getZ(), 30, 1.0, 0.3, GateC2Fight.DUST);
      } else {
         this.culprit = hunter;
         this.begin(GRIEF);
         this.sound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.6F);
      }
   }

   private void after() {
      this.figure = null;
      this.other = null;
      this.carve = this.level().getGameTime() + (this.phase() >= 2 ? 230 : 260);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateC2Fight house = this.house();
      if (house == null || !this.isAlive() || this.act() == SLEEP || this.act() == WAKE || this.act() == TURN) {
         return;
      }
      long now = level.getGameTime();
      if (this.grows == 0) {
         this.grows = now + 500;
         this.alone = now + 120;
      }
      // the floor always has another block for him
      if (now > this.grows && this.act() != EMPTY) {
         this.grows = now + 500;
         if (house.figures().stream().filter(f -> f.far(this) < 34 && (this.his() < 0 || f.place.group == this.his())).count() < 3) {
            house.grows(this, 30, 0, this.his());
         }
      }
      // in a red gate the spare hands do not wait for him
      if (this.phase() >= 3 && now > this.alone && this.act() != CARVE && this.act() != KNEEL) {
         this.alone = now + 120;
         GateC2Fight.Figure near = house.full() ? null : house.best(this, 9, this.his());
         if (near != null) {
            house.works(near);
            this.throwChips(level, near);
            this.stage.after(14, () -> house.advance(near));
         }
      }
   }

   private void throwChips(ServerLevel level, GateC2Fight.Figure to) {
      Vec3 a = this.position().add(0, 5, 0), b = to.prop.position().add(0, 1.5, 0);
      for (double t = 0; t <= 1; t += 0.07) {
         Vec3 p = a.lerp(b, t);
         Fx.motes(level, p.x, p.y, p.z, 1, 0.05, 0.02, GateC2Fight.WHITE);
      }
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void begin(int act) {
      this.parried = false;
      this.hit.clear();
      this.act(act);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      GateC2Fight house = this.house();
      if (this.carve < 0) {
         this.carve = now + 100;
      }
      if (house != null && now > this.carve && !house.full()) {
         GateC2Fight.Figure best = house.best(this, 34, this.his());
         if (best == null) {
            if (this.empties < this.phase()) {
               this.empties = this.phase();
               this.carve = now + 400;
               this.begin(EMPTY);
               return;
            }
            this.carve = now + 100;
         } else {
            // he leaves you standing
            if (best.far(this) < 3.0) {
               this.figure = best;
               this.other = null;
               if (this.phase() >= 2) {
                  for (GateC2Fight.Figure one : house.figures()) {
                     if (one != best && (this.his() < 0 || one.place.group == this.his()) && one.far(this) < 20 && (this.other == null || one.far(this) < this.other.far(this))) {
                        this.other = one;
                     }
                  }
               }
               this.hurried = false;
               this.walked = 0;
               this.getNavigation().stop();
               this.begin(CARVE);
               return;
            }
            if (++this.walked > 160) {
               this.walked = 0;
               this.carve = now + 120;
            }
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(best.prop.getX(), best.prop.getY(), best.prop.getZ(), 1.35);
            }
            return;
         }
      }
      if (this.gap <= 0) {
         if (now > this.setting && distance > 5 && distance < 22) {
            this.setting = now + 260;
            this.begin(SETTING);
            return;
         }
         if (now > this.drive && distance > 4 && distance < 14) {
            this.drive = now + 200;
            this.begin(DRIVE);
            return;
         }
         if (now > this.shavings && distance < 7 && this.random.nextInt(3) == 0) {
            this.shavings = now + 220;
            this.begin(SHAVINGS);
            return;
         }
         if (distance < 4.8) {
            this.begin(CHISEL);
            return;
         }
      }
      this.stalk(hunter, 3.6, 1.0);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case CHISEL -> this.chisel(level, hunter);
         case DRIVE -> this.drive(level, hunter);
         case SHAVINGS -> this.shavings(level, hunter);
         case SETTING -> this.setting(level, hunter);
         case GRIEF -> this.grief(level, hunter);
         case CARVE -> this.carve(level);
         case KNEEL, EMPTY, OPEN -> {
            this.getNavigation().stop();
            if (act == EMPTY && this.age % 24 == 0) {
               this.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 2.0F, 0.7F);
            }
            if (this.age >= (act == KNEEL ? 60 : act == EMPTY ? 100 : 40)) {
               if (act == EMPTY && this.house() != null) {
                  this.house().grows(this, 30, 0, this.his());
               }
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   /** The long chisel round, and the mallet after it. */
   private void chisel(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 12 || this.age > 17 && this.age < 24) {
         this.turn(hunter, 12);
      }
      if (this.age == 6) {
         Vec3 at = this.ahead(1.6);
         Fx.shards(level, at.x, this.getY() + 2.6, at.z, 8, 0.2, 0.16, GateC2Fight.WARN);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 1.4F);
      }
      if (this.age == 12) {
         this.lunge(0.28, 0);
      }
      if (this.age == 15) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
         Vec3 at = this.ahead(2.6);
         Fx.slash(level, at.x, this.getY() + 1.4, at.z, 2, 0.4, GateC2Fight.DUST);
         this.swing(5.0, 150.0F, 1.0F);
      }
      if (this.age == 16 && this.parried) {
         this.begin(OPEN);
         this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.6F);
         return;
      }
      if (this.age == 24) {
         Vec3 at = this.ahead(2.9);
         this.markExactly(at.x, at.y, at.z, 2.3, 13, 1.5F, GateC2Fight.WARN, () -> {
            this.sound(SoundEvents.ANVIL_LAND, 0.9F, 0.7F);
            this.sound(SoundEvents.CALCITE_BREAK, 2.4F, 0.5F);
            Fx.shards(level, at.x, at.y + 0.3, at.z, 34, 0.9, 0.4, GateC2Fight.DUST);
         });
      }
      if (this.age >= 65) {
         this.done(20);
      }
   }

   private double[] lines() {
      return this.phase() >= 2 ? new double[] {-26, 0, 26} : new double[] {0};
   }

   /** He sets the chisel on the floor and drives it: what it opens runs on. */
   private void drive(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 16) {
         this.turn(hunter, 12);
      }
      if (this.age == 16) {
         this.from = this.ahead(0.8);
         this.heading = this.getYRot();
      }
      if (this.age >= 4 && this.age < 28 && this.age % 4 == 0) {
         for (double turn : this.lines()) {
            GateC2Fight.lane(level, this.age < 16 ? this.ahead(0.8) : this.from, (this.age < 16 ? this.getYRot() : this.heading) + turn, 14, 1.0);
         }
      }
      if (this.age == 10) {
         this.sound(SoundEvents.CALCITE_PLACE, 1.6F, 0.6F);
      }
      if (this.age == 28) {
         this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.9F);
         this.sound(SoundEvents.CALCITE_BREAK, 2.4F, 0.5F);
         if (this.stage != null) {
            for (double turn : this.lines()) {
               this.stage.prop("crack", this.stage.x(this.from.x), this.stage.y(this.from.y), this.stage.z(this.from.z), (float)(this.heading + turn), 0).passing(44);
            }
         }
      }
      if (this.age >= 28 && this.age < 36) {
         double t0 = (this.age - 28) * 1.8, t1 = t0 + 2.6;
         for (ServerPlayer one : this.hunters(18)) {
            for (double turn : this.lines()) {
               double a = Math.toRadians(this.heading + turn), dx = -Math.sin(a), dz = Math.cos(a), px = one.getX() - this.from.x, pz = one.getZ() - this.from.z, along = px * dx + pz * dz;
               if (!this.hit.contains(one) && along > t0 - 0.4 && along < Math.min(14.4, t1) && Math.abs(px * dz - pz * dx) < 1.25 && Math.abs(one.getY() - this.from.y) < 1.8) {
                  this.hit.add(one);
                  if (this.burnt(one, 1.1F)) {
                     one.setDeltaMovement(one.getDeltaMovement().x, 0.55, one.getDeltaMovement().z);
                     one.hurtMarked = true;
                  }
               }
            }
         }
      }
      if (this.age >= 66) {
         this.done(20);
      }
   }

   private void shavings(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 16) {
         this.turn(hunter, 10);
      }
      if (this.age >= 4 && this.age < 24 && this.age % 4 == 0) {
         GateC2Fight.cone(level, this.position(), this.getYRot(), 8, 70);
      }
      if (this.age == 6 || this.age == 14) {
         this.sound(SoundEvents.GRINDSTONE_USE, 1.0F, 1.3F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 2.4F, 0.7F);
         for (int i = 0; i < 36; i++) {
            double a = Math.toRadians(this.getYRot() - 35 + 70 * this.random.nextDouble()), r = 1.5 + 6.5 * this.random.nextDouble();
            Fx.shards(level, this.getX() - Math.sin(a) * r, this.getY() + 1.1, this.getZ() + Math.cos(a) * r, 1, 0.2, 0.3, i % 3 == 0 ? GateC2Fight.ROSE : GateC2Fight.DUST);
         }
         for (ServerPlayer one : this.hunters(11)) {
            if (flat(this.getX(), this.getZ(), one) <= 8 && this.off(one) <= 35 && Math.abs(one.getY() - this.getY()) < 3.5 && this.burnt(one, 0.8F)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 2.5, 0.3);
               Wounds.add(one, Wounds.Kind.BLEED, this, 2);
            }
         }
      }
      if (this.age >= 52) {
         this.done(18);
      }
   }

   /** Three rings where they stand; whoever is in one has salt about the feet. */
   private void setting(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 40) {
         this.turn(hunter, 6);
      }
      if (this.age == 1 || this.age == 17 || this.age == 33) {
         List<ServerPlayer> all = this.hunters(26);
         for (ServerPlayer one : all) {
            Vec3 at = one.position();
            this.markExactly(at.x, at.y, at.z, 2.0, 24, 0.7F, GateC2Fight.WARN, () -> {
               level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 1.8F, 0.6F);
               Fx.shards(level, at.x, at.y + 0.2, at.z, 20, 0.8, 0.2, GateC2Fight.DUST);
               for (ServerPlayer in : this.hunters(30)) {
                  if (flat(at.x, at.z, in) <= 2.0 && Math.abs(in.getY() - at.y) < 1.5) {
                     GateC2Creature.heavy(in, 40, 3);
                  }
               }
            });
         }
         this.sound(SoundEvents.CALCITE_HIT, 1.8F, 0.6F);
      }
      if (this.age >= 80) {
         this.done(16);
      }
   }

   /** He runs at whoever broke it, and past. */
   private void grief(ServerLevel level, ServerPlayer hunter) {
      ServerPlayer who = this.culprit != null && this.culprit.isAlive() && !this.culprit.isSpectator() && this.culprit.level() == level ? this.culprit : hunter;
      if (this.age < 17) {
         this.turn(who, 16);
      }
      if (this.age < RUN && this.age % 4 == 1) {
         GateC2Fight.lane(level, this.position(), this.getYRot(), 12, 1.3);
      }
      if (this.age == RUN) {
         this.sound(SoundEvents.RAVAGER_ATTACK, 1.8F, 0.6F);
      }
      if (this.age >= RUN && this.age < RAN) {
         this.lunge(0.86, -0.08);
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.CALCITE_STEP, 2.0F, 0.5F);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 5, 0.5, 0.1, 0.5, 0.02);
         }
         for (ServerPlayer one : this.hunters(5)) {
            if (!this.hit.contains(one) && flat(this.getX(), this.getZ(), one) < 2.1 && this.off(one) < 100 && Math.abs(one.getY() - this.getY()) < 3) {
               this.hit.add(one);
               if (this.burnt(one, 1.3F)) {
                  Fight.throwBack(one, this.getX(), this.getZ(), 4.0, 0.4);
               }
            }
         }
      }
      if (this.age >= RAN + 34) {
         this.culprit = null;
         this.done(12);
      }
   }

   /** His back to you. */
   private void carve(ServerLevel level) {
      GateC2Fight house = this.house();
      if (house == null || this.figure == null || this.figure.place.figure != this.figure) {
         this.after();
         this.done(12);
         return;
      }
      this.face(this.figure.prop.getX(), this.figure.prop.getZ(), 16);
      if (this.age % 20 == 1) {
         house.works(this.figure);
         if (this.other != null && this.other.place.figure == this.other) {
            house.works(this.other);
         }
      }
      if (this.age % STROKE == 0) {
         this.sound(SoundEvents.ANVIL_PLACE, 0.9F, 1.4F);
         GateC2Fight.Figure one = this.figure, two = this.other;
         boolean twice = this.hurried;
         this.hurried = false;
         house.advance(one);
         if (twice && one.place.figure == one) {
            house.advance(one);
         }
         if (two != null && two.place.figure == two) {
            this.throwChips(level, two);
            house.advance(two);
         }
         if (one.place.figure != one || this.age >= STROKE * this.strokes()) {
            this.after();
            this.done(24);
         }
      }
   }

   // ---------------------------------------------------------------- turning, dying

   @Override
   protected int turns() {
      return 60;
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.getNavigation().stop();
      if (this.age == 1) {
         this.after();
         this.clearFloor();
         this.sound(SoundEvents.PILLAGER_AMBIENT, 2.4F, 0.4F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.PISTON_EXTEND, 2.0F, 0.6F);
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.4F, 0.6F);
         Fx.shards(level, this.getX(), this.getY() + 4.5, this.getZ(), 50, 1.4, 0.4, GateC2Fight.DUST);
         for (ServerPlayer one : this.hunters(6)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4.0, 0.35);
         }
      }
      if (this.age == 40) {
         this.carve = level.getGameTime() + 60;
      }
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.5F);
      this.sound(SoundEvents.WOOD_FALL, 2.0F, 0.5F);
   }

   @Override
   protected int dying() {
      return 100;
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.deathTime > 60 && this.deathTime % 4 == 0) {
         Fx.motes(level, this.getX(), this.getY() + 0.6 + 2 * this.random.nextDouble(), this.getZ(), 10, 0.8, 0.08, GateC2Fight.DUST);
         level.sendParticles(ParticleTypes.FALLING_WATER, this.getX(), this.getY() + 2.5, this.getZ(), 8, 0.7, 0.8, 0.7, 0);
      }
      if (this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }
}
