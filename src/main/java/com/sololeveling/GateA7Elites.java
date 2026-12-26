package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The two great ones among the crew: casks that have put on a coat, and the figure of a ship nobody remembers. */
public final class GateA7Elites {
   private GateA7Elites() {
   }

   // ---------------------------------------------------------------- the Cooper

   public static class Cooper extends GateA7Creature {
      public static final int HOOP = FIRST, ROLL = FIRST + 1, BROACH = FIRST + 2;
      public static final int FALLS = 24, STARTS = 22;
      static final double FAR = 15;
      private double rollYaw, startX, startZ;
      private final Set<UUID> struck = new HashSet<>();

      public Cooper(EntityType<? extends Cooper> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "cooper";
      }

      @Override
      protected boolean small() {
         return false;
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.BARREL_OPEN, 2, .5F);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != ROLL;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.6, 1);
         if (this.tickCount % 14 == 0 && this.walkAnimation.speed() > .15F) {
            this.sound(SoundEvents.BARREL_CLOSE, 1, .6F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance > 5 && distance < 15 && this.ready(ROLL) && this.hasLineOfSight(hunter)) {
            this.start(ROLL, 170);
         } else if (distance > 4.5 && distance < 18 && this.ready(BROACH) && this.random.nextInt(8) == 0) {
            this.start(BROACH, 140);
         } else if (distance < 5 && this.ready(HOOP)) {
            this.start(HOOP, 80);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         switch (act) {
            case HOOP -> {
               if (hunter != null && this.age < 14) {
                  this.face(hunter.getX(), hunter.getZ(), 6);
               }
               Vec3 at = this.ahead(3.4);
               if (this.age < FALLS && this.age % 3 == 1) {
                  circle(level, at.x, at.y + .15, at.z, 2.8, ORANGE, 24);
               }
               if (this.age == 3) {
                  this.sound(SoundEvents.BARREL_OPEN, 1.6F, .5F);
               }
               if (this.age == FALLS) {
                  this.sound(SoundEvents.MACE_SMASH_GROUND, 1.8F, .7F);
                  this.sound(SoundEvents.ANVIL_LAND, .8F, .7F);
                  Fx.shards(level, at.x, at.y + .3, at.z, 22, 1.2, .4, WHITE);
                  for (ServerPlayer one : this.hunters(9)) {
                     if (flat(at.x, at.z, one) > 3 || Math.abs(one.getY() - this.getY()) > 3.5) {
                        continue;
                     }
                     boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.4F));
                     if (this.turned) {
                        // a hoop springs
                        this.sound(SoundEvents.CHAIN_BREAK, 2, .6F);
                        this.open(60, 1.25F);
                        return;
                     }
                     if (hit) {
                        Fight.throwBack(one, this.getX(), this.getZ(), this.throwing(), .4);
                        Wounds.add(one, Wounds.Kind.DENT, this, 1);
                     }
                  }
               } else if (this.age > 44) {
                  this.done(18);
               }
            }
            case ROLL -> this.roll(level, hunter);
            default -> {
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6);
               }
               if (this.age == 6 || this.age == 13 || this.age == 20) {
                  int k = (this.age - 6) / 7;
                  if (hunter == null) {
                     return;
                  }
                  double a = this.random.nextDouble() * Math.PI * 2, r = k == 0 ? 0 : 2.4 + this.random.nextDouble() * 1.6, x = hunter.getX() + Math.cos(a) * r, z = hunter.getZ() + Math.sin(a) * r, y = ground(level, x, hunter.getY(), z, 3);
                  if (Double.isNaN(y)) {
                     return;
                  }
                  this.sound(SoundEvents.BARREL_CLOSE, 1.6F, .7F + k * .1F);
                  if (this.gate() != null) {
                     // up out of sight, and down on its end
                     this.gate().prop("cask", this.gate().x(x), this.gate().y(y), this.gate().z(z), 0, 300).size(.55F).passing(38);
                  }
                  this.markExactly(x, y, z, 1.7, 24, .8F, ORANGE, () -> {
                     level.playSound(null, x, y, z, SoundEvents.BARREL_OPEN, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, .5F);
                     level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BARREL.defaultBlockState()), x, y + .5, z, 24, .6, .4, .6, .1);
                  });
               } else if (this.age > 50) {
                  this.done(20);
               }
            }
         }
      }

      private void roll(ServerLevel level, ServerPlayer hunter) {
         if (this.age <= STARTS) {
            if (hunter != null && this.age < 15) {
               this.face(hunter.getX(), hunter.getZ(), 7);
            }
            this.rollYaw = this.getYRot();
            this.startX = this.getX();
            this.startZ = this.getZ();
            this.struck.clear();
            if (this.age % 3 == 1) {
               lane(level, this.position(), this.rollYaw, FAR, 2.8, ORANGE);
            }
            if (this.age == 4) {
               this.sound(SoundEvents.BARREL_CLOSE, 2, .5F);
            }
            return;
         }
         Vec3 d = way(this.rollYaw);
         double far = Math.hypot(this.getX() - this.startX, this.getZ() - this.startZ);
         BlockPos before = BlockPos.containing(this.getX() + d.x * 1.9, this.getY() + 1.1, this.getZ() + d.z * 1.9);
         boolean wall = !level.getBlockState(before).getCollisionShape(level, before).isEmpty() || this.horizontalCollision && this.age > STARTS + 3;
         boolean edge = Double.isNaN(ground(level, this.getX() + d.x * 1.8, this.getY(), this.getZ() + d.z * 1.8, 2));
         if (wall || edge || far > FAR || this.age > STARTS + 40) {
            this.setDeltaMovement(0, 0, 0);
            if (wall || edge) {
               // it brings up against what stands there
               this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.6F, .5F);
               Fx.shards(level, this.getX() + d.x * 1.6, this.getY() + 1.4, this.getZ() + d.z * 1.6, 16, .8, .3, WHITE);
               this.open(55, 1.1F);
            } else {
               this.open(28);
            }
            return;
         }
         double v = Math.min(.72, .2 + (this.age - STARTS) * .09);
         this.setDeltaMovement(d.x * v, this.getDeltaMovement().y, d.z * v);
         if (this.age % 5 == 0) {
            this.sound(SoundEvents.WOOD_HIT, 1.6F, .5F);
         }
         for (ServerPlayer one : this.hunters(5)) {
            if (flat(this.getX(), this.getZ(), one) < 1.9 && Math.abs(one.getY() - this.getY()) < 3 && this.struck.add(one.getUUID()) && this.burnt(one, 1.2F)) {
               double side = (one.getX() - this.getX()) * -d.z + (one.getZ() - this.getZ()) * d.x < 0 ? -1 : 1;
               Fight.throwBack(one, one.getX() + d.z * side, one.getZ() - d.x * side, 5, .35);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Figurehead

   public static class Figurehead extends GateA7Creature {
      public static final int STEM = FIRST, RAM = FIRST + 1, SONG = FIRST + 2;
      public static final int STARTS = 24, FIRST_RING = 24, APART = 20;
      private double ramYaw, startX, startZ;
      private int blows;
      private final Set<UUID> struck = new HashSet<>();

      public Figurehead(EntityType<? extends Figurehead> type, Level level) {
         super(type, level, BossEvent.BossBarColor.PURPLE);
      }

      @Override
      public String shape() {
         return "figurehead";
      }

      @Override
      protected boolean small() {
         return false;
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.WOOD_BREAK, 2, .5F);
         this.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1.6F, .5F);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != RAM && this.act() != SONG;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hit = super.hurt(source, amount);
         if (hit && !this.level().isClientSide && this.act() == SONG && source.getEntity() instanceof ServerPlayer && this.isAlive()) {
            if (++this.blows >= 3) {
               this.sound(SoundEvents.WOOD_BREAK, 2, .8F);
               this.open(60);
            }
         }
         return hit;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.4, 1);
         if (this.tickCount % 16 == 0 && this.walkAnimation.speed() > .15F) {
            this.sound(SoundEvents.WOOD_STEP, 1.2F, .5F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance < 8 && this.ready(SONG) && this.random.nextInt(6) == 0) {
            this.start(SONG, 220);
            this.blows = 0;
         } else if (distance > 5 && distance < 12 && this.ready(RAM) && this.hasLineOfSight(hunter)) {
            this.start(RAM, 140);
         } else if (distance < 4.4 && this.ready(STEM)) {
            this.start(STEM, 55);
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         this.getNavigation().stop();
         switch (act) {
            case STEM -> {
               if (hunter != null && this.age < 10) {
                  this.face(hunter.getX(), hunter.getZ(), 9);
               }
               if (this.age == 3) {
                  this.sound(SoundEvents.WOOD_BREAK, 1.4F, .6F);
               }
               if (this.age == 5 || this.age == 10) {
                  for (int k = -4; k <= 4; k++) {
                     Vec3 d = way(this.getYRot() + k * 13);
                     circle(level, this.getX() + d.x * 4.6, this.getY() + .15, this.getZ() + d.z * 4.6, .12, ORANGE, 1);
                  }
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, .5F);
                  this.swing(4.6, 110, .9F);
                  if (this.turned) {
                     this.open(40);
                  }
               } else if (this.age > 30) {
                  this.done(16);
               }
            }
            case RAM -> this.ram(level, hunter);
            default -> this.song(level);
         }
      }

      private void ram(ServerLevel level, ServerPlayer hunter) {
         if (this.age <= STARTS) {
            if (hunter != null && this.age < 16) {
               this.face(hunter.getX(), hunter.getZ(), 8);
            }
            this.ramYaw = this.getYRot();
            this.startX = this.getX();
            this.startZ = this.getZ();
            this.struck.clear();
            if (this.age % 3 == 1) {
               lane(level, this.position(), this.ramYaw, 12, 2.4, ORANGE);
            }
            if (this.age == 6) {
               this.sound(SoundEvents.WOOD_BREAK, 1.8F, .5F);
            }
            return;
         }
         Vec3 d = way(this.ramYaw);
         double far = Math.hypot(this.getX() - this.startX, this.getZ() - this.startZ);
         boolean edge = Double.isNaN(ground(level, this.getX() + d.x * 1.8, this.getY(), this.getZ() + d.z * 1.8, 2));
         if (edge || this.horizontalCollision && this.age > STARTS + 2 || far > 12 || this.age > STARTS + 24) {
            this.setDeltaMovement(0, 0, 0);
            this.done(24);
            return;
         }
         this.setDeltaMovement(d.x * .95, this.getDeltaMovement().y, d.z * .95);
         if (this.age == STARTS + 1) {
            this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.6F, .5F);
         }
         for (ServerPlayer one : this.hunters(5)) {
            if (flat(this.getX(), this.getZ(), one) < 1.7 && Math.abs(one.getY() - this.getY()) < 3 && this.struck.add(one.getUUID())) {
               boolean hit = Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.3F));
               if (this.turned) {
                  // her nose is in the deck
                  this.setDeltaMovement(0, 0, 0);
                  this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.6F, .5F);
                  this.open(55, 1.1F);
                  return;
               }
               if (hit) {
                  Fight.throwBack(one, one.getX() - d.x, one.getZ() - d.z, 5, .35);
                  Wounds.add(one, Wounds.Kind.DENT, this, 1);
               }
            }
         }
      }

      /** Three rings go out from her, one after another; the ground they have passed is safe. */
      private void song(ServerLevel level) {
         if (this.age == 2) {
            this.struck.clear();
            this.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 2.4F, .5F);
         }
         for (int k = 0; k < 3; k++) {
            int at = FIRST_RING + k * APART;
            double r = 3 + k * 3;
            if (this.age < at && this.age > at - 21 && this.age % 3 == 1) {
               circle(level, this.getX(), this.getY() + .15, this.getZ(), r - .8, ORANGE, (int)(r * 6));
               circle(level, this.getX(), this.getY() + .15, this.getZ(), r + .8, ORANGE, (int)(r * 7));
            }
            if (this.age == at) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.4F, .5F + k * .12F);
               this.sound(SoundEvents.ALLAY_ITEM_GIVEN, 2, .5F + k * .1F);
               for (int i = 0; i < r * 9; i++) {
                  double a = Math.PI * 2 * i / (r * 9);
                  level.sendParticles(ParticleTypes.NOTE, this.getX() + Math.cos(a) * r, this.getY() + .5, this.getZ() + Math.sin(a) * r, 0, .8, 0, 0, 1);
               }
               for (ServerPlayer one : this.hunters(16)) {
                  double far = flat(this.getX(), this.getZ(), one);
                  if (Math.abs(far - r) <= .95 && Math.abs(one.getY() - this.getY()) < 3 && this.burnt(one, .7F)) {
                     Wounds.add(one, Wounds.Kind.UNMOORED, this, 1);
                  }
               }
            }
         }
         if (this.age > FIRST_RING + 2 * APART + 16) {
            this.done(22);
         }
      }
   }
}
