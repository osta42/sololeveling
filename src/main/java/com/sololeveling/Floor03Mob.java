package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The hands of floor 3 (docs/floors/03-instrument-works.md, "Monsters"). What they share: belts carry them, a press
 * strikes them, and their iron hide cracks for good under a press or a stagger.
 */
public abstract class Floor03Mob extends FloorMob {
   /** Flags the art reads: the hide is cracked; it is measuring; it guards its post. */
   public static final int CRACKED = 0, MEASURING = 1, SHUT = 2;
   private static final float HIDE = 0.8F;
   private final Set<UUID> struck = new HashSet<>();
   protected double postX, postZ;
   protected float postYaw;

   protected Floor03Mob(EntityType<? extends Floor03Mob> type, Level level) {
      super(type, level);
   }

   void post(double x, double z, float yaw) {
      this.postX = x;
      this.postZ = z;
      this.postYaw = yaw;
   }

   /** The belt it stands nearest to. */
   int belt() {
      double z = this.stage == null ? 0.0 : this.stage.z(this.getZ());
      return z > 10.0 ? 0 : z > -10.0 ? 1 : 2;
   }

   protected Floor03Works works() {
      return this.stage == null ? null : Floor03.works(this.stage);
   }

   @Override
   protected void act(int act) {
      this.struck.clear();
      super.act(act);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      Floor03Works works = this.works();
      if (works != null && !this.asleep()) {
         works.carry(this);
      }
      if (Combat.staggered(this)) {
         this.crack();
      }
   }

   // ---------------------------------------------------------------- the hide

   boolean cracked() {
      return this.flag(CRACKED);
   }

