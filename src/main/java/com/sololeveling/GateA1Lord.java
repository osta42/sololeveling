package com.sololeveling;

import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Oskarn, the Unrelieved Marshal. He holds a post, and nobody ever told him that he may leave it. First he rides, then he
 * fights on foot, and at the last the whole field charges with him. In a red gate his horse gets up again for that.
 */
public final class GateA1Lord extends GateLord {
   public static final int RIDE = FIRST, SWEEP = FIRST + 1, REAR = FIRST + 2, LINE = FIRST + 3, PLANT = FIRST + 4, TAKE = FIRST + 5, CHARGE = FIRST + 6, BREATH = FIRST + 7,
      SNAG = FIRST + 8, HAUL = FIRST + 9, PULL = FIRST + 10, STUMBLE = FIRST + 11, WHEEL = FIRST + 12, DROP = FIRST + 13, SQUARE = FIRST + 14, VOLLEY = FIRST + 15, FELLED = FIRST + 16;
   /** Bits the art sees: the horse has got up again; the standard is in the ground and not in his hand; its edge burns. */
   public static final int AGAIN = 0, PLANTED = 1, BURNS = 2;
   private final Set<UUID> hit = GateA1Blows.none();
   private boolean turned, sat = true;
   private double x, z, dx, dz, length;
   private GateA1Run.Hedge hedge;
   private GateA1Run.Standard mine;
   private final FloorMob[] called = new FloorMob[2];
   private int last, close, idle, plants, blows, rides, planted, taken, nextWave, squareAt, volley, thrusts;
   private boolean held, back;
   /** The hunt: which point of the round he rides to, how many blows he still has for those he has found, and since when he gets no nearer. */
   private int leg, engage = 3, stuck;
   private double nearest = 1e9;

   public GateA1Lord(EntityType<? extends GateA1Lord> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   // ---------------------------------------------------------------- his two bodies

   public boolean mounted() {
      return this.form() == 1 || this.flag(AGAIN);
   }

   @Override
   public String shape() {
      return this.mounted() ? "marshal_mounted" : "marshal_foot";
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return this.mounted() ? EntityDimensions.scalable(2.8F, 8.0F).withEyeHeight(6.8F) : EntityDimensions.scalable(1.8F, 7.0F).withEyeHeight(6.0F);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.sat != this.mounted()) {
         this.sat = this.mounted();
         this.refreshDimensions();
      }
   }

   private GateA1Run run() {
      return this.stage instanceof GateStage gate ? GateA1Run.of(gate) : null;
   }

   private boolean hunt() {
      return this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HUNT;
   }

   private boolean red() {
      return this.stage instanceof GateStage gate && gate.red;
   }

   private double px() {
      return this.stage == null ? this.getX() : this.stage.x(this.getX());
   }

   private double pz() {
      return this.stage == null ? this.getZ() : this.stage.z(this.getZ());
   }

