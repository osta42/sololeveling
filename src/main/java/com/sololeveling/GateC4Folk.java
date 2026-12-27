package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Those before the Drover: his dogs, his hands with the rods, and one of the herd that has come off its road. */
public final class GateC4Folk {
   private GateC4Folk() {
   }

   // ---------------------------------------------------------------- the Heeler

   /** It does not go for a hunter, it goes round them, until a road lies behind their back. */
   public static final class Heeler extends GateC4Creature {
      public static final int NIP = FIRST, DRIVE = FIRST + 1;
      public static final double GUST = 5;
      private long drive;
      private float side = 1;

      public Heeler(EntityType<? extends Heeler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "heeler";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.side = this.random.nextBoolean() ? 1 : -1;
         this.sound(SoundEvents.WOLF_GROWL, 1.0F, 0.6F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         GateC4Fight house = this.house();
         Vec3 post = this.post(house, hunter);
         if (this.gap <= 0) {
            if (now > this.drive && post != null && distance < 4.4 && this.position().distanceToSqr(post) < 5 && this.may()) {
               this.drive = now + 130 + this.random.nextInt(60);
               this.act(DRIVE);
               return;
            }
            if (distance < 2.3 && (now < this.drive || post == null) && this.may()) {
               this.act(NIP);
               return;
            }
         }
         if (now > this.drive - 30 && post != null) {
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(post.x, post.y, post.z, 1.15);
            }
            if (this.position().distanceToSqr(post) < 2) {
               this.turn(hunter, 20);
            }
         } else if (this.gap > 8) {
            // round and round, at a distance
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.8 * this.side;
            if (this.tickCount % 6 == 0) {
               this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * 5.4, hunter.getY(), hunter.getZ() + Math.sin(a) * 5.4, 1.0);
            }
         } else {
            this.stalk(hunter, 1.7, 1.0);
         }
      }

