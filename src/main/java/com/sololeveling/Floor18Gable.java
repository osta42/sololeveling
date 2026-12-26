package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A Gable: the one house in the row that is the wrong way up. It stands on its chimneys, and it can stand up. */
public final class Floor18Gable extends Floor18Sleeper {
   public static final int SHUTTERS = FIRST, SLATES = FIRST + 1, SIT = FIRST + 2, OPEN = FIRST + 3, TIPPED = FIRST + 4, CHIMNEY = FIRST + 5, UP = FIRST + 6, HOP = FIRST + 7, DROP = FIRST + 8;
   /** Its leaps: how long it crouches before each, and how long it is in the air. */
   public static final int CROUCH = 18, SHORT = 12, AIR = 16;
   /** The chimneys: when the first is thrown, and how long after it the second. */
   public static final int THROWN = 21, SECOND = 24;
   private static final double CHIMNEY_REACH = 2.2;
   private long slates, sit, chimney, leap;
   /** Where the two chimneys will land, while they are still to come. */
   private final Vec3[] aims = new Vec3[2];
   private final int[] at = new int[2];
   /** Where a leap began and where it ends; the last street it stood on. */
   private Vec3 begun = Vec3.ZERO, perch, street;
   private int stranded;

   public Floor18Gable(EntityType<? extends Floor18Gable> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "gable";
   }

