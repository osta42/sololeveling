package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Passer-by: a wide hat, a good long coat, and between them nobody. Weak, polite, and the lesson of the floor: parried, it floats. */
public final class Floor18Passer extends Floor18Sleeper {
   public static final int GREET = FIRST, THRUST = FIRST + 1, AFTER_YOU = FIRST + 2, TRIP = FIRST + 3, STROLL = FIRST + 4, DROP = FIRST + 5;
   /** Its umbrella is open and carries it. */
   static final int UMBRELLA = 0;
   /** What it walks on: a wall on its left, a wall on its right, or a ceiling nobody else sees. */
   public static final int WALL_LEFT = 1, WALL_RIGHT = 2, CEILING = 3;
   /** The drop: how long it crouches, and when it lands. */
   private static final int CROUCH = 16, LANDS = 24;
   private static final double DROP_REACH = 1.8 * WIDER;
   private long trip, stroll;
   private Vec3 from = Vec3.ZERO, to = Vec3.ZERO, land = Vec3.ZERO;
   private boolean greeted, up;
   private int over, blows;

   public Floor18Passer(EntityType<? extends Floor18Passer> type, Level level) {
      super(type, level);
   }

   /** One of six hats, six colours. */
   Floor18Passer dressed(int n) {
      this.form(n % 6 + 1);
      return this;
   }

   /** He has seen the Watch already: no hat is lifted to a hunter, and he comes under an open umbrella. */
   void arrives() {
      this.greeted = true;
   }

   @Override
   public String shape() {
      return "passer" + Math.clamp(this.form() - 1, 0, 5);
   }

   @Override
   protected double senses() {
      return 10.0;
   }

   @Override
   protected int waking() {
      return 34;
   }

   @Override
   protected boolean flies() {
      return this.up;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2F, 0.8F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      ServerPlayer hunter = this.act() == WAKE && this.age > 14 ? this.nearest() : null;
      if (hunter != null) {
         // the hat has turned round already; now the coat
         this.face(hunter.getX(), hunter.getZ(), 11.0F);
      }
      if (this.act() != STROLL && this.act() != DROP) {
         // whatever broke it off, down is down again
         this.ground();
         if (!this.up && !this.drifting() && this.isNoGravity()) {
            this.setNoGravity(false);
         }
      }
   }

   private void ground() {
      for (int i = WALL_LEFT; i <= CEILING; i++) {
         if (this.flag(i)) {
            this.flag(i, false);
         }
      }
   }

   /**
    * Looks for a way over or beside a hunter that is no street: along the front of a house four blocks up, or, where no
    * house is near, over their head on a ceiling only a Passer-by knows of.
    */
   private boolean route(ServerPlayer hunter) {
      double y = hunter.getY() + 3.6;
      Vec3 eye = new Vec3(hunter.getX(), y + 1.1, hunter.getZ()), me = this.position().add(0, 1.6, 0);
      int turn = this.random.nextInt(4);
      for (int i = 0; i < 4; i++) {
         int d = (turn + i) % 4;
         Vec3 in = new Vec3(Floor18City.DX[d], 0, Floor18City.DZ[d]), along = new Vec3(-in.z, 0, in.x), wall = this.wall(eye, eye.add(in.scale(7.5)));
         if (wall == null || wall.distanceTo(eye) < 1.8) {
            continue;
         }
         double s = this.position().subtract(hunter.position()).dot(along) < 0 ? -1 : 1;
         Vec3 mid = new Vec3(wall.x, y, wall.z).subtract(in.scale(1.15)), a = mid.add(along.scale(s * 3.6)), b = mid.add(along.scale(-s * 3.2));
         if (this.fits(a) && this.fits(mid) && this.fits(b) && this.held(a, in) && this.held(b, in) && this.wall(me, a.add(0, 1.1, 0)) == null) {
            this.way(a, b);
            // its left hand is the side of (cos yaw, sin yaw)
            double yaw = Math.toRadians(this.yaw());
            this.flag(in.x * Math.cos(yaw) + in.z * Math.sin(yaw) > 0 ? WALL_LEFT : WALL_RIGHT, true);
            return true;
         }
      }
      Vec3 over = hunter.position().subtract(this.position()).multiply(1, 0, 1);
      over = over.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : over.normalize();
      Vec3 mid = hunter.position().add(0, 4.4, 0), a = mid.subtract(over.scale(3.6)), b = mid.add(over.scale(3.2));
      if (this.fits(a) && this.fits(mid) && this.fits(b) && this.wall(me, a.add(0, 1.1, 0)) == null && this.wall(a.add(0, 1.1, 0), b.add(0, 1.1, 0)) == null) {
         this.way(a, b);
         this.flag(CEILING, true);
         return true;
      }
      return false;
   }