   @Override
   protected void act(int act) {
      super.act(act);
      this.hit.clear();
      this.turned = false;
      this.held = false;
      this.thrusts = 0;
      if (act >= FIRST && act < WHEEL && act != BREATH && act != SNAG && act != HAUL && act != PULL && act != STUMBLE) {
         this.last = act;
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.turned = true;
   }

   /** The last phase is a fifth quicker. */
   private int rest(int ticks) {
      return this.phase() >= 3 ? ticks * 4 / 5 : ticks;
   }

   // ---------------------------------------------------------------- always

   @Override
   protected void always(ServerLevel level) {
      GateA1Run run = this.run();
      if (this.act() == WAKE) {
         ServerPlayer hunter = this.closest();
         if (hunter != null && this.age > 8) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         if (this.age == 6) {
            this.sound(SoundEvents.SKELETON_HORSE_AMBIENT, 2.0F, 0.5F);
         }
         if (this.age == 30) {
            this.horn(4.0F);
         }
         return;
      }
      if (run == null || !this.isAlive()) {
         return;
      }
      if (this.flag(PLANTED)) {
         this.planted++;
         if (this.mine == null || !this.mine.stands()) {
            boolean cut = this.mine != null && this.mine.cut;
            this.mine = null;
            this.flag(PLANTED, false);
            this.dismiss();
            if (cut && this.act() != TURN) {
               Holds.drop(this);
               this.sound(SoundEvents.RAVAGER_STUNNED, 2.0F, 0.5F);
               this.act(FELLED);
            }
         } else if (this.planted % 60 == 0 && this.planted < 200) {
            this.raise(level);
         }
      }
      if (run.outside(this) && this.act() != TURN) {
         Vec3 mid = run.squareMiddle(), way = mid.subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.18);
         this.setDeltaMovement(way.x, Math.min(0.0, this.getDeltaMovement().y), way.z);
      }
      if (this.flag(BURNS) && this.tickCount % 6 == 0) {
         Vec3 at = this.position().add(0.0, this.mounted() ? 9.0 : 7.0, 0.0);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 3, 1.4, 1.0, 1.4, 0.01);
      }
   }

   private void horn(float volume) {
      this.level().playSound(null, this.getX(), this.getY() + 6.0, this.getZ(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), net.minecraft.sounds.SoundSource.HOSTILE, volume, 0.6F);
   }

   /** One of his own gets up beneath the standard: no more than two at once, and they go with it. */
   private void raise(ServerLevel level) {
      GateA1Run run = this.run();
      for (int i = 0; run != null && this.mine != null && i < this.called.length; i++) {
         if (this.called[i] != null && this.called[i].isAlive()) {
            continue;
         }
         double a = this.random.nextDouble() * Math.PI * 2, x = run.stage.x(this.mine.at.x) + Math.cos(a) * 6.5, z = run.stage.z(this.mine.at.z) + Math.sin(a) * 6.5;
         if (GateA1Field.height(x, z) != 0 || !GateA1Field.walked(x, z)) {
            continue;
         }
         GateA1Soldier.Standfast one = run.add(0, GateA1.standfast(), x, 0, z, (float)Math.toDegrees(a) + 90.0F, false);
         if (one != null) {
            one.weak(0.33);
            this.called[i] = one;
            Fx.shards(level, one.getX(), one.getY() + 0.4, one.getZ(), 20, 0.6, 0.25, 0x7A6A54);
            this.sound(SoundEvents.MUD_BREAK, 1.6F, 0.5F);
         }
         return;
      }
   }

   private void dismiss() {
      for (int i = 0; i < this.called.length; i++) {
         FloorMob one = this.called[i];
         if (one != null && one.isAlive()) {
            Fx.shards((ServerLevel)this.level(), one.getX(), one.getY() + 1.0, one.getZ(), 16, 0.5, 0.2, 0x7A6A54);
            one.discard();
         }
         this.called[i] = null;
      }
   }

   // ---------------------------------------------------------------- what he does next

   /** In the ditch, in the engine or behind boards: where neither the horse nor he can follow. */
   private boolean hidden(ServerPlayer hunter) {
      if (this.stage == null) {
         return false;
      }
      double x = Math.abs(this.stage.x(hunter.getX())), z = this.stage.z(hunter.getZ());
      return Math.abs(hunter.getY() - this.getY()) > 3.0 || x > 43.0 && z > 13.0 && z < 58.0 || z > 58.0;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateA1Run run = this.run();
      if (this.hunt() && this.phase() == 1) {
         if (this.roam(level, hunter, distance)) {
            return;
         }
      }
      if (run != null && this.hidden(hunter)) {
         // nobody is safe there for longer than eight seconds
         if (this.gap <= 0 && this.tickCount > this.volley && distance < 60.0) {
            this.act(VOLLEY);
         } else if (this.phase() == 1) {
            GateA1Blows.stand(this);
            this.face(hunter.getX(), hunter.getZ(), 6.0F);
         } else {
            this.stalk(hunter, 6.0, 1.0);
         }
         return;
      }
      if (this.flag(PLANTED) && this.planted > 160 && this.mine != null) {
         // nobody cut it down: he fetches it himself
         double far = Math.hypot(this.mine.at.x - this.getX(), this.mine.at.z - this.getZ());
         if (far > 2.6 && this.planted < 360) {
            this.walk(this.mine.at.x, this.mine.at.z, 0.2);
         } else {
            this.act(PULL);
         }
         return;
      }
      if (this.phase() == 1) {
         this.mountedFight(run, hunter, distance);
      } else {
         this.footFight(run, hunter, distance);
      }
   }

   private void walk(double x, double z, double speed) {
      if (this.beacon(x, z)) {
         GateA1Blows.stand(this);
         this.face(x, z, 8.0F);
         return;
      }
      GateA1Blows.ride(this, x, z, speed, speed > 0.25 ? 6.0F : 12.0F);
      if (this.mounted() ? this.tickCount % (speed > 0.25 ? 8 : 14) == 0 : this.tickCount % 13 == 0) {
         this.sound(this.mounted() ? SoundEvents.SKELETON_HORSE_GALLOP_WATER : SoundEvents.RAVAGER_STEP, 1.2F, this.mounted() ? 0.5F : 0.7F);
      }
   }

   /** In a hold he keeps five blocks from the beacon: standing by it would put it out. */
   private boolean beacon(double toX, double toZ) {
      if (!(this.stage instanceof GateStage gate) || gate.clear != GateRoll.Clear.HOLD) {
         return false;
      }
      var at = gate.gate.anchor(gate.arrangement);
      double x = this.px() - at.getX(), z = this.pz() - at.getZ(), now = Math.hypot(x, z);
      double a = Math.atan2(gate.z(toZ) - this.pz(), gate.x(toX) - this.px());
      return now < 6.0 && Math.hypot(x + Math.cos(a) * 0.5, z + Math.sin(a) * 0.5) < now;
   }

   private void mountedFight(GateA1Run run, ServerPlayer hunter, double distance) {
      if (this.close > 0) {
         // within a sword's reach, at a walk: most of the fight happens here
         if (distance > 4.4) {
            this.walk(hunter.getX(), hunter.getZ(), 0.17);
         } else {
            GateA1Blows.stand(this);
            this.face(hunter.getX(), hunter.getZ(), 7.0F);
         }
         if (this.gap <= 0 && distance < 6.6) {
            this.close--;
            this.blows++;
            this.act(this.last == SWEEP || this.last != REAR && this.random.nextBoolean() ? REAR : SWEEP);
         } else if (this.gap <= 0 && distance > 24.0) {
            this.close = 0;
         }
         return;
      }
      // out on a curve round them, and back at the gallop
      this.idle++;
      double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.3;
      this.walk(hunter.getX() + Math.cos(a) * 14.0, hunter.getZ() + Math.sin(a) * 14.0, 0.32);
      if (this.gap > 0 || this.idle < 46) {
         return;
      }
      if (distance > 8.0 && distance < 30.0 && this.ride(run, hunter)) {
         this.act(RIDE);
      } else if (this.idle > 130) {
         this.idle = 0;
         this.close = 2;
      }
   }

   /** Whether a Ride Down at them is worth beginning from here. */
   private boolean ride(GateA1Run run, ServerPlayer hunter) {
      if (run == null) {
         return true;
      }
      double x = run.stage.x(hunter.getX()) - this.px(), z = run.stage.z(hunter.getZ()) - this.pz(), l = Math.max(0.1, Math.hypot(x, z));
      if (run.stage.clear == GateRoll.Clear.HOLD && this.rides % 3 != 2) {
         var at = run.stage.gate.anchor(run.stage.arrangement);
         if (GateA1Field.segment(at.getX(), at.getZ(), this.px(), this.pz(), this.px() + x / l * (l + 10), this.pz() + z / l * (l + 10)) < 4.5) {
            return this.idle > 100 && (this.rides = this.rides / 3 * 3 + 2) > 0;
         }
      }
      double free = run.lane(this.px(), this.pz(), x / l, z / l, l + 10);
      return free > l - 1.0 || run.met != null;
   }

   private void footFight(GateA1Run run, ServerPlayer hunter, double distance) {
      boolean third = this.phase() >= 3;
      if (third && run != null) {
         GateA1Run.Field field = GateA1Run.field(this.px(), this.pz());
         if (field == null) {
            // the charge needs a field: he draws back to the nearest, and the fight goes with him
            GateA1Run.Field to = GateA1Run.nearest(this.px(), this.pz());
            Vec3 at = this.stage.world(to.x(), 0, to.z());
            if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(at.x, at.y, at.z, 1.3);
            }
            if (++this.stuck > 200 && this.stage instanceof GateStage gate) {
               this.stuck = 0;
               gate.move(this, to.x(), 0, to.z());
            }
            if (this.gap <= 0 && distance < 7.0) {
               this.act(LINE);
            }
            return;
         }
         this.stuck = 0;
         if (this.gap <= 0 && this.tickCount >= this.nextWave && !run.squared() && !this.flag(PLANTED)) {
            this.act(CHARGE);
            return;
         }
         if (this.gap <= 0 && this.squareAt > 0 && this.tickCount >= this.squareAt && this.tickCount < this.nextWave - 250 && !run.charging()) {
            this.squareAt = 0;
            this.act(SQUARE);
            return;
         }
      }
      double reach = this.flag(PLANTED) ? 4.2 : 6.0;
      if (distance > reach) {
         if (this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 1.5) {
            this.walk(hunter.getX(), hunter.getZ(), third ? 0.22 : 0.185);
         } else if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(hunter, 1.0);
         }
      } else {
         GateA1Blows.stand(this);
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
      }
      if (this.gap > 0) {
         return;
      }
      if (!this.flag(PLANTED)) {
         if (this.plants >= 3 && distance < 9.0) {
            this.plants = 0;
            this.act(PLANT);
            return;
         }
         if (this.tickCount > this.taken && this.last != TAKE) {
            // whoever stands farthest back, if the cloth reaches them
            ServerPlayer far = null;
            for (ServerPlayer p : this.hunters(10.0)) {
               double d = flat(this.getX(), this.getZ(), p);
               if (d >= 4.5 && d <= 9.0 && Holds.can(p) && !this.hidden(p) && (far == null || p.distanceToSqr(this) > far.distanceToSqr(this))) {
                  far = p;
               }
            }
            if (far != null) {
               this.plants++;
               this.prey(far);
               this.act(TAKE);
               return;
            }
         }
      }
      if (distance < (this.flag(PLANTED) ? 5.2 : 8.0)) {
         this.plants++;
         this.act(LINE);
      }
   }

   // ---------------------------------------------------------------- the hunt

   /** He rides the round of the field and turns off it for those he finds. True while he only rides. */
   private boolean roam(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.engage > 0 && distance < 26.0 && !this.hidden(hunter)) {
         if (this.blows >= 3) {
            this.blows = 0;
            this.engage = 0;
            this.close = 0;
            this.horn(3.0F);
            this.nearest = 1e9;
            this.stuck = 0;
            // on to the nearest point of the round
            double best = 1e9;
            for (int i = 0; i < GateA1Field.ROUND.length; i++) {
               double d = Math.hypot(GateA1Field.ROUND[i][0] - this.px(), GateA1Field.ROUND[i][1] - this.pz());
               if (d < best) {
                  best = d;
                  this.leg = i;
               }
            }
            this.squareAt = this.tickCount + 180;
         }
         return false;
      }
      if (this.gap <= 0 && this.hidden(hunter) && distance < 40.0 && this.tickCount > this.volley) {
         this.act(VOLLEY);
         return true;
      }
      if (this.engage == 0 && this.tickCount > this.squareAt) {
         this.engage = 1;
         if (distance < 50.0) {
            // five seconds before he comes: from his side, and through the ground
            this.horn(5.0F);
            for (ServerPlayer p : this.hunters(60.0)) {
               p.playNotifySound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.4F);
            }
         }
      }
      double[] to = GateA1Field.ROUND[this.leg % GateA1Field.ROUND.length];
      double far = Math.hypot(to[0] - this.px(), to[1] - this.pz());
      if (far < 3.5) {
         this.leg = (this.leg + 1) % GateA1Field.ROUND.length;
         this.nearest = 1e9;
         this.stuck = 0;
      } else if (far < this.nearest - 0.5) {
         this.nearest = far;
         this.stuck = 0;
      } else if (++this.stuck > 80 && this.stage instanceof GateStage gate) {
         // something was built or dug in his way
         this.stuck = 0;
         this.nearest = 1e9;
         gate.move(this, to[0], 0, to[1]);
      }
      Vec3 at = this.stage.world(to[0], 0, to[1]);
      this.walk(at.x, at.z, 0.32);
      return true;
   }

   // ---------------------------------------------------------------- his attacks

   private void aim(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
      Vec3 way = this.ahead(1.0).subtract(this.position());
      this.dx = way.x;
      this.dz = way.z;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      GateA1Run run = this.run();
      switch (act) {
         case RIDE -> this.rideDown(level, run, hunter);
         case SWEEP -> {
            GateA1Blows.stand(this);
            if (this.age < 10 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 5.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.WOOL_STEP, 2.0F, 0.5F);
               this.sound(SoundEvents.SKELETON_HORSE_AMBIENT, 1.2F, 0.7F);
            }
            if (this.age % 4 == 1 && this.age < 22) {
               this.fan(level, 7.5, 200.0F, 40.0F);
            }
            if (this.age == 22) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.4F);
               GateA1Blows.sweep(this, 7.5, 200.0F, 40.0F, 1.0F, 7.0, 5.0, null);
               GateA1Blows.cut(this, false, 0.35F, 0.1F, null, e -> e.distanceTo(this) < 7.8 && GateA1Blows.within(this, e, 200.0F, 40.0F));
            }
            if (this.age >= 40) {
               this.done(45);
            }
         }
         case REAR -> {
            GateA1Blows.stand(this);
            if (this.age == 1) {
               this.aim(hunter, 30.0F);
               this.sound(SoundEvents.SKELETON_HORSE_AMBIENT, 2.4F, 0.5F);
               Vec3 at = this.ahead(3.2);
               this.markExactly(at.x, this.getY(), at.z, 4.0, 26, 1.5F, GateA1Blows.STRAW, () -> {
                  this.sound(SoundEvents.MUD_BREAK, 2.4F, 0.4F);
                  this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.4F);
               });
            }
            if (this.age >= 72) {
               this.done(15);
            }
         }
         case LINE -> this.dressTheLine(level, hunter);
         case PLANT -> {
            GateA1Blows.stand(this);
            if (this.age == 1) {
               this.aim(hunter, 40.0F);
               this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.5F);
               Vec3 at = this.ahead(hunter == null ? 3.0 : Math.clamp(flat(this.getX(), this.getZ(), hunter), 2.4, 6.0));
               this.markExactly(at.x, this.getY(), at.z, 4.5, 30, 1.3F, GateA1Blows.STRAW, () -> {
                  this.sound(SoundEvents.MUD_BREAK, 2.4F, 0.4F);
                  this.sound(SoundEvents.WOOD_PLACE, 2.4F, 0.4F);
                  if (run != null && this.isAlive() && this.act() != TURN) {
                     this.mine = run.plant(this, at, false, 9.0, 0, 2000, 4);
                     this.planted = 0;
                     this.flag(PLANTED, true);
                  }
               });
            }
            if (this.age >= 46) {
               this.done(this.rest(60));
            }
         }
         case TAKE -> this.take(level, hunter);
         case CHARGE -> this.charge(level, run);
         case SQUARE -> {
            GateA1Blows.stand(this);
            if (this.age == 1 && run != null) {
               GateA1Run.Field field = GateA1Run.field(this.px(), this.pz());
               Vec3 at = this.ahead(2.0);
               if (field != null) {
                  run.square(field, run.stage.x(at.x), run.stage.z(at.z), this);
               }
               this.horn(3.0F);
            }
            if (this.age >= 40) {
               this.done(10);
            }
         }
         case VOLLEY -> this.volley(run);
         case SNAG -> this.still(90, 30);
         case BREATH -> {
            if (this.age % 30 == 5) {
               this.sound(SoundEvents.BREEZE_IDLE_AIR, 1.6F, 0.5F);
            }
            this.still(this.flag(AGAIN) ? 100 : 80, 20);
         }
         case HAUL -> this.still(45, this.rest(40));
         case STUMBLE -> this.still(30, 20);
         case WHEEL -> {
            // round again at the end of his lane, slowly
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 4.0F);
            }
            GateA1Blows.go(this, this.age < 26 && GateA1Blows.free(this, 2.0, 0.0F) ? 0.1 : 0.0);
            if (this.age >= 40) {
               this.done(10);
            }
         }
         case DROP -> this.still(35, this.rest(30));
         case FELLED -> this.still(70, this.rest(30));
         case PULL -> {
            GateA1Blows.stand(this);
            if (this.age == 1 && this.mine != null) {
               this.face(this.mine.at.x, this.mine.at.z, 180.0F);
               this.sound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.5F);
            }
            if (this.age >= 40) {
               if (this.mine != null) {
                  this.mine.end(false);
                  this.sound(SoundEvents.MUD_BREAK, 2.0F, 0.6F);
               }
               this.done(this.rest(30));
            }
         }
         default -> this.done(20);
      }
   }

   private void still(int ticks, int gap) {
      GateA1Blows.stand(this);
      if (this.age >= ticks) {
         this.done(gap);
      }
   }

   /** The edge of what a sweep will reach. */
   private void fan(ServerLevel level, double reach, float arc, float right) {
      double from = Math.toRadians(this.getYRot() + right - arc / 2), to = Math.toRadians(this.getYRot() + right + arc / 2);
      for (int i = 0; i <= 22; i++) {
         double a = from + (to - from) * i / 22;
         circle(level, this.getX() - Math.sin(a) * reach, this.getY() + 0.2, this.getZ() + Math.cos(a) * reach, 0.01, GateA1Blows.STRAW, 1);
      }
   }

   private void rideDown(ServerLevel level, GateA1Run run, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.SKELETON_HORSE_AMBIENT, 2.0F, 0.6F);
         this.back = false;
      }
      if (this.age == 12 || this.age == 20) {
         this.sound(SoundEvents.MUD_STEP, 2.0F, 0.5F);
      }
      if (this.age <= 24) {
         this.aim(hunter, 7.0F);
         GateA1Blows.go(this, this.age < 16 && GateA1Blows.free(this, -2.0, 0.0F) ? -0.14 : 0.0);
         this.x = this.getX();
         this.z = this.getZ();
         this.length = Math.min(44.0, (hunter == null ? 16.0 : flat(this.x, this.z, hunter)) + 10.0);
         this.hedge = null;
         if (run != null) {
            this.length = run.lane(this.px(), this.pz(), this.dx, this.dz, this.length);
            this.hedge = run.met;
         }
      } else if (this.age < 34) {
         GateA1Blows.stand(this);
      }
      if (this.age < 34) {
         if (this.age % 3 == 1) {
            GateA1Blows.lane(level, this.x, this.getY(), this.z, this.dx, this.dz, this.length, 2.2, this.age > 24 ? 0xFFFFFF : GateA1Blows.STRAW);
         }
         return;
      }
      if (this.age == 34) {
         this.rides++;
         this.sound(SoundEvents.RAVAGER_ROAR, 1.4F, 0.6F);
      }
      GateA1Blows.go(this, 0.95);
      if (this.age % 5 == 0) {
         this.sound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, 2.4F, 0.5F);
      }
      double qx = this.getX() - this.dx * 1.4, qz = this.getZ() - this.dz * 1.4, gone = (this.getX() - this.x) * this.dx + (this.getZ() - this.z) * this.dz;
      GateA1Blows.run(this, qx, qz, this.dx, this.dz, 5.0, 2.2, 1.4F, 8.0, true, Wounds.Kind.DENT, this.hit);
      GateA1Blows.cut(this, false, 0.6F, 0.6F, this.hit, e -> GateA1Blows.in(e, qx, qz, this.dx, this.dz, 5.0, 2.2));
      boolean blocked = this.age > 38 && (this.horizontalCollision || !GateA1Blows.free(this, 0.8, 0.0F));
      if (this.turned) {
         this.after(1);
         this.act(STUMBLE);
      } else if (gone >= this.length - 1.6 && this.hedge != null || blocked && this.hedge != null && gone > this.length - 4.0) {
         run.shatter(this.hedge);
         this.hedge = null;
         this.sound(SoundEvents.SKELETON_HORSE_HURT, 2.4F, 0.5F);
         this.after(1);
         this.act(SNAG);
      } else if (gone >= this.length || blocked || this.age > 34 + this.length / 0.95 + 10) {
         GateA1Blows.stand(this);
         this.after(2);
         this.act(this.flag(AGAIN) ? BREATH : WHEEL);
      }
   }

   /** After a Ride Down: one or two blows close by, and then again. */
   private void after(int least) {
      this.idle = 0;
      this.close = this.phase() == 1 ? least + this.random.nextInt(2) : 0;
      this.blows++;
   }

   private void dressTheLine(ServerLevel level, ServerPlayer hunter) {
      double reach = this.flag(PLANTED) ? 5.0 : this.mounted() ? 9.5 : 8.0;
      int k = this.age <= 16 ? 0 : this.age <= 30 ? 1 : 2, next = 16 + k * 14, since = k == 0 ? this.age : this.age - (next - 14);
      if (this.age > 44) {
         GateA1Blows.stand(this);
         if (this.turned) {
            // the third was turned aside: he drops the point
            this.act(DROP);
         } else if (this.age >= 58) {
            this.done(this.rest(50));
         }
         return;
      }
      if (since <= (k == 0 ? 11 : 9)) {
         // at most 25 degrees between two thrusts
         this.aim(hunter, k == 0 ? 7.0F : 2.8F);
      }
      if (k > 0 && since < 7 && !this.mounted() && GateA1Blows.free(this, 1.2, 0.0F)) {
         GateA1Blows.go(this, 0.14);
      } else {
         GateA1Blows.stand(this);
      }
      if (this.age % 3 == 1) {
         GateA1Blows.lane(level, this.getX(), this.getY(), this.getZ(), this.dx, this.dz, reach, 1.0, GateA1Blows.STRAW);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
      }
      if (this.age == next) {
         this.hit.clear();
         this.turned = false;
         this.thrusts++;
         this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 2.0F, 0.5F);
         GateA1Blows.run(this, this.getX(), this.getZ(), this.dx, this.dz, reach, 1.0, 0.6F, 3.0, false, k == 2 ? Wounds.Kind.BLEED : null, this.hit);
         GateA1Blows.cut(this, false, 0.35F, 0.1F, null, e -> GateA1Blows.in(e, this.getX(), this.getZ(), this.dx, this.dz, reach, 1.0));
      }
   }

   private void take(ServerLevel level, ServerPlayer hunter) {
      GateA1Blows.stand(this);
      if (this.age <= 12) {
         this.aim(hunter, 8.0F);
      }
      if (this.age == 1) {
         this.taken = this.tickCount + 260;
         this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.5F);
      }
      if (this.age < 20) {
         if (this.age % 3 == 1) {
            GateA1Blows.lane(level, this.getX(), this.getY(), this.getZ(), this.dx, this.dz, 9.0, 1.2, GateA1Blows.STRAW);
         }
         return;
      }
      if (this.age == 20) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
         ServerPlayer first = null;
         for (ServerPlayer p : this.hunters(12.0)) {
            if (GateA1Blows.in(p, this.getX(), this.getZ(), this.dx, this.dz, 9.0, 1.2) && Math.abs(p.getY() - this.getY()) < 3.0 && (first == null || p.distanceToSqr(this) < first.distanceToSqr(this))) {
               first = p;
            }
         }
         if (first != null && Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.5F))) {
            Vec3 at = this.ahead(3.4);
            if (Holds.can(first)) {
               // the cloth draws them in; the hold only takes who hangs near enough
               first.teleportTo(at.x, this.getY() + 1.0, at.z);
            }
            this.held = Holds.seize(this, first, 30, 2.6, 3.0, p -> Holds.toss(this, p, 8.0, this.power(0.8F)));
         }
      }
      if (this.held) {
         if (this.age >= 60) {
            this.done(this.rest(40));
         }
      } else if (this.age >= 26) {
         this.act(HAUL);
      }
   }

   /** The whole field charges, and he runs before it. */
   private void charge(ServerLevel level, GateA1Run run) {
      if (run == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         GateA1Run.Field field = GateA1Run.field(this.px(), this.pz());
         if (field == null || run.charging()) {
            this.nextWave = this.tickCount + 60;
            this.done(10);
            return;
         }
         run.charge(field, this);
         this.nextWave = this.tickCount + 440;
         this.squareAt = this.tickCount + 200 + this.random.nextInt(30);
         this.sound(SoundEvents.RAVAGER_ROAR, 2.4F, 0.4F);
      }
      GateA1Run.Wave wave = run.wave();
      if (wave == null || this.age > 260) {
         this.breathe();
         return;
      }
      GateA1Run.Field f = wave.field;
      double front = Math.max(wave.front() + 6.0, (f.alongX() ? f.x() - f.wide() : f.z() - f.deep()) + 3.0), last = (f.alongX() ? f.x() + f.wide() : f.z() + f.deep()) - 4.0;
      double tx = f.alongX() ? Math.min(front, last) : wave.lead, tz = f.alongX() ? wave.lead : Math.min(front, last);
      Vec3 at = run.stage.world(tx, 0, tz);
      double far = Math.hypot(at.x - this.getX(), at.z - this.getZ());
      boolean runs = wave.age >= GateA1Run.THUNDER;
      if (far > 0.5) {
         this.face(at.x, at.z, 24.0F);
         GateA1Blows.go(this, Math.min(far, runs ? 1.0 : 0.85));
      } else {
         GateA1Blows.stand(this);
      }
      if (this.age % 6 == 0) {
         this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
      }
      double wx = f.alongX() ? 1 : 0, wz = f.alongX() ? 0 : 1;
      if (!runs) {
         if (this.age % 4 == 1) {
            Vec3 from = run.stage.world(f.alongX() ? f.x() - f.wide() : wave.lead, 0, f.alongX() ? wave.lead : f.z() - f.deep());
            GateA1Blows.lane(level, from.x, from.y, from.z, wx, wz, (f.alongX() ? f.wide() : f.deep()) * 2 - 4, 1.5, 0xFFFFFF);
         }
         return;
      }
      if (far < 3.0) {
         GateA1Blows.run(this, this.getX() - wx, this.getZ() - wz, wx, wz, 3.4, 1.5, 1.3F, 6.0, true, null, this.hit);
      }
      if (wave.front() + 6.0 >= last && far < 1.5) {
         this.breathe();
      }
   }

   private void breathe() {
      GateA1Blows.stand(this);
      ServerPlayer hunter = this.nearest();
      if (this.flag(AGAIN) && hunter != null && this.ride(this.run(), hunter)) {
         // in a red gate he comes straight back through the field, and only then breathes
         this.act(RIDE);
      } else {
         this.act(BREATH);
      }
   }

   /** He lifts his hand, and the ranks loose at wherever somebody hides: through the roof of the engine, down into the ditch. */
   private void volley(GateA1Run run) {
      GateA1Blows.stand(this);
      if (this.age == 1) {
         this.volley = this.tickCount + 150;
         this.horn(4.0F);
      }
      if (this.age == 10 || this.age == 24 || this.age == 38) {
         this.sound(SoundEvents.ARROW_SHOOT, 3.0F, 0.5F);
         for (ServerPlayer p : this.hunters(70.0)) {
            if (this.hidden(p)) {
               double x = p.getX() + (this.random.nextDouble() - 0.5) * 1.6, z = p.getZ() + (this.random.nextDouble() - 0.5) * 1.6, y = p.getY();
               this.markExactly(x, y, z, 2.2, 24, 0.6F, GateA1Blows.STRAW, () -> {
                  if (run != null) {
                     for (int i = 0; i < 4; i++) {
                        run.stage.prop("arrow", run.stage.x(x) + this.random.nextDouble() * 3 - 1.5, run.stage.y(y) + 0.35, run.stage.z(z) + this.random.nextDouble() * 3 - 1.5, this.random.nextInt(360), -160).passing(60);
                     }
                  }
                  this.level().playSound(null, x, y, z, SoundEvents.ARROW_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.7F);
               });
            }
         }
      }
      if (this.age >= 56) {
         this.done(40);
      }
   }

   // ---------------------------------------------------------------- from one phase to the next

   @Override
   protected int turns() {
      return this.phase() == 2 ? 90 : 100;
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateA1Run run = this.run();
      if (this.age == 1) {
         // whatever he was about is broken off
         this.clearFloor();
         Holds.drop(this);
         this.dismiss();
         this.mine = null;
         this.flag(PLANTED, false);
         this.gap = 0;
         if (run != null) {
            run.clear();
         }
      }
      if (phase == 2) {
         if (this.age == 1) {
            this.sound(SoundEvents.SKELETON_HORSE_AMBIENT, 2.0F, 0.4F);
            if (run != null) {
               run.horse = run.stage.prop("horse", this.px(), this.stage.y(this.getY()), this.pz(), this.getYRot(), 1);
            }
         }
         // he steps down beside it, and stays there a while
         if (this.age >= 24 && this.age < 40) {
            double a = Math.toRadians(this.getYRot() + 90.0F);
            this.setDeltaMovement(-Math.sin(a) * 0.19, Math.min(0.0, this.getDeltaMovement().y), Math.cos(a) * 0.19);
         } else {
            GateA1Blows.stand(this);
         }
         if (this.age == 78) {
            this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.4F);
         }
         return;
      }
      GateA1Blows.stand(this);
      if (this.age == 1) {
         this.sound(SoundEvents.WOOD_PLACE, 2.4F, 0.4F);
      }
      if (this.age == 30 && run != null) {
         run.unit = 1;
         this.horn(6.0F);
      }
      if (this.age == 40 && this.red() && run != null) {
         if (run.horse != null) {
            run.horse.discard();
         }
         run.horse = run.stage.prop("horse", this.px(), this.stage.y(this.getY()), this.pz(), this.getYRot(), 2);
         this.sound(SoundEvents.SKELETON_HORSE_DEATH, 2.4F, 0.4F);
      }
      if (this.age == 60) {
         this.flag(BURNS, true);
         this.sound(SoundEvents.FIRECHARGE_USE, 2.0F, 0.5F);
      }
      if (this.age % 8 == 0 && this.age > 40) {
         for (ServerPlayer p : this.hunters(90.0)) {
            p.playNotifySound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, net.minecraft.sounds.SoundSource.HOSTILE, 0.3F + this.age * 0.008F, 0.45F);
         }
      }
      if (this.age == 90 && this.red()) {
         this.flag(AGAIN, true);
         if (run != null && run.horse != null) {
            run.horse.discard();
            run.horse = null;
         }
      }
      this.nextWave = this.tickCount;
      this.squareAt = 0;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() instanceof ServerPlayer) {
         amount *= this.act() == SNAG ? 1.3F : this.act() == BREATH ? 1.2F : 1.0F;
      }
      return super.hurt(source, amount);
   }

   /** The place plays his death: what is left of him here is gone at once. */
   @Override
   protected int dying() {
      return 1;
   }
}