   @Override
   protected double senses() {
      return 9.0;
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
   protected boolean drifts() {
      return false;
   }

   /** On its way over the roofs: nothing holds it, and nothing stops it. */
   private boolean aloft() {
      int act = this.act();
      return act == UP || act == HOP || act == DROP && this.age <= CROUCH + AIR;
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && !this.aloft();
   }

   @Override
   protected float open() {
      return this.act() == OPEN || this.act() == TIPPED ? 1.3F : 1.0F;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public void knockback(double strength, double x, double z) {
      super.knockback(strength * 0.15, x, z);
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.CHEST_OPEN, 1.6F, 0.5F);
      if (this.stage != null) {
         this.stage.after(16, () -> this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.4F, 0.6F));
         this.stage.after(30, () -> this.sound(SoundEvents.DECORATED_POT_HIT, 1.4F, 0.7F));
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap > 25 && distance < 6.0) {
         this.pace(hunter, 4.8, 1.0);
      } else {
         this.stalk(hunter, 2.7, 1.0);
      }
      long now = level.getGameTime();
      if (this.walkAnimation.speed() > 0.15F && this.tickCount % 11 == 0) {
         this.sound(this.tickCount % 22 == 0 ? SoundEvents.DECORATED_POT_HIT : SoundEvents.DEEPSLATE_BRICKS_STEP, 0.9F, 0.6F);
      }
      if (this.gap > 0) {
         return;
      }
      boolean above = hunter.getY() - this.getY() > 3.2;
      if (distance < 3.2 && now >= this.sit && !above && this.random.nextInt(3) == 0) {
         this.act(SIT);
      } else if (distance < 3.8 && !above && this.off(hunter) < 80.0F) {
         this.act(SHUTTERS);
      } else if (!above && now >= this.leap && distance > 5.0 && distance < 24.0 && this.onGround()) {
         // over the roofs, if there is one to stand on
         this.perch = this.roof(hunter, null);
         this.leap = now + (this.perch == null ? 80 : 360);
         if (this.perch != null) {
            this.act(UP);
         }
      } else if (distance > 5.0 && distance < 22.0 && now >= this.chimney && this.hasLineOfSight(hunter)) {
         this.act(CHIMNEY);
      } else if (distance < 22.0 && now >= this.slates && (above || distance > 4.5)) {
         this.act(SLATES);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SHUTTERS -> {
            if (hunter != null && this.age < 15) {
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CHEST_OPEN, 1.4F, 0.6F);
            }
            if (this.age == 12) {
               this.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.2F, 0.5F);
            }
            if (this.age == 21) {
               this.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.2F, 0.8F);
               Vec3 at = this.ahead(2.2);
               level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + 1.6, at.z, 3, 0.9, 0.3, 0.9, 0);
               this.strike(0, 3.8, 200.0F, 1.2F, -2.5, 4.4, false);
               if (this.parried) {
                  this.act(TIPPED);
                  return;
               }
            }
            if (this.age >= 38) {
               this.done(60);
            }
         }
         case SLATES -> {
            if (this.age == 1) {
               this.slates = level.getGameTime() + 150;
               this.sound(SoundEvents.DEEPSLATE_TILES_BREAK, 1.5F, 0.7F);
               if (hunter != null) {
                  double turn = this.random.nextDouble() * Math.PI * 2;
                  for (int i = 0; i < 5; i++) {
                     // one where the hunter stands, four about them, with room to stand between
                     double a = turn + Math.PI / 2 * i, r = i == 4 ? 0 : 3.1 + this.random.nextDouble() * 3.4;
                     double x = hunter.getX() + Math.cos(a) * r, z = hunter.getZ() + Math.sin(a) * r, y = under(level, x, hunter.getY(), z);
                     this.mark(x, y, z, 1.1, 24 + i, 0.7F, ORANGE, () -> {
                        level.playSound(null, x, y, z, SoundEvents.DEEPSLATE_TILES_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.0F);
                        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.DARK_PRISMARINE.defaultBlockState()), x, y + 0.4, z, 30, 0.4, 0.3, 0.4, 0.1);
                     });
                     if (this.stage != null) {
                        this.stage.prop("slate", this.stage.x(x), this.stage.y(y), this.stage.z(z), (float)Math.toDegrees(a), i).passing(32 + i);
                     }
                  }
               }
            }
            if (this.age % 5 == 0 && this.age < 22) {
               this.sound(SoundEvents.DECORATED_POT_HIT, 1.0F, 0.8F + this.age * 0.02F);
            }
            if (this.age >= 34) {
               this.done(50);
            }
         }
         case SIT -> {
            if (this.age == 1) {
               this.sit = level.getGameTime() + 190;
               this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.6F, 0.5F);
               this.mark(this.getX(), this.getY(), this.getZ(), 3.4, 30, 1.6F, ORANGE, () -> {
                  this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.2F, 0.5F);
                  level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 30, 1.8, 0.1, 1.8, 0.06);
               });
            }
            this.getNavigation().stop();
            double up = this.age < 10 ? 0 : this.age < 22 ? 0.25 : this.age < 28 ? 0 : -1.1;
            this.setNoGravity(this.age >= 10 && this.age < 33);
            if (this.age >= 10 && this.age < 33) {
               this.setDeltaMovement(0, up, 0);
            }
            if (this.age >= 34) {
               this.setNoGravity(false);
               this.sound(SoundEvents.CHEST_OPEN, 1.4F, 0.7F);
               this.act(OPEN);
            }
         }
         case CHIMNEY -> {
            if (this.age == 1) {
               this.chimney = level.getGameTime() + 240;
               this.aims[0] = this.aims[1] = null;
               this.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 1.6F, 0.5F);
            }
            for (int i = 0; i < 2; i++) {
               int t = this.age - i * SECOND;
               if (t == 1) {
                  // the second goes to someone else, if there is anyone
                  ServerPlayer other = i == 0 ? null : this.other(hunter);
                  this.at[i] = other != null ? other.getId() : hunter != null ? hunter.getId() : -1;
                  if (i == 1) {
                     this.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 1.6F, 0.6F);
                  }
               }
               if (t >= 1 && t <= THROWN - 5 && level.getEntity(this.at[i]) instanceof ServerPlayer player && Fight.fair(player)) {
                  this.face(player.getX(), player.getZ(), 9.0F);
                  this.aims[i] = new Vec3(player.getX(), under(level, player.getX(), player.getY() - 2.0, player.getZ()), player.getZ());
               }
               if (this.aims[i] != null && this.age % 3 == 0) {
                  circle(level, this.aims[i].x, this.aims[i].y + 0.15, this.aims[i].z, CHIMNEY_REACH, ORANGE, 20);
               }
               if (t == THROWN && this.aims[i] != null) {
                  int n = i;
                  this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F, 0.5F);
                  Vec3 from = this.ahead(1.7).add(0, 2.6, 0);
                  level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, from.x, from.y, from.z, 6, 0.3, 0.3, 0.3, 0.02);
                  Fight.hurl(this, from, this.aims[i].add(0, 0.2, 0), net.minecraft.world.level.block.Blocks.BRICKS.defaultBlockState(), 1.3F, this.power(1.0F), CHIMNEY_REACH, Wounds.Kind.DENT).landed = at -> {
                     this.aims[n] = null;
                     level.playSound(null, at.x, at.y, at.z, SoundEvents.DECORATED_POT_SHATTER, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
                     level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.3, at.z, 10, 0.5, 0.3, 0.5, 0.02);
                  };
               }
               if (t == THROWN + 12) {
                  // another grows out of the roof under it
                  this.sound(SoundEvents.DEEPSLATE_BRICKS_PLACE, 1.2F, 0.7F);
               }
            }
            if (this.age >= THROWN + SECOND + 26) {
               this.done(60);
            }
         }
         case UP, HOP -> {
            int crouch = act == UP ? CROUCH : SHORT;
            if (this.perch == null) {
               this.done(20);
               return;
            }
            if (this.age == 1) {
               this.begun = this.position();
               if (act == UP) {
                  this.street = this.position();
               }
               this.sound(SoundEvents.CHEST_OPEN, 1.6F, 0.6F);
            }
            this.face(this.perch.x, this.perch.z, 12.0F);
            this.bound(this.age - crouch, 3.4);
            if (this.age % 5 == 0 && this.age < crouch) {
               this.sound(SoundEvents.DECORATED_POT_HIT, 1.2F, 0.7F + this.age * 0.02F);
            }
            if (this.age == crouch) {
               this.leaps(level);
            }
            if (this.age > crouch + AIR) {
               this.sound(SoundEvents.DEEPSLATE_TILES_BREAK, 1.8F, 0.6F);
               level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), 40, 1.2, 0.2, 1.2, 0.1);
               // from roof to roof once more, if there is another; then down
               Vec3 next = act == UP && hunter != null ? this.roof(hunter, this.position()) : null;
               this.perch = next;
               this.act(next != null ? HOP : DROP);
            }
         }
         case DROP -> {
            int lands = CROUCH + AIR;
            if (this.age == 1) {
               this.begun = this.position();
               this.perch = this.spot(level, hunter);
               this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.8F, 0.5F);
               double x = this.perch.x, y = this.perch.y, z = this.perch.z;
               this.mark(x, y, z, 2.6, lands, 1.5F, ORANGE, () -> {
                  level.playSound(null, x, y, z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.5F);
                  level.sendParticles(ParticleTypes.CLOUD, x, y + 0.3, z, 34, 1.7, 0.1, 1.7, 0.07);
               });
            }
            if (this.perch == null) {
               this.done(20);
               return;
            }
            if (this.age <= lands) {
               this.face(this.perch.x, this.perch.z, 12.0F);
               this.bound(this.age - CROUCH, 2.0);
               if (this.age == CROUCH) {
                  this.leaps(level);
               }
            } else {
               this.setNoGravity(false);
               this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
            }
            if (this.age >= lands + 3) {
               this.sound(SoundEvents.CHEST_OPEN, 1.4F, 0.7F);
               this.act(OPEN);
            }
         }
         case OPEN -> {
            if (this.age % 12 == 0) {
               this.sound(SoundEvents.WOODEN_DOOR_OPEN, 0.9F, 0.6F);
            }
            if (this.age >= 40) {
               this.done(60);
            }
         }
         case TIPPED -> {
            if (this.age == 1 || this.age == 12) {
               this.sound(this.age == 1 ? SoundEvents.CHEST_CLOSE : SoundEvents.DECORATED_POT_SHATTER, 1.4F, 0.6F);
            }
            if (this.age % 9 == 0) {
               this.sound(SoundEvents.DEEPSLATE_BRICKS_STEP, 1.0F, 0.8F);
            }
            if (this.age >= 50) {
               this.done(30);
            }
         }
         default -> this.done(20);
      }
   }

   /** Someone else to throw at: whoever stands farthest back. */
   private ServerPlayer other(ServerPlayer not) {
      ServerPlayer best = null;
      for (ServerPlayer player : this.hunters(24.0)) {
         if (player != not && (best == null || player.distanceToSqr(this) > best.distanceToSqr(this)) && this.hasLineOfSight(player)) {
            best = player;
         }
      }
      return best;
   }

   private void leaps(ServerLevel level) {
      this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.5F);
      level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 20, 1.2, 0.1, 1.2, 0.04);
   }

   /** One tick of a leap from where it began to {@link #perch}: it hangs still before the first and after the last. */
   private void bound(int t, double high) {
      this.setNoGravity(true);
      this.hasImpulse = true;
      if (t < 0) {
         this.setDeltaMovement(Vec3.ZERO);
         return;
      }
      double k = Math.min(1.0, (t + 1) / (double)AIR);
      this.setDeltaMovement(this.begun.lerp(this.perch, k).add(0, high * 4 * k * (1 - k), 0).subtract(this.position()));
   }

   /** The ridge of a house within reach of a hunter where it has room to stand, or null. Never the one it stands on. */
   private Vec3 roof(ServerPlayer hunter, Vec3 not) {
      if (this.stage == null) {
         return null;
      }
      Vec3 best = null;
      double least = 1.0E9;
      for (Floor18City.House h : Floor18City.get().houses) {
         double u = (h.wide - 1) / 2.0, v = (h.deep - 1) / 2.0;
         Vec3 at = this.stage.world(h.px(u, v), h.top() + 0.2, h.pz(u, v));
         double d = flat(at.x, at.z, hunter), score = Math.abs(d - 8.0) + this.random.nextDouble() * 5.0 + (h.near ? 0 : 4);
         if (d > 16.0 || score >= least || Math.hypot(at.x - this.getX(), at.z - this.getZ()) > 24.0 || not != null && Math.hypot(at.x - not.x, at.z - not.z) < 5.0) {
            continue;
         }
         for (int up = 0; up < 5; up++) {
            if (this.fits(at.add(0, up, 0))) {
               best = at.add(0, up, 0);
               least = score;
               break;
            }
         }
      }
      return best;
   }

   /** Open street, as near to a hunter as it has room to come down; else where it last stood on one. */
   private Vec3 spot(ServerLevel level, ServerPlayer hunter) {
      Vec3 near = hunter != null ? hunter.position() : this.street != null ? this.street : this.position();
      if (this.stage != null) {
         Floor18City town = Floor18City.get();
         int cx = (int)Math.round(this.stage.x(near.x)), cz = (int)Math.round(this.stage.z(near.z));
         for (int r = 0; r <= 9; r++) {
            for (int x = cx - r; x <= cx + r; x++) {
               for (int z = cz - r; z <= cz + r; z++) {
                  if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) != r || Math.hypot(x - Floor18City.SQUARE_X, z - Floor18City.SQUARE_Z) < 10.5) {
                     continue;
                  }
                  boolean street = true;
                  for (int i = 0; i < 9 && street; i++) {
                     street = town.street(x + i % 3 - 1, z + i / 3 - 1);
                  }
                  if (street) {
                     Vec3 at = this.stage.world(x, 0, z);
                     double paved = at.y + Floor18City.level(x, z);
                     at = new Vec3(at.x, under(level, at.x, paved + 0.5, at.z), at.z);
                     // on the paving, not on a stall or an awning
                     if (Math.abs(at.y - paved) < 1.4 && this.fits(at.add(0, 0.05, 0))) {
                        return at;
                     }
                  }
               }
            }
         }
      }
      return this.street != null ? this.street : this.position();
   }

   /** It stands on a roof with nothing going on: something broke its leap off. */
   private boolean stranded() {
      if (this.stage == null || this.stage.y(this.getY()) < 4.0) {
         return false;
      }
      return Floor18City.get().house((int)Math.round(this.stage.x(this.getX())), (int)Math.round(this.stage.z(this.getZ()))) != null;
   }

   @Override
   public void die(net.minecraft.world.damagesource.DamageSource source) {
      super.die(source);
      this.noPhysics = false;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      // eaves and upper storeys do not catch it on its way over the roofs
      this.noPhysics = this.aloft() && this.stage != null;
      if (this.act() != SIT && !this.aloft() && this.isNoGravity()) {
         // whatever stopped it, it comes down
         this.setNoGravity(false);
      }
      this.stranded = this.act() == REST && this.stranded() ? this.stranded + 1 : 0;
      if (this.stranded > 25) {
         this.stranded = 0;
         this.act(DROP);
      }
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.deathTime == 2) {
         this.sound(SoundEvents.CHEST_CLOSE, 1.4F, 0.5F);
      }
      if (this.deathTime == 36 && this.level() instanceof ServerLevel level) {
         this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.3F, 0.5F);
         Vec3 at = this.ahead(2.6);
         level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 40, 1.6, 0.1, 1.6, 0.05);
      }
   }

   double pace() {
      return this.getAttributeValue(Attributes.MOVEMENT_SPEED);
   }
}
