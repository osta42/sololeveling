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

/** What the great serpent dreams it is, where the pack's Earthloong is not there: seven blocks of stone and bronze, reared up. */
public final class GateA5Ormoro extends GateLord {
   public static final int BITE = FIRST, SWEEP = FIRST + 1, SLAM = FIRST + 2, COIL = FIRST + 3, SHED = FIRST + 4, ROAR = FIRST + 5, RUSH = FIRST + 6, SEIZE = FIRST + 7, OPEN = 40;
   private boolean parried;
   private int open, last;
   private long coil, shed, roar, rush, seize;
   private final java.util.Set<ServerPlayer> run = new java.util.HashSet<>();

   public GateA5Ormoro(EntityType<? extends GateA5Ormoro> type, Level level) {
      super(type, level, BossEvent.BossBarColor.GREEN);
   }

   @Override
   public String shape() {
      return "ormoro";
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateA5Ormoro.this.yBodyRot = GateA5Ormoro.this.getYRot();
            GateA5Ormoro.this.yHeadRot = GateA5Ormoro.this.getYRot();
         }
      };
   }

   @Override
   protected double throwing() {
      return 5.5;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   private void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      Holds.drop(this);
      this.clearFloor();
      this.act(OPEN);
   }

   /** The bronze sings, or its own tail has struck it. */
   void lulled(float share) {
      if (this.act() == TURN || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      this.roomHurt(this.getMaxHealth() * share);
      if (this.isAlive() && this.act() != TURN) {
         this.sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 3.0F, 0.5F);
         this.opened(56);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, !this.level().isClientSide && this.act() == OPEN && source.getEntity() instanceof ServerPlayer ? amount * 1.25F : amount);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         long now = level.getGameTime();
         int phase = this.phase();
         if (now > this.roar && distance > 6) {
            this.roar = now + 520;
            this.act(ROAR);
            return;
         }
         if (phase >= 2 && now > this.coil && distance < 6) {
            this.coil = now + 300;
            this.act(COIL);
            return;
         }
         if (now > this.rush && distance > 8 && distance < 18 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
            this.rush = now + 240;
            this.act(RUSH);
            return;
         }
         if (now > this.shed && distance > 5) {
            this.shed = now + 260;
            this.act(SHED);
            return;
         }
         if (phase >= 3 && now > this.seize && distance > 2.5 && distance < 6.5 && Holds.can(hunter)) {
            this.seize = now + 360;
            this.act(SEIZE);
            return;
         }
         if (distance < 7.5) {
            int next = distance > 5.2 ? SLAM : this.last == BITE ? SWEEP : this.last == SWEEP ? SLAM : BITE;
            this.last = next;
            this.act(next);
            return;
         }
      }
      this.stalk(hunter, this.gap > 14 ? 6.4 : 4.0, 1.0);
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void glint(ServerLevel level, double up) {
      Vec3 at = this.ahead(1.8);
      Fx.shards(level, at.x, this.getY() + up, at.z, 8, 0.2, 0.15, GateA5Serpent.WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.6F, 1.4F);
   }

   /** Everyone in a lane before it. */
   private void along(double from, double far, double half, float power, double thrown, boolean once) {
      double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
      for (ServerPlayer one : this.hunters(far + 3)) {
         double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
         if (along > from && along < far && across < half + 0.3 && Math.abs(one.getY() - this.getY()) < 3 && (!once || this.run.add(one)) && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(one, this.getX(), this.getZ(), thrown, 0.35);
         }
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.age <= 1) {
         this.parried = false;
      }
      switch (act) {
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(12);
            }
         }
         case BITE -> {
            if (this.age < 14) {
               this.turn(hunter, 14);
            }
            if (this.age == 11) {
               this.glint(level, 4.5);
            }
            if (this.age == 18) {
               this.lunge(0.6, 0);
               this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 2.0F, 0.5F);
               this.swing(4.6, 90, 1.0F);
            }
            this.end(48, 24, 40);
         }
         case SWEEP -> {
            if (this.age < 18) {
               this.turn(hunter, 9);
            }
            if (this.age == 17) {
               this.glint(level, 1.4);
            }
            if (this.age == 25) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
               Fx.slash(level, this.ahead(3).x, this.getY() + 0.9, this.ahead(3).z, 3, 0.6, GateA5Serpent.ROSE);
               this.swing(6.4, 230, 1.1F);
            }
            this.end(60, 26, 44);
         }
         case SLAM -> {
            if (this.age < 18) {
               this.turn(hunter, 11);
            }
            if (this.age == 10 || this.age == 15 || this.age == 20) {
               GateA5Serpent.lane(level, this.position(), this.getYRot(), 9, 1.5, GateA5Serpent.ROSE);
            }
            if (this.age == 24) {
               this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.6F);
               this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
               for (int i = 2; i < 9; i += 2) {
                  Fx.shards(level, this.ahead(i).x, this.getY() + 0.3, this.ahead(i).z, 8, 1.0, 0.3, 0x8A9088);
               }
               this.along(-0.5, 9.2, 1.5, 1.4F, 5, false);
            }
            // its head lies on the ground: this is the time to strike it
            this.end(84, 22, 50);
         }
         case COIL -> {
            if (this.age == 1) {
               this.sound(SoundEvents.GRINDSTONE_USE, 2.4F, 0.4F);
               this.mark(this.getX(), this.getY(), this.getZ(), 4.2, 30, 1.4F, GateA5Serpent.ROSE, () -> this.sound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.4F, 0.6F));
            }
            if (this.age >= 64) {
               this.done(24);
            }
         }
         case SHED -> {
            this.turn(hunter, 7);
            if (this.age == 1) {
               this.sound(SoundEvents.COPPER_BREAK, 2.4F, 0.5F);
            }
            if (this.age == 14 && hunter != null) {
               double a = Math.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX());
               for (int i = -2; i <= 2; i++) {
                  double r = Math.max(4, flat(this.getX(), this.getZ(), hunter)) + (i % 2 == 0 ? 0 : 1.5), x = this.getX() + Math.cos(a + i * 0.32) * r, z = this.getZ() + Math.sin(a + i * 0.32) * r;
                  Vec3 to = new Vec3(x, hunter.getY(), z);
                  this.mark(x, hunter.getY(), z, 1.2, 26, 0.8F, GateA5Serpent.ROSE, null);
                  this.stage.after(8, () -> {
                     if (this.isAlive()) {
                        Fight.hurl(this, this.position().add(0, 5.5, 0), to, net.minecraft.world.level.block.Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState(), 0.5F, 0.0F, 0.1);
                     }
                  });
               }
            }
            if (this.age >= 66) {
               this.done(22);
            }
         }
         case ROAR -> {
            this.turn(hunter, 5);
            if (this.age == 1) {
               this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 0.6F);
               this.mark(this.getX(), this.getY(), this.getZ(), 5.0, 30, 0.8F, GateA5Serpent.ROSE, null);
            }
            if (this.age == 30) {
               this.sound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.7F);
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1, this.getZ(), 60, 3, 0.4, 3, 0.2);
               GateA5Serpent all = GateA5Serpent.of(this.stage);
               if (all != null) {
                  all.hurry();
               }
            }
            if (this.age >= 60) {
               this.done(20);
            }
         }
         case RUSH -> {
            if (this.age == 1) {
               this.run.clear();
               this.sound(SoundEvents.SAND_BREAK, 2.4F, 0.5F);
            }
            if (this.age < 20) {
               this.turn(hunter, 12);
            }
            if (this.age == 12 || this.age == 18 || this.age == 23) {
               GateA5Serpent.lane(level, this.position(), this.getYRot(), 13, 1.7, GateA5Serpent.ROSE);
            }
            if (this.age >= 26 && this.age < 42) {
               // it never slides off what it stands on
               Vec3 next = this.ahead(2.6);
               var under = net.minecraft.core.BlockPos.containing(next).below();
               boolean floor = !level.getBlockState(under).getCollisionShape(level, under).isEmpty() || !level.getBlockState(under.below()).getCollisionShape(level, under.below()).isEmpty();
               if (floor) {
                  this.lunge(0.82, this.getDeltaMovement().y);
               } else {
                  this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                  this.age = 42;
               }
               this.along(-1, 3.2, 1.7, 1.2F, 5, true);
               if (this.age % 3 == 0) {
                  Fx.shards(level, this.getX(), this.getY() + 0.3, this.getZ(), 8, 1.0, 0.3, 0x8A9088);
               }
            }
            this.end(78, 24, 44);
         }
         case SEIZE -> {
            if (this.age < 16) {
               this.turn(hunter, 13);
            }
            if (this.age == 8 || this.age == 14) {
               GateA5Serpent.lane(level, this.position(), this.getYRot(), 7, 1.0, GateA5Serpent.ROSE);
            }
            if (this.age == 17) {
               this.glint(level, 1.6);
            }
            if (this.age == 23) {
               this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 2.0F, 0.4F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (ServerPlayer one : this.hunters(9)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (along > 0 && along < 7.2 && across < 1.3 && Math.abs(one.getY() - this.getY()) < 3 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F)) && Holds.can(one)
                     && Holds.seize(this, one, 34, 3.4, 2.6, p -> Holds.toss(this, p, 8, this.power(0.9F)))) {
                     Wounds.add(one, Wounds.Kind.BLEED, this, 1);
                     break;
                  }
               }
            }
            if (this.age > 25 && this.age < 56 && Holds.of(this) == null && !this.parried) {
               this.age = 56;
            }
            this.end(86, 24, 44);
         }
         default -> this.done(10);
      }
   }

   private void end(int at, int gap, int open) {
      if (this.parried) {
         this.opened(open);
      } else if (this.age >= at) {
         this.done(gap);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         Holds.drop(this);
         this.clearFloor();
         this.sound(SoundEvents.WARDEN_HURT, 3.0F, 0.5F);
      }
      if (this.age == 26) {
         this.sound(SoundEvents.ENDER_DRAGON_GROWL, 5.0F, 0.6F);
         Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), GateA5Serpent.JADE);
         for (ServerPlayer one : this.hunters(7)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
         }
      }
   }

   @Override
   public void die(DamageSource source) {
      Holds.drop(this);
      super.die(source);
   }
}
