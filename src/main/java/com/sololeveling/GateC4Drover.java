package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The Drover: slow, wide, never in a hurry. He owns the whip and the noose, but not the herd: it goes over him as over anybody, and that
 * is how he is brought down.
 */
public final class GateC4Drover extends GateLord {
   public static final int LASH = FIRST, NOOSE = FIRST + 1, CALL = FIRST + 2, STRIKES = FIRST + 3, RIDE = FIRST + 4, DOWN = FIRST + 5, OPEN = FIRST + 6;
   /** Flags: on the back of one of them; out in the storm, not to be seen; somebody hangs in the loop. */
   public static final int MOUNTED = 3, AWAY = 4, HELD = 5;
   /** Ticks into the Lash: the first sweep, the second, down along a line. */
   public static final int SWEEPS = 16, FALLS = 38;
   /** Ticks into the Noose: it falls, he has hauled them in, he throws them out. */
   public static final int CATCHES = 20, HAULED = 34, THROWS = 58;
   public static final double NOOSED = 9;
   /** Ticks he takes to jump up. */
   public static final int JUMPS = 10;
   private boolean parried;
   private int open, blows;
   private boolean pulled;
   private ServerPlayer caught;
   private long noose, call, strikes, ride;
   // the ride
   private int out = -1, back = -1, wayOut, wayBack, mounts, returns;
   private double offAt;
   private Vec3 from;
   private final Set<ServerPlayer> hit = new HashSet<>();

