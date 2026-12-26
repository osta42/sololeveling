package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Vane: a weathercock that has left its roof, flat as a plate. Edge-on it is only a line, but it must show its broad side before it strikes. */
public final class Floor18Vane extends Floor18Sleeper {
   public static final int POINT = FIRST, WHEEL = FIRST + 1, LOW = FIRST + 2, SPUN = FIRST + 3, CAUGHT = FIRST + 4, GUST = FIRST + 5;
   /** The wind over the city turns this often, and every Vane with it. */
   private static final int WIND = 180;
   /** The gust: how far, how wide to each side, when it comes and when it has gone. */
   private static final double FAR = 16.0, HALF = 1.7;
   private static final int BLOWS = 23, BLOWN = 37;
   private static final int DIVE = 11;
   private final Set<Integer> hit = new HashSet<>();
   private Vec3 aim = new Vec3(0, 0, 1);
   private int blows;
   private long gust;
   private Vec3 start = Vec3.ZERO;
   private double far;

   public Floor18Vane(EntityType<? extends Floor18Vane> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "vane";
   }

   @Override
   protected double senses() {
      return 12.0;
   }

   @Override
   protected int waking() {
      return 26;
   }

   @Override
   protected boolean flies() {
      return true;
   }

   @Override
   protected float open() {
      return this.act() == SPUN || this.act() == CAUGHT ? 1.15F : 1.0F;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.2F);
      this.setNoGravity(true);
   }

   /** The height of what is under a place: streets, or the roofs a hunter stands on. */
   private double floor(ServerPlayer hunter) {
      return this.stage == null ? hunter.getY() : Math.max(this.stage.world(0, 0, 0).y, Math.min(hunter.getY(), this.getY() + 2.0));
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      // it hangs upwind of the hunter and looks down the wind; when the wind turns, it comes round with it
      double at = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()), left = Math.IEEEremainder(wind(level) + Math.PI + (this.getId() % 3 - 1) * 0.65 - at, Math.PI * 2);
      double a = at + Math.clamp(left, -0.4, 0.4);
      double base = hunter.onGround() ? hunter.getY() : Math.min(hunter.getY(), this.getY());
      Vec3 over = new Vec3(hunter.getX(), base + 4.9, hunter.getZ()), front = this.wall(over, over.add(Math.cos(a) * 6.7, 0, Math.sin(a) * 6.7));
      // no farther than the houses let it
      double r = front == null ? 5.5 : Math.clamp(front.distanceTo(over) - 1.2, 1.2, 5.5);
      Vec3 to = new Vec3(hunter.getX() + Math.cos(a) * r, base + 4.3 + 0.4 * Math.sin(this.tickCount * 0.11), hunter.getZ() + Math.sin(a) * r);
      this.glide(to, distance > 14 ? 0.42 : Math.abs(left) > 0.5 ? 0.38 : 0.26);
      // it goes round with its edge to the hunter
      this.face(hunter.getX(), hunter.getZ(), 7.0F);
      if (this.gap <= 0 && distance < 12.0 && level.getGameTime() >= this.gust && (this.random.nextInt(3) == 0 || this.hunters(14.0).size() > 1)) {
         this.gust = level.getGameTime() + 220;
         this.act(GUST);
      } else if (this.gap <= 0 && distance < 12.0) {
         boolean level2 = Math.abs(hunter.getY() - this.getY()) < 1.9 && distance < 5.5;
         this.act(level2 || !hunter.onGround() && distance < 5 && this.random.nextInt(3) == 0 ? WHEEL : POINT);
      }
   }

   /** Which way the wind goes now, in radians: the same for everyone, turned by more than a third each time. */
   private static double wind(ServerLevel level) {
      return level.getGameTime() / WIND % 1000 * 2.4;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() != REST || this.drifting()) {
         return;
      }
      if (level.getGameTime() % WIND == 0) {
         this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 2.0F);
         this.sound(SoundEvents.BREEZE_IDLE_AIR, 0.8F, 1.2F);
      }
      if (this.tickCount % 5 == 0) {
         double w = wind(level);
         level.sendParticles(ParticleTypes.WHITE_SMOKE, this.getX() + (this.random.nextDouble() - 0.5) * 5, this.getY() - this.random.nextDouble() * 3, this.getZ() + (this.random.nextDouble() - 0.5) * 5, 0, Math.cos(w), 0, Math.sin(w), 0.3);
      }
   }

   /** How far into the lane of the gust a hunter stands, or -1. */
   private double inLane(ServerPlayer player, Vec3 dir) {
      double x = player.getX() - this.start.x, z = player.getZ() - this.start.z, t = x * dir.x + z * dir.z, dy = player.getY() - this.start.y;
      return t > -0.8 && t < FAR && Math.abs(x * dir.z - z * dir.x) < HALF + 0.3 && dy > -2.0 && dy < 4.5 ? Math.max(0, t) : -1;
   }

   /** Down the line that has the most hunters in it. */
   private void takeAim(ServerPlayer hunter) {
      this.start = new Vec3(this.getX(), hunter == null ? this.getY() : under((ServerLevel)this.level(), hunter.getX(), hunter.getY() - 2.0, hunter.getZ()), this.getZ());
      this.aim = this.ahead(1).subtract(this.position()).normalize();
      int best = 0;
      java.util.List<ServerPlayer> all = this.hunters(FAR);
      for (ServerPlayer one : all) {
         Vec3 dir = one.position().subtract(this.position()).multiply(1, 0, 1);
         if (dir.lengthSqr() < 0.25) {
            continue;
         }
         Vec3 way = dir.normalize();
         int count = (int)all.stream().filter(p -> this.inLane(p, way) >= 0).count() * 2 + (one == hunter ? 1 : 0);
         if (count > best) {
            best = count;
            this.aim = way;
         }
      }
      Vec3 low = this.start.add(0, 1.0, 0), end = this.wall(low, low.add(this.aim.scale(FAR)));
      this.far = end == null ? FAR : Math.max(1.5, end.distanceTo(low));
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case POINT -> {
            if (this.age == 1) {
               this.hit.clear();
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.7F);
            }
            if (this.age < 7) {
               if (hunter != null) {
                  this.aim = hunter.position().add(0, 0.9, 0).subtract(this.position().add(0, 0.6, 0)).normalize();
                  this.face(hunter.getX(), hunter.getZ(), 40.0F);
               } else {
                  this.aim = this.ahead(1).subtract(this.position()).add(0, -0.4, 0).normalize();
               }
            }
            if (this.age == 7) {
               // stops dead, with a squeak: it does not turn again
               this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.2F, 2.0F);
            }
            if (this.age < 20) {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
               if (this.age >= 6 && this.age % 3 == 0) {
                  Vec3 from = this.position().add(0, 0.6, 0);
                  lane(level, from, from.add(this.aim.scale(14)), 0.6);
               }
            } else if (this.age < 20 + DIVE) {
               if (this.age == 20) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.5F);
               }
               this.setDeltaMovement(this.aim.scale(1.27));
               this.hasImpulse = true;
               this.cut(1.2, 1.1F, 1.7, true);
               if (this.parried) {
                  this.act(SPUN);
                  return;
               }
               if (this.linen()) {
                  this.act(CAUGHT);
                  return;
               }
               if ((this.horizontalCollision || this.verticalCollision) && this.age > 21) {
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.0F, 0.9F);
                  this.age = 20 + DIVE;
               }
            } else {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0, 0.06, 0));
               if (this.age >= 40) {
                  this.after(50);
               }
            }
         }
         case GUST -> {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
            if (this.age == 1) {
               this.hit.clear();
               this.takeAim(hunter);
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.0F);
               this.sound(SoundEvents.BREEZE_IDLE_AIR, 1.2F, 0.7F);
            }
            this.face(this.getX() + this.aim.x, this.getZ() + this.aim.z, 40.0F);
            Vec3 low = this.start.add(0, 0.25, 0);
            if (this.age < BLOWS) {
               if (this.age % 3 == 0) {
                  lane(level, low, low.add(this.aim.scale(this.far)), HALF);
               }
               if (this.age == 12) {
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.0F, 1.8F);
               }
            } else if (this.age < BLOWN) {
               if (this.age == BLOWS) {
                  this.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.4F, 0.6F);
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.0F, 0.7F);
               }
               for (int i = 0; i < 5; i++) {
                  double t = this.random.nextDouble() * this.far * 0.8, s = (this.random.nextDouble() - 0.5) * 2 * HALF;
                  level.sendParticles(ParticleTypes.CLOUD, low.x + this.aim.x * t - this.aim.z * s, low.y + this.random.nextDouble() * 2, low.z + this.aim.z * t + this.aim.x * s, 0, this.aim.x, 0.05, this.aim.z, 0.8);
               }
               // it runs down the lane; whoever has a wall before them is spared
               double reached = 4.0 + (this.age - BLOWS) * 2.0;
               for (ServerPlayer player : this.hunters(FAR + 8.0)) {
                  double t = this.inLane(player, this.aim);
                  if (t < 0 || t > reached || this.hit.contains(player.getId()) || this.wall(this.start.add(0, 1.0, 0), player.position().add(0, 1.0, 0)) != null) {
                     continue;
                  }
                  this.hit.add(player.getId());
                  if (this.burnt(player, 0.5F)) {
                     Fight.throwBack(player, player.getX() - this.aim.x, player.getZ() - this.aim.z, 6.0, 0.4);
                  }
               }
            } else if (this.age >= 48) {
               this.after(60);
            }
         }
         case WHEEL -> {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
            if (this.age == 1) {
               this.hit.clear();
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 1.4F);
            }
            if (this.age < 17) {
               if (this.age % 4 == 0) {
                  this.sound(SoundEvents.CHAIN_STEP, 0.9F, 0.8F + this.age * 0.06F);
                  circle(level, this.getX(), this.getY() + 0.6, this.getZ(), 2.8 * WIDER, ORANGE, 28);
               }
            } else if (this.age < 27) {
               if (this.age == 17) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
               }
               this.cut(2.8 * WIDER, 0.8F, 1.2, false);
               if (this.parried) {
                  this.act(SPUN);
                  return;
               }
            } else if (this.age >= 34) {
               this.after(80);
            }
         }
         case LOW -> {
            // tired: it hangs a little over the ground, within reach
            double down = hunter == null ? this.getY() : this.floor(hunter) + 1.4;
            this.glide(new Vec3(this.getX(), down, this.getZ()), 0.22);
            if (this.age >= 52) {
               this.done(24);
            }
         }
         case SPUN -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_BREAK, 1.0F, 1.3F);
            }
            double chest = hunter == null ? this.getY() : this.floor(hunter) + 0.9;
            this.glide(new Vec3(this.getX(), chest, this.getZ()), 0.2);
            if (this.age % 6 == 0) {
               this.sound(SoundEvents.CHAIN_STEP, 0.6F, 1.6F - this.age * 0.012F);
            }
            if (this.age >= 50) {
               this.done(30);
            }
         }
         case CAUGHT -> {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.3).add(0, -0.03, 0));
            if (this.age == 1 || this.age % 10 == 0) {
               this.sound(SoundEvents.WOOL_BREAK, 1.0F, 0.7F);
            }
            if (this.age >= 40) {
               this.done(30);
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

   private void after(int gap) {
      if (++this.blows % 2 == 0) {
         this.act(LOW);
      } else {
         this.done(gap);
      }
   }

   /** Its edge, along the way it goes: everyone it meets, once. */
   private void cut(double reach, float power, double tall, boolean bleeds) {
      this.parried = false;
      Vec3 at = this.position().add(0, 0.6, 0);
      for (ServerPlayer player : this.hunters(6.0)) {
         double dy = player.getY() + 0.9 - at.y;
         if (this.hit.contains(player.getId()) || flat(at.x, at.z, player) > reach + 0.3 || Math.abs(dy) > tall) {
            continue;
         }
         this.hit.add(player.getId());
         PlayerData data = Sys.data(player);
         boolean ready = data.time("parry.until") >= this.level().getGameTime();
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this), 0.36);
            if (bleeds) {
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            }
         } else if (ready && data.time("parry.until") == 0L) {
            this.parried = true;
         }
      }
   }

   /** One that dives through the washing is caught in it. */
   private boolean linen() {
      if (this.stage == null) {
         return false;
      }
      double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()) + 0.6, z = this.stage.z(this.getZ());
      for (double[] l : Floor18Shapes.LINES) {
         if (y > 4.0 && y < 7.6 && Floor18City.toLine(new double[][] {{l[0], l[1]}, {l[2], l[3]}}, x, z) < 0.8) {
            return true;
         }
      }
      return false;
   }

   @Override
   public void die(net.minecraft.world.damagesource.DamageSource source) {
      super.die(source);
      this.setDeltaMovement(0, 0.1, 0);
      this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 0.6F);
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.deathTime == 20) {
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.0F, 0.8F);
      }
      if (this.deathTime == this.dying() - 1 && !this.level().isClientSide && this.stage != null) {
         // it stands in the paving for a while
         this.stage.prop("vane", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, 5).passing(400);
      }
   }
}