   /** The iron hide breaks, for good: from now on every blow counts in full. */
   void crack() {
      if (this.cracked() || !(this.level() instanceof ServerLevel level)) {
         return;
      }
      this.flag(CRACKED, true);
      this.sound(SoundEvents.ANVIL_BREAK, 0.9F, 1.3F);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState()), this.getX(), this.getY() + this.getBbHeight() * 0.65, this.getZ(), 24, 0.3, 0.3, 0.3, 0.1);
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + this.getBbHeight() * 0.65, this.getZ(), 10, 0.3, 0.3, 0.3, 0.4);
   }

   /** The floor's own twist ({@link Floor03#ownTwist}): a fifth less from every hunter's blow while the hide is whole. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, source.getEntity() != null && !this.cracked() ? amount * HIDE : amount);
   }

   /** How much of its health a press takes. */
   protected abstract float pressShare();

   private void owed() {
      // what the floor kills counts for the hunter who led it there
      if (this.getLastHurtByMob() == null && this.nearest() != null) {
         this.setLastHurtByPlayer(this.nearest());
      }
   }

   /** Caught under a press. */
   void pressed() {
      this.owed();
      this.crack();
      this.stage.hurt(this, this.pressShare());
      if (this.isAlive()) {
         Combat.addPosture(this, Combat.maxPosture(this) * 1.05F, null);
      }
   }

   /** Taken by a hand of the third belt. */
   void caught() {
      this.owed();
      this.stage.hurt(this, 0.1F);
      if (this.isAlive()) {
         Combat.addPosture(this, Combat.maxPosture(this) * 0.6F, null);
      }
   }

   void scorch(ServerPlayer hunter) {
      this.burnt(hunter, 0.25F);
   }

   // ---------------------------------------------------------------- blows

   /** A weapon's blow, once in an attack for each hunter: it can be parried, and it throws them back this many blocks. */
   protected void blow(double reach, double arc, float power, double push) {
      for (ServerPlayer hunter : this.hunters(reach + 5.0)) {
         if (flat(this.getX(), this.getZ(), hunter) > reach + 0.4 || this.off(hunter) > arc / 2.0 || Math.abs(hunter.getY() - this.getY()) > 2.6 || !this.struck.add(hunter.getUUID())) {
            continue;
         }
         boolean guard = Floor03Works.guarding(hunter);
         if (hunter.hurt(this.damageSources().mobAttack(this), this.power(power))) {
            Vec3 away = hunter.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            away = away.lengthSqr() < 0.01 ? this.ahead(1.0).subtract(this.position()) : away.normalize();
            if (push > 0.0) {
               hunter.setDeltaMovement(away.x * push * 0.21, 0.3, away.z * push * 0.21);
               hunter.hurtMarked = true;
            } else {
               hunter.knockback(0.5, -away.x, -away.z);
            }
         } else if (guard) {
            this.parried(hunter);
         }
      }
   }

   protected void parried(ServerPlayer hunter) {
   }

   protected void sparks(ServerLevel level, Vec3 at, int count) {
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, count, 0.2, 0.2, 0.2, 0.3);
   }

   protected double height(ServerPlayer hunter) {
      return hunter.getY() - this.getY();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return null;
   }

   // ================================================================ the Caliper

   /** Measuring dividers that walk. It hardly hurts; it moves you. */
   public static final class Caliper extends Floor03Mob {
      public static final int PRICK = FIRST, SPAN = FIRST + 1;
      private int prickAt, spanAt, measured, side = 1;

      public Caliper(EntityType<? extends Caliper> type, Level level) {
         super(type, level);
         this.side = this.getId() % 2 == 0 ? 1 : -1;
      }

      @Override
      public String shape() {
         return "caliper";
      }

      @Override
      protected int waking() {
         return 16 + this.getId() % 3 * 5;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.SPYGLASS_USE, 1.0F, 1.2F);
      }

      @Override
      protected float pressShare() {
         return 1.2F;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      public void knockback(double strength, double x, double z) {
         // steel, but no weight
         super.knockback(strength * 2.1, x, z);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.measured > 0) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
            if (--this.measured == 0) {
               this.flag(MEASURING, false);
               boolean near = distance < 2.9 && this.tickCount >= this.spanAt;
               if (distance < 5.2 && Math.abs(this.height(hunter)) < 2.5) {
                  this.act(near ? SPAN : PRICK);
               }
            }
            return;
         }
         // the side from which its shove goes towards the nearest belt
         double hx = hunter.getX(), hz = hunter.getZ(), lane = this.stage == null ? 0.0 : this.stage.z(hz);
         double least = 99.0, to = 0.0;
         for (int belt : Floor03Belts.Z) {
            if (Math.abs(belt - lane) < least) {
               least = Math.abs(belt - lane);
               to = Math.signum(belt - lane);
            }
         }
         boolean ready = this.gap <= 0 && (this.tickCount >= this.prickAt || this.tickCount >= this.spanAt);
         double off = ready ? 2.3 : 4.6;
         double x = hx + this.side * (ready ? 0.9 : 2.6), z = hz - to * off;
         double left = Math.hypot(this.getX() - x, this.getZ() - z);
         if (Math.abs(this.height(hunter)) > 2.0) {
            this.stalk(hunter, 2.0, 1.0);
         } else if (left > 1.0 && !(ready && distance < 2.6)) {
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
               if (!this.getNavigation().moveTo(x, hunter.getY(), z, ready ? 1.0 : 0.8)) {
                  this.side = -this.side;
                  this.getNavigation().moveTo(hunter, 1.0);
               }
            }
         } else {
            this.getNavigation().stop();
            this.face(hx, hz, 16.0F);
         }
         if (!ready && this.random.nextInt(60) == 0) {
            this.side = -this.side;
         }
         if (ready && distance < 4.4 && Math.abs(this.height(hunter)) < 2.0) {
            this.measured = 10;
            this.flag(MEASURING, true);
            this.sound(SoundEvents.SPYGLASS_USE, 0.9F, 1.5F);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == PRICK) {
            if (this.age < 11 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            if (this.age == 1 || this.age == 5 || this.age == 9) {
               this.sound(SoundEvents.CHAIN_STEP, 1.0F, 1.2F + this.age * 0.08F);
            }
            if (this.age == 14) {
               this.lunge(0.95, 0.08);
               this.sound(SoundEvents.TRIDENT_THROW.value(), 0.8F, 1.6F);
            }
            if (this.age >= 15 && this.age <= 20) {
               this.blow(2.0, 50.0, 0.7F, 0.0);
            }
            if (this.age >= 32) {
               this.prickAt = this.tickCount + 50;
               this.done(12);
            }
         } else {
            if (this.age < 15 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 5 || this.age == 12) {
               this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 1.0F, this.age == 5 ? 0.8F : 1.1F);
            }
            if (this.age == 18) {
               this.blow(2.8, 120.0, 0.4F, 4.0);
               this.sound(SoundEvents.SHEEP_SHEAR, 1.2F, 0.6F);
               this.sparks(level, this.ahead(1.4).add(0.0, 0.9, 0.0), 8);
            }
            if (this.age >= 36) {
               this.spanAt = this.tickCount + 120;
               this.done(24);
            }
         }
      }

      @Override
      protected void playStepSound(BlockPos pos, BlockState state) {
         this.playSound(SoundEvents.CHAIN_STEP, 0.5F, 1.7F);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.COPPER_GRATE_STEP;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.CHAIN_BREAK;
      }
   }

   // ================================================================ the Journeyman

   /** A works hand. Its hammer can be parried; its rivets fall from above. */
   public static final class Journeyman extends Floor03Mob {
      public static final int HAMMER = FIRST, RIVET = FIRST + 1;
      private static final int FLIES = 18;
      private int hammerAt, rivetAt;

      public Journeyman(EntityType<? extends Journeyman> type, Level level) {
         super(type, level);
         this.rivetAt = 30;
      }

      @Override
      public String shape() {
         return "journeyman";
      }

      @Override
      protected int waking() {
         return 30 + this.getId() % 3 * 6;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.ANVIL_LAND, 0.7F, 1.4F);
      }

      @Override
      protected float pressShare() {
         return 0.8F;
      }

      @Override
      protected int dying() {
         return 45;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         double up = this.height(hunter);
         boolean far = distance > 8.0 || Math.abs(up) > 3.0 && distance > 3.0;
         Floor03Works works = this.works();
         if (far && distance < 24.0 && this.tickCount >= this.rivetAt && this.gap <= 0 && (works == null || works.mayThrow(hunter))) {
            this.act(RIVET);
            return;
         }
         if (up > 3.0 && distance < 20.0) {
            // someone above: it stays where it can throw
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
            return;
         }
         this.stalk(hunter, 2.6, 1.0);
         if (distance < 3.1 && Math.abs(up) < 2.5 && this.gap <= 0 && this.tickCount >= this.hammerAt) {
            this.act(HAMMER);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == HAMMER) {
            if (this.age < 12 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 10.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.FLINTANDSTEEL_USE, 1.0F, 0.6F);
            }
            if (this.age == 12) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
            }
            if (this.age == 16) {
               this.blow(3.2, 100.0, 1.2F, 0.0);
               Vec3 at = this.ahead(2.2);
               this.sound(SoundEvents.ANVIL_LAND, 0.8F, 1.0F);
               this.sparks(level, at.add(0.0, 0.3, 0.0), 14);
            }
            if (this.age >= 34) {
               this.hammerAt = this.tickCount + 24;
               this.done(10);
            }
            return;
         }
         if (this.age < 24 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         if (this.age == 1 || this.age == 12) {
            this.sound(SoundEvents.FIRECHARGE_USE, 0.6F, 0.6F + this.age * 0.02F);
         }
         if (this.age > 4 && this.age < 26 && this.age % 3 == 0) {
            Vec3 at = this.ahead(1.0);
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 1.4, at.z, 1, 0.05, 0.05, 0.05, 0.01);
         }
         if (this.age == 26 && hunter != null && this.works() != null) {
            this.toss(level, hunter);
         }
         if (this.age >= 42) {
            this.rivetAt = this.tickCount + 90;
            this.done(14);
         }
      }

      private void toss(ServerLevel level, ServerPlayer hunter) {
         // the ground under them, if they are in the air
         double y = hunter.getY();
         BlockPos.MutableBlockPos under = new BlockPos.MutableBlockPos(hunter.getBlockX(), Mth.floor(y - 0.05), hunter.getBlockZ());
         for (int i = 0; i < 6 && !hunter.onGround(); i++) {
            var body = level.getBlockState(under).getCollisionShape(level, under);
            if (!body.isEmpty()) {
               y = under.getY() + body.max(net.minecraft.core.Direction.Axis.Y);
               break;
            }
            under.move(0, -1, 0);
         }
         Vec3 at = new Vec3(hunter.getX(), y, hunter.getZ());
         Floor03Works works = this.works();
         FloorProp drawn = works.rivet(this.ahead(0.8).add(0.0, 1.5, 0.0), at, FLIES, hunter);
         this.sound(SoundEvents.BLAZE_SHOOT, 1.0F, 0.6F);
         this.mark(at.x, at.y, at.z, 1.6, FLIES, 0.9F, 0xFF6A30, () -> {
            this.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.6F);
            works.landed(this, at, drawn);
         });
      }

      @Override
      protected void playStepSound(BlockPos pos, BlockState state) {
         this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.5F, 1.2F);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.IRON_GOLEM_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.FIRE_EXTINGUISH;
      }
   }

   // ================================================================ the Walking Press

   /** A press that has left the line. From the front it is thick; under a real press, or with its ram stuck, it is soft. */
   public static final class WalkingPress extends Floor03Mob {
      public static final int STAMP = FIRST, SHUNT = FIRST + 1;
      /** Ticks into a stamp: the blow, and when the ram is free again. */
      public static final int LANDS = 28, FREE = 62;
      private int stampAt, shuntAt, away;
      /** The belt it is crossing, or -1; where it goes over, and to which side. */
      private int over = -1, onto;
      private double through;
      private int crossing;

      public WalkingPress(EntityType<? extends WalkingPress> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "walkingpress";
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.FIRE_EXTINGUISH, 1.4F, 1.6F);
         this.sound(SoundEvents.PISTON_EXTEND, 1.4F, 0.5F);
      }

      @Override
      protected float pressShare() {
         return 0.32F;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      public boolean isPushable() {
         return false;
      }

      private boolean stuck() {
         return this.act() == STAMP && this.age >= LANDS && this.age < FREE;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (source.getEntity() != null && !this.level().isClientSide) {
            if (this.stuck()) {
               amount *= 1.5F;
            } else if (this.flag(SHUT)) {
               amount *= 0.75F;
            } else if (!this.cracked()) {
               Vec3 from = source.getEntity().position().subtract(this.position());
               float to = (float)Math.toDegrees(Mth.atan2(from.z, from.x)) - 90.0F;
               if (Math.abs(Mth.wrapDegrees(to - this.getYRot())) < 60.0F) {
                  amount *= 0.75F;
               }
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() == REEL && this.age <= 1) {
            // what it was about to strike is not struck
            this.clearFloor();
         }
      }

      private static int lane(double z) {
         return z > 20.0 ? 0 : z > 0.0 ? 1 : z > -20.0 ? 2 : 3;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor03Works works = this.works();
         if (works == null) {
            return;
         }
         if (this.over >= 0) {
            this.cross();
            return;
         }
         // someone it can never come to: it goes back to its post and shuts itself
         boolean out = this.hunters(120.0).stream().noneMatch(h -> this.stage.y(h.getY()) < 2.6);
         this.away = out ? this.away + 1 : 0;
         this.flag(SHUT, this.away > 200);
         if (out) {
            double left = Math.hypot(this.stage.x(this.getX()) - this.postX, this.stage.z(this.getZ()) - this.postZ);
            if (this.away > 200 && left > 1.6) {
               this.towards(this.postX, this.postZ);
            } else {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 3.0F);
            }
            return;
         }
         if (this.stage.y(hunter.getY()) >= 2.6) {
            ServerPlayer low = null;
            for (ServerPlayer one : this.hunters(120.0)) {
               if (this.stage.y(one.getY()) < 2.6 && (low == null || one.distanceToSqr(this) < low.distanceToSqr(this))) {
                  low = one;
               }
            }
            hunter = low;
            distance = flat(this.getX(), this.getZ(), hunter);
         }
         if (this.gap <= 0) {
            // its blow falls with the hall's: it begins when some belt's whistle goes
            boolean time = !works.running() || Math.floorMod((int)Math.floor(works.clock()), Floor03Belts.APART) == Floor03Belts.WARNS % Floor03Belts.APART;
            if (distance < 3.3 && time && this.tickCount >= this.stampAt) {
               this.act(STAMP);
               return;
            }
            if (distance > 3.4 && distance < 8.5 && this.tickCount >= this.shuntAt && this.off(hunter) < 20.0F && lane(this.stage.z(this.getZ())) == lane(this.stage.z(hunter.getZ()))) {
               this.act(SHUNT);
               return;
            }
         }
         if (distance > 2.4) {
            this.towards(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
      }

      /** Goes there through the doors of the belts between; it is too wide to be left to find its own way. */
      private void towards(double x, double z) {
         double ox = this.stage.x(this.getX()), oz = this.stage.z(this.getZ());
         int from = lane(oz), to = lane(z);
         if (from == to) {
            if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               Vec3 at = this.stage.world(x, 0.0, z);
               if (!this.getNavigation().moveTo(at.x, at.y, at.z, 1.0)) {
                  this.getMoveControl().setWantedPosition(at.x, at.y, at.z, 1.0);
               }
            }
            return;
         }
         int belt = to > from ? from : from - 1, way = to > from ? -1 : 1;
         int[] doors = Floor03.DOORS[belt];
         double best = 1.0E9, door = 0.0;
         for (int i = 0; i < doors.length; i += 2) {
            double at = Mth.clamp(ox, doors[i] + 1.6, doors[i + 1] - 1.6), far = Math.abs(at - ox) + Math.abs(at - x) * 0.6;
            if (far < best) {
               best = far;
               door = at;
            }
         }
         double near = Floor03Belts.Z[belt] - way * 5.7;
         if (Math.hypot(ox - door, oz - near) < 1.4) {
            this.over = belt;
            this.onto = way;
            this.through = door;
            this.crossing = 0;
            this.getNavigation().stop();
         } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
            Vec3 at = this.stage.world(door, 0.0, near);
            if (!this.getNavigation().moveTo(at.x, at.y, at.z, 1.0)) {
               this.getMoveControl().setWantedPosition(at.x, at.y, at.z, 1.0);
            }
         }
      }

      /** Straight over, whatever hangs above. */
      private void cross() {
         double oz = this.stage.z(this.getZ()), far = Floor03Belts.Z[this.over] + this.onto * 5.6;
         if ((oz - far) * this.onto > -0.6 || ++this.crossing > 200) {
            this.over = -1;
            return;
         }
         Vec3 at = this.stage.world(this.through, 0.0, far + this.onto);
         this.getMoveControl().setWantedPosition(at.x, at.y, at.z, 1.15);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == STAMP) {
            if (this.age == 1) {
               this.sound(SoundEvents.FIRE_EXTINGUISH, 1.3F, 1.7F);
               this.mark(this.getX(), this.getY(), this.getZ(), 3.2, LANDS - 2, 2.6F, 0xFF5A36, null);
            }
            if (this.age == LANDS) {
               this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.4F, 0.8F);
               this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
               level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3, this.getZ(), 6, 0.6, 0.05, 0.6, 0.0);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 18, 1.6, 0.05, 1.6, 0.06);
            }
            if (this.age > LANDS && this.age < FREE && this.age % 8 == 0) {
               this.sound(SoundEvents.CHAIN_STEP, 1.0F, 0.5F);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 3.6, this.getZ(), 4, 0.5, 0.1, 0.5, 0.04);
            }
            if (this.age == FREE) {
               this.sound(SoundEvents.PISTON_CONTRACT, 1.2F, 0.5F);
            }
            if (this.age >= FREE + 10) {
               this.stampAt = this.tickCount + 24;
               this.done(16);
            }
            return;
         }
         if (this.age < 17 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
         }
         if (this.age == 1 || this.age == 8 || this.age == 15) {
            this.sound(SoundEvents.GRINDSTONE_USE, 1.2F, 0.6F + this.age * 0.05F);
         }
         if (this.age >= 22 && this.age < 34) {
            if (this.age == 22) {
               this.sound(SoundEvents.RAVAGER_ROAR, 0.7F, 0.5F);
            }
            this.lunge(0.72, this.onGround() ? 0.0 : -0.2);
            this.blow(2.5, 110.0, 1.5F, 5.0);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 3, 0.8, 0.05, 0.8, 0.03);
         }
         if (this.age == 34) {
            this.setDeltaMovement(Vec3.ZERO);
            this.sound(SoundEvents.HEAVY_CORE_PLACE, 1.4F, 0.5F);
         }
         if (this.age >= 52) {
            this.shuntAt = this.tickCount + 160;
            this.done(20);
         }
      }

      @Override
      protected void parried(ServerPlayer hunter) {
         if (this.act() == SHUNT) {
            // all its weight, turned against itself
            this.setDeltaMovement(Vec3.ZERO);
            this.shuntAt = this.tickCount + 160;
            this.crack();
            Combat.addPosture(this, Combat.maxPosture(this) * 1.05F, hunter);
         }
      }

      @Override
      protected void playStepSound(BlockPos pos, BlockState state) {
         this.playSound(SoundEvents.HEAVY_CORE_PLACE, 1.0F, 0.6F);
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.NETHERITE_BLOCK_HIT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return SoundEvents.GRINDSTONE_USE;
      }
   }
}