   public GateC4Drover(EntityType<? extends GateC4Drover> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateC4Drover.this.yBodyRot = GateC4Drover.this.getYRot();
            GateC4Drover.this.yHeadRot = GateC4Drover.this.getYRot();
         }
      };
   }

   @Override
   public String shape() {
      return this.flag(MOUNTED) ? "rider" : "drover";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateC4Fight house() {
      return GateC4Fight.of(this.stage);
   }

   // ---------------------------------------------------------------- what is done to him

   @Override
   protected boolean untouched(DamageSource source) {
      return this.flag(AWAY) || super.untouched(source);
   }

   @Override
   protected boolean canReel() {
      // not in the saddle and not in the air: the ride has its own way of being ended
      return this.act() != RIDE && this.act() != DOWN && super.canReel();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         if (this.act() == DOWN || this.act() == OPEN) {
            amount *= 1.25F;
         }
         boolean done = super.hurt(source, amount);
         if (done && this.caught != null && ++this.blows >= 5) {
            this.letGo();
            this.stands(40, false);
         }
         return done;
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   /** The herd goes over him. */
   void trampled(GateC4Fight.Run run, GateC4Place.Road r) {
      int act = this.act();
      if (act == TURN || act == SLEEP || act == WAKE || act == DOWN || this.flag(AWAY) || !this.isAlive() || act == RIDE && run.his) {
         return;
      }
      if (this.flag(MOUNTED) && this.house().place.roads[this.back >= 0 ? this.back : this.out].row() == r.row()) {
         return;
      }
      double dx = r.row() ? run.way : 0, dz = r.row() ? 0 : run.way;
      this.falls(dx, dz);
      this.roomHurt(this.getMaxHealth() * 0.04F);
      this.sound(SoundEvents.RAVAGER_HURT, 3.0F, 0.5F);
      this.sound(SoundEvents.BELL_BLOCK, 3.0F, 0.5F);
   }

   private void falls(double dx, double dz) {
      this.clearFloor();
      this.letGo();
      this.dismount();
      this.begin(DOWN);
      this.setDeltaMovement(dx * 0.7, 0.3, dz * 0.7);
      this.hasImpulse = true;
      if (this.level() instanceof ServerLevel level) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), this.getX(), this.getY() + 0.3, this.getZ(), 60, 1.4, 0.3, 1.4, 0.2);
         Fx.shards(level, this.getX(), this.getY() + 2, this.getZ(), 40, 0.9, 0.5, GateC4Fight.AMBER);
      }
   }

   /** Somebody has struck a bell. */
   void heard(ServerPlayer hunter) {
      this.prey(hunter);
   }

   private void begin(int act) {
      this.parried = false;
      this.hit.clear();
      this.act(act);
   }

   private void stands(int ticks, boolean pulled) {
      this.open = ticks;
      this.pulled = pulled;
      this.begin(OPEN);
      this.sound(SoundEvents.SHIELD_BLOCK, 1.4F, 0.6F);
   }

   private void letGo() {
      if (this.caught != null) {
         Wounds.free(this.caught);
         this.caught = null;
      }
      this.flag(HELD, false);
   }

   private void dismount() {
      this.flag(MOUNTED, false);
      this.flag(AWAY, false);
      this.noPhysics = false;
      this.setNoGravity(false);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void woken(ServerLevel level) {
      long now = level.getGameTime();
      this.call = now + 150;
      this.noose = now + 90;
      this.strikes = now + 200;
      this.ride = now + 240;
      this.sound(SoundEvents.BELL_BLOCK, 3.0F, 0.5F);
      this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 0.6F);
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.clearFloor();
         this.letGo();
         this.dismount();
         this.ride = level.getGameTime() + 170;
         this.sound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.4F);
      }
      if (this.age == 20) {
         GateC4Fight house = this.house();
         if (house != null) {
            house.bolt(this.getX(), this.getY(), this.getZ());
         }
         this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 4.0F, 0.6F);
         for (ServerPlayer one : this.hunters(8)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.4);
         }
      }
      if (this.age == 40 && phase >= 3) {
         this.whole();
         this.call = level.getGameTime() + 260;
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      GateC4Fight house = this.house();
      if (house != null && this.aside(house)) {
         return;
      }
      if (this.gap <= 0) {
         if (house != null && this.phase() >= 2 && now > this.ride && house.runs.isEmpty() && this.mount(house, hunter)) {
            this.ride = now + 520;
            this.call = Math.max(this.call, now + 200);
            return;
         }
         if (house != null && now > this.call && house.runs.isEmpty()) {
            this.call = now + (this.phase() == 1 ? 320 : 270);
            this.begin(CALL);
            return;
         }
         if (now > this.noose && distance > 3 && distance < NOOSED - 0.5 && this.hasLineOfSight(hunter)) {
            this.noose = now + 210;
            this.begin(NOOSE);
            return;
         }
         if (now > this.strikes && distance < 22) {
            this.strikes = now + 230;
            this.begin(STRIKES);
            return;
         }
         if (distance < 6.6) {
            this.begin(LASH);
            return;
         }
      }
      this.stalk(hunter, 5, 1.0);
   }

   /** He knows where he called them himself. Of the bells he takes no notice until the second phase. */
   private boolean aside(GateC4Fight house) {
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
      if (house.soon(x, z, this.phase() < 2) > 60) {
         return false;
      }
      GateC4Place.Road r = house.place.roads[house.place.on(x, z, 1) < 0 ? house.place.nearest(x, z) : house.place.on(x, z, 1)];
      double s = (r.row() ? z : x) >= r.at() ? GateC4Place.HALF + 2.4 : -GateC4Place.HALF - 2.4;
      Vec3 to = this.stage.world(r.row() ? x : r.at() + s, 0, r.row() ? r.at() + s : z);
      this.getNavigation().stop();
      this.getMoveControl().setWantedPosition(to.x, to.y, to.z, 1.3);
      return true;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case LASH -> this.lash(level, hunter);
         case NOOSE -> this.noose(level, hunter);
         case CALL -> this.call(level, hunter);
         case STRIKES -> this.strikes(level, hunter);
         case RIDE -> this.ride(level);
         case DOWN -> {
            this.getNavigation().stop();
            if (this.age >= 70) {
               this.done(16);
            }
         }
         case OPEN -> {
            this.getNavigation().stop();
            if (this.pulled && this.age <= 9) {
               // the rope has him: five blocks, on his own feet
               Vec3 way = this.ahead(1).subtract(this.position());
               this.setDeltaMovement(way.x * 0.58, this.getDeltaMovement().y, way.z * 0.58);
               this.hasImpulse = true;
            }
            if (this.age >= this.open) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   /** Round, then down. */
   private void lash(ServerLevel level, ServerPlayer hunter) {
      if (this.age < SWEEPS - 4) {
         this.turn(hunter, 9);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.0F, 0.5F);
      }
      if (this.age < SWEEPS && this.age % 4 == 1) {
         GateC4Fight.cone(level, this.position(), this.getYRot(), 7, 150);
      }
      if (this.age == SWEEPS) {
         this.crack();
         this.swing(7, 150.0F, 0.9F);
      }
      if (this.age > SWEEPS + 2 && this.age < FALLS - 6) {
         this.turn(hunter, 7);
      }
      if (this.age >= FALLS - 18 && this.age < FALLS && this.age % 4 == 1) {
         GateC4Fight.lane(level, this.position(), this.getYRot(), 10, 0.9);
      }
      if (this.age == FALLS) {
         this.crack();
         for (ServerPlayer one : this.along(10, 1.1)) {
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.1F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 3, 0.3);
            }
         }
         for (int i = 2; i <= 10; i += 2) {
            Vec3 at = this.ahead(i);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.2, at.z, 10, 0.2, 0.1, 0.2, 0.3);
         }
      }
      if (this.parried) {
         this.stands(38, false);
      } else if (this.age >= FALLS + 26) {
         this.done(22);
      }
   }

   private void crack() {
      this.sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.6F, 1.6F);
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
   }

   /** Hunters on a line before him, the nearest first. */
   private List<ServerPlayer> along(double reach, double half) {
      double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
      return this.hunters(reach + 3).stream().filter(one -> {
         double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), on = px * dx + pz * dz;
         return on > 0 && on < reach && Math.abs(px * -dz + pz * dx) < half + 0.3 && Math.abs(one.getY() - this.getY()) < 3;
      }).sorted(java.util.Comparator.comparingDouble(one -> one.distanceToSqr(this))).toList();
   }

   /** The loop falls over the first in its line; he hauls them in and throws them out onto a road, and the road begins to burn. */
   private void noose(ServerLevel level, ServerPlayer hunter) {
      if (this.age < CATCHES - 5) {
         this.turn(hunter, 10);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 2.4F, 0.5F);
      }
      if (this.age < CATCHES && this.age % 4 == 1) {
         GateC4Fight.lane(level, this.position(), this.getYRot(), NOOSED, 0.9);
      }
      if (this.age == CATCHES) {
         this.sound(SoundEvents.FISHING_BOBBER_THROW, 2.4F, 0.5F);
         List<ServerPlayer> in = this.along(NOOSED, 0.9);
         if (!in.isEmpty() && Fight.hurt(in.get(0), this.damageSources().mobAttack(this), this.power(0.4F)) && !this.parried) {
            this.caught = in.get(0);
            this.blows = 0;
            this.flag(HELD, true);
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 2.4F, 0.5F);
         }
      }
      if (this.parried) {
         this.letGo();
         this.stands(50, true);
         return;
      }
      if (this.caught == null) {
         if (this.age >= CATCHES + 24) {
            this.done(20);
         }
         return;
      }
      if (!this.caught.isAlive() || this.caught.isSpectator() || this.caught.level() != level || this.caught.distanceToSqr(this) > 196) {
         this.letGo();
         this.done(20);
         return;
      }
      if (this.age > CATCHES && this.age < THROWS) {
         Vec3 to = this.ahead(2.4), way = to.subtract(this.caught.position());
         double d = way.horizontalDistance(), k = this.age < HAULED ? 0.3 : 0.5;
         this.caught.setDeltaMovement(way.x * k, d > 1 ? 0.06 : Math.min(0, this.caught.getDeltaMovement().y), way.z * k);
         this.caught.hasImpulse = this.caught.hurtMarked = true;
         this.caught.fallDistance = 0;
      }
      if (this.age == THROWS) {
         ServerPlayer one = this.caught;
         this.letGo();
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.0F, 0.5F);
         GateC4Fight house = this.house();
         if (house != null) {
            double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ());
            int road = house.place.nearest(x, z);
            GateC4Place.Road r = house.place.roads[road];
            Vec3 to = this.stage.world(r.row() ? x : r.at(), 0, r.row() ? r.at() : z);
            if (to.distanceTo(one.position()) < 14) {
               Fight.fling(one, to, 0.7);
            }
            // from the farther end, so that there is time to get up and go
            house.run(road, (r.row() ? x : z - GateC4Place.MID) > 0 ? 1 : -1, 30, true);
         } else {
            Fight.throwBack(one, this.getX(), this.getZ(), 6, 0.4);
         }
      }
      if (this.age >= THROWS + 26) {
         this.done(24);
      }
   }

   /** The whip over his head: the herd comes along the road nearest to a hunter, later along two, in a red gate along all of his. */
   private void call(ServerLevel level, ServerPlayer hunter) {
      if (this.age < 18) {
         this.turn(hunter, 6);
      }
      if (this.age % 5 == 1 && this.age < 20) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8F, 0.6F + this.age * 0.03F);
      }
      if (this.age == 20) {
         this.crack();
         this.sound(SoundEvents.RAID_HORN.value(), 8.0F, 0.6F);
         GateC4Fight house = this.house();
         if (house != null && this.phase() >= 3) {
            this.whole();
         } else if (house != null && hunter != null) {
            double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
            int road = house.place.nearest(x, z);
            house.run(road, this.random.nextBoolean() ? 1 : -1, 46, true);
            if (this.phase() >= 2) {
               int other = -1;
               for (int i = 0; i < house.place.roads.length; i++) {
                  if (i != road && (other < 0 || house.place.roads[i].off(x, z) < house.place.roads[other].off(x, z))) {
                     other = i;
                  }
               }
               house.run(other, this.random.nextBoolean() ? 1 : -1, 62, true);
            }
         }
      }
      if (this.age >= 40) {
         this.done(18);
      }
   }

   /** The three roads of his ground, one after another: all of it burns before the first of them comes. */
   private void whole() {
      GateC4Fight house = this.house();
      if (house != null) {
         int way = this.random.nextBoolean() ? 1 : -1;
         for (int i = 0; i < 3; i++) {
            house.run(i, way, 58 + 16 * i, true);
         }
      }
   }

   private void strikes(ServerLevel level, ServerPlayer hunter) {
      this.turn(hunter, 4);
      GateC4Fight house = this.house();
      if (this.age % 14 == 6 && this.age < 40) {
         this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.5F);
         List<ServerPlayer> all = this.hunters(26);
         ServerPlayer one = all.isEmpty() ? hunter : all.get(this.age / 14 % all.size());
         if (one != null) {
            Vec3 to = house == null ? one.position() : house.going(one, 16);
            double y = this.stage == null ? one.getY() : this.stage.middle.getY();
            this.markExactly(to.x, y, to.z, 2.5, 22, 1.0F, GateC4Fight.WARN, () -> {
               if (house != null) {
                  house.bolt(to.x, y, to.z);
               }
            });
         }
      }
      if (this.age >= 66) {
         this.done(20);
      }
   }

   // ---------------------------------------------------------------- the ride

   private double farOn(GateC4Fight house, int road, int way, double x, double z) {
      return way * (house.place.roads[road].row() ? x : z - GateC4Place.MID) + GateC4Fight.FROM;
   }

   /** He calls them along the road nearest to him, and goes with them. */
   private boolean mount(GateC4Fight house, ServerPlayer hunter) {
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
      int road = house.place.nearest(x, z);
      if (house.place.roads[road].off(x, z) > 9) {
         return false;
      }
      int way = (house.place.roads[road].row() ? x : z - GateC4Place.MID) > 0 ? -1 : 1;
      if (!house.run(road, way, 22, true)) {
         return false;
      }
      this.out = road;
      this.wayOut = way;
      this.back = -1;
      this.returns = 0;
      // the tick at which their first beast is beside him
      this.mounts = 22 + (int)(this.farOn(house, road, way, x, z) / GateC4Fight.SPEED) - 2;
      this.begin(RIDE);
      this.sound(SoundEvents.RAID_HORN.value(), 8.0F, 0.8F);
      return true;
   }

   private void ride(ServerLevel level) {
      GateC4Fight house = this.house();
      if (house == null || this.out < 0) {
         this.dismount();
         this.done(20);
         return;
      }
      if (this.age < this.mounts) {
         this.jump(house);
      } else if (this.back < 0) {
         this.away(house);
      } else if (this.age < this.returns) {
         this.setDeltaMovement(Vec3.ZERO);
      } else {
         this.comes(level, house);
      }
   }

   private void jump(GateC4Fight house) {
      double[] on = house.along(this.out, this.wayOut, (this.mounts - 22) * GateC4Fight.SPEED + 4);
      Vec3 to = this.stage.world(on[0], 0, on[1]);
      this.setYRot(Mth.approachDegrees(this.getYRot(), house.heading(this.out, this.wayOut), 9));
      int left = this.mounts - this.age;
      if (left > JUMPS) {
         return;
      }
      if (this.from == null || left == JUMPS) {
         this.from = this.position();
         this.noPhysics = true;
         this.setNoGravity(true);
         this.sound(SoundEvents.HORSE_JUMP, 2.0F, 0.5F);
      }
      double k = 1 - left / (double)JUMPS;
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(this.from.x + (to.x - this.from.x) * k, to.y + 6 * k * (1 - k) + 1.6 * k, this.from.z + (to.z - this.from.z) * k);
   }

   private void away(GateC4Fight house) {
      if (this.age == this.mounts) {
         this.flag(MOUNTED, true);
         this.from = null;
         this.sound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.6F);
      }
      double far = (this.age - 22) * GateC4Fight.SPEED + 5;
      this.at(house, this.out, this.wayOut, Math.min(far, GateC4Fight.LENGTH - 3));
      if (far < GateC4Fight.LENGTH - 3) {
         return;
      }
      if (!this.flag(AWAY)) {
         this.flag(AWAY, true);
         this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 4.0F, 0.7F);
      }
      if (house.runs.isEmpty()) {
         // back through somebody
         List<ServerPlayer> all = this.stage.hunters();
         ServerPlayer one = all.isEmpty() ? null : all.get(this.random.nextInt(all.size()));
         double x = one == null ? 0 : this.stage.x(one.getX()), z = one == null ? -20 : this.stage.z(one.getZ());
         int road = house.place.nearest(x, z), way = this.random.nextBoolean() ? 1 : -1;
         if (house.run(road, way, 34, true, true)) {
            this.back = road;
            this.wayBack = way;
            this.returns = this.age + 34;
            // off again ten blocks past them, on his own side of the storm
            this.offAt = Math.clamp(this.farOn(house, road, way, x, z) + 12, 40, 84);
            this.at(house, road, way, 0);
         }
      }
   }

   private void at(GateC4Fight house, int road, int way, double far) {
      double[] on = house.along(road, way, far);
      Vec3 to = this.stage.world(on[0], 0, on[1]);
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(to.x, to.y, to.z);
      this.setYRot(house.heading(road, way));
   }

   private void comes(ServerLevel level, GateC4Fight house) {
      double far = (this.age - this.returns) * GateC4Fight.SPEED;
      if (this.age == this.returns) {
         this.flag(AWAY, false);
         this.sound(SoundEvents.RAVAGER_ROAR, 4.0F, 0.7F);
      }
      this.at(house, this.back, this.wayBack, far);
      if (this.age % 3 == 0) {
         this.sound(SoundEvents.HORSE_GALLOP, 2.4F, 0.6F);
         GateC4Place.Road r = house.place.roads[this.back];
         // how wide the loop swings, ahead of him
         for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 6; i++) {
               double[] on = house.along(this.back, this.wayBack, Math.min(GateC4Fight.LENGTH, far + 6 + i * 3));
               Vec3 at = this.stage.world(on[0] + (r.row() ? 0 : s * 5.8), 0.2, on[1] + (r.row() ? s * 5.8 : 0));
               GateC4Fight.dust(level, at.x, at.y, at.z, GateC4Fight.WARN, 1.6F);
            }
         }
      }
      for (ServerPlayer one : this.hunters(9)) {
         double d = Math.hypot(one.getX() - this.getX(), one.getZ() - this.getZ());
         if (d < 6 && d > 2.8 && one.getY() < this.getY() + 5 && this.hit.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.1F))) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.4);
         }
      }
      if (this.parried) {
         // the loop has caught on a blade, and he hangs on the other end
         double a = Math.toRadians(this.getYRot());
         this.falls(-Math.sin(a), Math.cos(a));
         this.sound(SoundEvents.RAVAGER_STUNNED, 3.0F, 0.6F);
         return;
      }
      if (far >= this.offAt) {
         this.dismount();
         this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.5F);
         this.done(30);
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   protected int dying() {
      return 70;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.letGo();
      this.dismount();
      this.setDeltaMovement(Vec3.ZERO);
      this.sound(SoundEvents.BELL_RESONATE, 3.0F, 0.6F);
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.deathTime == 30) {
         this.sound(SoundEvents.WOOL_BREAK, 2.4F, 0.5F);
      }
      if (this.deathTime > 34 && this.deathTime % 3 == 0) {
         // what was under the hat goes up
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2 + (this.deathTime - 34) * 0.12, this.getZ(), 8, 0.5, 0.4, 0.5, 0.02);
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 2 + (this.deathTime - 34) * 0.12, this.getZ(), 4, 0.5, 0.4, 0.5, 0.1);
      }
      if (this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }
}
