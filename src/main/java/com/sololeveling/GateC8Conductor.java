package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Conductor of the Night Train: very tall, very punctual, the plate of a station for a face and its name scratched out.
 * Whoever pulls the red cord while he runs has him on the floor for five seconds. (docs/gates/c8-night-train.md)
 */
public final class GateC8Conductor extends GateLord {
   public static final int SHUNT = FIRST, SWEEP = FIRST + 1, PUNCH = FIRST + 2, RUN = FIRST + 3, BRIDGE = FIRST + 4, CURVE = FIRST + 5, BRACE = FIRST + 6;
   public static final int OPEN = GateC8Folk.OPEN;
   /** For his art: the hook is in the floor; he lies full length; the punch has somebody; he runs; he comes in by the north door. */
   public static final int STUCK = 0, FALLEN = 1, HOLDS = 2, RUNS = 3, COMES = 4;
   /** Ticks before he runs, and before a gauge is at z 0. */
   public static final int WINDS = 30;
   private static final int WARN = GateC8Folk.WARN;
   private static final double LANE = 4.4, BEAM = 1.6;

   private final int[] ready = new int[10];
   private final Set<ServerPlayer> struck = new HashSet<>();
   private int openFor, last = SLEEP, strikes, runs, dir = 1;
   private boolean parried;

   public GateC8Conductor(EntityType<? extends GateC8Conductor> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "conductor";
   }

   @Override
   protected int waking() {
      return this.flag(COMES) ? 120 : 50;
   }

   @Override
   protected int turns() {
      return this.phase() == 2 ? 110 : 60;
   }

   @Override
   protected int dying() {
      return 64;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   @Override
   protected boolean kicks() {
      return this.act() != OPEN && this.act() != RUN && this.act() != BRIDGE;
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   private GateC8.Journey journey() {
      GateStage gate = this.gate();
      return gate == null ? null : GateC8.of(gate);
   }

   private boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   private void again(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   private void open(int ticks, int how) {
      this.openFor = ticks;
      this.act(OPEN);
      this.last = OPEN;
      for (int bit = STUCK; bit <= RUNS; bit++) {
         this.flag(bit, bit == how);
      }
   }

   private boolean inSaloon() {
      GateStage gate = this.gate();
      return gate != null && gate.z(this.getZ()) > GateC8Place.SALOON0 && gate.z(this.getZ()) < GateC8Place.SALOON1;
   }

   void comes() {
      this.flag(COMES, true);
   }

   /** Somebody pulled the brake: if he runs, he falls. Else he hooks himself to the frame. */
   void braked() {
      int act = this.act();
      if (act == RUN && this.age >= WINDS - 8) {
         Vec3 way = GateA3Creature.way(this.getYRot());
         this.setDeltaMovement(way.x * 0.5, 0.1, way.z * 0.5);
         this.hasImpulse = true;
         this.open(100, FALLEN);
         this.sound(SoundEvents.ANVIL_LAND, 3.0F, 0.6F);
         this.sound(SoundEvents.CHAIN_FALL, 3.0F, 0.6F);
         this.sound(SoundEvents.WOOL_FALL, 3.0F, 0.5F);
         if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.POOF, this.getX() + way.x * 2, this.getY() + 0.3, this.getZ() + way.z * 2, 40, 1.6, 0.2, 1.6, 0.06);
         }
      } else if (act == REST) {
         this.act(BRACE);
      }
   }

   // ---------------------------------------------------------------- what can touch him

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.act() == OPEN) {
         amount *= 1.25F;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.parried = true;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.ANVIL_PLACE;
   }

   @Override
   protected float getSoundVolume() {
      return 0.5F;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.NOTE_BLOCK_CHIME.value();
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void woken(ServerLevel level) {
      this.again(RUN, 160);
      this.again(PUNCH, 100);
      this.again(BRIDGE, 0);
      this.again(CURVE, 0);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (act != this.last) {
         this.changed(act);
      }
      if (act == WAKE) {
         this.entering();
      }
      if (act == REST) {
         if (this.tickCount % 14 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.sound(SoundEvents.WOOD_STEP, 1.4F, 0.6F);
         }
         if (this.tickCount % 80 == 0) {
            this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.2F, 1.8F);
         }
      }
   }

   /** The one place where a move is let go of, however it ended. */
   private void changed(int act) {
      if (this.last == PUNCH) {
         Holds.drop(this);
      }
      this.last = act;
      if (act != OPEN) {
         for (int bit = STUCK; bit <= RUNS; bit++) {
            this.flag(bit, false);
         }
      }
      if (act != WAKE) {
         if (this.flag(COMES) && this.gate() != null) {
            // from now on this is his place, not the tender behind the shut door
            this.gate().move(this, 0, 0, -8);
         }
         this.flag(COMES, false);
      }
      this.parried = false;
   }

