package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The two great ones of gate a6: who lays the hedges, and who spins. Section 7 of docs/gates/a6-red-thread.md. */
public final class GateA6Elites {
   private GateA6Elites() {
   }

   // ---------------------------------------------------------------- the Pleacher

   /** Woven of living withies, bent, a billhook as long as a man. */
   public static class Pleacher extends GateA6Creature {
      public static final int BILL = FIRST, STAKES = FIRST + 1, LAY = FIRST + 2;
      public static final int FALLS = 22, FIRST_STAKE = 24, EACH = 5, RISES = 26;
      static final double LONG = 6, RING = 4;
      private double stakeYaw, stakeX, stakeZ;

      public Pleacher(EntityType<? extends Pleacher> type, Level level) {
         super(type, level, BossEvent.BossBarColor.GREEN);
      }

      @Override
      public String shape() {
         return "pleacher";
      }

      @Override
      protected int waking() {
         return 44;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.MANGROVE_ROOTS_BREAK, 2, .5F);
         this.sound(SoundEvents.AZALEA_LEAVES_BREAK, 2, .5F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 4.4, 1);
         if (this.tickCount % 17 == 0 && this.walkAnimation.speed() > .15F) {
            this.sound(SoundEvents.MANGROVE_ROOTS_STEP, 1.4F, .6F);
         }
         if (this.gap > 0 || !this.hasLineOfSight(hunter)) {
            return;
         }
         if (distance < RING + .6 && this.ready(LAY) && this.getHealth() < this.getMaxHealth() * .5F) {
            this.start(LAY, 340);
         } else if (distance > 5 && distance < 15 && this.ready(STAKES)) {
            this.start(STAKES, 190);
         } else if (distance < LONG && this.ready(BILL)) {
            this.start(BILL, 55);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         switch (act) {
            case BILL -> {
               if (hunter != null && this.age < 14) {
                  this.face(hunter.getX(), hunter.getZ(), 7);
               }
               if (this.age < FALLS && this.age % 4 == 1) {
                  lane(level, this.position(), this.getYRot(), LONG, 2.4, YELLOW);
               }
               if (this.age == FALLS) {
                  this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.8F, .5F);
                  for (ServerPlayer one : inLane(this, this.hunters(LONG + 3), this.getYRot(), LONG, 2.4)) {
                     if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F))) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 3.5, .3);
                     }
                  }
                  if (this.turned) {
                     this.open(60);
                  }
               } else if (this.age > FALLS + 16) {
                  this.done(18);
               }
            }
            case STAKES -> {
               if (hunter != null && this.age < 16) {
                  this.face(hunter.getX(), hunter.getZ(), 9);
               }
               if (this.age == 16) {
                  // from now on their way is set
                  double dx = hunter == null ? 0 : hunter.getX() - this.getX(), dz = hunter == null ? 1 : hunter.getZ() - this.getZ();
                  this.stakeYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90;
                  this.stakeX = this.getX();
                  this.stakeZ = this.getZ();
                  this.sound(SoundEvents.MANGROVE_ROOTS_PLACE, 2, .6F);
                  for (int k = 0; k < 5; k++) {
                     Vec3 d = way(this.stakeYaw);
                     double x = this.stakeX + d.x * (3 + k * 2.7), z = this.stakeZ + d.z * (3 + k * 2.7), y = ground(level, x, this.getY(), z, 2);
                     if (Double.isNaN(y)) {
                        break;
                     }
                     this.markExactly(x, y, z, 1.6, FIRST_STAKE - 16 + k * EACH + 6, .9F, YELLOW, () -> {
                        level.playSound(null, x, y, z, SoundEvents.MANGROVE_ROOTS_BREAK, SoundSource.HOSTILE, 1.5F, .7F);
                        if (this.gate() != null) {
                           this.gate().prop("root", this.stage.x(x), this.stage.y(y), this.stage.z(z), this.random.nextInt(360), 0).passing(46);
                        }
                     });
                  }
               }
               if (this.age > FIRST_STAKE + 5 * EACH + 8) {
                  this.open(40);
               }
            }
            default -> {
               if (this.age < RISES && this.age % 3 == 1) {
                  circle(level, this.getX(), this.getY() + .15, this.getZ(), RING - .7, YELLOW, 24);
                  circle(level, this.getX(), this.getY() + .15, this.getZ(), RING + .7, YELLOW, 30);
               }
               if (this.age == RISES) {
                  this.sound(SoundEvents.AZALEA_LEAVES_PLACE, 2, .5F);
                  this.sound(SoundEvents.MANGROVE_ROOTS_PLACE, 2, .5F);
                  for (int k = 0; k < 12; k++) {
                     double a = k * Math.PI / 6, x = this.getX() + Math.cos(a) * RING, z = this.getZ() + Math.sin(a) * RING;
                     if (this.gate() != null) {
                        this.gate().prop("root", this.stage.x(x), this.stage.y(this.getY()), this.stage.z(z), (float)Math.toDegrees(a), 1).passing(60);
                     }
                  }
                  for (ServerPlayer one : this.hunters(RING + 3)) {
                     double d = flat(this.getX(), this.getZ(), one);
                     if (d > RING - 1 && d < RING + 1 && Math.abs(one.getY() - this.getY()) < 2.4 && this.burnt(one, 1)) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 3.5, .35);
                     }
                  }
               } else if (this.age > RISES + 20) {
                  this.done(20);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Distaff

   /** A spindle as tall as a lamp post that stands on its point. */
   public static class Distaff extends GateA6Creature {
      public static final int WHIRL = FIRST, YARN = FIRST + 1, BOBBINS = FIRST + 2;
      public static final int GOES = 20, STOPS = 80, PULLS = 18, FALL = 28;
      static final double LONG = 14;
      private final Map<UUID, Integer> last = new HashMap<>();
      private double from, side, cx, cz, far;

      public Distaff(EntityType<? extends Distaff> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "distaff";
      }

      @Override
      protected int waking() {
         return 36;
      }

      @Override
      protected int dying() {
         return 46;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 2, .5F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 6, 1);
         if (this.tickCount % 13 == 0) {
            this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, .5F, .7F);
         }
         if (this.gap > 0 || !this.hasLineOfSight(hunter)) {
            return;
         }
         if (distance > 5 && distance < LONG && this.ready(YARN)) {
            this.start(YARN, 170);
         } else if (distance < 9 && this.ready(WHIRL)) {
            this.start(WHIRL, 160);
         } else if (distance < 16 && this.ready(BOBBINS)) {
            this.start(BOBBINS, 200);
         }
      }

      /** Where its whirl has come to: once round the place its hunter stood in, inwards at the end. */
      private double[] round(double t) {
         double share = Math.clamp((t - GOES) / (STOPS - GOES), 0, 1), a = this.from + this.side * share * Math.PI * 1.9, r = this.far * (1 - .45 * share);
         return new double[]{this.cx + Math.cos(a) * r, this.cz + Math.sin(a) * r};
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         switch (act) {
            case WHIRL -> {
               if (this.age <= 2 && hunter != null) {
                  this.cx = hunter.getX();
                  this.cz = hunter.getZ();
                  this.far = Math.clamp(Math.hypot(this.getX() - this.cx, this.getZ() - this.cz), 2.5, 7);
                  this.from = Math.atan2(this.getZ() - this.cz, this.getX() - this.cx);
                  this.side = this.random.nextBoolean() ? 1 : -1;
                  this.last.clear();
               }
               if (this.age % 5 == 1 && this.age < STOPS - 10) {
                  for (double t = Math.max(GOES, this.age); t < Math.min(STOPS, Math.max(GOES, this.age) + 40); t += 2) {
                     double[] p = this.round(t);
                     circle(level, p[0], this.getY() + .15, p[1], .5, YELLOW, 3);
                  }
               }
               if (this.age < GOES) {
                  return;
               }
               if (this.age <= STOPS) {
                  double[] p = this.round(this.age);
                  this.setDeltaMovement(Math.clamp((p[0] - this.getX()) * .6, -.8, .8), this.getDeltaMovement().y, Math.clamp((p[1] - this.getZ()) * .6, -.8, .8));
                  if (this.age % 5 == 0) {
                     this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.1F, 1.4F);
                  }
                  for (ServerPlayer one : this.hunters(6)) {
                     if (flat(this.getX(), this.getZ(), one) > 2.4 || Math.abs(one.getY() - this.getY()) > 3 || this.tickCount - this.last.getOrDefault(one.getUUID(), -99) < 20) {
                        continue;
                     }
                     this.last.put(one.getUUID(), this.tickCount);
                     boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.7F));
                     if (this.turned) {
                        this.sound(SoundEvents.WOOD_FALL, 2, .6F);
                        this.setDeltaMovement(0, .1, 0);
                        this.open(60);
                        return;
                     }
                     if (hit) {
                        Fight.throwBack(one, this.getX(), this.getZ(), 3.5, .3);
                     }
                  }
                  if (this.horizontalCollision && this.age > GOES + 6) {
                     this.open(35);
                  }
               } else if (this.age > STOPS + 12) {
                  this.done(20);
               }
            }
            case YARN -> {
               if (hunter != null && this.age < 12) {
                  this.face(hunter.getX(), hunter.getZ(), 10);
               }
               if (this.age < PULLS && this.age % 3 == 1) {
                  lane(level, this.position(), this.getYRot(), LONG, 1.4, YELLOW);
               }
               if (this.age == PULLS) {
                  this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.8F, .5F);
                  for (ServerPlayer one : inLane(this, this.hunters(LONG + 2), this.getYRot(), LONG, 1.4)) {
                     if (!this.hasLineOfSight(one)) {
                        continue;
                     }
                     boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(.4F));
                     if (this.turned) {
                        // pulled over itself
                        Vec3 d = way(this.getYRot());
                        this.setDeltaMovement(d.x * .5, .2, d.z * .5);
                        this.open(45);
                        return;
                     }
                     if (hit) {
                        double far = flat(this.getX(), this.getZ(), one);
                        Fight.throwBack(one, one.getX() * 2 - this.getX(), one.getZ() * 2 - this.getZ(), Math.clamp(far - 2.2, .5, 8), .25);
                     }
                  }
               } else if (this.age > PULLS + 14) {
                  this.done(12);
               }
            }
            default -> {
               if (this.age == 4) {
                  this.sound(SoundEvents.WOOD_HIT, 1.6F, .7F);
                  int n = 0;
                  for (ServerPlayer one : this.hunters(18)) {
                     for (int k = 0; k < 3; k++) {
                        double a = this.random.nextDouble() * 6.28, r = k == 0 ? 0 : 3.4, x = one.getX() + Math.cos(a) * r, z = one.getZ() + Math.sin(a) * r, y = ground(level, x, one.getY(), z, 3);
                        if (Double.isNaN(y) || n++ > 8) {
                           continue;
                        }
                        if (this.gate() != null) {
                           this.gate().prop("root", this.stage.x(x), this.stage.y(y), this.stage.z(z), this.random.nextInt(360), 2).passing(FALL + 24);
                        }
                        this.markExactly(x, y, z, 1.8, FALL, .9F, YELLOW, () -> {
                           level.playSound(null, x, y, z, SoundEvents.WOOD_FALL, SoundSource.HOSTILE, 1.6F, .7F);
                           level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_PLANKS.defaultBlockState()), x, y + .3, z, 16, .5, .2, .5, .1);
                        });
                     }
                  }
               } else if (this.age > 40) {
                  this.done(18);
               }
            }
         }
      }
   }
}
