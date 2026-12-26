package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The two elites of the Stilled Storm: the Prow, who charges, and the Trawl, who goes under the ice and takes hold. */
public final class GateS2Elites {
   private GateS2Elites() {
   }

   /** The bow of a ship, torn off, on her broken ribs. A mast or a wall in its way holds it fast by the horns. */
   public static final class Prow extends GateS2Mob {
      public static final int RAM = FIRST, HEEL = FIRST + 1, FOUNDER = FIRST + 2, STUCK = FIRST + 3, SIDE = FIRST + 4;
      private int rams, heels, founders;
      private boolean again;
      private final Set<UUID> struck = new HashSet<>();

      public Prow(EntityType<? extends Prow> type, Level level) {
         super(type, level, BossEvent.BossBarColor.BLUE);
      }

      @Override
      public String shape() {
         return "prow";
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.WOOD_BREAK, 2.0F, 0.5F);
      }

      @Override
      protected float open(DamageSource source) {
         return this.act() == STUCK || this.act() == SIDE ? 1.25F : 1.0F;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.rams--;
         this.heels--;
         this.founders--;
      }

      @Override
      protected void move(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0) {
            boolean level0 = Math.abs(hunter.getY() - this.getY()) < 3;
            if (this.rams <= 0 && level0 && distance > 6 && distance < 26 && this.hasLineOfSight(hunter) && this.begin(RAM, hunter, 22)) {
               this.rams = 90;
               this.again = this.getHealth() < this.getMaxHealth() * 0.5F;
               this.struck.clear();
               return;
            }
            if (distance < 5 && this.heels <= 0 && this.off(hunter) > 50 && this.begin(HEEL, hunter, 20)) {
               this.heels = 70;
               this.flag(1, this.left(hunter));
               return;
            }
            if (distance < 7 && this.founders <= 0 && this.begin(FOUNDER, hunter, 26)) {
               this.founders = 140;
               return;
            }
            if (distance < 5 && this.heels <= 0 && this.begin(HEEL, hunter, 20)) {
               this.heels = 70;
               this.flag(1, this.left(hunter));
               return;
            }
         }
         // it wants room: eight blocks at least
         if (distance < 8) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().yRot(0.6F).scale(8).add(this.position());
               this.getNavigation().moveTo(away.x, this.getY(), away.z, 1.1);
            }
         } else if (distance > 20) {
            this.stalk(hunter, 18, 1.0);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 7.0F);
         }
      }

      private boolean left(ServerPlayer hunter) {
         double a = Math.toRadians(this.getYRot()), dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ();
         return dx * Math.cos(a) + dz * Math.sin(a) > 0;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case RAM -> this.ram(level, hunter);
            case HEEL -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.8F, 0.5F);
               }
               double a = Math.toRadians(this.getYRot()), k = this.flag(1) ? 1 : -1;
               Vec3 side = new Vec3(Math.cos(a) * k, 0, Math.sin(a) * k);
               if (this.age < 20 && this.age % 4 == 1) {
                  for (int i = -4; i <= 4; i++) {
                     Vec3 at = this.position().add(side.yRot((float)Math.toRadians(i * 20)).scale(5));
                     ring(this.gate(), at.x, at.y + 0.2, at.z, 0.1, 2);
                  }
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.5F);
                  for (ServerPlayer player : this.hunters(9.0)) {
                     Vec3 to = player.position().subtract(this.position()).multiply(1, 0, 1);
                     if (to.length() < 5.4 && to.normalize().dot(side) > 0.17 && Math.abs(player.getY() - this.getY()) < 3 && land(this, player, 1.0F, this.throwing())) {
                        Wounds.add(player, Wounds.Kind.BLEED, this, 2);
                     }
                  }
               }
               if (this.age >= 40) {
                  this.rest(40);
               }
            }
            case FOUNDER -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.GOAT_PREPARE_RAM, 2.0F, 0.4F);
                  Vec3 at = this.ahead(4.0);
                  this.mark(at.x, at.y, at.z, 4.2, 25, 1.5F, GateS2Fight.ORANGE, null);
               }
               if (this.age == 27) {
                  this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
                  Vec3 at = this.ahead(4.0);
                  this.stage.prop("star", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), 0, 0).size(2.4F).passing(200);
               }
               if (this.age >= 68) {
                  this.rest(50);
               }
            }
            case STUCK -> {
               if (this.age % 16 == 1) {
                  this.sound(SoundEvents.WOOD_BREAK, 1.2F, 0.6F);
               }
               if (this.age >= 60) {
                  this.rest(30);
               }
            }
            default -> {
               if (this.age >= 50) {
                  this.rest(30);
               }
            }
         }
      }

      private void ram(ServerLevel level, ServerPlayer hunter) {
         int from = this.flag(2) ? 14 : 22;
         if (this.age == 1) {
            this.sound(SoundEvents.GOAT_PREPARE_RAM, 1.6F, 0.5F);
         }
         if (this.age < from) {
            if (this.age < from - 8 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            Vec3 to = this.ahead(1.0).subtract(this.position());
            if (this.age > 3 && this.age < 16) {
               this.setDeltaMovement(-to.x * 0.22, this.getDeltaMovement().y, -to.z * 0.22);
               level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX() - to.x * 2, this.getY() + 0.3, this.getZ() - to.z * 2, 5, 0.6, 0.2, 0.6, 0.12);
            }
            this.warn(26.0, 1.7);
            return;
         }
         Vec3 to = this.ahead(1.0).subtract(this.position());
         if (this.age < from + 25) {
            this.setDeltaMovement(to.x * 1.05, Math.min(0.0, this.getDeltaMovement().y), to.z * 1.05);
            this.hasImpulse = true;
            for (ServerPlayer player : before(this, 2.8, 1.7)) {
               if (this.struck.add(player.getUUID())) {
                  if (land(this, player, 1.4F, this.throwing())) {
                     continue;
                  }
                  if (this.turned) {
                     // it slews past and falls on its side
                     this.flag(2, false);
                     this.setDeltaMovement(to.z * 0.5, 0.1, -to.x * 0.5);
                     this.act(SIDE);
                     return;
                  }
               }
            }
            for (FloorMob other : level.getEntitiesOfClass(FloorMob.class, this.getBoundingBox().inflate(0.6))) {
               if (other != this && !(other instanceof GateLord) && other.isAlive() && this.struck.add(other.getUUID())) {
                  this.stage.hurt(other, 0.25F);
                  other.setDeltaMovement(to.z * 0.7, 0.4, -to.x * 0.7);
                  other.hasImpulse = true;
               }
            }
            Vec3 nose = this.ahead(2.4);
            GateS2Fight storm = this.storm();
            boolean mast = storm != null && storm.mast(this.stage.x(nose.x), this.stage.z(nose.z), this);
            if (mast || this.age > from + 2 && this.horizontalCollision) {
               this.flag(2, false);
               this.setDeltaMovement(Vec3.ZERO);
               this.sound(SoundEvents.WOOD_BREAK, 2.0F, 0.4F);
               this.act(STUCK);
            }
            return;
         }
         if (this.age >= from + 34) {
            if (this.again && hunter != null) {
               // once more, and sooner
               this.again = false;
               this.struck.clear();
               this.flag(2, true);
               this.act(RAM);
            } else {
               this.flag(2, false);
               this.rest(40);
            }
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.WOOD_BREAK, 2.4F, 0.4F);
      }
   }

   /** A net that is still fishing. On the ice it goes on two leads; under it, it is a shadow with five lights. */
   public static final class Trawl extends GateS2Mob {
      public static final int CATCH = FIRST, FLOATS = FIRST + 1, DRAG = FIRST + 2, LIMP = FIRST + 3, HOLD = FIRST + 4;
      /** The flag for being under the ice. */
      public static final int UNDER = 0;
      private int below, catches = 40, floats, drags;
      private Vec3 trap;
      private final Set<UUID> struck = new HashSet<>();

      public Trawl(EntityType<? extends Trawl> type, Level level) {
         super(type, level, BossEvent.BossBarColor.GREEN);
      }

      @Override
      public String shape() {
         return "trawl";
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      protected float open(DamageSource source) {
         return this.flag(UNDER) ? 0.5F : this.act() == LIMP ? 1.25F : 1.0F;
      }

      private void under(boolean yes) {
         if (this.flag(UNDER) == yes) {
            return;
         }
         this.flag(UNDER, yes);
         this.below = 0;
         ServerLevel level = (ServerLevel)this.level();
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3, this.getZ(), 60, 1.6, 0.3, 1.6, 0.3);
         this.sound(SoundEvents.GENERIC_SPLASH, 1.4F, yes ? 0.6F : 0.9F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.catches--;
         this.floats--;
         this.drags--;
         if (this.flag(UNDER)) {
            // it always comes up again: when it is staggered, when nobody is near, and after eight seconds whatever happens
            if (++this.below > 160 || this.act() == REEL || this.nearest() == null) {
               this.under(false);
            } else if (this.below % 6 == 0) {
               this.sound(SoundEvents.AMETHYST_CLUSTER_STEP, 0.8F, 0.6F);
            }
         }
         if (this.act() != HOLD && Holds.of(this) != null) {
            Holds.drop(this);
         }
      }

      @Override
      protected void move(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.flag(UNDER)) {
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
            if (distance > 2.2 && this.below < 100) {
               Vec3 to = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize();
               this.setDeltaMovement(to.x * 0.5, this.horizontalCollision ? 0.3 : this.getDeltaMovement().y, to.z * 0.5);
               this.hasImpulse = true;
            } else if (this.begin(CATCH, hunter, 24)) {
               this.catches = 180;
               this.trap = hunter.position();
            } else if (this.below > 120) {
               this.under(false);
            }
            return;
         }
         if (this.gap <= 0) {
            if (this.catches <= 0 && distance < 22) {
               this.under(true);
               return;
            }
            if (this.drags <= 0 && distance < 8 && this.off(hunter) < 30 && this.begin(DRAG, hunter, 20)) {
               this.drags = 80;
               this.struck.clear();
               return;
            }
            if (this.floats <= 0 && distance > 3 && distance < 14 && this.begin(FLOATS, hunter, 20)) {
               this.floats = 90;
               return;
            }
         }
         this.stalk(hunter, 5.0, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CATCH -> {
               if (this.trap == null) {
                  this.under(false);
                  this.rest(20);
                  return;
               }
               Vec3 to = this.trap.subtract(this.position()).multiply(1, 0, 1);
               this.setDeltaMovement(to.x * 0.3, this.getDeltaMovement().y, to.z * 0.3);
               if (this.age < 24 && this.age % 3 == 1) {
                  ring(this.gate(), this.trap.x, this.trap.y + 0.2, this.trap.z, 2.6 * (1.5 - this.age / 48.0), 16);
               }
               if (this.age == 25) {
                  this.under(false);
                  ServerPlayer caught = null;
                  for (ServerPlayer player : this.hunters(8.0)) {
                     if (flat(this.trap.x, this.trap.z, player) <= 2.6 && Math.abs(player.getY() - this.trap.y) < 2.5 && land(this, player, 0.5F, 0) && caught == null) {
                        caught = player;
                     }
                  }
                  if (caught != null && Holds.seize(this, caught, 30, 1.2, 1.3, p -> {
                     Holds.toss(this, p, 7.0, this.power(0.7F));
                     this.rest(40);
                  })) {
                     this.storm().netted = 34;
                     this.act(HOLD);
                  } else if (caught == null) {
                     this.act(LIMP);
                  } else {
                     this.rest(50);
                  }
               }
            }
            case HOLD -> {
               ServerPlayer held = Holds.of(this);
               if (held == null) {
                  // somebody broke in
                  this.storm().netted = 0;
                  this.act(LIMP);
               } else if (this.age % 10 == 0 && this.age < 30) {
                  Fight.hurt(held, Fight.area(this), this.power(0.15F));
                  this.sound(SoundEvents.CHAIN_STEP, 1.0F, 0.5F);
               } else if (this.age > 50) {
                  this.rest(20);
               }
            }
            case FLOATS -> {
               if (this.age == 1 && hunter != null) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.2F, 0.5F);
                  this.face(hunter.getX(), hunter.getZ(), 90.0F);
                  double a = this.random.nextDouble() * Math.PI * 2;
                  for (int i = 0; i < 3; i++) {
                     Vec3 at = hunter.position().add(Math.cos(a + i * 2.1) * (i == 0 ? 0 : 2.9), 0, Math.sin(a + i * 2.1) * (i == 0 ? 0 : 2.9));
                     this.stage.prop("float", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), (float)Math.toDegrees(Math.atan2(-(at.x - this.getX()), at.z - this.getZ())),
                        (int)(Math.hypot(at.x - this.getX(), at.z - this.getZ()) * 10)).passing(24);
                     this.mark(at.x, at.y, at.z, 1.5, 20, 0.7F, 0xFF7A1E, () -> {
                        for (ServerPlayer player : this.hunters(30.0)) {
                           if (flat(at.x, at.z, player) < 2.0 && Math.abs(player.getY() - at.y) < 2.5) {
                              this.storm().frost(player, this, 1);
                           }
                        }
                        level.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.2F);
                     });
                  }
               }
               if (this.age >= 34) {
                  this.rest(30);
               }
            }
            case DRAG -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.4F);
               }
               if (this.age < 20) {
                  if (this.age < 9 && hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 10.0F);
                  }
                  this.warn(8.0, 1.5);
               } else if (this.age <= 32) {
                  Vec3 to = this.ahead(1.0).subtract(this.position());
                  this.setDeltaMovement(to.x * 0.66, this.getDeltaMovement().y, to.z * 0.66);
                  for (ServerPlayer player : before(this, 2.0, 1.5)) {
                     if (player.getY() < this.getY() + 1.0 && this.struck.add(player.getUUID())) {
                        land(this, player, 0.9F, this.throwing());
                     }
                  }
               } else if (this.age >= 46) {
                  this.rest(34);
               }
            }
            default -> {
               if (this.age >= 50) {
                  this.rest(24);
               }
            }
         }
      }

      @Override
      public void die(DamageSource source) {
         Holds.drop(this);
         this.flag(UNDER, false);
         super.die(source);
         this.sound(SoundEvents.CHAIN_BREAK, 1.8F, 0.6F);
         this.sound(SoundEvents.BELL_BLOCK, 0.8F, 0.6F);
      }
   }
}