   /** He comes through the tender, stoops under the door, stands up, looks at his watch, then at them. */
   private void entering() {
      GateStage gate = this.gate();
      if (gate == null || !this.flag(COMES)) {
         return;
      }
      if (this.age <= 90) {
         double k = Math.clamp((this.age - 8) / 78.0, 0, 1), z = -25 + 16 * k;
         Vec3 at = gate.world(0, 0, z);
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(at.x, at.y, at.z);
         this.face(at.x, at.z + 5, 40);
         if (this.age % 13 == 0 && k > 0 && k < 1) {
            this.sound(SoundEvents.WOOD_STEP, 3.0F, 0.5F);
            this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.6F);
         }
      }
      if (this.age == 96 || this.age == 104 || this.age == 112) {
         this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 3.0F, 1.7F);
      }
      if (this.age == 118) {
         this.sound(SoundEvents.ANVIL_PLACE, 1.4F, 1.6F);
      }
   }

   // ---------------------------------------------------------------- all change

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      if (this.age == 1) {
         this.clearFloor();
         this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.6F);
         for (ServerPlayer one : this.hunters(5)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.3);
         }
      }
      if (phase == 2) {
         // to the south door, and the hook goes down to the coupling
         Vec3 to = gate.world(0, 0, 18.6);
         if (this.age < 22) {
            Vec3 way = to.subtract(this.position());
            double left = 22 - this.age;
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(this.getX() + way.x / left, to.y, this.getZ() + way.z / left);
            this.face(to.x, to.z + 4, 30);
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.WOOD_STEP, 3.0F, 0.6F);
            }
         } else if (this.age > 34) {
            this.face(to.x, to.z - 20, 12);
         }
         GateC8.of(gate).allChange(this.age);
         if (this.age == this.turns() - 1) {
            this.again(BRIDGE, 60);
            this.again(RUN, 150);
         }
      } else {
         ServerPlayer hunter = this.closest();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 10);
         }
         if (this.age == 10) {
            GateC8.of(gate).whistle(1.0F);
         }
         if (this.age == 36) {
            GateC8.of(gate).breach();
            this.shove(level);
         }
         this.again(CURVE, 160);
      }
   }

   // ---------------------------------------------------------------- what he chooses

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0 && this.choose(hunter, distance)) {
         return;
      }
      this.stalk(hunter, 3.6, 1.0);
   }

   private boolean choose(ServerPlayer hunter, double distance) {
      boolean flat = Math.abs(hunter.getY() - this.getY()) < 3;
      if (this.phase() >= 3 && this.ready(CURVE) && this.inSaloon()) {
         this.again(CURVE, 420);
         this.act(CURVE);
         return true;
      }
      if (this.phase() >= 2 && this.ready(BRIDGE) && this.inSaloon()) {
         this.again(BRIDGE, 420);
         this.act(BRIDGE);
         return true;
      }
      if (this.ready(RUN) && this.inSaloon()) {
         this.again(RUN, this.phase() >= 2 ? 300 : 360);
         this.act(RUN);
         return true;
      }
      if (!flat) {
         return false;
      }
      if (this.ready(PUNCH) && distance < 3.8 && Holds.can(hunter)) {
         this.again(PUNCH, 240);
         this.act(PUNCH);
         return true;
      }
      if (distance < 8.2 && this.hasLineOfSight(hunter)) {
         // never the same more than twice
         boolean shunt = distance > 6.2 || this.strikes < 2 && (this.strikes <= -2 || this.random.nextBoolean());
         this.strikes = shunt ? Math.max(1, this.strikes + 1) : Math.min(-1, this.strikes - 1);
         this.act(shunt ? SHUNT : SWEEP);
         return true;
      }
      return false;
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SHUNT -> this.shunt(level, hunter);
         case SWEEP -> this.sweep(level, hunter);
         case PUNCH -> this.punch(level, hunter);
         case RUN -> this.run(level, hunter);
         case BRIDGE -> this.bridge(level, hunter);
         case CURVE -> {
            if (this.age == 1 && this.journey() != null) {
               this.journey().whistle(0.8F);
               this.dir = this.random.nextBoolean() ? 1 : -1;
            }
            if (this.age < 24 && this.age % 4 == 1) {
               // arrows over the floor, the way it will throw them
               for (int z = -11; z <= 19; z += 6) {
                  GateA3Creature.lane(level, this.gate().world(-3 * this.dir, 0, z), this.dir, 0, 6, 1.2, WARN);
               }
            }
            if (this.age == 24) {
               this.shove(level);
            }
            if (this.age >= 50) {
               this.done(20);
            }
         }
         case BRACE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 2.4F, 0.6F);
            }
            if (this.age >= 26) {
               this.done(6);
            }
         }
         case OPEN -> {
            if (this.age > 6) {
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            }
            if (this.age % 6 == 1) {
               GateC8.stars(level, this);
            }
            if (this.age >= this.openFor) {
               this.done(22);
            }
         }
         default -> this.done(20);
      }
   }

   /** The train leans into a curve: everybody goes to one side, he too. */
   private void shove(ServerLevel level) {
      this.sound(SoundEvents.GRINDSTONE_USE, 5.0F, 0.5F);
      this.sound(SoundEvents.RAVAGER_STEP, 4.0F, 0.5F);
      for (ServerPlayer one : this.hunters(40)) {
         Fight.throwBack(one, one.getX() - this.dir, one.getZ(), 4, 0.22);
      }
      this.setDeltaMovement(this.dir * 0.25, 0, 0);
      this.hasImpulse = true;
   }

   private void shunt(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
      }
      if (this.age < 16 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10);
      }
      Vec3 way = GateA3Creature.way(this.getYRot());
      if (this.age % 4 == 1 && this.age < 20) {
         GateA3Creature.lane(level, this.position(), way.x, way.z, 9, 1.6, WARN);
      }
      if (this.age == 20) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.4F, 0.6F);
         this.sound(SoundEvents.ANVIL_PLACE, 1.6F, 0.8F);
         for (ServerPlayer one : GateA3Creature.inLane(this, this.hunters(12), way, 9.2, 1.9)) {
            if (this.hasLineOfSight(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.2F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.35);
            }
         }
         // he steps after it, never over an edge
         if (!Double.isNaN(GateA3Creature.ground(level, this.getX() + way.x * 3, this.getY(), this.getZ() + way.z * 3, 2))) {
            this.setDeltaMovement(way.x * 0.5, 0, way.z * 0.5);
            this.hasImpulse = true;
         }
         if (this.parried) {
            this.sound(SoundEvents.ANVIL_LAND, 2.0F, 1.3F);
            this.open(44, STUCK);
            return;
         }
      }
      if (this.age >= 42) {
         this.done(20);
      }
   }

   private void sweep(ServerLevel level, ServerPlayer hunter) {
      if ((this.age < 15 || this.age > 19 && this.age < 28) && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.4F, 0.5F);
      }
      if (this.age % 4 == 1 && this.age < 18) {
         // the bow it will describe
         for (int i = -5; i <= 5; i++) {
            Vec3 way = GateA3Creature.way(this.getYRot() + i * 15);
            level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(WARN).toVector3f(), 1.6F), this.getX() + way.x * 6.4, this.getY() + 0.2, this.getZ() + way.z * 6.4, 1, 0, 0, 0, 0);
         }
      }
      if (this.age == 18 || this.age == 31) {
         this.parried = false;
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.5F);
         for (ServerPlayer one : this.hunters(10)) {
            double far = flat(this.getX(), this.getZ(), one);
            // the pole does not reach whoever stands right against him
            if (far > 1.6 && far <= 6.7 && this.off(one) <= 75 && Math.abs(one.getY() - this.getY()) < 2.2 && this.hasLineOfSight(one)
               && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(this.age == 18 ? 0.8F : 0.7F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), this.age == 18 ? 1.6 : 4.5, 0.3);
            }
         }
         if (this.parried) {
            this.open(34, -1);
            return;
         }
      }
      if (this.age >= 51) {
         this.done(18);
      }
   }

   private void punch(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CROSSBOW_LOADING_START.value(), 2.4F, 0.6F);
      }
      if (this.age < 17 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      if (this.age % 4 == 1 && this.age < 20) {
         Vec3 way = GateA3Creature.way(this.getYRot());
         GateA3Creature.lane(level, this.position(), way.x, way.z, 3.8, 1.8, WARN);
      }
      if (this.age == 20) {
         this.sound(SoundEvents.SHEEP_SHEAR, 3.0F, 0.5F);
         for (ServerPlayer one : this.hunters(7)) {
            if (flat(this.getX(), this.getZ(), one) <= 4 && this.off(one) <= 32 && Math.abs(one.getY() - this.getY()) < 2.5 && this.hasLineOfSight(one)) {
               boolean hurt = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.5F));
               if (this.parried) {
                  this.open(40, -1);
                  return;
               }
               if (hurt && Holds.seize(this, one, 34, 2.2, 2.0, p -> {
                  this.flag(HOLDS, false);
                  this.sound(SoundEvents.SHEEP_SHEAR, 3.0F, 0.7F);
                  Wounds.add(p, Wounds.Kind.BLEED, this, 1);
                  Holds.toss(this, p, 7, this.power(0.8F));
               })) {
                  this.flag(HOLDS, true);
               }
               break;
            }
         }
      }
      if (this.flag(HOLDS) && Holds.of(this) == null) {
         // a friend struck the hunter free
         this.flag(HOLDS, false);
         if (this.age < 54) {
            this.open(36, -1);
            return;
         }
      }
      if (this.age >= 70 || this.age >= 46 && !this.flag(HOLDS) && this.age < 54) {
         this.done(22);
      }
   }

   /** How far it is along his way to the end of the saloon. */
   private double left() {
      double z = this.gate().z(this.getZ());
      return this.dir > 0 ? GateC8Place.SALOON1 - 1.9 - z : z - (GateC8Place.SALOON0 + 1.9);
   }

   private void run(ServerLevel level, ServerPlayer hunter) {
      GateStage gate = this.gate();
      if (gate == null || !this.inSaloon()) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.runs = 0;
         this.struck.clear();
         this.dir = hunter != null ? hunter.getZ() >= this.getZ() ? 1 : -1 : gate.z(this.getZ()) > 3 ? -1 : 1;
         if (this.left() < 9) {
            this.dir = -this.dir;
         }
         this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 3.0F, 1.9F);
         this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 3.0F, 1.7F);
      }
      this.face(this.getX(), this.getZ() + this.dir * 5, 26);
      double middle = gate.world(0, 0, 0).x;
      if (this.age < WINDS) {
         if (this.age % 4 == 1) {
            GateA3Creature.lane(level, new Vec3(middle, this.getY(), this.getZ()), 0, this.dir, Math.max(1, this.left() + 1), LANE, WARN);
         }
         // he goes to the middle of the car for it
         this.setDeltaMovement((middle - this.getX()) * 0.12, this.getDeltaMovement().y, 0);
         if (this.age == 12 || this.age == 20 || this.age == 26) {
            this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.7F);
         }
         return;
      }
      if (this.left() <= 0.4 || this.age > WINDS + 60) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         this.flag(RUNS, false);
         if (this.phase() >= 2 && this.runs == 0) {
            // and back again
            this.runs = 1;
            this.struck.clear();
            this.dir = -this.dir;
            this.act(RUN);
            this.age = 1;
            this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 3.0F, 1.9F);
            return;
         }
         this.sound(SoundEvents.WOOD_PLACE, 2.0F, 0.5F);
         this.done(34);
         return;
      }
      this.flag(RUNS, true);
      double speed = Math.min(0.9, 0.45 + (this.age - WINDS) * 0.09);
      this.setDeltaMovement((middle - this.getX()) * 0.2, this.getDeltaMovement().y, this.dir * speed);
      this.hasImpulse = true;
      if (this.age % 5 == 0) {
         this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.6F);
      }
      for (ServerPlayer one : this.hunters(5)) {
         if (!this.struck.contains(one) && Math.abs(one.getX() - this.getX()) < LANE / 2 && Math.abs(one.getZ() - this.getZ()) < 1.7 && Math.abs(one.getY() - this.getY()) < 3) {
            this.struck.add(one);
            if (this.burnt(one, 1.5F)) {
               Fight.throwBack(one, one.getX() - Math.signum(one.getX() - middle + 0.01) * 0.6, one.getZ() - this.dir, 5, 0.4);
            }
         }
      }
   }

   private void bridge(ServerLevel level, ServerPlayer hunter) {
      GateStage gate = this.gate();
      if (gate == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.struck.clear();
         GateC8.of(gate).gauge(BEAM);
         this.sound(SoundEvents.PILLAGER_CELEBRATE, 2.4F, 0.5F);
      }
      if (this.age < 40 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 6);
      }
      if (this.age % 5 == 1 && this.age < 50) {
         // the whole car, at the height it comes
         for (double x = -6; x <= 6; x += 0.75) {
            Vec3 at = gate.world(x, BEAM, GateC8Place.SALOON0 + 1 + this.age % 10);
            level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(WARN).toVector3f(), 1.3F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
         }
      }
      double z = (this.age - GateC8.GAUGE) * GateC8.SPEED;
      if (z > GateC8Place.SALOON0 - 2 && z < GateC8Place.SALOON1 + 2) {
         for (ServerPlayer one : this.hunters(45)) {
            double at = gate.z(one.getZ()), feet = gate.y(one.getY());
            if (!this.struck.contains(one) && at >= z - 0.9 && at < z + 0.9 && feet < BEAM + 0.5 && feet + one.getBbHeight() > BEAM + 0.02) {
               this.struck.add(one);
               if (this.burnt(one, 1.0F)) {
                  Fight.throwBack(one, one.getX(), one.getZ() - 1, 5, 0.3);
                  this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.8F);
               }
            }
         }
      }
      // he stays down for a while after
      if (this.age == GateC8.GAUGE + 16) {
         this.open(28, -1);
      }
   }
}