      /** The place from which its bark throws this hunter onto the nearest road; null if there is none near. */
      private Vec3 post(GateC4Fight house, ServerPlayer hunter) {
         if (house == null) {
            return null;
         }
         double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
         GateC4Place.Road r = house.place.roads[house.place.nearest(x, z)];
         double off = r.off(x, z);
         if (off < GateC4Place.HALF - 1 || off > GateC4Place.HALF + 6.5) {
            return null;
         }
         double s = Math.signum((r.row() ? z : x) - r.at()) * 3;
         double px = x + (r.row() ? 0 : s), pz = z + (r.row() ? s : 0);
         return GateC4Place.far(px, pz) > 48 ? null : this.stage.world(px, 0, pz);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case NIP -> {
               if (this.age < 10) {
                  this.turn(hunter, 24);
               }
               if (this.age == 6) {
                  this.glint(level, 0.9);
               }
               if (this.age == 13) {
                  this.sound(SoundEvents.FOX_BITE, 1.0F, 0.6F);
                  this.lunge(0.32, 0.06);
                  if (this.swing(2.4, 60.0F, 0.5F) > 0 && hunter != null && this.random.nextInt(3) == 0) {
                     Wounds.add(hunter, Wounds.Kind.BLEED, this, 1);
                  }
               }
               if (this.parried) {
                  this.opened(26);
               } else if (this.age >= 31) {
                  this.done(22);
               }
            }
            case DRIVE -> {
               if (this.age < 9) {
                  this.turn(hunter, 20);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.WOLF_GROWL, 1.4F, 0.5F);
               }
               if (this.age < 14 && this.age % 4 == 1) {
                  GateC4Fight.cone(level, this.position(), this.getYRot(), GUST, 70);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.WOLF_AMBIENT, 2.0F, 0.5F);
                  this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 1.4F, 0.7F);
                  Vec3 to = this.ahead(2.6);
                  level.sendParticles(ParticleTypes.CLOUD, to.x, this.getY() + 0.6, to.z, 26, 0.7, 0.3, 0.7, 0.16);
                  for (ServerPlayer one : this.hunters(GUST + 1)) {
                     if (flat(this.getX(), this.getZ(), one) <= GUST && this.off(one) <= 36 && Math.abs(one.getY() - this.getY()) < 2.5 && this.burnt(one, 0.25F)) {
                        Vec3 way = this.ahead(1).subtract(this.position());
                        Fight.throwBack(one, one.getX() - way.x, one.getZ() - way.z, 5.5, 0.34);
                     }
                  }
               }
               if (this.age >= 36) {
                  this.done(26);
               }
            }
            default -> this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Rodbearer

   public static final class Rodbearer extends GateC4Creature {
      public static final int PLANT = FIRST, GOAD = FIRST + 1;
      /** Flies, then hums. */
      public static final int THROWS = 12, HUMS = 28;
      public static final double WIDE = 2.4;
      private long plant;
      private Vec3 at;

      public Rodbearer(EntityType<? extends Rodbearer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "rodbearer";
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.COPPER_BULB_TURN_ON, 1.0F, 0.6F);
         this.plant = level.getGameTime() + this.random.nextInt(50);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         if (this.gap <= 0) {
            if (distance < 3.8 && this.may()) {
               this.act(GOAD);
               return;
            }
            if (now > this.plant && distance < 14 && this.may()) {
               this.plant = now + 170;
               this.act(PLANT);
               return;
            }
         }
         if (distance < 5 && this.gap > 0) {
            // back, never turning round
            Vec3 away = this.position().subtract(hunter.position()).normalize();
            if (this.tickCount % 8 == 0) {
               this.getNavigation().moveTo(this.getX() + away.x * 4, this.getY(), this.getZ() + away.z * 4, 0.9);
            }
            this.turn(hunter, 14);
         } else {
            this.stalk(hunter, now > this.plant - 40 ? 9 : 3.2, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         GateC4Fight house = this.house();
         switch (act) {
            case PLANT -> {
               if (this.age < THROWS) {
                  this.turn(hunter, 16);
               }
               if (this.age == 3 && hunter != null) {
                  this.at = house == null ? hunter.position() : house.going(hunter, 12);
                  this.sound(SoundEvents.TRIDENT_RETURN, 1.0F, 0.7F);
               }
               if (this.age == THROWS) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 0.8F);
                  if (house != null && this.at != null) {
                     plant(this, house, this.at);
                  }
               }
               if (this.age >= 34) {
                  this.done(24);
               }
            }
            case GOAD -> {
               if (this.age < 12) {
                  this.turn(hunter, 14);
               }
               if (this.age < 16 && this.age % 5 == 2) {
                  GateC4Fight.lane(level, this.position(), this.getYRot(), 4.6, 0.6);
               }
               if (this.age == 8) {
                  this.glint(level, 1.6);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.3F);
                  this.lunge(0.34, 0.03);
                  this.swing(4.4, 26.0F, 0.9F);
               }
               if (this.parried) {
                  this.opened(32);
               } else if (this.age >= 42) {
                  this.done(24);
               }
            }
            default -> this.done(10);
         }
      }
   }

   /** A rod comes down here and hums; then lightning falls on it, twice, unless somebody strikes it over. */
   static void plant(Rodbearer by, GateC4Fight house, Vec3 to) {
      GateStage stage = house.stage;
      boolean[] over = {false};
      double x = stage.x(to.x), z = stage.z(to.z);
      FloorProp rod = stage.prop("rod", x, 0, z, stage.level.random.nextInt(360), 0, 1.0F, 2.7F, (prop, hunter) -> {
         if (!over[0]) {
            over[0] = true;
            prop.state(1);
            prop.passing(24);
            stage.sound(SoundEvents.COPPER_BREAK, x, 1, z, 1.4F, 0.6F);
            stage.sound(SoundEvents.CHAIN_FALL, x, 1, z, 1.4F, 0.7F);
         }
      });
      rod.passing(130);
      stage.after(4, () -> {
         stage.sound(SoundEvents.TRIDENT_HIT_GROUND, x, 0, z, 1.4F, 0.8F);
         stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), to.x, to.y + 0.1, to.z, 14, 0.2, 0.1, 0.2, 0.1);
      });
      for (int fall : new int[] {4 + HUM, 4 + HUM * 3}) {
         for (int t = HUM - 2; t >= 0; t -= 3) {
            int left = t;
            stage.after(fall - t, () -> {
               if (over[0] || rod.isRemoved()) {
                  return;
               }
               FloorMob.circle(stage.level, to.x, to.y + 0.15, to.z, Rodbearer.WIDE, GateC4Fight.WARN, 22);
               if (left % 6 == 0) {
                  stage.sound(SoundEvents.BEE_LOOP, x, 1, z, 0.8F, 2.0F - left * 0.03F);
               }
            });
         }
         stage.after(fall, () -> {
            if (over[0] || rod.isRemoved() || stage.won) {
               return;
            }
            house.bolt(to.x, to.y, to.z);
            for (ServerPlayer one : stage.hunters()) {
               if (Math.hypot(one.getX() - to.x, one.getZ() - to.z) <= Rodbearer.WIDE && one.getY() < to.y + 3) {
                  if (by.isAlive() ? by.burnt(one, 1.0F) : Fight.fair(one)) {
                     Fight.throwBack(one, to.x, to.z, 2.5, 0.35);
                  }
               }
            }
            // it asks nobody whose side they are on
            for (int group : new int[] {1, 2, stage.waveGroup()}) {
               for (FloorMob mob : stage.group(group)) {
                  if (!mob.asleep() && !(mob instanceof Thunderhead) && Math.hypot(mob.getX() - to.x, mob.getZ() - to.z) <= Rodbearer.WIDE) {
                     stage.hurt(mob, 0.3F);
                  }
               }
            }
         });
      }
   }

   private static final int HUM = Rodbearer.HUMS;

   // ---------------------------------------------------------------- the Thunderhead

   public static final class Thunderhead extends GateC4Creature {
      public static final int CHARGE = FIRST, REAR = FIRST + 1;
      /** The warning, the run. */
      public static final int SCRAPES = 24, RUNS = 14;
      public static final double PACE = 0.95;
      private final Set<ServerPlayer> hit = new HashSet<>();
      private long charge;

      public Thunderhead(EntityType<? extends Thunderhead> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "thunderhead";
      }

      @Override
      protected boolean small() {
         return false;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.7F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         long now = level.getGameTime();
         if (this.gap <= 0) {
            if (now > this.charge && distance > 4.5 && distance < 13 && this.hasLineOfSight(hunter) && this.may()) {
               this.charge = now + 130;
               this.act(CHARGE);
               return;
            }
            if (distance < 4 && this.may()) {
               this.act(REAR);
               return;
            }
         }
         this.stalk(hunter, now > this.charge - 40 ? 6.5 : 2.6, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CHARGE -> {
               if (this.age == 1) {
                  this.parried = false;
                  this.hit.clear();
                  this.sound(SoundEvents.RAVAGER_ROAR, 1.4F, 0.9F);
               }
               if (this.age < 15) {
                  this.turn(hunter, 9);
               }
               if (this.age >= 5 && this.age < SCRAPES && this.age % 4 == 1) {
                  GateC4Fight.lane(level, this.position(), this.getYRot(), RUNS * PACE, 1.2);
                  Vec3 back = this.ahead(-1.2);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), back.x, back.y + 0.1, back.z, 10, 0.3, 0.1, 0.3, 0.15);
               }
               if (this.age >= SCRAPES && this.age < SCRAPES + RUNS) {
                  this.gallop(level);
               }
               if (this.act() == CHARGE && this.age >= SCRAPES + RUNS + 16) {
                  this.done(20);
               }
            }
            case REAR -> {
               if (this.age < 12) {
                  this.turn(hunter, 8);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.HORSE_ANGRY, 1.4F, 0.5F);
               }
               if (this.age == 12) {
                  Vec3 to = this.ahead(2.2);
                  this.markExactly(to.x, this.getY(), to.z, 2.8, 12, 1.2F, GateC4Fight.WARN, () -> {
                     this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.9F, 1.3F);
                     level.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y + 0.2, to.z, 40, 1.4, 0.1, 1.4, 0.4);
                  });
               }
               if (this.age < 12 && this.age % 4 == 1) {
                  Vec3 to = this.ahead(2.2);
                  circle(level, to.x, this.getY() + 0.15, to.z, 2.8, GateC4Fight.WARN, 22);
               }
               if (this.age >= 48) {
                  this.done(22);
               }
            }
            default -> this.done(10);
         }
      }

      private void gallop(ServerLevel level) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         double x = this.getX() + dx * PACE, z = this.getZ() + dz * PACE;
         // its brow, one step ahead
         for (double s = -0.7; s <= 0.7; s += 0.7) {
            BlockPos at = BlockPos.containing(x + dx * 1.1 - dz * s, this.getY() + 1.2, z + dz * 1.1 + dx * s);
            if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) {
               this.sound(SoundEvents.RAVAGER_STUNNED, 1.6F, 0.8F);
               this.sound(SoundEvents.STONE_BREAK, 1.6F, 0.5F);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(at)), at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 40, 0.5, 0.5, 0.5, 0.1);
               this.opened(50);
               return;
            }
         }
         BlockPos foot = BlockPos.containing(x, this.getY() + 0.4, z);
         if (level.getBlockState(foot).getCollisionShape(level, foot).isEmpty() && (this.stage == null || GateC4Place.far(this.stage.x(x), this.stage.z(z)) < 48)) {
            this.setDeltaMovement(dx * PACE, this.getDeltaMovement().y, dz * PACE);
            this.hasImpulse = true;
         }
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.HORSE_GALLOP, 1.2F, 0.6F);
         }
         for (ServerPlayer one : this.hunters(6)) {
            double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), on = px * dx + pz * dz, off = Math.abs(px * -dz + pz * dx);
            if (on > -1 && on < 2.4 && off < 1.35 && Math.abs(one.getY() - this.getY()) < 2.4 && this.hit.add(one) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F))) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5, 0.45);
            }
         }
         if (this.parried) {
            this.opened(44);
         }
      }
   }
}