   private boolean held(Vec3 at, Vec3 in) {
      Vec3 middle = at.add(0, 1.1, 0);
      return this.wall(middle, middle.add(in.scale(1.9))) != null;
   }

   private void way(Vec3 a, Vec3 b) {
      this.from = a;
      this.to = b;
   }

   /** Which way it looks as it walks from one end to the other. */
   private float yaw() {
      return (float)Math.toDegrees(Math.atan2(this.to.z - this.from.z, this.to.x - this.from.x)) - 90.0F;
   }

   /** Straight to a place in so many ticks, without weight. */
   private void carried(Vec3 at, int ticks, double most) {
      Vec3 d = at.subtract(this.position()).scale(1.0 / Math.max(1, ticks));
      this.setNoGravity(true);
      this.setDeltaMovement(d.length() > most ? d.normalize().scale(most) : d);
      this.hasImpulse = true;
   }

   private void umbrella(boolean open) {
      if (this.up != open) {
         this.up = open;
         this.flag(UMBRELLA, open);
         this.setNoGravity(open);
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.6F, open ? 1.8F : 1.5F);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      double dy = hunter.getY() - this.getY();
      this.over = dy > 3.0 ? this.over + 1 : this.up ? this.over : 0;
      if (this.over >= 40 || this.up) {
         this.umbrella(true);
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
         if (dy < -1.5 || hunter.onGround() && Math.abs(dy) < 1.0 && this.onGround()) {
            // down again, gently
            this.glide(this.position().add(0, -3, 0), 0.16);
            if (this.onGround()) {
               this.umbrella(false);
               this.over = 0;
            }
         } else {
            Vec3 at = hunter.position(), off = this.position().subtract(at).multiply(1, 0, 1);
            off = off.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : off.normalize().scale(2.0);
            this.glide(at.add(off.x, 0.2, off.z), 0.2);
         }
      } else if (this.gap > 14 && distance < 6.0) {
         // a gentleman does not crowd: it strolls round them until its next blow
         this.pace(hunter, 4.6, 1.0);
      } else {
         this.stalk(hunter, 2.3, 1.0);
      }
      long now = level.getGameTime();
      if (this.gap <= 0 && distance < 7.0 && !this.greeted) {
         this.greeted = true;
         this.act(GREET);
      } else if (this.gap <= 0 && !this.up && this.onGround() && now >= this.stroll && distance > 3.4 && distance < 11.0 && Math.abs(dy) < 2.5) {
         this.stroll = now + 60;
         if (this.route(hunter)) {
            this.stroll = now + 240;
            this.act(STROLL);
         }
      } else if (this.gap <= 0 && !this.up && now >= this.trip && distance < 3.0 && Math.abs(dy) < 0.7 && hunter.onGround()) {
         this.trip = now + 150;
         this.act(TRIP);
      } else if (this.gap <= 0 && distance < 3.0 && Math.abs(dy) < 2.4) {
         this.act(this.blows++ % 3 == 2 ? AFTER_YOU : THRUST);
      } else if (this.tickCount % 14 == 0 && !this.up && this.walkAnimation.speed() > 0.2F) {
         this.sound(SoundEvents.STONE_HIT, 0.25F, 1.7F);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (this.up) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
      }
      switch (act) {
         case GREET -> {
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 8) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.8F, 1.4F);
            }
            if (this.age >= 30) {
               this.done(6);
            }
         }
         case THRUST -> {
            if (hunter != null && this.age < 11) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.4F);
            }
            if (this.age == 6) {
               this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 0.8F, 1.6F);
            }
            if (this.age == 13 && !this.up) {
               this.lunge(0.35, 0.02);
            }
            if (this.age == 15) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.5F);
               this.strike(0, 3.2, 50.0F, 0.6F, -2.6, 2.6, false);
               if (this.parried) {
                  this.adrift(level);
                  return;
               }
            }
            if (this.age >= 26) {
               this.done(45);
            }
         }
         case AFTER_YOU -> {
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 0.8F);
            }
            if (this.age % 4 == 2 && this.age < 19) {
               Vec3 at = this.ahead(1.2);
               level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(ORANGE).toVector3f(), 1.1F), at.x, at.y + 0.3, at.z, 5, 0.5, 0.1, 0.5, 0);
            }
            if (this.age == 19) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.8F, 1.8F);
               Vec3 at = this.ahead(1.4);
               level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.6, at.z, 10, 0.5, 0.4, 0.5, 0.04);
               this.strike(0, 2.6, 90.0F, 0.4F, -2.6, 2.6, true);
               if (this.parried) {
                  this.adrift(level);
                  return;
               }
            }
            if (this.age >= 36) {
               this.done(110);
            }
         }
         case TRIP -> {
            if (hunter != null && this.age < 13) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 0.7F);
            }
            if (this.age == 8) {
               this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 0.9F, 1.2F);
            }
            if (this.age % 3 == 0 && this.age < 17) {
               // low over the paving: whoever leaps is missed
               for (int i = -3; i <= 3; i++) {
                  double a = Math.toRadians(this.getYRot() + i * 17);
                  level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(ORANGE).toVector3f(), 1.1F), this.getX() - Math.sin(a) * 3.2, this.getY() + 0.2, this.getZ() + Math.cos(a) * 3.2, 1, 0, 0, 0, 0);
               }
            }
            if (this.age == 18) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.7F);
               this.strike(0, 3.0, 120.0F, 0.6F, -1.5, 0.6, false, player -> {
                  Wounds.add(player, Wounds.Kind.UNMOORED, this, 1);
                  up(player);
               });
               if (this.parried) {
                  this.adrift(level);
                  return;
               }
            }
            if (this.age >= 32) {
               this.done(70);
            }
         }
         case STROLL -> {
            float yaw = this.yaw();
            this.setYRot(net.minecraft.util.Mth.approachDegrees(this.getYRot(), yaw, 18.0F));
            this.yBodyRot = this.getYRot();
            this.setYHeadRot(this.getYRot());
            if (this.age == 1) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9F, 1.4F);
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.2F);
            }
            if (this.age <= 14) {
               this.carried(this.from, 15 - this.age, 0.9);
            } else {
               this.carried(this.from.lerp(this.to, Math.min(1.0, (this.age - 14) / 30.0)), 1, 0.45);
               if (this.age % 7 == 0) {
                  // its steps, where no one else could take one
                  double h = this.flag(CEILING) ? 2.2 : 1.1, a = Math.toRadians(this.getYRot()), s = this.flag(CEILING) ? 0 : this.flag(WALL_LEFT) ? 1.05 : -1.05;
                  level.sendParticles(ParticleTypes.WHITE_SMOKE, this.getX() + Math.cos(a) * s, this.getY() + h, this.getZ() + Math.sin(a) * s, 3, 0.1, 0.1, 0.1, 0.005);
                  this.sound(SoundEvents.STONE_HIT, 0.6F, 1.7F);
               }
            }
            if (this.age >= 44) {
               if (hunter != null && flat(this.getX(), this.getZ(), hunter) < 9.0 && Math.abs(hunter.getY() - this.getY()) < 7.0) {
                  this.act(DROP);
               } else {
                  this.done(10);
               }
            }
         }
         case DROP -> {
            if (this.age == 1) {
               this.land = hunter == null ? this.position() : new Vec3(hunter.getX(), under(level, hunter.getX(), hunter.getY() - 2.0, hunter.getZ()), hunter.getZ());
               this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 1.0F, 1.5F);
            }
            if (this.age < LANDS) {
               if (this.age % 3 == 1) {
                  circle(level, this.land.x, this.land.y + 0.15, this.land.z, DROP_REACH, ORANGE, 20);
               }
               this.face(this.land.x, this.land.z, 12.0F);
               if (this.age < CROUCH) {
                  this.setNoGravity(true);
                  this.setDeltaMovement(Vec3.ZERO);
               } else {
                  if (this.age == CROUCH) {
                     this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.7F, 1.9F);
                  }
                  this.carried(this.land, LANDS - this.age, 1.6);
               }
            } else {
               this.ground();
               this.setNoGravity(false);
               if (this.age == LANDS) {
                  this.setDeltaMovement(Vec3.ZERO);
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.1F);
                  level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 12, 0.8, 0.1, 0.8, 0.03);
                  this.strike(0, DROP_REACH - 0.4, 360.0F, 0.7F, -1.5, 2.6, false);
                  if (this.parried) {
                     this.adrift(level);
                     return;
                  }
               }
               if (this.age >= 40) {
                  this.done(50);
               }
            }
         }
         case ADRIFT -> {
            if (!this.drifting()) {
               this.done(10);
            }
         }
         default -> this.done(10);
      }
   }

   /** A hunter falls, but up: seven blocks into the sky, and then as long down again. */
   private static void up(ServerPlayer player) {
      if (MoreSkills.bulwark(player)) {
         return;
      }
      player.setDeltaMovement(0, 0.35, 0);
      player.hurtMarked = true;
      player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 20, 7, false, false));
      player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.9F);
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.deathTime == 14 && !this.level().isClientSide && this.stage != null) {
         // the hat stays where it was, and turns
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 0.6F);
         this.stage.prop("hat" + Math.clamp(this.form() - 1, 0, 5), this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, 0);
      }
   }
}
